package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ScooterProfile::class,
        FuelLog::class,
        Expense::class,
        MaintenanceTask::class,
        InsurancePolicy::class,
        ServiceRecord::class,
        VehicleDocument::class,
        OdometerReading::class
    ],
    version = 7,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scooterProfileDao(): ScooterProfileDao
    abstract fun fuelLogDao(): FuelLogDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun insuranceDao(): InsuranceDao
    abstract fun serviceRecordDao(): ServiceRecordDao
    abstract fun documentDao(): DocumentDao
    abstract fun odometerDao(): OdometerDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN currencyCode TEXT NOT NULL DEFAULT 'USD'")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN countryCode TEXT NOT NULL DEFAULT 'US'")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN countryName TEXT NOT NULL DEFAULT 'United States'")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN cachedFuelPriceUsd REAL")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN cachedFuelPriceLocal REAL")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN cachedFuelUpdatedAt INTEGER")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN cachedFuelSource TEXT")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN cachedDieselPriceUsd REAL")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN cachedEvPriceUsd REAL")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN cachedFxRate REAL")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN cachedFuelDataDate TEXT")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN brand TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN modelName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN catalogId TEXT")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN purchaseDateMillis INTEGER")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN purchasePrice REAL")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN isUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE scooter_profile ADD COLUMN odometerAtPurchaseKm REAL")
            }
        }

        /** Everything Scooter Companion v1 tracked that v2 had no place for. Only adds. */
        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                listOf("vin", "engineNumber", "color", "dealer", "powertrain", "fuelSystem", "cooling").forEach {
                    db.execSQL("ALTER TABLE scooter_profile ADD COLUMN $it TEXT NOT NULL DEFAULT ''")
                }
                listOf("warrantyMonths", "firstRegistrationMillis", "previousOwners", "engineCc", "lastPreRideMillis").forEach {
                    db.execSQL("ALTER TABLE scooter_profile ADD COLUMN $it INTEGER")
                }
                listOf("newPrice", "monthlyBudget").forEach {
                    db.execSQL("ALTER TABLE scooter_profile ADD COLUMN $it REAL")
                }
                db.execSQL("ALTER TABLE expenses ADD COLUMN quantity REAL")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `service_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`timestamp` INTEGER NOT NULL, `odometerKm` REAL NOT NULL, `title` TEXT NOT NULL, " +
                        "`taskTitles` TEXT NOT NULL, `cost` REAL, `partsCost` REAL, `laborCost` REAL, " +
                        "`shop` TEXT NOT NULL, `product` TEXT NOT NULL, `notes` TEXT NOT NULL, " +
                        "`milestoneKm` INTEGER, `stamped` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `vehicle_documents` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`type` TEXT NOT NULL, `title` TEXT NOT NULL, `number` TEXT NOT NULL, " +
                        "`expiryMillis` INTEGER, `notes` TEXT NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `odometer_readings` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`timestamp` INTEGER NOT NULL, `odometerKm` REAL NOT NULL)"
                )
            }
        }

        val ALL_MIGRATIONS = arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7
        )

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "scooter_companion.db"
                )
                    .addMigrations(*ALL_MIGRATIONS)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
