package com.example.ui.viewmodel

import com.example.data.catalog.MaintenanceGuideItem
import com.example.data.catalog.ScooterCatalog
import com.example.data.catalog.ScooterSpec
import com.example.data.local.Expense
import com.example.data.local.ExpenseCategory
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceCategory
import com.example.data.local.MaintenanceTask
import com.example.data.local.ScooterProfile
import com.example.data.local.ServiceRecord
import com.example.data.local.VehicleDocument
import com.example.domain.BreakInService
import com.example.domain.BudgetStatus
import com.example.domain.CalendarDays
import com.example.domain.InsuranceTimeline
import com.example.domain.SpendLedger
import com.example.domain.SpendSource
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.ceil
import kotlin.math.max

enum class ReminderUrgency {
    OVERDUE,
    DUE_SOON,
    OK
}

enum class MilestoneState {
    DONE,
    DUE_NOW,
    DUE_SOON,
    UPCOMING
}

data class PersonalizedCareItem(
    val guideItem: MaintenanceGuideItem,
    val state: MilestoneState,
    val lastBaseKm: Double,
    val nextDueKm: Double?,
    val remainingKm: Double?,
    val remainingDays: Int?,
    val triggerSummary: String,
    val wasLogged: Boolean
)

data class UsedBaselineItem(
    val id: String,
    val title: String,
    val reason: String,
    val category: MaintenanceCategory,
    val intervalKm: Double?,
    val intervalDays: Int?,
    val isChecked: Boolean
)

data class EvolutionMilestoneNode(
    val milestoneKm: Double,
    val label: String,
    val timeHint: String?,
    val isCurrentMarker: Boolean,
    val state: MilestoneState,
    val items: List<String>
)

data class FuelLogDisplay(
    val log: FuelLog,
    val distanceSincePrevious: Double? = null,
    val consumptionPer100: Double? = null
)

data class MaintenanceStatus(
    val task: MaintenanceTask,
    val urgency: ReminderUrgency,
    val remainingKm: Double?,
    val remainingDays: Int?,
    val progressFraction: Float
)

data class InsuranceStatus(
    val policy: InsurancePolicy,
    val urgency: ReminderUrgency,
    val daysRemaining: Int,
    /** A later contract took over: kept for what it cost, never a reason for an alert. */
    val isHistory: Boolean = false
)

enum class ActivityType { FUEL, EXPENSE, SERVICE }

data class ActivityItem(
    val id: String,
    val type: ActivityType,
    val title: String,
    val subtitle: String,
    val amount: Double?,
    val timestamp: Long
)

data class MonthlySpendBar(
    /** 0 = January; the screen names it in the app's language. */
    val month: Int,
    val fuelAmount: Double,
    val expenseAmount: Double
) {
    val total: Double get() = fuelAmount + expenseAmount
}

data class ScooterUiState(
    val isLoading: Boolean = true,
    val profile: ScooterProfile = ScooterProfile(),
    val fuelLogs: List<FuelLogDisplay> = emptyList(),
    val rawFuelLogs: List<FuelLog> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val maintenanceStatuses: List<MaintenanceStatus> = emptyList(),
    val insuranceStatuses: List<InsuranceStatus> = emptyList(),
    val serviceRecords: List<ServiceRecord> = emptyList(),
    val documents: List<VehicleDocument> = emptyList(),
    val budget: BudgetStatus? = null,
    val recentActivity: List<ActivityItem> = emptyList(),
    val monthlyBars: List<MonthlySpendBar> = emptyList(),
    val categoryTotals: Map<ExpenseCategory, Double> = emptyMap(),
    val thisMonthSpend: Double = 0.0,
    val totalFuelSpend: Double = 0.0,
    val totalExpenseSpend: Double = 0.0,
    val totalInsuranceSpend: Double = 0.0,
    val totalServiceSpend: Double = 0.0,
    val totalLiters: Double = 0.0,
    val avgConsumptionPer100: Double? = null,
    val avgCostPerKm: Double? = null,
    val avgPricePerLiter: Double? = null,
    val isCheckingFuelPrice: Boolean = false,
    val fuelPriceError: String? = null,
    val scooterAgeDays: Int? = null,
    val personalizedCareItems: List<PersonalizedCareItem> = emptyList(),
    val careEvolutionTree: List<EvolutionMilestoneNode> = emptyList(),
    val usedBaselineChecklist: List<UsedBaselineItem> = emptyList()
) {
    val totalAllSpend: Double get() = totalFuelSpend + totalExpenseSpend + totalInsuranceSpend + totalServiceSpend

    /** The contract that decides today's cover, or null when none was ever entered. */
    val currentInsurance: InsuranceStatus?
        get() = insuranceStatuses.filterNot { it.isHistory }.minByOrNull { it.daysRemaining }

    /** Nothing logged and no scooter chosen: the moment to offer importing a save file. */
    val isEmptyGarage: Boolean
        get() = !isLoading && profile.catalogId == null && rawFuelLogs.isEmpty() && expenses.isEmpty() &&
            insuranceStatuses.isEmpty() && maintenanceStatuses.isEmpty() && serviceRecords.isEmpty()

    val totalOwnershipCost: Double get() = (profile.purchasePrice ?: 0.0) + totalAllSpend

    val distanceOwnedKm: Double?
        get() {
            val base = profile.odometerAtPurchaseKm ?: return if (profile.odometerKm > 0.0 && !profile.isUsed) profile.odometerKm else null
            return (profile.odometerKm - base).takeIf { it >= 0.0 }
        }

    val usedBaselineCompletedCount: Int
        get() = usedBaselineChecklist.count { it.isChecked }

    val selectedSpec: ScooterSpec?
        get() = ScooterCatalog.findById(profile.catalogId)

    /** Cached live fuel price expressed in the user's chosen volume unit (L or gal). */
    val liveFuelPricePerUnit: Double?
        get() {
            val perLiter = profile.cachedFuelPriceLocal ?: return null
            return if (profile.volumeUnit.equals("gal", ignoreCase = true)) {
                perLiter * 3.78541
            } else {
                perLiter
            }
        }

    val liveDieselPricePerUnit: Double?
        get() {
            val usd = profile.cachedDieselPriceUsd ?: return null
            val rate = profile.cachedFxRate ?: return null
            val perLiter = usd * rate
            return if (profile.volumeUnit.equals("gal", ignoreCase = true)) {
                perLiter * 3.78541
            } else {
                perLiter
            }
        }

    val liveEvPricePerKwh: Double?
        get() {
            val usd = profile.cachedEvPriceUsd ?: return null
            val rate = profile.cachedFxRate ?: return null
            return usd * rate
        }

    val alertCount: Int
        get() = maintenanceStatuses.count { it.urgency != ReminderUrgency.OK } +
            insuranceStatuses.count { it.urgency != ReminderUrgency.OK }

    companion object {
        fun compute(
            profile: ScooterProfile,
            fuelLogs: List<FuelLog>,
            expenses: List<Expense>,
            tasks: List<MaintenanceTask>,
            policies: List<InsurancePolicy>,
            services: List<ServiceRecord> = emptyList(),
            documents: List<VehicleDocument> = emptyList(),
            nowMillis: Long = System.currentTimeMillis()
        ): ScooterUiState {
            // Compute per-fill-up consumption (sorted ascending by odometer for delta math)
            val ascFuel = fuelLogs.sortedWith(compareBy<FuelLog> { it.odometerKm }.thenBy { it.timestamp })
            val displayMap = mutableMapOf<Long, FuelLogDisplay>()
            var weightedDistance = 0.0
            var weightedLiters = 0.0
            var pendingLiters = 0.0
            var lastFullOdo: Double? = null

            ascFuel.forEachIndexed { idx, log ->
                val prev = ascFuel.getOrNull(idx - 1)
                val delta = if (prev != null && log.odometerKm > prev.odometerKm) {
                    log.odometerKm - prev.odometerKm
                } else null

                var per100: Double? = null
                if (lastFullOdo == null) {
                    if (log.isFullTank) {
                        lastFullOdo = log.odometerKm
                        pendingLiters = 0.0
                    }
                } else {
                    pendingLiters += log.liters
                    if (log.isFullTank) {
                        val dist = log.odometerKm - lastFullOdo!!
                        if (dist > 0.0 && pendingLiters > 0.0) {
                            per100 = (pendingLiters / dist) * 100.0
                            weightedDistance += dist
                            weightedLiters += pendingLiters
                        }
                        lastFullOdo = log.odometerKm
                        pendingLiters = 0.0
                    }
                }

                displayMap[log.id] = FuelLogDisplay(
                    log = log,
                    distanceSincePrevious = delta,
                    consumptionPer100 = per100
                )
            }

            val fuelDisplayDesc = fuelLogs.map { displayMap[it.id] ?: FuelLogDisplay(it) }
            val avgPer100 = if (weightedDistance > 0.0) (weightedLiters / weightedDistance) * 100.0 else null
            val totalFuelCost = fuelLogs.sumOf { it.totalCost }
            val totalLiters = fuelLogs.sumOf { it.liters }
            val totalExpenseCost = expenses.sumOf { it.amount }
            val totalInsuranceCost = policies.sumOf { it.premiumAmount }
            val totalServiceCost = services.sumOf { it.cost ?: 0.0 }
            // Fill-ups without a recorded cost would drag the average price down.
            val pricedLiters = fuelLogs.filter { it.totalCost > 0.0 }.sumOf { it.liters }
            val avgPricePerLiter = if (pricedLiters > 0.0) totalFuelCost / pricedLiters else null

            // Costs are spread over every km since the first mileage logged, not only the km
            // between two fill-ups: otherwise one service makes a km look absurdly expensive.
            val firstLoggedKm = (fuelLogs.map { it.odometerKm } + services.map { it.odometerKm } + expenses.mapNotNull { it.odometerKm })
                .filter { it > 0.0 }.minOrNull()
            val loggedDistance = firstLoggedKm?.let { profile.odometerKm - it }?.takeIf { it > 0.0 }
            val avgCostPerKm = loggedDistance?.let { (totalFuelCost + totalExpenseCost + totalServiceCost) / it }

            val spends = SpendLedger.spends(fuelLogs, expenses, services, policies)
            val thisMonthKey = CalendarDays.monthKey(nowMillis)

            // Last 6 months spend bars
            val bars = (5 downTo 0).map { offset ->
                val key = thisMonthKey - offset
                val (fuel, other) = spends.filter { CalendarDays.monthKey(it.timestamp) == key }
                    .partition { it.source == SpendSource.FUEL }
                MonthlySpendBar(
                    month = Math.floorMod(key, 12),
                    fuelAmount = fuel.sumOf { it.amount },
                    expenseAmount = other.sumOf { it.amount }
                )
            }

            // Category totals
            val categoryTotals = expenses
                .groupBy { ExpenseCategory.fromName(it.category) }
                .mapValues { (_, list) -> list.sumOf { it.amount } }
                .entries
                .sortedByDescending { it.value }
                .associate { it.key to it.value }

            // Maintenance statuses
            val maintenanceStatuses = tasks.map { task ->
                val remainingKm = task.intervalKm?.let { interval ->
                    (task.lastServiceKm + interval) - profile.odometerKm
                }
                val remainingDays = task.intervalDays?.let { days ->
                    val dueAt = task.lastServiceDate + TimeUnit.DAYS.toMillis(days.toLong())
                    TimeUnit.MILLISECONDS.toDays(dueAt - nowMillis).toInt()
                }

                val kmProgress = task.intervalKm?.takeIf { it > 0.0 }?.let { interval ->
                    ((profile.odometerKm - task.lastServiceKm) / interval).toFloat().coerceIn(0f, 1.2f)
                }
                val dayProgress = task.intervalDays?.takeIf { it > 0 }?.let { days ->
                    val elapsedDays = TimeUnit.MILLISECONDS.toDays(nowMillis - task.lastServiceDate).toFloat()
                    (elapsedDays / days.toFloat()).coerceIn(0f, 1.2f)
                }

                val progress = listOfNotNull(kmProgress, dayProgress).maxOrNull()?.coerceIn(0f, 1f) ?: 0f

                val urgency = when {
                    BreakInService.isSettled(task, profile.odometerKm, services) -> ReminderUrgency.OK
                    (remainingKm != null && remainingKm <= 0.0) || (remainingDays != null && remainingDays < 0) ->
                        ReminderUrgency.OVERDUE
                    (remainingKm != null && remainingKm <= (task.intervalKm ?: 0.0) * 0.15) ||
                        (remainingDays != null && remainingDays <= 14) ->
                        ReminderUrgency.DUE_SOON
                    else -> ReminderUrgency.OK
                }

                MaintenanceStatus(
                    task = task,
                    urgency = urgency,
                    remainingKm = remainingKm,
                    remainingDays = remainingDays,
                    progressFraction = progress
                )
            }.sortedWith(
                compareBy<MaintenanceStatus> {
                    when (it.urgency) {
                        ReminderUrgency.OVERDUE -> 0
                        ReminderUrgency.DUE_SOON -> 1
                        ReminderUrgency.OK -> 2
                    }
                }.thenBy { it.remainingKm ?: Double.MAX_VALUE }
            )

            // Insurance statuses
            val historyIds = InsuranceTimeline.historyIds(policies, nowMillis)
            val insuranceStatuses = policies.map { policy ->
                val daysLeft = CalendarDays.between(nowMillis, policy.expiryDate)
                val isHistory = policy.id in historyIds
                val urgency = when {
                    isHistory -> ReminderUrgency.OK
                    daysLeft < 0 -> ReminderUrgency.OVERDUE
                    daysLeft <= policy.reminderDaysBefore -> ReminderUrgency.DUE_SOON
                    else -> ReminderUrgency.OK
                }
                InsuranceStatus(
                    policy = policy,
                    urgency = urgency,
                    daysRemaining = daysLeft,
                    isHistory = isHistory
                )
            }.sortedWith(compareBy<InsuranceStatus> { it.isHistory }.thenBy { if (it.isHistory) -it.daysRemaining else it.daysRemaining })

            // Recent activity timeline
            val activity = buildList {
                fuelLogs.forEach { f ->
                    add(
                        ActivityItem(
                            id = "fuel_${f.id}",
                            type = ActivityType.FUEL,
                            title = if (f.station.isNotBlank()) f.station else "Fuel Fill-Up",
                            subtitle = "${"%.2f".format(f.liters)} ${profile.volumeUnit} • ${"%.0f".format(f.odometerKm)} ${profile.distanceUnit}",
                            amount = f.totalCost,
                            timestamp = f.timestamp
                        )
                    )
                }
                expenses.forEach { e ->
                    add(
                        ActivityItem(
                            id = "exp_${e.id}",
                            type = ActivityType.EXPENSE,
                            title = e.title,
                            subtitle = ExpenseCategory.fromName(e.category).label,
                            amount = e.amount,
                            timestamp = e.timestamp
                        )
                    )
                }
                services.forEach { r ->
                    add(
                        ActivityItem(
                            id = "svc_${r.id}",
                            type = ActivityType.SERVICE,
                            title = r.displayTitle,
                            subtitle = listOf("${"%.0f".format(r.odometerKm)} ${profile.distanceUnit}", r.shop)
                                .filter { it.isNotBlank() }.joinToString(" • "),
                            amount = r.cost,
                            timestamp = r.timestamp
                        )
                    )
                }
            }.sortedByDescending { it.timestamp }.take(6)

            // Personalized care status & evolution tree based on odometer + purchase date
            val selectedSpec = ScooterCatalog.findById(profile.catalogId)
            val scooterAgeDays = profile.purchaseDateMillis?.let { purchaseMs ->
                TimeUnit.MILLISECONDS.toDays(nowMillis - purchaseMs).toInt().coerceAtLeast(0)
            }
            val taskByTitle = tasks.associateBy { it.title.trim().lowercase(Locale.ROOT) }

            val personalizedCare = if (selectedSpec != null) {
                val breakInOver = BreakInService.isOver(profile.odometerKm, services)
                selectedSpec.maintenanceGuide.filterNot {
                    BreakInService.isBreakIn(it.title) && breakInOver
                }.map { guideItem ->
                    // The owner's own interval, when the job has a reminder, beats the guide's.
                    val item = taskByTitle[guideItem.title.trim().lowercase(Locale.ROOT)]
                        ?.let { guideItem.copy(intervalKm = it.intervalKm, intervalDays = it.intervalDays) }
                        ?: guideItem
                    val existing = taskByTitle[item.title.trim().lowercase(Locale.ROOT)]
                    val baseKm = existing?.lastServiceKm ?: 0.0
                    val baseDate = existing?.lastServiceDate ?: profile.purchaseDateMillis

                    val nextDueKm = item.intervalKm?.let { baseKm + it }
                    val remainingKm = nextDueKm?.let { it - profile.odometerKm }
                    val remainingDays = if (item.intervalDays != null && baseDate != null) {
                        val dueAt = baseDate + TimeUnit.DAYS.toMillis(item.intervalDays.toLong())
                        TimeUnit.MILLISECONDS.toDays(dueAt - nowMillis).toInt()
                    } else null

                    val overdueByKm = remainingKm != null && remainingKm <= 0.0
                    val overdueByTime = remainingDays != null && remainingDays <= 0
                    val soonByKm = remainingKm != null && item.intervalKm != null &&
                        remainingKm <= max(item.intervalKm * 0.2, 200.0)
                    val soonByTime = remainingDays != null && remainingDays <= 21

                    val state = when {
                        overdueByKm || overdueByTime -> MilestoneState.DUE_NOW
                        soonByKm || soonByTime -> MilestoneState.DUE_SOON
                        else -> MilestoneState.UPCOMING
                    }

                    val triggerSummary = buildString {
                        when {
                            overdueByKm && overdueByTime -> append("Due by ${profile.distanceUnit} & age")
                            overdueByKm -> append("Due by ${profile.distanceUnit} (${(-remainingKm!!).toInt()} ${profile.distanceUnit} past)")
                            overdueByTime -> append("Due by time (${-remainingDays!!}d past)")
                            soonByKm && remainingKm != null -> append("In ${remainingKm.toInt()} ${profile.distanceUnit}")
                            soonByTime && remainingDays != null -> append("In ${remainingDays}d")
                            remainingKm != null && remainingDays != null ->
                                append("In ${remainingKm.toInt()} ${profile.distanceUnit} or ${formatShortDays(remainingDays)}")
                            remainingKm != null -> append("In ${remainingKm.toInt()} ${profile.distanceUnit}")
                            remainingDays != null -> append("In ${formatShortDays(remainingDays)}")
                            else -> append("Scheduled")
                        }
                    }

                    PersonalizedCareItem(
                        guideItem = item,
                        state = state,
                        lastBaseKm = baseKm,
                        nextDueKm = nextDueKm,
                        remainingKm = remainingKm,
                        remainingDays = remainingDays,
                        triggerSummary = triggerSummary,
                        wasLogged = existing != null
                    )
                }.sortedWith(
                    compareBy<PersonalizedCareItem> {
                        when (it.state) {
                            MilestoneState.DUE_NOW -> 0
                            MilestoneState.DUE_SOON -> 1
                            MilestoneState.UPCOMING -> 2
                            MilestoneState.DONE -> 3
                        }
                    }.thenBy { it.remainingKm ?: Double.MAX_VALUE }
                )
            } else {
                emptyList()
            }

            val evolutionTree = if (selectedSpec != null) {
                buildEvolutionTree(
                    spec = selectedSpec,
                    currentOdo = profile.odometerKm,
                    distanceUnit = profile.distanceUnit,
                    scooterAgeDays = scooterAgeDays,
                    personalizedCare = personalizedCare
                )
            } else {
                emptyList()
            }

            val usedChecklist = if (profile.isUsed) {
                buildUsedBaselineChecklist(
                    spec = selectedSpec,
                    tasks = tasks,
                    purchaseDateMillis = profile.purchaseDateMillis,
                    purchaseOdoKm = profile.odometerAtPurchaseKm
                )
            } else {
                emptyList()
            }

            return ScooterUiState(
                isLoading = false,
                profile = profile,
                fuelLogs = fuelDisplayDesc,
                rawFuelLogs = fuelLogs,
                expenses = expenses,
                maintenanceStatuses = maintenanceStatuses,
                insuranceStatuses = insuranceStatuses,
                serviceRecords = services,
                documents = documents,
                budget = SpendLedger.budget(spends, profile.monthlyBudget, nowMillis),
                recentActivity = activity,
                monthlyBars = bars,
                categoryTotals = categoryTotals,
                thisMonthSpend = SpendLedger.monthTotal(spends, thisMonthKey),
                totalFuelSpend = totalFuelCost,
                totalExpenseSpend = totalExpenseCost,
                totalInsuranceSpend = totalInsuranceCost,
                totalServiceSpend = totalServiceCost,
                totalLiters = totalLiters,
                avgConsumptionPer100 = avgPer100,
                avgCostPerKm = avgCostPerKm,
                avgPricePerLiter = avgPricePerLiter,
                scooterAgeDays = scooterAgeDays,
                personalizedCareItems = personalizedCare,
                careEvolutionTree = evolutionTree,
                usedBaselineChecklist = usedChecklist
            )
        }

        private fun buildUsedBaselineChecklist(
            spec: ScooterSpec?,
            tasks: List<MaintenanceTask>,
            purchaseDateMillis: Long?,
            purchaseOdoKm: Double?
        ): List<UsedBaselineItem> {
            val oilInterval = spec?.maintenanceGuide
                ?.firstOrNull { it.category == MaintenanceCategory.OIL_CHANGE && it.title.contains("Engine", ignoreCase = true) }
                ?.intervalKm ?: 2000.0
            val beltInterval = spec?.maintenanceGuide
                ?.firstOrNull { it.category == MaintenanceCategory.BELT }
                ?.intervalKm ?: 12000.0
            val airInterval = spec?.maintenanceGuide
                ?.firstOrNull { it.category == MaintenanceCategory.FILTER }
                ?.intervalKm ?: 4000.0

            val specs = listOf(
                Triple("Engine Oil Change", "Unknown age/grade from previous owner — start fresh", MaintenanceCategory.OIL_CHANGE to Pair(oilInterval, 180)),
                Triple("Transmission Gear Oil", "Low-cost final-drive reset (check level & leaks)", MaintenanceCategory.OIL_CHANGE to Pair(5000.0, 365)),
                Triple("Brake Pads & DOT 4 Fluid", "Inspect pad thickness, disc wear & lever feel", MaintenanceCategory.BRAKES to Pair(5000.0, 365)),
                Triple("Drive Belt & Rollers", "Check belt cracks, glazing & variator wear", MaintenanceCategory.BELT to Pair(beltInterval, 730)),
                Triple("Air Filter & Spark Plug", "Restore smooth cold starts & fuel efficiency", MaintenanceCategory.FILTER to Pair(airInterval, 365)),
                Triple("Tires (DOT Age) & Steering", "Check tire manufacture date, tread & bearing play", MaintenanceCategory.TIRES to Pair(4000.0, 180))
            )

            return specs.mapIndexed { idx, (title, reason, meta) ->
                val (category, intervals) = meta
                val (intervalKm, intervalDays) = intervals
                val matched = tasks.firstOrNull { task ->
                    val t = task.title.trim().lowercase(Locale.ROOT)
                    val target = title.lowercase(Locale.ROOT)
                    val nameMatch = t == target || (
                        target.contains("engine oil") && t.contains("engine oil")
                    ) || (
                        target.contains("transmission") && (t.contains("transmission") || t.contains("gear oil"))
                    ) || (
                        target.contains("brake") && t.contains("brake")
                    ) || (
                        target.contains("belt") && (t.contains("belt") || t.contains("variator"))
                    ) || (
                        target.contains("air filter") && (t.contains("air") || t.contains("spark"))
                    ) || (
                        target.contains("tire") && t.contains("tire")
                    )
                    if (!nameMatch) return@firstOrNull false
                    val afterDate = purchaseDateMillis == null || task.lastServiceDate >= purchaseDateMillis
                    val afterKm = purchaseOdoKm == null || task.lastServiceKm >= purchaseOdoKm
                    val markedViaChecklist = task.notes.contains("Used-scooter baseline", ignoreCase = true)
                    markedViaChecklist || (afterDate && afterKm)
                }
                UsedBaselineItem(
                    id = "used_check_$idx",
                    title = title,
                    reason = reason,
                    category = category,
                    intervalKm = intervalKm,
                    intervalDays = intervalDays,
                    isChecked = matched != null
                )
            }
        }

        fun formatShortDays(days: Int): String {
            val d = days.coerceAtLeast(0)
            return when {
                d >= 365 -> {
                    val yrs = d / 365
                    val mos = (d % 365) / 30
                    if (mos > 0) "${yrs}y ${mos}m" else "${yrs}y"
                }
                d >= 60 -> "${d / 30} mo"
                else -> "${d}d"
            }
        }

        private fun buildEvolutionTree(
            spec: ScooterSpec,
            currentOdo: Double,
            distanceUnit: String,
            scooterAgeDays: Int?,
            personalizedCare: List<PersonalizedCareItem>
        ): List<EvolutionMilestoneNode> {
            val intervals = spec.maintenanceGuide.mapNotNull { it.intervalKm }.filter { it > 0 }
            val hasBreakIn300 = intervals.any { it == 300.0 }
            val hasBreakIn500 = intervals.any { it == 500.0 }
            val oilInterval = spec.maintenanceGuide
                .firstOrNull { it.category == MaintenanceCategory.OIL_CHANGE }
                ?.intervalKm ?: 2000.0
            val stepKm = when {
                oilInterval <= 2500.0 -> 2000.0
                oilInterval <= 4000.0 -> 2000.0
                else -> 4000.0
            }

            // Build clean milestone set centered around current odometer
            val milestones = sortedSetOf<Double>()
            if (hasBreakIn300) milestones.add(300.0)
            if (hasBreakIn500) milestones.add(500.0)
            milestones.add(1000.0)

            val maxRange = max(10000.0, ceil(currentOdo / stepKm) * stepKm + stepKm * 2)
            var km = if (stepKm == 2000.0) 2000.0 else stepKm
            while (km <= maxRange && milestones.size < 14) {
                milestones.add(km)
                km += stepKm
            }
            // Make sure key major intervals appear when near the scooter's mileage
            listOf(4000.0, 5000.0, 8000.0, 10000.0).forEach { major ->
                if (major <= maxRange && milestones.size < 16) milestones.add(major)
            }

            // Filter to a focused window if odometer is very high (keep first break-in + window around current)
            val orderedMilestones = if (milestones.size > 10 && currentOdo > 6000.0) {
                val lowerBound = (currentOdo - stepKm * 2).coerceAtLeast(0.0)
                val upperBound = currentOdo + stepKm * 3
                val subset = milestones.filter { it in lowerBound..upperBound }.toMutableList()
                milestones.firstOrNull()?.let { first -> if (first !in subset) subset.add(0, first) }
                subset.sorted()
            } else {
                milestones.toList()
            }

            val personalizedMap = personalizedCare.associateBy { it.guideItem.title }
            val result = mutableListOf<EvolutionMilestoneNode>()
            var insertedCurrent = false

            orderedMilestones.forEach { m ->
                if (!insertedCurrent && currentOdo < m) {
                    result.add(
                        EvolutionMilestoneNode(
                            milestoneKm = currentOdo,
                            label = "You are here • ${currentOdo.toInt()} $distanceUnit",
                            timeHint = scooterAgeDays?.let { "Age: ${formatShortDays(it)}" },
                            isCurrentMarker = true,
                            state = MilestoneState.UPCOMING,
                            items = emptyList()
                        )
                    )
                    insertedCurrent = true
                }

                val matchedGuideItems = spec.maintenanceGuide.filter { item ->
                    val iv = item.intervalKm ?: return@filter false
                    when {
                        iv <= 1000.0 && item.title.contains("Break-in", ignoreCase = true) -> m == iv
                        m == 1000.0 && item.category == MaintenanceCategory.OIL_CHANGE && iv <= 2500.0 -> true
                        else -> m >= iv && (m.toInt() % iv.toInt() == 0)
                    }
                }
                val itemLabels = matchedGuideItems.map { "${it.title} (${it.action.substringBefore(' ')})" }
                val shortestDays = matchedGuideItems.mapNotNull { it.intervalDays }.minOrNull()
                val timeHint = shortestDays?.let { "~${formatShortDays(it)}" }

                val hasDueItem = matchedGuideItems.any { item ->
                    personalizedMap[item.title]?.state == MilestoneState.DUE_NOW
                }
                val state = when {
                    m < currentOdo - stepKm -> MilestoneState.DONE
                    m <= currentOdo && hasDueItem -> MilestoneState.DUE_NOW
                    m <= currentOdo -> MilestoneState.DONE
                    m <= currentOdo + stepKm -> MilestoneState.DUE_SOON
                    else -> MilestoneState.UPCOMING
                }

                if (itemLabels.isNotEmpty() || m <= 1000.0) {
                    result.add(
                        EvolutionMilestoneNode(
                            milestoneKm = m,
                            label = "${m.toInt()} $distanceUnit",
                            timeHint = timeHint,
                            isCurrentMarker = false,
                            state = state,
                            items = if (itemLabels.isNotEmpty()) itemLabels else listOf("Routine inspection")
                        )
                    )
                }
            }

            if (!insertedCurrent) {
                result.add(
                    EvolutionMilestoneNode(
                        milestoneKm = currentOdo,
                        label = "You are here • ${currentOdo.toInt()} $distanceUnit",
                        timeHint = scooterAgeDays?.let { "Age: ${formatShortDays(it)}" },
                        isCurrentMarker = true,
                        state = MilestoneState.UPCOMING,
                        items = emptyList()
                    )
                )
            }

            return result
        }
    }
}
