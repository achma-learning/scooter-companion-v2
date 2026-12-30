package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AppDatabase
import com.example.data.local.Expense
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.repository.ScooterRepository
import com.example.ui.components.CountryPickerSheet
import com.example.ui.components.CurrencyPickerSheet
import com.example.ui.components.EngineOilCareSheet
import com.example.ui.components.ExpenseSheet
import com.example.ui.components.FuelLogSheet
import com.example.ui.components.InsuranceSheet
import com.example.ui.components.MaintenanceSheet
import com.example.ui.components.MarkServiceDoneDialog
import com.example.ui.components.ScooterProfileSheet
import com.example.ui.components.ScooterSelectorSheet
import com.example.ui.components.ScooterSpecsSheet
import com.example.ui.components.TransmissionCareSheet
import com.example.ui.components.UpdateOdometerDialog
import kotlinx.coroutines.launch
import com.example.ui.screens.CareScreen
import com.example.ui.screens.ExpensesScreen
import com.example.ui.screens.FuelScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LanguagePrefs
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.LocalInsuranceUiStrings
import com.example.ui.i18n.LocalLicenceUiStrings
import com.example.ui.i18n.careFormsStringsFor
import com.example.ui.i18n.extraStringsFor
import com.example.ui.i18n.insuranceStringsFor
import com.example.ui.i18n.licenceStringsFor
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.ScooterCompanionTheme
import com.example.ui.viewmodel.ScooterViewModel
import java.util.concurrent.TimeUnit

const val ROUTE_GARAGE = "garage"
const val ROUTE_FUEL = "fuel"
const val ROUTE_EXPENSES = "expenses"
const val ROUTE_CARE = "care"
const val ROUTE_SETTINGS = "settings"

private data class NavDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainDestinations = listOf(
    NavDestination(ROUTE_GARAGE, "Garage", Icons.Rounded.TwoWheeler, Icons.Outlined.TwoWheeler, "nav_garage"),
    NavDestination(ROUTE_FUEL, "Fuel", Icons.Rounded.LocalGasStation, Icons.Outlined.LocalGasStation, "nav_fuel"),
    NavDestination(ROUTE_EXPENSES, "Expenses", Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong, "nav_expenses"),
    NavDestination(ROUTE_CARE, "Care", Icons.Rounded.Build, Icons.Outlined.Build, "nav_care")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(applicationContext)
        val repository = ScooterRepository(db)
        com.example.data.reminders.ReminderScheduler.scheduleDaily(applicationContext)

        setContent {
            val viewModel: ScooterViewModel = viewModel(
                factory = ScooterViewModel.Factory(repository)
            )
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            var appLanguage by remember { mutableStateOf(LanguagePrefs.load(applicationContext)) }
            val appStrings = remember(appLanguage) { stringsFor(appLanguage) }
            val extraStrings = remember(appLanguage) { extraStringsFor(appLanguage) }
            val careFormsStrings = remember(appLanguage) { careFormsStringsFor(appLanguage) }
            val insuranceStrings = remember(appLanguage) { insuranceStringsFor(appLanguage) }
            val licenceStrings = remember(appLanguage) { licenceStringsFor(appLanguage) }
            val layoutDirection = if (appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(
                LocalAppStrings provides appStrings,
                LocalExtraStrings provides extraStrings,
                LocalCareFormsStrings provides careFormsStrings,
                LocalInsuranceUiStrings provides insuranceStrings,
                LocalLicenceUiStrings provides licenceStrings,
                LocalLayoutDirection provides layoutDirection
            ) {
                ScooterCompanionTheme(themeMode = uiState.profile.themeMode) {
                    ScooterCompanionApp(
                        viewModel = viewModel,
                        uiState = uiState,
                        currentLanguage = appLanguage,
                        onChangeLanguage = { lang ->
                            appLanguage = lang
                            LanguagePrefs.save(applicationContext, lang)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ScooterCompanionApp(
    viewModel: ScooterViewModel,
    uiState: com.example.ui.viewmodel.ScooterUiState,
    currentLanguage: AppLanguage,
    onChangeLanguage: (AppLanguage) -> Unit
) {
    val s = LocalAppStrings.current
    val xs = LocalExtraStrings.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route ?: ROUTE_GARAGE

    // Modal state
    var careTab by remember { mutableIntStateOf(0) }
    var showFuelSheet by remember { mutableStateOf(false) }
    var editingFuel by remember { mutableStateOf<FuelLog?>(null) }
    var showExpenseSheet by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var showMaintenanceSheet by remember { mutableStateOf(false) }
    var editingMaintenance by remember { mutableStateOf<MaintenanceTask?>(null) }
    var completingTask by remember { mutableStateOf<MaintenanceTask?>(null) }
    var showInsuranceSheet by remember { mutableStateOf(false) }
    var editingInsurance by remember { mutableStateOf<InsurancePolicy?>(null) }
    var showOdoDialog by remember { mutableStateOf(false) }
    var showPurchaseDateDialog by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var showScooterSelectorSheet by remember { mutableStateOf(false) }
    var showSpecsSheet by remember { mutableStateOf(false) }
    var showEngineOilCareSheet by remember { mutableStateOf(false) }
    var showTransmissionCareSheet by remember { mutableStateOf(false) }
    var showCountrySheet by remember { mutableStateOf(false) }
    var showCurrencySheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showChrome = currentRoute != ROUTE_SETTINGS

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        mainDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    val showBadge = dest.route == ROUTE_CARE && uiState.alertCount > 0
                                    if (showBadge) {
                                        BadgedBox(
                                            badge = {
                                                Badge { Text(uiState.alertCount.toString()) }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        when (dest.route) {
                                            ROUTE_GARAGE -> s.navGarage
                                            ROUTE_FUEL -> s.navFuel
                                            ROUTE_EXPENSES -> s.navExpenses
                                            else -> s.navCare
                                        }
                                    )
                                },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showChrome) {
                    FloatingActionButton(
                        onClick = {
                            when (currentRoute) {
                                ROUTE_FUEL -> {
                                    editingFuel = null
                                    showFuelSheet = true
                                }
                                ROUTE_EXPENSES -> {
                                    editingExpense = null
                                    showExpenseSheet = true
                                }
                                ROUTE_CARE -> {
                                    when (careTab) {
                                        0 -> {
                                            editingMaintenance = null
                                            showMaintenanceSheet = true
                                        }
                                        1 -> {
                                            if (uiState.selectedSpec == null) {
                                                showScooterSelectorSheet = true
                                            } else {
                                                showSpecsSheet = true
                                            }
                                        }
                                        else -> {
                                            editingInsurance = null
                                            showInsuranceSheet = true
                                        }
                                    }
                                }
                                else -> {
                                    editingFuel = null
                                    showFuelSheet = true
                                }
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("main_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add new entry"
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        mainDestinations.forEach { dest ->
                            val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        when (dest.route) {
                                            ROUTE_GARAGE -> s.navGarage
                                            ROUTE_FUEL -> s.navFuel
                                            ROUTE_EXPENSES -> s.navExpenses
                                            else -> s.navCare
                                        }
                                    )
                                },
                                modifier = Modifier.testTag("${dest.testTag}_rail")
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_GARAGE,
                    modifier = Modifier
                        .weight(1f)
                        .widthIn(max = 720.dp)
                        .align(Alignment.Top)
                ) {
                    composable(ROUTE_GARAGE) {
                        HomeScreen(
                            uiState = uiState,
                            onQuickFuel = {
                                editingFuel = null
                                showFuelSheet = true
                            },
                            onQuickExpense = {
                                editingExpense = null
                                showExpenseSheet = true
                            },
                            onQuickService = {
                                editingMaintenance = null
                                showMaintenanceSheet = true
                            },
                            onQuickInsurance = {
                                editingInsurance = null
                                showInsuranceSheet = true
                            },
                            onUpdateOdometer = { showOdoDialog = true },
                            onEditProfile = { showProfileSheet = true },
                            onOpenScooterSelector = { showScooterSelectorSheet = true },
                            onOpenSpecs = { showSpecsSheet = true },
                            onOpenSettings = { navController.navigate(ROUTE_SETTINGS) },
                            onNavigateToCare = { navigateTop(ROUTE_CARE) },
                            onNavigateToInsurance = {
                                careTab = 2
                                navigateTop(ROUTE_CARE)
                            },
                            onChangeCountry = { showCountrySheet = true },
                            onChangeCurrency = { showCurrencySheet = true },
                            onRefreshFuelPrice = { viewModel.refreshFuelPrice() }
                        )
                    }
                    composable(ROUTE_FUEL) {
                        FuelScreen(
                            uiState = uiState,
                            onAddFuel = {
                                editingFuel = null
                                showFuelSheet = true
                            },
                            onEditFuel = {
                                editingFuel = it
                                showFuelSheet = true
                            },
                            onDeleteFuel = { viewModel.deleteFuelLog(it) },
                            onChangeCountry = { showCountrySheet = true },
                            onChangeCurrency = { showCurrencySheet = true },
                            onRefreshFuelPrice = { viewModel.refreshFuelPrice() }
                        )
                    }
                    composable(ROUTE_EXPENSES) {
                        ExpensesScreen(
                            uiState = uiState,
                            onAddExpense = {
                                editingExpense = null
                                showExpenseSheet = true
                            },
                            onEditExpense = {
                                editingExpense = it
                                showExpenseSheet = true
                            },
                            onLogSuggestion = { draft ->
                                editingExpense = draft
                                showExpenseSheet = true
                            },
                            onDeleteExpense = { viewModel.deleteExpense(it) },
                            onEditProfile = { showProfileSheet = true }
                        )
                    }
                    composable(ROUTE_CARE) {
                        CareScreen(
                            uiState = uiState,
                            selectedTab = careTab,
                            onSelectTab = { careTab = it },
                            onAddMaintenance = {
                                editingMaintenance = null
                                showMaintenanceSheet = true
                            },
                            onEditMaintenance = {
                                editingMaintenance = it
                                showMaintenanceSheet = true
                            },
                            onMarkDone = { completingTask = it },
                            onDeleteMaintenance = { viewModel.deleteMaintenanceTask(it) },
                            onOpenScooterSelector = { showScooterSelectorSheet = true },
                            onOpenSpecs = { showSpecsSheet = true },
                            onOpenEngineOilCare = { showEngineOilCareSheet = true },
                            onOpenTransmissionCare = { showTransmissionCareSheet = true },
                            onUpdateOdometer = { showOdoDialog = true },
                            onPickPurchaseDate = { showPurchaseDateDialog = true },
                            onMarkGuideItemDone = { item ->
                                viewModel.markGuideItemDone(item, uiState.profile.odometerKm)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Marked \"${item.title}\" done at ${uiState.profile.odometerKm.toInt()} ${uiState.profile.distanceUnit}")
                                }
                            },
                            onMarkUsedBaselineDone = { item ->
                                viewModel.markUsedBaselineItemDone(item, uiState.profile.odometerKm)
                                scope.launch {
                                    snackbarHostState.showSnackbar("Checked \"${item.title}\" & updated service baseline")
                                }
                            },
                            onLoadGuideReminders = { spec ->
                                viewModel.loadGuideReminders(spec) { added ->
                                    scope.launch {
                                        val message = if (added > 0) {
                                            "Added $added reminders from ${spec.fullName} guide"
                                        } else {
                                            "All ${spec.fullName} guide reminders are already added"
                                        }
                                        snackbarHostState.showSnackbar(message)
                                    }
                                }
                            },
                            onAddInsurance = {
                                editingInsurance = null
                                showInsuranceSheet = true
                            },
                            onEditInsurance = {
                                editingInsurance = it
                                showInsuranceSheet = true
                            },
                            onRenewInsurance = { policy ->
                                val now = System.currentTimeMillis()
                                val base = if (policy.expiryDate > now) policy.expiryDate else now
                                viewModel.renewInsurancePolicy(
                                    policy = policy,
                                    newStart = base,
                                    newExpiry = base + TimeUnit.DAYS.toMillis(365),
                                    newPremium = policy.premiumAmount
                                )
                            },
                            onDeleteInsurance = { viewModel.deleteInsurancePolicy(it) }
                        )
                    }
                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onEditProfile = { showProfileSheet = true },
                            onOpenScooterSelector = { showScooterSelectorSheet = true },
                            onUpdateOdometer = { showOdoDialog = true },
                            onPickPurchaseDate = { showPurchaseDateDialog = true },
                            onChangeCountry = { showCountrySheet = true },
                            onChangeCurrency = { showCurrencySheet = true },
                            onRefreshFuelPrice = { viewModel.refreshFuelPrice() },
                            onChangeTheme = { mode ->
                                viewModel.saveProfile(uiState.profile.copy(themeMode = mode))
                            },
                            currentLanguage = currentLanguage,
                            onChangeLanguage = onChangeLanguage,
                            onBuildExportText = { viewModel.buildExportSummary() },
                            onBuildJsonBackup = { viewModel.buildJsonBackup() },
                            onRestoreJsonBackup = { viewModel.restoreJsonBackup(it) }
                        )
                    }
                }
            }
        }
    }

    // Active Sheets & Dialogs
    if (showFuelSheet) {
        FuelLogSheet(
            profile = uiState.profile,
            existing = editingFuel,
            lastPricePerUnit = uiState.rawFuelLogs.firstOrNull()?.pricePerLiter,
            onDismiss = { showFuelSheet = false },
            onSave = { viewModel.saveFuelLog(it) }
        )
    }

    if (showExpenseSheet) {
        ExpenseSheet(
            profile = uiState.profile,
            existing = editingExpense,
            onDismiss = { showExpenseSheet = false },
            onSave = { viewModel.saveExpense(it) }
        )
    }

    if (showMaintenanceSheet) {
        MaintenanceSheet(
            profile = uiState.profile,
            existing = editingMaintenance,
            onDismiss = { showMaintenanceSheet = false },
            onSave = { viewModel.saveMaintenanceTask(it) }
        )
    }

    if (showInsuranceSheet) {
        InsuranceSheet(
            profile = uiState.profile,
            existing = editingInsurance,
            onDismiss = { showInsuranceSheet = false },
            onSave = { viewModel.saveInsurancePolicy(it) }
        )
    }

    if (showOdoDialog) {
        UpdateOdometerDialog(
            profile = uiState.profile,
            onDismiss = { showOdoDialog = false },
            onConfirm = { viewModel.updateOdometer(it) }
        )
    }

    if (showPurchaseDateDialog) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = uiState.profile.purchaseDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showPurchaseDateDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.updatePurchaseDate(pickerState.selectedDateMillis)
                        showPurchaseDateDialog = false
                        scope.launch {
                            snackbarHostState.showSnackbar("Updated date de mise en circulation — Care schedule personalized")
                        }
                    },
                    modifier = Modifier.testTag("purchase_date_save_button")
                ) {
                    Text(xs.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPurchaseDateDialog = false }) {
                    Text(xs.cancel)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    completingTask?.let { task ->
        MarkServiceDoneDialog(
            task = task,
            profile = uiState.profile,
            onDismiss = { completingTask = null },
            onConfirm = { km -> viewModel.markMaintenanceDone(task, km) }
        )
    }

    if (showProfileSheet) {
        ScooterProfileSheet(
            profile = uiState.profile,
            onDismiss = { showProfileSheet = false },
            onSave = { viewModel.saveProfile(it) }
        )
    }

    if (showScooterSelectorSheet) {
        ScooterSelectorSheet(
            profile = uiState.profile,
            onDismiss = { showScooterSelectorSheet = false },
            onApplyScooter = { spec, year, importReminders, purchasePrice, isUsed, purchaseOdoKm ->
                viewModel.applyCatalogScooter(
                    spec = spec,
                    year = year,
                    importReminders = importReminders,
                    purchasePrice = purchasePrice,
                    isUsed = isUsed,
                    odometerAtPurchaseKm = purchaseOdoKm
                ) { added ->
                    scope.launch {
                        val msg = when {
                            isUsed -> "Saved ${spec.fullName} ($year • Used) — Day-1 checklist ready in Care"
                            importReminders && added > 0 -> "Saved ${spec.fullName} ($year) & added $added reminders"
                            importReminders -> "Saved ${spec.fullName} ($year) — reminders already up to date"
                            else -> "Saved ${spec.fullName} ($year) specs & guide"
                        }
                        snackbarHostState.showSnackbar(msg)
                    }
                }
            }
        )
    }

    if (showSpecsSheet) {
        uiState.selectedSpec?.let { spec ->
            ScooterSpecsSheet(
                spec = spec,
                year = uiState.profile.year,
                onDismiss = { showSpecsSheet = false },
                onViewMaintenanceGuide = {
                    careTab = 1
                    navigateTop(ROUTE_CARE)
                }
            )
        }
    }

    if (showEngineOilCareSheet) {
        val spec = uiState.selectedSpec
        val rec = spec?.recommendedEngineOilProduct
        if (spec != null && rec != null) {
            EngineOilCareSheet(
                spec = spec,
                recommendation = rec,
                profile = uiState.profile,
                onDismiss = { showEngineOilCareSheet = false },
                onMarkEngineOilDone = {
                    val item = spec.maintenanceGuide.firstOrNull {
                        it.title.contains("engine oil", ignoreCase = true) &&
                            !it.title.contains("strainer", ignoreCase = true)
                    }
                    if (item != null) {
                        viewModel.markGuideItemDone(item, uiState.profile.odometerKm)
                        scope.launch {
                            snackbarHostState.showSnackbar("Marked Engine Oil changed at ${uiState.profile.odometerKm.toInt()} ${uiState.profile.distanceUnit}")
                        }
                    }
                },
                onLogOilExpense = { draft ->
                    editingExpense = draft
                    showExpenseSheet = true
                }
            )
        }
    }

    if (showTransmissionCareSheet) {
        val spec = uiState.selectedSpec
        val rec = spec?.recommendedGearOilProduct
        if (spec != null && rec != null) {
            TransmissionCareSheet(
                spec = spec,
                recommendation = rec,
                profile = uiState.profile,
                onDismiss = { showTransmissionCareSheet = false },
                onMarkTransmissionDone = {
                    val item = spec.maintenanceGuide.firstOrNull {
                        it.title.contains("transmission", ignoreCase = true) ||
                            it.title.contains("gear oil", ignoreCase = true)
                    }
                    if (item != null) {
                        viewModel.markGuideItemDone(item, uiState.profile.odometerKm)
                        scope.launch {
                            snackbarHostState.showSnackbar("Marked Transmission Gear Oil changed at ${uiState.profile.odometerKm.toInt()} ${uiState.profile.distanceUnit}")
                        }
                    }
                },
                onLogOilExpense = { draft ->
                    editingExpense = draft
                    showExpenseSheet = true
                }
            )
        }
    }

    if (showCountrySheet) {
        CountryPickerSheet(
            selectedCountryCode = uiState.profile.countryCode,
            onDismiss = { showCountrySheet = false },
            onSelectCountry = { country, alsoSwitchCurrency ->
                viewModel.selectCountry(country, alsoSwitchCurrency)
            }
        )
    }

    if (showCurrencySheet) {
        CurrencyPickerSheet(
            selectedCurrencyCode = uiState.profile.currencyCode,
            onDismiss = { showCurrencySheet = false },
            onSelectCurrency = { currency ->
                viewModel.selectDefaultCurrency(currency)
            }
        )
    }
}
