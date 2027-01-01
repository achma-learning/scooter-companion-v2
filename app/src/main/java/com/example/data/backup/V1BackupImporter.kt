package com.example.data.backup

import com.example.data.catalog.ScooterCatalog
import com.example.data.catalog.ScooterSpec
import com.example.data.fuel.CountryCatalog
import com.example.data.local.Expense
import com.example.data.local.ExpenseCategory
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.OdometerReading
import com.example.data.local.ScooterProfile
import com.example.data.local.ServiceRecord
import com.example.data.local.VehicleDocument
import com.example.domain.CalendarDays
import com.example.domain.InsuranceTimeline
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Reads the save files of Scooter Companion v1 ("scooter-companion", version 2) and of its
 * ancestor Agility Companion ("agility-companion", version 1). v1 files are documented in the
 * v1 repository (data/backup/Backup.kt) and every field but the dates has a default, so a
 * missing one is never an error. Dates are ISO days; rows without a readable date are counted in
 * [BackupSnapshot.skippedRows] instead of being dropped silently.
 */
internal object V1BackupImporter {
    const val FORMAT = "scooter-companion"
    const val LEGACY_FORMAT = "agility-companion"
    private const val MAX_VERSION = 2

    /** v1 reminded below 20 days of cover. */
    private const val V1_INSURANCE_REMINDER_DAYS = 20

    fun handles(format: String): Boolean = format == FORMAT || format == LEGACY_FORMAT

    fun decode(root: JSONObject): BackupSnapshot {
        val version = root.optInt("version", 1)
        require(version in 1..MAX_VERSION) { "Unsupported v1 save file version: $version" }
        val bike = root.optJSONObject("bike") ?: JSONObject()
        val legacy = root.optString("format") == LEGACY_FORMAT && bike.text("brand").isBlank()
        val brand = if (legacy) "Kymco" else bike.text("brand")
        val model = if (legacy) "Agility 50 4T" else bike.text("model")
        val spec = matchCatalog(brand, model)
        var skipped = 0

        fun <T> rows(key: String, dateKey: String, map: (JSONObject, Long) -> T): List<T> =
            root.optJSONArray(key).objects().mapNotNull { row ->
                val day = CalendarDays.fromIso(row.text(dateKey))
                if (day == null) { skipped++; null } else map(row, day)
            }

        val odometer = rows("odometer", "date") { o, day -> OdometerReading(timestamp = day, odometerKm = o.number("km") ?: 0.0) }

        val fuel = rows("fuel", "date") { o, day ->
            val liters = o.number("liters") ?: 0.0
            val cost = o.number("cost") ?: 0.0
            FuelLog(
                timestamp = day,
                odometerKm = o.number("km") ?: 0.0,
                liters = liters,
                totalCost = cost,
                pricePerLiter = if (liters > 0.0) cost / liters else 0.0,
                isFullTank = o.optBoolean("full", true)
            )
        }

        val visits = rows("services", "date") { o, day -> Visit(o, day) }
        val services = visits.map { it.toRecord(spec) }

        val insurance = rows("insurance", "start") { o, start ->
            InsurancePolicy(
                provider = o.text("insurer").ifBlank { "Assurance" },
                policyNumber = o.text("policyNumber"),
                coverageType = "RC",
                startDate = start,
                expiryDate = InsuranceTimeline.lastCoveredDay(start, o.optInt("months", 12).coerceAtLeast(1)),
                premiumAmount = o.number("totalPaid") ?: 0.0,
                reminderDaysBefore = V1_INSURANCE_REMINDER_DAYS,
                notes = o.text("notes")
            )
        }

        val expenses = rows("expenses", "date") { o, day ->
            Expense(
                timestamp = day,
                title = o.text("title"),
                category = expenseCategory(o.text("category")).name,
                amount = o.number("amount") ?: 0.0,
                odometerKm = o.number("km"),
                notes = o.text("notes"),
                quantity = o.number("quantity")
            )
        }

        val documents = root.optJSONArray("documents").objects().map { o ->
            VehicleDocument(
                type = o.text("type").ifBlank { "other" },
                title = o.text("title"),
                number = o.text("number"),
                expiryMillis = CalendarDays.fromIso(o.text("expiry")),
                notes = o.text("notes")
            )
        }

        val purchaseKm = bike.number("purchaseKm") ?: 0.0
        val purchaseDate = CalendarDays.fromIso(bike.text("purchaseDate"))
        val firstRegistration = CalendarDays.fromIso(bike.text("firstRegistration"))
        // v1's rule: the odometer is the highest mileage seen anywhere.
        val odometerKm = (listOf(purchaseKm) + odometer.map { it.odometerKm } + fuel.map { it.odometerKm } + services.map { it.odometerKm }).max()
        val fullName = listOf(brand, model).filter { it.isNotBlank() }.joinToString(" ")
        val country = CountryCatalog.countryByCode(bike.text("region").ifBlank { "MA" })
        val currency = CountryCatalog.currencyByCode(country.defaultCurrencyCode)
        val defaults = ScooterProfile()

        val profile = ScooterProfile(
            name = bike.text("nickname").ifBlank { fullName }.ifBlank { defaults.name },
            brand = spec?.brand?.displayName ?: brand,
            modelName = spec?.model ?: model,
            catalogId = spec?.id,
            makeModel = fullName.ifBlank { defaults.makeModel },
            year = bike.number("modelYear")?.toInt() ?: yearOf(firstRegistration ?: purchaseDate) ?: defaults.year,
            purchaseDateMillis = purchaseDate,
            purchasePrice = bike.number("purchasePrice"),
            isUsed = bike.optBoolean("boughtUsed", false),
            odometerAtPurchaseKm = purchaseKm,
            plateNumber = bike.text("plate"),
            odometerKm = odometerKm,
            tankCapacityLiters = spec?.tankCapacityLiters ?: defaults.tankCapacityLiters,
            currencySymbol = currency.symbol,
            currencyCode = currency.code,
            countryCode = country.code,
            countryName = country.name,
            vin = bike.text("vin"),
            engineNumber = bike.text("engineNo"),
            color = bike.text("color"),
            dealer = bike.text("dealer"),
            warrantyMonths = bike.number("warrantyMonths")?.toInt()?.takeIf { it > 0 },
            newPrice = bike.number("newPrice"),
            firstRegistrationMillis = firstRegistration,
            previousOwners = bike.number("previousOwners")?.toInt(),
            monthlyBudget = bike.number("monthlyBudget")?.takeIf { it > 0.0 },
            engineCc = bike.number("engineCc")?.toInt()?.takeIf { it > 0 } ?: spec?.engineCc,
            powertrain = bike.text("powertrain"),
            fuelSystem = bike.text("fuelSystem"),
            cooling = bike.text("cooling"),
            lastPreRideMillis = CalendarDays.fromIso(root.optJSONObject("preRide")?.text("last"))
        )

        return BackupSnapshot(
            profile = profile,
            fuelLogs = fuel,
            expenses = expenses,
            maintenanceTasks = maintenanceTasks(visits, root.optJSONArray("intervals").objects(), spec, profile),
            insurancePolicies = insurance,
            serviceRecords = services,
            documents = documents,
            odometerReadings = odometer,
            photoBase64 = bike.text("photoJpeg"),
            exportedAt = CalendarDays.fromIso(root.text("exportedAt")) ?: System.currentTimeMillis(),
            isFromV1 = true,
            skippedRows = skipped
        )
    }

    private class Visit(row: JSONObject, val day: Long) {
        val km: Double = row.number("km") ?: 0.0
        val taskIds: List<String> = (row.optJSONArray("tasks") ?: JSONArray()).let { a -> (0 until a.length()).map { a.optString(it) } }.filter { it.isNotBlank() }
        private val milestone: Int? = row.number("milestone")?.toInt()
        private val source = row

        fun toRecord(spec: ScooterSpec?) = ServiceRecord(
            timestamp = day,
            odometerKm = km,
            title = source.text("title"),
            taskTitles = ServiceRecord.joinTasks(
                taskIds.map { titleOf(V1TaskCatalog.find(it), spec) } +
                    listOfNotNull("Break-in Service".takeIf { milestone != null && milestone <= 500 })
            ),
            cost = source.number("cost"),
            partsCost = source.number("partsCost"),
            laborCost = source.number("laborCost"),
            shop = source.text("shop"),
            product = source.text("product"),
            notes = source.text("notes"),
            milestoneKm = milestone,
            stamped = source.optBoolean("stamped", false)
        )
    }

    /**
     * One reminder per job that was ever done, counted from the last time, plus the jobs the
     * owner set an interval for. The owner's interval beats the guide's, which beats v1's default.
     * Jobs never logged get no reminder here: v2's guide already lists them as not done.
     */
    private fun maintenanceTasks(
        visits: List<Visit>,
        intervals: List<JSONObject>,
        spec: ScooterSpec?,
        profile: ScooterProfile
    ): List<MaintenanceTask> {
        val own = intervals.associateBy { it.text("task") }.filterKeys { it.isNotBlank() }
        val isAgility = spec?.id == "kymco_agility_50"
        return (visits.flatMap { it.taskIds } + own.keys).distinct()
            .groupBy { titleOf(V1TaskCatalog.find(it), spec) }
            .mapNotNull { (title, ids) ->
                val last = visits.filter { v -> v.taskIds.any { it in ids } }.maxWithOrNull(compareBy({ it.km }, { it.day }))
                val task = V1TaskCatalog.find(ids.first())
                val guide = V1TaskCatalog.guideItem(task, spec)
                val override = ids.firstNotNullOfOrNull { own[it] }
                val km = when {
                    override != null -> override.number("km")
                    guide != null -> guide.intervalKm
                    isAgility -> task.agilityKm?.toDouble()
                    else -> task.km?.toDouble()
                }
                val days = when {
                    override != null -> override.number("months")?.let { monthsToDays(it.toInt()) }
                    guide != null -> guide.intervalDays
                    else -> (if (isAgility) task.agilityMonths else task.months)?.let(::monthsToDays)
                }
                if (km == null && days == null) return@mapNotNull null
                MaintenanceTask(
                    title = title,
                    category = (guide?.category ?: task.category).name,
                    lastServiceDate = last?.day ?: profile.firstRegistrationMillis ?: profile.purchaseDateMillis ?: System.currentTimeMillis(),
                    lastServiceKm = last?.km ?: 0.0,
                    intervalKm = km,
                    intervalDays = days,
                    notes = guide?.let { "${it.action}: ${it.details}" }.orEmpty()
                )
            }
    }

    private fun titleOf(task: V1Task, spec: ScooterSpec?): String = V1TaskCatalog.guideItem(task, spec)?.title ?: task.title

    private fun monthsToDays(months: Int): Int = (months * 365.0 / 12).roundToInt()

    private fun expenseCategory(v1: String): ExpenseCategory = when (v1) {
        "PAPERS" -> ExpenseCategory.TAXES
        else -> ExpenseCategory.fromName(v1)
    }

    /** "PCX125" is "PCX 125"; "Agility 50 4T" is "Agility 50 4T (12")". Never guesses between two. */
    fun matchCatalog(brand: String, model: String): ScooterSpec? {
        val wanted = key(model)
        if (wanted.isEmpty()) return null
        val candidates = ScooterCatalog.allModels.filter { it.brand.displayName.equals(brand.trim(), ignoreCase = true) }
        candidates.filter { key(it.model) == wanted }.singleOrNull()?.let { return it }
        return candidates.filter { spec ->
            val name = key(spec.model)
            (name.startsWith(wanted) || wanted.startsWith(name)) && digits(spec.model) == digits(model)
        }.singleOrNull()
    }

    private fun key(model: String): String =
        model.substringBefore('(').substringBefore(" / ").lowercase(Locale.ROOT).filter { it.isLetterOrDigit() }

    private fun digits(model: String): List<String> =
        Regex("\\d+").findAll(model.substringBefore('(').substringBefore(" / ")).map { it.value }.filter { it.length >= 2 }.toList()

    private fun yearOf(millis: Long?): Int? =
        millis?.let { Calendar.getInstance().apply { timeInMillis = it }.get(Calendar.YEAR) }

    private fun JSONArray?.objects(): List<JSONObject> =
        if (this == null) emptyList() else (0 until length()).mapNotNull { optJSONObject(it) }

    private fun JSONObject.text(key: String): String = if (isNull(key)) "" else optString(key, "").trim()

    private fun JSONObject.number(key: String): Double? = if (isNull(key)) null else optDouble(key).takeIf { !it.isNaN() }
}
