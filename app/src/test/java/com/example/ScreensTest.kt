package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupCodec
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.ScooterProfile
import com.example.data.local.ServiceRecord
import com.example.data.permis.PermisQuestions
import com.example.data.permis.PermisStats
import com.example.domain.CalendarDays
import com.example.ui.components.Formatters
import com.example.ui.components.FuelLogSheet
import com.example.ui.components.ImportConfirmDialog
import com.example.ui.components.RoadSign
import com.example.ui.components.ServiceRecordSheet
import com.example.ui.components.drawableSigns
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LanguagePrefs
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.LocalCareFormsStrings
import com.example.ui.i18n.LocalExtraStrings
import com.example.ui.i18n.LocalInsuranceUiStrings
import com.example.ui.i18n.LocalLicenceUiStrings
import com.example.ui.i18n.careFormsStringsFor
import com.example.ui.i18n.extraStringsFor
import com.example.ui.i18n.garageStringsFor
import com.example.ui.i18n.insuranceStringsFor
import com.example.ui.i18n.licenceStringsFor
import com.example.ui.i18n.permisStringsFor
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.CareScreen
import com.example.ui.screens.DocumentsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LogbookScreen
import com.example.ui.screens.PermisScreen
import com.example.ui.theme.ScooterCompanionTheme
import com.example.ui.viewmodel.ScooterUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Renders the screens with a real v1 import. Set SCREENSHOTS_DIR to keep a PNG of each. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w400dp-h1500dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreensTest {
    @get:Rule
    val compose = createComposeRule()

    private val now = CalendarDays.fromIso("2026-10-20")!!

    private val imported: ScooterUiState = BackupCodec.decode(
        javaClass.getResource("/v1-scooter-companion.json")!!.readText()
    ).let { s ->
        ScooterUiState.compute(
            profile = s.profile,
            fuelLogs = s.fuelLogs.mapIndexed { i, it -> it.copy(id = i + 1L) },
            expenses = s.expenses.mapIndexed { i, it -> it.copy(id = i + 1L) },
            tasks = s.maintenanceTasks.mapIndexed { i, it -> it.copy(id = i + 1L) },
            policies = s.insurancePolicies.map { it.copy(id = 1) } + InsurancePolicy(
                id = 2, provider = "AXA", coverageType = "RC", premiumAmount = 1900.0,
                startDate = CalendarDays.fromIso("2025-03-01")!!, expiryDate = CalendarDays.fromIso("2026-02-28")!!
            ),
            services = s.serviceRecords.mapIndexed { i, it -> it.copy(id = i + 1L) },
            documents = s.documents.mapIndexed { i, it -> it.copy(id = i + 1L) },
            nowMillis = now
        )
    }

    private lateinit var view: View

    private fun show(language: AppLanguage = AppLanguage.FR, content: @Composable () -> Unit) = compose.setContent {
        view = LocalView.current
        Formatters.language = language
        CompositionLocalProvider(
            LocalAppStrings provides stringsFor(language),
            LocalExtraStrings provides extraStringsFor(language),
            LocalCareFormsStrings provides careFormsStringsFor(language),
            LocalInsuranceUiStrings provides insuranceStringsFor(language),
            LocalLicenceUiStrings provides licenceStringsFor(language),
            LocalLayoutDirection provides if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            ScooterCompanionTheme(themeMode = "light") {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) { content() }
            }
        }
    }

    private fun shoot(name: String) {
        val dir = System.getenv("SCREENSHOTS_DIR") ?: return
        File(dir).mkdirs()
        compose.waitForIdle()
        compose.runOnIdle {
            val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
            view.draw(Canvas(bitmap))
            File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Composable
    private fun Home(state: ScooterUiState, onImport: () -> Unit = {}) = HomeScreen(
        uiState = state, onQuickFuel = {}, onQuickExpense = {}, onQuickService = {}, onQuickInsurance = {},
        onUpdateOdometer = {}, onEditProfile = {}, onOpenScooterSelector = {}, onOpenSpecs = {}, onOpenSettings = {},
        onNavigateToCare = {}, onNavigateToInsurance = {}, onChangeCountry = {}, onChangeCurrency = {},
        onRefreshFuelPrice = {}, onImportBackup = onImport, onSaveMonthlyBudget = {}, scooterPhoto = null
    )

    @Composable
    private fun Care(tab: Int) = CareScreen(
        uiState = imported, selectedTab = tab, onSelectTab = {}, onAddMaintenance = {}, onEditMaintenance = {},
        onMarkDone = {}, onDeleteMaintenance = {}, onOpenScooterSelector = {}, onOpenSpecs = {}, onOpenEngineOilCare = {},
        onOpenTransmissionCare = {}, onUpdateOdometer = {}, onPickPurchaseDate = {}, onMarkGuideItemDone = {},
        onMarkUsedBaselineDone = {}, onLoadGuideReminders = {}, onAddInsurance = {}, onEditInsurance = {},
        onRenewInsurance = {}, onDeleteInsurance = {}, onOpenLogbook = {}, onOpenDocuments = {}, onOpenPermis = {}, permisQuestionCount = 115
    )

    @Test
    fun aFreshInstallIsFrenchAndMoroccan() {
        assertEquals(AppLanguage.FR, LanguagePrefs.load(ApplicationProvider.getApplicationContext<Context>()))
        with(ScooterProfile()) {
            assertEquals("MA", countryCode)
            assertEquals("MAD", currencyCode)
        }
        var opened = false
        show { Home(ScooterUiState.compute(ScooterProfile(), emptyList(), emptyList(), emptyList(), emptyList())) { opened = true } }
        compose.onNodeWithText("Mon scooter").assertExists()
        shoot("home-empty")
        compose.onNodeWithTag("home_import_button").performClick()
        assertTrue(opened)
    }

    @Test
    fun homeShowsTheTargetAfterAnImport() {
        show { Home(imported) }
        compose.onNodeWithTag("home_budget_card").assertExists()
        compose.onNodeWithTag("home_import_card").assertDoesNotExist()
        shoot("home-imported")
    }

    @Test
    fun careLinksToTheLogbook() {
        show { Care(0) }
        compose.onNodeWithTag("care_logbook_card").assertExists()
        shoot("care-tasks")
    }

    @Test
    fun pastContractsAreListedWithoutRenewal() {
        show { Care(2) }
        compose.onNodeWithTag("renew_insurance_1").assertExists()
        compose.onNodeWithTag("insurance_card_2").assertExists()
        compose.onNodeWithTag("renew_insurance_2").assertDoesNotExist()
        shoot("care-insurance")
    }

    @Test
    fun logbookInArabic() {
        show(AppLanguage.AR) { LogbookScreen(imported, {}, {}, {}, {}) }
        compose.onNodeWithText(garageStringsFor(AppLanguage.AR).logbookTitle).assertExists()
        shoot("logbook-ar")
    }

    @Test
    fun logbookInFrench() {
        show { LogbookScreen(imported, {}, {}, {}, {}) }
        compose.onNodeWithText("New tyres").assertExists()
        shoot("logbook-fr")
    }

    @Test
    fun documents() {
        show { DocumentsScreen(imported, {}, {}, {}, {}) }
        compose.onNodeWithText("Carte grise • CG-778812", substring = true).assertDoesNotExist()
        compose.onNodeWithText("CG-778812").assertExists()
        shoot("documents")
    }

    @Test
    fun importAsksBeforeReplacing() {
        var confirmed = false
        val snapshot = BackupCodec.decode(javaClass.getResource("/v1-scooter-companion.json")!!.readText())
        show { ImportConfirmDialog(snapshot, currentRecordCount = 4, onDismiss = {}, onConfirm = { confirmed = true }) }
        compose.onNodeWithText("4", substring = true).assertExists()
        compose.onNodeWithTag("import_confirm_button").performClick()
        assertTrue(confirmed)
    }

    @Test
    fun partsAndLabourAddUpToTheTotal() {
        var saved: ServiceRecord? = null
        show {
            ServiceRecordSheet(
                profile = imported.profile,
                initial = ServiceRecord(timestamp = now, odometerKm = 12000.0, taskTitles = "Engine Oil Change"),
                jobTitles = listOf("Spark Plug"),
                onDismiss = {},
                onSave = { saved = it }
            )
        }
        compose.onNodeWithText("Bougie d'allumage").performClick()
        compose.onNodeWithTag("service_parts_input").performScrollTo().performTextInput("150,50")
        compose.onNodeWithTag("service_labor_input").performScrollTo().performTextInput("80")
        compose.onNodeWithTag("service_km_input").performScrollTo().performTextReplacement("12100")
        compose.onNodeWithTag("service_save_button").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(230.5, saved!!.cost!!, 0.0)
        assertEquals(12100.0, saved!!.odometerKm, 0.0)
        assertEquals(listOf("Engine Oil Change", "Spark Plug"), saved!!.tasks)
    }

    @Test
    fun aTopUpIsNotAFullTank() {
        var saved: FuelLog? = null
        show { FuelLogSheet(profile = imported.profile, lastPricePerUnit = 15.0, onDismiss = {}, onSave = { saved = it }) }
        compose.onNodeWithTag("fuel_quick_cash_30").performScrollTo().performClick()
        compose.onNodeWithTag("fuel_save_button").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(30.0, saved!!.totalCost, 0.0)
        assertEquals(2.0, saved!!.liters, 0.01)
        assertFalse(saved!!.isFullTank)
    }

    private val bank = PermisQuestions.load(ApplicationProvider.getApplicationContext())

    @Test
    fun trainingCorrectsAtOnceAndRemembersMistakes() {
        val answered = mutableMapOf<String, Boolean>()
        show { PermisScreen(bank.filter { it.id == "sign-stop" }, PermisStats(), { answered += it }, {}, {}) }
        shoot("permis-menu")
        compose.onNodeWithTag("permis_theme_all").performClick()
        compose.onNodeWithTag("permis_answer_1").performScrollTo().performClick()
        compose.onNodeWithTag("permis_answer_0").performScrollTo().performClick()
        compose.onNodeWithText("Mauvaise réponse").assertExists()
        compose.onNodeWithText("Décret 2-10-420, art. 38").assertExists()
        assertEquals("the first answer counts", mapOf("sign-stop" to false), answered)
        shoot("permis-training")
    }

    @Test
    fun theMockExamHas46QuestionsAndGivesTheScoreAtTheEnd() {
        var score = -1
        var results = emptyMap<String, Boolean>()
        show(AppLanguage.AR) { PermisScreen(bank, PermisStats(), { results = it }, { score = it }, {}) }
        compose.onNodeWithTag("permis_start_exam").performClick()
        repeat(46) { i ->
            // 8 wrong answers: exactly enough right ones to pass.
            compose.onNodeWithTag(if (i < 8) "permis_answer_1" else "permis_answer_0").performScrollTo().performClick()
            if (i == 0) shoot("permis-exam-ar")
            compose.onNodeWithTag("permis_next").performClick()
        }
        compose.onNodeWithText("38 من 46").assertExists()
        compose.onNodeWithText(permisStringsFor(AppLanguage.AR).passed).assertExists()
        assertEquals(38, score)
        assertEquals(8, results.values.count { !it })
        shoot("permis-result-ar")
    }

    @Test
    fun everySignDraws() {
        show {
            FlowRow { drawableSigns.forEach { RoadSign(it, Modifier.padding(6.dp)) } }
        }
        shoot("permis-signs")
    }
}
