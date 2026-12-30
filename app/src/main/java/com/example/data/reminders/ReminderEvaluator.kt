package com.example.data.reminders

import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.ScooterProfile
import java.util.concurrent.TimeUnit

data class ReminderDigest(
    val overdueMaintenance: List<String>,
    val expiringInsurance: List<Pair<String, Int>>
) {
    val hasAlerts: Boolean get() = overdueMaintenance.isNotEmpty() || expiringInsurance.isNotEmpty()
    val totalCount: Int get() = overdueMaintenance.size + expiringInsurance.size
}

/**
 * Pure domain logic that determines whether a daily reminder notification should be shown.
 */
object ReminderEvaluator {

    fun evaluate(
        profile: ScooterProfile,
        tasks: List<MaintenanceTask>,
        policies: List<InsurancePolicy>,
        nowMillis: Long = System.currentTimeMillis()
    ): ReminderDigest {
        val overdueTasks = tasks.filter { task ->
            val kmOverdue = task.intervalKm?.let { interval ->
                val remaining = (task.lastServiceKm + interval) - profile.odometerKm
                remaining <= 0.0
            } ?: false
            val daysOverdue = task.intervalDays?.let { days ->
                val dueAt = task.lastServiceDate + TimeUnit.DAYS.toMillis(days.toLong())
                nowMillis >= dueAt
            } ?: false
            kmOverdue || daysOverdue
        }.map { it.title }

        val expiringPolicies = policies.mapNotNull { policy ->
            val diffDays = TimeUnit.MILLISECONDS.toDays(policy.expiryDate - nowMillis).toInt()
            if (diffDays <= policy.reminderDaysBefore) {
                policy.provider.ifBlank { "Insurance" } to diffDays
            } else {
                null
            }
        }

        return ReminderDigest(
            overdueMaintenance = overdueTasks,
            expiringInsurance = expiringPolicies
        )
    }
}
