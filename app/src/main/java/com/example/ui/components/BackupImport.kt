package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.backup.BackupCodec
import com.example.data.backup.BackupSnapshot
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.garageStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Opens a save file (v2's own or v1's), shows what is inside and what it replaces, and only
 * imports once the owner agrees. Returns the action that starts it.
 */
@Composable
fun rememberBackupImporter(
    currentRecordCount: Int,
    onRestore: suspend (BackupSnapshot) -> Result<Unit>,
    onMessage: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val gs = garageStrings
    var pending by remember { mutableStateOf<BackupSnapshot?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val maxBackupBytes = 10 * 1024 * 1024
                    val raw = context.contentResolver.openInputStream(uri)?.use { input ->
                        val out = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            total += read
                            if (total > maxBackupBytes) {
                                throw IllegalArgumentException("Backup file too large")
                            }
                            out.write(buffer, 0, read)
                        }
                        String(out.toByteArray(), Charsets.UTF_8)
                    } ?: error("Cannot read file")
                    BackupCodec.decode(raw)
                }
            }.onSuccess { pending = it }.onFailure { onMessage(gs.importInvalid) }
        }
    }

    pending?.let { snapshot ->
        ImportConfirmDialog(
            snapshot = snapshot,
            currentRecordCount = currentRecordCount,
            onDismiss = { pending = null },
            onConfirm = {
                pending = null
                scope.launch {
                    onMessage(
                        if (onRestore(snapshot).isSuccess) gs.importDoneFmt(snapshot.recordCount) else gs.importFailed
                    )
                }
            }
        )
    }

    // Some file managers label .json files as text or as unknown, so accept any type.
    return { launcher.launch(arrayOf("application/json", "*/*")) }
}

@Composable
fun ImportConfirmDialog(
    snapshot: BackupSnapshot,
    currentRecordCount: Int,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val gs = garageStrings
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(gs.importConfirmTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (snapshot.isFromV1) gs.fromV1 else gs.fromV2,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${snapshot.profile.name} • ${Formatters.odometer(snapshot.profile.odometerKm, snapshot.profile.distanceUnit)}",
                    style = MaterialTheme.typography.titleSmall
                )
                listOf(
                    snapshot.serviceRecords.size to gs.countServicesFmt,
                    snapshot.fuelLogs.size to gs.countFuelFmt,
                    snapshot.insurancePolicies.size to gs.countInsuranceFmt,
                    snapshot.expenses.size to gs.countExpensesFmt,
                    snapshot.documents.size to gs.countDocumentsFmt
                ).forEach { (count, label) ->
                    if (count > 0) Text("• ${label(count)}", style = MaterialTheme.typography.bodyMedium)
                }
                if (snapshot.skippedRows > 0) {
                    Text(
                        text = gs.skippedFmt(snapshot.skippedRows),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                if (currentRecordCount > 0) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = gs.replacesFmt(currentRecordCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onConfirm, modifier = Modifier.testTag("import_confirm_button")) { Text(gs.replaceButton) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(LocalExtraStrings.current.cancel) } }
    )
}

/** Shown on an empty garage, so someone moving from v1 finds the import without looking for it. */
@Composable
fun ImportFromV1Card(onImport: () -> Unit, modifier: Modifier = Modifier) {
    val gs = garageStrings
    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_import_card"),
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(gs.importTitle, style = MaterialTheme.typography.titleMedium)
            Text(
                text = gs.importBody,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onImport,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("home_import_button")
            ) {
                Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(8.dp))
                Text(gs.importButton)
            }
        }
    }
}
