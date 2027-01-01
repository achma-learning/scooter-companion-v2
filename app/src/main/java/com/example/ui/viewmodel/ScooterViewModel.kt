package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupSnapshot
import com.example.data.catalog.MaintenanceGuideItem
import com.example.data.catalog.ScooterSpec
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
import com.example.data.repository.ScooterRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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
    private val dailyFuelsService: DailyFuelsService = DailyFuelsService()
) : ViewModel() {

    private val fuelCheckState = MutableStateFlow(FuelCheckUiState())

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

    /** Replaces the garage with an already decoded (and confirmed) save file. */
    suspend fun restoreBackup(snapshot: BackupSnapshot): Result<Unit> = runCatching {
        repository.restore(snapshot)
        restoreCount.value++
    }

    /** Goes up after each restore, so pictures kept in files reload. */
    val restoreCount = MutableStateFlow(0)

    class Factory(private val repository: ScooterRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(ScooterViewModel::class.java)) {
                return ScooterViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        private const val SIX_HOURS_MS = 6L * 60L * 60L * 1000L
    }
}
