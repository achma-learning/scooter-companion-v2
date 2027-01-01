package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.DocumentType
import com.example.data.local.ServiceRecord
import com.example.data.local.VehicleDocument
import com.example.domain.CalendarDays
import com.example.ui.components.Formatters
import com.example.ui.components.ScooterCard
import com.example.ui.components.StatusPill
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.MaintenanceLocalizer
import com.example.ui.i18n.garageStrings
import com.example.ui.viewmodel.ReminderUrgency
import com.example.ui.viewmodel.ScooterUiState

/** Every service, newest first, with what it cost. */
@Composable
fun LogbookScreen(
    uiState: ScooterUiState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (ServiceRecord) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val gs = garageStrings
    val profile = uiState.profile
    DetailList(
        title = gs.logbookTitle,
        subtitle = gs.logbookSub,
        addLabel = gs.addService,
        addTag = "logbook_add_button",
        onBack = onBack,
        onAdd = onAdd,
        modifier = modifier
    ) {
        if (uiState.serviceRecords.isEmpty()) {
            item { EmptyNote(gs.logbookEmpty) }
        } else {
            item {
                ScooterCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                gs.logbookSpent,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                Formatters.currency(uiState.totalServiceSpend, profile.currencySymbol),
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                        Text(
                            gs.logbookCountFmt(uiState.serviceRecords.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            items(uiState.serviceRecords, key = { it.id }) { record ->
                ServiceRecordCard(
                    record = record,
                    currencySymbol = profile.currencySymbol,
                    distanceUnit = profile.distanceUnit,
                    onClick = { onEdit(record) },
                    onDelete = { onDelete(record.id) }
                )
            }
        }
    }
}

@Composable
private fun ServiceRecordCard(
    record: ServiceRecord,
    currencySymbol: String,
    distanceUnit: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val gs = garageStrings
    val lang = LocalAppStrings.current.language
    ScooterCard(
        modifier = Modifier.fillMaxWidth().testTag("service_record_${record.id}"),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(MaintenanceLocalizer.localizeServiceRecordTitle(record, lang), style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${Formatters.date(record.timestamp)} • ${Formatters.odometer(record.odometerKm, distanceUnit)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                record.cost?.let {
                    Text(Formatters.currency(it, currencySymbol), style = MaterialTheme.typography.titleSmall)
                }
                DeleteButton("delete_service_${record.id}", onDelete)
            }
            // Jobs are already in the title unless the visit has a name of its own.
            val details = listOfNotNull(
                record.tasks.joinToString(" + ") { MaintenanceLocalizer.localizeTaskTitle(it, lang) }
                    .takeIf { record.title.isNotBlank() && it.isNotBlank() },
                listOf(record.product, record.shop).filter { it.isNotBlank() }.joinToString(" • ").takeIf { it.isNotBlank() },
                listOfNotNull(
                    record.partsCost?.let { "${gs.partsFmt(currencySymbol)}: ${Formatters.currency(it, "").trim()}" },
                    record.laborCost?.let { "${gs.laborFmt(currencySymbol)}: ${Formatters.currency(it, "").trim()}" }
                ).joinToString(" • ").takeIf { it.isNotBlank() },
                gs.stampedLabel.takeIf { record.stamped },
                record.notes.takeIf { it.isNotBlank() }
            )
            details.forEach {
                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun DocumentsScreen(
    uiState: ScooterUiState,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (VehicleDocument) -> Unit,
    onDelete: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val gs = garageStrings
    DetailList(
        title = gs.documentsTitle,
        subtitle = gs.documentsSub,
        addLabel = gs.addDocument,
        addTag = "documents_add_button",
        onBack = onBack,
        onAdd = onAdd,
        modifier = modifier
    ) {
        if (uiState.documents.isEmpty()) {
            item { EmptyNote(gs.documentsEmpty) }
        }
        items(uiState.documents, key = { it.id }) { doc ->
            DocumentCard(doc, onClick = { onEdit(doc) }, onDelete = { onDelete(doc.id) })
        }
    }
}

@Composable
private fun DocumentCard(doc: VehicleDocument, onClick: () -> Unit, onDelete: () -> Unit) {
    val gs = garageStrings
    val s = LocalAppStrings.current
    val type = DocumentType.fromKey(doc.type)
    ScooterCard(modifier = Modifier.fillMaxWidth().testTag("document_${doc.id}"), onClick = onClick) {
        Row(
            modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(doc.title, style = MaterialTheme.typography.titleSmall)
                val typeLabel = gs.documentTypes[type].orEmpty()
                val line = listOf(typeLabel.takeIf { it != doc.title }.orEmpty(), doc.number).filter { it.isNotBlank() }
                if (line.isNotEmpty()) {
                    Text(
                        line.joinToString(" • "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                doc.expiryMillis?.let { expiry ->
                    Text(
                        "${s.expiresOnPrefix} ${Formatters.date(expiry)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (doc.notes.isNotBlank()) {
                    Text(doc.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            doc.expiryMillis?.let { expiry ->
                val days = CalendarDays.between(System.currentTimeMillis(), expiry)
                StatusPill(
                    urgency = when {
                        days < 0 -> ReminderUrgency.OVERDUE
                        days <= type.remindDays -> ReminderUrgency.DUE_SOON
                        else -> ReminderUrgency.OK
                    },
                    label = when {
                        days < 0 -> s.expiredDaysAgoFmt(-days)
                        days == 0 -> s.expiresToday
                        else -> s.daysLeftFmt(days)
                    }
                )
            }
            DeleteButton("delete_document_${doc.id}", onDelete)
        }
    }
}

/** A row in another screen that opens one of these lists. */
@Composable
fun DetailLinkCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    testTag: String,
    onClick: () -> Unit
) {
    ScooterCard(modifier = Modifier.fillMaxWidth().testTag(testTag), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DetailList(
    title: String,
    subtitle: String,
    addLabel: String,
    addTag: String,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier,
    content: LazyListScope.() -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = garageStrings.back)
                }
                Column {
                    Text(title, style = MaterialTheme.typography.headlineMedium)
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Button(
                onClick = onAdd,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag(addTag)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(addLabel)
            }
        }
        content()
    }
}

@Composable
private fun DeleteButton(tag: String, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = Modifier.testTag(tag)) {
        Icon(
            Icons.Outlined.Delete,
            contentDescription = garageStrings.delete,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun EmptyNote(text: String) {
    ScooterCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(18.dp)
        )
    }
}
