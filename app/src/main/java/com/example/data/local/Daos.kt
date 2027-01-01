package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScooterProfileDao {
    @Query("SELECT * FROM scooter_profile WHERE id = 1")
    fun observeProfile(): Flow<ScooterProfile?>

    @Query("SELECT * FROM scooter_profile WHERE id = 1")
    suspend fun getProfileOnce(): ScooterProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: ScooterProfile)

    @Query("UPDATE scooter_profile SET odometerKm = :odometerKm WHERE id = 1")
    suspend fun updateOdometer(odometerKm: Double)
}

@Dao
interface FuelLogDao {
    @Query("SELECT * FROM fuel_logs ORDER BY timestamp DESC, odometerKm DESC")
    fun observeAll(): Flow<List<FuelLog>>

    @Query("SELECT * FROM fuel_logs ORDER BY timestamp DESC, odometerKm DESC")
    suspend fun getAllOnce(): List<FuelLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: FuelLog): Long

    @Update
    suspend fun update(log: FuelLog)

    @Query("DELETE FROM fuel_logs WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM fuel_logs")
    suspend fun deleteAll()
}

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<Expense>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense): Long

    @Update
    suspend fun update(expense: Expense)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM expenses")
    suspend fun deleteAll()
}

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance_tasks ORDER BY title ASC")
    fun observeAll(): Flow<List<MaintenanceTask>>

    @Query("SELECT * FROM maintenance_tasks")
    suspend fun getAllOnce(): List<MaintenanceTask>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: MaintenanceTask): Long

    @Update
    suspend fun update(task: MaintenanceTask)

    @Query("DELETE FROM maintenance_tasks WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM maintenance_tasks")
    suspend fun deleteAll()
}

@Dao
interface InsuranceDao {
    @Query("SELECT * FROM insurance_policies ORDER BY expiryDate ASC")
    fun observeAll(): Flow<List<InsurancePolicy>>

    @Query("SELECT * FROM insurance_policies ORDER BY expiryDate ASC")
    suspend fun getAllOnce(): List<InsurancePolicy>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(policy: InsurancePolicy): Long

    @Update
    suspend fun update(policy: InsurancePolicy)

    @Query("DELETE FROM insurance_policies WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM insurance_policies")
    suspend fun deleteAll()
}

@Dao
interface ServiceRecordDao {
    @Query("SELECT * FROM service_records ORDER BY timestamp DESC, odometerKm DESC")
    fun observeAll(): Flow<List<ServiceRecord>>

    @Query("SELECT * FROM service_records ORDER BY timestamp DESC, odometerKm DESC")
    suspend fun getAllOnce(): List<ServiceRecord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ServiceRecord): Long

    @Query("DELETE FROM service_records WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM service_records")
    suspend fun deleteAll()
}

@Dao
interface DocumentDao {
    @Query("SELECT * FROM vehicle_documents ORDER BY title ASC")
    fun observeAll(): Flow<List<VehicleDocument>>

    @Query("SELECT * FROM vehicle_documents ORDER BY title ASC")
    suspend fun getAllOnce(): List<VehicleDocument>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: VehicleDocument): Long

    @Query("DELETE FROM vehicle_documents WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM vehicle_documents")
    suspend fun deleteAll()
}

@Dao
interface OdometerDao {
    @Query("SELECT * FROM odometer_readings ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<OdometerReading>>

    @Query("SELECT * FROM odometer_readings ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<OdometerReading>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: OdometerReading): Long

    @Query("DELETE FROM odometer_readings WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM odometer_readings")
    suspend fun deleteAll()
}
