package com.example

import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.ScooterProfile
import com.example.data.reminders.ReminderEvaluator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.TimeUnit

class ReminderEvaluatorTest {

    @Test
    fun detectsOverdueMaintenanceAndExpiringInsurance() {
        val now = 1_750_000_000_000L
        val profile = ScooterProfile(odometerKm = 6500.0)
        val tasks = listOf(
            MaintenanceTask(
                title = "Engine Oil",
                category = "OIL_CHANGE",
                lastServiceDate = now - TimeUnit.DAYS.toMillis(30),
                lastServiceKm = 4000.0,
                intervalKm = 2000.0
            ),
            MaintenanceTask(
                title = "Drive Belt",
                category = "BELT",
                lastServiceDate = now - TimeUnit.DAYS.toMillis(30),
                lastServiceKm = 4000.0,
                intervalKm = 10000.0
            )
        )
        val policies = listOf(
            InsurancePolicy(
                provider = "AXA Assurance",
                startDate = now - TimeUnit.DAYS.toMillis(350),
                expiryDate = now + TimeUnit.DAYS.toMillis(10),
                premiumAmount = 2000.0,
                reminderDaysBefore = 30
            )
        )

        val digest = ReminderEvaluator.evaluate(profile, tasks, policies, nowMillis = now)
        assertTrue(digest.hasAlerts)
        assertEquals(listOf("Engine Oil"), digest.overdueMaintenance)
        assertEquals(1, digest.expiringInsurance.size)
        assertEquals("AXA Assurance", digest.expiringInsurance.first().first)
    }

    @Test
    fun returnsNoAlertsWhenEverythingIsUpToDate() {
        val now = 1_750_000_000_000L
        val profile = ScooterProfile(odometerKm = 4500.0)
        val tasks = listOf(
            MaintenanceTask(
                title = "Engine Oil",
                category = "OIL_CHANGE",
                lastServiceDate = now - TimeUnit.DAYS.toMillis(10),
                lastServiceKm = 4000.0,
                intervalKm = 2000.0,
                intervalDays = 180
            )
        )
        val policies = listOf(
            InsurancePolicy(
                provider = "Wafa Assurance",
                startDate = now - TimeUnit.DAYS.toMillis(10),
                expiryDate = now + TimeUnit.DAYS.toMillis(300),
                premiumAmount = 2000.0,
                reminderDaysBefore = 30
            )
        )

        val digest = ReminderEvaluator.evaluate(profile, tasks, policies, nowMillis = now)
        assertFalse(digest.hasAlerts)
        assertEquals(0, digest.totalCount)
    }
}
