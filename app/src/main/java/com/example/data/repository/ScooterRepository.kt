package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.catalog.MaintenanceGuideItem
import com.example.data.catalog.ScooterSpec
import com.example.data.local.AppDatabase
import com.example.data.local.Expense
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.ScooterProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScooterRepository(private val db: AppDatabase) {

    val profile: Flow<ScooterProfile> = db.scooterProfileDao().observeProfile()
        .map { it ?: ScooterProfile() }

    val fuelLogs: Flow<List<FuelLog>> = db.fuelLogDao().observeAll()
    val expenses: Flow<List<Expense>> = db.expenseDao().observeAll()
    val maintenanceTasks: Flow<List<MaintenanceTask>> = db.maintenanceDao().observeAll()
    val insurancePolicies: Flow<List<InsurancePolicy>> = db.insuranceDao().observeAll()

    suspend fun saveProfile(profile: ScooterProfile) {
        db.scooterProfileDao().upsertProfile(profile.copy(id = 1))
    }

    suspend fun updateOdometer(newOdometerKm: Double) {
        val existing = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        db.scooterProfileDao().upsertProfile(existing.copy(odometerKm = newOdometerKm))
    }

    suspend fun updatePurchaseDate(purchaseDateMillis: Long?) {
        val existing = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        db.scooterProfileDao().upsertProfile(existing.copy(purchaseDateMillis = purchaseDateMillis))
    }

    suspend fun markGuideItemDone(item: MaintenanceGuideItem, doneAtKm: Double, doneAtDate: Long = System.currentTimeMillis()) {
        val key = item.title.trim().lowercase(Locale.ROOT)
        val existingTask = db.maintenanceDao().getAllOnce()
            .firstOrNull { it.title.trim().lowercase(Locale.ROOT) == key }
        if (existingTask != null) {
            db.maintenanceDao().update(
                existingTask.copy(lastServiceKm = doneAtKm, lastServiceDate = doneAtDate)
            )
        } else {
            db.maintenanceDao().insert(
                MaintenanceTask(
                    title = item.title,
                    category = item.category.name,
                    lastServiceDate = doneAtDate,
                    lastServiceKm = doneAtKm,
                    intervalKm = item.intervalKm,
                    intervalDays = item.intervalDays,
                    notes = "${item.action}: ${item.details}"
                )
            )
        }
        val current = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        if (doneAtKm > current.odometerKm) {
            db.scooterProfileDao().upsertProfile(current.copy(odometerKm = doneAtKm))
        }
    }

    suspend fun applyCatalogScooter(
        spec: ScooterSpec,
        year: Int,
        importReminders: Boolean,
        purchasePrice: Double? = null,
        isUsed: Boolean = false,
        odometerAtPurchaseKm: Double? = null
    ): Int {
        val existing = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        val updatedName = if (existing.name.isBlank() || existing.name == "My Scooter") {
            spec.fullName
        } else {
            existing.name
        }
        val effectiveOdo = when {
            odometerAtPurchaseKm != null && odometerAtPurchaseKm > existing.odometerKm -> odometerAtPurchaseKm
            else -> existing.odometerKm
        }
        val finalPurchaseOdo = if (isUsed) {
            odometerAtPurchaseKm ?: existing.odometerAtPurchaseKm ?: effectiveOdo.takeIf { it > 0.0 }
        } else {
            0.0
        }
        db.scooterProfileDao().upsertProfile(
            existing.copy(
                name = updatedName,
                brand = spec.brand.displayName,
                modelName = spec.model,
                catalogId = spec.id,
                makeModel = spec.fullName,
                year = year,
                tankCapacityLiters = spec.tankCapacityLiters,
                purchasePrice = purchasePrice ?: existing.purchasePrice,
                isUsed = isUsed,
                odometerAtPurchaseKm = finalPurchaseOdo,
                odometerKm = effectiveOdo,
                purchaseDateMillis = existing.purchaseDateMillis ?: System.currentTimeMillis()
            )
        )
        return if (importReminders) {
            importMaintenanceGuide(spec)
        } else {
            0
        }
    }

    suspend fun markUsedBaselineCheckDone(
        title: String,
        category: com.example.data.local.MaintenanceCategory,
        intervalKm: Double?,
        intervalDays: Int?,
        notes: String,
        doneAtKm: Double,
        doneAtDate: Long = System.currentTimeMillis()
    ) {
        val key = title.trim().lowercase(Locale.ROOT)
        val existingTask = db.maintenanceDao().getAllOnce()
            .firstOrNull { it.title.trim().lowercase(Locale.ROOT) == key }
        if (existingTask != null) {
            db.maintenanceDao().update(
                existingTask.copy(lastServiceKm = doneAtKm, lastServiceDate = doneAtDate)
            )
        } else {
            db.maintenanceDao().insert(
                MaintenanceTask(
                    title = title,
                    category = category.name,
                    lastServiceDate = doneAtDate,
                    lastServiceKm = doneAtKm,
                    intervalKm = intervalKm,
                    intervalDays = intervalDays,
                    notes = notes
                )
            )
        }
        val current = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        if (doneAtKm > current.odometerKm) {
            db.scooterProfileDao().upsertProfile(current.copy(odometerKm = doneAtKm))
        }
    }

    suspend fun importMaintenanceGuide(spec: ScooterSpec): Int {
        val existing = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        val existingTitles = db.maintenanceDao().getAllOnce()
            .map { it.title.trim().lowercase(Locale.ROOT) }
            .toSet()
        val now = System.currentTimeMillis()
        var addedCount = 0
        spec.maintenanceGuide.forEach { item ->
            val key = item.title.trim().lowercase(Locale.ROOT)
            if (key !in existingTitles) {
                db.maintenanceDao().insert(
                    MaintenanceTask(
                        title = item.title,
                        category = item.category.name,
                        lastServiceDate = now,
                        lastServiceKm = existing.odometerKm,
                        intervalKm = item.intervalKm,
                        intervalDays = item.intervalDays,
                        notes = "${item.action}: ${item.details}"
                    )
                )
                addedCount++
            }
        }
        return addedCount
    }

    suspend fun updateCountry(
        countryCode: String,
        countryName: String,
        currencyCode: String? = null,
        currencySymbol: String? = null
    ) {
        val existing = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        val countryChanged = !existing.countryCode.equals(countryCode, ignoreCase = true)
        db.scooterProfileDao().upsertProfile(
            existing.copy(
                countryCode = countryCode,
                countryName = countryName,
                currencyCode = currencyCode ?: existing.currencyCode,
                currencySymbol = currencySymbol ?: existing.currencySymbol,
                cachedFuelPriceUsd = if (countryChanged) null else existing.cachedFuelPriceUsd,
                cachedFuelPriceLocal = if (countryChanged) null else existing.cachedFuelPriceLocal,
                cachedDieselPriceUsd = if (countryChanged) null else existing.cachedDieselPriceUsd,
                cachedEvPriceUsd = if (countryChanged) null else existing.cachedEvPriceUsd,
                cachedFxRate = if (countryChanged) null else existing.cachedFxRate,
                cachedFuelDataDate = if (countryChanged) null else existing.cachedFuelDataDate,
                cachedFuelUpdatedAt = if (countryChanged) null else existing.cachedFuelUpdatedAt,
                cachedFuelSource = if (countryChanged) null else existing.cachedFuelSource
            )
        )
    }

    suspend fun updateDefaultCurrency(currencyCode: String, currencySymbol: String) {
        val existing = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        db.scooterProfileDao().upsertProfile(
            existing.copy(
                currencyCode = currencyCode,
                currencySymbol = currencySymbol
            )
        )
    }

    suspend fun updateCachedFuelPrice(
        countryCode: String,
        priceUsdPerLiter: Double,
        priceLocalPerLiter: Double,
        dieselUsdPerLiter: Double? = null,
        evUsdPerKwh: Double? = null,
        fxRate: Double? = null,
        dataDate: String? = null,
        updatedAt: Long,
        sourceUrl: String
    ) {
        val existing = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        if (!existing.countryCode.equals(countryCode, ignoreCase = true)) return
        db.scooterProfileDao().upsertProfile(
            existing.copy(
                cachedFuelPriceUsd = priceUsdPerLiter,
                cachedFuelPriceLocal = priceLocalPerLiter,
                cachedDieselPriceUsd = dieselUsdPerLiter ?: existing.cachedDieselPriceUsd,
                cachedEvPriceUsd = evUsdPerKwh ?: existing.cachedEvPriceUsd,
                cachedFxRate = fxRate ?: existing.cachedFxRate,
                cachedFuelDataDate = dataDate ?: existing.cachedFuelDataDate,
                cachedFuelUpdatedAt = updatedAt,
                cachedFuelSource = sourceUrl
            )
        )
    }

    suspend fun addOrUpdateFuelLog(log: FuelLog) {
        if (log.id == 0L) {
            db.fuelLogDao().insert(log)
        } else {
            db.fuelLogDao().update(log)
        }
        val current = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        if (log.odometerKm > current.odometerKm) {
            db.scooterProfileDao().upsertProfile(current.copy(odometerKm = log.odometerKm))
        }
    }

    suspend fun deleteFuelLog(id: Long) = db.fuelLogDao().deleteById(id)

    suspend fun addOrUpdateExpense(expense: Expense) {
        if (expense.id == 0L) {
            db.expenseDao().insert(expense)
        } else {
            db.expenseDao().update(expense)
        }
        val odo = expense.odometerKm
        if (odo != null) {
            val current = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
            if (odo > current.odometerKm) {
                db.scooterProfileDao().upsertProfile(current.copy(odometerKm = odo))
            }
        }
    }

    suspend fun deleteExpense(id: Long) = db.expenseDao().deleteById(id)

    suspend fun addOrUpdateMaintenanceTask(task: MaintenanceTask) {
        if (task.id == 0L) {
            db.maintenanceDao().insert(task)
        } else {
            db.maintenanceDao().update(task)
        }
    }

    suspend fun markMaintenanceDone(task: MaintenanceTask, doneAtKm: Double, doneAtDate: Long) {
        db.maintenanceDao().update(
            task.copy(
                lastServiceKm = doneAtKm,
                lastServiceDate = doneAtDate
            )
        )
        val current = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        if (doneAtKm > current.odometerKm) {
            db.scooterProfileDao().upsertProfile(current.copy(odometerKm = doneAtKm))
        }
    }

    suspend fun deleteMaintenanceTask(id: Long) = db.maintenanceDao().deleteById(id)

    suspend fun addOrUpdateInsurancePolicy(policy: InsurancePolicy) {
        if (policy.id == 0L) {
            db.insuranceDao().insert(policy)
        } else {
            db.insuranceDao().update(policy)
        }
    }

    suspend fun renewInsurancePolicy(policy: InsurancePolicy, newStart: Long, newExpiry: Long, newPremium: Double) {
        db.insuranceDao().update(
            policy.copy(
                startDate = newStart,
                expiryDate = newExpiry,
                premiumAmount = newPremium
            )
        )
    }

    suspend fun deleteInsurancePolicy(id: Long) = db.insuranceDao().deleteById(id)

    fun buildTextSummary(
        profile: ScooterProfile,
        fuelLogs: List<FuelLog>,
        expenses: List<Expense>,
        tasks: List<MaintenanceTask>,
        policies: List<InsurancePolicy>
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val sb = StringBuilder()
        sb.appendLine("SCOOTER COMPANION — OFFLINE BACKUP")
        sb.appendLine("Vehicle: ${profile.name} (${profile.makeModel}, ${profile.year})")
        sb.appendLine("Condition: ${if (profile.isUsed) "Used" else "New"}")
        profile.purchasePrice?.let {
            sb.appendLine("Purchase Price: ${profile.currencySymbol} ${"%.2f".format(it)}")
        }
        if (profile.isUsed && profile.odometerAtPurchaseKm != null) {
            sb.appendLine("Odometer at Purchase: ${"%.0f".format(profile.odometerAtPurchaseKm)} ${profile.distanceUnit}")
        }
        if (profile.plateNumber.isNotBlank()) sb.appendLine("Plate: ${profile.plateNumber}")
        sb.appendLine("Odometer: ${"%.0f".format(profile.odometerKm)} ${profile.distanceUnit}")
        val runningTotal = fuelLogs.sumOf { it.totalCost } + expenses.sumOf { it.amount } + policies.sumOf { it.premiumAmount }
        val ownershipTotal = runningTotal + (profile.purchasePrice ?: 0.0)
        sb.appendLine("Total Ownership Cost: ${profile.currencySymbol} ${"%.2f".format(ownershipTotal)}")
        sb.appendLine()

        sb.appendLine("FUEL LOGS (${fuelLogs.size})")
        sb.appendLine("Date,Odometer(${profile.distanceUnit}),Volume(${profile.volumeUnit}),Cost(${profile.currencySymbol}),Station")
        fuelLogs.forEach { log ->
            sb.appendLine("${dateFormat.format(Date(log.timestamp))},${log.odometerKm},${log.liters},${log.totalCost},${log.station.replace(',', ' ')}")
        }
        sb.appendLine()

        sb.appendLine("EXPENSES (${expenses.size})")
        sb.appendLine("Date,Title,Category,Amount(${profile.currencySymbol})")
        expenses.forEach { e ->
            sb.appendLine("${dateFormat.format(Date(e.timestamp))},${e.title.replace(',', ' ')},${e.category},${e.amount}")
        }
        sb.appendLine()

        sb.appendLine("MAINTENANCE (${tasks.size})")
        tasks.forEach { t ->
            sb.appendLine("- ${t.title} (${t.category}): last ${t.lastServiceKm} ${profile.distanceUnit} on ${dateFormat.format(Date(t.lastServiceDate))}")
        }
        sb.appendLine()

        sb.appendLine("INSURANCE (${policies.size})")
        policies.forEach { p ->
            sb.appendLine("- ${p.provider} #${p.policyNumber}: expires ${dateFormat.format(Date(p.expiryDate))}, ${profile.currencySymbol} ${p.premiumAmount}")
        }
        return sb.toString()
    }

    /** Exports the entire local database into a portable, versioned JSON backup string. */
    suspend fun exportJsonBackup(): String {
        val snapshot = com.example.data.backup.BackupSnapshot(
            profile = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile(),
            fuelLogs = db.fuelLogDao().getAllOnce(),
            expenses = db.expenseDao().getAllOnce(),
            maintenanceTasks = db.maintenanceDao().getAllOnce(),
            insurancePolicies = db.insuranceDao().getAllOnce()
        )
        return com.example.data.backup.BackupCodec.encode(snapshot)
    }

    /**
     * Atomically restores all tables from a JSON backup string inside a Room transaction.
     * Returns the decoded [com.example.data.backup.BackupSnapshot] on success, or an error Result.
     */
    suspend fun restoreJsonBackup(rawJson: String): Result<com.example.data.backup.BackupSnapshot> = runCatching {
        val snapshot = com.example.data.backup.BackupCodec.decode(rawJson)
        db.withTransaction {
            db.scooterProfileDao().upsertProfile(snapshot.profile.copy(id = 1))
            db.fuelLogDao().deleteAll()
            snapshot.fuelLogs.forEach { db.fuelLogDao().insert(it.copy(id = 0)) }
            db.expenseDao().deleteAll()
            snapshot.expenses.forEach { db.expenseDao().insert(it.copy(id = 0)) }
            db.maintenanceDao().deleteAll()
            snapshot.maintenanceTasks.forEach { db.maintenanceDao().insert(it.copy(id = 0)) }
            db.insuranceDao().deleteAll()
            snapshot.insurancePolicies.forEach { db.insuranceDao().insert(it.copy(id = 0)) }
        }
        snapshot
    }
}
