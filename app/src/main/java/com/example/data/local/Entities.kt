package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scooter_profile")
data class ScooterProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = DEFAULT_NAME,
    val brand: String = "",
    val modelName: String = "",
    val catalogId: String? = null,
    val makeModel: String = DEFAULT_MAKE_MODEL,
    val year: Int = 2025,
    val purchaseDateMillis: Long? = null,
    val purchasePrice: Double? = null,
    val isUsed: Boolean = false,
    val odometerAtPurchaseKm: Double? = null,
    val plateNumber: String = "",
    val odometerKm: Double = 0.0,
    val tankCapacityLiters: Double = 6.0,
    // A fresh install starts in Morocco. Rows already saved keep their own country.
    val currencySymbol: String = "MAD",
    val currencyCode: String = "MAD",
    val countryCode: String = "MA",
    val countryName: String = "Morocco",
    val distanceUnit: String = "km",
    val volumeUnit: String = "L",
    val themeMode: String = "system",
    val cachedFuelPriceUsd: Double? = null,
    val cachedFuelPriceLocal: Double? = null,
    val cachedDieselPriceUsd: Double? = null,
    val cachedEvPriceUsd: Double? = null,
    val cachedFxRate: Double? = null,
    val cachedFuelDataDate: String? = null,
    val cachedFuelUpdatedAt: Long? = null,
    val cachedFuelSource: String? = null,
    // Paperwork and budget (from Scooter Companion v1)
    val vin: String = "",
    val engineNumber: String = "",
    val color: String = "",
    val dealer: String = "",
    val warrantyMonths: Int? = null,
    /** The same model's price new: a reference for used scooters, never counted as spending. */
    val newPrice: Double? = null,
    val firstRegistrationMillis: Long? = null,
    val previousOwners: Int? = null,
    /** Monthly spending target; null = none. */
    val monthlyBudget: Double? = null,
    val engineCc: Int? = null,
    /** "PETROL" / "ELECTRIC", "CARBURETOR" / "INJECTION", "AIR" / "LIQUID"; empty = unknown. */
    val powertrain: String = "",
    val fuelSystem: String = "",
    val cooling: String = "",
    val lastPreRideMillis: Long? = null
) {
    companion object {
        /** Stored until the owner names the scooter; screens show a translated name instead. */
        const val DEFAULT_NAME = "My Scooter"
        const val DEFAULT_MAKE_MODEL = "Urban Commuter"
    }
}

@Entity(tableName = "fuel_logs")
data class FuelLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val odometerKm: Double,
    val liters: Double,
    val totalCost: Double,
    val pricePerLiter: Double,
    val isFullTank: Boolean = true,
    val station: String = "",
    val notes: String = ""
)

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val title: String,
    val category: String,
    val amount: Double,
    val odometerKm: Double? = null,
    val notes: String = "",
    /** Optional amount of something: kWh charged, items bought. */
    val quantity: Double? = null
)

@Entity(tableName = "maintenance_tasks")
data class MaintenanceTask(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,
    val lastServiceDate: Long,
    val lastServiceKm: Double,
    val intervalKm: Double? = null,
    val intervalDays: Int? = null,
    val estimatedCost: Double? = null,
    val notes: String = ""
)

@Entity(tableName = "insurance_policies")
data class InsurancePolicy(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val provider: String,
    val policyNumber: String = "",
    val coverageType: String = "Third-Party",
    val startDate: Long,
    val expiryDate: Long,
    val premiumAmount: Double,
    val reminderDaysBefore: Int = 30,
    val notes: String = ""
)

/**
 * One visit to the garage (or one DIY job): the service logbook. [MaintenanceTask] only knows
 * the *last* time a job was done; this table keeps every time, with what it cost.
 */
@Entity(tableName = "service_records")
data class ServiceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val odometerKm: Double,
    /** Free title ("New tyres"); empty when [taskTitles] says it all. */
    val title: String = "",
    /** Titles of the jobs done, one per line; they match [MaintenanceTask.title]. */
    val taskTitles: String = "",
    /** What was paid in total; null = not recorded. Counts as spending. */
    val cost: Double? = null,
    val partsCost: Double? = null,
    val laborCost: Double? = null,
    val shop: String = "",
    val product: String = "",
    val notes: String = "",
    /** Mileage of the scheduled service this visit was for (300, 1000, 2000…), if any. */
    val milestoneKm: Int? = null,
    /** True when the dealer stamped the service passport. */
    val stamped: Boolean = false
) {
    val tasks: List<String> get() = taskTitles.split('\n').filter { it.isNotBlank() }
    val displayTitle: String
        get() = title.ifBlank { tasks.joinToString(" + ") }.ifBlank { product }

    companion object {
        fun joinTasks(titles: Collection<String>): String =
            titles.map { it.replace('\n', ' ').trim() }.filter { it.isNotEmpty() }.distinct().joinToString("\n")
    }
}

/** Carte grise, licence, warranty… anything the rider must carry or renew. */
@Entity(tableName = "vehicle_documents")
data class VehicleDocument(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val title: String,
    val number: String = "",
    val expiryMillis: Long? = null,
    val notes: String = ""
)

/** Kinds of document, with how many days before expiry the reminder starts. */
enum class DocumentType(val key: String, val remindDays: Int) {
    REGISTRATION("registration", 30),
    LICENCE("licence", 60),
    INSURANCE("insurance", 15),
    WARRANTY("warranty", 30),
    ID("id", 60),
    OTHER("other", 15);

    companion object {
        fun fromKey(key: String): DocumentType =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: OTHER
    }
}

@Entity(tableName = "odometer_readings")
data class OdometerReading(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val odometerKm: Double
)

enum class ExpenseCategory(val label: String) {
    REPAIR("Repair"),
    PARTS("Parts"),
    GEAR("Gear"),
    ACCESSORY("Accessories"),
    TIRES("Tires"),
    PARKING("Parking"),
    WASH("Wash"),
    TAXES("Taxes"),
    FINE("Fines"),
    CHARGING("Charging"),
    OTHER("Other");

    companion object {
        fun fromName(value: String): ExpenseCategory =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: OTHER
    }
}

enum class MaintenanceCategory(val label: String, val defaultIntervalKm: Double, val defaultIntervalDays: Int) {
    OIL_CHANGE("Oil Change", 2000.0, 180),
    BRAKES("Brake Pads", 5000.0, 365),
    TIRES("Tire Check", 4000.0, 180),
    BELT("Drive Belt", 10000.0, 730),
    SPARK_PLUG("Spark Plug", 6000.0, 365),
    FILTER("Air Filter", 4000.0, 365),
    BATTERY("Battery", 12000.0, 365),
    GENERAL("Inspection", 3000.0, 180);

    companion object {
        fun fromName(value: String): MaintenanceCategory =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: GENERAL
    }
}
