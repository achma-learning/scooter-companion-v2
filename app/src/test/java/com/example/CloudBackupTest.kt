package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupCodec
import com.example.data.backup.BackupSnapshot
import com.example.data.cloud.CloudBackupAuthState
import com.example.data.cloud.CloudBackupFeedback
import com.example.data.cloud.CloudBackupMetadata
import com.example.data.cloud.CloudBackupNotConfiguredException
import com.example.data.cloud.CloudBackupPayloadGuard
import com.example.data.cloud.CloudBackupPrefs
import com.example.data.cloud.CloudBackupService
import com.example.data.cloud.CloudBackupTooLargeException
import com.example.data.cloud.CloudBackupUiState
import com.example.data.cloud.GoogleAuthManager
import com.example.data.local.Expense
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.OdometerReading
import com.example.data.local.ScooterProfile
import com.example.data.local.ServiceRecord
import com.example.data.local.VehicleDocument
import com.example.ui.components.CloudBackupCard
import com.example.ui.components.Formatters
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.cloudBackupStringsFor
import com.example.ui.i18n.extraStringsFor
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.ScooterCompanionTheme
import com.google.firebase.FirebaseApp
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CloudBackupTest {

    @get:Rule
    val compose = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        // Ensure clean unconfigured Firebase state in Robolectric unit tests.
        FirebaseApp.clearInstancesForTest()
    }

    private fun sampleSnapshot(photoBase64: String = ""): BackupSnapshot = BackupSnapshot(
        profile = ScooterProfile(
            name = "SYM Symphony ST 50",
            brand = "SYM",
            modelName = "Symphony ST 50",
            catalogId = "sym_symphony_st_50",
            makeModel = "SYM Symphony ST 50",
            year = 2025,
            odometerKm = 3250.0,
            tankCapacityLiters = 6.8,
            currencySymbol = "DH",
            currencyCode = "MAD",
            countryCode = "MA",
            countryName = "Morocco"
        ),
        fuelLogs = listOf(
            FuelLog(
                timestamp = 1750000000000L,
                odometerKm = 3200.0,
                liters = 4.2,
                totalCost = 60.0,
                pricePerLiter = 14.28,
                isFullTank = true,
                station = "Afriquia",
                notes = "SP95"
            )
        ),
        expenses = listOf(
            Expense(
                timestamp = 1750100000000L,
                title = "LS2 Airflow",
                category = "GEAR",
                amount = 800.0,
                odometerKm = 3220.0,
                notes = "Jet helmet"
            )
        ),
        maintenanceTasks = listOf(
            MaintenanceTask(
                title = "Engine Oil",
                category = "OIL_CHANGE",
                lastServiceDate = 1749000000000L,
                lastServiceKm = 3000.0,
                intervalKm = 2500.0,
                intervalDays = 180,
                notes = "10W-40 JASO MB"
            )
        ),
        insurancePolicies = listOf(
            InsurancePolicy(
                provider = "RMA",
                policyNumber = "MA-4421",
                coverageType = "RC",
                startDate = 1740000000000L,
                expiryDate = 1771536000000L,
                premiumAmount = 1850.0,
                reminderDaysBefore = 30,
                notes = "Cyclomoteur 50cc"
            )
        ),
        serviceRecords = listOf(
            ServiceRecord(
                timestamp = 1749000000000L,
                odometerKm = 3000.0,
                title = "Vidange 3000 km",
                taskTitles = "Engine Oil",
                cost = 140.0,
                shop = "Atelier Gueliz"
            )
        ),
        documents = listOf(
            VehicleDocument(
                type = "registration",
                title = "Carte grise",
                number = "CG-2025-88",
                expiryMillis = null,
                notes = "Original"
            )
        ),
        odometerReadings = listOf(
            OdometerReading(timestamp = 1750000000000L, odometerKm = 3250.0)
        ),
        photoBase64 = photoBase64,
        exportedAt = 1750200000000L
    )

    @Test
    fun payloadGuardPreservesSmallPhotoAndRoundTripsViaBackupCodec() {
        val snapshot = sampleSnapshot(photoBase64 = "SMALL_BASE64_PHOTO_DATA")
        val prepared = CloudBackupPayloadGuard.prepare(snapshot)

        assertFalse(prepared.photosOmitted)
        assertTrue(prepared.payloadBytes <= CloudBackupPayloadGuard.MAX_CLOUD_PAYLOAD_BYTES)
        assertEquals(snapshot.recordCount, prepared.recordCount)
        assertTrue(prepared.scooterSummary.contains("SYM Symphony ST 50"))

        val decoded = BackupCodec.decode(prepared.payloadJson)
        assertEquals("SYM Symphony ST 50", decoded.profile.name)
        assertEquals("SMALL_BASE64_PHOTO_DATA", decoded.photoBase64)
        assertEquals(1, decoded.fuelLogs.size)
        assertEquals(1, decoded.expenses.size)
        assertEquals(1, decoded.maintenanceTasks.size)
        assertEquals(1, decoded.insurancePolicies.size)
        assertEquals(1, decoded.serviceRecords.size)
        assertEquals(1, decoded.documents.size)
        assertEquals(1, decoded.odometerReadings.size)
    }

    @Test
    fun payloadGuardStripsOversizedPhotoWhileKeepingAllRecordsIntact() {
        val hugePhoto = "A".repeat(CloudBackupPayloadGuard.MAX_CLOUD_PAYLOAD_BYTES + 10_000)
        val snapshot = sampleSnapshot(photoBase64 = hugePhoto)

        val prepared = CloudBackupPayloadGuard.prepare(snapshot)

        assertTrue(prepared.photosOmitted)
        assertTrue(prepared.payloadBytes <= CloudBackupPayloadGuard.MAX_CLOUD_PAYLOAD_BYTES)
        assertEquals(snapshot.recordCount, prepared.recordCount)

        val decoded = BackupCodec.decode(prepared.payloadJson)
        assertEquals("", decoded.photoBase64)
        assertEquals("LS2 Airflow", decoded.expenses.first().title)
        assertEquals("RMA", decoded.insurancePolicies.first().provider)
        assertEquals("Carte grise", decoded.documents.first().title)
        assertEquals("Vidange 3000 km", decoded.serviceRecords.first().title)
    }

    @Test
    fun payloadGuardRejectsOversizedNonPhotoPayload() {
        val snapshot = sampleSnapshot(photoBase64 = "")
        assertThrows(CloudBackupTooLargeException::class.java) {
            CloudBackupPayloadGuard.prepare(snapshot, maxBytes = 100)
        }
    }

    @Test
    fun resolveWebClientIdPrefersValidBuildConfigAndFiltersPlaceholders() {
        assertEquals(
            "custom-client-id-123",
            GoogleAuthManager.resolveWebClientId("custom-client-id-123", "res-client-id-456")
        )
        assertEquals(
            "res-client-id-456",
            GoogleAuthManager.resolveWebClientId("", "res-client-id-456")
        )
        assertEquals(
            "res-client-id-456",
            GoogleAuthManager.resolveWebClientId("YOUR_GOOGLE_WEB_CLIENT_ID", "res-client-id-456")
        )
        assertNull(
            GoogleAuthManager.resolveWebClientId("GOOGLE_WEB_CLIENT_ID_PLACEHOLDER", "   ")
        )
        // Dynamic lookup via Resources.getIdentifier works safely whether or not google-services.json populated it
        val dynamicFallback = GoogleAuthManager.readDefaultWebClientId(context)
        val resolvedFromFallback = GoogleAuthManager.resolveWebClientId("", dynamicFallback)
        assertEquals(GoogleAuthManager.sanitizeClientId(dynamicFallback), resolvedFromFallback)
    }

    @Test
    fun unconfiguredFirebaseFallsBackSafelyWithoutCrashing() = runTest {
        assertFalse(GoogleAuthManager.isFirebaseInitialized(context))

        val authManager = GoogleAuthManager(context, buildConfigClientId = "")
        assertEquals(CloudBackupAuthState.NotConfigured, authManager.authState.value)
        assertFalse(authManager.isConfigured())
        assertNull(authManager.currentUid())

        val signInResult = authManager.signInInteractive(context)
        assertTrue(signInResult.isFailure)
        assertEquals(CloudBackupAuthState.NotConfigured, authManager.authState.value)

        val service = CloudBackupService(context)
        val uploadResult = service.backupSnapshot(sampleSnapshot())
        assertTrue(uploadResult.isFailure)
        assertTrue(uploadResult.exceptionOrNull() is CloudBackupNotConfiguredException)

        val metaResult = service.fetchLatestMetadata()
        assertTrue(metaResult.isFailure)
        assertTrue(metaResult.exceptionOrNull() is CloudBackupNotConfiguredException)

        val restoreResult = service.fetchLatestBackup()
        assertTrue(restoreResult.isFailure)
        assertTrue(restoreResult.exceptionOrNull() is CloudBackupNotConfiguredException)

        authManager.dispose()
    }

    @Test
    fun cloudBackupPrefsPersistsAutoBackupAndLastSyncMetadata() {
        val prefs = CloudBackupPrefs(context)
        prefs.autoBackupEnabled = false
        prefs.clearLastSyncMetadata()

        assertFalse(prefs.autoBackupEnabled)
        assertNull(prefs.loadLastSyncMetadata())

        prefs.autoBackupEnabled = true
        val saved = CloudBackupMetadata(
            updatedAtMillis = 1750300000000L,
            appVersion = "9.0",
            recordCount = 14,
            scooterSummary = "Kymco Agility 50 • 4200 km",
            schemaVersion = 2,
            photosOmitted = true
        )
        prefs.saveLastSyncMetadata(saved)

        val reloaded = CloudBackupPrefs(context)
        assertTrue(reloaded.autoBackupEnabled)
        assertEquals(saved, reloaded.loadLastSyncMetadata())

        reloaded.clearLastSyncMetadata()
        assertNull(reloaded.loadLastSyncMetadata())
    }

    @Test
    fun cloudBackupStringsAreCompleteAcrossFrenchArabicAndEnglish() {
        val fr = cloudBackupStringsFor(AppLanguage.FR)
        val ar = cloudBackupStringsFor(AppLanguage.AR)
        val en = cloudBackupStringsFor(AppLanguage.EN)

        assertNotEquals(fr.cardTitle, en.cardTitle)
        assertNotEquals(fr.cardTitle, ar.cardTitle)
        assertTrue(fr.backupNowButton.isNotBlank())
        assertTrue(ar.backupNowButton.isNotBlank())
        assertTrue(en.backupNowButton.isNotBlank())
        assertTrue(fr.restoreFromGoogleButton.isNotBlank())
        assertTrue(ar.restoreFromGoogleButton.isNotBlank())
        assertTrue(en.restoreFromGoogleButton.isNotBlank())
        assertTrue(fr.backupSavedNoPhotoFmt(5).contains("5"))
        assertTrue(ar.backupSavedNoPhotoFmt(5).contains("5"))
        assertTrue(en.backupSavedNoPhotoFmt(5).contains("5"))
    }

    @Test
    fun cloudBackupCardRendersSignedInActionsAndArabicRtlCleanly() {
        var backedUp = false
        var restored = false
        var autoToggled = false
        val arStrings = cloudBackupStringsFor(AppLanguage.AR)

        compose.setContent {
            Formatters.language = AppLanguage.AR
            CompositionLocalProvider(
                LocalAppStrings provides stringsFor(AppLanguage.AR),
                LocalExtraStrings provides extraStringsFor(AppLanguage.AR),
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                ScooterCompanionTheme(themeMode = "light") {
                    Box(Modifier.fillMaxSize()) {
                        CloudBackupCard(
                            cloudState = CloudBackupUiState(
                                authState = CloudBackupAuthState.SignedIn(
                                    uid = "rider_123",
                                    email = "rider@example.com",
                                    displayName = "Aymane"
                                ),
                                lastSync = CloudBackupMetadata(
                                    updatedAtMillis = 1750300000000L,
                                    appVersion = "9.0",
                                    recordCount = 7,
                                    scooterSummary = "Kymco Agility 50 • 3200 km"
                                ),
                                autoBackupEnabled = false,
                                feedback = CloudBackupFeedback.BackupSaved(7, photosOmitted = true)
                            ),
                            currentRecordCount = 7,
                            onSignIn = {},
                            onSignOut = {},
                            onBackupNow = { backedUp = true },
                            onRequestRestore = { restored = true },
                            onConfirmRestore = {},
                            onDismissRestore = {},
                            onToggleAutoBackup = { autoToggled = it }
                        )
                    }
                }
            }
        }

        compose.waitForIdle()
        compose.onNodeWithText(arStrings.cardTitle).assertExists()
        compose.onNodeWithText("rider@example.com").assertExists()
        compose.onNodeWithTag("cloud_backup_now_button").performClick()
        compose.onNodeWithTag("cloud_restore_button").performClick()
        compose.onNodeWithTag("cloud_auto_backup_switch").performClick()

        assertTrue(backedUp)
        assertTrue(restored)
        assertTrue(autoToggled)
    }
}
