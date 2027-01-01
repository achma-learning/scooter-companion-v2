package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.backup.BackupCodec
import com.example.data.backup.BackupSnapshot
import com.example.data.backup.PhotoStore
import com.example.data.catalog.MaintenanceGuideItem
import com.example.data.catalog.ScooterCatalog
import com.example.data.catalog.ScooterSpec
import com.example.data.local.AppDatabase
import com.example.data.local.Expense
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.OdometerReading
import com.example.data.local.ScooterProfile
import com.example.data.local.ServiceRecord
import com.example.data.local.VehicleDocument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScooterRepository(
    private val db: AppDatabase,
    private val photoStore: PhotoStore? = null
) {

    val profile: Flow<ScooterProfile> = db.scooterProfileDao().observeProfile()
        .map { it ?: ScooterProfile() }

    val fuelLogs: Flow<List<FuelLog>> = db.fuelLogDao().observeAll()
    val expenses: Flow<List<Expense>> = db.expenseDao().observeAll()
    val maintenanceTasks: Flow<List<MaintenanceTask>> = db.maintenanceDao().observeAll()
    val insurancePolicies: Flow<List<InsurancePolicy>> = db.insuranceDao().observeAll()
    val serviceRecords: Flow<List<ServiceRecord>> = db.serviceRecordDao().observeAll()
    val documents: Flow<List<VehicleDocument>> = db.documentDao().observeAll()

    suspend fun saveProfile(profile: ScooterProfile) {
        db.scooterProfileDao().upsertProfile(profile.copy(id = 1))
    }

    suspend fun updateOdometer(newOdometerKm: Double) {
        val existing = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        db.scooterProfileDao().upsertProfile(existing.copy(odometerKm = newOdometerKm))
        db.odometerDao().insert(OdometerReading(timestamp = System.currentTimeMillis(), odometerKm = newOdometerKm))
    }

    suspend fun updatePurchaseDate(purchaseDateMillis: Long?) {
        val existing = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        db.scooterProfileDao().upsertProfile(existing.copy(purchaseDateMillis = purchaseDateMillis))
    }

    suspend fun markGuideItemDone(item: MaintenanceGuideItem, doneAtKm: Double, doneAtDate: Long = System.currentTimeMillis()) =
        markTaskDone(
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

    /** Resets the reminder titled like [done] (or creates it) and writes the job in the logbook. */
    private suspend fun markTaskDone(done: MaintenanceTask) = db.withTransaction {
        val existing = findTask(done.title)
        if (existing == null) {
            db.maintenanceDao().insert(done)
        } else {
            db.maintenanceDao().update(
                existing.copy(lastServiceKm = done.lastServiceKm, lastServiceDate = done.lastServiceDate)
            )
        }
        db.serviceRecordDao().insert(
            ServiceRecord(
                timestamp = done.lastServiceDate,
                odometerKm = done.lastServiceKm,
                taskTitles = ServiceRecord.joinTasks(listOf(existing?.title ?: done.title))
            )
        )
        raiseOdometer(done.lastServiceKm)
    }

    private suspend fun findTask(title: String): MaintenanceTask? {
        val key = title.trim().lowercase(Locale.ROOT)
        return db.maintenanceDao().getAllOnce().firstOrNull { it.title.trim().lowercase(Locale.ROOT) == key }
    }

    private suspend fun raiseOdometer(km: Double) {
        val current = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        if (km > current.odometerKm) db.scooterProfileDao().upsertProfile(current.copy(odometerKm = km))
    }

    /**
     * Saves a logbook entry and keeps the reminders in step: a job done later than its reminder
     * knows resets it, an older visit entered afterwards changes nothing, and correcting a visit
     * corrects the reminders that were counted from it.
     */
    suspend fun saveServiceRecord(record: ServiceRecord) = db.withTransaction {
        val before = if (record.id == 0L) null else db.serviceRecordDao().getAllOnce().firstOrNull { it.id == record.id }
        db.serviceRecordDao().insert(record)
        if (before != null) recountFrom(before)
        val guide = ScooterCatalog.findById(db.scooterProfileDao().getProfileOnce()?.catalogId)?.maintenanceGuide.orEmpty()
        record.tasks.forEach { title ->
            val task = findTask(title)
            if (task == null) {
                guide.firstOrNull { it.title.equals(title, ignoreCase = true) }?.let { item ->
                    db.maintenanceDao().insert(
                        MaintenanceTask(
                            title = item.title,
                            category = item.category.name,
                            lastServiceDate = record.timestamp,
                            lastServiceKm = record.odometerKm,
                            intervalKm = item.intervalKm,
                            intervalDays = item.intervalDays,
                            notes = "${item.action}: ${item.details}"
                        )
                    )
                }
            } else if (record.odometerKm > task.lastServiceKm ||
                (record.odometerKm == task.lastServiceKm && record.timestamp > task.lastServiceDate)
            ) {
                db.maintenanceDao().update(task.copy(lastServiceKm = record.odometerKm, lastServiceDate = record.timestamp))
            }
        }
        raiseOdometer(record.odometerKm)
    }

    suspend fun deleteServiceRecord(id: Long) = db.withTransaction {
        val record = db.serviceRecordDao().getAllOnce().firstOrNull { it.id == id } ?: return@withTransaction
        db.serviceRecordDao().deleteById(id)
        recountFrom(record)
    }

    /** [old] changed or went away: reminders counted from it fall back to the latest visit left. */
    private suspend fun recountFrom(old: ServiceRecord) {
        val records = db.serviceRecordDao().getAllOnce()
        old.tasks.forEach { title ->
            val task = findTask(title) ?: return@forEach
            if (task.lastServiceKm != old.odometerKm || task.lastServiceDate != old.timestamp) return@forEach
            val latest = records.filter { r -> r.tasks.any { it.equals(title, ignoreCase = true) } }
                .maxWithOrNull(compareBy({ it.odometerKm }, { it.timestamp })) ?: return@forEach
            db.maintenanceDao().update(task.copy(lastServiceKm = latest.odometerKm, lastServiceDate = latest.timestamp))
        }
    }

    suspend fun saveDocument(document: VehicleDocument) { db.documentDao().insert(document) }

    suspend fun deleteDocument(id: Long) = db.documentDao().deleteById(id)

    suspend fun updateMonthlyBudget(target: Double?) {
        val existing = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile()
        db.scooterProfileDao().upsertProfile(existing.copy(monthlyBudget = target?.takeIf { it > 0.0 }))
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
        val updatedName = if (existing.name.isBlank() || existing.name == ScooterProfile.DEFAULT_NAME) {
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
        markTaskDone(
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

    suspend fun deleteMaintenanceTask(id: Long) = db.maintenanceDao().deleteById(id)

    suspend fun addOrUpdateInsurancePolicy(policy: InsurancePolicy) {
        if (policy.id == 0L) {
            db.insuranceDao().insert(policy)
        } else {
            db.insuranceDao().update(policy)
        }
    }

    suspend fun deleteInsurancePolicy(id: Long) = db.insuranceDao().deleteById(id)

    fun buildTextSummary(
        profile: ScooterProfile,
        fuelLogs: List<FuelLog>,
        expenses: List<Expense>,
        tasks: List<MaintenanceTask>,
        policies: List<InsurancePolicy>,
        services: List<ServiceRecord> = emptyList()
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
        val runningTotal = fuelLogs.sumOf { it.totalCost } + expenses.sumOf { it.amount } + policies.sumOf { it.premiumAmount } +
            services.sumOf { it.cost ?: 0.0 }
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

        sb.appendLine("SERVICE LOGBOOK (${services.size})")
        sb.appendLine("Date,Odometer(${profile.distanceUnit}),Work,Product,Shop,Cost(${profile.currencySymbol})")
        services.forEach { r ->
            val cells = listOf(r.displayTitle, r.product, r.shop).joinToString(",") { it.replace(',', ' ') }
            sb.appendLine("${dateFormat.format(Date(r.timestamp))},${r.odometerKm},$cells,${r.cost ?: ""}")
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

    /** Builds a complete point-in-time snapshot of all local tables plus any saved scooter photo. */
    suspend fun buildBackupSnapshot(): BackupSnapshot = BackupSnapshot(
        profile = db.scooterProfileDao().getProfileOnce() ?: ScooterProfile(),
        fuelLogs = db.fuelLogDao().getAllOnce(),
        expenses = db.expenseDao().getAllOnce(),
        maintenanceTasks = db.maintenanceDao().getAllOnce(),
        insurancePolicies = db.insuranceDao().getAllOnce(),
        serviceRecords = db.serviceRecordDao().getAllOnce(),
        documents = db.documentDao().getAllOnce(),
        odometerReadings = db.odometerDao().getAllOnce(),
        photoBase64 = photoStore?.let { store -> withContext(Dispatchers.IO) { store.toBase64() } }.orEmpty()
    )

    /** Exports the entire local database into a portable, versioned JSON backup string. */
    suspend fun exportJsonBackup(): String = BackupCodec.encode(buildBackupSnapshot())

    /**
     * Atomically replaces every table with [snapshot] (see [BackupCodec.decode]): either all of
     * it is in, or the garage is untouched.
     */
    suspend fun restore(snapshot: BackupSnapshot) {
        val photo = photoStore?.decode(snapshot.photoBase64)
        db.withTransaction {
            // A v1 file knows nothing about v2's theme, so keep the one in use.
            val theme = db.scooterProfileDao().getProfileOnce()?.themeMode
            val profile = if (snapshot.isFromV1 && theme != null) snapshot.profile.copy(themeMode = theme) else snapshot.profile
            db.scooterProfileDao().upsertProfile(profile.copy(id = 1))
            db.fuelLogDao().deleteAll()
            snapshot.fuelLogs.forEach { db.fuelLogDao().insert(it.copy(id = 0)) }
            db.expenseDao().deleteAll()
            snapshot.expenses.forEach { db.expenseDao().insert(it.copy(id = 0)) }
            db.maintenanceDao().deleteAll()
            snapshot.maintenanceTasks.forEach { db.maintenanceDao().insert(it.copy(id = 0)) }
            db.insuranceDao().deleteAll()
            snapshot.insurancePolicies.forEach { db.insuranceDao().insert(it.copy(id = 0)) }
            db.serviceRecordDao().deleteAll()
            snapshot.serviceRecords.forEach { db.serviceRecordDao().insert(it.copy(id = 0)) }
            db.documentDao().deleteAll()
            snapshot.documents.forEach { db.documentDao().insert(it.copy(id = 0)) }
            db.odometerDao().deleteAll()
            snapshot.odometerReadings.forEach { db.odometerDao().insert(it.copy(id = 0)) }
        }
        photoStore?.let { store -> withContext(Dispatchers.IO) { store.replace(photo) } }
    }
}
