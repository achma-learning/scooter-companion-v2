package com.example.data.dealers

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.Normalizer

enum class DealerFilterChip {
    ALL,
    KYMCO,
    YADEA,
    CFMOTO,
    GIVI,
    WORKSHOP
}

data class MoroccoDealer(
    val name: String,
    val city: String,
    val brands: List<String>,
    val address: String,
    val phones: List<String>,
    val lat: Double?,
    val lng: Double?,
    val isShowroom: Boolean,
    val isWorkshop: Boolean,
    val mapsUrl: String,
    val wazeUrl: String
) {
    val primaryPhone: String? get() = phones.firstOrNull { it.isNotBlank() }

    val primaryDialNumber: String?
        get() = primaryPhone?.filter { it.isDigit() || it == '+' }?.takeIf { it.isNotBlank() }

    fun hasBrand(brand: String): Boolean =
        brands.any { it.equals(brand, ignoreCase = true) }
}

data class MoroccoDealersDirectory(
    val sourceUrl: String,
    val updatedAt: String,
    val cities: List<String>,
    val dealers: List<MoroccoDealer>
) {
    val totalDealers: Int get() = dealers.size
}

object MoroccoDealersRepository {
    const val ASSET_PATH = "dealers/morocco_points_de_vente.json"
    const val ONLINE_POINTS_DE_VENTE_URL = "https://culturemoto.ma/points-de-vente/"

    @Volatile
    private var cachedDirectory: MoroccoDealersDirectory? = null

    fun load(context: Context): MoroccoDealersDirectory {
        cachedDirectory?.let { return it }
        val loaded = runCatching {
            val raw = context.assets.open(ASSET_PATH).bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseJson(raw)
        }.getOrElse {
            MoroccoDealersDirectory(
                sourceUrl = ONLINE_POINTS_DE_VENTE_URL,
                updatedAt = "",
                cities = emptyList(),
                dealers = emptyList()
            )
        }
        if (loaded.dealers.isNotEmpty()) {
            cachedDirectory = loaded
        }
        return loaded
    }

    fun parseJson(rawJson: String): MoroccoDealersDirectory {
        val root = JSONObject(rawJson)
        val sourceUrl = root.optString("sourceUrl", ONLINE_POINTS_DE_VENTE_URL)
        val updatedAt = root.optString("updatedAt", "")

        val citiesArr = root.optJSONArray("cities") ?: JSONArray()
        val cities = buildList {
            for (i in 0 until citiesArr.length()) {
                val c = citiesArr.optString(i).trim()
                if (c.isNotEmpty()) add(c)
            }
        }

        val dealersArr = root.optJSONArray("dealers") ?: JSONArray()
        val dealers = buildList {
            for (i in 0 until dealersArr.length()) {
                val obj = dealersArr.optJSONObject(i) ?: continue
                val brandsArr = obj.optJSONArray("brands") ?: JSONArray()
                val brands = buildList {
                    for (j in 0 until brandsArr.length()) {
                        val b = brandsArr.optString(j).trim()
                        if (b.isNotEmpty()) add(b)
                    }
                }
                val phonesArr = obj.optJSONArray("phones") ?: JSONArray()
                val phones = buildList {
                    for (j in 0 until phonesArr.length()) {
                        val p = phonesArr.optString(j).trim()
                        if (p.isNotEmpty()) add(p)
                    }
                }
                val lat = if (obj.isNull("lat")) null else obj.optDouble("lat").takeIf { !it.isNaN() }
                val lng = if (obj.isNull("lng")) null else obj.optDouble("lng").takeIf { !it.isNaN() }
                add(
                    MoroccoDealer(
                        name = obj.optString("name").trim(),
                        city = obj.optString("city").trim(),
                        brands = brands,
                        address = obj.optString("address").trim(),
                        phones = phones,
                        lat = lat,
                        lng = lng,
                        isShowroom = obj.optBoolean("isShowroom", false),
                        isWorkshop = obj.optBoolean("isWorkshop", false),
                        mapsUrl = obj.optString("mapsUrl").trim(),
                        wazeUrl = obj.optString("wazeUrl").trim()
                    )
                )
            }
        }

        val finalCities = if (cities.isNotEmpty()) cities else dealers.map { it.city }.distinct().sorted()
        return MoroccoDealersDirectory(
            sourceUrl = sourceUrl,
            updatedAt = updatedAt,
            cities = finalCities,
            dealers = dealers
        )
    }

    /**
     * Filters and sorts Moroccan dealers & workshops.
     * When [prioritizeKymco] is true (e.g., rider owns a KYMCO), official KYMCO showrooms &
     * workshops are sorted to the top in exact priority order:
     * Casablanca 2 Mars, Casablanca El Fida, GMC MOB, Mot'Art, Marrakech.
     */
    fun filterAndSort(
        dealers: List<MoroccoDealer>,
        query: String = "",
        selectedCity: String? = null,
        chip: DealerFilterChip = DealerFilterChip.ALL,
        prioritizeKymco: Boolean = false,
        prioritizeCfmoto: Boolean = false
    ): List<MoroccoDealer> {
        val normQuery = normalizeForSearch(query)

        val filtered = dealers.filter { dealer ->
            val cityOk = selectedCity.isNullOrBlank() || dealer.city.equals(selectedCity, ignoreCase = true)
            val chipOk = when (chip) {
                DealerFilterChip.ALL -> true
                DealerFilterChip.KYMCO -> dealer.hasBrand("Kymco")
                DealerFilterChip.YADEA -> dealer.hasBrand("Yadea")
                DealerFilterChip.CFMOTO -> dealer.hasBrand("CFMOTO")
                DealerFilterChip.GIVI -> dealer.hasBrand("Givi")
                DealerFilterChip.WORKSHOP -> dealer.isWorkshop || dealer.hasBrand("Workshop")
            }
            val queryOk = normQuery.isEmpty() ||
                normalizeForSearch(dealer.name).contains(normQuery) ||
                normalizeForSearch(dealer.city).contains(normQuery) ||
                normalizeForSearch(dealer.address).contains(normQuery) ||
                dealer.brands.any { normalizeForSearch(it).contains(normQuery) }
            cityOk && chipOk && queryOk
        }

        return filtered.sortedWith(
            compareBy<MoroccoDealer> { dealer ->
                when {
                    prioritizeCfmoto -> cfmotoPriorityRank(dealer)
                    prioritizeKymco -> kymcoPriorityRank(dealer)
                    else -> generalPriorityRank(dealer)
                }
            }.thenBy { it.city.lowercase() }.thenBy { it.name.lowercase() }
        )
    }

    private fun cfmotoPriorityRank(dealer: MoroccoDealer): Int {
        val n = normalizeForSearch(dealer.name)
        return when {
            dealer.hasBrand("CFMOTO") && normalizeForSearch(dealer.city).contains("casablanca") -> 0
            dealer.hasBrand("CFMOTO") && normalizeForSearch(dealer.city).contains("marrakech") -> 1
            dealer.hasBrand("CFMOTO") -> 2
            n.contains("cfmoto") -> 3
            dealer.isShowroom -> 4
            dealer.isWorkshop -> 5
            else -> 6
        }
    }

    private fun kymcoPriorityRank(dealer: MoroccoDealer): Int {
        val n = normalizeForSearch(dealer.name)
        return when {
            n.contains("casablanca 2 mars") -> 0
            n.contains("casablanca el fida") -> 1
            n.contains("gmc mob") -> 2
            n.contains("mot'art") || n.contains("motart") -> 3
            n.contains("mob shop") && normalizeForSearch(dealer.city).contains("marrakech") -> 4
            dealer.isShowroom || dealer.isWorkshop -> 5
            dealer.hasBrand("Kymco") -> 6
            else -> 7
        }
    }

    private fun generalPriorityRank(dealer: MoroccoDealer): Int = when {
        dealer.isShowroom -> 0
        dealer.isWorkshop -> 1
        else -> 2
    }

    private fun normalizeForSearch(text: String): String {
        val stripped = Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
        return stripped.lowercase()
    }
}
