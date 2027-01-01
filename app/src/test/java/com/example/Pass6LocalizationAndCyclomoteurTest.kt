package com.example

import com.example.data.catalog.GearSuggestionsCatalog
import com.example.data.catalog.InsuranceKnowledgeCatalog
import com.example.data.catalog.ScooterCatalog
import com.example.data.local.MaintenanceCategory
import com.example.data.local.ServiceRecord
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.GearSuggestionsLocalizer
import com.example.ui.i18n.InsuranceCatalogLocalizer
import com.example.ui.i18n.MaintenanceLocalizer
import com.example.ui.i18n.extraStringsFor
import com.example.ui.i18n.pass6StringsFor
import com.example.ui.viewmodel.ActivityItem
import com.example.ui.viewmodel.ActivityType
import com.example.ui.viewmodel.EvolutionMilestoneNode
import com.example.ui.viewmodel.MilestoneState
import com.example.ui.viewmodel.PersonalizedCareItem
import com.example.ui.viewmodel.UsedBaselineItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Pass6LocalizationAndCyclomoteurTest {

    @Test
    fun allCatalogMaintenanceTitlesAndActionsLocalizeCleanlyInFrAndAr() {
        val forbiddenEnglishActions = setOf(
            "replace", "inspect", "clean", "adjust", "first service",
            "inspect / adjust", "clean / replace", "inspect / flush"
        )

        val uniqueTitles = ScooterCatalog.allModels
            .flatMap { it.maintenanceGuide }
            .map { it.title }
            .distinct()
        val uniqueActions = ScooterCatalog.allModels
            .flatMap { it.maintenanceGuide }
            .map { it.action }
            .distinct()

        assertTrue("Expected >= 40 distinct maintenance guide titles", uniqueTitles.size >= 40)
        assertTrue("Expected >= 10 distinct maintenance actions", uniqueActions.size >= 10)

        listOf(AppLanguage.FR, AppLanguage.AR).forEach { lang ->
            uniqueTitles.forEach { rawTitle ->
                val localized = MaintenanceLocalizer.localizeTaskTitle(rawTitle, lang)
                assertTrue("Blank localized title for '$rawTitle' in $lang", localized.isNotBlank())
                assertNotEquals(
                    "Untranslated maintenance title '$rawTitle' in $lang",
                    rawTitle,
                    localized
                )
            }

            uniqueActions.forEach { rawAction ->
                val localized = MaintenanceLocalizer.localizeAction(rawAction, lang)
                assertTrue("Blank localized action for '$rawAction' in $lang", localized.isNotBlank())
                assertNotEquals(
                    "Untranslated maintenance action '$rawAction' in $lang",
                    rawAction,
                    localized
                )
                assertFalse(
                    "English leak in action '$localized' for $lang",
                    localized.lowercase() in forbiddenEnglishActions
                )
            }
        }
    }

    @Test
    fun triggerSummariesUsedBaselineEvolutionCountriesCoolingAndActivityHaveZeroEnglishLeaks() {
        val sampleGuide = ScooterCatalog.findById("kymco_agility_50")!!.maintenanceGuide.first()
        val overdueKmItem = PersonalizedCareItem(
            guideItem = sampleGuide,
            state = MilestoneState.DUE_NOW,
            lastBaseKm = 300.0,
            nextDueKm = 2300.0,
            remainingKm = -150.0,
            remainingDays = null,
            triggerSummary = "Overdue by 150 km",
            wasLogged = true
        )
        val upcomingBothItem = overdueKmItem.copy(
            state = MilestoneState.UPCOMING,
            remainingKm = 1200.0,
            remainingDays = 95,
            triggerSummary = "In 1200 km or 3 mo"
        )

        listOf(AppLanguage.FR, AppLanguage.AR).forEach { lang ->
            val overdueLoc = MaintenanceLocalizer.localizeTriggerSummary(overdueKmItem, "km", lang)
            assertFalse("English leak in overdue summary: $overdueLoc", overdueLoc.contains("Overdue", ignoreCase = true))
            assertTrue(overdueLoc.contains("150"))

            val upcomingLoc = MaintenanceLocalizer.localizeTriggerSummary(upcomingBothItem, "km", lang)
            assertFalse("English leak in upcoming summary: $upcomingLoc", upcomingLoc.contains("In ", ignoreCase = false))
            assertFalse("English leak 'or' in upcoming summary: $upcomingLoc", upcomingLoc.contains(" or "))
            assertFalse(
                "English leak 'mo' in upcoming summary: $upcomingLoc",
                upcomingLoc.endsWith(" mo") || upcomingLoc.contains(" mo ")
            )

            val shortDays = MaintenanceLocalizer.formatShortDays(400, lang)
            assertFalse("English leak in shortDays: $shortDays", shortDays.contains("y "))

            // All 6 used-scooter baseline items
            val baselineTitles = listOf(
                "used_check_0" to "Engine Oil Change",
                "used_check_1" to "Transmission Gear Oil",
                "used_check_2" to "Brake Pads & Fluid",
                "used_check_3" to "Drive Belt & CVT Rollers",
                "used_check_4" to "Air Filter & Spark Plug",
                "used_check_5" to "Tires (DOT Age) & Steering"
            )
            baselineTitles.forEach { (id, title) ->
                val raw = UsedBaselineItem(
                    id = id,
                    title = title,
                    reason = "Original English reason",
                    category = MaintenanceCategory.GENERAL,
                    intervalKm = 2000.0,
                    intervalDays = 180,
                    isChecked = false
                )
                val (locTitle, locReason) = MaintenanceLocalizer.localizeUsedBaseline(raw, lang)
                assertNotEquals(title, locTitle)
                assertNotEquals("Original English reason", locReason)
            }

            // Care Evolution node
            val currentNode = EvolutionMilestoneNode(
                milestoneKm = 4500.0,
                label = "You are here • 4500 km",
                timeHint = "Age: 6 mo",
                isCurrentMarker = true,
                state = MilestoneState.DUE_NOW,
                items = listOf("Routine inspection", "Engine Oil Change (Replace)")
            )
            val locNode = MaintenanceLocalizer.localizeEvolutionNode(currentNode, "km", 180, lang)
            assertFalse(locNode.label.contains("You are here"))
            assertFalse(locNode.timeHint!!.contains("Age:"))
            assertFalse(locNode.items.any { it.contains("Routine inspection") || it.contains("Replace") })

            // Countries & cooling
            listOf("Taiwan", "Japan", "China", "Italy", "Germany").forEach { c ->
                assertNotEquals("Country $c not localized for $lang", c, MaintenanceLocalizer.localizeCountry(c, lang))
            }
            listOf("Air-cooled", "Liquid-cooled", "Electric Hub Motor").forEach { cool ->
                assertNotEquals("Cooling $cool not localized for $lang", cool, MaintenanceLocalizer.localizeCooling(cool, lang))
            }

            // Service record & recent activity
            val rec = ServiceRecord(
                id = 1,
                timestamp = 0L,
                odometerKm = 2000.0,
                title = "",
                taskTitles = "Engine Oil Change\nSpark Plug",
                cost = 120.0
            )
            val locRecTitle = MaintenanceLocalizer.localizeServiceRecordTitle(rec, lang)
            assertFalse(locRecTitle.contains("Engine Oil Change"))
            assertFalse(locRecTitle.contains("Spark Plug"))

            val fuelActivity = ActivityItem(
                id = "f1",
                type = ActivityType.FUEL,
                title = "Fuel Fill-Up",
                subtitle = "4.2 L",
                amount = 55.0,
                timestamp = 0L
            )
            val (fuelTitle, _) = MaintenanceLocalizer.localizeActivityItem(fuelActivity, extraStringsFor(lang), lang)
            assertNotEquals("Fuel Fill-Up", fuelTitle)
        }
    }

    @Test
    fun allGearSuggestionsAndInsuranceCatalogEntriesLocalizeInFrAndAr() {
        assertTrue(GearSuggestionsCatalog.allSuggestions.size >= 27)

        listOf(AppLanguage.FR, AppLanguage.AR).forEach { lang ->
            GearSuggestionsCatalog.allSuggestions.forEach { raw ->
                val loc = GearSuggestionsLocalizer.localize(raw, lang)
                assertNotEquals(
                    "Gear suggestion '${raw.id}' description not localized for $lang",
                    raw.description,
                    loc.description
                )
                assertTrue(loc.title.isNotBlank())
                assertTrue(loc.highlights.isNotEmpty())
            }

            InsuranceKnowledgeCatalog.guarantees.forEach { g ->
                val loc = InsuranceCatalogLocalizer.localizeGuarantee(g, lang)
                assertNotEquals("Guarantee ${g.code} summary not localized for $lang", g.summary, loc.summary)
                assertNotEquals("Guarantee ${g.code} tip not localized for $lang", g.scooterTip, loc.scooterTip)
            }

            (InsuranceKnowledgeCatalog.keyNumbers + InsuranceKnowledgeCatalog.nonPaymentSteps).forEach { d ->
                val loc = InsuranceCatalogLocalizer.localizeDeadline(d, lang)
                assertNotEquals("Deadline ${d.title} not localized for $lang", d.detail, loc.detail)
            }

            (InsuranceKnowledgeCatalog.twoWheelerSpecifics +
                InsuranceKnowledgeCatalog.fivePayoutHabits +
                InsuranceKnowledgeCatalog.generalExclusions).forEach { h ->
                val loc = InsuranceCatalogLocalizer.localizeHabit(h, lang)
                assertNotEquals("Habit ${h.title} not localized for $lang", h.detail, loc.detail)
            }

            InsuranceKnowledgeCatalog.r20AgeCaps.forEach { row ->
                val loc = InsuranceCatalogLocalizer.localizeAgeBracket(row, lang)
                assertNotEquals("Age bracket ${row.ageBracket} not localized for $lang", row.ageBracket, loc.ageBracket)
            }

            InsuranceKnowledgeCatalog.claimSceneChecklist.forEachIndexed { idx, step ->
                val loc = InsuranceCatalogLocalizer.localizeSceneStep(idx, step, lang)
                assertNotEquals("Scene step $idx not localized for $lang", step, loc)
            }

            InsuranceKnowledgeCatalog.acapsInsurers.forEach { ins ->
                val loc = InsuranceCatalogLocalizer.localizeInsurerClassNote(ins, lang)
                assertNotEquals("Insurer ${ins.shortName} note not localized for $lang", ins.classNote, loc)
            }

            InsuranceKnowledgeCatalog.officialSources.forEach { src ->
                val loc = InsuranceCatalogLocalizer.localizeOfficialSource(src, lang)
                assertNotEquals("Official source ${src.title} not localized for $lang", src.subtitle, loc.subtitle)
            }
        }
    }

    @Test
    fun pass6SnackbarsAndMoroccoCyclomoteurEssentialsCompleteAcrossAllLanguages() {
        AppLanguage.entries.forEach { lang ->
            val p6 = pass6StringsFor(lang)

            // Verify all 11 snackbar formatters
            assertTrue(p6.snackMarkedDoneAtFmt("Vidange", 2000, "km").contains("2000"))
            assertTrue(p6.snackBaselineCheckedFmt("Freins").contains("Freins"))
            assertTrue(p6.snackAddedGuideRemindersFmt(5, "SH125i").contains("5"))
            assertTrue(p6.snackAllGuideRemindersExistFmt("SH125i").contains("SH125i"))
            assertTrue(p6.snackPurchaseDateUpdated.isNotBlank())
            assertTrue(p6.snackSavedUsedModelFmt("Agility 50", 2024).contains("2024"))
            assertTrue(p6.snackSavedModelAddedRemindersFmt("SH125i", 2025, 4).contains("4"))
            assertTrue(p6.snackSavedModelRemindersUpToDateFmt("SH125i", 2025).contains("SH125i"))
            assertTrue(p6.snackSavedModelSpecsFmt("SH350i", 2025).contains("SH350i"))
            assertTrue(p6.snackEngineOilDoneFmt(3000, "km").contains("3000"))
            assertTrue(p6.snackTransmissionOilDoneFmt(5000, "km").contains("5000"))

            // Verify Moroccan <=50cc & <4 kW Cyclomoteur Practical Essentials card
            assertTrue(p6.cycloCardTitle.isNotBlank())
            assertTrue(p6.cycloCardSubtitle.isNotBlank())
            assertTrue(p6.cycloBadgeLabel.isNotBlank())
            assertTrue(p6.cycloProgressFmt(3, 12).contains("3") && p6.cycloProgressFmt(3, 12).contains("12"))
            assertTrue(p6.cycloResetBtn.isNotBlank())
            assertTrue(p6.cycloEvSpecificTipTitle.isNotBlank())
            assertTrue(p6.cycloEvSpecificTipBody.contains("NARSA"))
            assertTrue(p6.cycloThermalOilTipTitle.isNotBlank())
            assertTrue(p6.cycloThermalOilTipBody.contains("IPONE"))

            assertEquals(listOf("narsa", "road_readiness", "rodage_care"), p6.cycloSections.map { it.id })
            p6.cycloSections.forEach { sec ->
                assertTrue(sec.title.isNotBlank())
                assertTrue(sec.badge.isNotBlank())
                assertTrue(sec.summary.isNotBlank())
                assertEquals("Section ${sec.id} should have 4 practical items", 4, sec.items.size)
                assertTrue(sec.items.all { it.isNotBlank() })
            }
        }
    }
}
