package com.example

import com.example.data.catalog.PowertrainType
import com.example.data.catalog.ScooterBrand
import com.example.data.catalog.ScooterCatalog
import com.example.data.local.MaintenanceCategory
import com.example.data.packs.DrivingLicenceCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScooterCatalogTest {

    @Test
    fun sym50ccModelsExistWithAccurateMoroccoSpecsAndArtwork() {
        val genericBlueprint = R.drawable.img_scooter_specs_moto_1798487209440

        val orbit = ScooterCatalog.findById("sym_orbit_2_50")!!
        val symphonyS = ScooterCatalog.findById("sym_symphony_s_50")!!
        val symphonySt = ScooterCatalog.findById("sym_symphony_st_50")!!

        listOf(orbit, symphonyS, symphonySt).forEach { spec ->
            assertEquals(ScooterBrand.SYM, spec.brand)
            assertEquals(49, spec.engineCc)
            assertFalse(spec.isElectric)
            assertTrue(spec.isCyclomoteurCategory)
            assertEquals("15A main / 10A lighting", spec.fuseSpec)
            assertTrue(spec.sparkPlug.contains("CR7HSA"))
            assertTrue(spec.engineOilSpec.contains("10W-40"))
            assertTrue(spec.gearOilSpec.contains("85W-140"))
            assertTrue(spec.notes.contains("0.08–0.12 mm"))
            assertTrue(spec.maintenanceGuide.any { it.intervalKm == 300.0 })
            assertTrue(spec.maintenanceGuide.any { it.details.contains("0.08–0.12 mm") })
            assertNotEquals(genericBlueprint, spec.blueprintRes)
        }

        assertTrue(orbit.frontTireSize.endsWith("-12"))
        assertTrue(orbit.rearTireSize.endsWith("-12"))
        assertEquals(5.2, orbit.tankCapacityLiters, 0.01)
        assertEquals(R.drawable.img_hero_sym_orbit_2_1798815667102, orbit.heroImageRes)
        assertEquals(R.drawable.img_blueprint_sym_orbit_2_1798815735949, orbit.blueprintRes)

        assertTrue(symphonyS.frontTireSize.endsWith("-16"))
        assertTrue(symphonyS.rearTireSize.endsWith("-16"))
        assertEquals(5.4, symphonyS.tankCapacityLiters, 0.01)
        assertEquals(R.drawable.img_hero_sym_symphony_s_50_1798815670286, symphonyS.heroImageRes)
        assertEquals(R.drawable.img_blueprint_sym_symphony_s_50_1798815736818, symphonyS.blueprintRes)

        assertTrue(symphonySt.frontTireSize.endsWith("-16"))
        assertTrue(symphonySt.rearTireSize.endsWith("-16"))
        assertEquals(7.0, symphonySt.tankCapacityLiters, 0.01)
        assertEquals(R.drawable.img_hero_sym_symphony_st_50_1798815670918, symphonySt.heroImageRes)
        assertEquals(R.drawable.img_blueprint_sym_symphony_st_50_1798815736941, symphonySt.blueprintRes)
    }

    @Test
    fun moroccanElectricCyclomoteursExistWithEvOnlyMaintenanceGuides() {
        val evIds = listOf("yadea_e8s", "yadea_g5", "yadea_m6", "tailg_d3000", "tailg_nova")
        val forbiddenEvCategories = setOf(
            MaintenanceCategory.OIL_CHANGE,
            MaintenanceCategory.SPARK_PLUG,
            MaintenanceCategory.FILTER,
            MaintenanceCategory.BELT
        )

        evIds.forEach { id ->
            val spec = ScooterCatalog.findById(id)
            assertNotNull("Missing EV model $id", spec)
            spec!!
            assertEquals(PowertrainType.ELECTRIC, spec.powertrain)
            assertTrue(spec.isElectric)
            assertTrue(spec.isCyclomoteurCategory)
            assertTrue((spec.motorPowerKw ?: 0.0) in 0.5..4.0)
            assertNotNull(spec.batteryEnergyKwh)
            assertTrue((spec.batteryEnergyKwh ?: 0.0) > 1.0)
            assertTrue((spec.estimatedRangeKm ?: 0) >= 60)
            assertTrue(spec.chargeTimeHours.isNotBlank())
            assertEquals(45, spec.maxSpeedKmh)
            assertTrue(spec.maintenanceGuide.isNotEmpty())
            assertTrue(
                "EV model $id should not contain petrol-only maintenance tasks",
                spec.maintenanceGuide.none { it.category in forbiddenEvCategories }
            )
            assertTrue(
                "EV model $id should include battery health task",
                spec.maintenanceGuide.any { it.category == MaintenanceCategory.BATTERY }
            )
        }

        assertEquals(ScooterBrand.YADEA, ScooterCatalog.findById("yadea_e8s")!!.brand)
        assertEquals(ScooterBrand.TAILG, ScooterCatalog.findById("tailg_d3000")!!.brand)
        assertEquals(2.736, ScooterCatalog.findById("yadea_e8s")!!.batteryEnergyKwh!!, 0.01)
    }

    @Test
    fun drivingLicenceCatalogMapsThermal50ccAndEv4kwToAm() {
        assertEquals("AM", DrivingLicenceCatalog.recommendedCategoryForSpec(engineCc = 49, isElectric = false))
        assertEquals("AM", DrivingLicenceCatalog.recommendedCategoryForSpec(engineCc = 0, isElectric = true, motorPowerKw = 2.0))
        assertEquals("AM", DrivingLicenceCatalog.recommendedCategoryForSpec(engineCc = 0, isElectric = true, motorPowerKw = 4.0))
        assertEquals("A1", DrivingLicenceCatalog.recommendedCategoryForSpec(engineCc = 125, isElectric = false))
        assertEquals("A1", DrivingLicenceCatalog.recommendedCategoryForSpec(engineCc = 0, isElectric = true, motorPowerKw = 7.5))
        assertEquals("A", DrivingLicenceCatalog.recommendedCategoryForSpec(engineCc = 330, isElectric = false))
        assertEquals("A", DrivingLicenceCatalog.recommendedCategoryForSpec(engineCc = 0, isElectric = true, motorPowerKw = 15.0))
    }

    @Test
    fun symphonySt125SharesSymphonyStArtworkAndOtherModelsKeepFallbacks() {
        val st50 = ScooterCatalog.findById("sym_symphony_st_50")!!
        val st125 = ScooterCatalog.findById("sym_symphony_st_125")!!
        assertEquals(st50.heroImageRes, st125.heroImageRes)
        assertEquals(st50.blueprintRes, st125.blueprintRes)

        val agility = ScooterCatalog.findById("kymco_agility_50")!!
        assertEquals(R.drawable.img_hero_kymco_agility_50_1798745818520, agility.heroImageRes)
        assertEquals(R.drawable.img_blueprint_kymco_agility_50_1798643054977, agility.blueprintRes)

        val fallbackModel = ScooterCatalog.findById("honda_pcx_125")!!
        assertNull(fallbackModel.heroImageRes)
        assertEquals(R.drawable.img_scooter_specs_moto_1798487209440, fallbackModel.blueprintRes)
    }

    @Test
    fun pass3SymMarocKymcoAndYadeaCatalogAdditionsAreComplete() {
        val sym50Ids = listOf("sym_dx_50", "sym_fiddle_3_50", "sym_jet_14_50", "sym_xpro_50")
        sym50Ids.forEach { id ->
            val spec = ScooterCatalog.findById(id)
            assertNotNull("Missing SYM 50cc model $id", spec)
            spec!!
            assertEquals(ScooterBrand.SYM, spec.brand)
            assertTrue(spec.isCyclomoteurCategory)
            assertFalse(spec.isElectric)
            assertNotNull(spec.recommendedEngineOilProduct)
            assertTrue(spec.recommendedEngineOilProduct!!.productName.contains("IPONE"))
        }
        assertEquals(9.0, ScooterCatalog.findById("sym_xpro_50")!!.tankCapacityLiters, 0.01)

        val sym125EfiIds = listOf(
            "sym_symphony_st_200_new",
            "sym_jet_x_125",
            "sym_joyride_300",
            "sym_husky_adv_200",
            "sym_husky_adv_300",
            "sym_adx_tg_400",
            "sym_maxsym_tl_508"
        )
        assertNotNull(ScooterCatalog.findById("sym_symphony_s_125"))
        sym125EfiIds.forEach { id ->
            val spec = ScooterCatalog.findById(id)
            assertNotNull("Missing SYM 125cc+ model $id", spec)
            spec!!
            assertEquals(ScooterBrand.SYM, spec.brand)
            assertTrue(spec.engineCc >= 124)
            assertTrue("$id should be EFI", spec.isEfi)
        }
        assertTrue(ScooterCatalog.findById("sym_jet_x_125")!!.isLiquidCooled)
        assertTrue(ScooterCatalog.findById("sym_joyride_300")!!.isDualDiscAbs)
        assertTrue(ScooterCatalog.findById("sym_maxsym_tl_508")!!.engineCc >= 500)

        val skyTown = ScooterCatalog.findById("kymco_sky_town_125_abs")
        assertNotNull(skyTown)
        assertTrue(skyTown!!.isEfi)
        assertTrue(skyTown.isDualDiscAbs)

        val dtx300 = ScooterCatalog.findById("kymco_dtx_300")!!
        assertEquals(321, dtx300.engineCc)
        assertTrue(dtx300.isLiquidCooled)
        assertTrue(dtx300.isDualDiscAbs)

        val newYadeaEvIds = listOf("yadea_u3", "yadea_rn", "yadea_owin", "yadea_velax")
        newYadeaEvIds.forEach { id ->
            val spec = ScooterCatalog.findById(id)
            assertNotNull("Missing YADEA EV $id", spec)
            spec!!
            assertEquals(ScooterBrand.YADEA, spec.brand)
            assertTrue(spec.isElectric)
            assertTrue(spec.isCyclomoteurCategory)
        }

        val hondaSh125 = ScooterCatalog.findById("honda_sh125i")!!
        assertTrue(hondaSh125.recommendedEngineOilProduct!!.productName.contains("10W-30"))
        assertTrue(hondaSh125.isEfi)
        assertTrue(hondaSh125.isLiquidCooled)
    }

    @Test
    fun yamaha50ccModelsExistWithLiquidCooledEfiSpecsAndArtwork() {
        val genericBlueprint = R.drawable.img_scooter_specs_moto_1798487209440

        val neos = ScooterCatalog.findById("yamaha_neos_50")!!
        val aerox = ScooterCatalog.findById("yamaha_aerox_50")!!

        listOf(neos, aerox).forEach { spec ->
            assertEquals(ScooterBrand.YAMAHA, spec.brand)
            assertEquals(49, spec.engineCc)
            assertFalse(spec.isElectric)
            assertTrue(spec.isCyclomoteurCategory)
            assertTrue(spec.isEfi)
            assertTrue(spec.isLiquidCooled)
            assertTrue(spec.sparkPlug.contains("CR7E"))
            assertEquals(780, spec.recommendedEngineOilProduct!!.changeVolumeMl)
            assertTrue(spec.recommendedEngineOilProduct!!.productName.contains("IPONE"))
            assertEquals(110, spec.recommendedGearOilProduct!!.changeVolumeMl)
            assertTrue(spec.maintenanceGuide.any { it.title.contains("Coolant", ignoreCase = true) && it.intervalKm == 12000.0 && it.intervalDays == 730 })
            assertNotNull(spec.heroImageRes)
            assertNotEquals(genericBlueprint, spec.blueprintRes)
        }

        assertEquals(5.4, neos.tankCapacityLiters, 0.01)
        assertEquals("120/70-12", neos.frontTireSize)
        assertEquals("130/70-12", neos.rearTireSize)
        assertEquals(R.drawable.img_hero_yamaha_neos_50_1798824314509, neos.heroImageRes)
        assertEquals(R.drawable.img_blueprint_yamaha_neos_50_1798824346593, neos.blueprintRes)

        assertEquals(6.0, aerox.tankCapacityLiters, 0.01)
        assertEquals("120/70-13", aerox.frontTireSize)
        assertEquals("130/60-13", aerox.rearTireSize)
        assertTrue(aerox.brakeFluidSpec.contains("190 mm", ignoreCase = true))
        assertEquals(R.drawable.img_hero_yamaha_aerox_50_1798824316902, aerox.heroImageRes)
        assertEquals(R.drawable.img_blueprint_yamaha_aerox_50_1798824316676, aerox.blueprintRes)
    }

    @Test
    fun pass5TopElectricModelsHaveDedicatedArtworkAndOneePer100Km() {
        val genericBlueprint = R.drawable.img_scooter_specs_moto_1798487209440

        val e8s = ScooterCatalog.findById("yadea_e8s")!!
        val g5 = ScooterCatalog.findById("yadea_g5")!!
        val d3000 = ScooterCatalog.findById("tailg_d3000")!!

        assertEquals(R.drawable.img_hero_yadea_e8s_1798825184360, e8s.heroImageRes)
        assertEquals(R.drawable.img_blueprint_yadea_e8s_1798825220254, e8s.blueprintRes)
        assertEquals(R.drawable.img_hero_yadea_g5_1798825192416, g5.heroImageRes)
        assertEquals(R.drawable.img_blueprint_yadea_g5_1798825222597, g5.blueprintRes)
        assertEquals(R.drawable.img_hero_tailg_d3000_1798825192128, d3000.heroImageRes)
        assertEquals(R.drawable.img_blueprint_tailg_d3000_1798825223654, d3000.blueprintRes)

        listOf(e8s, g5, d3000).forEach { ev ->
            assertNotEquals(genericBlueprint, ev.blueprintRes)
            val per100 = ev.estimatedOneeCostPer100KmMad
            assertNotNull(per100)
            assertTrue("Expected EV ONEE cost/100km between 2 and 6 MAD, got $per100", per100!! in 2.0..6.0)
        }
    }

    @Test
    fun cfmoto150AuraExistsWithVerifiedSpecsTcsAndArtwork() {
        val aura = ScooterCatalog.findById("cfmoto_150_aura")!!
        assertEquals(ScooterBrand.CFMOTO, aura.brand)
        assertEquals(R.drawable.logo_cfmoto, aura.brand.logoRes)
        assertEquals(150, aura.engineCc)
        assertEquals(8.0, aura.tankCapacityLiters, 0.01)
        assertFalse(aura.isElectric)
        assertTrue(aura.isEfi)
        assertTrue(aura.isLiquidCooled)
        assertTrue(aura.isDualDiscAbs)
        assertTrue(aura.isTcs)
        assertEquals("120/70-12", aura.frontTireSize)
        assertEquals("120/70-12", aura.rearTireSize)
        assertTrue(aura.powerTorque.contains("149.5"))
        assertTrue(aura.powerTorque.contains("11.8 kW"))
        assertTrue(aura.powerTorque.contains("14.3 Nm"))
        assertTrue(aura.dimensionsWeight.contains("132 kg"))
        assertTrue(aura.dimensionsWeight.contains("770 mm"))
        assertTrue(aura.tirePressureNote.contains("Michelin City Grip 2"))
        assertEquals(R.drawable.img_hero_cfmoto_150_aura_1798825193527, aura.heroImageRes)
        assertEquals(R.drawable.img_blueprint_cfmoto_150_aura_1798825223310, aura.blueprintRes)
    }

    @Test
    fun hondaSh125iAndSh350iExistWithHstcMichelinAndDedicatedArtwork() {
        val genericBlueprint = R.drawable.img_scooter_specs_moto_1798487209440

        val sh125 = ScooterCatalog.findById("honda_sh125i")!!
        assertEquals(ScooterBrand.HONDA, sh125.brand)
        assertEquals("SH125i", sh125.model)
        assertEquals(125, sh125.engineCc)
        assertEquals(7.0, sh125.tankCapacityLiters, 0.01)
        assertEquals("100/80-16", sh125.frontTireSize)
        assertEquals("120/80-16", sh125.rearTireSize)
        assertFalse(sh125.isElectric)
        assertTrue(sh125.isEfi)
        assertTrue(sh125.isLiquidCooled)
        assertTrue(sh125.isDualDiscAbs)
        assertTrue(sh125.isHstc)
        assertTrue(sh125.notes.contains("Michelin City Grip 2"))
        assertTrue(sh125.tirePressureNote.contains("Michelin City Grip 2"))
        assertEquals(R.drawable.img_hero_honda_sh125i_1798827110616, sh125.heroImageRes)
        assertEquals(R.drawable.img_blueprint_honda_sh125i_1798827111214, sh125.blueprintRes)
        assertNotEquals(genericBlueprint, sh125.blueprintRes)

        val sh350 = ScooterCatalog.findById("honda_sh350i")!!
        assertEquals(ScooterBrand.HONDA, sh350.brand)
        assertEquals("SH350i", sh350.model)
        assertEquals(330, sh350.engineCc)
        assertEquals(9.1, sh350.tankCapacityLiters, 0.01)
        assertEquals("110/70-16", sh350.frontTireSize)
        assertEquals("130/70R16", sh350.rearTireSize)
        assertFalse(sh350.isElectric)
        assertTrue(sh350.isEfi)
        assertTrue(sh350.isLiquidCooled)
        assertTrue(sh350.isDualDiscAbs)
        assertTrue(sh350.isHstc)
        assertTrue(sh350.notes.contains("Michelin City Grip 2"))
        assertTrue(sh350.tirePressureNote.contains("Michelin City Grip 2"))
        assertEquals(R.drawable.img_hero_honda_sh350i_1798827108830, sh350.heroImageRes)
        assertEquals(R.drawable.img_blueprint_honda_sh350i_1798827110819, sh350.blueprintRes)
        assertNotEquals(genericBlueprint, sh350.blueprintRes)
    }
}
