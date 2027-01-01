package com.example.data.catalog

import com.example.data.local.ExpenseCategory

const val CULTURE_MOTO_GIVI_URL = "https://culturemoto.ma/product-category/givi/top-cases-valises-laterales/"
const val CULTURE_MOTO_NOLAN_JET_URL = "https://culturemoto.ma/product-category/nolan/casques-jet/"
const val CULTURE_MOTO_IPONE_URL = "https://culturemoto.ma/marque-ipone/"
const val CULTURE_MOTO_MARRAKECH_MAPS_URL = "https://maps.app.goo.gl/4eoA1mM7WrhLiVW46"

const val CULTURE_MOTO_GIVI_30L_URL = "https://culturemoto.ma/product/bk-top-case-30lt-micro2-hinge-2/"
const val CULTURE_MOTO_GIVI_ROLL_33L_URL = "https://culturemoto.ma/product/roll-tail-bag-33lt-2/"
const val CULTURE_MOTO_GIVI_36L_RED_URL = "https://culturemoto.ma/product/topcase-36l-black-red-reflectors/"
const val CULTURE_MOTO_GIVI_36L_SMOKED_URL = "https://culturemoto.ma/product/topcase-36l-transp-metallized-reflector/"
const val CULTURE_MOTO_GIVI_DTX_SCREEN_URL = "https://culturemoto.ma/product/windscreen-kymco-dtx-360/"
const val CULTURE_MOTO_NOLAN_N40_034_URL = "https://culturemoto.ma/product/n40-5-06-crosswalk-n-com-034/"
const val CULTURE_MOTO_NOLAN_N40_035_URL = "https://culturemoto.ma/product/n40-5-06-crosswalk-n-com-035/"
const val CULTURE_MOTO_NOLAN_N70_2_GT_URL = "https://culturemoto.ma/product/n70-2-gt-06-classic-n-com-008-l/"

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
    INTERCOM("Intercom"),
    GLOVES("Gloves"),
    JACKET("Jacket"),
    TIRES("Tires"),
    OIL_CARE("Oils & Care")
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
 * Curated scooter gear, luggage, oils, tires & upgrade recommendations (Morocco / Culture Moto verified).
 */
object GearSuggestionsCatalog {

    val allSuggestions: List<GearSuggestion> = listOf(
        // --- Top Cases & Luggage (Size Guide + GIVI Culture Moto Morocco catalog) ---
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
            title = "33 L Top Case (Urban Sweet Spot)",
            badge = "Sweet Spot",
            isHighlighted = true,
            priceUsdLabel = "~$ 100",
            priceMadLabel = "~1,000 MAD",
            suggestedUsd = 100.0,
            suggestedMad = 1000.0,
            highlights = listOf("33 Liters", "Optimal choice"),
            description = "The urban sweet spot for everyday commuting — optimal balance of helmet storage, aerodynamics, and rear-rack stability on 50cc–125cc scooters.",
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
            title = "GIVI 30 L Monolock (Micro 2)",
            badge = "GIVI • 650 MAD",
            isHighlighted = true,
            priceUsdLabel = "~$ 65",
            priceMadLabel = "650 MAD",
            suggestedUsd = 65.0,
            suggestedMad = 650.0,
            highlights = listOf("30 Liters", "Monolock", "GIVI Italy"),
            description = "Verified compact GIVI 30 L Monolock top case (Micro 2 hinge) stocked at Culture Moto. Ideal lightweight fit for 50cc–125cc city commuting.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_30L_URL
        ),
        GearSuggestion(
            id = "givi_roll_tail_bag_33l",
            group = SuggestionGroup.TOP_CASE,
            title = "GIVI Roll Tail Bag 33 L",
            badge = "GIVI • Waterproof",
            isHighlighted = false,
            priceUsdLabel = "~$ 85",
            priceMadLabel = "850 MAD",
            suggestedUsd = 85.0,
            suggestedMad = 850.0,
            highlights = listOf("33 Liters", "Roll-top", "Soft luggage"),
            description = "Weatherproof 33 L GIVI roll-top tail bag at Culture Moto — straps securely to a passenger seat or rear rack for weekend trips without permanent hard-box bulk.",
            expenseCategory = ExpenseCategory.ACCESSORY,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_ROLL_33L_URL
        ),
        GearSuggestion(
            id = "givi_top_case_36l",
            group = SuggestionGroup.TOP_CASE,
            title = "GIVI 36 L Top Case (Red Reflectors)",
            badge = "GIVI • Popular",
            isHighlighted = true,
            priceUsdLabel = "~$ 135",
            priceMadLabel = "1,350 MAD",
            suggestedUsd = 135.0,
            suggestedMad = 1350.0,
            highlights = listOf("36 Liters", "Red reflectors", "Helmet + gear"),
            description = "Popular mid-size GIVI 36 L black top case with high-visibility red reflectors at Culture Moto. Fits a full-face or jet helmet plus gloves and rain gear.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_36L_RED_URL
        ),
        GearSuggestion(
            id = "givi_top_case_36l_smoked",
            group = SuggestionGroup.TOP_CASE,
            title = "GIVI 36 L Top Case (Smoked Tech)",
            badge = "GIVI • Smoked",
            isHighlighted = false,
            priceUsdLabel = "~$ 135",
            priceMadLabel = "1,350 MAD",
            suggestedUsd = 135.0,
            suggestedMad = 1350.0,
            highlights = listOf("36 Liters", "Smoked reflectors", "Clean look"),
            description = "Smoked/metallized reflector edition of the GIVI 36 L top case at Culture Moto — sleek stealth styling for matte black, grey, or modern maxi-scooters.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_36L_SMOKED_URL
        ),
        GearSuggestion(
            id = "givi_leg_bag_3l",
            group = SuggestionGroup.TOP_CASE,
            title = "GIVI 3 L Rider Leg Bag",
            badge = "GIVI • 480 MAD",
            isHighlighted = false,
            priceUsdLabel = "~$ 48",
            priceMadLabel = "480 MAD",
            suggestedUsd = 48.0,
            suggestedMad = 480.0,
            highlights = listOf("3 Liters", "Quick access", "Papers & phone"),
            description = "Compact 3 L GIVI thigh/leg pouch at Culture Moto for instant access to Carte Grise, insurance attestation, phone, wallet, and toll change.",
            expenseCategory = ExpenseCategory.ACCESSORY,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_URL
        ),
        GearSuggestion(
            id = "givi_cargo_bag_15l",
            group = SuggestionGroup.TOP_CASE,
            title = "GIVI 15 L Waterproof Cargo Bag",
            badge = "GIVI • Waterproof",
            isHighlighted = false,
            priceUsdLabel = "~$ 60",
            priceMadLabel = "600 MAD",
            suggestedUsd = 60.0,
            suggestedMad = 600.0,
            highlights = listOf("15 Liters", "100% waterproof", "Flat floor / rack"),
            description = "15 L waterproof GIVI cargo bag stocked at Culture Moto — fits neatly on a flat footboard or rear rack to keep laptops and documents dry in winter rain.",
            expenseCategory = ExpenseCategory.ACCESSORY,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_URL
        ),
        GearSuggestion(
            id = "givi_high_vis_vest_en1150",
            group = SuggestionGroup.TOP_CASE,
            title = "GIVI High-Vis Safety Vest (EN 1150)",
            badge = "GIVI • EN 1150",
            isHighlighted = false,
            priceUsdLabel = "~$ 72",
            priceMadLabel = "720 MAD",
            suggestedUsd = 72.0,
            suggestedMad = 720.0,
            highlights = listOf("EN 1150 certified", "Night visibility", "Zip fit"),
            description = "Certified EN 1150 GIVI motorcycle high-visibility vest that doesn't flap at speed. Essential for night commuting, fog, and peri-urban roads in Morocco.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_URL
        ),
        GearSuggestion(
            id = "givi_windscreen_kymco_dtx360",
            group = SuggestionGroup.TOP_CASE,
            title = "GIVI Windscreen for KYMCO DTX 360",
            badge = "GIVI • DTX 360",
            isHighlighted = false,
            priceUsdLabel = "~$ 120",
            priceMadLabel = "1,200 MAD",
            suggestedUsd = 120.0,
            suggestedMad = 1200.0,
            highlights = listOf("Touring protection", "KYMCO DTX 360", "Direct fit"),
            description = "Specific GIVI touring windscreen for KYMCO DTX 360 stocked at Culture Moto — cuts wind blast and fatigue on highway commutes.",
            expenseCategory = ExpenseCategory.ACCESSORY,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_GIVI_DTX_SCREEN_URL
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
            storeLabel = "Culture Moto",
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
            id = "ls2_airflow_jet",
            group = SuggestionGroup.HELMET,
            title = "LS2 Airflow (OF562) Jet",
            badge = "Budget Jet • 800 MAD",
            isHighlighted = true,
            priceUsdLabel = "~$ 80",
            priceMadLabel = "800 MAD",
            suggestedUsd = 80.0,
            suggestedMad = 800.0,
            highlights = listOf("ECE certified", "Lightweight HPTT", "Top budget pick"),
            description = "Go-to budget urban jet helmet in Morocco at ~800 MAD. Lightweight HPTT thermoplastic shell (~950 g), scratch-resistant clear visor, twin top airflow vents, quick-release micrometric strap, and removable washable liner — strong everyday value for city commuting.",
            expenseCategory = ExpenseCategory.GEAR
        ),
        GearSuggestion(
            id = "nolan_n40_5_06_034",
            group = SuggestionGroup.HELMET,
            title = "Nolan N40-5 06 Crosswalk N-Com (034)",
            badge = "ECE 22.06 • Jet",
            isHighlighted = true,
            priceUsdLabel = "~$ 250",
            priceMadLabel = "2,500 MAD",
            suggestedUsd = 250.0,
            suggestedMad = 2500.0,
            highlights = listOf("Lexan shell", "VPS sun visor", "N-Com ready"),
            description = "Italian benchmark urban jet helmet at Culture Moto. ECE 22.06 certification, durable Lexan polycarbonate shell, ultra-wide visor + drop-down VPS sun visor, AirBooster vents, sun peak, and washable Clima Comfort liner.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_NOLAN_N40_034_URL
        ),
        GearSuggestion(
            id = "nolan_n40_5_06_035",
            group = SuggestionGroup.HELMET,
            title = "Nolan N40-5 06 Crosswalk N-Com (035)",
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
            storeUrl = CULTURE_MOTO_NOLAN_N40_035_URL
        ),
        GearSuggestion(
            id = "nolan_n70_2_gt_convertible",
            group = SuggestionGroup.HELMET,
            title = "Nolan N70-2 GT 06 Convertible",
            badge = "ECE 22.06 P/J",
            isHighlighted = true,
            priceUsdLabel = "~$ 317",
            priceMadLabel = "3,167 MAD",
            suggestedUsd = 317.0,
            suggestedMad = 3167.0,
            highlights = listOf("6 configurations", "Removable chin guard", "VPS + N-Com"),
            description = "Versatile Italian convertible crossover helmet stocked at Culture Moto (3,167 MAD). Switches between open jet for hot summer city rides and full-face protection with detachable chin guard for highways — ECE 22.06 P/J certified.",
            expenseCategory = ExpenseCategory.GEAR,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_NOLAN_N70_2_GT_URL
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

        // --- Intercom ---
        GearSuggestion(
            id = "intercom_budget_solo",
            group = SuggestionGroup.INTERCOM,
            title = "Budget Bluetooth Headset (Solo / GPS)",
            badge = "Best Value",
            isHighlighted = true,
            priceUsdLabel = "~$ 35–50",
            priceMadLabel = "350–500 MAD",
            suggestedUsd = 40.0,
            suggestedMad = 400.0,
            highlights = listOf("Hands-free GPS", "Bluetooth 5.0+", "Water-resistant"),
            description = "Affordable helmet Bluetooth headset for solo city commuters. Delivers turn-by-turn GPS audio, hands-free phone calls, and music inside your helmet so both hands stay on the handlebars and you avoid handheld-phone fines.",
            expenseCategory = ExpenseCategory.GEAR
        ),
        GearSuggestion(
            id = "intercom_mid_duo",
            group = SuggestionGroup.INTERCOM,
            title = "Rider & Passenger Intercom (BT 5.1)",
            badge = "2-Way Duo",
            isHighlighted = true,
            priceUsdLabel = "~$ 65–90",
            priceMadLabel = "650–900 MAD",
            suggestedUsd = 75.0,
            suggestedMad = 750.0,
            highlights = listOf("Rider + passenger", "Noise cancellation", "8–12h battery"),
            description = "Clear 2-way Bluetooth intercom for talking with a passenger or a second scooter rider up to 500–800 m. Features CVC/DSP wind-noise reduction, glove-friendly physical buttons, and USB-C fast charging.",
            expenseCategory = ExpenseCategory.GEAR
        ),
        GearSuggestion(
            id = "intercom_premium_mesh",
            group = SuggestionGroup.INTERCOM,
            title = "Premium Mesh / N-Com Intercom",
            badge = "Cardo • Sena • N-Com",
            isHighlighted = false,
            priceUsdLabel = "~$ 130–250+",
            priceMadLabel = "1,300–2,500+ MAD",
            suggestedUsd = 150.0,
            suggestedMad = 1500.0,
            highlights = listOf("Mesh group chat", "HD speakers", "IP67 waterproof"),
            description = "Top-tier communication systems (Cardo Spirit/Freecom, Sena, or Nolan N-Com) built for highway touring and group rides. Offers seamless helmet integration, waterproof IP67 housing, HD speakers, and natural voice commands.",
            expenseCategory = ExpenseCategory.GEAR
        ),

        // --- Gloves ---
        GearSuggestion(
            id = "riding_gloves_duo",
            group = SuggestionGroup.GLOVES,
            title = "Two-Pair Glove Setup",
            badge = "All-Season + Winter",
            isHighlighted = false,
            priceUsdLabel = "~$ 25–60",
            priceMadLabel = "250–600 MAD",
            suggestedUsd = 35.0,
            suggestedMad = 350.0,
            highlights = listOf("CE knuckle guard", "Summer mesh pair", "Winter insulated pair"),
            description = "Carry two dedicated CE-certified pairs: breathable summer gloves for hot Moroccan afternoons and windproof insulated gloves for cold winter mornings.",
            expenseCategory = ExpenseCategory.GEAR
        ),

        // --- Jacket ---
        GearSuggestion(
            id = "riding_jacket_weatherproof",
            group = SuggestionGroup.JACKET,
            title = "CE Motorcycle Jacket (All-Season / Mesh)",
            badge = "CE Level 1/2",
            isHighlighted = true,
            priceUsdLabel = "~$ 120–250",
            priceMadLabel = "1,200–2,500 MAD",
            suggestedUsd = 160.0,
            suggestedMad = 1600.0,
            highlights = listOf("CE shoulder & elbow armor", "Back protector pocket", "Ventilated mesh / textile"),
            description = "Essential abrasion and impact protection for Morocco's roads (~1,200–2,500 MAD). Choose an EN 17092 rated textile or ventilated summer mesh jacket with CE Level 1/2 shoulder & elbow protectors, a back protector pocket, and a removable thermal/rain liner (LS2, Furygan, Alpinestars, Ixon).",
            expenseCategory = ExpenseCategory.GEAR
        ),

        // --- Tires ---
        GearSuggestion(
            id = "michelin_city_grip_2",
            group = SuggestionGroup.TIRES,
            title = "Michelin City Grip 2",
            badge = "Wet & Winter Benchmark",
            isHighlighted = true,
            priceUsdLabel = "~$ 45–65 / tire",
            priceMadLabel = "450–650 MAD / tire",
            suggestedUsd = 55.0,
            suggestedMad = 550.0,
            highlights = listOf("Silica wet-grip compound", "Shark-tooth sipes", "12\" / 13\" / 14\" / 16\""),
            description = "Morocco's benchmark scooter tire upgrade (~450–650 MAD per tire across 12\", 13\", 14\", and 16\" sizes). Silica-based compound with shark-tooth sipes delivers dramatically shorter wet braking distances on polished urban asphalt, white paint lines, and winter rain.",
            expenseCategory = ExpenseCategory.TIRES
        ),

        // --- IPONE Oils & Care (Culture Moto Morocco Official Partner) ---
        GearSuggestion(
            id = "ipone_r4000_scoot_10w40",
            group = SuggestionGroup.OIL_CARE,
            title = "IPONE R4000 Scoot 10W-40 (1 L)",
            badge = "IPONE • 91 MAD",
            isHighlighted = true,
            priceUsdLabel = "~$ 9",
            priceMadLabel = "91 MAD",
            suggestedUsd = 9.0,
            suggestedMad = 91.0,
            highlights = listOf("Semi-synthetic 4T", "JASO MB • API SP", "50cc–125cc scooters"),
            description = "Culture Moto's go-to low-friction 10W-40 4-stroke scooter oil for dry-clutch CVT engines (KYMCO, SYM, Yamaha). Keeps hot city engines clean and protects during stop-and-go Moroccan traffic.",
            expenseCategory = ExpenseCategory.PARTS,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_IPONE_URL
        ),
        GearSuggestion(
            id = "ipone_r4000_rs_10w40",
            group = SuggestionGroup.OIL_CARE,
            title = "IPONE R4000 RS 10W-40 (1 L)",
            badge = "IPONE • 100 MAD",
            isHighlighted = true,
            priceUsdLabel = "~$ 10",
            priceMadLabel = "100 MAD",
            suggestedUsd = 10.0,
            suggestedMad = 100.0,
            highlights = listOf("Ester reinforced", "High-temp protection", "125cc–400cc & heavy use"),
            description = "Ester-reinforced semi-synthetic 10W-40 oil at Culture Moto (100 MAD / 1 L). Ideal for 125cc–400cc maxi-scooters, summer heatwaves, and intensive daily delivery or highway riding.",
            expenseCategory = ExpenseCategory.PARTS,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_IPONE_URL
        ),
        GearSuggestion(
            id = "ipone_r4000_rs_10w30",
            group = SuggestionGroup.OIL_CARE,
            title = "IPONE R4000 RS 10W-30 (1 L — Honda)",
            badge = "IPONE • Honda Spec",
            isHighlighted = false,
            priceUsdLabel = "~$ 10",
            priceMadLabel = "100 MAD",
            suggestedUsd = 10.0,
            suggestedMad = 100.0,
            highlights = listOf("SAE 10W-30", "Honda PCX / SH / Forza", "Ester formula"),
            description = "Factory-viscosity 10W-30 oil at Culture Moto (100 MAD / 1 L) tailored for Honda eSP/eSP+ scooter engines (SH 125i, SH 350i, PCX 125, Forza, ADV 350) for fast cold starts and low fuel consumption.",
            expenseCategory = ExpenseCategory.PARTS,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_IPONE_URL
        ),
        GearSuggestion(
            id = "ipone_transcoot_125ml",
            group = SuggestionGroup.OIL_CARE,
            title = "IPONE Transcoot 80W-90 (125 ml Tube)",
            badge = "IPONE • 47 MAD",
            isHighlighted = true,
            priceUsdLabel = "~$ 5",
            priceMadLabel = "47 MAD",
            suggestedUsd = 5.0,
            suggestedMad = 47.0,
            highlights = listOf("125 ml nozzle tube", "API GL-5", "1 exact gear change"),
            description = "Pre-dosed 125 ml squeeze-nozzle transmission oil tube at Culture Moto (47 MAD). Exact fill for KYMCO Agility 50, SYM Orbit II / Symphony 50, and 125cc final reduction gearboxes with zero syringe mess.",
            expenseCategory = ExpenseCategory.PARTS,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_IPONE_URL
        ),
        GearSuggestion(
            id = "ipone_trans4_80w90_1l",
            group = SuggestionGroup.OIL_CARE,
            title = "IPONE Trans 4 80W-90 (1 L Bottle)",
            badge = "IPONE • 111 MAD",
            isHighlighted = false,
            priceUsdLabel = "~$ 11",
            priceMadLabel = "111 MAD",
            suggestedUsd = 11.0,
            suggestedMad = 111.0,
            highlights = listOf("1 Liter (~6–8 changes)", "API GL-5", "Best value"),
            description = "Economical 1 L workshop bottle of IPONE 80W-90 final-drive gear oil (111 MAD at Culture Moto) — covers 6 to 8 scooter transmission changes.",
            expenseCategory = ExpenseCategory.PARTS,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_IPONE_URL
        ),
        GearSuggestion(
            id = "ipone_trans4_80w140_1l",
            group = SuggestionGroup.OIL_CARE,
            title = "IPONE Trans 4 80W-140 (1 L — Heavy Duty)",
            badge = "IPONE • 140 MAD",
            isHighlighted = false,
            priceUsdLabel = "~$ 14",
            priceMadLabel = "140 MAD",
            suggestedUsd = 14.0,
            suggestedMad = 140.0,
            highlights = listOf("SAE 80W-140", "High heat / SYM 85W-140", "API GL-5"),
            description = "Heavy-duty high-viscosity 80W-140 gear oil (140 MAD at Culture Moto) recommended for hot summer riding, heavy passenger/delivery loads, and SYM/KYMCO models specifying 85W-140.",
            expenseCategory = ExpenseCategory.PARTS,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_IPONE_URL
        ),
        GearSuggestion(
            id = "ipone_sos_tyre_200ml",
            group = SuggestionGroup.OIL_CARE,
            title = "IPONE SOS Tyre Puncture Repair (200 ml)",
            badge = "IPONE • 80 MAD",
            isHighlighted = false,
            priceUsdLabel = "~$ 8",
            priceMadLabel = "80 MAD",
            suggestedUsd = 8.0,
            suggestedMad = 80.0,
            highlights = listOf("Under-seat emergency", "Seals & reinflates", "Tubeless ready"),
            description = "Compact 200 ml emergency puncture repair spray (80 MAD at Culture Moto) that seals and reinflates a tubeless scooter tire on the roadside so you can reach a vulcanizer safely.",
            expenseCategory = ExpenseCategory.ACCESSORY,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_IPONE_URL
        ),
        GearSuggestion(
            id = "ipone_cleaners_full_protect",
            group = SuggestionGroup.OIL_CARE,
            title = "IPONE Brake / Carbu / Injector Cleaners & Full Protect",
            badge = "IPONE • Workshop Care",
            isHighlighted = false,
            priceUsdLabel = "~$ 8–13",
            priceMadLabel = "80–130 MAD",
            suggestedUsd = 10.0,
            suggestedMad = 100.0,
            highlights = listOf("Brake & Carbu Cleaner", "Injector Cleaner", "Full Protect anti-corrosion"),
            description = "Essential workshop sprays at Culture Moto: Brake Cleaner for squeaky discs/pads, Carbu or Injector Cleaner every 3,000–5,000 km for clean idling, and Full Protect multi-purpose anti-moisture spray for coastal cities.",
            expenseCategory = ExpenseCategory.PARTS,
            storeLabel = "Culture Moto",
            storeUrl = CULTURE_MOTO_IPONE_URL
        )
    )
}
