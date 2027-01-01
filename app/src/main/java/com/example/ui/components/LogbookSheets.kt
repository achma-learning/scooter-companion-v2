package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.local.DocumentType
import com.example.data.local.ScooterProfile
import com.example.data.local.ServiceRecord
import com.example.data.local.VehicleDocument
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.garageStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FormSheet(title: String, onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            content()
        }
    }
}

@Composable
private fun FormButtons(error: String?, saveTag: String, onDismiss: () -> Unit, onSave: () -> Unit) {
    val xs = LocalExtraStrings.current
    if (error != null) {
        Text(error, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
    Spacer(Modifier.height(4.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) { Text(xs.cancel) }
        Button(onClick = onSave, modifier = Modifier.weight(1f).height(48.dp).testTag(saveTag)) { Text(xs.save) }
    }
}

/** A date that may stay empty: tap to set it, clear to remove it. */
@Composable
fun OptionalDateField(
    label: String,
    emptyLabel: String,
    timestamp: Long?,
    onChange: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (timestamp == null) {
        OutlinedButton(
            onClick = { onChange(System.currentTimeMillis()) },
            modifier = modifier.fillMaxWidth().height(52.dp)
        ) { Text("$label: $emptyLabel") }
    } else {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            DatePickerField(
                label = label,
                timestamp = timestamp,
                onDateSelected = onChange,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = { onChange(null) }) { Text(garageStrings.clear) }
        }
    }
}

private fun String.decimal(): Double? = trim().replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0.0 }

/**
 * One visit to the garage. Also the "mark as done" form: then [initial] comes with its job
 * already ticked, and a tap on Save is enough.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ServiceRecordSheet(
    profile: ScooterProfile,
    initial: ServiceRecord?,
    jobTitles: List<String>,
    onDismiss: () -> Unit,
    onSave: (ServiceRecord) -> Unit
) {
    val gs = garageStrings
    val cf = LocalCareFormsStrings.current
    val symbol = profile.currencySymbol
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var jobs by remember { mutableStateOf(initial?.tasks.orEmpty().toSet()) }
    var date by remember { mutableLongStateOf(initial?.timestamp ?: System.currentTimeMillis()) }
    var km by remember { mutableStateOf((initial?.odometerKm ?: profile.odometerKm).takeIf { it > 0.0 }?.cleanNumber().orEmpty()) }
    var parts by remember { mutableStateOf(initial?.partsCost?.cleanNumber().orEmpty()) }
    var labor by remember { mutableStateOf(initial?.laborCost?.cleanNumber().orEmpty()) }
    var total by remember { mutableStateOf(initial?.cost?.cleanNumber().orEmpty()) }
    var shop by remember { mutableStateOf(initial?.shop.orEmpty()) }
    var product by remember { mutableStateOf(initial?.product.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var stamped by remember { mutableStateOf(initial?.stamped ?: false) }
    var error by remember { mutableStateOf<String?>(null) }

    fun sumUp() {
        if (parts.decimal() != null || labor.decimal() != null) {
            total = ((parts.decimal() ?: 0.0) + (labor.decimal() ?: 0.0)).cleanNumber()
        }
    }

    FormSheet(title = if (initial == null || initial.id == 0L) gs.addService else gs.editService, onDismiss = onDismiss) {
        Text(gs.serviceJobs, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        val lang = com.example.ui.i18n.LocalAppStrings.current.language
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (initial?.tasks.orEmpty() + jobTitles).distinct().forEach { job ->
                FilterChip(
                    selected = job in jobs,
                    onClick = { jobs = if (job in jobs) jobs - job else jobs + job; error = null },
                    label = { Text(com.example.ui.i18n.MaintenanceLocalizer.localizeTaskTitle(job, lang)) }
                )
            }
        }
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; error = null },
            label = { Text(gs.serviceTitleOpt) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("service_title_input")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = km,
                onValueChange = { km = it; error = null },
                label = { Text(cf.odoShortFmt(profile.distanceUnit)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f).testTag("service_km_input")
            )
            DatePickerField(
                label = gs.dateLabel,
                timestamp = date,
                onDateSelected = { date = it },
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = parts,
                onValueChange = { parts = it; sumUp() },
                label = { Text(gs.partsFmt(symbol)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f).testTag("service_parts_input")
            )
            OutlinedTextField(
                value = labor,
                onValueChange = { labor = it; sumUp() },
                label = { Text(gs.laborFmt(symbol)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f).testTag("service_labor_input")
            )
        }
        OutlinedTextField(
            value = total,
            onValueChange = { total = it },
            label = { Text(gs.totalFmt(symbol)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth().testTag("service_total_input")
        )
        OutlinedTextField(
            value = product,
            onValueChange = { product = it },
            label = { Text(gs.productOpt) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = shop,
            onValueChange = { shop = it },
            label = { Text(gs.shopOpt) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text(gs.notesOpt) },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(gs.stampedLabel, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Switch(checked = stamped, onCheckedChange = { stamped = it })
        }
        FormButtons(error = error, saveTag = "service_save_button", onDismiss = onDismiss) {
            val odometer = km.decimal()
            when {
                jobs.isEmpty() && title.isBlank() -> error = gs.errService
                odometer == null -> error = gs.errKm
                else -> {
                    onSave(
                        (initial ?: ServiceRecord(timestamp = date, odometerKm = odometer)).copy(
                            timestamp = date,
                            odometerKm = odometer,
                            title = title.trim(),
                            taskTitles = ServiceRecord.joinTasks(jobs),
                            cost = total.decimal(),
                            partsCost = parts.decimal(),
                            laborCost = labor.decimal(),
                            shop = shop.trim(),
                            product = product.trim(),
                            notes = notes.trim(),
                            stamped = stamped
                        )
                    )
                    onDismiss()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DocumentSheet(
    existing: VehicleDocument?,
    onDismiss: () -> Unit,
    onSave: (VehicleDocument) -> Unit
) {
    val gs = garageStrings
    var type by remember { mutableStateOf(DocumentType.fromKey(existing?.type ?: DocumentType.REGISTRATION.key)) }
    var title by remember { mutableStateOf(existing?.title ?: gs.documentTypes[type].orEmpty()) }
    var number by remember { mutableStateOf(existing?.number.orEmpty()) }
    var expiry by remember { mutableStateOf(existing?.expiryMillis) }
    var notes by remember { mutableStateOf(existing?.notes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    FormSheet(title = if (existing == null) gs.addDocument else gs.editDocument, onDismiss = onDismiss) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DocumentType.entries.forEach { option ->
                FilterChip(
                    selected = type == option,
                    onClick = {
                        // Follow the type only while the title is still the suggested one.
                        if (title.isBlank() || title in gs.documentTypes.values) title = gs.documentTypes[option].orEmpty()
                        type = option
                    },
                    label = { Text(gs.documentTypes[option].orEmpty()) }
                )
            }
        }
        OutlinedTextField(
            value = title,
            onValueChange = { title = it; error = null },
            label = { Text(gs.documentTitleField) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("document_title_input")
        )
        OutlinedTextField(
            value = number,
            onValueChange = { number = it },
            label = { Text(gs.documentNumber) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OptionalDateField(
            label = gs.documentExpiry,
            emptyLabel = gs.noExpiry,
            timestamp = expiry,
            onChange = { expiry = it }
        )
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text(gs.notesOpt) },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        FormButtons(error = error, saveTag = "document_save_button", onDismiss = onDismiss) {
            if (title.isBlank()) {
                error = gs.errDocument
            } else {
                onSave(
                    VehicleDocument(
                        id = existing?.id ?: 0L,
                        type = type.key,
                        title = title.trim(),
                        number = number.trim(),
                        expiryMillis = expiry,
                        notes = notes.trim()
                    )
                )
                onDismiss()
            }
        }
    }
}
