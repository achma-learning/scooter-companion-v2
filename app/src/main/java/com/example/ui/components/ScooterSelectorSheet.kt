package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.text.input.KeyboardType
import com.example.ui.theme.StatusWarningAmber
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ScooterBrand
import com.example.data.catalog.ScooterCatalog
import com.example.data.catalog.ScooterSpec
import com.example.data.local.ScooterProfile
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.pass3Strings

private enum class SelectorStep(val index: Int, val label: String) {
    BRAND(0, "Brand"),
    MODEL(1, "Model"),
    YEAR(2, "Year"),
    CONFIRM(3, "Specs")
}

private enum class CatalogSegmentFilter {
    ALL,
    CC_50,
    ELECTRIC_4KW,
    CC_125_PLUS;

    fun matches(spec: ScooterSpec): Boolean = when (this) {
        ALL -> true
        CC_50 -> !spec.isElectric && spec.engineCc in 1..50
        ELECTRIC_4KW -> spec.isElectric && (spec.motorPowerKw ?: 0.0) <= 4.0
        CC_125_PLUS -> !spec.isElectric && spec.engineCc > 50
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScooterSelectorSheet(
    profile: ScooterProfile,
    onDismiss: () -> Unit,
    onApplyScooter: (
        spec: ScooterSpec,
        year: Int,
        importReminders: Boolean,
        purchasePrice: Double?,
        isUsed: Boolean,
        odometerAtPurchaseKm: Double?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val xs = LocalExtraStrings.current
    val cf = LocalCareFormsStrings.current
    val initialSpec = remember(profile.catalogId) { ScooterCatalog.findById(profile.catalogId) }

    var step by remember { mutableStateOf(SelectorStep.BRAND) }
    var segmentFilter by remember { mutableStateOf(CatalogSegmentFilter.ALL) }
    var selectedBrand by remember { mutableStateOf(initialSpec?.brand) }
    var selectedSpec by remember { mutableStateOf(initialSpec) }
    var selectedYear by remember {
        mutableIntStateOf(
            if (initialSpec != null && profile.year in initialSpec.yearFrom..initialSpec.yearTo) {
                profile.year
            } else {
                initialSpec?.yearTo ?: 2025
            }
        )
    }
    var importReminders by remember { mutableStateOf(true) }
    var isUsed by remember { mutableStateOf(profile.isUsed) }
    var purchasePriceText by remember {
        mutableStateOf(
            profile.purchasePrice?.takeIf { it > 0.0 }?.let {
                if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
            } ?: ""
        )
    }
    var purchaseOdoText by remember {
        mutableStateOf(
            profile.odometerAtPurchaseKm?.takeIf { it > 0.0 }?.let {
                if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
            } ?: profile.odometerKm.takeIf { it > 0.0 }?.toInt()?.toString() ?: ""
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header with scooter badge & step back button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step != SelectorStep.BRAND) {
                    IconButton(
                        onClick = {
                            step = when (step) {
                                SelectorStep.MODEL -> SelectorStep.BRAND
                                SelectorStep.YEAR -> SelectorStep.MODEL
                                SelectorStep.CONFIRM -> SelectorStep.YEAR
                                SelectorStep.BRAND -> SelectorStep.BRAND
                            }
                        },
                        modifier = Modifier.testTag("selector_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Previous step"
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TwoWheeler,
                            contentDescription = "Scooter selector",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (step) {
                            SelectorStep.BRAND -> cf.selectBrandTitle
                            SelectorStep.MODEL -> selectedBrand?.displayName ?: cf.stepModel
                            SelectorStep.YEAR -> selectedSpec?.model ?: cf.stepYear
                            SelectorStep.CONFIRM -> "${selectedSpec?.fullName ?: ""} ($selectedYear)"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when (step) {
                            SelectorStep.BRAND -> cf.selectBrandSub
                            SelectorStep.MODEL -> cf.selectModelSub
                            SelectorStep.YEAR -> cf.selectYearSub
                            SelectorStep.CONFIRM -> cf.selectConfirmSub
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Step Progress Pills
            SelectorStepIndicator(currentStep = step)

            if (step == SelectorStep.BRAND || step == SelectorStep.MODEL) {
                val filterChips = listOf(
                    CatalogSegmentFilter.ALL to cf.filterAllModels,
                    CatalogSegmentFilter.CC_50 to cf.filter50cc,
                    CatalogSegmentFilter.ELECTRIC_4KW to cf.filterElectric4kw,
                    CatalogSegmentFilter.CC_125_PLUS to cf.filter125Plus
                )
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filterChips) { (filter, label) ->
                        FilterChip(
                            selected = segmentFilter == filter,
                            onClick = { segmentFilter = filter },
                            label = {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = if (filter == CatalogSegmentFilter.ELECTRIC_4KW) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Bolt,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else null,
                            modifier = Modifier.testTag("selector_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = step,
                label = "selector_step_transition"
            ) { current ->
                when (current) {
                    SelectorStep.BRAND -> {
                        val matchingBrands = remember(segmentFilter) {
                            ScooterBrand.entries.mapNotNull { brand ->
                                val count = ScooterCatalog.modelsForBrand(brand)
                                    .count { segmentFilter.matches(it) }
                                if (count > 0) brand to count else null
                            }
                        }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 420.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(matchingBrands, key = { it.first.name }) { (brand, modelCount) ->
                                val isCurrent = initialSpec?.brand == brand
                                BrandRowCard(
                                    brand = brand,
                                    modelCount = modelCount,
                                    isSelected = isCurrent,
                                    onClick = {
                                        selectedBrand = brand
                                        if (selectedSpec?.brand != brand) {
                                            selectedSpec = null
                                        }
                                        step = SelectorStep.MODEL
                                    }
                                )
                            }
                        }
                    }

                    SelectorStep.MODEL -> {
                        val models = remember(selectedBrand, segmentFilter) {
                            selectedBrand?.let { ScooterCatalog.modelsForBrand(it) }
                                .orEmpty()
                                .filter { segmentFilter.matches(it) }
                        }
                        if (models.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = cf.noModelsMatchFilter,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FilterChip(
                                    selected = false,
                                    onClick = { segmentFilter = CatalogSegmentFilter.ALL },
                                    label = { Text(cf.filterAllModels) }
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 440.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(vertical = 4.dp)
                            ) {
                                items(models, key = { it.id }) { spec ->
                                    val isCurrent = initialSpec?.id == spec.id
                                    ModelRowCard(
                                        spec = spec,
                                        isSelected = isCurrent,
                                        onClick = {
                                            selectedSpec = spec
                                            selectedYear = if (profile.year in spec.yearFrom..spec.yearTo) {
                                                profile.year
                                            } else {
                                                spec.yearTo
                                            }
                                            step = SelectorStep.YEAR
                                        }
                                    )
                                }
                            }
                        }
                    }

                    SelectorStep.YEAR -> {
                        val spec = selectedSpec
                        if (spec != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 420.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (spec.isElectric) Icons.Rounded.Bolt else Icons.Rounded.LocalGasStation,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                        val lang = com.example.ui.i18n.LocalAppStrings.current.language
                                        Text(
                                            text = if (spec.isElectric) {
                                                val rangePart = spec.estimatedRangeKm?.let { " • ~$it km" } ?: ""
                                                "${spec.shortPowerLabel} • ${spec.batteryPackSummary}$rangePart"
                                            } else {
                                                "${spec.engineCc}cc • ${com.example.ui.i18n.MaintenanceLocalizer.localizeCooling(spec.cooling, lang)} • ${xs.tankPrefix} ${spec.tankCapacityLiters} L"
                                            },
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }

                                Text(
                                    text = cf.modelYearRangeFmt(spec.yearFrom, spec.yearTo),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    spec.years.forEach { year ->
                                        FilterChip(
                                            selected = selectedYear == year,
                                            onClick = {
                                                selectedYear = year
                                                step = SelectorStep.CONFIRM
                                            },
                                            label = { Text(year.toString()) },
                                            modifier = Modifier.testTag("selector_year_$year")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    SelectorStep.CONFIRM -> {
                        val spec = selectedSpec
                        if (spec != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 460.dp)
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (spec.isEfi || spec.isLiquidCooled || spec.isDualDiscAbs || spec.isTcs || spec.isHstc) {
                                            SpecTechBadgesRow(spec = spec)
                                        }
                                        val lang = com.example.ui.i18n.LocalAppStrings.current.language
                                        val locCooling = com.example.ui.i18n.MaintenanceLocalizer.localizeCooling(spec.cooling, lang)
                                        if (spec.isElectric) {
                                            SpecPreviewRow(cf.specMotor, "${spec.shortPowerLabel} • $locCooling")
                                            if (spec.batteryPackSummary.isNotBlank()) {
                                                SpecPreviewRow(cf.specBatteryPack, spec.batteryPackSummary)
                                            }
                                            spec.estimatedRangeKm?.let { range ->
                                                SpecPreviewRow(cf.specEstimatedRange, "~$range km")
                                            }
                                            if (spec.chargeTimeHours.isNotBlank()) {
                                                SpecPreviewRow(cf.specChargeTime, spec.chargeTimeHours)
                                            }
                                            spec.maxSpeedKmh?.let { maxSpd ->
                                                SpecPreviewRow(cf.specMaxSpeed, "$maxSpd km/h")
                                            }
                                            SpecPreviewRow(cf.specFrontRearTire, "${spec.frontTireSize}  /  ${spec.rearTireSize}")
                                            SpecPreviewRow(cf.specTirePressure, spec.tirePressureNote)
                                            SpecPreviewRow(cf.specBrakeFluid, spec.brakeFluidSpec)
                                        } else {
                                            SpecPreviewRow(cf.specEngine, "${spec.engineCc}cc • $locCooling")
                                            SpecPreviewRow(cf.specTank, "${spec.tankCapacityLiters} L")
                                            if (spec.fuelRecommendation.isNotBlank()) {
                                                SpecPreviewRow(cf.specFuelType, spec.fuelRecommendation)
                                            }
                                            SpecPreviewRow(cf.specEngineOilCap, spec.engineOilCapacity)
                                            SpecPreviewRow(cf.specEngineOilSpec, spec.engineOilSpec)
                                            SpecPreviewRow(cf.specGearOil, spec.gearOilSpec)
                                            SpecPreviewRow(cf.specSparkPlug, spec.sparkPlug)
                                            SpecPreviewRow(cf.specFrontRearTire, "${spec.frontTireSize}  /  ${spec.rearTireSize}")
                                            SpecPreviewRow(cf.specTirePressure, spec.tirePressureNote)
                                            if (spec.batterySpec.isNotBlank()) {
                                                SpecPreviewRow(cf.specBattery, spec.batterySpec)
                                            }
                                            if (spec.fuseSpec.isNotBlank()) {
                                                SpecPreviewRow(cf.specFuse, spec.fuseSpec)
                                            }
                                            SpecPreviewRow(cf.specBrakeFluid, spec.brakeFluidSpec)
                                        }
                                        if (spec.sourceLabel.isNotBlank()) {
                                            Text(
                                                text = spec.sourceLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(top = 4.dp)
                                            )
                                        }
                                    }
                                }

                                // Ownership Condition & Purchase Price
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = cf.purchaseDetailsOpt,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        val conditions = listOf(false to xs.newCondition, true to xs.usedCondition)
                                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                            conditions.forEachIndexed { idx, (usedVal, label) ->
                                                SegmentedButton(
                                                    selected = isUsed == usedVal,
                                                    onClick = { isUsed = usedVal },
                                                    shape = SegmentedButtonDefaults.itemShape(
                                                        index = idx,
                                                        count = conditions.size
                                                    ),
                                                    modifier = Modifier.testTag(
                                                        if (usedVal) "selector_condition_used" else "selector_condition_new"
                                                    )
                                                ) {
                                                    Text(label)
                                                }
                                            }
                                        }

                                        OutlinedTextField(
                                            value = purchasePriceText,
                                            onValueChange = { purchasePriceText = it },
                                            label = { Text(xs.purchasePriceFmt(profile.currencySymbol)) },
                                            placeholder = { Text("15500") },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("selector_purchase_price_input")
                                        )

                                        if (isUsed) {
                                            OutlinedTextField(
                                                value = purchaseOdoText,
                                                onValueChange = { purchaseOdoText = it },
                                                label = { Text(cf.odoAtPurchaseFmt(profile.distanceUnit)) },
                                                placeholder = { Text("8500") },
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("selector_purchase_odo_input")
                                            )

                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = StatusWarningAmber.copy(alpha = 0.14f),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.Top
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.VerifiedUser,
                                                        contentDescription = null,
                                                        tint = StatusWarningAmber,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                    Text(
                                                        text = cf.usedModeTip,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { importReminders = !importReminders }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                            Text(
                                                text = cf.autoCreateReminders,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                text = cf.autoCreateRemindersSubFmt(spec.maintenanceGuide.size),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = importReminders,
                                            onCheckedChange = { importReminders = it },
                                            modifier = Modifier.testTag("selector_import_switch")
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        val parsedPrice = purchasePriceText.replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0.0 }
                                        val parsedOdo = if (isUsed) {
                                            purchaseOdoText.replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0.0 }
                                        } else null
                                        onApplyScooter(
                                            spec,
                                            selectedYear,
                                            importReminders,
                                            parsedPrice,
                                            isUsed,
                                            parsedOdo
                                        )
                                        onDismiss()
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("selector_apply_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.size(8.dp))
                                    Text(cf.applyModelYearFmt(spec.fullName, selectedYear))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectorStepIndicator(currentStep: SelectorStep) {
    val cf = LocalCareFormsStrings.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SelectorStep.entries.forEach { step ->
            val reached = step.index <= currentStep.index
            val active = step == currentStep
            val stepLabel = when (step) {
                SelectorStep.BRAND -> cf.stepBrand
                SelectorStep.MODEL -> cf.stepModel
                SelectorStep.YEAR -> cf.stepYear
                SelectorStep.CONFIRM -> cf.stepSpecs
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = when {
                    active -> MaterialTheme.colorScheme.primary
                    reached -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stepLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                        color = when {
                            active -> MaterialTheme.colorScheme.onPrimary
                            reached -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun BrandRowCard(
    brand: ScooterBrand,
    modelCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val cf = LocalCareFormsStrings.current
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else MaterialTheme.colorScheme.surface
            )
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("selector_brand_${brand.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BrandLogoMark(
            brand = brand,
            size = 44.dp,
            circular = true
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(brand.displayName, style = MaterialTheme.typography.titleMedium)
            val lang = com.example.ui.i18n.LocalAppStrings.current.language
            Text(
                text = "${com.example.ui.i18n.MaintenanceLocalizer.localizeCountry(brand.country, lang)} • ${cf.modelsCountFmt(modelCount)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (isSelected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Current brand",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        } else {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ModelRowCard(
    spec: ScooterSpec,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val xs = LocalExtraStrings.current
    val cf = LocalCareFormsStrings.current
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                else MaterialTheme.colorScheme.surface
            )
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(14.dp)
            .testTag("selector_model_${spec.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (spec.isElectric) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
            ) {
                if (spec.isElectric) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = spec.shortPowerLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (spec.isElectric) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = spec.model,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (spec.isCyclomoteurCategory) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (spec.isElectric) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        } else {
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
                        }
                    ) {
                        Text(
                            text = if (spec.isElectric) cf.badgeEv4kw else cf.badge50cc,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (spec.isElectric) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            },
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            val lang = com.example.ui.i18n.LocalAppStrings.current.language
            Text(
                text = if (spec.isElectric) {
                    val rangePart = spec.estimatedRangeKm?.let { " • ~$it km" } ?: ""
                    "${spec.yearFrom}–${spec.yearTo} • ${spec.batteryPackSummary}$rangePart"
                } else {
                    "${spec.yearFrom}–${spec.yearTo} • ${com.example.ui.i18n.MaintenanceLocalizer.localizeCooling(spec.cooling, lang)} • ${xs.tankPrefix} ${spec.tankCapacityLiters} L"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!spec.isElectric && (spec.isEfi || spec.isLiquidCooled || spec.isDualDiscAbs || spec.isTcs || spec.isHstc)) {
                SpecTechBadgesRow(spec = spec, modifier = Modifier.padding(top = 4.dp))
            }
        }
        Icon(
            imageVector = if (isSelected) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SpecTechBadgesRow(
    spec: ScooterSpec,
    modifier: Modifier = Modifier
) {
    val p3 = pass3Strings
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (spec.isEfi) {
            TechSpecChip(
                label = p3.badgeEfi,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        if (spec.isLiquidCooled) {
            TechSpecChip(
                label = p3.badgeLiquidCooled,
                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.78f),
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        if (spec.isDualDiscAbs) {
            TechSpecChip(
                label = p3.badgeDualDiscAbs,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.78f),
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
        if (spec.isHstc) {
            TechSpecChip(
                label = p3.badgeHstc,
                containerColor = StatusWarningAmber.copy(alpha = 0.22f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        } else if (spec.isTcs) {
            TechSpecChip(
                label = p3.badgeTcs,
                containerColor = StatusWarningAmber.copy(alpha = 0.22f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun TechSpecChip(
    label: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = containerColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun SpecPreviewRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(0.4f)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(0.6f)
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
}
