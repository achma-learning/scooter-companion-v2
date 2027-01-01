package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.catalog.GearSuggestionsCatalog
import com.example.data.catalog.ScooterCatalog
import com.example.data.catalog.SuggestionGroup
import com.example.data.dealers.DealerFilterChip
import com.example.data.dealers.MoroccoDealersRepository
import com.example.data.packs.ModelPackHttpResult
import com.example.data.packs.ModelPackManager
import com.example.data.packs.ModelPackSource
import com.example.ui.components.BrandPhilosophiesCatalog
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.extraStringsFor
import com.example.ui.i18n.pass3StringsFor
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Pass3PacksAndDealersTest {

    private fun samplePackJson(modelId: String, brand: String, model: String): String = """
        {
          "model_id": "$modelId",
          "brand": "$brand",
          "model": "$model",
          "version": "1.0.0",
          "updated_at": "2027-01-01",
          "manual_summary": "Official manual summary for $brand $model.",
          "warranty_note": "2 years / 20,000 km Morocco",
          "oil_and_fluids": "IPONE R4000 Scoot 10W-40",
          "tire_and_pressure": "120/70-12 / 130/70-12",
          "fuse_and_battery": "12V 6Ah • 15A main",
          "torque_specs": [
            {"part": "Engine oil drain bolt", "value": "25 N·m"}
          ],
          "maintenance_table": [
            {"interval_km": 300, "task": "Break-in oil change", "details": "Replace engine and gear oil"}
          ],
          "official_urls": [
            {"label": "Culture Moto", "url": "https://culturemoto.ma/points-de-vente/"},
            {"label": "Unsafe HTTP ignored", "url": "http://insecure.example.com/"}
          ]
        }
    """.trimIndent()

    @Test
    fun modelPackManagerDownloadsCachesPrunesOldPacksAndFallsBackOffline() = runBlocking {
        val tempDir = File(System.getProperty("java.io.tmpdir"), "test_model_packs_${System.nanoTime()}")
        try {
            val kymco = ScooterCatalog.findById("kymco_agility_50")!!
            val sym = ScooterCatalog.findById("sym_orbit_2_50")!!

            var fetchCalls = 0
            var online = true
            val manager = ModelPackManager(
                cacheDir = tempDir,
                fetcher = { url ->
                    fetchCalls++
                    if (!online) {
                        ModelPackHttpResult.Failure("Offline")
                    } else if (url.endsWith("/kymco_agility_50.json")) {
                        ModelPackHttpResult.Success(samplePackJson("kymco_agility_50", "KYMCO", "Agility 50"))
                    } else if (url.endsWith("/sym_orbit_2_50.json")) {
                        ModelPackHttpResult.Success(samplePackJson("sym_orbit_2_50", "SYM", "Orbit II 50"))
                    } else {
                        ModelPackHttpResult.Failure("HTTP 404")
                    }
                }
            )

            // 1. Download & cache KYMCO pack
            val first = manager.syncForActiveModel(kymco)
            assertEquals(ModelPackSource.DOWNLOADED_OFFLINE, first.source)
            assertEquals(1, first.torqueSpecs.size)
            assertEquals(1, first.officialUrls.size) // non-HTTPS filtered out
            assertEquals(listOf("kymco_agility_50"), manager.cachedModelIds())
            assertEquals(1, fetchCalls)

            // 2. Subsequent call hits local offline cache with zero network requests
            online = false
            val cachedHit = manager.syncForActiveModel(kymco)
            assertEquals(ModelPackSource.DOWNLOADED_OFFLINE, cachedHit.source)
            assertEquals(1, fetchCalls)

            // 3. Switching to SYM prunes KYMCO pack so only 1 active model is cached
            online = true
            val switched = manager.syncForActiveModel(sym)
            assertEquals(ModelPackSource.DOWNLOADED_OFFLINE, switched.source)
            assertEquals("sym_orbit_2_50", switched.modelId)
            assertEquals(listOf("sym_orbit_2_50"), manager.cachedModelIds())

            // 4. Switching to a model with no remote pack while offline falls back cleanly to catalog
            online = false
            val honda = ScooterCatalog.findById("honda_sh125i")!!
            val fallback = manager.syncForActiveModel(honda)
            assertEquals(ModelPackSource.CATALOG_FALLBACK, fallback.source)
            assertEquals("honda_sh125i", fallback.modelId)
            assertTrue(manager.cachedModelIds().isEmpty())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun modelPackManagerRejectsInvalidAndPathTraversalIds() {
        assertNull(ModelPackManager.sanitizeModelId("../etc/passwd"))
        assertNull(ModelPackManager.sanitizeModelId("kymco/agility"))
        assertNull(ModelPackManager.sanitizeModelId("UPPERCASE_ID"))
        assertNull(ModelPackManager.sanitizeModelId("a"))
        assertEquals("kymco_agility_50", ModelPackManager.sanitizeModelId("kymco_agility_50"))
    }

    @Test
    fun bundledMoroccoDealersDirectoryLoads78DealersAndPrioritizesKymcoAndCfmoto() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val directory = MoroccoDealersRepository.load(context)

        assertEquals(78, directory.totalDealers)
        assertEquals(26, directory.cities.size)
        assertTrue(directory.cities.contains("Casablanca"))
        assertTrue(directory.cities.contains("Marrakech"))

        val kymcoSorted = MoroccoDealersRepository.filterAndSort(
            dealers = directory.dealers,
            prioritizeKymco = true
        )
        assertTrue(kymcoSorted.size >= 5)
        assertTrue(kymcoSorted[0].name.contains("2 Mars", ignoreCase = true))
        assertTrue(kymcoSorted[1].name.contains("El Fida", ignoreCase = true))
        assertTrue(kymcoSorted[2].name.contains("GMC MOB", ignoreCase = true))
        assertTrue(kymcoSorted[3].name.contains("Mot'Art", ignoreCase = true))
        assertTrue(
            kymcoSorted[4].city.equals("Marrakech", ignoreCase = true) &&
                kymcoSorted[4].name.contains("Mob Shop", ignoreCase = true)
        )

        val cfmotoDealers = MoroccoDealersRepository.filterAndSort(
            dealers = directory.dealers,
            chip = DealerFilterChip.CFMOTO,
            prioritizeCfmoto = true
        )
        assertEquals(2, cfmotoDealers.size)
        assertEquals("Casablanca", cfmotoDealers[0].city)
        assertEquals("Marrakech", cfmotoDealers[1].city)
        assertTrue(cfmotoDealers.all { it.isShowroom && it.isWorkshop && it.phones.any { p -> p.contains("66 19 37 04") } })

        val workshops = MoroccoDealersRepository.filterAndSort(
            dealers = directory.dealers,
            chip = DealerFilterChip.WORKSHOP
        )
        assertTrue(workshops.isNotEmpty())
        assertTrue(workshops.all { it.isWorkshop || it.hasBrand("Workshop") })

        val rabatQuery = MoroccoDealersRepository.filterAndSort(
            dealers = directory.dealers,
            selectedCity = "Rabat"
        )
        assertTrue(rabatQuery.isNotEmpty())
        assertTrue(rabatQuery.all { it.city.equals("Rabat", ignoreCase = true) })
    }

    @Test
    fun pass3GearCatalogBrandPhilosophiesAndTrilingualStringsAreComplete() {
        val oilItems = GearSuggestionsCatalog.allSuggestions.filter { it.group == SuggestionGroup.OIL_CARE }
        assertTrue("Expected IPONE oils & care items", oilItems.size >= 8)
        assertNotNull(oilItems.find { it.id == "ipone_r4000_scoot_10w40" && it.suggestedMad == 91.0 })
        assertNotNull(oilItems.find { it.id == "ipone_transcoot_125ml" && it.suggestedMad == 47.0 })

        val nolanConvertible = GearSuggestionsCatalog.allSuggestions.find { it.id == "nolan_n70_2_gt_convertible" }
        assertNotNull(nolanConvertible)
        assertEquals(3167.0, nolanConvertible!!.suggestedMad!!, 0.01)

        val jacket = GearSuggestionsCatalog.allSuggestions.find { it.group == SuggestionGroup.JACKET }!!
        assertTrue(jacket.title.contains("CE"))

        val tires = GearSuggestionsCatalog.allSuggestions.find { it.id == "michelin_city_grip_2" }!!
        assertTrue(tires.priceMadLabel.contains("450"))

        AppLanguage.entries.forEach { lang ->
            val p3 = pass3StringsFor(lang)
            assertTrue(p3.badgeTcs.isNotBlank())
            assertTrue(p3.badgeHstc.isNotBlank())
            assertTrue(p3.evVsThermalTitle.isNotBlank())
            assertTrue(p3.evVsThermalFmt("3.2", "36").contains("3.2"))
            assertTrue(p3.evStorageRuleTitle.isNotBlank())
            assertTrue(p3.evStorageRuleBody.isNotBlank())
            assertTrue(p3.dealersCfmotoPriorityNote.isNotBlank())
            assertTrue(p3.dealersTitle.isNotBlank())
            assertTrue(p3.dealersViewAllOnlineBtn.isNotBlank())
            assertTrue(p3.modelPackTitle.isNotBlank())
            assertTrue(p3.brandPhilSheetTitle.isNotBlank())

            val extra = extraStringsFor(lang)
            assertFalse(extra.suggestionGroupLabels[SuggestionGroup.OIL_CARE].isNullOrBlank())

            val brands = BrandPhilosophiesCatalog.entriesFor(lang)
            assertEquals(5, brands.size)
            assertEquals(
                listOf("bmw_motorrad", "yamaha", "honda", "kymco", "sym"),
                brands.map { it.id }
            )
            assertTrue(brands.all { it.engineeringDna.isNotBlank() && it.longevityHabit.isNotBlank() })
        }
    }

    @Test
    fun yamaha50ccEvAndCfmotoOfflineModelPacksParseCleanly() {
        val repoRoot = listOf(File("."), File(".."))
            .firstOrNull { File(it, "packs/index.json").isFile }
            ?: return

        listOf("yamaha_neos_50", "yamaha_aerox_50").forEach { id ->
            val packFile = File(repoRoot, "packs/models/$id.json")
            assertTrue("Expected pack file ${packFile.path}", packFile.isFile)
            val parsed = ModelPackManager.parsePackJson(packFile.readText(), expectedModelId = id)
            assertNotNull("Failed to parse $id pack", parsed)
            parsed!!
            assertEquals("Yamaha", parsed.brand)
            assertTrue(parsed.torqueSpecs.isNotEmpty())
            assertTrue(parsed.maintenanceTable.any { it.task.contains("Coolant", ignoreCase = true) })
            assertTrue(parsed.officialUrls.all { it.url.startsWith("https://") })
        }

        listOf("yadea_e8s", "yadea_g5", "tailg_d3000").forEach { id ->
            val packFile = File(repoRoot, "packs/models/$id.json")
            assertTrue("Expected EV pack file ${packFile.path}", packFile.isFile)
            val parsed = ModelPackManager.parsePackJson(packFile.readText(), expectedModelId = id)
            assertNotNull("Failed to parse $id pack", parsed)
            parsed!!
            assertTrue(parsed.torqueSpecs.isNotEmpty())
            assertTrue(parsed.maintenanceTable.isNotEmpty())
            assertTrue(parsed.officialUrls.all { it.url.startsWith("https://") })
        }

        val cfmotoPackFile = File(repoRoot, "packs/models/cfmoto_150_aura.json")
        assertTrue("Expected CFMOTO pack file", cfmotoPackFile.isFile)
        val cfmotoParsed = ModelPackManager.parsePackJson(cfmotoPackFile.readText(), expectedModelId = "cfmoto_150_aura")!!
        assertEquals("CFMOTO", cfmotoParsed.brand)
        assertEquals("150 AURA", cfmotoParsed.model)
        assertTrue(cfmotoParsed.manualSummary.contains("149.5"))
        assertTrue(cfmotoParsed.officialUrls.any { it.url == "https://cfmoto.ma/modeles/motocycle/scooter/150-aura" })

        val indexJson = File(repoRoot, "packs/index.json").readText()
        listOf("honda_sh125i", "honda_sh350i").forEach { id ->
            val packFile = File(repoRoot, "packs/models/$id.json")
            assertTrue("Expected Honda pack file ${packFile.path}", packFile.isFile)
            val parsed = ModelPackManager.parsePackJson(packFile.readText(), expectedModelId = id)
            assertNotNull("Failed to parse $id pack", parsed)
            parsed!!
            assertEquals("Honda", parsed.brand)
            assertTrue(parsed.torqueSpecs.isNotEmpty())
            assertTrue(parsed.maintenanceTable.isNotEmpty())
            assertTrue(parsed.officialUrls.isNotEmpty())
            assertTrue(parsed.officialUrls.all { it.url.startsWith("https://") })
            assertTrue("Expected $id in packs/index.json", indexJson.contains("\"$id\""))
        }
    }
}
