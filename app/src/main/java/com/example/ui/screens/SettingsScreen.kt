package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.TwoWheeler
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudBackupUiState
import com.example.data.fuel.CountryCatalog
import com.example.ui.components.AppUpdatesCard
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.CloudBackupCard
import com.example.ui.components.CountryGuidesCard
import com.example.ui.components.DrivingLicenceGuideSheet
import com.example.ui.components.Formatters
import com.example.ui.components.InsuranceGuideSheet
import com.example.ui.components.LiveFuelPriceCard
import com.example.ui.components.ScooterCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.garageStrings
import com.example.ui.i18n.shownModel
import com.example.ui.i18n.shownName
import com.example.ui.viewmodel.ScooterUiState

@Composable
fun SettingsScreen(
    uiState: ScooterUiState,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onOpenScooterSelector: () -> Unit,
    onUpdateOdometer: () -> Unit,
    onPickPurchaseDate: () -> Unit,
    onChangeCountry: () -> Unit,
    onChangeCurrency: () -> Unit,
    onRefreshFuelPrice: () -> Unit,
    onChangeTheme: (String) -> Unit,
    currentLanguage: AppLanguage,
    onChangeLanguage: (AppLanguage) -> Unit,
    onBuildExportText: () -> String,
    onBuildJsonBackup: (suspend () -> String)? = null,
    onImportBackup: (() -> Unit)? = null,
    cloudBackupState: CloudBackupUiState = CloudBackupUiState(),
    onCloudSignIn: () -> Unit = {},
    onCloudSignOut: () -> Unit = {},
    onCloudBackupNow: () -> Unit = {},
    onCloudRequestRestore: () -> Unit = {},
    onCloudConfirmRestore: () -> Unit = {},
    onCloudDismissRestore: () -> Unit = {},
    onCloudToggleAutoBackup: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val xs = LocalExtraStrings.current
    val lang = s.language
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val profile = uiState.profile
    val country = remember(profile.countryCode) { CountryCatalog.countryByCode(profile.countryCode) }
    val currency = remember(profile.currencyCode) { CountryCatalog.currencyByCode(profile.currencyCode) }
    val themeOptions = listOf("system" to s.themeSystem, "light" to s.themeLight, "dark" to s.themeDark)
    var showDrivingLicenceGuide by remember { mutableStateOf(false) }
    var showInsuranceGuide by remember { mutableStateOf(false) }
    var remindersEnabled by remember {
        mutableStateOf(com.example.data.reminders.ReminderScheduler.isEnabled(context))
    }
    var backupFeedback by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            remindersEnabled = true
            com.example.data.reminders.ReminderScheduler.setEnabled(context, true)
        }
    }

    val createBackupLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null && onBuildJsonBackup != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        val json = onBuildJsonBackup()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Cannot write to file")
                    }
                }
                backupFeedback = if (result.isSuccess) {
                    when (lang) {
                        AppLanguage.EN -> "JSON backup saved successfully."
                        AppLanguage.FR -> "Sauvegarde JSON enregistrée avec succès."
                        AppLanguage.AR -> "تم حفظ النسخة الاحتياطية (JSON) بنجاح."
                    }
                } else {
                    when (lang) {
                        AppLanguage.EN -> "Could not save backup file."
                        AppLanguage.FR -> "Impossible d'enregistrer le fichier de sauvegarde."
                        AppLanguage.AR -> "تعذر حفظ ملف النسخة الاحتياطية."
                    }
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Navigate back"
                    )
                }
                Text(
                    text = s.settingsTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Vehicle Profile Card
        item {
            ScooterCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = onEditProfile
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TwoWheeler,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.shownName(), style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${profile.shownModel()} • ${profile.year}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "${profile.currencyCode} (${profile.currencySymbol}) • ${profile.distanceUnit} • ${profile.volumeUnit} • ${xs.tankPrefix} ${profile.tankCapacityLiters} ${profile.volumeUnit}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit scooter profile",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Brand / Model / Year Catalog Selector Card (Michelin-style flow)
        item {
            val selectedSpec = uiState.selectedSpec
            ScooterCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_scooter_selector_row"),
                onClick = onOpenScooterSelector
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (selectedSpec != null) {
                        BrandLogoMark(
                            brand = selectedSpec.brand,
                            size = 44.dp,
                            circular = false
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TwoWheeler,
                                contentDescription = "Choose scooter model",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.brandModelYear,
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (selectedSpec != null) {
                                "${selectedSpec.fullName} (${profile.year}) • ${selectedSpec.shortPowerLabel}"
                            } else {
                                xs.pickModelHint
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = onOpenScooterSelector,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("settings_select_specs_button")
                    ) {
                        Text(if (selectedSpec == null) s.selectSpecsBtn else s.changeBtn)
                    }
                }
            }
        }

        // Personalization Card: Purchase Date / Date de mise en circulation + Odometer
        item {
            ScooterCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = s.personalizeMaintenance,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onPickPurchaseDate)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("settings_purchase_date_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.purchaseDateLabel, style = MaterialTheme.typography.titleSmall)
                            val dateMillis = profile.purchaseDateMillis
                            val ageDays = uiState.scooterAgeDays
                            Text(
                                text = if (dateMillis != null && ageDays != null) {
                                    "${Formatters.date(dateMillis)} • ${xs.agePrefix} ${com.example.ui.viewmodel.ScooterUiState.formatShortDays(ageDays)}"
                                } else {
                                    xs.setPurchaseDateHint
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Set purchase date",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onUpdateOdometer)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("settings_odometer_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Speed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.currentOdometer, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = Formatters.odometer(profile.odometerKm, profile.distanceUnit),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Update odometer",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Region & Default Currency Card
        item {
            ScooterCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = s.regionAndCurrency,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 6.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onChangeCountry)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("settings_country_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.currentCountry, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${country.flag} ${country.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Change country",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onChangeCurrency)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("settings_currency_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CurrencyExchange,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.defaultCurrency, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${currency.code} (${currency.symbol}) — ${currency.name}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Change default currency",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Live Fuel / Essence Price Check
        item {
            LiveFuelPriceCard(
                uiState = uiState,
                onChangeCountry = onChangeCountry,
                onChangeCurrency = onChangeCurrency,
                onRefresh = onRefreshFuelPrice
            )
        }

        // Country Guides & On-Demand Community Packs (Country + Selected Scooter)
        item {
            CountryGuidesCard(
                countryCode = profile.countryCode,
                selectedSpec = uiState.selectedSpec,
                onOpenMoroccoGuide = { showDrivingLicenceGuide = true },
                onOpenInsuranceGuide = { showInsuranceGuide = true }
            )
        }

        // Language Selector (English / Français / العربية)
        item {
            ScooterCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text(s.languageSectionTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = s.languageSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        AppLanguage.entries.forEachIndexed { index, lang ->
                            SegmentedButton(
                                selected = currentLanguage == lang,
                                onClick = { onChangeLanguage(lang) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = AppLanguage.entries.size
                                ),
                                modifier = Modifier.testTag("lang_${lang.code}")
                            ) {
                                Text(lang.nativeName, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Theme Selector
        item {
            ScooterCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(s.appearanceTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        themeOptions.forEachIndexed { index, (value, label) ->
                            SegmentedButton(
                                selected = profile.themeMode == value,
                                onClick = { onChangeTheme(value) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = themeOptions.size),
                                modifier = Modifier.testTag("theme_$value")
                            ) {
                                Text(label)
                            }
                        }
                    }
                }
            }
        }

        // Offline Data Stats & Export Backup
        item {
            ScooterCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(s.localGarageSummary, style = MaterialTheme.typography.titleMedium)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(xs.fuelFillUpsCount, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${uiState.rawFuelLogs.size}", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(xs.expensesCount, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${uiState.expenses.size}", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(xs.maintenanceRemindersCount, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${uiState.maintenanceStatuses.size}", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(xs.insurancePoliciesCount, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${uiState.insuranceStatuses.size}", style = MaterialTheme.typography.titleSmall)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(xs.totalTrackedSpend, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            Formatters.currency(uiState.totalAllSpend, profile.currencySymbol),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(garageStrings.logbookTitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${uiState.serviceRecords.size}", style = MaterialTheme.typography.titleSmall)
                    }
                    if (onBuildJsonBackup != null && onImportBackup != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    backupFeedback = null
                                    createBackupLauncher.launch("scooter-companion-backup.json")
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("export_json_backup_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.size(6.dp))
                                Text(
                                    when (lang) {
                                        AppLanguage.EN -> "Export JSON"
                                        AppLanguage.FR -> "Exporter JSON"
                                        AppLanguage.AR -> "تصدير JSON"
                                    }
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    backupFeedback = null
                                    onImportBackup()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("restore_json_backup_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.FileUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.size(6.dp))
                                Text(
                                    when (lang) {
                                        AppLanguage.EN -> "Restore JSON"
                                        AppLanguage.FR -> "Restaurer JSON"
                                        AppLanguage.AR -> "استعادة JSON"
                                    }
                                )
                            }
                        }
                        Text(
                            text = garageStrings.importBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        backupFeedback?.let { msg ->
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Button(
                        onClick = {
                            val summary = onBuildExportText()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Scooter Companion Backup")
                                putExtra(Intent.EXTRA_TEXT, summary)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, xs.shareBackupChooser))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("export_backup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(s.shareBackupSummary)
                    }
                }
            }
        }

        // Optional Google Account & Cloud Backup (right alongside Local JSON Backup)
        item {
            CloudBackupCard(
                cloudState = cloudBackupState,
                currentRecordCount = uiState.run {
                    rawFuelLogs.size + expenses.size + insuranceStatuses.size + serviceRecords.size + documents.size
                },
                onSignIn = onCloudSignIn,
                onSignOut = onCloudSignOut,
                onBackupNow = onCloudBackupNow,
                onRequestRestore = onCloudRequestRestore,
                onConfirmRestore = onCloudConfirmRestore,
                onDismissRestore = onCloudDismissRestore,
                onToggleAutoBackup = onCloudToggleAutoBackup
            )
        }

        // Daily Background Reminder Notifications
        item {
            ScooterCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when (lang) {
                                AppLanguage.EN -> "Daily Care Reminders"
                                AppLanguage.FR -> "Rappels quotidiens"
                                AppLanguage.AR -> "تذكيرات الصيانة اليومية"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = when (lang) {
                                AppLanguage.EN -> "Notify at 9:00 AM when service is overdue or insurance is expiring"
                                AppLanguage.FR -> "Notification à 9h00 si un entretien est en retard ou l'assurance expire"
                                AppLanguage.AR -> "إشعار يومي الساعة 9 صباحًا عند تأخر الصيانة أو قرب انتهاء التأمين"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                remindersEnabled = enable
                                com.example.data.reminders.ReminderScheduler.setEnabled(context, enable)
                            }
                        },
                        modifier = Modifier.testTag("daily_reminders_switch")
                    )
                }
            }
        }

        // App Updates (Installed version + Release & Play Store check)
        item {
            AppUpdatesCard()
        }

        // Offline Privacy Notice
        item {
            ScooterCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(s.localFirstPrivacy, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = xs.privacyBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showDrivingLicenceGuide) {
        DrivingLicenceGuideSheet(
            selectedEngineCc = uiState.selectedSpec?.engineCc,
            isElectric = uiState.selectedSpec?.isElectric == true,
            motorPowerKw = uiState.selectedSpec?.motorPowerKw,
            onDismiss = { showDrivingLicenceGuide = false }
        )
    }

    if (showInsuranceGuide) {
        InsuranceGuideSheet(
            initialTab = 0,
            scooterYear = profile.year,
            purchasePrice = profile.purchasePrice,
            currencySymbol = profile.currencySymbol,
            onDismiss = { showInsuranceGuide = false }
        )
    }
}
