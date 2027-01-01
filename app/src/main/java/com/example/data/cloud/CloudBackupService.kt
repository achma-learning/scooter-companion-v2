package com.example.data.cloud

import android.content.Context
import androidx.annotation.Keep
import com.example.BuildConfig
import com.example.R
import com.example.data.backup.BackupCodec
import com.example.data.backup.BackupSnapshot
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlin.math.roundToInt

/** Metadata describing the latest backup stored in Firestore for a signed-in user. */
@Keep
@IgnoreExtraProperties
data class CloudBackupMetadata(
    val updatedAtMillis: Long = 0L,
    val appVersion: String = "",
    val recordCount: Int = 0,
    val scooterSummary: String = "",
    val schemaVersion: Int = BackupCodec.SCHEMA_VERSION,
    val photosOmitted: Boolean = false
)

/** Result of uploading a snapshot to Firestore. */
data class CloudBackupUploadResult(
    val metadata: CloudBackupMetadata,
    val payloadBytes: Int,
    val photosOmitted: Boolean
)

/** Decoded remote snapshot paired with its cloud metadata for [ImportConfirmDialog] preview. */
data class CloudRestorePreview(
    val snapshot: BackupSnapshot,
    val metadata: CloudBackupMetadata
)

class CloudBackupNotConfiguredException :
    IllegalStateException("Firebase Cloud Backup is not configured on this build")

class CloudBackupTooLargeException(val actualBytes: Int, val maxBytes: Int) :
    IllegalArgumentException("Backup payload ($actualBytes bytes) exceeds safe cloud limit ($maxBytes bytes)")

class CloudBackupNotFoundException :
    NoSuchElementException("No cloud backup found for this Google account")

/** Prepared JSON payload ready for Firestore storage under the 1 MiB document ceiling. */
data class PreparedCloudPayload(
    val payloadJson: String,
    val payloadBytes: Int,
    val photosOmitted: Boolean,
    val recordCount: Int,
    val scooterSummary: String,
    val updatedAtMillis: Long,
    val schemaVersion: Int = BackupCodec.SCHEMA_VERSION
)

/**
 * Pure, JVM-testable payload guard that reuses [BackupCodec.encode] and ensures every Firestore
 * document stays safely below Firestore's 1 MiB limit. If inline base64 photos push the JSON over
 * [maxBytes], photos are stripped from the cloud copy while all structured records remain intact.
 */
object CloudBackupPayloadGuard {
    /** Conservative ceiling (850 KB) leaving generous headroom under Firestore's 1 MiB document limit. */
    const val MAX_CLOUD_PAYLOAD_BYTES = 850_000
    const val MAX_SUMMARY_CHARS = 180

    fun prepare(
        snapshot: BackupSnapshot,
        maxBytes: Int = MAX_CLOUD_PAYLOAD_BYTES
    ): PreparedCloudPayload {
        val fullJson = BackupCodec.encode(snapshot)
        val fullBytes = fullJson.toByteArray(Charsets.UTF_8).size
        val summary = buildScooterSummary(snapshot)

        if (fullBytes <= maxBytes && fullJson.length <= maxBytes) {
            return PreparedCloudPayload(
                payloadJson = fullJson,
                payloadBytes = fullBytes,
                photosOmitted = false,
                recordCount = snapshot.recordCount,
                scooterSummary = summary,
                updatedAtMillis = snapshot.exportedAt.takeIf { it > 0L } ?: System.currentTimeMillis()
            )
        }

        if (snapshot.photoBase64.isNotEmpty()) {
            val stripped = snapshot.copy(photoBase64 = "")
            val strippedJson = BackupCodec.encode(stripped)
            val strippedBytes = strippedJson.toByteArray(Charsets.UTF_8).size
            if (strippedBytes <= maxBytes && strippedJson.length <= maxBytes) {
                return PreparedCloudPayload(
                    payloadJson = strippedJson,
                    payloadBytes = strippedBytes,
                    photosOmitted = true,
                    recordCount = stripped.recordCount,
                    scooterSummary = summary,
                    updatedAtMillis = stripped.exportedAt.takeIf { it > 0L } ?: System.currentTimeMillis()
                )
            }
            throw CloudBackupTooLargeException(strippedBytes, maxBytes)
        }

        throw CloudBackupTooLargeException(fullBytes, maxBytes)
    }

    fun buildScooterSummary(snapshot: BackupSnapshot): String {
        val p = snapshot.profile
        val label = p.makeModel.ifBlank { p.name }.ifBlank { "Scooter" }
        val odo = "${p.odometerKm.roundToInt()} ${p.distanceUnit.ifBlank { "km" }}"
        return "$label • $odo".take(MAX_SUMMARY_CHARS)
    }
}

/** Local preferences for auto-backup toggle and cached last-sync summary (works offline). */
class CloudBackupPrefs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var autoBackupEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_BACKUP, false)
        set(value) {
            prefs.edit().putBoolean(KEY_AUTO_BACKUP, value).apply()
        }

    fun loadLastSyncMetadata(): CloudBackupMetadata? {
        val ts = prefs.getLong(KEY_LAST_SYNC_MILLIS, 0L)
        if (ts <= 0L) return null
        return CloudBackupMetadata(
            updatedAtMillis = ts,
            appVersion = prefs.getString(KEY_LAST_SYNC_VERSION, "").orEmpty(),
            recordCount = prefs.getInt(KEY_LAST_SYNC_RECORDS, 0),
            scooterSummary = prefs.getString(KEY_LAST_SYNC_SUMMARY, "").orEmpty(),
            schemaVersion = prefs.getInt(KEY_LAST_SYNC_SCHEMA, BackupCodec.SCHEMA_VERSION),
            photosOmitted = prefs.getBoolean(KEY_LAST_SYNC_PHOTOS_OMITTED, false)
        )
    }

    fun saveLastSyncMetadata(meta: CloudBackupMetadata) {
        prefs.edit()
            .putLong(KEY_LAST_SYNC_MILLIS, meta.updatedAtMillis)
            .putString(KEY_LAST_SYNC_VERSION, meta.appVersion)
            .putInt(KEY_LAST_SYNC_RECORDS, meta.recordCount)
            .putString(KEY_LAST_SYNC_SUMMARY, meta.scooterSummary)
            .putInt(KEY_LAST_SYNC_SCHEMA, meta.schemaVersion)
            .putBoolean(KEY_LAST_SYNC_PHOTOS_OMITTED, meta.photosOmitted)
            .apply()
    }

    fun clearLastSyncMetadata() {
        prefs.edit()
            .remove(KEY_LAST_SYNC_MILLIS)
            .remove(KEY_LAST_SYNC_VERSION)
            .remove(KEY_LAST_SYNC_RECORDS)
            .remove(KEY_LAST_SYNC_SUMMARY)
            .remove(KEY_LAST_SYNC_SCHEMA)
            .remove(KEY_LAST_SYNC_PHOTOS_OMITTED)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "cloud_backup_prefs"
        private const val KEY_AUTO_BACKUP = "auto_backup_enabled"
        private const val KEY_LAST_SYNC_MILLIS = "last_sync_millis"
        private const val KEY_LAST_SYNC_VERSION = "last_sync_version"
        private const val KEY_LAST_SYNC_RECORDS = "last_sync_records"
        private const val KEY_LAST_SYNC_SUMMARY = "last_sync_summary"
        private const val KEY_LAST_SYNC_SCHEMA = "last_sync_schema"
        private const val KEY_LAST_SYNC_PHOTOS_OMITTED = "last_sync_photos_omitted"
    }
}

/**
 * Private per-user Cloud Backup service backed by Cloud Firestore at `users/{uid}/backups/latest`.
 *
 * - Always resolves Firestore using the provisioned named database ID (`R.string.firestore_database_id`).
 * - Guards Firebase initialization so unconfigured builds and Robolectric tests fail gracefully.
 * - Never executes queries or writes unless a Google user is signed in ([requireUserId]).
 */
class CloudBackupService(
    context: Context,
    private val appVersionProvider: () -> String = { BuildConfig.VERSION_NAME.ifBlank { "1.0" } }
) {
    private val appContext = context.applicationContext
    val prefs = CloudBackupPrefs(appContext)

    private fun resolveFirestore(): FirebaseFirestore? {
        if (!GoogleAuthManager.isFirebaseInitialized(appContext)) return null
        val databaseId = runCatching {
            appContext.getString(R.string.firestore_database_id)
        }.getOrNull()?.trim().orEmpty()
        if (databaseId.isEmpty()) return null
        return runCatching {
            FirebaseFirestore.getInstance(databaseId)
        }.getOrNull()
    }

    private fun requireUserId(): String {
        if (!GoogleAuthManager.isFirebaseInitialized(appContext)) {
            throw CloudBackupNotConfiguredException()
        }
        return Firebase.auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing cloud backup.")
    }

    private fun backupPath(uid: String) = "users/$uid/backups/$BACKUP_DOC_ID"

    private fun backupDocument(db: FirebaseFirestore, uid: String) =
        db.collection(USERS_COLLECTION)
            .document(uid)
            .collection(BACKUPS_SUBCOLLECTION)
            .document(BACKUP_DOC_ID)

    /** Uploads [snapshot] to `users/{uid}/backups/latest`, stripping oversized photos if needed. */
    suspend fun backupSnapshot(snapshot: BackupSnapshot): Result<CloudBackupUploadResult> {
        var path = "users/unauthenticated/backups/$BACKUP_DOC_ID"
        return try {
            val db = resolveFirestore() ?: throw CloudBackupNotConfiguredException()
            val uid = requireUserId()
            path = backupPath(uid)

            val prepared = CloudBackupPayloadGuard.prepare(snapshot)
            val appVersion = appVersionProvider().take(64).ifBlank { "1.0" }
            val payload = mapOf<String, Any>(
                FIELD_PAYLOAD_JSON to prepared.payloadJson,
                FIELD_UPDATED_AT to FieldValue.serverTimestamp(),
                FIELD_UPDATED_AT_MILLIS to prepared.updatedAtMillis,
                FIELD_APP_VERSION to appVersion,
                FIELD_RECORD_COUNT to prepared.recordCount,
                FIELD_SCOOTER_SUMMARY to prepared.scooterSummary,
                FIELD_SCHEMA_VERSION to prepared.schemaVersion,
                FIELD_PHOTOS_OMITTED to prepared.photosOmitted
            )

            backupDocument(db, uid).set(payload).await()

            val meta = CloudBackupMetadata(
                updatedAtMillis = prepared.updatedAtMillis,
                appVersion = appVersion,
                recordCount = prepared.recordCount,
                scooterSummary = prepared.scooterSummary,
                schemaVersion = prepared.schemaVersion,
                photosOmitted = prepared.photosOmitted
            )
            prefs.saveLastSyncMetadata(meta)
            Result.success(
                CloudBackupUploadResult(
                    metadata = meta,
                    payloadBytes = prepared.payloadBytes,
                    photosOmitted = prepared.photosOmitted
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e !is CloudBackupNotConfiguredException && e !is CloudBackupTooLargeException) {
                handleFirestoreError(e, OperationType.WRITE, path)
            }
            Result.failure(e)
        }
    }

    /** Fetches metadata of the signed-in user's latest cloud backup without overwriting local data. */
    suspend fun fetchLatestMetadata(): Result<CloudBackupMetadata?> {
        var path = "users/unauthenticated/backups/$BACKUP_DOC_ID"
        return try {
            val db = resolveFirestore() ?: throw CloudBackupNotConfiguredException()
            val uid = requireUserId()
            path = backupPath(uid)

            val doc = backupDocument(db, uid).get().await()
            if (!doc.exists()) {
                Result.success(null)
            } else {
                val meta = parseMetadata(doc)
                prefs.saveLastSyncMetadata(meta)
                Result.success(meta)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e !is CloudBackupNotConfiguredException) {
                handleFirestoreError(e, OperationType.GET, path)
            }
            Result.failure(e)
        }
    }

    /** Downloads and decodes `users/{uid}/backups/latest` into a [CloudRestorePreview] for confirmation. */
    suspend fun fetchLatestBackup(): Result<CloudRestorePreview> {
        var path = "users/unauthenticated/backups/$BACKUP_DOC_ID"
        return try {
            val db = resolveFirestore() ?: throw CloudBackupNotConfiguredException()
            val uid = requireUserId()
            path = backupPath(uid)

            val doc = backupDocument(db, uid).get().await()
            if (!doc.exists()) {
                return Result.failure(CloudBackupNotFoundException())
            }
            val payloadJson = doc.getString(FIELD_PAYLOAD_JSON).orEmpty()
            require(payloadJson.isNotBlank()) { "Cloud backup payload is empty" }
            val snapshot = BackupCodec.decode(payloadJson)
            val meta = parseMetadata(doc)
            prefs.saveLastSyncMetadata(meta)
            Result.success(CloudRestorePreview(snapshot = snapshot, metadata = meta))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e !is CloudBackupNotConfiguredException && e !is CloudBackupNotFoundException) {
                handleFirestoreError(e, OperationType.GET, path)
            }
            Result.failure(e)
        }
    }

    private fun parseMetadata(doc: DocumentSnapshot): CloudBackupMetadata {
        val serverMillis = doc.getTimestamp(FIELD_UPDATED_AT, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?.toDate()?.time
        val clientMillis = doc.getLong(FIELD_UPDATED_AT_MILLIS) ?: 0L
        return CloudBackupMetadata(
            updatedAtMillis = serverMillis ?: clientMillis,
            appVersion = doc.getString(FIELD_APP_VERSION).orEmpty(),
            recordCount = (doc.getLong(FIELD_RECORD_COUNT) ?: 0L).toInt(),
            scooterSummary = doc.getString(FIELD_SCOOTER_SUMMARY).orEmpty(),
            schemaVersion = (doc.getLong(FIELD_SCHEMA_VERSION) ?: BackupCodec.SCHEMA_VERSION.toLong()).toInt(),
            photosOmitted = doc.getBoolean(FIELD_PHOTOS_OMITTED) ?: false
        )
    }

    companion object {
        const val USERS_COLLECTION = "users"
        const val BACKUPS_SUBCOLLECTION = "backups"
        const val BACKUP_DOC_ID = "latest"

        const val FIELD_PAYLOAD_JSON = "payloadJson"
        const val FIELD_UPDATED_AT = "updatedAt"
        const val FIELD_UPDATED_AT_MILLIS = "updatedAtMillis"
        const val FIELD_APP_VERSION = "appVersion"
        const val FIELD_RECORD_COUNT = "recordCount"
        const val FIELD_SCOOTER_SUMMARY = "scooterSummary"
        const val FIELD_SCHEMA_VERSION = "schemaVersion"
        const val FIELD_PHOTOS_OMITTED = "photosOmitted"
    }
}
