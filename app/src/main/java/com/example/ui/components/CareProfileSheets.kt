package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.catalog.InsuranceKnowledgeCatalog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceCategory
import com.example.data.local.MaintenanceTask
import com.example.data.local.ScooterProfile
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.garageStrings
import com.example.ui.i18n.LocalInsuranceUiStrings
import com.example.ui.i18n.localized
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MaintenanceSheet(
    profile: ScooterProfile,
    existing: MaintenanceTask? = null,
    onDismiss: () -> Unit,
    onSave: (MaintenanceTask) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val xs = LocalExtraStrings.current
    val cf = LocalCareFormsStrings.current
    var category by remember {
        mutableStateOf(
            existing?.let { MaintenanceCategory.fromName(it.category) } ?: MaintenanceCategory.OIL_CHANGE
        )
    }
    var title by remember { mutableStateOf(existing?.title ?: MaintenanceCategory.OIL_CHANGE.label) }
    var lastKmText by remember {
        mutableStateOf(
            existing?.lastServiceKm?.cleanNumber() ?: profile.odometerKm.cleanNumber()
        )
    }
    var lastDateMillis by remember {
        mutableLongStateOf(existing?.lastServiceDate ?: System.currentTimeMillis())
    }
    var intervalKmText by remember {
        mutableStateOf(
            existing?.intervalKm?.cleanNumber() ?: MaintenanceCategory.OIL_CHANGE.defaultIntervalKm.cleanNumber()
        )
    }
    var intervalDaysText by remember {
        mutableStateOf(
            existing?.intervalDays?.toString() ?: MaintenanceCategory.OIL_CHANGE.defaultIntervalDays.toString()
        )
    }
    var costText by remember { mutableStateOf(existing?.estimatedCost?.cleanNumber() ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) cf.addReminderTitle else cf.editReminderTitle,
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = cf.servicePreset,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MaintenanceCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = {
                            category = cat
                            if (existing == null) {
                                title = cat.localized(xs)
                                intervalKmText = cat.defaultIntervalKm.cleanNumber()
                                intervalDaysText = cat.defaultIntervalDays.toString()
                            }
                        },
                        label = { Text(cat.localized(xs)) }
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errorText = null },
                label = { Text(cf.taskTitle) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("maintenance_title_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = lastKmText,
                    onValueChange = { lastKmText = it },
                    label = { Text(cf.lastKmFmt(profile.distanceUnit)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = intervalKmText,
                    onValueChange = { intervalKmText = it },
                    label = { Text(cf.everyKmFmt(profile.distanceUnit)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = intervalDaysText,
                    onValueChange = { intervalDaysText = it },
                    label = { Text(cf.everyDaysField) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { costText = it },
                    label = { Text(cf.estCostFmt(profile.currencySymbol)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            DatePickerField(
                label = cf.lastServiceDate,
                timestamp = lastDateMillis,
                onDateSelected = { lastDateMillis = it }
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(cf.maintNotesHint) },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorText != null) {
                Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text(xs.cancel)
                }
                Button(
                    onClick = {
                        val lastKm = lastKmText.replace(',', '.').toDoubleOrNull() ?: 0.0
                        val intKm = intervalKmText.replace(',', '.').toDoubleOrNull()
                        val intDays = intervalDaysText.toIntOrNull()
                        val estCost = costText.replace(',', '.').toDoubleOrNull()
                        when {
                            title.isBlank() -> errorText = cf.errTaskTitle
                            intKm == null && intDays == null -> errorText = cf.errInterval
                            else -> {
                                onSave(
                                    MaintenanceTask(
                                        id = existing?.id ?: 0L,
                                        title = title.trim(),
                                        category = category.name,
                                        lastServiceDate = lastDateMillis,
                                        lastServiceKm = lastKm,
                                        intervalKm = intKm?.takeIf { it > 0 },
                                        intervalDays = intDays?.takeIf { it > 0 },
                                        estimatedCost = estCost,
                                        notes = notes.trim()
                                    )
                                )
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("maintenance_save_button")
                ) {
                    Text(xs.save)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InsuranceSheet(
    profile: ScooterProfile,
    existing: InsurancePolicy? = null,
    onDismiss: () -> Unit,
    onSave: (InsurancePolicy) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val xs = LocalExtraStrings.current
    val insStr = LocalInsuranceUiStrings.current
    val coverageOptions = InsuranceKnowledgeCatalog.quickCoveragePresets
    var provider by remember { mutableStateOf(existing?.provider ?: "") }
    var policyNumber by remember { mutableStateOf(existing?.policyNumber ?: "") }
    var coverageType by remember { mutableStateOf(existing?.coverageType ?: "RC + PCP (R20)") }
    var startDate by remember { mutableLongStateOf(existing?.startDate ?: System.currentTimeMillis()) }
    var expiryDate by remember {
        mutableLongStateOf(
            existing?.expiryDate ?: (System.currentTimeMillis() + TimeUnit.DAYS.toMillis(365))
        )
    }
    var premiumText by remember { mutableStateOf(existing?.premiumAmount?.cleanNumber() ?: "") }
    var reminderDaysText by remember { mutableStateOf((existing?.reminderDaysBefore ?: 30).toString()) }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null || existing.id == 0L) insStr.addPolicyTitle else insStr.editPolicyTitle,
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = provider,
                onValueChange = { provider = it; errorText = null },
                label = { Text(insStr.providerNameLabel) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("insurance_provider_input")
            )

            Text(
                text = insStr.quickPickAcaps,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                InsuranceKnowledgeCatalog.acapsInsurers.forEach { ins ->
                    FilterChip(
                        selected = provider.equals(ins.shortName, ignoreCase = true),
                        onClick = {
                            provider = ins.shortName
                            errorText = null
                            if (ins.phone != null && notes.isBlank()) {
                                notes = "HQ: ${ins.phone}"
                            }
                        },
                        leadingIcon = {
                            InsurerLogoMark(shortName = ins.shortName, size = 18.dp)
                        },
                        label = { Text(ins.shortName) }
                    )
                }
            }

            OutlinedTextField(
                value = policyNumber,
                onValueChange = { policyNumber = it },
                label = { Text(insStr.policyNumberOpt) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = insStr.coverageTier,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                coverageOptions.forEach { option ->
                    FilterChip(
                        selected = coverageType == option,
                        onClick = { coverageType = option },
                        label = { Text(option) }
                    )
                }
            }

            Text(
                text = insStr.cpChecklistTitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                InsuranceKnowledgeCatalog.cpChecklistChips.forEach { chip ->
                    val included = notes.contains(chip, ignoreCase = true)
                    FilterChip(
                        selected = included,
                        onClick = {
                            notes = if (included) {
                                notes.replace("• $chip", "")
                                    .replace("$chip • ", "")
                                    .replace(chip, "")
                                    .trim()
                            } else {
                                if (notes.isBlank()) chip else "$notes • $chip"
                            }
                        },
                        label = { Text(chip) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DatePickerField(
                    label = insStr.startDate,
                    timestamp = startDate,
                    onDateSelected = { startDate = it },
                    modifier = Modifier.weight(1f)
                )
                DatePickerField(
                    label = insStr.expiryDate,
                    timestamp = expiryDate,
                    onDateSelected = { expiryDate = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = premiumText,
                    onValueChange = { premiumText = it; errorText = null },
                    label = { Text(insStr.premiumLabelFmt(profile.currencySymbol)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("insurance_premium_input")
                )
                OutlinedTextField(
                    value = reminderDaysText,
                    onValueChange = { reminderDaysText = it },
                    label = { Text(insStr.warnDaysBefore) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(insStr.notesEmergency) },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorText != null) {
                Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text(xs.cancel)
                }
                Button(
                    onClick = {
                        val premium = premiumText.replace(',', '.').toDoubleOrNull()
                        val warnDays = reminderDaysText.toIntOrNull()?.coerceIn(1, 180) ?: 30
                        when {
                            provider.isBlank() -> errorText = insStr.errProvider
                            premium == null || premium < 0 -> errorText = insStr.errPremium
                            expiryDate <= startDate -> errorText = insStr.errExpiryAfterStart
                            else -> {
                                onSave(
                                    InsurancePolicy(
                                        id = existing?.id ?: 0L,
                                        provider = provider.trim(),
                                        policyNumber = policyNumber.trim(),
                                        coverageType = coverageType,
                                        startDate = startDate,
                                        expiryDate = expiryDate,
                                        premiumAmount = premium,
                                        reminderDaysBefore = warnDays,
                                        notes = notes.trim()
                                    )
                                )
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("insurance_save_button")
                ) {
                    Text(xs.save)
                }
            }
        }
    }
}

@Composable
fun UpdateOdometerDialog(
    profile: ScooterProfile,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    val s = LocalAppStrings.current
    val xs = LocalExtraStrings.current
    val cf = LocalCareFormsStrings.current
    var text by remember { mutableStateOf(if (profile.odometerKm > 0) profile.odometerKm.cleanNumber() else "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(cf.updateOdoTitle) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(cf.currentUnitFmt(profile.distanceUnit)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("odometer_dialog_input")
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val value = text.replace(',', '.').toDoubleOrNull()
                    if (value != null && value >= 0.0) {
                        onConfirm(value)
                        onDismiss()
                    }
                },
                modifier = Modifier.testTag("odometer_dialog_save")
            ) { Text(s.updateBtn) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(xs.cancel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScooterProfileSheet(
    profile: ScooterProfile,
    onDismiss: () -> Unit,
    onSave: (ScooterProfile) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val s = LocalAppStrings.current
    val xs = LocalExtraStrings.current
    val cf = LocalCareFormsStrings.current
    var name by remember { mutableStateOf(profile.name) }
    var makeModel by remember { mutableStateOf(profile.makeModel) }
    var yearText by remember { mutableStateOf(profile.year.toString()) }
    var plate by remember { mutableStateOf(profile.plateNumber) }
    var odoText by remember { mutableStateOf(profile.odometerKm.cleanNumber()) }
    var tankText by remember { mutableStateOf(profile.tankCapacityLiters.cleanNumber()) }
    var currencyCode by remember { mutableStateOf(profile.currencyCode) }
    var currency by remember { mutableStateOf(profile.currencySymbol) }
    var distUnit by remember { mutableStateOf(profile.distanceUnit) }
    var volUnit by remember { mutableStateOf(profile.volumeUnit) }
    var isUsed by remember { mutableStateOf(profile.isUsed) }
    var purchasePriceText by remember {
        mutableStateOf(profile.purchasePrice?.takeIf { it > 0.0 }?.cleanNumber() ?: "")
    }
    var purchaseOdoText by remember {
        mutableStateOf(profile.odometerAtPurchaseKm?.takeIf { it > 0.0 }?.cleanNumber() ?: "")
    }

    val gs = garageStrings
    var vin by remember { mutableStateOf(profile.vin) }
    var engineNumber by remember { mutableStateOf(profile.engineNumber) }
    var color by remember { mutableStateOf(profile.color) }
    var dealer by remember { mutableStateOf(profile.dealer) }
    var warrantyText by remember { mutableStateOf(profile.warrantyMonths?.toString().orEmpty()) }
    var newPriceText by remember { mutableStateOf(profile.newPrice?.cleanNumber().orEmpty()) }
    var firstRegistration by remember { mutableStateOf(profile.firstRegistrationMillis) }
    var previousOwnersText by remember { mutableStateOf(profile.previousOwners?.toString().orEmpty()) }

    val quickCurrencies = listOf("USD", "EUR", "GBP", "MAD", "CAD", "CHF")

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(cf.scooterProfileTitle, style = MaterialTheme.typography.headlineSmall)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(cf.nicknameLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = makeModel,
                onValueChange = { makeModel = it },
                label = { Text(cf.makeModelLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = yearText,
                    onValueChange = { yearText = it },
                    label = { Text(cf.yearLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = plate,
                    onValueChange = { plate = it },
                    label = { Text(cf.plateLabel) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = odoText,
                    onValueChange = { odoText = it },
                    label = { Text(cf.odoFieldFmt(distUnit)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = tankText,
                    onValueChange = { tankText = it },
                    label = { Text(cf.tankFieldFmt(volUnit)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            Text(cf.conditionLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(false to xs.newCondition, true to xs.usedCondition).forEach { (usedVal, label) ->
                    FilterChip(
                        selected = isUsed == usedVal,
                        onClick = { isUsed = usedVal },
                        label = { Text(label) },
                        modifier = Modifier.testTag(
                            if (usedVal) "profile_condition_used" else "profile_condition_new"
                        )
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = purchasePriceText,
                    onValueChange = { purchasePriceText = it },
                    label = { Text(xs.purchasePriceFmt(currency)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_purchase_price_input")
                )
                if (isUsed) {
                    OutlinedTextField(
                        value = purchaseOdoText,
                        onValueChange = { purchaseOdoText = it },
                        label = { Text(cf.odoAtBuyFmt(distUnit)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("profile_purchase_odo_input")
                    )
                }
            }

            Text(gs.paperwork, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PairOfFields(gs.vin, vin, { vin = it }, gs.engineNumber, engineNumber, { engineNumber = it })
            PairOfFields(gs.color, color, { color = it }, gs.dealer, dealer, { dealer = it })
            OptionalDateField(
                label = gs.firstRegistration,
                emptyLabel = gs.noDate,
                timestamp = firstRegistration,
                onChange = { firstRegistration = it }
            )
            PairOfFields(
                gs.warrantyMonths, warrantyText, { warrantyText = it },
                gs.newPriceFmt(currency), newPriceText, { newPriceText = it },
                keyboardType = KeyboardType.Decimal
            )
            if (isUsed) {
                OutlinedTextField(
                    value = previousOwnersText,
                    onValueChange = { previousOwnersText = it },
                    label = { Text(gs.previousOwners) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(s.defaultCurrency, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                quickCurrencies.forEach { code ->
                    val option = com.example.data.fuel.CountryCatalog.currencyByCode(code)
                    FilterChip(
                        selected = currencyCode.equals(code, ignoreCase = true),
                        onClick = {
                            currencyCode = option.code
                            currency = option.symbol
                        },
                        label = { Text("${option.code} (${option.symbol})") }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(cf.distanceUnitLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("km", "mi").forEach { unit ->
                            FilterChip(
                                selected = distUnit == unit,
                                onClick = { distUnit = unit },
                                label = { Text(unit) }
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(cf.fuelUnitLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("L", "gal").forEach { unit ->
                            FilterChip(
                                selected = volUnit == unit,
                                onClick = { volUnit = unit },
                                label = { Text(unit) }
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text(xs.cancel)
                }
                Button(
                    onClick = {
                        onSave(
                            profile.copy(
                                name = name.trim().ifBlank { ScooterProfile.DEFAULT_NAME },
                                makeModel = makeModel.trim().ifBlank { ScooterProfile.DEFAULT_MAKE_MODEL },
                                year = yearText.toIntOrNull() ?: profile.year,
                                plateNumber = plate.trim(),
                                odometerKm = odoText.replace(',', '.').toDoubleOrNull() ?: profile.odometerKm,
                                tankCapacityLiters = tankText.replace(',', '.').toDoubleOrNull() ?: profile.tankCapacityLiters,
                                currencyCode = currencyCode,
                                currencySymbol = currency,
                                distanceUnit = distUnit,
                                volumeUnit = volUnit,
                                isUsed = isUsed,
                                purchasePrice = purchasePriceText.replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0.0 },
                                odometerAtPurchaseKm = if (isUsed) {
                                    purchaseOdoText.replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0.0 }
                                } else null,
                                vin = vin.trim(),
                                engineNumber = engineNumber.trim(),
                                color = color.trim(),
                                dealer = dealer.trim(),
                                warrantyMonths = warrantyText.trim().toIntOrNull()?.takeIf { it > 0 },
                                newPrice = newPriceText.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 },
                                firstRegistrationMillis = firstRegistration,
                                previousOwners = previousOwnersText.trim().toIntOrNull()?.takeIf { it >= 0 }
                            )
                        )
                        onDismiss()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_save_button")
                ) { Text(xs.save) }
            }
        }
    }
}

@Composable
private fun PairOfFields(
    label1: String, value1: String, onChange1: (String) -> Unit,
    label2: String, value2: String, onChange2: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf(Triple(label1, value1, onChange1), Triple(label2, value2, onChange2)).forEach { (label, value, onChange) ->
            OutlinedTextField(
                value = value,
                onValueChange = onChange,
                label = { Text(label, maxLines = 1) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                modifier = Modifier.weight(1f)
            )
        }
    }
}
