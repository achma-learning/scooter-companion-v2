package com.example

import com.example.data.backup.BackupCodec
import com.example.data.backup.BackupSnapshot
import com.example.domain.CalendarDays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The fixtures are copies of the v1 repository's own save-file samples (shared/fixtures). */
@RunWith(RobolectricTestRunner::class)
class V1ImportTest {

    private fun fixture(name: String): BackupSnapshot =
        BackupCodec.decode(javaClass.getResource("/$name")!!.readText())

    private fun day(iso: String) = CalendarDays.fromIso(iso)!!

    @Test
    fun importsEveryRowOfAScooterCompanionFile() {
        val s = fixture("v1-scooter-companion.json")
        assertTrue(s.isFromV1)
        assertEquals(0, s.skippedRows)
        assertEquals(2, s.serviceRecords.size)
        assertEquals(2, s.fuelLogs.size)
        assertEquals(1, s.insurancePolicies.size)
        assertEquals(3, s.expenses.size)
        assertEquals(1, s.documents.size)
        assertEquals(1, s.odometerReadings.size)

        with(s.profile) {
            assertEquals("Bleu", name)
            assertEquals("honda_pcx_125", catalogId)
            assertEquals("54321-B-40", plateNumber)
            assertEquals("LXYJCBL01P0000001", vin)
            assertEquals(2022, year)
            assertEquals(11950.0, odometerKm, 0.0)
            assertEquals(8200.0, odometerAtPurchaseKm!!, 0.0)
            assertTrue(isUsed)
            assertEquals(21000.0, purchasePrice!!, 0.0)
            assertEquals(32000.0, newPrice!!, 0.0)
            assertEquals(600.0, monthlyBudget!!, 0.0)
            assertEquals("MAD", currencyCode)
            assertEquals("MA", countryCode)
            assertEquals(day("2026-03-01"), purchaseDateMillis)
        }
    }

    @Test
    fun keepsMoneyToTheDirham() {
        val s = fixture("v1-scooter-companion.json")
        assertEquals(1364.0, s.serviceRecords.sumOf { it.cost ?: 0.0 }, 0.0)
        assertEquals(110.0, s.fuelLogs.sumOf { it.totalCost }, 0.0)
        assertEquals(1250.0, s.expenses.sumOf { it.amount }, 0.0)
        assertEquals(2000.0, s.insurancePolicies.sumOf { it.premiumAmount }, 0.0)
        assertEquals(setOf("GEAR", "ACCESSORY", "FINE"), s.expenses.map { it.category }.toSet())
        val oil = s.serviceRecords.first { it.odometerKm == 11000.0 }
        assertEquals(150.0, oil.partsCost!!, 0.0)
        assertEquals(80.0, oil.laborCost!!, 0.0)
        assertEquals("Motul Scooter Power 10W-30", oil.product)
        assertEquals("Garage Atlas", oil.shop)
    }

    @Test
    fun insuranceKeepsItsLastCoveredDay() {
        val policy = fixture("v1-scooter-companion.json").insurancePolicies.single()
        assertEquals(day("2026-03-01"), policy.startDate)
        assertEquals(day("2027-02-28"), policy.expiryDate)
        assertEquals(20, policy.reminderDaysBefore)
    }

    @Test
    fun agilityCompanionFilesBecomeAKymcoAgility50() {
        val s = fixture("v1-agility-companion.json")
        assertEquals("kymco_agility_50", s.profile.catalogId)
        assertEquals("Kymco Agility 50 4T", s.profile.makeModel)
        assertEquals(2890.0, s.profile.odometerKm, 0.0)
        assertEquals(5.0, s.profile.tankCapacityLiters, 0.0)
        assertEquals(24, s.profile.warrantyMonths)
        assertEquals(day("2026-10-18"), s.documents.single().expiryMillis)
        // A fill-up without a price is kept, with no invented cost.
        assertEquals(0.0, s.fuelLogs.first { it.odometerKm == 2790.0 }.totalCost, 0.0)
        assertTrue(s.serviceRecords.first { it.odometerKm == 310.0 }.stamped)
    }

    @Test
    fun remindersCountFromTheLastTimeEachJobWasDone() {
        val tasks = fixture("v1-agility-companion.json").maintenanceTasks.associateBy { it.title }
        val oil = tasks.getValue("Engine Oil Change")
        assertEquals(2040.0, oil.lastServiceKm, 0.0)
        assertEquals(day("2026-05-09"), oil.lastServiceDate)
        assertEquals(2000.0, oil.intervalKm!!, 0.0)
        assertEquals(310.0, tasks.getValue("Transmission Gear Oil").lastServiceKm, 0.0)
        assertEquals(310.0, tasks.getValue("Engine Oil Strainer").lastServiceKm, 0.0)
        // Cleaning the plug must not pass for replacing it.
        assertNotNull(tasks["Spark Plug Read & Clean"])
        assertNull(tasks["Spark Plug"])
    }

    @Test
    fun theOwnersIntervalBeatsTheGuides() {
        val s = BackupCodec.decode(
            """{"format":"scooter-companion","version":2,
               "bike":{"brand":"Kymco","model":"Agility 50 4T","engineCc":50,"purchaseDate":"2025-01-10"},
               "services":[{"date":"2026-05-09","km":2040,"tasks":["engine-oil"]}],
               "intervals":[{"task":"engine-oil","km":1500,"months":null},{"task":"belt","km":7000}]}"""
        )
        val oil = s.maintenanceTasks.first { it.title == "Engine Oil Change" }
        assertEquals(1500.0, oil.intervalKm!!, 0.0)
        assertNull("no months set by the owner = not tracked by time", oil.intervalDays)
        // Never logged: counted from zero, so it can't look freshly done.
        assertEquals(0.0, s.maintenanceTasks.first { it.title == "Drive Belt" }.lastServiceKm, 0.0)
    }

    @Test
    fun unknownModelsAndJobsStillImport() {
        val s = BackupCodec.decode(
            """{"format":"scooter-companion","version":2,
               "bike":{"brand":"Peugeot","model":"Kisbee 50","modelYear":2021},
               "services":[{"date":"2026-01-02","km":100,"tasks":["belt","turbo-check"],"cost":null}]}"""
        )
        assertNull(s.profile.catalogId)
        assertEquals("Peugeot Kisbee 50", s.profile.name)
        assertEquals(listOf("Drive Belt", "Turbo check"), s.serviceRecords.single().tasks)
        assertNull(s.serviceRecords.single().cost)
        assertEquals(listOf("Drive Belt"), s.maintenanceTasks.map { it.title })
    }

    @Test
    fun catalogueMatchNeverGuesses() {
        fun id(brand: String, model: String) = BackupCodec.decode(
            """{"format":"scooter-companion","version":2,"bike":{"brand":"$brand","model":"$model"}}"""
        ).profile.catalogId
        assertEquals("honda_pcx_125", id("Honda", "PCX125"))
        assertEquals("kymco_agility_125", id("Kymco", "Agility 125"))
        assertEquals("kymco_agility_city_125", id("Kymco", "Agility City 125"))
        assertEquals("yamaha_nmax_155", id("yamaha", "NMAX 155"))
        assertNull(id("Kymco", "Agility"))
        assertNull(id("Honda", "PCX 160"))
        assertNull(id("SYM", "Fiddle IV 50"))
        assertNull(id("", "PCX 125"))
    }

    @Test
    fun rowsWithoutADateAreReportedNotHidden() {
        val s = BackupCodec.decode(
            """{"format":"scooter-companion","version":2,"fuel":[
               {"date":"2026-02-30","km":1,"liters":2},{"date":"","km":1,"liters":2},{"date":"2026-02-28","km":1,"liters":2}]}"""
        )
        assertEquals(1, s.fuelLogs.size)
        assertEquals(2, s.skippedRows)
    }

    @Test
    fun aNewerV1FormatIsRefused() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupCodec.decode("""{"format":"scooter-companion","version":3}""")
        }
        assertFalse(BackupCodec.decode("""{"format":"scooter-companion-v2","version":1,"profile":{}}""").isFromV1)
    }
}
