package com.example

import com.example.data.local.Expense
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.ScooterProfile
import com.example.data.local.ServiceRecord
import com.example.data.local.VehicleDocument
import com.example.data.reminders.ReminderEvaluator
import com.example.domain.CalendarDays
import com.example.domain.InsuranceTimeline
import com.example.domain.SpendLedger
import com.example.ui.components.Formatters
import com.example.ui.i18n.AppLanguage
import com.example.ui.viewmodel.ReminderUrgency
import com.example.ui.viewmodel.ScooterUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DomainTest {
    private fun day(iso: String) = CalendarDays.fromIso(iso)!!
    private fun policy(id: Long, start: String, end: String, coverage: String = "RC", paid: Double = 500.0) =
        InsurancePolicy(id = id, provider = "P$id", coverageType = coverage, startDate = day(start), expiryDate = day(end), premiumAmount = paid)

    @Test
    fun aRenewedContractStopsAlerting() {
        val old = policy(1, "2025-03-01", "2026-02-28")
        val new = policy(2, "2026-03-01", "2027-02-28")
        assertEquals(setOf(1L), InsuranceTimeline.historyIds(listOf(old, new), day("2026-06-01")))
        // Entered ahead of time: silenced straight away.
        assertEquals(setOf(1L), InsuranceTimeline.historyIds(listOf(old, new), day("2026-02-20")))
    }

    @Test
    fun aGapInCoverIsNeverHidden() {
        val old = policy(1, "2025-03-01", "2026-02-28")
        val later = policy(2, "2026-04-01", "2027-03-31")
        assertTrue(InsuranceTimeline.historyIds(listOf(old, later), day("2026-03-10")).isEmpty())
        assertEquals(setOf(1L), InsuranceTimeline.historyIds(listOf(old, later), day("2026-04-01")))
    }

    @Test
    fun theftCoverDoesNotSilenceTheMandatoryOne() {
        val rc = policy(1, "2025-03-01", "2026-02-28")
        val theft = policy(2, "2026-01-01", "2026-12-31", coverage = "Theft + Fire")
        assertTrue(InsuranceTimeline.historyIds(listOf(rc, theft), day("2026-02-20")).isEmpty())
    }

    @Test
    fun renewalKeepsTheContractLength() {
        val quarter = policy(1, "2026-01-01", "2026-03-31")
        val ahead = InsuranceTimeline.renewalDraft(quarter, day("2026-03-20"))
        assertEquals(0L, ahead.id)
        assertEquals(day("2026-04-01"), ahead.startDate)
        assertEquals(day("2026-06-30"), ahead.expiryDate)
        assertEquals(day("2026-05-10"), InsuranceTimeline.renewalDraft(quarter, day("2026-05-10")).startDate)
    }

    @Test
    fun onlyRecurringCostsAreProjected() {
        val spends = SpendLedger.spends(
            fuelLogs = listOf(FuelLog(timestamp = day("2026-06-05"), odometerKm = 1.0, liters = 2.0, totalCost = 30.0, pricePerLiter = 15.0)),
            expenses = listOf(Expense(timestamp = day("2026-06-06"), title = "Helmet", category = "GEAR", amount = 100.0)),
            services = listOf(
                ServiceRecord(timestamp = day("2026-06-07"), odometerKm = 1.0, cost = 50.0),
                ServiceRecord(timestamp = day("2026-05-31"), odometerKm = 1.0, cost = 999.0)
            ),
            policies = listOf(policy(1, "2026-06-01", "2027-05-31", paid = 200.0))
        )
        val budget = SpendLedger.budget(spends, 400.0, day("2026-06-10"))!!
        assertEquals(380.0, budget.spent, 0.001)
        assertEquals(380.0 + 30.0 / 10 * 20, budget.projected, 0.001)
        assertFalse(budget.isOver)
        assertTrue(budget.isProjectedOver)
        assertNull(SpendLedger.budget(spends, null, day("2026-06-10")))
    }

    @Test
    fun everyKindOfPaymentCountsOnce() {
        val state = ScooterUiState.compute(
            profile = ScooterProfile(purchasePrice = 1000.0),
            fuelLogs = listOf(FuelLog(id = 1, timestamp = day("2026-06-05"), odometerKm = 1.0, liters = 2.0, totalCost = 30.0, pricePerLiter = 15.0)),
            expenses = listOf(Expense(id = 1, timestamp = day("2026-06-06"), title = "Lock", category = "ACCESSORY", amount = 100.0)),
            tasks = emptyList(),
            policies = listOf(policy(1, "2026-06-01", "2027-05-31", paid = 200.0)),
            services = listOf(ServiceRecord(id = 1, timestamp = day("2026-06-07"), odometerKm = 1.0, cost = 50.0)),
            nowMillis = day("2026-06-10")
        )
        assertEquals(380.0, state.thisMonthSpend, 0.001)
        assertEquals(380.0, state.totalAllSpend, 0.001)
        assertEquals(1380.0, state.totalOwnershipCost, 0.001)
        assertEquals(380.0, state.monthlyBars.last().total, 0.001)
        assertEquals(5, state.monthlyBars.last().month)
    }

    @Test
    fun costPerKmCoversTheWholeDistanceLogged() {
        val state = ScooterUiState.compute(
            profile = ScooterProfile(odometerKm = 3000.0),
            fuelLogs = listOf(FuelLog(id = 1, timestamp = day("2026-06-05"), odometerKm = 2900.0, liters = 2.0, totalCost = 100.0, pricePerLiter = 50.0)),
            expenses = emptyList(), tasks = emptyList(), policies = emptyList(),
            services = listOf(ServiceRecord(id = 1, timestamp = day("2026-01-07"), odometerKm = 1000.0, cost = 900.0)),
            nowMillis = day("2026-06-10")
        )
        assertEquals(0.5, state.avgCostPerKm!!, 0.0001)
    }

    @Test
    fun datesFollowTheAppLanguage() {
        try {
            Formatters.language = AppLanguage.FR
            assertEquals("28 févr. 2027", Formatters.date(day("2027-02-28")))
            assertEquals("juin", Formatters.month(5))
            Formatters.language = AppLanguage.EN
            assertEquals("Feb 28, 2027", Formatters.date(day("2027-02-28")))
            Formatters.language = AppLanguage.AR
            assertTrue(Formatters.date(day("2027-02-28")).contains("2027"))
        } finally {
            Formatters.language = AppLanguage.DEFAULT
        }
    }

    @Test
    fun breakInServiceDoesNotComeBackEvery300Km() {
        val breakIn = MaintenanceTask(id = 1, title = "Break-in Service", category = "GENERAL", lastServiceDate = day("2025-12-09"), lastServiceKm = 310.0, intervalKm = 300.0)
        val done = ServiceRecord(id = 1, timestamp = day("2025-12-09"), odometerKm = 310.0, taskTitles = "Break-in Service")
        fun urgency(km: Double, records: List<ServiceRecord>) = ScooterUiState.compute(
            ScooterProfile(odometerKm = km), emptyList(), emptyList(), listOf(breakIn), emptyList(), records, nowMillis = day("2026-01-01")
        ).maintenanceStatuses.single().urgency
        assertEquals(ReminderUrgency.OVERDUE, urgency(700.0, emptyList()))
        assertEquals(ReminderUrgency.OK, urgency(700.0, listOf(done)))
        assertEquals(ReminderUrgency.OK, urgency(9000.0, emptyList()))
        assertTrue(ReminderEvaluator.evaluate(ScooterProfile(odometerKm = 700.0), listOf(breakIn), emptyList(), listOf(done), nowMillis = day("2026-01-01")).overdueMaintenance.isEmpty())
    }

    @Test
    fun documentsRemindBeforeTheyExpire() {
        val docs = listOf(
            VehicleDocument(1, "licence", "Permis", expiryMillis = day("2026-07-20")),
            VehicleDocument(2, "registration", "Carte grise", expiryMillis = day("2026-07-20")),
            VehicleDocument(3, "insurance", "Attestation", expiryMillis = day("2026-06-12")),
            VehicleDocument(4, "other", "No date")
        )
        fun titles(policies: List<InsurancePolicy>) = ReminderEvaluator.evaluate(
            ScooterProfile(), emptyList(), policies, documents = docs, nowMillis = day("2026-06-10")
        ).expiringDocuments.map { it.first }
        assertEquals(listOf("Attestation", "Permis"), titles(emptyList()))
        assertEquals(listOf("Permis"), titles(listOf(policy(1, "2026-06-01", "2027-05-31"))))
    }

    @Test
    fun daysAreCalendarDays() {
        assertEquals(1, CalendarDays.between(day("2026-02-28") - 11 * 3_600_000L, day("2026-03-01")))
        assertEquals(day("2026-02-28"), CalendarDays.fromPicker(CalendarDays.toPicker(day("2026-02-28"))))
        assertNull(CalendarDays.fromIso("2026-13-01"))
        assertNull(CalendarDays.fromIso("hier"))
    }
}
