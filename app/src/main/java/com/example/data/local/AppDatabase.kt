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
        InsurancePolicy::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scooterProfileDao(): ScooterProfileDao
    abstract fun fuelLogDao(): FuelLogDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun maintenanceDao(): MaintenanceDao
    abstract fun insuranceDao(): InsuranceDao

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

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "scooter_companion.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
