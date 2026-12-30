package com.example

import com.example.data.backup.BackupCodec
import com.example.data.backup.BackupSnapshot
import com.example.data.local.Expense
import com.example.data.local.FuelLog
import com.example.data.local.InsurancePolicy
import com.example.data.local.MaintenanceTask
import com.example.data.local.ScooterProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BackupCodecTest {

    @Test
    fun roundTripPreservesAllTablesAndProfileFields() {
        val original = BackupSnapshot(
            profile = ScooterProfile(
                name = "Agility Marrakech",
                brand = "Kymco",
                modelName = "Agility 50 4T",
                catalogId = "kymco-agility-50-4t",
                makeModel = "Kymco Agility 50 4T",
                year = 2024,
                purchaseDateMillis = 1700000000000L,
                purchasePrice = 16500.0,
                isUsed = true,
                odometerAtPurchaseKm = 2400.0,
                plateNumber = "12345-A-26",
                odometerKm = 4850.0,
                tankCapacityLiters = 5.0,
                currencySymbol = "DH",
                currencyCode = "MAD",
                countryCode = "MA",
                countryName = "Morocco"
            ),
            fuelLogs = listOf(
                FuelLog(
                    timestamp = 1710000000000L,
                    odometerKm = 4800.0,
                    liters = 2.5,
                    totalCost = 35.0,
                    pricePerLiter = 14.0,
                    isFullTank = true,
                    station = "Afriquia",
                    notes = "SP95"
                )
            ),
            expenses = listOf(
                Expense(
                    timestamp = 1710100000000L,
                    title = "Nolan Helmet",
                    category = "GEAR",
                    amount = 1200.0,
                    odometerKm = 4820.0,
                    notes = "ECE 22.06"
                )
            ),
            maintenanceTasks = listOf(
                MaintenanceTask(
                    title = "Engine Oil",
                    category = "OIL_CHANGE",
                    lastServiceDate = 1709000000000L,
                    lastServiceKm = 4000.0,
                    intervalKm = 2000.0,
                    intervalDays = 180,
                    estimatedCost = 140.0,
                    notes = "Ipone R4000"
                )
            ),
            insurancePolicies = listOf(
                InsurancePolicy(
                    provider = "Wafa Assurance",
                    policyNumber = "WF-9981",
                    coverageType = "RC",
                    startDate = 1700000000000L,
                    expiryDate = 1731536000000L,
                    premiumAmount = 1950.0,
                    reminderDaysBefore = 20,
                    notes = "12 months"
                )
            ),
            exportedAt = 1710200000000L
        )

        val encoded = BackupCodec.encode(original)
        val decoded = BackupCodec.decode(encoded)

        assertEquals(original.profile.name, decoded.profile.name)
        assertEquals(original.profile.isUsed, decoded.profile.isUsed)
        assertEquals(original.profile.purchasePrice, decoded.profile.purchasePrice)
        assertEquals(original.profile.odometerKm, decoded.profile.odometerKm, 0.001)
        assertEquals(1, decoded.fuelLogs.size)
        assertEquals("Afriquia", decoded.fuelLogs.first().station)
        assertEquals(1, decoded.expenses.size)
        assertEquals("Nolan Helmet", decoded.expenses.first().title)
        assertEquals(1, decoded.maintenanceTasks.size)
        assertEquals("Engine Oil", decoded.maintenanceTasks.first().title)
        assertEquals(1, decoded.insurancePolicies.size)
        assertEquals("Wafa Assurance", decoded.insurancePolicies.first().provider)
    }

    @Test
    fun rejectsUnknownBackupFormat() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupCodec.decode("""{"format":"other-app","version":1,"profile":{}}""")
        }
    }
}
