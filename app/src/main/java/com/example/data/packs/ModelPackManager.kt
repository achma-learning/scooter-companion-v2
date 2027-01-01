package com.example.data.packs

import android.content.Context
import com.example.data.catalog.ScooterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

enum class ModelPackSource {
    DOWNLOADED_OFFLINE,
    CATALOG_FALLBACK
}

data class ModelPackTorqueSpec(
    val part: String,
    val value: String
)

data class ModelPackMaintenanceRow(
    val intervalKm: Int,
    val task: String,
    val details: String
)

data class ModelPackOfficialUrl(
    val label: String,
    val url: String
)

data class ActiveModelPack(
    val modelId: String,
    val brand: String,
    val model: String,
    val version: String,
    val updatedAt: String,
    val manualSummary: String,
    val warrantyNote: String,
    val oilAndFluids: String,
    val tireAndPressure: String,
    val fuseAndBattery: String,
    val torqueSpecs: List<ModelPackTorqueSpec>,
    val maintenanceTable: List<ModelPackMaintenanceRow>,
    val officialUrls: List<ModelPackOfficialUrl>,
    val source: ModelPackSource
) {
    companion object {
        fun fromCatalogFallback(spec: ScooterSpec): ActiveModelPack {
            val summary = buildString {
                if (spec.isElectric) {
                    append("${spec.shortPowerLabel} electric cyclomoteur (${spec.batteryPackSummary.ifBlank { spec.batterySpec }})")
                    spec.estimatedRangeKm?.let { append(", ~$it km range") }
                    append(". ")
                } else {
                    append("${spec.engineCc} cc • ${spec.cooling} • ${spec.tankCapacityLiters} L tank. ")
                }
                if (spec.notes.isNotBlank()) {
                    append(spec.notes)
                } else if (spec.passportScheduleNote.isNotBlank()) {
                    append(spec.passportScheduleNote)
                }
            }.trim()

            val fluids = if (spec.isElectric) {
                "Zero engine oil / zero gear oil • Brakes: ${spec.brakeFluidSpec}"
            } else {
                "Engine: ${spec.engineOilCapacity} (${spec.engineOilSpec}) • Gear: ${spec.gearOilSpec} • Brakes: ${spec.brakeFluidSpec}"
            }

            val rows = spec.maintenanceGuide.take(6).map { item ->
                ModelPackMaintenanceRow(
                    intervalKm = (item.intervalKm ?: 0.0).toInt(),
                    task = item.title,
                    details = item.details
                )
            }

            val urls = buildList {
                if (spec.brand.name == "SYM") {
                    add(ModelPackOfficialUrl("SYM Maroc — Modèles", "https://symaroc.com/modeles/"))
                } else if (spec.brand.name == "KYMCO") {
                    add(ModelPackOfficialUrl("Culture Moto — KYMCO", "https://culturemoto.ma/marque-kymco/"))
                } else if (spec.brand.name == "YADEA") {
                    add(ModelPackOfficialUrl("Culture Moto — YADEA", "https://culturemoto.ma/marque-yadea/"))
                } else if (spec.brand.name == "YAMAHA") {
                    add(ModelPackOfficialUrl("Yamaha Motor — Support & Manuals", "https://www.yamaha-motor.eu/"))
                } else if (spec.brand.name == "CFMOTO") {
                    add(ModelPackOfficialUrl("CFMOTO Maroc — 150 AURA", "https://cfmoto.ma/modeles/motocycle/scooter/150-aura"))
                } else if (spec.brand.name == "HONDA") {
                    add(ModelPackOfficialUrl("Honda Moto — Gamme Scooters SH", "https://www.honda.fr/motorcycles/range/scooter.html"))
                }
                add(ModelPackOfficialUrl("Culture Moto — Points de Vente", "https://culturemoto.ma/points-de-vente/"))
            }

            return ActiveModelPack(
                modelId = spec.id,
                brand = spec.brand.displayName,
                model = spec.model,
                version = "catalog",
                updatedAt = "built-in",
                manualSummary = summary,
                warrantyNote = spec.passportScheduleNote.ifBlank { spec.sourceLabel },
                oilAndFluids = fluids,
                tireAndPressure = "Front ${spec.frontTireSize} • Rear ${spec.rearTireSize} (${spec.tirePressureNote})",
                fuseAndBattery = listOf(spec.batterySpec, spec.fuseSpec, spec.sparkPlug.takeIf { !spec.isElectric })
                    .filterNotNull()
                    .filter { it.isNotBlank() }
                    .joinToString(" • "),
                torqueSpecs = emptyList(),
                maintenanceTable = rows,
                officialUrls = urls,
                source = ModelPackSource.CATALOG_FALLBACK
            )
        }
    }
}

data class ActiveModelPackState(
    val isSyncing: Boolean = false,
    val pack: ActiveModelPack? = null,
    val lastError: String? = null
)

sealed interface ModelPackHttpResult {
    data class Success(val body: String) : ModelPackHttpResult
    data class Failure(val reason: String) : ModelPackHttpResult
}

/**
 * On-demand offline model pack manager.
 *
 * Downloads and caches ONLY the currently active scooter's structured JSON manual pack
 * under `filesDir/model_packs/{model_id}.json`. Whenever the rider switches scooter models,
 * every older cached pack is automatically deleted so on-device storage stays minimal.
 * When offline or when a model has no remote pack yet, returns a clean catalog-derived fallback.
 */
class ModelPackManager(
    private val cacheDir: File,
    private val baseUrl: String = DEFAULT_PACKS_BASE_URL,
    private val fetcher: (String) -> ModelPackHttpResult = ::defaultHttpsFetch
) {
    constructor(context: Context) : this(
        cacheDir = File(context.applicationContext.filesDir, PACKS_DIR_NAME)
    )

    /**
     * Ensures ONLY [spec]'s pack is cached on disk, pruning all other model packs first.
     * Uses cached pack immediately when present unless [forceRefresh] is true.
     */
    suspend fun syncForActiveModel(
        spec: ScooterSpec,
        forceRefresh: Boolean = false
    ): ActiveModelPack = withContext(Dispatchers.IO) {
        val safeId = sanitizeModelId(spec.id)
            ?: return@withContext ActiveModelPack.fromCatalogFallback(spec)

        ensureDirExists()
        pruneOtherPacks(keepModelId = safeId)

        val localFile = safePackFile(safeId)
            ?: return@withContext ActiveModelPack.fromCatalogFallback(spec)

        if (!forceRefresh && localFile.isFile) {
            val cached = runCatching { parsePackJson(localFile.readText(), safeId) }.getOrNull()
            if (cached != null) return@withContext cached
        }

        val url = "${baseUrl.trimEnd('/')}/$safeId.json"
        when (val result = fetcher(url)) {
            is ModelPackHttpResult.Success -> {
                val parsed = runCatching { parsePackJson(result.body, safeId) }.getOrNull()
                if (parsed != null) {
                    runCatching {
                        val tmp = File(cacheDir, "$safeId.json.tmp")
                        tmp.writeText(result.body)
                        if (localFile.exists()) localFile.delete()
                        if (!tmp.renameTo(localFile)) {
                            localFile.writeText(result.body)
                            tmp.delete()
                        }
                    }
                    return@withContext parsed
                }
            }
            is ModelPackHttpResult.Failure -> Unit
        }

        // If refresh failed, prefer an existing valid cached copy before falling back to catalog
        if (localFile.isFile) {
            val cached = runCatching { parsePackJson(localFile.readText(), safeId) }.getOrNull()
            if (cached != null) return@withContext cached
        }

        ActiveModelPack.fromCatalogFallback(spec)
    }

    /** Removes all cached model packs except [keepModelId]. Returns number of deleted files. */
    fun pruneOtherPacks(keepModelId: String?): Int {
        if (!cacheDir.exists() || !cacheDir.isDirectory) return 0
        val keepName = keepModelId?.let { "$it.json" }
        var deleted = 0
        cacheDir.listFiles().orEmpty().forEach { file ->
            if (file.isFile && file.name != keepName) {
                if (file.delete()) deleted++
            }
        }
        return deleted
    }

    /** Returns the list of cached model IDs currently stored on disk. */
    fun cachedModelIds(): List<String> {
        if (!cacheDir.exists() || !cacheDir.isDirectory) return emptyList()
        return cacheDir.listFiles()
            .orEmpty()
            .filter { it.isFile && it.name.endsWith(".json") }
            .map { it.name.removeSuffix(".json") }
            .sorted()
    }

    private fun ensureDirExists() {
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
    }

    private fun safePackFile(modelId: String): File? {
        val safeId = sanitizeModelId(modelId) ?: return null
        val target = File(cacheDir, "$safeId.json")
        val canonicalRoot = cacheDir.canonicalFile
        val canonicalTarget = target.canonicalFile
        return if (canonicalTarget.parentFile == canonicalRoot) target else null
    }

    companion object {
        const val PACKS_DIR_NAME = "model_packs"
        const val DEFAULT_PACKS_BASE_URL =
            "https://raw.githubusercontent.com/achma-learning/scooter-companion-v2/main/packs/models"
        private const val MAX_PACK_BYTES = 512 * 1024
        private val VALID_MODEL_ID_REGEX = Regex("^[a-z0-9_\\-]{2,64}$")

        fun sanitizeModelId(rawId: String): String? {
            val trimmed = rawId.trim()
            return if (VALID_MODEL_ID_REGEX.matches(trimmed)) trimmed else null
        }

        fun parsePackJson(rawJson: String, expectedModelId: String? = null): ActiveModelPack? {
            if (rawJson.length > MAX_PACK_BYTES) return null
            val obj = JSONObject(rawJson)
            val modelId = sanitizeModelId(obj.optString("model_id")) ?: return null
            if (expectedModelId != null && modelId != expectedModelId) return null

            val torqueSpecs = buildList {
                val arr = obj.optJSONArray("torque_specs") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val part = item.optString("part").trim()
                    val value = item.optString("value").trim()
                    if (part.isNotEmpty() && value.isNotEmpty()) {
                        add(ModelPackTorqueSpec(part, value))
                    }
                }
            }

            val maintenanceTable = buildList {
                val arr = obj.optJSONArray("maintenance_table") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val interval = item.optInt("interval_km", 0)
                    val task = item.optString("task").trim()
                    val details = item.optString("details").trim()
                    if (interval > 0 && task.isNotEmpty()) {
                        add(ModelPackMaintenanceRow(interval, task, details))
                    }
                }
            }

            val officialUrls = buildList {
                val arr = obj.optJSONArray("official_urls") ?: JSONArray()
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val label = item.optString("label").trim()
                    val url = item.optString("url").trim()
                    if (label.isNotEmpty() && url.startsWith("https://")) {
                        add(ModelPackOfficialUrl(label, url))
                    }
                }
            }

            return ActiveModelPack(
                modelId = modelId,
                brand = obj.optString("brand").trim(),
                model = obj.optString("model").trim(),
                version = obj.optString("version", "1.0.0").trim(),
                updatedAt = obj.optString("updated_at", "").trim(),
                manualSummary = obj.optString("manual_summary").trim(),
                warrantyNote = obj.optString("warranty_note").trim(),
                oilAndFluids = obj.optString("oil_and_fluids").trim(),
                tireAndPressure = obj.optString("tire_and_pressure").trim(),
                fuseAndBattery = obj.optString("fuse_and_battery").trim(),
                torqueSpecs = torqueSpecs,
                maintenanceTable = maintenanceTable,
                officialUrls = officialUrls,
                source = ModelPackSource.DOWNLOADED_OFFLINE
            )
        }

        private fun defaultHttpsFetch(url: String): ModelPackHttpResult {
            if (!url.startsWith("https://")) {
                return ModelPackHttpResult.Failure("Only HTTPS URLs are permitted")
            }
            var conn: HttpURLConnection? = null
            return try {
                conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 6_000
                    readTimeout = 6_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "ScooterCompanionAndroid/2.0")
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    return ModelPackHttpResult.Failure("HTTP $code")
                }
                val bytes = conn.inputStream.use { stream ->
                    val buf = ByteArray(8192)
                    val out = java.io.ByteArrayOutputStream()
                    var total = 0
                    while (true) {
                        val read = stream.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_PACK_BYTES) {
                            return ModelPackHttpResult.Failure("Pack exceeds 512 KB cap")
                        }
                        out.write(buf, 0, read)
                    }
                    out.toByteArray()
                }
                ModelPackHttpResult.Success(String(bytes, Charsets.UTF_8))
            } catch (e: Exception) {
                ModelPackHttpResult.Failure(e.message ?: "Network error")
            } finally {
                conn?.disconnect()
            }
        }
    }
}
