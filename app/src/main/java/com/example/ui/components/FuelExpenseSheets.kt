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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.Expense
import com.example.data.local.ExpenseCategory
import com.example.data.local.FuelLog
import com.example.data.local.ScooterProfile
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.domain.CalendarDays
import com.example.ui.i18n.localized

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatePickerField(
    label: String,
    timestamp: Long,
    onDateSelected: (Long) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "date_picker_field"
) {
    val xs = LocalExtraStrings.current
    var showPicker by remember { mutableStateOf(false) }

    OutlinedButton(
        onClick = { showPicker = true },
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = Formatters.date(timestamp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.Outlined.CalendarToday,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }

    if (showPicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = CalendarDays.toPicker(timestamp))
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onDateSelected(CalendarDays.fromPicker(it)) }
                    showPicker = false
                }) {
                    Text(xs.ok)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(xs.cancel)
                }
            }
        ) {
            DatePicker(state = state)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FuelLogSheet(
    profile: ScooterProfile,
    existing: FuelLog? = null,
    lastPricePerUnit: Double? = null,
    onDismiss: () -> Unit,
    onSave: (FuelLog) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val xs = LocalExtraStrings.current
    val cf = LocalCareFormsStrings.current
    val liveRefPrice = profile.cachedFuelPriceLocal?.let {
        if (profile.volumeUnit.equals("gal", ignoreCase = true)) it * 3.78541 else it
    }
    // Prefer the rider's actual last station price; fall back to DailyFuels country price.
    val initialUnitPrice = existing?.pricePerLiter ?: lastPricePerUnit ?: liveRefPrice
    val quickCashAmounts = remember { listOf(10, 15, 20, 30, 40) }

    var odometerText by remember {
        mutableStateOf(
            when {
                existing != null -> existing.odometerKm.cleanNumber()
                profile.odometerKm > 0.0 -> profile.odometerKm.cleanNumber()
                else -> ""
            }
        )
    }
    var priceText by remember {
        mutableStateOf(initialUnitPrice?.let { it.cleanPrice() } ?: "")
    }
    var litersText by remember { mutableStateOf(existing?.liters?.cleanNumber() ?: "") }
    var costText by remember { mutableStateOf(existing?.totalCost?.cleanNumber() ?: "") }
    var station by remember { mutableStateOf(existing?.station ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    // Most stops are a 20 or 30 DH top-up. Counting one as a full tank ruins the L/100 km.
    var isFullTank by remember { mutableStateOf(existing?.isFullTank ?: false) }
    var dateMillis by remember { mutableLongStateOf(existing?.timestamp ?: System.currentTimeMillis()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedPrice = priceText.replace(',', '.').toDoubleOrNull()
    val parsedLiters = litersText.replace(',', '.').toDoubleOrNull()
    val parsedCost = costText.replace(',', '.').toDoubleOrNull()
    val effectiveUnitPrice = parsedPrice?.takeIf { it > 0.0 }
        ?: if (parsedLiters != null && parsedLiters > 0 && parsedCost != null && parsedCost >= 0) {
            parsedCost / parsedLiters
        } else null

    val matchesLast = lastPricePerUnit != null &&
        parsedPrice != null &&
        kotlin.math.abs(parsedPrice - lastPricePerUnit) <= 0.005
    val matchesRef = liveRefPrice != null &&
        parsedPrice != null &&
        kotlin.math.abs(parsedPrice - liveRefPrice) <= 0.005

    fun applyUnitPrice(price: Double) {
        errorText = null
        priceText = price.cleanPrice()
        val cost = costText.replace(',', '.').toDoubleOrNull()
        val lit = litersText.replace(',', '.').toDoubleOrNull()
        if (cost != null && cost > 0.0) {
            litersText = (cost / price).cleanNumber()
        } else if (lit != null && lit > 0.0) {
            costText = (lit * price).cleanNumber()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) cf.logFuelTitle else cf.editFuelTitle,
                style = MaterialTheme.typography.headlineSmall
            )

            DatePickerField(
                label = cf.dateLabel,
                timestamp = dateMillis,
                onDateSelected = { dateMillis = it },
                testTag = "fuel_date_field"
            )

            OutlinedTextField(
                value = odometerText,
                onValueChange = { odometerText = it; errorText = null },
                label = { Text(cf.odoFieldFmt(profile.distanceUnit)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fuel_odometer_input")
            )

            // Quick Cash Presets (10, 15, 20, 30, 40)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = cf.quickCashAmount,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    quickCashAmounts.forEach { preset ->
                        val isSelected = parsedCost != null && kotlin.math.abs(parsedCost - preset.toDouble()) < 0.01
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                errorText = null
                                costText = preset.toString()
                                val unit = parsedPrice?.takeIf { it > 0.0 }
                                if (unit != null) {
                                    litersText = (preset.toDouble() / unit).cleanNumber()
                                }
                            },
                            label = { Text("${profile.currencySymbol} $preset") },
                            modifier = Modifier.testTag("fuel_quick_cash_$preset")
                        )
                    }
                }
            }

            // Editable Manual Station Price per Liter / Gallon
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { newText ->
                        priceText = newText
                        errorText = null
                        val newPrice = newText.replace(',', '.').toDoubleOrNull()
                        if (newPrice != null && newPrice > 0.0) {
                            val cost = costText.replace(',', '.').toDoubleOrNull()
                            val lit = litersText.replace(',', '.').toDoubleOrNull()
                            if (cost != null && cost > 0.0) {
                                litersText = (cost / newPrice).cleanNumber()
                            } else if (lit != null && lit > 0.0) {
                                costText = (lit * newPrice).cleanNumber()
                            }
                        }
                    },
                    label = { Text(cf.pricePerVolFmt(profile.volumeUnit, profile.currencySymbol)) },
                    supportingText = {
                        val lang = com.example.ui.i18n.LocalAppStrings.current.language
                        val hint = when {
                            existing != null -> com.example.ui.i18n.CareDetailStrings.fuelEditingSaved(lang)
                            matchesLast -> com.example.ui.i18n.CareDetailStrings.fuelPrefilledLast(lang)
                            matchesRef -> com.example.ui.i18n.CareDetailStrings.fuelUsingCountryRef(lang, profile.countryName)
                            parsedPrice != null -> com.example.ui.i18n.CareDetailStrings.fuelCustomPrice(lang)
                            else -> com.example.ui.i18n.CareDetailStrings.fuelEnterPricePerUnit(lang, profile.volumeUnit)
                        }
                        Text(hint)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fuel_unit_price_input")
                )

                if (lastPricePerUnit != null || liveRefPrice != null) {
                    val lang = com.example.ui.i18n.LocalAppStrings.current.language
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (lastPricePerUnit != null) {
                            FilterChip(
                                selected = matchesLast,
                                onClick = { applyUnitPrice(lastPricePerUnit) },
                                label = {
                                    Text(
                                        com.example.ui.i18n.CareDetailStrings.fuelLastChip(
                                            lang,
                                            Formatters.fuelUnitPrice(lastPricePerUnit, profile.currencySymbol)
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("fuel_use_last_price_chip")
                            )
                        }
                        if (liveRefPrice != null) {
                            FilterChip(
                                selected = matchesRef,
                                onClick = { applyUnitPrice(liveRefPrice) },
                                label = {
                                    Text(
                                        com.example.ui.i18n.CareDetailStrings.fuelRefChip(
                                            lang,
                                            profile.countryCode,
                                            Formatters.fuelUnitPrice(liveRefPrice, profile.currencySymbol)
                                        )
                                    )
                                },
                                modifier = Modifier.testTag("fuel_use_ref_price_chip")
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = litersText,
                    onValueChange = { newText ->
                        litersText = newText
                        errorText = null
                        val lit = newText.replace(',', '.').toDoubleOrNull()
                        val unit = parsedPrice?.takeIf { it > 0.0 }
                        if (lit != null && lit > 0.0 && unit != null) {
                            costText = (lit * unit).cleanNumber()
                        }
                    },
                    label = { Text(cf.volumeFieldFmt(profile.volumeUnit)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fuel_liters_input")
                )
                OutlinedTextField(
                    value = costText,
                    onValueChange = { newText ->
                        costText = newText
                        errorText = null
                        val cost = newText.replace(',', '.').toDoubleOrNull()
                        val unit = parsedPrice?.takeIf { it > 0.0 }
                        if (cost != null && cost > 0.0 && unit != null) {
                            litersText = (cost / unit).cleanNumber()
                        }
                    },
                    label = { Text(cf.totalFieldFmt(profile.currencySymbol)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("fuel_cost_input")
                )
            }

            if (effectiveUnitPrice != null && parsedLiters != null && parsedCost != null) {
                Text(
                    text = "${Formatters.currency(parsedCost, profile.currencySymbol)} → ${Formatters.volume(parsedLiters, profile.volumeUnit)} at ${Formatters.fuelUnitPrice(effectiveUnitPrice, profile.currencySymbol)} / ${profile.volumeUnit}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(cf.fullTankTitle, style = MaterialTheme.typography.titleSmall)
                    Text(
                        cf.fullTankSub,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isFullTank,
                    onCheckedChange = { isFullTank = it },
                    modifier = Modifier.testTag("fuel_full_tank_switch")
                )
            }

            OutlinedTextField(
                value = station,
                onValueChange = { station = it },
                label = { Text(cf.stationOpt) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("fuel_station_input")
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(cf.notesOpt) },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(xs.cancel)
                }
                Button(
                    onClick = {
                        val odo = odometerText.replace(',', '.').toDoubleOrNull()
                        val lit = litersText.replace(',', '.').toDoubleOrNull()
                        val cost = costText.replace(',', '.').toDoubleOrNull()
                        val savedPrice = when {
                            parsedPrice != null && parsedPrice > 0.0 -> parsedPrice
                            lit != null && lit > 0.0 && cost != null && cost >= 0.0 -> cost / lit
                            else -> 0.0
                        }
                        when {
                            odo == null || odo < 0 -> errorText = cf.errOdo
                            lit == null || lit <= 0 -> errorText = cf.errVolume
                            cost == null || cost < 0 -> errorText = cf.errCost
                            else -> {
                                onSave(
                                    FuelLog(
                                        id = existing?.id ?: 0L,
                                        timestamp = dateMillis,
                                        odometerKm = odo,
                                        liters = lit,
                                        totalCost = cost,
                                        pricePerLiter = savedPrice,
                                        isFullTank = isFullTank,
                                        station = station.trim(),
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
                        .testTag("fuel_save_button")
                ) {
                    Text(xs.save)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExpenseSheet(
    profile: ScooterProfile,
    existing: Expense? = null,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val xs = LocalExtraStrings.current
    val cf = LocalCareFormsStrings.current
    var title by remember { mutableStateOf(existing?.title ?: "") }
    var category by remember {
        mutableStateOf(
            existing?.let { ExpenseCategory.fromName(it.category) } ?: ExpenseCategory.REPAIR
        )
    }
    val isNewEntry = existing == null || existing.id == 0L
    var amountText by remember {
        mutableStateOf(
            when {
                existing == null -> ""
                isNewEntry && existing.amount == 0.0 -> ""
                else -> existing.amount.cleanNumber()
            }
        )
    }
    var odometerText by remember {
        mutableStateOf(
            existing?.odometerKm?.cleanNumber()
                ?: if (profile.odometerKm > 0) profile.odometerKm.cleanNumber() else ""
        )
    }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }
    var dateMillis by remember { mutableLongStateOf(existing?.timestamp ?: System.currentTimeMillis()) }
    var errorText by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (isNewEntry) cf.addExpenseTitle else cf.editExpenseTitle,
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errorText = null },
                label = { Text(cf.expenseTitleHint) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("expense_title_input")
            )

            Text(
                text = cf.categoryLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExpenseCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.localized(xs)) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it; errorText = null },
                    label = { Text(cf.amountFieldFmt(profile.currencySymbol)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("expense_amount_input")
                )
                OutlinedTextField(
                    value = odometerText,
                    onValueChange = { odometerText = it },
                    label = { Text(cf.odoShortFmt(profile.distanceUnit)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            DatePickerField(
                label = cf.dateLabel,
                timestamp = dateMillis,
                onDateSelected = { dateMillis = it },
                testTag = "expense_date_field"
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(cf.notesOpt) },
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(xs.cancel)
                }
                Button(
                    onClick = {
                        val amt = amountText.replace(',', '.').toDoubleOrNull()
                        val odo = odometerText.replace(',', '.').toDoubleOrNull()
                        when {
                            title.isBlank() -> errorText = cf.errExpTitle
                            amt == null || amt < 0 -> errorText = cf.errExpAmount
                            else -> {
                                onSave(
                                    Expense(
                                        id = existing?.id ?: 0L,
                                        timestamp = dateMillis,
                                        title = title.trim(),
                                        category = category.name,
                                        amount = amt,
                                        odometerKm = odo,
                                        notes = notes.trim(),
                                        quantity = existing?.quantity
                                    )
                                )
                                onDismiss()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("expense_save_button")
                ) {
                    Text(xs.save)
                }
            }
        }
    }
}

internal fun Double.cleanNumber(): String {
    return if (this % 1.0 == 0.0) this.toLong().toString()
    else String.format(java.util.Locale.US, "%.2f", this).trimEnd('0').trimEnd('.')
}

internal fun Double.cleanPrice(): String {
    val decimals = when {
        this >= 100.0 -> 0
        this >= 10.0 -> 2
        else -> 3
    }
    return String.format(java.util.Locale.US, "%.${decimals}f", this).trimEnd('0').trimEnd('.')
}
