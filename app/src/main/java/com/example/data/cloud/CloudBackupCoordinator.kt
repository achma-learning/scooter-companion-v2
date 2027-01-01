package com.example.data.cloud

import android.content.Context
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.example.data.backup.BackupSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Language-independent feedback events rendered by the UI in FR / AR / EN. */
sealed interface CloudBackupFeedback {
    data class BackupSaved(val recordCount: Int, val photosOmitted: Boolean) : CloudBackupFeedback
    data class Restored(val recordCount: Int) : CloudBackupFeedback
    data object NoCloudBackupFound : CloudBackupFeedback
    data object PayloadTooLarge : CloudBackupFeedback
    data object NotConfigured : CloudBackupFeedback
    data class OperationError(val detail: String?) : CloudBackupFeedback
}

data class CloudBackupUiState(
    val authState: CloudBackupAuthState = CloudBackupAuthState.NotConfigured,
    val lastSync: CloudBackupMetadata? = null,
    val autoBackupEnabled: Boolean = false,
    val isSyncing: Boolean = false,
    val feedback: CloudBackupFeedback? = null,
    val pendingRestore: CloudRestorePreview? = null
)

/**
 * Coordinates optional Google Sign-In, manual Cloud Backup/Restore, and debounced background
 * auto-backup without blocking local-first Room operations or failing offline.
 */
class CloudBackupCoordinator(
    private val authManager: GoogleAuthManager,
    private val backupService: CloudBackupService,
    private val snapshotProvider: suspend () -> BackupSnapshot,
    private val restoreHandler: suspend (BackupSnapshot) -> Result<Unit>,
    private val scope: CoroutineScope,
    private val autoBackupDebounceMs: Long = AUTO_BACKUP_DEBOUNCE_MS
) {
    private val _uiState = MutableStateFlow(
        CloudBackupUiState(
            authState = authManager.authState.value,
            lastSync = backupService.prefs.loadLastSyncMetadata(),
            autoBackupEnabled = backupService.prefs.autoBackupEnabled
        )
    )
    val uiState: StateFlow<CloudBackupUiState> = _uiState.asStateFlow()

    private var autoBackupJob: Job? = null
    private var suppressAutoBackupUntilMs: Long = 0L

    init {
        scope.launch {
            authManager.authState.collect { auth ->
                _uiState.update { it.copy(authState = auth) }
                if (auth is CloudBackupAuthState.SignedIn) {
                    refreshMetadataSilently()
                }
            }
        }
    }

    fun signIn(hostContext: Context) {
        scope.launch {
            _uiState.update { it.copy(feedback = null) }
            val result = authManager.signInInteractive(hostContext)
            result.onSuccess {
                refreshMetadataSilently()
            }.onFailure { err ->
                if (err !is GetCredentialCancellationException) {
                    _uiState.update {
                        it.copy(feedback = CloudBackupFeedback.OperationError(err.localizedMessage))
                    }
                }
            }
        }
    }

    fun signOut(hostContext: Context) {
        autoBackupJob?.cancel()
        autoBackupJob = null
        scope.launch {
            authManager.signOut(hostContext)
            backupService.prefs.clearLastSyncMetadata()
            _uiState.update {
                it.copy(
                    lastSync = null,
                    isSyncing = false,
                    feedback = null,
                    pendingRestore = null
                )
            }
        }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        backupService.prefs.autoBackupEnabled = enabled
        _uiState.update { it.copy(autoBackupEnabled = enabled) }
        if (enabled && _uiState.value.authState is CloudBackupAuthState.SignedIn) {
            notifyLocalDataChanged()
        } else if (!enabled) {
            autoBackupJob?.cancel()
            autoBackupJob = null
        }
    }

    fun backupNow() {
        if (_uiState.value.isSyncing) return
        if (_uiState.value.authState !is CloudBackupAuthState.SignedIn) {
            _uiState.update { it.copy(feedback = CloudBackupFeedback.NotConfigured) }
            return
        }
        autoBackupJob?.cancel()
        scope.launch {
            _uiState.update { it.copy(isSyncing = true, feedback = null) }
            try {
                val snapshot = snapshotProvider()
                backupService.backupSnapshot(snapshot)
                    .onSuccess { uploaded ->
                        _uiState.update {
                            it.copy(
                                isSyncing = false,
                                lastSync = uploaded.metadata,
                                feedback = CloudBackupFeedback.BackupSaved(
                                    recordCount = uploaded.metadata.recordCount,
                                    photosOmitted = uploaded.photosOmitted
                                )
                            )
                        }
                    }
                    .onFailure { err ->
                        val feedback = when (err) {
                            is CloudBackupTooLargeException -> CloudBackupFeedback.PayloadTooLarge
                            is CloudBackupNotConfiguredException -> CloudBackupFeedback.NotConfigured
                            else -> CloudBackupFeedback.OperationError(err.localizedMessage)
                        }
                        _uiState.update { it.copy(isSyncing = false, feedback = feedback) }
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSyncing = false,
                        feedback = CloudBackupFeedback.OperationError(e.localizedMessage)
                    )
                }
            }
        }
    }

    fun requestRestorePreview() {
        if (_uiState.value.isSyncing) return
        if (_uiState.value.authState !is CloudBackupAuthState.SignedIn) return
        scope.launch {
            _uiState.update { it.copy(isSyncing = true, feedback = null) }
            backupService.fetchLatestBackup()
                .onSuccess { preview ->
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            lastSync = preview.metadata,
                            pendingRestore = preview
                        )
                    }
                }
                .onFailure { err ->
                    val feedback = when (err) {
                        is CloudBackupNotFoundException -> CloudBackupFeedback.NoCloudBackupFound
                        is CloudBackupNotConfiguredException -> CloudBackupFeedback.NotConfigured
                        else -> CloudBackupFeedback.OperationError(err.localizedMessage)
                    }
                    _uiState.update { it.copy(isSyncing = false, feedback = feedback) }
                }
        }
    }

    fun dismissRestorePreview() {
        _uiState.update { it.copy(pendingRestore = null) }
    }

    fun confirmRestore() {
        val preview = _uiState.value.pendingRestore ?: return
        _uiState.update { it.copy(pendingRestore = null, isSyncing = true, feedback = null) }
        autoBackupJob?.cancel()
        scope.launch {
            // Suppress auto-backup briefly so restoring doesn't bounce right back to the cloud.
            suppressAutoBackupUntilMs = System.currentTimeMillis() + RESTORE_SUPPRESS_MS
            val res = restoreHandler(preview.snapshot)
            _uiState.update {
                it.copy(
                    isSyncing = false,
                    feedback = if (res.isSuccess) {
                        CloudBackupFeedback.Restored(preview.snapshot.recordCount)
                    } else {
                        CloudBackupFeedback.OperationError(res.exceptionOrNull()?.localizedMessage)
                    }
                )
            }
        }
    }

    /**
     * Schedules a silent, debounced background backup when the user is signed in and Auto-backup
     * is enabled. Never blocks UI or surfaces errors when offline.
     */
    fun notifyLocalDataChanged() {
        val state = _uiState.value
        if (!state.autoBackupEnabled) return
        if (state.authState !is CloudBackupAuthState.SignedIn) return
        if (System.currentTimeMillis() < suppressAutoBackupUntilMs) return

        autoBackupJob?.cancel()
        autoBackupJob = scope.launch {
            delay(autoBackupDebounceMs)
            if (!_uiState.value.autoBackupEnabled) return@launch
            if (_uiState.value.authState !is CloudBackupAuthState.SignedIn) return@launch
            if (_uiState.value.isSyncing) return@launch
            try {
                val snapshot = snapshotProvider()
                backupService.backupSnapshot(snapshot).onSuccess { uploaded ->
                    _uiState.update { it.copy(lastSync = uploaded.metadata) }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Silent best-effort sync; local Room database remains authoritative offline.
            }
        }
    }

    fun clearFeedback() {
        authManager.clearError()
        _uiState.update { it.copy(feedback = null) }
    }

    private fun refreshMetadataSilently() {
        scope.launch {
            backupService.fetchLatestMetadata().onSuccess { meta ->
                if (meta != null) {
                    _uiState.update { it.copy(lastSync = meta) }
                }
            }
        }
    }

    companion object {
        const val AUTO_BACKUP_DEBOUNCE_MS = 4_000L
        private const val RESTORE_SUPPRESS_MS = 8_000L
    }
}
