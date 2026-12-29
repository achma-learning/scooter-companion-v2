package com.example.data.fuel

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class ParsedCountryPrices(
    val petrolUsdPerLiter: Double? = null,
    val dieselUsdPerLiter: Double? = null,
    val evUsdPerKwh: Double? = null,
    val dataDate: String? = null
)

data class LiveFuelPriceResult(
    val country: CountryOption,
    val priceUsdPerLiter: Double,
    val priceLocalPerLiter: Double,
    val dieselUsdPerLiter: Double? = null,
    val evUsdPerKwh: Double? = null,
    val currencyCode: String,
    val fxRateToLocal: Double,
    val dataDate: String? = null,
    val fetchedAtMillis: Long,
    val sourceUrl: String
)

sealed interface FuelPriceFetchOutcome {
    data class Success(val result: LiveFuelPriceResult) : FuelPriceFetchOutcome
    data class Failure(val message: String, val mapUrl: String = DailyFuelsService.MAP_URL) : FuelPriceFetchOutcome
}

class DailyFuelsService {

    companion object {
        const val MAP_URL = "https://dailyfuels.com/gasoline-prices-map/"
        const val FX_URL = "https://open.er-api.com/v6/latest/USD"
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"
        private const val CONNECT_TIMEOUT_MS = 10_000
        private const val READ_TIMEOUT_MS = 12_000
    }

    @Volatile
    private var cachedFxRates: Map<String, Double> = emptyMap()

    @Volatile
    private var cachedFxTimestamp: Long = 0L

    suspend fun fetchFuelPrice(
        country: CountryOption,
        targetCurrencyCode: String
    ): FuelPriceFetchOutcome = withContext(Dispatchers.IO) {
        try {
            val candidateUrls = listOf(
                country.dailyFuelsUrl,
                MAP_URL
            )

            var parsed: ParsedCountryPrices? = null
            var matchedUrl = country.dailyFuelsUrl
            var lastError: String? = null

            for (url in candidateUrls) {
                try {
                    val body = httpGet(url)
                    val candidate = if (url == MAP_URL) {
                        val mapPrice = parsePriceFromMapPage(body, country)
                        if (mapPrice != null) ParsedCountryPrices(petrolUsdPerLiter = mapPrice) else null
                    } else {
                        parseCountryPage(body, country)
                    }
                    if (candidate?.petrolUsdPerLiter != null && candidate.petrolUsdPerLiter in 0.005..15.0) {
                        parsed = candidate
                        matchedUrl = url
                        break
                    }
                } catch (e: Exception) {
                    lastError = e.message
                }
            }

            val petrolUsd = parsed?.petrolUsdPerLiter
            if (parsed == null || petrolUsd == null) {
                val reason = if (!lastError.isNullOrBlank()) {
                    "Could not reach dailyfuels.com ($lastError). Check your connection or open the country page."
                } else {
                    "Could not read ${country.name}'s current price from dailyfuels.com. Tap Open to check directly."
                }
                return@withContext FuelPriceFetchOutcome.Failure(reason, country.dailyFuelsUrl)
            }

            val fxRate = if (targetCurrencyCode.equals("USD", ignoreCase = true)) {
                1.0
            } else {
                fetchUsdExchangeRate(targetCurrencyCode) ?: return@withContext FuelPriceFetchOutcome.Failure(
                    "Fetched USD ${String.format(Locale.US, "%.3f", petrolUsd)} / L, but could not load $targetCurrencyCode exchange rate.",
                    matchedUrl
                )
            }

            FuelPriceFetchOutcome.Success(
                LiveFuelPriceResult(
                    country = country,
                    priceUsdPerLiter = petrolUsd,
                    priceLocalPerLiter = petrolUsd * fxRate,
                    dieselUsdPerLiter = parsed.dieselUsdPerLiter,
                    evUsdPerKwh = parsed.evUsdPerKwh,
                    currencyCode = targetCurrencyCode.uppercase(Locale.US),
                    fxRateToLocal = fxRate,
                    dataDate = parsed.dataDate,
                    fetchedAtMillis = System.currentTimeMillis(),
                    sourceUrl = matchedUrl
                )
            )
        } catch (e: Exception) {
            FuelPriceFetchOutcome.Failure(
                "Unable to check fuel price right now. ${e.localizedMessage ?: "No internet connection."}",
                country.dailyFuelsUrl
            )
        }
    }

    suspend fun fetchFxRate(targetCurrencyCode: String): Double? = withContext(Dispatchers.IO) {
        if (targetCurrencyCode.equals("USD", ignoreCase = true)) return@withContext 1.0
        fetchUsdExchangeRate(targetCurrencyCode)
    }

    private fun fetchUsdExchangeRate(currencyCode: String): Double? {
        val code = currencyCode.uppercase(Locale.US)
        val now = System.currentTimeMillis()
        if (cachedFxRates.isNotEmpty() && now - cachedFxTimestamp < 6 * 60 * 60 * 1000L) {
            cachedFxRates[code]?.let { return it }
        }
        return try {
            val raw = httpGet(FX_URL)
            val json = JSONObject(raw)
            val ratesObj = json.optJSONObject("rates") ?: return cachedFxRates[code]
            val map = mutableMapOf<String, Double>()
            val keys = ratesObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k.uppercase(Locale.US)] = ratesObj.optDouble(k)
            }
            cachedFxRates = map
            cachedFxTimestamp = now
            map[code]
        } catch (_: Exception) {
            cachedFxRates[code]
        }
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", USER_AGENT)
            setRequestProperty("Accept", "text/html,application/xhtml+xml,application/json;q=0.9,*/*;q=0.8")
            setRequestProperty("Accept-Language", "en-US,en;q=0.9,fr;q=0.8")
        }
        try {
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            return text
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Parses DailyFuels country HTML using its 3 verified structures in priority order:
     * 1. Inline JS `const USD_PRICES = { petrol: 1.37, diesel: 1.45, ev: 0.114, ... };`
     * 2. Schema.org JSON-LD `<script type="application/ld+json">` (`variableMeasured` + `dateModified`)
     * 3. HTML price table rows (`<td class="td-usd">$1.370</td>` paired with `id="loc-petrol"` / `loc-diesel` / `loc-ev`)
     */
    internal fun parseCountryPage(html: String, country: CountryOption): ParsedCountryPrices {
        var petrol: Double? = null
        var diesel: Double? = null
        var ev: Double? = null
        var dataDate: String? = null

        // Date from updated-date span or JSON-LD dateModified
        Regex("""id=["']updated-date["'][^>]*>([0-9]{4}-[0-9]{2}-[0-9]{2})<""", RegexOption.IGNORE_CASE)
            .find(html)?.groupValues?.getOrNull(1)?.let { dataDate = it }

        // 1. Inline JS `USD_PRICES` object
        val jsBlock = Regex("""const\s+USD_PRICES\s*=\s*\{([^}]*)\}""", RegexOption.DOT_MATCHES_ALL)
            .find(html)?.groupValues?.getOrNull(1)
        if (jsBlock != null) {
            fun extractJsNumber(key: String): Double? {
                val m = Regex("""\b$key\s*:\s*([0-9]+(?:\.[0-9]+)?)""", RegexOption.IGNORE_CASE).find(jsBlock)
                return m?.groupValues?.getOrNull(1)?.toDoubleOrNull()
            }
            petrol = extractJsNumber("petrol")
            diesel = extractJsNumber("diesel")
            ev = extractJsNumber("ev")
        }

        // 2. Schema.org JSON-LD Dataset
        val jsonLdRegex = Regex(
            """<script[^>]*type=["']application/ld\+json["'][^>]*>([\s\S]*?)</script>""",
            RegexOption.IGNORE_CASE
        )
        for (match in jsonLdRegex.findAll(html)) {
            val rawJson = match.groupValues.getOrNull(1)?.trim() ?: continue
            try {
                val obj = JSONObject(rawJson)
                if (dataDate == null) {
                    val modified = obj.optString("dateModified")
                    if (modified.isNotBlank()) dataDate = modified
                }
                val vars = obj.optJSONArray("variableMeasured") ?: continue
                for (i in 0 until vars.length()) {
                    val item = vars.optJSONObject(i) ?: continue
                    val name = item.optString("name").lowercase(Locale.US)
                    val value = item.optDouble("value", Double.NaN)
                    if (value.isNaN() || value <= 0.0) continue
                    when {
                        name.contains("gasoline") || name.contains("petrol") -> if (petrol == null) petrol = value
                        name.contains("diesel") -> if (diesel == null) diesel = value
                        name.contains("electricity") -> if (ev == null) ev = value
                    }
                }
            } catch (_: Exception) {
                // Skip non-Dataset JSON-LD blocks (e.g. FAQPage)
            }
        }

        // 3. HTML price table fallback (exact td-usd paired with loc-petrol / loc-diesel / loc-ev)
        fun extractTableUsd(locId: String): Double? {
            val rowRegex = Regex(
                """<td[^>]*class=["'][^"']*td-usd[^"']*["'][^>]*>\s*\$?\s*([0-9]+(?:\.[0-9]+)?)\s*</td>\s*<td[^>]*id=["']$locId["']""",
                RegexOption.IGNORE_CASE
            )
            return rowRegex.find(html)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        }
        if (petrol == null) petrol = extractTableUsd("loc-petrol")
        if (diesel == null) diesel = extractTableUsd("loc-diesel")
        if (ev == null) ev = extractTableUsd("loc-ev")

        // 4. Last-resort visible text regex for gasoline/essence USD/L
        if (petrol == null) {
            val plain = html
                .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
                .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
                .replace(Regex("<[^>]+>"), " ")
                .replace("&nbsp;", " ")
                .replace(Regex("\\s+"), " ")
            petrol = Regex("""\$\s*([0-9]+(?:\.[0-9]{1,3})?)\s*/\s*(?:L|liter|litre)""", RegexOption.IGNORE_CASE)
                .find(plain)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
                ?: parsePriceFromMapPage(html, country)
        }

        return ParsedCountryPrices(
            petrolUsdPerLiter = petrol,
            dieselUsdPerLiter = diesel,
            evUsdPerKwh = ev,
            dataDate = dataDate
        )
    }

    internal fun parsePriceFromMapPage(html: String, country: CountryOption): Double? {
        val names = buildList {
            add(country.name)
            addAll(country.alternateNames)
            add(country.dailyFuelsSlug.replace('-', ' '))
        }.distinct()

        for (name in names) {
            val esc = Regex.escape(name)
            val jsonPatterns = listOf(
                Regex(""""(?:country|name|title)"\s*:\s*"$esc"[^{}]{0,260}"(?:price|gasoline|petrol|value|usd|price_usd)"\s*:\s*"?\$?([0-9]+(?:\.[0-9]{1,4})?)""", RegexOption.IGNORE_CASE),
                Regex(""""$esc"\s*:\s*\{[^{}]{0,220}"(?:price|gasoline|petrol|value|usd)"\s*:\s*"?\$?([0-9]+(?:\.[0-9]{1,4})?)""", RegexOption.IGNORE_CASE),
                Regex(""""(?:iso|code|id)"\s*:\s*"${Regex.escape(country.code)}"[^{}]{0,260}"(?:price|gasoline|petrol|value|usd|price_usd)"\s*:\s*"?\$?([0-9]+(?:\.[0-9]{1,4})?)""", RegexOption.IGNORE_CASE)
            )
            for (pattern in jsonPatterns) {
                pattern.find(html)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.let { v ->
                    if (v in 0.005..15.0) return v
                }
            }
        }

        val plain = html
            .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&nbsp;", " ")
            .replace(Regex("\\s+"), " ")

        for (name in names) {
            val esc = Regex.escape(name)
            val rowPattern = Regex("""\b$esc\b[^$]{0,120}\$\s*([0-9]+(?:\.[0-9]{1,3})?)""", RegexOption.IGNORE_CASE)
            rowPattern.find(plain)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.let { v ->
                if (v in 0.005..15.0) return v
            }
        }
        return null
    }
}
