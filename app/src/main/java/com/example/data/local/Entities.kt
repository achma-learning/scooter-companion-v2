package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scooter_profile")
data class ScooterProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "My Scooter",
    val brand: String = "",
    val modelName: String = "",
    val catalogId: String? = null,
    val makeModel: String = "Urban Commuter",
    val year: Int = 2025,
    val purchaseDateMillis: Long? = null,
    val purchasePrice: Double? = null,
    val isUsed: Boolean = false,
    val odometerAtPurchaseKm: Double? = null,
    val plateNumber: String = "",
    val odometerKm: Double = 0.0,
    val tankCapacityLiters: Double = 6.0,
    val currencySymbol: String = "$",
    val currencyCode: String = "USD",
    val countryCode: String = "US",
    val countryName: String = "United States",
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
    val cachedFuelSource: String? = null
)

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
    val notes: String = ""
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

enum class ExpenseCategory(val label: String) {
    REPAIR("Repair"),
    PARTS("Parts"),
    GEAR("Gear"),
    TIRES("Tires"),
    PARKING("Parking"),
    WASH("Wash"),
    TAXES("Taxes"),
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
