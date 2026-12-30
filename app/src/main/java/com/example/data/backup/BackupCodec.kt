package com.example.data.backup

import com.example.data.local.Expense
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.ScooterProfile
import org.json.JSONArray
import org.json.JSONObject

/** Complete offline snapshot of all Room tables in Scooter Companion v2. */
data class BackupSnapshot(
    val profile: ScooterProfile,
    val fuelLogs: List<FuelLog>,
    val expenses: List<Expense>,
    val maintenanceTasks: List<MaintenanceTask>,
    val insurancePolicies: List<InsurancePolicy>,
    val exportedAt: Long = System.currentTimeMillis()
)

/**
 * Pure JSON codec using Android's built-in org.json (zero extra Gradle dependencies).
 * Produces a portable, versioned `.json` backup file that can be restored on any phone.
 */
object BackupCodec {
    const val FORMAT = "scooter-companion-v2"
    const val SCHEMA_VERSION = 1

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
        return root.toString(2)
    }

    fun decode(rawJson: String): BackupSnapshot {
        val trimmed = rawJson.trim()
        require(trimmed.startsWith("{")) { "Backup file is not a valid JSON object" }
        val root = JSONObject(trimmed)
        val format = root.optString("format", "")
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

        return BackupSnapshot(
            profile = profile,
            fuelLogs = fuelLogs,
            expenses = expenses,
            maintenanceTasks = tasks,
            insurancePolicies = policies,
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
    }

    private fun decodeProfile(o: JSONObject) = ScooterProfile(
        id = 1,
        name = o.optString("name", "My Scooter"),
        brand = o.optString("brand", ""),
        modelName = o.optString("modelName", ""),
        catalogId = o.optNullableString("catalogId"),
        makeModel = o.optString("makeModel", "Urban Commuter"),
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
        themeMode = o.optString("themeMode", "system")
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
    }

    private fun decodeExpense(o: JSONObject) = Expense(
        id = 0,
        timestamp = o.getLong("timestamp"),
        title = o.getString("title"),
        category = o.optString("category", "OTHER"),
        amount = o.getDouble("amount"),
        odometerKm = o.optNullableDouble("odometerKm"),
        notes = o.optString("notes", "")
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

    private fun JSONObject.optNullableString(key: String): String? =
        if (isNull(key) || !has(key)) null else optString(key).takeIf { it.isNotEmpty() }

    private fun JSONObject.optNullableLong(key: String): Long? =
        if (isNull(key) || !has(key)) null else optLong(key)

    private fun JSONObject.optNullableInt(key: String): Int? =
        if (isNull(key) || !has(key)) null else optInt(key)

    private fun JSONObject.optNullableDouble(key: String): Double? =
        if (isNull(key) || !has(key)) null else optDouble(key).takeIf { !it.isNaN() }
}
