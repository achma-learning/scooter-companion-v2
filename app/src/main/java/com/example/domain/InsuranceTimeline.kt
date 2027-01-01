package com.example.domain

import com.example.data.local.InsurancePolicy
import java.util.Calendar

/** Contracts follow each other; only the one that decides today's cover should raise an alert. */
object InsuranceTimeline {

    /**
     * Ids of contracts that are history: a later one took over, either without a gap or because
     * it has already started. A renewal entered ahead of time therefore silences the reminder,
     * but a gap in cover is never hidden.
     */
    fun historyIds(policies: List<InsurancePolicy>, nowMillis: Long): Set<Long> {
        val today = CalendarDays.dayNumber(nowMillis)
        return policies.filter { old ->
            val oldEnd = CalendarDays.dayNumber(old.expiryDate)
            policies.any { new ->
                val newEnd = CalendarDays.dayNumber(new.expiryDate)
                new.id != old.id &&
                    (newEnd > oldEnd || (newEnd == oldEnd && new.id > old.id)) &&
                    CalendarDays.dayNumber(new.startDate) <= maxOf(oldEnd + 1, today) &&
                    replaces(new, old)
            }
        }.map { it.id }.toSet()
    }

    /** A theft-only contract must never silence the reminder for the mandatory liability one. */
    private fun replaces(new: InsurancePolicy, old: InsurancePolicy): Boolean =
        new.coverageType.equals(old.coverageType, ignoreCase = true) || includesLiability(new.coverageType)

    private fun includesLiability(coverage: String): Boolean =
        listOf("RC", "Tous Risques", "Third-Party", "Comprehensive").any { coverage.startsWith(it, ignoreCase = true) }

    /**
     * The next contract, prefilled: same insurer, same length (1, 3, 6, 12 months…), starting the
     * day after the current one ends, or today if cover has already lapsed. Id 0 = a new row, so
     * the old contract and what it cost stay in the history.
     */
    fun renewalDraft(policy: InsurancePolicy, nowMillis: Long): InsurancePolicy {
        val months = lengthInMonths(policy)
        val start = if (CalendarDays.between(nowMillis, policy.expiryDate) >= 0) {
            CalendarDays.addDays(policy.expiryDate, 1)
        } else nowMillis
        return policy.copy(
            id = 0,
            startDate = start,
            expiryDate = lastCoveredDay(start, months)
        )
    }

    /** A 12-month contract from 15 Jan 2026 runs to 14 Jan 2027. */
    fun lastCoveredDay(start: Long, months: Int): Long = CalendarDays.addDays(CalendarDays.addMonths(start, months), -1)

    private fun lengthInMonths(policy: InsurancePolicy): Int {
        val start = Calendar.getInstance().apply { timeInMillis = policy.startDate }
        val end = Calendar.getInstance().apply { timeInMillis = policy.expiryDate; add(Calendar.DAY_OF_MONTH, 1) }
        val months = (end.get(Calendar.YEAR) - start.get(Calendar.YEAR)) * 12 +
            end.get(Calendar.MONTH) - start.get(Calendar.MONTH)
        return months.coerceIn(1, 36)
    }
}
