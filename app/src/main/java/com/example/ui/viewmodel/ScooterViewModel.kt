package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupSnapshot
import com.example.data.catalog.MaintenanceGuideItem
import com.example.data.catalog.ScooterCatalog
import com.example.data.catalog.ScooterSpec
import com.example.data.cloud.CloudBackupCoordinator
import com.example.data.cloud.CloudBackupService
import com.example.data.cloud.CloudBackupUiState
import com.example.data.cloud.GoogleAuthManager
import com.example.data.fuel.CountryCatalog
import com.example.data.fuel.CountryOption
import com.example.data.fuel.CurrencyOption
import com.example.data.fuel.DailyFuelsService
import com.example.data.fuel.FuelPriceFetchOutcome
import com.example.data.local.Expense
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.ScooterProfile
import com.example.data.local.ServiceRecord
import com.example.data.local.VehicleDocument
import com.example.data.packs.ActiveModelPack
import com.example.data.packs.ActiveModelPackState
import com.example.data.packs.ModelPackManager
import com.example.data.repository.ScooterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private data class FuelCheckUiState(
    val isChecking: Boolean = false,
    val error: String? = null
)

class ScooterViewModel(
    private val repository: ScooterRepository,
    private val dailyFuelsService: DailyFuelsService = DailyFuelsService(),
    private val authManager: GoogleAuthManager? = null,
    private val cloudBackupService: CloudBackupService? = null,
    private val modelPackManager: ModelPackManager? = null
) : ViewModel() {

    private val fuelCheckState = MutableStateFlow(FuelCheckUiState())
    private val _activeModelPack = MutableStateFlow(ActiveModelPackState())
    val activeModelPack: StateFlow<ActiveModelPackState> = _activeModelPack.asStateFlow()

    private val cloudCoordinator: CloudBackupCoordinator? =
        if (authManager != null && cloudBackupService != null) {
            CloudBackupCoordinator(
                authManager = authManager,
                backupService = cloudBackupService,
                snapshotProvider = { repository.buildBackupSnapshot() },
                restoreHandler = { restoreBackup(it) },
                scope = viewModelScope
            )
        } else null

    val cloudBackupState: StateFlow<CloudBackupUiState> =
        cloudCoordinator?.uiState ?: MutableStateFlow(CloudBackupUiState())

    private val logbookState = combine(
        repository.insurancePolicies,
        repository.serviceRecords,
        repository.documents,
        ::Triple
    )

    private val dataState = combine(
        repository.profile,
        repository.fuelLogs,
        repository.expenses,
        repository.maintenanceTasks,
        logbookState
    ) { profile, fuelLogs, expenses, tasks, (policies, services, documents) ->
        ScooterUiState.compute(
            profile = profile,
            fuelLogs = fuelLogs,
            expenses = expenses,
            tasks = tasks,
            policies = policies,
            services = services,
            documents = documents
        )
    }

    val uiState: StateFlow<ScooterUiState> = combine(
        dataState,
        fuelCheckState
    ) { computed, check ->
        computed.copy(
            isCheckingFuelPrice = check.isChecking,
            fuelPriceError = check.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScooterUiState(isLoading = true)
    )

    init {
        // Automatically check fuel price on startup if cache is missing or older than 6 hours
        viewModelScope.launch {
            repository.profile
                .map { Triple(it.countryCode, it.currencyCode, it.cachedFuelUpdatedAt) }
                .distinctUntilChanged()
                .collect { (countryCode, currencyCode, updatedAt) ->
                    val stale = updatedAt == null || (System.currentTimeMillis() - updatedAt > SIX_HOURS_MS)
                    if (stale && !fuelCheckState.value.isChecking) {
                        refreshFuelPrice(countryCode = countryCode, currencyCode = currencyCode)
                    }
                }
        }

        // Automatically sync the active scooter's on-demand offline model pack
        // and prune any older cached model packs whenever the active model changes.
        viewModelScope.launch {
            repository.profile
                .map { it.catalogId }
                .distinctUntilChanged()
                .collect { catalogId ->
                    val spec = ScooterCatalog.findById(catalogId)
                    if (spec == null) {
                        modelPackManager?.pruneOtherPacks(keepModelId = null)
                        _activeModelPack.value = ActiveModelPackState()
                    } else {
                        syncModelPackFor(spec, forceRefresh = false)
                    }
                }
        }

        // Observe meaningful local garage mutations (excluding live fuel price cache refreshes)
        // for optional debounced background cloud auto-backup.
        if (cloudCoordinator != null) {
            viewModelScope.launch {
                var initialized = false
                dataState
                    .map { state ->
                        val stableProfile = state.profile.copy(
                            cachedFuelPriceUsd = null,
                            cachedFuelPriceLocal = null,
                            cachedDieselPriceUsd = null,
                            cachedEvPriceUsd = null,
                            cachedFxRate = null,
                            cachedFuelDataDate = null,
                            cachedFuelUpdatedAt = null,
                            cachedFuelSource = null
                        )
                        listOf(
                            stableProfile,
                            state.rawFuelLogs,
                            state.expenses,
                            state.maintenanceStatuses.map { it.task },
                            state.insuranceStatuses.map { it.policy },
                            state.serviceRecords,
                            state.documents
                        )
                    }
                    .distinctUntilChanged()
                    .collect {
                        if (initialized) {
                            cloudCoordinator.notifyLocalDataChanged()
                        } else {
                            initialized = true
                        }
                    }
            }
        }
    }

    fun selectCountry(country: CountryOption, alsoSwitchCurrency: Boolean) {
        viewModelScope.launch {
            val currency = if (alsoSwitchCurrency) {
                CountryCatalog.currencyByCode(country.defaultCurrencyCode)
            } else null

            repository.updateCountry(
                countryCode = country.code,
                countryName = country.name,
                currencyCode = currency?.code,
                currencySymbol = currency?.symbol
            )

            refreshFuelPrice(
                countryCode = country.code,
                currencyCode = currency?.code ?: uiState.value.profile.currencyCode
            )
        }
    }

    fun selectDefaultCurrency(currency: CurrencyOption) {
        viewModelScope.launch {
            repository.updateDefaultCurrency(
                currencyCode = currency.code,
                currencySymbol = currency.symbol
            )
            val profile = uiState.value.profile
            val cachedUsd = profile.cachedFuelPriceUsd
            if (cachedUsd != null) {
                val fxRate = dailyFuelsService.fetchFxRate(currency.code)
                if (fxRate != null) {
                    repository.updateCachedFuelPrice(
                        countryCode = profile.countryCode,
                        priceUsdPerLiter = cachedUsd,
                        priceLocalPerLiter = cachedUsd * fxRate,
                        dieselUsdPerLiter = profile.cachedDieselPriceUsd,
                        evUsdPerKwh = profile.cachedEvPriceUsd,
                        fxRate = fxRate,
                        dataDate = profile.cachedFuelDataDate,
                        updatedAt = profile.cachedFuelUpdatedAt ?: System.currentTimeMillis(),
                        sourceUrl = profile.cachedFuelSource ?: DailyFuelsService.MAP_URL
                    )
                    fuelCheckState.value = FuelCheckUiState(isChecking = false, error = null)
                    return@launch
                }
            }
            refreshFuelPrice(countryCode = profile.countryCode, currencyCode = currency.code)
        }
    }

    fun refreshFuelPrice(
        countryCode: String = uiState.value.profile.countryCode,
        currencyCode: String = uiState.value.profile.currencyCode
    ) {
        if (fuelCheckState.value.isChecking) return
        val country = CountryCatalog.countryByCode(countryCode)
        viewModelScope.launch {
            fuelCheckState.value = FuelCheckUiState(isChecking = true, error = null)
            when (val outcome = dailyFuelsService.fetchFuelPrice(country, currencyCode)) {
                is FuelPriceFetchOutcome.Success -> {
                    val res = outcome.result
                    repository.updateCachedFuelPrice(
                        countryCode = res.country.code,
                        priceUsdPerLiter = res.priceUsdPerLiter,
                        priceLocalPerLiter = res.priceLocalPerLiter,
                        dieselUsdPerLiter = res.dieselUsdPerLiter,
                        evUsdPerKwh = res.evUsdPerKwh,
                        fxRate = res.fxRateToLocal,
                        dataDate = res.dataDate,
                        updatedAt = res.fetchedAtMillis,
                        sourceUrl = res.sourceUrl
                    )
                    fuelCheckState.value = FuelCheckUiState(isChecking = false, error = null)
                }
                is FuelPriceFetchOutcome.Failure -> {
                    fuelCheckState.value = FuelCheckUiState(isChecking = false, error = outcome.message)
                }
            }
        }
    }

    fun saveProfile(profile: ScooterProfile) {
        viewModelScope.launch {
            val prevCountry = uiState.value.profile.countryCode
            val prevCurrency = uiState.value.profile.currencyCode
            repository.saveProfile(profile)
            if (profile.countryCode != prevCountry || profile.currencyCode != prevCurrency) {
                refreshFuelPrice(profile.countryCode, profile.currencyCode)
            }
        }
    }

    fun updateOdometer(newOdometerKm: Double) {
        viewModelScope.launch { repository.updateOdometer(newOdometerKm) }
    }

    fun updatePurchaseDate(dateMillis: Long?) {
        viewModelScope.launch { repository.updatePurchaseDate(dateMillis) }
    }

    fun markGuideItemDone(item: MaintenanceGuideItem, doneAtKm: Double) {
        viewModelScope.launch { repository.markGuideItemDone(item, doneAtKm) }
    }

    fun applyCatalogScooter(
        spec: ScooterSpec,
        year: Int,
        importReminders: Boolean,
        purchasePrice: Double? = null,
        isUsed: Boolean = false,
        odometerAtPurchaseKm: Double? = null,
        onComplete: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val added = repository.applyCatalogScooter(
                spec = spec,
                year = year,
                importReminders = importReminders,
                purchasePrice = purchasePrice,
                isUsed = isUsed,
                odometerAtPurchaseKm = odometerAtPurchaseKm
            )
            onComplete(added)
        }
    }

    fun markUsedBaselineItemDone(item: UsedBaselineItem, doneAtKm: Double) {
        viewModelScope.launch {
            repository.markUsedBaselineCheckDone(
                title = item.title,
                category = item.category,
                intervalKm = item.intervalKm,
                intervalDays = item.intervalDays,
                notes = "Used-scooter baseline check: ${item.reason}",
                doneAtKm = doneAtKm
            )
        }
    }

    fun loadGuideReminders(
        spec: ScooterSpec,
        onComplete: (Int) -> Unit = {}
    ) {
        viewModelScope.launch {
            val added = repository.importMaintenanceGuide(spec)
            onComplete(added)
        }
    }

    fun saveFuelLog(log: FuelLog) {
        viewModelScope.launch { repository.addOrUpdateFuelLog(log) }
    }

    fun deleteFuelLog(id: Long) {
        viewModelScope.launch { repository.deleteFuelLog(id) }
    }

    fun saveExpense(expense: Expense) {
        viewModelScope.launch { repository.addOrUpdateExpense(expense) }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch { repository.deleteExpense(id) }
    }

    fun saveMaintenanceTask(task: MaintenanceTask) {
        viewModelScope.launch { repository.addOrUpdateMaintenanceTask(task) }
    }

    fun saveServiceRecord(record: ServiceRecord) {
        viewModelScope.launch { repository.saveServiceRecord(record) }
    }

    fun deleteServiceRecord(id: Long) {
        viewModelScope.launch { repository.deleteServiceRecord(id) }
    }

    fun saveDocument(document: VehicleDocument) {
        viewModelScope.launch { repository.saveDocument(document) }
    }

    fun deleteDocument(id: Long) {
        viewModelScope.launch { repository.deleteDocument(id) }
    }

    fun updateMonthlyBudget(target: Double?) {
        viewModelScope.launch { repository.updateMonthlyBudget(target) }
    }

    fun deleteMaintenanceTask(id: Long) {
        viewModelScope.launch { repository.deleteMaintenanceTask(id) }
    }

    fun saveInsurancePolicy(policy: InsurancePolicy) {
        viewModelScope.launch { repository.addOrUpdateInsurancePolicy(policy) }
    }

    fun deleteInsurancePolicy(id: Long) {
        viewModelScope.launch { repository.deleteInsurancePolicy(id) }
    }

    fun buildExportSummary(): String {
        val state = uiState.value
        return repository.buildTextSummary(
            profile = state.profile,
            fuelLogs = state.rawFuelLogs,
            expenses = state.expenses,
            tasks = state.maintenanceStatuses.map { it.task },
            policies = state.insuranceStatuses.map { it.policy },
            services = state.serviceRecords
        )
    }

    suspend fun buildJsonBackup(): String = repository.exportJsonBackup()

    suspend fun buildBackupSnapshot(): BackupSnapshot = repository.buildBackupSnapshot()

    fun signInWithGoogle(hostContext: Context) {
        cloudCoordinator?.signIn(hostContext)
    }

    fun signOutFromGoogle(hostContext: Context) {
        cloudCoordinator?.signOut(hostContext)
    }

    fun backupToCloudNow() {
        cloudCoordinator?.backupNow()
    }

    fun requestCloudRestorePreview() {
        cloudCoordinator?.requestRestorePreview()
    }

    fun confirmCloudRestore() {
        cloudCoordinator?.confirmRestore()
    }

    fun dismissCloudRestorePreview() {
        cloudCoordinator?.dismissRestorePreview()
    }

    fun setCloudAutoBackupEnabled(enabled: Boolean) {
        cloudCoordinator?.setAutoBackupEnabled(enabled)
    }

    /** Replaces the garage with an already decoded (and confirmed) save file. */
    suspend fun restoreBackup(snapshot: BackupSnapshot): Result<Unit> = runCatching {
        repository.restore(snapshot)
        restoreCount.value++
    }

    /** Goes up after each restore, so pictures kept in files reload. */
    val restoreCount = MutableStateFlow(0)

    fun refreshActiveModelPack() {
        val spec = uiState.value.selectedSpec ?: return
        viewModelScope.launch {
            syncModelPackFor(spec, forceRefresh = true)
        }
    }

    private suspend fun syncModelPackFor(spec: ScooterSpec, forceRefresh: Boolean) {
        val manager = modelPackManager
        if (manager == null) {
            _activeModelPack.value = ActiveModelPackState(
                isSyncing = false,
                pack = ActiveModelPack.fromCatalogFallback(spec)
            )
            return
        }
        val currentPack = _activeModelPack.value.pack?.takeIf { it.modelId == spec.id }
            ?: ActiveModelPack.fromCatalogFallback(spec)
        _activeModelPack.value = ActiveModelPackState(isSyncing = true, pack = currentPack)
        val synced = runCatching { manager.syncForActiveModel(spec, forceRefresh = forceRefresh) }
            .getOrElse { ActiveModelPack.fromCatalogFallback(spec) }
        _activeModelPack.value = ActiveModelPackState(isSyncing = false, pack = synced)
    }

    override fun onCleared() {
        super.onCleared()
        authManager?.dispose()
    }

    class Factory(
        private val repository: ScooterRepository,
        private val authManager: GoogleAuthManager? = null,
        private val cloudBackupService: CloudBackupService? = null,
        private val modelPackManager: ModelPackManager? = null
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ScooterViewModel::class.java)) {
                return ScooterViewModel(
                    repository = repository,
                    authManager = authManager,
                    cloudBackupService = cloudBackupService,
                    modelPackManager = modelPackManager
                ) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        private const val SIX_HOURS_MS = 6L * 60L * 60L * 1000L
    }
}
