package com.example.domain

import com.example.data.local.Expense
import com.example.data.local.ExpenseCategory
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.ServiceRecord

enum class SpendSource { FUEL, SERVICE, INSURANCE, EXPENSE }

/** One payment, whatever screen it was logged in. */
data class Spend(
    val timestamp: Long,
    val source: SpendSource,
    val amount: Double,
    /** Keeps coming at the same pace (fuel, parking…), so it can be projected to month end. */
    val recurring: Boolean
)

/** This month against the owner's target, and where the month is heading. */
data class BudgetStatus(val target: Double, val spent: Double, val projected: Double) {
    val remaining: Double get() = target - spent
    val fraction: Float get() = (spent / target).toFloat().coerceIn(0f, 1f)
    val isOver: Boolean get() = spent > target
    val isProjectedOver: Boolean get() = projected > target
}

/** The single source for money totals: screens must not add up tables themselves. */
object SpendLedger {
    private val recurringCategories = setOf(ExpenseCategory.PARKING, ExpenseCategory.WASH, ExpenseCategory.CHARGING)

    fun spends(
        fuelLogs: List<FuelLog>,
        expenses: List<Expense>,
        services: List<ServiceRecord>,
        policies: List<InsurancePolicy>
    ): List<Spend> = buildList {
        fuelLogs.forEach { add(Spend(it.timestamp, SpendSource.FUEL, it.totalCost, recurring = true)) }
        expenses.forEach {
            add(Spend(it.timestamp, SpendSource.EXPENSE, it.amount, ExpenseCategory.fromName(it.category) in recurringCategories))
        }
        services.forEach { r -> r.cost?.let { add(Spend(r.timestamp, SpendSource.SERVICE, it, recurring = false)) } }
        policies.forEach { add(Spend(it.startDate, SpendSource.INSURANCE, it.premiumAmount, recurring = false)) }
    }.filter { it.amount > 0.0 }

    fun monthTotal(spends: List<Spend>, monthKey: Int): Double =
        spends.filter { CalendarDays.monthKey(it.timestamp) == monthKey }.sumOf { it.amount }

    /**
     * Only recurring costs are extrapolated to the end of the month: a yearly insurance payment
     * on the 2nd must not predict fifteen more of them. Null without a target.
     */
    fun budget(spends: List<Spend>, target: Double?, nowMillis: Long): BudgetStatus? {
        if (target == null || target <= 0.0) return null
        val month = spends.filter { CalendarDays.monthKey(it.timestamp) == CalendarDays.monthKey(nowMillis) }
        val spent = month.sumOf { it.amount }
        val elapsed = CalendarDays.dayOfMonth(nowMillis)
        val left = CalendarDays.daysInMonth(nowMillis) - elapsed
        val projected = spent + month.filter { it.recurring }.sumOf { it.amount } / elapsed * left
        return BudgetStatus(target, spent, projected)
    }
}
