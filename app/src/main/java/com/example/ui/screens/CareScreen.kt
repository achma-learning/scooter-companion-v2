package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.OilBarrel
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.rounded.Autorenew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlaylistAdd
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import com.example.data.catalog.EngineOilRecommendation
import com.example.data.catalog.GearOilRecommendation
import com.example.data.catalog.MaintenanceGuideItem
import com.example.data.catalog.ScooterSpec
import com.example.data.local.InsurancePolicy
import com.example.data.packs.ActiveModelPackState
import com.example.data.packs.DrivingLicenceCatalog
import com.example.data.local.MaintenanceCategory
import com.example.data.local.MaintenanceTask
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.BrandPhilosophiesBannerCard
import com.example.ui.components.BrandPhilosophiesSheet
import com.example.ui.components.InsurerLogoMark
import com.example.ui.components.insurerLogoRes
import com.example.ui.components.CareEvolutionTreeCard
import com.example.ui.components.CountryGuidesCard
import com.example.ui.components.CultureMotoPartnerBannerCard
import com.example.ui.components.DrivingLicenceGuideSheet
import com.example.ui.components.EmptyGarageState
import com.example.ui.components.Formatters
import com.example.ui.components.InsuranceAttestationBannerCard
import com.example.ui.components.InsuranceContinuityCard
import com.example.ui.components.InsuranceGuideSheet
import com.example.ui.components.InsuranceKeyNumbersCard
import com.example.ui.components.ModelPackStatusCard
import com.example.ui.components.MoroccoCyclomoteurEssentialsCard
import com.example.ui.components.PersonalizedCareSummaryCard
import com.example.ui.components.ScooterCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.UsedScooterBaselineCard
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.LocalInsuranceUiStrings
import com.example.ui.i18n.MaintenanceLocalizer
import com.example.ui.i18n.garageStrings
import com.example.ui.i18n.pass3Strings
import com.example.ui.i18n.pass6Strings
import com.example.ui.i18n.permisStrings
import com.example.ui.i18n.localized
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusOverdueRed
import com.example.ui.theme.StatusWarningAmber
import com.example.ui.viewmodel.InsuranceStatus
import com.example.ui.viewmodel.MaintenanceStatus
import com.example.ui.viewmodel.MilestoneState
import com.example.ui.viewmodel.PersonalizedCareItem
import com.example.ui.viewmodel.ReminderUrgency
import com.example.ui.viewmodel.ScooterUiState
import com.example.ui.viewmodel.UsedBaselineItem

@Composable
fun CareScreen(
    uiState: ScooterUiState,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onAddMaintenance: () -> Unit,
    onEditMaintenance: (MaintenanceTask) -> Unit,
    onMarkDone: (MaintenanceTask) -> Unit,
    onDeleteMaintenance: (Long) -> Unit,
    onOpenScooterSelector: () -> Unit,
    onOpenSpecs: () -> Unit,
    onOpenEngineOilCare: () -> Unit,
    onOpenTransmissionCare: () -> Unit,
    onUpdateOdometer: () -> Unit,
    onPickPurchaseDate: () -> Unit,
    onMarkGuideItemDone: (MaintenanceGuideItem) -> Unit,
    onMarkUsedBaselineDone: (UsedBaselineItem) -> Unit,
    onLoadGuideReminders: (ScooterSpec) -> Unit,
    onAddInsurance: () -> Unit,
    onEditInsurance: (InsurancePolicy) -> Unit,
    onRenewInsurance: (InsurancePolicy) -> Unit,
    onDeleteInsurance: (Long) -> Unit,
    onOpenLogbook: () -> Unit,
    onOpenDocuments: () -> Unit,
    onOpenPermis: () -> Unit,
    permisQuestionCount: Int,
    modelPackState: ActiveModelPackState = ActiveModelPackState(),
    onRefreshModelPack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = uiState.profile
    val selectedSpec = uiState.selectedSpec
    val s = LocalAppStrings.current
    val cf = LocalCareFormsStrings.current
    val gs = garageStrings
    val tabs = listOf(s.careTabTasks, s.careTabGuide, s.careTabInsurance)
    var showInsuranceGuide by remember { mutableStateOf(false) }
    var insuranceGuideInitialTab by remember { mutableIntStateOf(0) }
    var showDrivingLicenceGuide by remember { mutableStateOf(false) }
    var showBrandPhilosophies by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(bottom = 4.dp)) {
                Text(
                    text = s.careTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = s.careSubtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { index, label ->
                    val tag = when (index) {
                        0 -> "care_tab_maintenance"
                        1 -> "care_tab_guide"
                        else -> "care_tab_insurance"
                    }
                    SegmentedButton(
                        selected = selectedTab == index,
                        onClick = { onSelectTab(index) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                        modifier = Modifier.testTag(tag)
                    ) {
                        Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                val dueFromGuideCount = uiState.personalizedCareItems.count { it.state == MilestoneState.DUE_NOW }
                if (selectedSpec != null && dueFromGuideCount > 0) {
                    item {
                        ScooterCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("tasks_guide_due_banner"),
                            containerColor = StatusOverdueRed.copy(alpha = 0.09f),
                            onClick = { onSelectTab(1) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cf.guideItemsDueFmt(dueFromGuideCount),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = StatusOverdueRed
                                    )
                                    Text(
                                        text = cf.basedOnOdoGuideFmt(
                                            Formatters.odometer(profile.odometerKm, profile.distanceUnit),
                                            selectedSpec.fullName
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = s.viewGuideBtn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                item {
                    DetailLinkCard(
                        icon = Icons.Outlined.History,
                        title = gs.logbookTitle,
                        subtitle = if (uiState.serviceRecords.isEmpty()) gs.logbookSub else {
                            "${gs.logbookCountFmt(uiState.serviceRecords.size)} • " +
                                Formatters.currency(uiState.totalServiceSpend, profile.currencySymbol)
                        },
                        testTag = "care_logbook_card",
                        onClick = onOpenLogbook
                    )
                }
                if (uiState.usedBaselineChecklist.isNotEmpty()) {
                    item {
                        UsedScooterBaselineCard(
                            uiState = uiState,
                            onMarkItemChecked = onMarkUsedBaselineDone
                        )
                    }
                }
                if (selectedSpec?.isElectric == true) {
                    item {
                        EvBatteryCareCard(spec = selectedSpec)
                    }
                } else {
                    selectedSpec?.recommendedEngineOilProduct?.let { rec ->
                        item {
                            EngineOilBannerCard(
                                recommendation = rec,
                                onClick = onOpenEngineOilCare
                            )
                        }
                    }
                    selectedSpec?.recommendedGearOilProduct?.let { rec ->
                        item {
                            TransmissionOilBannerCard(
                                recommendation = rec,
                                onClick = onOpenTransmissionCare
                            )
                        }
                    }
                }
                if (uiState.maintenanceStatuses.isEmpty()) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        EmptyGarageState(
                            title = cf.noRemindersTitle,
                            body = cf.noRemindersBody,
                            actionLabel = cf.addMaintTaskBtn,
                            onAction = onAddMaintenance,
                            actionTag = "empty_add_maintenance_button"
                        )
                    }
                } else {
                    items(uiState.maintenanceStatuses, key = { it.task.id }) { status ->
                        val isTransmissionTask = status.task.title.contains("transmission", ignoreCase = true) ||
                            status.task.title.contains("gear oil", ignoreCase = true)
                        val isEngineOilTask = status.task.title.contains("engine oil", ignoreCase = true) &&
                            !status.task.title.contains("strainer", ignoreCase = true) &&
                            !isTransmissionTask
                        MaintenanceCard(
                            status = status,
                            distanceUnit = profile.distanceUnit,
                            currencySymbol = profile.currencySymbol,
                            recommendedEngineOil = if (isEngineOilTask) selectedSpec?.recommendedEngineOilProduct else null,
                            recommendedOil = if (isTransmissionTask) selectedSpec?.recommendedGearOilProduct else null,
                            onOpenEngineOilCare = onOpenEngineOilCare,
                            onOpenTransmissionCare = onOpenTransmissionCare,
                            onClick = { onEditMaintenance(status.task) },
                            onMarkDone = { onMarkDone(status.task) },
                            onDelete = { onDeleteMaintenance(status.task.id) }
                        )
                    }
                }
                item {
                    Spacer(Modifier.height(4.dp))
                    CultureMotoPartnerBannerCard(
                        selectedSpec = selectedSpec,
                        odometerKm = profile.odometerKm,
                        testTagPrefix = "care_culture_moto"
                    )
                }
            }

            1 -> {
                if (selectedSpec == null) {
                    item {
                        Spacer(Modifier.height(8.dp))
                        EmptyGarageState(
                            title = cf.chooseModelTitle,
                            body = cf.chooseModelBody,
                            actionLabel = cf.selectBrandModelBtn,
                            onAction = onOpenScooterSelector,
                            actionTag = "guide_select_scooter_button"
                        )
                    }
                } else {
                    val personalizedByTitle = uiState.personalizedCareItems.associateBy { it.guideItem.title }
                    item {
                        SelectedScooterHeaderCard(
                            spec = selectedSpec,
                            year = profile.year,
                            onOpenSpecs = onOpenSpecs
                        )
                    }
                    item {
                        PersonalizedCareSummaryCard(
                            uiState = uiState,
                            onUpdateOdometer = onUpdateOdometer,
                            onPickPurchaseDate = onPickPurchaseDate,
                            onMarkItemDone = onMarkGuideItemDone
                        )
                    }
                    item {
                        TechnicalSpecsCard(spec = selectedSpec)
                    }
                    item {
                        ModelPackStatusCard(
                            modelPackState = modelPackState,
                            onRefresh = onRefreshModelPack
                        )
                    }
                    if (selectedSpec.isElectric) {
                        item {
                            EvBatteryCareCard(spec = selectedSpec)
                        }
                    } else if (selectedSpec.recommendedEngineOilProduct == null && selectedSpec.recommendedGearOilProduct == null) {
                        item {
                            OilTransmissionDefaultRuleCard(spec = selectedSpec)
                        }
                    }
                    item {
                        MaintenanceGuideHeaderCard(
                            spec = selectedSpec,
                            onLoadAll = { onLoadGuideReminders(selectedSpec) }
                        )
                    }
                    items(selectedSpec.maintenanceGuide, key = { "${selectedSpec.id}_${it.title}" }) { item ->
                        val isTransmissionItem = item.title.contains("transmission", ignoreCase = true) ||
                            item.title.contains("gear oil", ignoreCase = true)
                        val isEngineOilItem = item.title.contains("engine oil", ignoreCase = true) &&
                            !item.title.contains("strainer", ignoreCase = true) &&
                            !isTransmissionItem
                        GuideScheduleItemCard(
                            item = item,
                            distanceUnit = profile.distanceUnit,
                            personalized = personalizedByTitle[item.title],
                            recommendedEngineOil = if (isEngineOilItem) selectedSpec.recommendedEngineOilProduct else null,
                            recommendedOil = if (isTransmissionItem) selectedSpec.recommendedGearOilProduct else null,
                            onOpenEngineOilCare = onOpenEngineOilCare,
                            onOpenTransmissionCare = onOpenTransmissionCare
                        )
                    }
                    item {
                        CareEvolutionTreeCard(
                            nodes = uiState.careEvolutionTree,
                            modelName = selectedSpec.fullName,
                            distanceUnit = profile.distanceUnit,
                            scooterAgeDays = uiState.scooterAgeDays
                        )
                    }
                }
                item {
                    MoroccoCyclomoteurEssentialsCard(
                        selectedSpec = selectedSpec
                    )
                }
                item {
                    BrandPhilosophiesBannerCard(
                        onClick = { showBrandPhilosophies = true }
                    )
                }
            }

            else -> {
                item {
                    InsuranceAttestationBannerCard(
                        onOpenGuide = { tab ->
                            insuranceGuideInitialTab = tab
                            showInsuranceGuide = true
                        }
                    )
                }
                if (uiState.insuranceStatuses.isEmpty()) {
                    item {
                        EmptyGarageState(
                            title = cf.noInsuranceTitle,
                            body = cf.noInsuranceBody,
                            actionLabel = cf.addInsuranceBtn,
                            onAction = onAddInsurance,
                            actionTag = "empty_add_insurance_button"
                        )
                    }
                } else {
                    val soonest = uiState.currentInsurance
                    if (soonest != null) {
                        item {
                            InsuranceContinuityCard(status = soonest)
                        }
                    }
                    val (past, active) = uiState.insuranceStatuses.partition { it.isHistory }
                    items(active, key = { it.policy.id }) { status ->
                        InsuranceCard(
                            status = status,
                            currencySymbol = profile.currencySymbol,
                            onClick = { onEditInsurance(status.policy) },
                            onRenew = { onRenewInsurance(status.policy) },
                            onDelete = { onDeleteInsurance(status.policy.id) }
                        )
                    }
                    if (past.isNotEmpty()) {
                        item { SectionHeader(title = "${gs.pastContracts} (${past.size})") }
                        items(past, key = { it.policy.id }) { status ->
                            InsuranceCard(
                                status = status,
                                currencySymbol = profile.currencySymbol,
                                onClick = { onEditInsurance(status.policy) },
                                onRenew = null,
                                onDelete = { onDeleteInsurance(status.policy.id) }
                            )
                        }
                    }
                }
                item {
                    DetailLinkCard(
                        icon = Icons.Outlined.Description,
                        title = gs.documentsTitle,
                        subtitle = gs.documentsSub,
                        testTag = "care_documents_card",
                        onClick = onOpenDocuments
                    )
                }
                // The exam, its rules and its sources are Moroccan.
                if (profile.countryCode == DrivingLicenceCatalog.BUNDLED_COUNTRY_CODE) {
                    item {
                        DetailLinkCard(
                            icon = Icons.Outlined.School,
                            title = permisStrings.title,
                            subtitle = permisStrings.cardSubFmt(permisQuestionCount),
                            testTag = "care_permis_card",
                            onClick = onOpenPermis
                        )
                    }
                }
                item {
                    CountryGuidesCard(
                        countryCode = profile.countryCode,
                        selectedSpec = selectedSpec,
                        onOpenMoroccoGuide = { showDrivingLicenceGuide = true }
                    )
                }
                item {
                    InsuranceKeyNumbersCard(
                        onOpenGuide = { tab ->
                            insuranceGuideInitialTab = tab
                            showInsuranceGuide = true
                        }
                    )
                }
            }
        }
    }

    if (showInsuranceGuide) {
        InsuranceGuideSheet(
            initialTab = insuranceGuideInitialTab,
            scooterYear = profile.year,
            purchasePrice = profile.purchasePrice,
            currencySymbol = profile.currencySymbol,
            onDismiss = { showInsuranceGuide = false }
        )
    }

    if (showDrivingLicenceGuide) {
        DrivingLicenceGuideSheet(
            selectedEngineCc = selectedSpec?.engineCc,
            isElectric = selectedSpec?.isElectric == true,
            motorPowerKw = selectedSpec?.motorPowerKw,
            onDismiss = { showDrivingLicenceGuide = false }
        )
    }

    if (showBrandPhilosophies) {
        BrandPhilosophiesSheet(
            onDismiss = { showBrandPhilosophies = false }
        )
    }
}

@Composable
private fun SelectedScooterHeaderCard(
    spec: ScooterSpec,
    year: Int,
    onOpenSpecs: () -> Unit
) {
    val cf = LocalCareFormsStrings.current
    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guide_selected_scooter_card"),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        onClick = onOpenSpecs
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BrandLogoMark(
                brand = spec.brand,
                size = 46.dp,
                circular = false
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${spec.fullName} ($year)",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val lang = LocalAppStrings.current.language
                Text(
                    text = cf.changeModelPowerInSettingsFmt(
                        spec.shortPowerLabel,
                        MaintenanceLocalizer.localizeCooling(spec.cooling, lang)
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            FilledTonalButton(
                onClick = onOpenSpecs,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("guide_view_specs_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(LocalAppStrings.current.specsBtn)
            }
        }
    }
}

@Composable
private fun TechnicalSpecsCard(spec: ScooterSpec) {
    val cf = LocalCareFormsStrings.current
    val hasFooterNotes = spec.notes.isNotBlank() || spec.passportScheduleNote.isNotBlank()
    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guide_specs_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cf.techSpecsTitle,
                    style = MaterialTheme.typography.titleMedium
                )
                if (spec.sourceLabel.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = cf.manualDataBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            if (spec.sourceLabel.isNotBlank()) {
                Text(
                    text = spec.sourceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            val lang = LocalAppStrings.current.language
            if (spec.isElectric) {
                SpecDetailRow(cf.specMotor, "${spec.shortPowerLabel} • ${MaintenanceLocalizer.localizeCooling(spec.cooling, lang)}")
                if (spec.batteryPackSummary.isNotBlank()) {
                    SpecDetailRow(cf.specBatteryPack, spec.batteryPackSummary)
                }
                if (spec.batteryChemistry.isNotBlank()) {
                    SpecDetailRow(cf.specBatteryChemistry, spec.batteryChemistry)
                }
                spec.estimatedRangeKm?.let { range ->
                    SpecDetailRow(cf.specEstimatedRange, "~$range km")
                }
                if (spec.chargeTimeHours.isNotBlank()) {
                    SpecDetailRow(cf.specChargeTime, spec.chargeTimeHours)
                }
                spec.maxSpeedKmh?.let { maxSpd ->
                    SpecDetailRow(cf.specMaxSpeed, "$maxSpd km/h")
                }
                if (spec.fuelRecommendation.isNotBlank()) {
                    SpecDetailRow(cf.specHomeChargeCost, spec.fuelRecommendation)
                }
            } else {
                SpecDetailRow(cf.specTank, "${spec.tankCapacityLiters} L")
                if (spec.fuelRecommendation.isNotBlank()) {
                    SpecDetailRow(cf.specFuelType, spec.fuelRecommendation)
                }
                SpecDetailRow(cf.specEngineOilCap, spec.engineOilCapacity)
                SpecDetailRow(cf.specEngineOilSpec, spec.engineOilSpec)
                SpecDetailRow(cf.specGearOil, spec.gearOilSpec)
                SpecDetailRow(cf.specSparkPlug, spec.sparkPlug)
            }
            SpecDetailRow(cf.specFrontTire, spec.frontTireSize)
            SpecDetailRow(cf.specRearTire, spec.rearTireSize)
            SpecDetailRow(cf.specTirePressure, spec.tirePressureNote)
            if (spec.powerTorque.isNotBlank()) {
                SpecDetailRow(cf.specPowerTorque, spec.powerTorque)
            }
            if (!spec.isElectric && spec.batterySpec.isNotBlank()) {
                SpecDetailRow(cf.specBattery, spec.batterySpec)
            }
            if (spec.fuseSpec.isNotBlank()) {
                SpecDetailRow(cf.specFuse, spec.fuseSpec)
            }
            if (spec.dimensionsWeight.isNotBlank()) {
                SpecDetailRow(cf.specDimensions, spec.dimensionsWeight)
            }
            SpecDetailRow(cf.specBrakeFluid, spec.brakeFluidSpec, showDivider = hasFooterNotes)
            if (spec.passportScheduleNote.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = spec.passportScheduleNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            if (spec.notes.isNotBlank()) {
                Text(
                    text = spec.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun SpecDetailRow(label: String, value: String, showDivider: Boolean = true) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.42f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(0.58f)
            )
        }
        if (showDivider) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        }
    }
}

@Composable
private fun MaintenanceGuideHeaderCard(
    spec: ScooterSpec,
    onLoadAll: () -> Unit
) {
    val cf = LocalCareFormsStrings.current
    ScooterCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.MenuBook,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cf.maintGuideTitleFmt(spec.maintenanceGuide.size),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = cf.maintGuideSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(
                onClick = onLoadAll,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("guide_load_reminders_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlaylistAdd,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text(cf.loadGuideBtn)
            }
        }
    }
}

@Composable
private fun EngineOilBannerCard(
    recommendation: EngineOilRecommendation,
    onClick: () -> Unit
) {
    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("care_engine_oil_rec_card"),
        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.secondary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.WaterDrop,
                    contentDescription = "Recommended engine oil",
                    tint = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.size(21.dp)
                )
            }
            val cf = LocalCareFormsStrings.current
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cf.engineOilCareTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${cf.recPrefix} ${recommendation.productName} • ${cf.fillPrefix} ${recommendation.changeVolumeMl} ml • ~${recommendation.approxPriceMad.toInt()} MAD",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open engine oil care guide",
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun EvBatteryCareCard(spec: ScooterSpec) {
    val cf = LocalCareFormsStrings.current
    val p3 = pass3Strings
    val packKwh = spec.batteryEnergyKwh
    val oneeCostMad = packKwh?.let { it * 1.40 }
    val oneePer100KmMad = spec.estimatedOneeCostPer100KmMad
    val chemistryTip = when {
        spec.batteryChemistry.contains("sodium", ignoreCase = true) -> cf.evChemistryTipSodium
        spec.batteryChemistry.contains("graphene", ignoreCase = true) -> cf.evChemistryTipGraphene
        else -> cf.evChemistryTipLithium
    }

    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("care_ev_battery_card"),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = cf.evBatteryCareTitle,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cf.evBatteryCareBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = cf.evBatteryCareTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = cf.evSocRuleTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = cf.evSocRuleBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = cf.evHeatRuleTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = cf.evHeatRuleBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = p3.evStorageRuleTitle,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = p3.evStorageRuleBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (packKwh != null && oneeCostMad != null) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = cf.evOneeCostTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = cf.evOneeCostBodyFmt(
                                    String.format(java.util.Locale.US, "%.2f kWh", packKwh),
                                    String.format(java.util.Locale.US, "%.1f", oneeCostMad),
                                    (spec.estimatedRangeKm ?: 80).toString()
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (oneePer100KmMad != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("care_ev_vs_50cc_comparison")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = p3.evVsThermalTitle,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = p3.evVsThermalFmt(
                                                String.format(java.util.Locale.US, "%.1f", oneePer100KmMad),
                                                "36"
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Text(
                        text = "${cf.evChemistryTipLabel} (${spec.batteryChemistry.ifBlank { "EV" }}): $chemistryTip",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun OilTransmissionDefaultRuleCard(spec: ScooterSpec) {
    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("care_non_kymco_oil_rule_card"),
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.WaterDrop,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = LocalCareFormsStrings.current.oilTransRuleTitle,
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Text(
                text = spec.oilAndTransmissionSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TransmissionOilBannerCard(
    recommendation: GearOilRecommendation,
    onClick: () -> Unit
) {
    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("care_transmission_rec_card"),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.OilBarrel,
                    contentDescription = "Recommended transmission oil",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }
            val cf = LocalCareFormsStrings.current
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = cf.transmissionOilCareTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${cf.recPrefix} ${recommendation.productName} • ${cf.fillPrefix} ${recommendation.changeVolumeMl} ml • ~${recommendation.approxPriceMad.toInt()} MAD",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = "Open transmission care guide",
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun GuideScheduleItemCard(
    item: MaintenanceGuideItem,
    distanceUnit: String,
    personalized: PersonalizedCareItem? = null,
    recommendedEngineOil: EngineOilRecommendation? = null,
    recommendedOil: GearOilRecommendation? = null,
    onOpenEngineOilCare: () -> Unit = {},
    onOpenTransmissionCare: () -> Unit = {}
) {
    val lang = LocalAppStrings.current.language
    val stateColor = when (personalized?.state) {
        MilestoneState.DUE_NOW -> StatusOverdueRed
        MilestoneState.DUE_SOON -> StatusWarningAmber
        else -> MaterialTheme.colorScheme.secondaryContainer
    }
    ScooterCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = MaintenanceLocalizer.localizeTaskTitle(item.title, lang),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.size(8.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (personalized?.state == MilestoneState.DUE_NOW || personalized?.state == MilestoneState.DUE_SOON) {
                        stateColor.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    }
                ) {
                    Text(
                        text = MaintenanceLocalizer.localizeAction(item.action, lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (personalized?.state == MilestoneState.DUE_NOW || personalized?.state == MilestoneState.DUE_SOON) {
                            stateColor
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            val cf = LocalCareFormsStrings.current
            val intervalText = buildString {
                item.intervalKm?.let { append("${cf.everyPrefix} ${it.toInt()} $distanceUnit") }
                if (item.intervalKm != null && item.intervalDays != null) append(cf.orConnector)
                item.intervalDays?.let { append(cf.everyDaysFmt(it)) }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (intervalText.isNotBlank()) {
                    Text(
                        text = intervalText,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                personalized?.let {
                    Text(
                        text = MaintenanceLocalizer.localizeTriggerSummary(it, distanceUnit, lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = when (it.state) {
                            MilestoneState.DUE_NOW -> StatusOverdueRed
                            MilestoneState.DUE_SOON -> StatusWarningAmber
                            else -> StatusOkGreen
                        }
                    )
                }
            }
            Text(
                text = MaintenanceLocalizer.localizeGuideDetails(item.details, lang),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            recommendedEngineOil?.let { rec ->
                Surface(
                    onClick = onOpenEngineOilCare,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .testTag("guide_engine_oil_rec_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        val cf = LocalCareFormsStrings.current
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${cf.recPrefix} ${rec.productName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "JASO MB • ${cf.fillPrefix} ${rec.changeVolumeMl} ml • ~${rec.approxPriceMad.toInt()} MAD • ${cf.tapForSteps}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open engine oil care",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
            recommendedOil?.let { rec ->
                Surface(
                    onClick = onOpenTransmissionCare,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .testTag("guide_transmission_rec_button")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OilBarrel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        val cf = LocalCareFormsStrings.current
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${cf.recPrefix} ${rec.productName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "${cf.fillPrefix} ${rec.changeVolumeMl} ml • ~${rec.approxPriceMad.toInt()} MAD • ${cf.tapForSteps}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open transmission care",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MaintenanceCard(
    status: MaintenanceStatus,
    distanceUnit: String,
    currencySymbol: String,
    recommendedEngineOil: EngineOilRecommendation? = null,
    recommendedOil: GearOilRecommendation? = null,
    onOpenEngineOilCare: () -> Unit = {},
    onOpenTransmissionCare: () -> Unit = {},
    onClick: () -> Unit,
    onMarkDone: () -> Unit,
    onDelete: () -> Unit
) {
    val task = status.task
    val xs = LocalExtraStrings.current
    val cf = LocalCareFormsStrings.current
    val s = LocalAppStrings.current
    val statusColor = when (status.urgency) {
        ReminderUrgency.OVERDUE -> StatusOverdueRed
        ReminderUrgency.DUE_SOON -> StatusWarningAmber
        ReminderUrgency.OK -> StatusOkGreen
    }
    val statusLabel = when {
        status.urgency == ReminderUrgency.OVERDUE -> xs.overdue
        status.remainingKm != null && status.remainingKm >= 0 -> xs.distanceLeftFmt(status.remainingKm.toInt(), distanceUnit)
        status.remainingDays != null -> xs.daysShortLeftFmt(status.remainingDays)
        else -> xs.onTrack
    }

    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("maintenance_card_${task.id}"),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(statusColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Build,
                        contentDescription = task.title,
                        tint = statusColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    val lang = s.language
                    val p6 = pass6Strings
                    val locTitle = MaintenanceLocalizer.localizeTaskTitle(task.title, lang)
                    Text(
                        text = locTitle,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${MaintenanceCategory.fromName(task.category).localized(xs)} • ${cf.lastPrefix} ${Formatters.odometer(task.lastServiceKm, distanceUnit)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(urgency = status.urgency, label = statusLabel)
            }

            LinearProgressIndicator(
                progress = { status.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = statusColor,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                strokeCap = StrokeCap.Round
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val p6Days = pass6Strings.dayUnitShort
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = buildString {
                            task.intervalKm?.let { append("${cf.everyPrefix} ${it.toInt()} $distanceUnit") }
                            if (task.intervalKm != null && task.intervalDays != null) append(cf.orConnector)
                            task.intervalDays?.let { append("$it $p6Days") }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    task.estimatedCost?.let {
                        Text(
                            text = "${cf.estPrefix} ${Formatters.currency(it, currencySymbol)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(
                        onClick = onMarkDone,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("mark_done_${task.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(s.doneBtn)
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete maintenance task",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            recommendedEngineOil?.let { rec ->
                Surface(
                    onClick = onOpenEngineOilCare,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_engine_oil_rec_${task.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WaterDrop,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${cf.recShortPrefix} ${rec.productName} • ${cf.fillPrefix} ${rec.changeVolumeMl} ml • ~${rec.approxPriceMad.toInt()} MAD",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open engine oil care",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            recommendedOil?.let { rec ->
                Surface(
                    onClick = onOpenTransmissionCare,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_transmission_rec_${task.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.OilBarrel,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${cf.recShortPrefix} ${rec.productName} • ${cf.fillPrefix} ${rec.changeVolumeMl} ml • ~${rec.approxPriceMad.toInt()} MAD",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open transmission care",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsuranceCard(
    status: InsuranceStatus,
    currencySymbol: String,
    onClick: () -> Unit,
    /** Null for a past contract: it is kept for its cost, not to be renewed. */
    onRenew: (() -> Unit)?,
    onDelete: () -> Unit
) {
    val policy = status.policy
    val s = LocalAppStrings.current
    val ins = LocalInsuranceUiStrings.current
    val statusColor = when (status.urgency) {
        ReminderUrgency.OVERDUE -> StatusOverdueRed
        ReminderUrgency.DUE_SOON -> StatusWarningAmber
        ReminderUrgency.OK -> StatusOkGreen
    }
    val statusLabel = when {
        status.isHistory -> garageStrings.pastContract
        status.daysRemaining < 0 -> s.expiredDaysAgoFmt(-status.daysRemaining)
        status.daysRemaining == 0 -> s.expiresToday
        else -> ins.remainingShortFmt(status.daysRemaining)
    }

    ScooterCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("insurance_card_${policy.id}"),
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (insurerLogoRes(policy.provider) != null) {
                    InsurerLogoMark(
                        shortName = policy.provider,
                        size = 44.dp
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(statusColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = policy.provider,
                            tint = statusColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = policy.provider,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(policy.coverageType)
                            if (policy.policyNumber.isNotBlank()) {
                                append(" • #${policy.policyNumber}")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                StatusPill(urgency = status.urgency, label = statusLabel)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${s.expiresOnPrefix} ${Formatters.date(policy.expiryDate)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${ins.premiumPrefix}: ${Formatters.currency(policy.premiumAmount, currencySymbol)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onRenew != null) {
                        FilledTonalButton(
                            onClick = onRenew,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("renew_insurance_${policy.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Autorenew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.size(6.dp))
                            Text(s.renewBtn)
                        }
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = "Delete insurance policy",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            if (policy.notes.isNotBlank()) {
                Text(
                    text = policy.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
