package com.example.data.backup

import com.example.data.local.Expense
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.OdometerReading
import com.example.data.local.ScooterProfile
import com.example.data.local.ServiceRecord
import com.example.data.local.VehicleDocument
import org.json.JSONArray
import org.json.JSONObject

/** Complete offline snapshot of all Room tables in Scooter Companion v2. */
data class BackupSnapshot(
    val profile: ScooterProfile,
    val fuelLogs: List<FuelLog>,
    val expenses: List<Expense>,
    val maintenanceTasks: List<MaintenanceTask>,
    val insurancePolicies: List<InsurancePolicy>,
    val serviceRecords: List<ServiceRecord> = emptyList(),
    val documents: List<VehicleDocument> = emptyList(),
    val odometerReadings: List<OdometerReading> = emptyList(),
    /** The owner's scooter photo as base64 JPEG; empty = none. */
    val photoBase64: String = "",
    val exportedAt: Long = System.currentTimeMillis(),
    /** True when this came from a Scooter Companion v1 / Agility Companion save file. */
    val isFromV1: Boolean = false,
    /** Rows of the file that had no readable date and could not be imported. */
    val skippedRows: Int = 0
) {
    val recordCount: Int
        get() = fuelLogs.size + expenses.size + insurancePolicies.size + serviceRecords.size + documents.size
}

/**
 * Pure JSON codec using Android's built-in org.json (zero extra Gradle dependencies).
 * Produces a portable, versioned `.json` backup file that can be restored on any phone.
 *
 * Reads its own version 1 (before the service logbook) and 2, and hands Scooter Companion v1
 * save files to [V1BackupImporter].
 */
object BackupCodec {
    const val FORMAT = "scooter-companion-v2"
    const val SCHEMA_VERSION = 2

    fun encode(snapshot: BackupSnapshot): String {
        val root = JSONObject()
        root.put("format", FORMAT)
        root.put("version", SCHEMA_VERSION)
        root.put("exportedAt", snapshot.exportedAt)
        root.put("profile", encodeProfile(snapshot.profile))
        root.put("fuelLogs", JSONArray().apply { snapshot.fuelLogs.forEach { put(encodeFuel(it)) } })
        root.put("expenses", JSONArray().apply { snapshot.expenses.forEach { put(encodeExpense(it)) } })
        root.put("maintenanceTasks", JSONArray().apply { snapshot.maintenanceTasks.forEach { put(encodeTask(it)) } })
        root.put("insurancePolicies", JSONArray().apply { snapshot.insurancePolicies.forEach { put(encodePolicy(it)) } })
        root.put("serviceRecords", JSONArray().apply { snapshot.serviceRecords.forEach { put(encodeService(it)) } })
        root.put("documents", JSONArray().apply { snapshot.documents.forEach { put(encodeDocument(it)) } })
        root.put("odometerReadings", JSONArray().apply {
            snapshot.odometerReadings.forEach {
                put(JSONObject().put("timestamp", it.timestamp).put("odometerKm", it.odometerKm))
            }
        })
        if (snapshot.photoBase64.isNotEmpty()) root.put("photoJpeg", snapshot.photoBase64)
        return root.toString(2)
    }

    fun decode(rawJson: String): BackupSnapshot {
        val trimmed = rawJson.trim()
        require(trimmed.startsWith("{")) { "Backup file is not a valid JSON object" }
        val root = JSONObject(trimmed)
        val format = root.optString("format", "")
        if (V1BackupImporter.handles(format)) return V1BackupImporter.decode(root)
        require(format == FORMAT) { "Unsupported backup format: '$format'" }
        val version = root.optInt("version", 0)
        require(version in 1..SCHEMA_VERSION) { "Unsupported backup version: $version" }

        val profileObj = root.optJSONObject("profile")
            ?: throw IllegalArgumentException("Missing 'profile' section in backup")
        val profile = decodeProfile(profileObj)

        val fuelLogs = buildList {
            val arr = root.optJSONArray("fuelLogs") ?: JSONArray()
            for (i in 0 until arr.length()) add(decodeFuel(arr.getJSONObject(i)))
        }
        val expenses = buildList {
            val arr = root.optJSONArray("expenses") ?: JSONArray()
            for (i in 0 until arr.length()) add(decodeExpense(arr.getJSONObject(i)))
        }
        val tasks = buildList {
            val arr = root.optJSONArray("maintenanceTasks") ?: JSONArray()
            for (i in 0 until arr.length()) add(decodeTask(arr.getJSONObject(i)))
        }
        val policies = buildList {
            val arr = root.optJSONArray("insurancePolicies") ?: JSONArray()
            for (i in 0 until arr.length()) add(decodePolicy(arr.getJSONObject(i)))
        }
        val services = buildList {
            val arr = root.optJSONArray("serviceRecords") ?: JSONArray()
            for (i in 0 until arr.length()) add(decodeService(arr.getJSONObject(i)))
        }
        val documents = buildList {
            val arr = root.optJSONArray("documents") ?: JSONArray()
            for (i in 0 until arr.length()) add(decodeDocument(arr.getJSONObject(i)))
        }
        val readings = buildList {
            val arr = root.optJSONArray("odometerReadings") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                add(OdometerReading(timestamp = o.getLong("timestamp"), odometerKm = o.getDouble("odometerKm")))
            }
        }

        return BackupSnapshot(
            profile = profile,
            fuelLogs = fuelLogs,
            expenses = expenses,
            maintenanceTasks = tasks,
            insurancePolicies = policies,
            serviceRecords = services,
            documents = documents,
            odometerReadings = readings,
            photoBase64 = root.optString("photoJpeg", ""),
            exportedAt = root.optLong("exportedAt", System.currentTimeMillis())
        )
    }

    private fun encodeProfile(p: ScooterProfile) = JSONObject().apply {
        put("name", p.name)
        put("brand", p.brand)
        put("modelName", p.modelName)
        putOpt("catalogId", p.catalogId)
        put("makeModel", p.makeModel)
        put("year", p.year)
        putOpt("purchaseDateMillis", p.purchaseDateMillis)
        putOpt("purchasePrice", p.purchasePrice)
        put("isUsed", p.isUsed)
        putOpt("odometerAtPurchaseKm", p.odometerAtPurchaseKm)
        put("plateNumber", p.plateNumber)
        put("odometerKm", p.odometerKm)
        put("tankCapacityLiters", p.tankCapacityLiters)
        put("currencySymbol", p.currencySymbol)
        put("currencyCode", p.currencyCode)
        put("countryCode", p.countryCode)
        put("countryName", p.countryName)
        put("distanceUnit", p.distanceUnit)
        put("volumeUnit", p.volumeUnit)
        put("themeMode", p.themeMode)
        put("vin", p.vin)
        put("engineNumber", p.engineNumber)
        put("color", p.color)
        put("dealer", p.dealer)
        putOpt("warrantyMonths", p.warrantyMonths)
        putOpt("newPrice", p.newPrice)
        putOpt("firstRegistrationMillis", p.firstRegistrationMillis)
        putOpt("previousOwners", p.previousOwners)
        putOpt("monthlyBudget", p.monthlyBudget)
        putOpt("engineCc", p.engineCc)
        put("powertrain", p.powertrain)
        put("fuelSystem", p.fuelSystem)
        put("cooling", p.cooling)
        putOpt("lastPreRideMillis", p.lastPreRideMillis)
    }

    private fun decodeProfile(o: JSONObject) = ScooterProfile(
        id = 1,
        name = o.optString("name", ScooterProfile.DEFAULT_NAME),
        brand = o.optString("brand", ""),
        modelName = o.optString("modelName", ""),
        catalogId = o.optNullableString("catalogId"),
        makeModel = o.optString("makeModel", ScooterProfile.DEFAULT_MAKE_MODEL),
        year = o.optInt("year", 2025),
        purchaseDateMillis = o.optNullableLong("purchaseDateMillis"),
        purchasePrice = o.optNullableDouble("purchasePrice"),
        isUsed = o.optBoolean("isUsed", false),
        odometerAtPurchaseKm = o.optNullableDouble("odometerAtPurchaseKm"),
        plateNumber = o.optString("plateNumber", ""),
        odometerKm = o.optDouble("odometerKm", 0.0),
        tankCapacityLiters = o.optDouble("tankCapacityLiters", 6.0),
        currencySymbol = o.optString("currencySymbol", "$"),
        currencyCode = o.optString("currencyCode", "USD"),
        countryCode = o.optString("countryCode", "US"),
        countryName = o.optString("countryName", "United States"),
        distanceUnit = o.optString("distanceUnit", "km"),
        volumeUnit = o.optString("volumeUnit", "L"),
        themeMode = o.optString("themeMode", "system"),
        vin = o.optString("vin", ""),
        engineNumber = o.optString("engineNumber", ""),
        color = o.optString("color", ""),
        dealer = o.optString("dealer", ""),
        warrantyMonths = o.optNullableInt("warrantyMonths"),
        newPrice = o.optNullableDouble("newPrice"),
        firstRegistrationMillis = o.optNullableLong("firstRegistrationMillis"),
        previousOwners = o.optNullableInt("previousOwners"),
        monthlyBudget = o.optNullableDouble("monthlyBudget"),
        engineCc = o.optNullableInt("engineCc"),
        powertrain = o.optString("powertrain", ""),
        fuelSystem = o.optString("fuelSystem", ""),
        cooling = o.optString("cooling", ""),
        lastPreRideMillis = o.optNullableLong("lastPreRideMillis")
    )

    private fun encodeFuel(f: FuelLog) = JSONObject().apply {
        put("timestamp", f.timestamp)
        put("odometerKm", f.odometerKm)
        put("liters", f.liters)
        put("totalCost", f.totalCost)
        put("pricePerLiter", f.pricePerLiter)
        put("isFullTank", f.isFullTank)
        put("station", f.station)
        put("notes", f.notes)
    }

    private fun decodeFuel(o: JSONObject) = FuelLog(
        id = 0,
        timestamp = o.getLong("timestamp"),
        odometerKm = o.getDouble("odometerKm"),
        liters = o.getDouble("liters"),
        totalCost = o.getDouble("totalCost"),
        pricePerLiter = o.getDouble("pricePerLiter"),
        isFullTank = o.optBoolean("isFullTank", true),
        station = o.optString("station", ""),
        notes = o.optString("notes", "")
    )

    private fun encodeExpense(e: Expense) = JSONObject().apply {
        put("timestamp", e.timestamp)
        put("title", e.title)
        put("category", e.category)
        put("amount", e.amount)
        putOpt("odometerKm", e.odometerKm)
        put("notes", e.notes)
        putOpt("quantity", e.quantity)
    }

    private fun decodeExpense(o: JSONObject) = Expense(
        id = 0,
        timestamp = o.getLong("timestamp"),
        title = o.getString("title"),
        category = o.optString("category", "OTHER"),
        amount = o.getDouble("amount"),
        odometerKm = o.optNullableDouble("odometerKm"),
        notes = o.optString("notes", ""),
        quantity = o.optNullableDouble("quantity")
    )

    private fun encodeTask(t: MaintenanceTask) = JSONObject().apply {
        put("title", t.title)
        put("category", t.category)
        put("lastServiceDate", t.lastServiceDate)
        put("lastServiceKm", t.lastServiceKm)
        putOpt("intervalKm", t.intervalKm)
        putOpt("intervalDays", t.intervalDays)
        putOpt("estimatedCost", t.estimatedCost)
        put("notes", t.notes)
    }

    private fun decodeTask(o: JSONObject) = MaintenanceTask(
        id = 0,
        title = o.getString("title"),
        category = o.optString("category", "GENERAL"),
        lastServiceDate = o.getLong("lastServiceDate"),
        lastServiceKm = o.getDouble("lastServiceKm"),
        intervalKm = o.optNullableDouble("intervalKm"),
        intervalDays = o.optNullableInt("intervalDays"),
        estimatedCost = o.optNullableDouble("estimatedCost"),
        notes = o.optString("notes", "")
    )

    private fun encodePolicy(p: InsurancePolicy) = JSONObject().apply {
        put("provider", p.provider)
        put("policyNumber", p.policyNumber)
        put("coverageType", p.coverageType)
        put("startDate", p.startDate)
        put("expiryDate", p.expiryDate)
        put("premiumAmount", p.premiumAmount)
        put("reminderDaysBefore", p.reminderDaysBefore)
        put("notes", p.notes)
    }

    private fun decodePolicy(o: JSONObject) = InsurancePolicy(
        id = 0,
        provider = o.getString("provider"),
        policyNumber = o.optString("policyNumber", ""),
        coverageType = o.optString("coverageType", "Third-Party"),
        startDate = o.getLong("startDate"),
        expiryDate = o.getLong("expiryDate"),
        premiumAmount = o.getDouble("premiumAmount"),
        reminderDaysBefore = o.optInt("reminderDaysBefore", 30),
        notes = o.optString("notes", "")
    )

    private fun encodeService(r: ServiceRecord) = JSONObject().apply {
        put("timestamp", r.timestamp)
        put("odometerKm", r.odometerKm)
        put("title", r.title)
        put("tasks", JSONArray(r.tasks))
        putOpt("cost", r.cost)
        putOpt("partsCost", r.partsCost)
        putOpt("laborCost", r.laborCost)
        put("shop", r.shop)
        put("product", r.product)
        put("notes", r.notes)
        putOpt("milestoneKm", r.milestoneKm)
        put("stamped", r.stamped)
    }

    private fun decodeService(o: JSONObject) = ServiceRecord(
        id = 0,
        timestamp = o.getLong("timestamp"),
        odometerKm = o.getDouble("odometerKm"),
        title = o.optString("title", ""),
        taskTitles = ServiceRecord.joinTasks(
            (o.optJSONArray("tasks") ?: JSONArray()).let { a -> (0 until a.length()).map { a.getString(it) } }
        ),
        cost = o.optNullableDouble("cost"),
        partsCost = o.optNullableDouble("partsCost"),
        laborCost = o.optNullableDouble("laborCost"),
        shop = o.optString("shop", ""),
        product = o.optString("product", ""),
        notes = o.optString("notes", ""),
        milestoneKm = o.optNullableInt("milestoneKm"),
        stamped = o.optBoolean("stamped", false)
    )

    private fun encodeDocument(d: VehicleDocument) = JSONObject().apply {
        put("type", d.type)
        put("title", d.title)
        put("number", d.number)
        putOpt("expiryMillis", d.expiryMillis)
        put("notes", d.notes)
    }

    private fun decodeDocument(o: JSONObject) = VehicleDocument(
        id = 0,
        type = o.optString("type", "other"),
        title = o.optString("title", ""),
        number = o.optString("number", ""),
        expiryMillis = o.optNullableLong("expiryMillis"),
        notes = o.optString("notes", "")
    )

    private fun JSONObject.optNullableString(key: String): String? =
        if (isNull(key) || !has(key)) null else optString(key).takeIf { it.isNotEmpty() }

    private fun JSONObject.optNullableLong(key: String): Long? =
        if (isNull(key) || !has(key)) null else optLong(key)

    private fun JSONObject.optNullableInt(key: String): Int? =
        if (isNull(key) || !has(key)) null else optInt(key)

    private fun JSONObject.optNullableDouble(key: String): Double? =
        if (isNull(key) || !has(key)) null else optDouble(key).takeIf { !it.isNaN() }
}
