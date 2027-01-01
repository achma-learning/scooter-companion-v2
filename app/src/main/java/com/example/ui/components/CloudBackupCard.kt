package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.cloud.CloudBackupAuthState
import com.example.data.cloud.CloudBackupFeedback
import com.example.data.cloud.CloudBackupUiState
import com.example.ui.i18n.CloudBackupStrings
import com.example.ui.i18n.cloudBackupStrings

/**
 * Optional Google Account & Cloud Backup card placed alongside the local JSON backup card
 * in Settings. Supports FR / AR (RTL) / EN with zero button clipping and 48.dp touch targets.
 */
@Composable
fun CloudBackupCard(
    cloudState: CloudBackupUiState,
    currentRecordCount: Int,
    onSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onBackupNow: () -> Unit,
    onRequestRestore: () -> Unit,
    onConfirmRestore: () -> Unit,
    onDismissRestore: () -> Unit,
    onToggleAutoBackup: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val cs = cloudBackupStrings
    val authState = cloudState.authState

    ScooterCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_cloud_backup_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when (authState) {
                                is CloudBackupAuthState.SignedIn -> MaterialTheme.colorScheme.primaryContainer
                                is CloudBackupAuthState.NotConfigured -> MaterialTheme.colorScheme.surfaceVariant
                                else -> MaterialTheme.colorScheme.secondaryContainer
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (authState) {
                            is CloudBackupAuthState.SignedIn -> Icons.Outlined.CloudDone
                            is CloudBackupAuthState.NotConfigured -> Icons.Outlined.CloudOff
                            else -> Icons.Rounded.CloudQueue
                        },
                        contentDescription = null,
                        tint = when (authState) {
                            is CloudBackupAuthState.SignedIn -> MaterialTheme.colorScheme.onPrimaryContainer
                            is CloudBackupAuthState.NotConfigured -> MaterialTheme.colorScheme.onSurfaceVariant
                            else -> MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = cs.cardTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = when (authState) {
                            is CloudBackupAuthState.NotConfigured -> MaterialTheme.colorScheme.surfaceVariant
                            is CloudBackupAuthState.SignedIn -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.secondaryContainer
                        }
                    ) {
                        Text(
                            text = when (authState) {
                                is CloudBackupAuthState.NotConfigured -> cs.localActiveBadge
                                is CloudBackupAuthState.SignedIn -> cs.signedInAs
                                else -> cs.optionalBadge
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when (authState) {
                                is CloudBackupAuthState.NotConfigured -> MaterialTheme.colorScheme.onSurfaceVariant
                                is CloudBackupAuthState.SignedIn -> MaterialTheme.colorScheme.onPrimaryContainer
                                else -> MaterialTheme.colorScheme.onSecondaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            when (authState) {
                CloudBackupAuthState.NotConfigured -> {
                    Text(
                        text = cs.notConfiguredTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = cs.notConfiguredBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = cs.notConfiguredSetupHint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                CloudBackupAuthState.Working -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = cs.signingInLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                CloudBackupAuthState.SignedOut -> {
                    Text(
                        text = cs.signedOutBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onSignIn,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("cloud_sign_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = cs.signInButton,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }

                is CloudBackupAuthState.Error -> {
                    Text(
                        text = authState.message.ifBlank { cs.genericErrorMsg },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(
                        onClick = onSignIn,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("cloud_retry_sign_in_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.size(8.dp))
                        Text(
                            text = cs.signInButton,
                            textAlign = TextAlign.Center,
                            maxLines = 2
                        )
                    }
                }

                is CloudBackupAuthState.SignedIn -> {
                    // Signed-in account identity & Sign out
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                authState.displayName?.takeIf { it.isNotBlank() }?.let { name ->
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = authState.email?.takeIf { it.isNotBlank() } ?: authState.uid,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TextButton(
                                onClick = onSignOut,
                                enabled = !cloudState.isSyncing,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("cloud_sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                                    contentDescription = cs.signOutButton,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.size(4.dp))
                                Text(cs.signOutButton, maxLines = 1)
                            }
                        }
                    }

                    // Last sync status
                    val lastSync = cloudState.lastSync
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (lastSync != null && lastSync.updatedAtMillis > 0L) {
                            Text(
                                text = cs.lastSyncFmt(
                                    Formatters.date(lastSync.updatedAtMillis),
                                    lastSync.recordCount
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (lastSync.scooterSummary.isNotBlank()) {
                                Text(
                                    text = lastSync.scooterSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (lastSync.photosOmitted) {
                                Text(
                                    text = cs.photosOmittedTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Text(
                                text = cs.noCloudBackupYet,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Stacked full-width action buttons so French / Arabic / English labels never overflow
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = onBackupNow,
                            enabled = !cloudState.isSyncing,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("cloud_backup_now_button")
                        ) {
                            if (cloudState.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(cs.syncingLabel, maxLines = 1)
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.CloudUpload,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.size(8.dp))
                                Text(
                                    text = cs.backupNowButton,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onRequestRestore,
                            enabled = !cloudState.isSyncing,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("cloud_restore_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CloudDownload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                text = cs.restoreFromGoogleButton,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Auto-backup switch
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = cs.autoBackupTitle,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = cs.autoBackupSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = cloudState.autoBackupEnabled,
                            onCheckedChange = onToggleAutoBackup,
                            modifier = Modifier.testTag("cloud_auto_backup_switch")
                        )
                    }
                }
            }

            // Inline feedback banner
            cloudState.feedback?.let { fb ->
                val isError = fb is CloudBackupFeedback.OperationError ||
                    fb is CloudBackupFeedback.PayloadTooLarge ||
                    fb is CloudBackupFeedback.NotConfigured
                Text(
                    text = formatCloudFeedback(fb, cs),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("cloud_backup_feedback")
                )
            }
        }
    }

    // Reuse the exact existing ImportConfirmDialog preview before overwriting local Room data
    cloudState.pendingRestore?.let { preview ->
        ImportConfirmDialog(
            snapshot = preview.snapshot,
            currentRecordCount = currentRecordCount,
            onDismiss = onDismissRestore,
            onConfirm = onConfirmRestore
        )
    }
}

private fun formatCloudFeedback(
    feedback: CloudBackupFeedback,
    cs: CloudBackupStrings
): String = when (feedback) {
    is CloudBackupFeedback.BackupSaved -> if (feedback.photosOmitted) {
        cs.backupSavedNoPhotoFmt(feedback.recordCount)
    } else {
        cs.backupSavedFmt(feedback.recordCount)
    }
    is CloudBackupFeedback.Restored -> cs.restoreSuccessFmt(feedback.recordCount)
    CloudBackupFeedback.NoCloudBackupFound -> cs.noCloudBackupFoundMsg
    CloudBackupFeedback.PayloadTooLarge -> cs.payloadTooLargeMsg
    CloudBackupFeedback.NotConfigured -> cs.notConfiguredTitle
    is CloudBackupFeedback.OperationError -> feedback.detail?.takeIf { it.isNotBlank() } ?: cs.genericErrorMsg
}
