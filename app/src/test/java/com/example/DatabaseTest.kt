package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.backup.BackupCodec
import com.example.data.backup.BackupSnapshot
import com.example.data.backup.PhotoStore
import com.example.data.local.AppDatabase
import com.example.data.local.ServiceRecord
import com.example.data.repository.ScooterRepository
import com.example.domain.CalendarDays
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class DatabaseTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    private val photos = PhotoStore(context)
    private val repository = ScooterRepository(db, photos)

    @After
    fun close() = db.close()

    private fun fixture(name: String) = BackupCodec.decode(javaClass.getResource("/$name")!!.readText())
    private fun day(iso: String) = CalendarDays.fromIso(iso)!!
    private suspend fun task(title: String) = db.maintenanceDao().getAllOnce().single { it.title == title }

    /** Opens a database exactly as the published v2 (schema 6) left it on the phone. */
    @Test
    fun updatingTheInstalledAppKeepsItsData() = runBlocking {
        val name = "migration-test.db"
        context.deleteDatabase(name)
        val path = context.getDatabasePath(name).apply { parentFile!!.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(path, null).use { old ->
            javaClass.getResource("/schema-v6.sql")!!.readText().lines().filter { it.isNotBlank() }.forEach(old::execSQL)
            old.execSQL(
                "INSERT INTO scooter_profile (id, name, brand, modelName, makeModel, year, isUsed, plateNumber, odometerKm, tankCapacityLiters, " +
                    "currencySymbol, currencyCode, countryCode, countryName, distanceUnit, volumeUnit, themeMode) " +
                    "VALUES (1, 'Zitoun', 'Kymco', 'Agility', 'Kymco Agility', 2024, 0, '12345-A-40', 2890, 5, 'MAD', 'MAD', 'MA', 'Morocco', 'km', 'L', 'dark')"
            )
            old.execSQL("INSERT INTO fuel_logs VALUES (1, 1000, 2600, 4.1, 55, 13.4, 1, 'Afriquia', '')")
            old.execSQL("INSERT INTO expenses VALUES (1, 1000, 'Helmet', 'GEAR', 650, NULL, '')")
            old.execSQL("INSERT INTO maintenance_tasks VALUES (1, 'Oil', 'OIL_CHANGE', 1000, 2000, 2000, 180, NULL, '')")
            old.execSQL("INSERT INTO insurance_policies VALUES (1, 'Wafa', '', 'RC', 1000, 2000, 1950, 30, '')")
            old.version = 6
        }
        val migrated = Room.databaseBuilder(context, AppDatabase::class.java, name).addMigrations(*AppDatabase.ALL_MIGRATIONS).build()
        try {
            val profile = migrated.scooterProfileDao().getProfileOnce()!!
            assertEquals("Zitoun", profile.name)
            assertEquals("dark", profile.themeMode)
            assertEquals("", profile.vin)
            assertNull(profile.monthlyBudget)
            assertEquals("Afriquia", migrated.fuelLogDao().getAllOnce().single().station)
            assertEquals(650.0, migrated.expenseDao().getAllOnce().single().amount, 0.0)
            assertEquals(1, migrated.maintenanceDao().getAllOnce().size)
            assertEquals(1950.0, migrated.insuranceDao().getAllOnce().single().premiumAmount, 0.0)
            assertTrue(migrated.serviceRecordDao().getAllOnce().isEmpty())
        } finally {
            migrated.close()
        }
    }

    @Test
    fun aV1ImportSurvivesV2sOwnBackup() = runBlocking {
        for (name in listOf("v1-scooter-companion.json", "v1-agility-companion.json")) {
            val imported = fixture(name)
            repository.restore(imported)
            val again = BackupCodec.decode(repository.exportJsonBackup())
            fun BackupSnapshot.rows() = listOf(
                profile,
                fuelLogs.map { it.copy(id = 0) }.sortedBy { it.toString() },
                expenses.map { it.copy(id = 0) }.sortedBy { it.toString() },
                maintenanceTasks.map { it.copy(id = 0) }.sortedBy { it.toString() },
                insurancePolicies.map { it.copy(id = 0) }.sortedBy { it.toString() },
                serviceRecords.map { it.copy(id = 0) }.sortedBy { it.toString() },
                documents.map { it.copy(id = 0) }.sortedBy { it.toString() },
                odometerReadings.map { it.copy(id = 0) }.sortedBy { it.toString() }
            )
            assertEquals(imported.rows(), again.rows())
        }
    }

    @Test
    fun importingReplacesAndCarriesThePhoto() = runBlocking {
        val sampleJpeg = byteArrayOf(
            0xFF.toByte(), 0xD8.toByte(), 0xFF.toByte(), 0xE0.toByte(),
            0x00, 0x10, 0x4A, 0x46, 0x49, 0x46, 0x00, 0x01
        )
        val sampleBase64 = android.util.Base64.encodeToString(sampleJpeg, android.util.Base64.NO_WRAP)
        repository.restore(fixture("v1-agility-companion.json"))
        repository.restore(fixture("v1-scooter-companion.json").copy(photoBase64 = sampleBase64))
        assertEquals(2, db.fuelLogDao().getAllOnce().size)
        assertEquals("Bleu", repository.profile.first().name)
        assertArrayEquals(sampleJpeg, photos.path()!!.readBytes())
        assertEquals(sampleBase64, BackupCodec.decode(repository.exportJsonBackup()).photoBase64)
    }

    @Test
    fun aDamagedPhotoChangesNothing() = runBlocking {
        repository.restore(fixture("v1-agility-companion.json"))
        val result = runCatching { repository.restore(fixture("v1-scooter-companion.json").copy(photoBase64 = "A")) }
        assertTrue(result.isFailure)
        assertEquals("Zitoun", repository.profile.first().name)
    }

    @Test
    fun theLogbookDrivesTheReminders() = runBlocking {
        repository.restore(fixture("v1-agility-companion.json"))
        val title = "Engine Oil Change"

        // Backfilling an older visit must not rewind the reminder.
        repository.saveServiceRecord(ServiceRecord(timestamp = day("2026-01-20"), odometerKm = 1000.0, taskTitles = title))
        assertEquals(2040.0, task(title).lastServiceKm, 0.0)

        repository.saveServiceRecord(ServiceRecord(timestamp = day("2026-11-01"), odometerKm = 3100.0, taskTitles = title, cost = 200.0))
        assertEquals(3100.0, task(title).lastServiceKm, 0.0)
        assertEquals(3100.0, repository.profile.first().odometerKm, 0.0)

        // Correcting the mileage corrects the reminder; deleting falls back to the visit before.
        val newest = db.serviceRecordDao().getAllOnce().first { it.odometerKm == 3100.0 }
        repository.saveServiceRecord(newest.copy(odometerKm = 3010.0))
        assertEquals(3010.0, task(title).lastServiceKm, 0.0)
        repository.deleteServiceRecord(newest.id)
        assertEquals(2040.0, task(title).lastServiceKm, 0.0)
    }

    @Test
    fun markingAGuideJobDoneWritesItInTheLogbook() = runBlocking {
        repository.restore(fixture("v1-agility-companion.json"))
        val spec = com.example.data.catalog.ScooterCatalog.findById("kymco_agility_50")!!
        val item = spec.maintenanceGuide.first { it.title == "Spark Plug" }
        repository.markGuideItemDone(item, 2900.0, day("2026-11-02"))
        assertEquals(2900.0, task("Spark Plug").lastServiceKm, 0.0)
        assertEquals(listOf("Spark Plug"), db.serviceRecordDao().getAllOnce().first().tasks)
    }
}
