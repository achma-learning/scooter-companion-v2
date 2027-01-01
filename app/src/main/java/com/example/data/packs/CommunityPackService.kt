package com.example.data.packs

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * On-demand community data packs architecture.
 *
 * Morocco ("MA") ships fully bundled offline. Other countries and community-contributed
 * scooter spec packs can be downloaded on demand from the repository's `community-data/`
 * directory and cached locally in `context.filesDir/community_packs/`.
 *
 * Uses standard HttpURLConnection + org.json (zero extra dependencies) and reports real
 * network/HTTP status (including 404 when a remote pack has not been published yet).
 */
enum class PackStatus {
    BUNDLED,
    DOWNLOADED,
    NOT_BUNDLED
}

data class DownloadedPackSection(
    val title: String,
    val body: String
)

data class DownloadedCountryPack(
    val countryCode: String,
    val countryName: String,
    val version: String,
    val updatedAt: String,
    val summary: String,
    val licenceNote: String,
    val emergencyNumbers: List<Pair<String, String>>,
    val sections: List<DownloadedPackSection>,
    val sourceUrl: String,
    val rawFileSizeBytes: Long
)

data class DownloadedScooterPack(
    val scooterId: String,
    val displayName: String,
    val version: String,
    val updatedAt: String,
    val notes: String,
    val sourceUrl: String,
    val rawFileSizeBytes: Long
)

sealed interface PackFetchResult<out T> {
    data class Success<T>(val data: T, val fromManifest: Boolean = false) : PackFetchResult<T>
    data class NotPublishedYet(val packLabel: String, val httpCode: Int) : PackFetchResult<Nothing>
    data class NetworkError(val message: String) : PackFetchResult<Nothing>
}

object CommunityPackService {
    const val REPO_HTML_URL = "https://github.com/achma-learning/scooter-companion-v2"
    const val CONTRIBUTE_PACKS_URL =
        "https://github.com/achma-learning/scooter-companion-v2/tree/main/community-data"

    private const val RAW_BASE_URL =
        "https://raw.githubusercontent.com/achma-learning/scooter-companion-v2/main/community-data"
    private const val CACHE_DIR_NAME = "community_packs"
    private const val COUNTRIES_DIR = "countries"
    private const val SCOOTERS_DIR = "scooters"
    private const val TIMEOUT_MS = 6000
    private const val MAX_JSON_BYTES = 512 * 1024L

    private fun safeKey(raw: String): String =
        raw.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "_")

    private fun cacheDir(context: Context, subDir: String): File {
        val dir = File(File(context.filesDir, CACHE_DIR_NAME), subDir)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun countryFile(context: Context, countryCode: String): File =
        File(cacheDir(context, COUNTRIES_DIR), "${safeKey(countryCode)}.json")

    private fun scooterFile(context: Context, scooterId: String): File =
        File(cacheDir(context, SCOOTERS_DIR), "${safeKey(scooterId)}.json")

    fun statusForCountry(context: Context, countryCode: String): PackStatus {
        val code = countryCode.uppercase()
        if (code == DrivingLicenceCatalog.BUNDLED_COUNTRY_CODE) return PackStatus.BUNDLED
        val f = countryFile(context, code)
        return if (f.exists() && f.length() > 2) PackStatus.DOWNLOADED else PackStatus.NOT_BUNDLED
    }

    fun hasCachedScooterPack(context: Context, scooterId: String): Boolean {
        val f = scooterFile(context, scooterId)
        return f.exists() && f.length() > 2
    }

    fun loadCachedCountryPack(context: Context, countryCode: String): DownloadedCountryPack? {
        val file = countryFile(context, countryCode)
        if (!file.exists()) return null
        return runCatching {
            parseCountryPack(file.readText(), countryCode.uppercase(), file.length())
        }.getOrNull()
    }

    fun loadCachedScooterPack(context: Context, scooterId: String): DownloadedScooterPack? {
        val file = scooterFile(context, scooterId)
        if (!file.exists()) return null
        return runCatching {
            parseScooterPack(file.readText(), scooterId, file.length())
        }.getOrNull()
    }

    fun listCachedPackCount(context: Context): Int {
        val root = File(context.filesDir, CACHE_DIR_NAME)
        if (!root.exists()) return 0
        return root.walkTopDown().count { it.isFile && it.extension == "json" }
    }

    fun clearPackCache(context: Context): Int {
        val root = File(context.filesDir, CACHE_DIR_NAME)
        if (!root.exists()) return 0
        val count = root.walkTopDown().count { it.isFile && it.extension == "json" }
        root.deleteRecursively()
        return count
    }

    suspend fun fetchCountryPack(
        context: Context,
        countryCode: String,
        countryName: String
    ): PackFetchResult<DownloadedCountryPack> = withContext(Dispatchers.IO) {
        val safeCode = safeKey(countryCode)
        val urlStr = "$RAW_BASE_URL/$COUNTRIES_DIR/$safeCode.json"
        when (val res = httpGetString(urlStr)) {
            is HttpGetOutcome.Ok -> {
                try {
                    val pack = parseCountryPack(res.body, countryCode.uppercase(), res.body.toByteArray().size.toLong())
                    countryFile(context, countryCode).writeText(res.body)
                    PackFetchResult.Success(pack)
                } catch (e: Exception) {
                    PackFetchResult.NetworkError(e.message ?: "Invalid country pack JSON")
                }
            }
            is HttpGetOutcome.NotFound -> PackFetchResult.NotPublishedYet(countryName, res.code)
            is HttpGetOutcome.Failure -> PackFetchResult.NetworkError(res.message)
        }
    }

    suspend fun fetchScooterPack(
        context: Context,
        scooterId: String,
        scooterDisplayName: String
    ): PackFetchResult<DownloadedScooterPack> = withContext(Dispatchers.IO) {
        val safeId = safeKey(scooterId)
        val urlStr = "$RAW_BASE_URL/$SCOOTERS_DIR/$safeId.json"
        when (val res = httpGetString(urlStr)) {
            is HttpGetOutcome.Ok -> {
                try {
                    val pack = parseScooterPack(res.body, scooterId, res.body.toByteArray().size.toLong())
                    scooterFile(context, scooterId).writeText(res.body)
                    PackFetchResult.Success(pack)
                } catch (e: Exception) {
                    PackFetchResult.NetworkError(e.message ?: "Invalid scooter pack JSON")
                }
            }
            is HttpGetOutcome.NotFound -> PackFetchResult.NotPublishedYet(scooterDisplayName, res.code)
            is HttpGetOutcome.Failure -> PackFetchResult.NetworkError(res.message)
        }
    }

    private sealed interface HttpGetOutcome {
        data class Ok(val body: String) : HttpGetOutcome
        data class NotFound(val code: Int) : HttpGetOutcome
        data class Failure(val message: String) : HttpGetOutcome
    }

    private fun httpGetString(urlString: String): HttpGetOutcome {
        var conn: HttpURLConnection? = null
        return try {
            val url = URL(urlString)
            if (url.protocol != "https") {
                return HttpGetOutcome.Failure("Only HTTPS pack URLs are allowed")
            }
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                setRequestProperty("User-Agent", "ScooterCompanion-Android")
            }
            val code = conn.responseCode
            when (code) {
                HttpURLConnection.HTTP_OK -> {
                    val length = conn.contentLengthLong
                    if (length > MAX_JSON_BYTES) {
                        return HttpGetOutcome.Failure("Pack exceeds 512 KB safety limit")
                    }
                    val body = conn.inputStream.use { input ->
                        val out = java.io.ByteArrayOutputStream()
                        val buffer = ByteArray(8192)
                        var total = 0
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            total += read
                            if (total > MAX_JSON_BYTES) {
                                return HttpGetOutcome.Failure("Pack exceeds 512 KB safety limit")
                            }
                            out.write(buffer, 0, read)
                        }
                        String(out.toByteArray(), Charsets.UTF_8)
                    }
                    HttpGetOutcome.Ok(body)
                }
                HttpURLConnection.HTTP_NOT_FOUND -> HttpGetOutcome.NotFound(code)
                else -> HttpGetOutcome.Failure("HTTP $code")
            }
        } catch (e: Exception) {
            HttpGetOutcome.Failure(e.javaClass.simpleName)
        } finally {
            conn?.disconnect()
        }
    }

    private fun parseCountryPack(jsonText: String, fallbackCode: String, sizeBytes: Long): DownloadedCountryPack {
        val obj = JSONObject(jsonText)
        val emergencyList = mutableListOf<Pair<String, String>>()
        val emArr = obj.optJSONArray("emergency_numbers") ?: JSONArray()
        for (i in 0 until emArr.length()) {
            val item = emArr.optJSONObject(i) ?: continue
            val number = item.optString("number").trim()
            val label = item.optString("label").trim()
            if (number.isNotEmpty() && label.isNotEmpty()) {
                emergencyList.add(number to label)
            }
        }
        val sectionList = mutableListOf<DownloadedPackSection>()
        val secArr = obj.optJSONArray("sections") ?: JSONArray()
        for (i in 0 until secArr.length()) {
            val item = secArr.optJSONObject(i) ?: continue
            val title = item.optString("title").trim()
            val body = item.optString("body").trim()
            if (title.isNotEmpty() && body.isNotEmpty()) {
                sectionList.add(DownloadedPackSection(title = title, body = body))
            }
        }
        return DownloadedCountryPack(
            countryCode = obj.optString("country_code", fallbackCode).uppercase(),
            countryName = obj.optString("country_name", fallbackCode),
            version = obj.optString("version", "1.0"),
            updatedAt = obj.optString("updated_at", ""),
            summary = obj.optString("summary", ""),
            licenceNote = obj.optString("licence_note", ""),
            emergencyNumbers = emergencyList,
            sections = sectionList,
            sourceUrl = obj.optString("source_url", "").takeIf { it.startsWith("https://") }.orEmpty(),
            rawFileSizeBytes = sizeBytes
        )
    }

    private fun parseScooterPack(jsonText: String, fallbackId: String, sizeBytes: Long): DownloadedScooterPack {
        val obj = JSONObject(jsonText)
        return DownloadedScooterPack(
            scooterId = obj.optString("scooter_id", fallbackId),
            displayName = obj.optString("display_name", fallbackId),
            version = obj.optString("version", "1.0"),
            updatedAt = obj.optString("updated_at", ""),
            notes = obj.optString("notes", ""),
            sourceUrl = obj.optString("source_url", "").takeIf { it.startsWith("https://") }.orEmpty(),
            rawFileSizeBytes = sizeBytes
        )
    }
}
