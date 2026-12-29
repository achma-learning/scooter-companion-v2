package com.example.data.catalog

import com.example.data.local.ExpenseCategory

const val CULTURE_MOTO_GIVI_URL = "https://culturemoto.ma/product-category/givi/top-cases-valises-laterales/"
const val CULTURE_MOTO_NOLAN_JET_URL = "https://culturemoto.ma/product-category/nolan/casques-jet/"
const val CULTURE_MOTO_MARRAKECH_MAPS_URL = "https://maps.app.goo.gl/4eoA1mM7WrhLiVW46"

data class CultureMotoPhone(
    val display: String,
    val dialNumber: String,
    val label: String,
    val isMobile: Boolean = false
)

/**
 * Verified contact & appointment (rendez-vous) details from the official
 * Culture Moto / Mob Shop Marrakech business card.
 */
object CultureMotoInfo {
    const val BRAND_TITLE = "Culture Moto"
    const val SHOWROOM_NAME = "Mob Shop"
    const val TAGLINE = "Solution 100% Moto"
    const val CITY_LABEL = "Showroom Marrakech"
    const val ADDRESS = "01 Bd Prince Moulay Abdellah, Marrakech"
    const val EMAIL = "srrak@mobshop.ma"
    const val MAPS_URL = CULTURE_MOTO_MARRAKECH_MAPS_URL
    const val GIVI_URL = CULTURE_MOTO_GIVI_URL

    val partnerBrands: List<String> = listOf(
        "YADEA",
        "KYMCO",
        "IPONE",
        "GIVI",
        "NOLAN MAROC"
    )

    val phones: List<CultureMotoPhone> = listOf(
        CultureMotoPhone(
            display = "05 24 44 99 16",
            dialNumber = "0524449916",
            label = "Landline • Workshop & RDV",
            isMobile = false
        ),
        CultureMotoPhone(
            display = "05 24 44 99 14",
            dialNumber = "0524449914",
            label = "Landline • Showroom",
            isMobile = false
        ),
        CultureMotoPhone(
            display = "06 61 93 41 54",
            dialNumber = "0661934154",
            label = "Mobile • Direct RDV",
            isMobile = true
        )
    )
}

enum class SuggestionGroup(val label: String) {
    TOP_CASE("Top Cases"),
    HELMET("Helmet"),
    GLOVES("Gloves"),
    JACKET("Jacket"),
    TIRES("Tires")
}

data class GearSuggestion(
    val id: String,
    val group: SuggestionGroup,
    val title: String,
    val badge: String?,
    val isHighlighted: Boolean = false,
    val priceUsdLabel: String,
    val priceMadLabel: String,
    val suggestedUsd: Double?,
    val suggestedMad: Double?,
    val highlights: List<String>,
    val description: String,
    val expenseCategory: ExpenseCategory,
    val storeLabel: String? = null,
    val storeUrl: String? = null
)

/**
 * Curated scooter gear & upgrade recommendations for fellow riders (all models).
 */
object GearSuggestionsCatalog {

    val allSuggestions: List<GearSuggestion> = listOf(
        // --- Top Cases (Size Guide + GIVI Culture Moto Morocco catalog) ---
        GearSuggestion(
            id = "top_case_29l",
            group = SuggestionGroup.TOP_CASE,
            title = "29 L Top Case (Size Guide)",
            badge = "Compact",
            isHighlighted = false,
            priceUsdLabel = "~$ 70",
            priceMadLabel = "~700 MAD",
            suggestedUsd = 70.0,
            suggestedMad = 700.0,
            highlights = listOf("29 Liters", "Compact city size"),
            description = "A smaller, lighter box that easily fits daily essentials without feeling bulky in tight urban traffic.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_URL
        ),
        GearSuggestion(
            id = "top_case_33l",
            group = SuggestionGroup.TOP_CASE,
            title = "33 L Top Case (Size Guide)",
            badge = "Sweet Spot",
            isHighlighted = true,
            priceUsdLabel = "~$ 100",
            priceMadLabel = "~1,000 MAD",
            suggestedUsd = 100.0,
            suggestedMad = 1000.0,
            highlights = listOf("33 Liters", "Optimal choice"),
            description = "The sweet spot for everyday commuting — very optimal balance of storage capacity, aerodynamics, and scooter balance.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_URL
        ),
        GearSuggestion(
            id = "top_case_36l",
            group = SuggestionGroup.TOP_CASE,
            title = "36 L Top Case (Size Guide)",
            badge = "Large",
            isHighlighted = false,
            priceUsdLabel = "~$ 140",
            priceMadLabel = "~1,400 MAD",
            suggestedUsd = 140.0,
            suggestedMad = 1400.0,
            highlights = listOf("36 Liters", "Spacious"),
            description = "A bit larger, yet very suitable when you regularly carry extra gear, groceries, or a bigger helmet.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_URL
        ),
        GearSuggestion(
            id = "givi_micro2_30l",
            group = SuggestionGroup.TOP_CASE,
            title = "GIVI 30 L Micro 2",
            badge = "GIVI",
            isHighlighted = false,
            priceUsdLabel = "~$ 65",
            priceMadLabel = "650 MAD",
            suggestedUsd = 65.0,
            suggestedMad = 650.0,
            highlights = listOf("30 Liters", "GIVI Italy", "City size"),
            description = "Reliable compact GIVI 30 L top case listed on Culture Moto. Great fit for 50cc–125cc daily city commuting.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "View GIVI",
            storeUrl = CULTURE_MOTO_GIVI_URL
        ),
        GearSuggestion(
            id = "givi_top_case_36l",
            group = SuggestionGroup.TOP_CASE,
            title = "GIVI 36 L Top Case",
            badge = "GIVI • Popular",
            isHighlighted = true,
            priceUsdLabel = "~$ 135",
            priceMadLabel = "1,350 MAD",
            suggestedUsd = 135.0,
            suggestedMad = 1350.0,
            highlights = listOf("36 Liters", "Red / Smoked reflectors"),
            description = "Mid-size GIVI top case (available with red or smoked clear reflectors) on Culture Moto. Fits a helmet plus daily gear cleanly.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "View GIVI",
            storeUrl = CULTURE_MOTO_GIVI_URL
        ),
        GearSuggestion(
            id = "givi_monolock_45l",
            group = SuggestionGroup.TOP_CASE,
            title = "GIVI 45 L Monolock / V45 Arena",
            badge = "GIVI • XL",
            isHighlighted = false,
            priceUsdLabel = "~$ 200–220",
            priceMadLabel = "2,000–2,200 MAD",
            suggestedUsd = 200.0,
            suggestedMad = 2000.0,
            highlights = listOf("45 Liters", "Monolock", "Touring"),
            description = "Large touring-ready GIVI 45 L top case (V45 Arena Tech ~2,200 MAD; Riviera 46 L ~2,000 MAD). Check your rear rack max load limit (e.g. 5 kg on small scooters).",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "View GIVI",
            storeUrl = CULTURE_MOTO_GIVI_URL
        ),

        // --- Helmet ---
        GearSuggestion(
            id = "jet_helmet_double_visor",
            group = SuggestionGroup.HELMET,
            title = "Jet Helmet (Double Visor)",
            badge = "ECE 22.06",
            isHighlighted = true,
            priceUsdLabel = "~$ 20–200",
            priceMadLabel = "200–2,000 MAD",
            suggestedUsd = null,
            suggestedMad = null,
            highlights = listOf("ECE 22.06 certified", "External + internal visor", "Starting pick"),
            description = "The ideal starting point for everyday city scooter riding: pick a jet helmet with both an external clear visor and an internal sun visor, certified to the current ECE 22.06 standard. Higher prices bring stronger shells, cleaner visor optics, and better ventilation.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_NOLAN_JET_URL
        ),
        GearSuggestion(
            id = "nolan_n40_5_06_034",
            group = SuggestionGroup.HELMET,
            title = "Nolan N40-5 06 Crosswalk (034)",
            badge = "ECE 22.06 • Jet",
            isHighlighted = true,
            priceUsdLabel = "~$ 250",
            priceMadLabel = "2,500 MAD",
            suggestedUsd = 250.0,
            suggestedMad = 2500.0,
            highlights = listOf("Lexan shell", "VPS sun visor", "N-Com ready"),
            description = "Italian benchmark urban jet helmet at Culture Moto Marrakech. Key features to look for on any helmet: ECE 22.06 certification, durable Lexan polycarbonate shell, ultra-wide visor + drop-down VPS sun visor, AirBooster vents, sun peak, and washable Clima Comfort liner.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_NOLAN_JET_URL
        ),
        GearSuggestion(
            id = "nolan_n40_5_06_035",
            group = SuggestionGroup.HELMET,
            title = "Nolan N40-5 06 Crosswalk (035)",
            badge = "ECE 22.06 • Jet",
            isHighlighted = false,
            priceUsdLabel = "~$ 250",
            priceMadLabel = "2,500 MAD",
            suggestedUsd = 250.0,
            suggestedMad = 2500.0,
            highlights = listOf("AirBooster vents", "Wide clear visor", "Spare visors (~104 MAD)"),
            description = "Second colorway of Nolan's N40-5 06 Crosswalk jet helmet at Culture Moto. Easy to live with long-term thanks to strong local parts availability (clear spare visor ~104 MAD), intercom (N-Com) readiness, and full removable lining.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_NOLAN_JET_URL
        ),
        GearSuggestion(
            id = "nolan_n120_1_modular",
            group = SuggestionGroup.HELMET,
            title = "Nolan N120-1 (Flip-Back Modular)",
            badge = "ECE 22.06 P/J",
            isHighlighted = false,
            priceUsdLabel = "~$ 390–450",
            priceMadLabel = "3,900–4,500 MAD",
            suggestedUsd = 390.0,
            suggestedMad = 3900.0,
            highlights = listOf("180° flip-back", "P/J dual cert", "Future upgrade"),
            description = "Premium future upgrade stocked at Culture Moto (Classico/Omocromo/Lineo ~3,900 MAD; Subway N-Com ~4,500 MAD). Chin bar flips 180° backward so weight stays balanced in open mode; ECE 22.06 P/J certified for both open & closed riding, with VPS sun visor and Pinlock readiness.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_NOLAN_JET_URL
        ),
        GearSuggestion(
            id = "ls2_advant_modular",
            group = SuggestionGroup.HELMET,
            title = "LS2 Advant (FF906) Modular",
            badge = "Popular in Morocco",
            isHighlighted = false,
            priceUsdLabel = "~$ 280–350+",
            priceMadLabel = "2,800–3,500+ MAD",
            suggestedUsd = null,
            suggestedMad = null,
            highlights = listOf("180° chin bar", "KPA shell • P/J", "Pinlock ready"),
            description = "Morocco's most popular modular brand & model for riders stepping up from a jet helmet. Combines ECE 22.06 P/J dual certification, lightweight KPA shell, 180° rotating chin bar, internal sun visor, Pinlock anti-fog support, and Emergency Release cheek pads.",
            expenseCategory = ExpenseCategory.GEAR
        ),

        // --- Gloves ---
        GearSuggestion(
            id = "riding_gloves_duo",
            group = SuggestionGroup.GLOVES,
            title = "Two-Pair Glove Setup",
            badge = "All-Season + Winter",
            isHighlighted = false,
            priceUsdLabel = "Varies",
            priceMadLabel = "Varies",
            suggestedUsd = null,
            suggestedMad = null,
            highlights = listOf("General riding pair", "Winter insulated pair"),
            description = "Carry two dedicated pairs: lightweight protective gloves for general daily riding and insulated, weather-resistant gloves specifically for cold winter mornings.",
            expenseCategory = ExpenseCategory.GEAR
        ),

        // --- Jacket ---
        GearSuggestion(
            id = "riding_jacket_weatherproof",
            group = SuggestionGroup.JACKET,
            title = "Windproof & Waterproof Jacket",
            badge = "LS2 • Alpinestars",
            isHighlighted = false,
            priceUsdLabel = "Varies",
            priceMadLabel = "Varies",
            suggestedUsd = null,
            suggestedMad = null,
            highlights = listOf("Windproof", "Waterproof", "Long-ride ready"),
            description = "For longer rides and changing weather, invest in a windproof and waterproof armored riding jacket. Proven brands to look for include LS2 and Alpinestars.",
            expenseCategory = ExpenseCategory.GEAR
        ),

        // --- Tires ---
        GearSuggestion(
            id = "michelin_city_grip_2",
            group = SuggestionGroup.TIRES,
            title = "Michelin City Grip 2",
            badge = "Wet & Winter Grip",
            isHighlighted = true,
            priceUsdLabel = "Varies by size",
            priceMadLabel = "Varies by size",
            suggestedUsd = null,
            suggestedMad = null,
            highlights = listOf("Strong cornering", "Wet surface grip", "Winter confident"),
            description = "Widely trusted scooter tires known for predictable traction in all corners — especially during winter weather and on wet, slippery city roads.",
            expenseCategory = ExpenseCategory.TIRES
        )
    )
}
