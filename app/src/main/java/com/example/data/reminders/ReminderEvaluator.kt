package com.example.data.reminders

import com.example.data.local.DocumentType
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.ScooterProfile
import com.example.data.local.ServiceRecord
import com.example.data.local.VehicleDocument
import com.example.domain.BreakInService
import com.example.domain.CalendarDays
import com.example.domain.InsuranceTimeline
import java.util.concurrent.TimeUnit

data class ReminderDigest(
    val overdueMaintenance: List<String>,
    val expiringInsurance: List<Pair<String, Int>>,
    val expiringDocuments: List<Pair<String, Int>> = emptyList()
) {
    val hasAlerts: Boolean get() = totalCount > 0
    val totalCount: Int get() = overdueMaintenance.size + expiringInsurance.size + expiringDocuments.size
}

/**
 * Pure domain logic that determines whether a daily reminder notification should be shown.
 */
object ReminderEvaluator {

    fun evaluate(
        profile: ScooterProfile,
        tasks: List<MaintenanceTask>,
        policies: List<InsurancePolicy>,
        services: List<ServiceRecord> = emptyList(),
        documents: List<VehicleDocument> = emptyList(),
        nowMillis: Long = System.currentTimeMillis()
    ): ReminderDigest {
        val overdueTasks = tasks.filterNot { BreakInService.isSettled(it, profile.odometerKm, services) }.filter { task ->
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

        val history = InsuranceTimeline.historyIds(policies, nowMillis)
        val expiringPolicies = policies.filterNot { it.id in history }.sortedBy { it.expiryDate }.mapNotNull { policy ->
            val diffDays = CalendarDays.between(nowMillis, policy.expiryDate)
            if (diffDays <= policy.reminderDaysBefore) {
                policy.provider.ifBlank { "Insurance" } to diffDays
            } else {
                null
            }
        }

        val expiringDocuments = documents.mapNotNull { doc ->
            val type = DocumentType.fromKey(doc.type)
            // Contracts already watch the insurance; its paper copy must not nag a second time.
            if (type == DocumentType.INSURANCE && policies.isNotEmpty()) return@mapNotNull null
            val days = CalendarDays.between(nowMillis, doc.expiryMillis ?: return@mapNotNull null)
            if (days <= type.remindDays) doc.title to days else null
        }.sortedBy { it.second }

        return ReminderDigest(
            overdueMaintenance = overdueTasks,
            expiringInsurance = expiringPolicies,
            expiringDocuments = expiringDocuments
        )
    }
}
