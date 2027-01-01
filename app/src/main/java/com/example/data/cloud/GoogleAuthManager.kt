package com.example.data.cloud

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.BuildConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Auth state for optional Google Cloud Backup.
 * When Firebase or the OAuth Web Client ID is absent (e.g. local forks or JVM unit tests),
 * the state remains [NotConfigured] without crashing the app.
 */
sealed interface CloudBackupAuthState {
    data object NotConfigured : CloudBackupAuthState
    data object SignedOut : CloudBackupAuthState
    data class SignedIn(
        val uid: String,
        val email: String?,
        val displayName: String?
    ) : CloudBackupAuthState
    data object Working : CloudBackupAuthState
    data class Error(val message: String) : CloudBackupAuthState
}

/**
 * Manages optional Google Sign-In using Jetpack Credential Manager paired with Firebase Auth.
 *
 * - Interactive sign-in uses [GetSignInWithGoogleOption] (single option per request for API 36 safety).
 * - Optional silent re-auth uses [GetGoogleIdOption] in a separate request.
 * - Never calls anonymous auth or email/password auth.
 * - Safely guards [FirebaseApp.getApps] so unconfigured forks and Robolectric tests never crash.
 */
class GoogleAuthManager(
    context: Context,
    private val buildConfigClientId: String = BuildConfig.GOOGLE_WEB_CLIENT_ID
) {
    private val appContext = context.applicationContext
    private val _authState = MutableStateFlow<CloudBackupAuthState>(CloudBackupAuthState.NotConfigured)
    val authState: StateFlow<CloudBackupAuthState> = _authState.asStateFlow()

    private var authListener: FirebaseAuth.AuthStateListener? = null
    private var firebaseAuth: FirebaseAuth? = null

    init {
        refreshConfiguration()
    }

    /** Re-evaluates Firebase initialization and active session state safely. */
    fun refreshConfiguration() {
        val firebaseReady = isFirebaseInitialized(appContext)
        val clientId = resolveWebClientId(
            buildConfigClientId = buildConfigClientId,
            resourceClientId = readDefaultWebClientId(appContext)
        )
        if (!firebaseReady || clientId == null) {
            detachListener()
            _authState.value = CloudBackupAuthState.NotConfigured
            return
        }

        val auth = runCatching { Firebase.auth }.getOrNull()
        if (auth == null) {
            detachListener()
            _authState.value = CloudBackupAuthState.NotConfigured
            return
        }

        firebaseAuth = auth
        _authState.value = auth.currentUser.toAuthState()

        if (authListener == null) {
            val listener = FirebaseAuth.AuthStateListener { updatedAuth ->
                val user = updatedAuth.currentUser
                if (user != null) {
                    _authState.value = user.toAuthState()
                } else if (_authState.value !is CloudBackupAuthState.Working) {
                    _authState.value = CloudBackupAuthState.SignedOut
                }
            }
            authListener = listener
            auth.addAuthStateListener(listener)
        }
    }

    fun isConfigured(): Boolean =
        isFirebaseInitialized(appContext) &&
            resolveWebClientId(buildConfigClientId, readDefaultWebClientId(appContext)) != null

    fun currentUid(): String? = runCatching {
        if (!isFirebaseInitialized(appContext)) null else firebaseAuth?.currentUser?.uid
    }.getOrNull()?.takeIf { it.isNotBlank() }

    /**
     * Interactive Google Sign-In flow launched from Settings.
     * Unwraps [ContextWrapper] safely via [findActivity] and uses a single
     * [GetSignInWithGoogleOption] per [GetCredentialRequest].
     */
    suspend fun signInInteractive(hostContext: Context): Result<CloudBackupAuthState.SignedIn> {
        val clientId = resolveWebClientId(buildConfigClientId, readDefaultWebClientId(appContext))
        val auth = firebaseAuth ?: runCatching {
            if (isFirebaseInitialized(appContext)) Firebase.auth else null
        }.getOrNull()

        if (clientId == null || auth == null) {
            _authState.value = CloudBackupAuthState.NotConfigured
            return Result.failure(IllegalStateException("Google Cloud Backup is not configured"))
        }

        val activity = hostContext.findActivity()
            ?: return Result.failure(IllegalStateException("Unable to launch Google Sign-In without an Activity context"))

        _authState.value = CloudBackupAuthState.Working
        val credentialManager = CredentialManager.create(activity)
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()

        return try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = auth.signInWithCredential(firebaseCredential).await()
                val user = authResult.user
                    ?: throw IllegalStateException("Signed in without a Firebase user")
                val signedIn = CloudBackupAuthState.SignedIn(
                    uid = user.uid,
                    email = user.email,
                    displayName = user.displayName
                )
                _authState.value = signedIn
                Result.success(signedIn)
            } else {
                val msg = "Unexpected credential type"
                _authState.value = CloudBackupAuthState.Error(msg)
                Result.failure(IllegalStateException(msg))
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
            _authState.value = auth.currentUser.toAuthState()
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            val message = e.localizedMessage ?: "Google Sign-In failed"
            _authState.value = CloudBackupAuthState.Error(message)
            Result.failure(e)
        }
    }

    /**
     * Optional silent sign-in for previously authorized accounts using [GetGoogleIdOption]
     * in its own single-option [GetCredentialRequest]. Never shows an error banner on miss.
     */
    suspend fun attemptSilentSignIn(hostContext: Context): Boolean {
        val auth = firebaseAuth ?: return false
        if (auth.currentUser != null) {
            _authState.value = auth.currentUser.toAuthState()
            return true
        }
        val clientId = resolveWebClientId(buildConfigClientId, readDefaultWebClientId(appContext))
            ?: return false
        val activity = hostContext.findActivity() ?: return false

        val credentialManager = CredentialManager.create(activity)
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        return try {
            val credential = credentialManager.getCredential(activity, request).credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val idToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                auth.signInWithCredential(GoogleAuthProvider.getCredential(idToken, null)).await()
                _authState.value = auth.currentUser.toAuthState()
                auth.currentUser != null
            } else {
                false
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: NoCredentialException) {
            false
        } catch (e: Exception) {
            Log.w(TAG, "Silent Google Sign-In skipped: ${e.message}")
            false
        }
    }

    /** Clears Credential Manager state and signs out from Firebase Auth inside [NonCancellable]. */
    suspend fun signOut(hostContext: Context = appContext) {
        withContext(NonCancellable) {
            runCatching {
                CredentialManager.create(hostContext).clearCredentialState(ClearCredentialStateRequest())
            }.onFailure { e ->
                Log.w(TAG, "Failed to clear credential state: ${e.message}")
            }
            runCatching {
                firebaseAuth?.signOut()
            }
            _authState.value = if (isConfigured()) {
                CloudBackupAuthState.SignedOut
            } else {
                CloudBackupAuthState.NotConfigured
            }
        }
    }

    fun clearError() {
        if (_authState.value is CloudBackupAuthState.Error) {
            _authState.value = if (isConfigured()) {
                firebaseAuth?.currentUser.toAuthState()
            } else {
                CloudBackupAuthState.NotConfigured
            }
        }
    }

    fun dispose() {
        detachListener()
    }

    private fun detachListener() {
        val listener = authListener
        if (listener != null) {
            runCatching { firebaseAuth?.removeAuthStateListener(listener) }
            authListener = null
        }
    }

    companion object {
        private const val TAG = "Auth"

        private val PLACEHOLDER_PREFIXES = listOf(
            "YOUR_",
            "REPLACE_",
            "GOOGLE_WEB_CLIENT_ID"
        )

        /**
         * Safely checks whether Firebase has been initialized for [context].
         * Returns false on unconfigured forks or JVM unit tests where no google-services.json was loaded.
         */
        fun isFirebaseInitialized(context: Context): Boolean = runCatching {
            FirebaseApp.getApps(context).isNotEmpty()
        }.getOrDefault(false)

        /**
         * Resolves the OAuth Web Client ID, preferring an explicit [buildConfigClientId] override
         * and falling back to [resourceClientId] (`R.string.default_web_client_id`).
         */
        fun resolveWebClientId(
            buildConfigClientId: String?,
            resourceClientId: String?
        ): String? {
            val fromBuildConfig = sanitizeClientId(buildConfigClientId)
            if (fromBuildConfig != null) return fromBuildConfig
            return sanitizeClientId(resourceClientId)
        }

        internal fun sanitizeClientId(raw: String?): String? {
            val trimmed = raw?.trim().orEmpty()
            if (trimmed.isEmpty()) return null
            if (PLACEHOLDER_PREFIXES.any { trimmed.startsWith(it, ignoreCase = true) }) return null
            return trimmed
        }

        internal fun readDefaultWebClientId(context: Context): String? = runCatching {
            val resId = context.resources.getIdentifier(
                "default_web_client_id",
                "string",
                context.packageName
            )
            if (resId == 0) null else context.getString(resId)
        }.getOrNull()

        private fun FirebaseUser?.toAuthState(): CloudBackupAuthState = if (this == null) {
            CloudBackupAuthState.SignedOut
        } else {
            CloudBackupAuthState.SignedIn(
                uid = uid,
                email = email,
                displayName = displayName
            )
        }

        private tailrec fun Context?.findActivity(): Activity? = when (this) {
            is Activity -> this
            is ContextWrapper -> baseContext.findActivity()
            else -> null
        }
    }
}
