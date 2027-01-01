package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf

data class LicenceUiStrings(
    // Country Guides & Community Pack card
    val cardTitle: String,
    val cardSubBundledMa: String,
    val cardSubDownloaded: String,
    val cardSubNotBundled: String,
    val badgeBundled: String,
    val badgeDownloaded: String,
    val badgeOnDemand: String,
    val openLicenceGuideBtn: String,
    val openInsuranceGuideBtn: String,
    val previewMoroccoGuideBtn: String,
    val downloadCountryPackBtn: String,
    val checkingPack: String,
    val contributeOnGitHubBtn: String,
    val scooterPackLabel: String,
    val scooterPackCheckBtn: String,
    val scooterPackCachedFmt: (String) -> String,
    val scooterPackNotCached: String,
    val clearCacheFmt: (Int) -> String,
    val cacheClearedMsgFmt: (Int) -> String,
    val packDownloadedFmt: (String, String) -> String,
    val packNotPublishedFmt: (String) -> String,
    val packNetworkErrorFmt: (String) -> String,
    val packVersionFmt: (String) -> String,
    val downloadedGuideBadge: String,
    val requiredPermisBadgeFmt: (String) -> String,

    // Modal sheet header & tabs
    val sheetTitle: String,
    val sheetSubMa: String,
    val tabPermis: String,
    val tabPoints: String,
    val tabFines: String,
    val tabSafety: String,
    val disclaimer: String,

    // Tab 0: Permis Categories
    val cyclomoteurCalloutTitle: String,
    val cyclomoteurCalloutBody: String,
    val yourScooterBadge: String,
    val minAgeFmt: (Int) -> String,
    val exemptPracticalBadge: String,
    val probationBadgeFmt: (Int, Int) -> String,
    val grantsBadgeFmt: (String) -> String,
    val catTitleMap: Map<String, String>,
    val catDescMap: Map<String, String>,
    val catNoteMap: Map<String, String>,
    val foreignTitle: String,
    val foreignBody: String,
    val idpNote: String,
    val renewalTitle: String,
    val renewalBody: String,

    // Tab 1: Points System
    val pointsProbationTitle: String,
    val pointsProbationValue: String,
    val pointsFullTitle: String,
    val pointsFullValue: String,
    val pointsRecoveryTitle: String,
    val pointsRecoveryBody: String,
    val pointsCapsTitle: String,
    val pointsCapsBody: String,
    val pointsTableTitle: String,
    val misdemeanorTag: String,
    val deductionLabelMap: Map<String, String>,

    // Tab 2: Fines & Road Law
    val fineTierTitleFmt: (Int) -> String,
    val fineStandardLabel: String,
    val fine24hLabel: String,
    val fine15dLabel: String,
    val fineCourtFmt: (String) -> String,
    val fineExamplesMap: Map<Int, String>,
    val seriousOffencesTitle: String,
    val seriousOffencesItems: List<Pair<String, String>>,
    val autorouteTitle: String,
    val autorouteBody: String,
    val radarTitle: String,
    val radarBody: String,
    val carriedDocsTitle: String,
    val carriedDocsBody: String,
    val impoundTitle: String,
    val impoundBody: String,

    // Tab 3: Safety & SOS
    val stoppingCalcTitle: String,
    val stoppingCalcSub: String,
    val speedLabelFmt: (Int) -> String,
    val reactionLabel: String,
    val dryBrakeLabel: String,
    val dryTotalLabel: String,
    val bendTotalLabel: String,
    val speedDoubledTip: String,
    val safetyTipsTitle: String,
    val safetyTips: List<Pair<String, String>>,
    val pasTitle: String,
    val pasBody: String,
    val emergencyTitle: String,
    val emergencyLabelMap: Map<String, String>,
    val sourcesTitle: String,
    val sourceTitleMap: Map<String, String>,
    val sourceSubMap: Map<String, String>,

    // Downloaded community pack sheet
    val communitySourceBtn: String,
    val emergencyDialSection: String
)

private val EnLicenceStrings = LicenceUiStrings(
    cardTitle = "Country Guides & Rider Law",
    cardSubBundledMa = "Full Morocco driving licence (AM/A1/A), points, fines & safety pack bundled offline.",
    cardSubDownloaded = "Community country pack saved locally on this device.",
    cardSubNotBundled = "Guide not bundled yet. Download a community pack on demand or preview Morocco.",
    badgeBundled = "Bundled Offline",
    badgeDownloaded = "Downloaded",
    badgeOnDemand = "On-Demand",
    openLicenceGuideBtn = "Driving Licence & Law",
    openInsuranceGuideBtn = "Insurance Guide",
    previewMoroccoGuideBtn = "Preview Morocco Guide",
    downloadCountryPackBtn = "Download Pack",
    checkingPack = "Checking…",
    contributeOnGitHubBtn = "Contribute on GitHub",
    scooterPackLabel = "Selected Scooter Pack",
    scooterPackCheckBtn = "Check Pack",
    scooterPackCachedFmt = { v -> "Cached v$v" },
    scooterPackNotCached = "Built-in catalog active • no remote update cached",
    clearCacheFmt = { n -> "Clear $n cached pack${if (n == 1) "" else "s"}" },
    cacheClearedMsgFmt = { n -> "Cleared $n cached pack${if (n == 1) "" else "s"}" },
    packDownloadedFmt = { name, ver -> "Saved $name pack (v$ver) for offline reading." },
    packNotPublishedFmt = { name -> "No community pack published yet for $name on GitHub." },
    packNetworkErrorFmt = { err -> "Could not reach community repository ($err)." },
    packVersionFmt = { v -> "Community pack v$v" },
    downloadedGuideBadge = "Community Pack",
    requiredPermisBadgeFmt = { cat -> "Permis $cat" },

    sheetTitle = "Morocco Licence & Law",
    sheetSubMa = "Law 52-05 (amended by 116.14) • Ministry 30-Card Guide",
    tabPermis = "Permis",
    tabPoints = "Points",
    tabFines = "Fines",
    tabSafety = "Safety",
    disclaimer = "Reference summary from Morocco Law 52-05 / 116.14 (BO n° 6490, Aug 2016) and Ministry of Transport motorcycle training cards. Always verify recent regulatory updates.",

    cyclomoteurCalloutTitle = "Morocco Cyclomoteur Category (≤ 50cc & ≤ 4 kW EV)",
    cyclomoteurCalloutBody = "In Morocco, petrol scooters ≤ 50cc and electric scooters ≤ 4 kW (≤ 45 km/h) share the exact same Cyclomoteur legal rules: mandatory cyclomoteur RC insurance, certified helmet, ownership deed (titre de propriété / carte grise), and Permis AM (or B / A1 / A).",
    yourScooterBadge = "Your scooter",
    minAgeFmt = { age -> "Age $age+" },
    exemptPracticalBadge = "No practical test",
    probationBadgeFmt = { yrs, pts -> "$yrs-yr probation • $pts pts" },
    grantsBadgeFmt = { g -> "Includes: $g" },
    catTitleMap = mapOf(
        "AM" to "Cyclomoteurs (≤50 cc / ≤4 kW EV)",
        "A1" to "Light Motorcycles (≤125 cc)",
        "A" to "All Motorcycles (>125 cc)",
        "B" to "Cars + AM Mopeds"
    ),
    catDescMap = mapOf(
        "AM" to "Thermal mopeds ≤50 cc and electric scooters ≤4 kW (≤45 km/h), plus light quadricycles (≤350 kg empty, ≤200 kg payload).",
        "A1" to "Light motorcycles up to 125 cc or 15 kW. Legacy 'J' licence also grants A1.",
        "A" to "All motorcycles without engine displacement or power limit.",
        "B" to "Passenger cars (≤8 seats, ≤3,500 kg PTC), motor tricycles, heavy quadricycles, plus AM mopeds (≤50 cc & ≤4 kW EV)."
    ),
    catNoteMap = mapOf(
        "AM" to "Exempt from practical driving test (theory exam still required). Applies to both ≤50 cc & ≤4 kW electric.",
        "A1" to "Applicants aged 16–17 require legal guardian consent.",
        "A" to "Unlocks A1 and AM automatically.",
        "B" to "Handy if you already hold a car licence and ride a 50 cc or ≤4 kW electric scooter."
    ),
    foreignTitle = "Foreign & MRE Licences",
    foreignBody = "Moroccans living abroad (MRE) and foreign residents may ride on a valid foreign licence for up to 1 year from residency start. After 1 year, exchange it (if bilateral agreement exists) or take the Moroccan exam.",
    idpNote = "International Driving Permit (IDP): valid for foreign visitors up to 1 year only — NOT valid for Moroccan residents.",
    renewalTitle = "Medical Check & Card Renewal",
    renewalBody = "Mandatory pre-exam medical certificate. Periodic medical check every 10 years (every 2 years if age 65+). Electronic licence card expires every 10 years (renew within 3 months; notify address/ID change within 2 months).",

    pointsProbationTitle = "Probationary",
    pointsProbationValue = "20 pts • 2 yrs",
    pointsFullTitle = "Full Licence",
    pointsFullValue = "30 pts max",
    pointsRecoveryTitle = "How to Recover Points",
    pointsRecoveryBody = "• Accredited safety course: +4 pts (once every 3 years, capped at max).\n• 1 clean year: +4 pts automatically.\n• 2 clean years (if <8 pts left): raised to 12 pts.\n• 3 clean years: restored to full 30 pts.\n• Losing all points cancels licence (6-month wait + mandatory course to retake).",
    pointsCapsTitle = "Max Combined Deduction per Stop",
    pointsCapsBody = "Infractions: 8 pts max • Misdemeanors: 10 pts max (16 pts with grave injury/fatality) • Mixed stop: 14 pts max.",
    pointsTableTitle = "Key Rider Point Deductions (Art. 99)",
    misdemeanorTag = "Delit",
    deductionLabelMap = mapOf(
        "dui" to "DUI (alcohol/drugs) or refusing test",
        "hit_and_run" to "Hit-and-run / fleeing crash scene",
        "speed_50" to "Speeding ≥50 km/h over limit",
        "suspended_ride" to "Riding while licence suspended/retained",
        "red_light" to "Running red light or STOP sign",
        "speed_30_50" to "Speeding +30 to <50 km/h",
        "wrong_way" to "Riding wrong way on one-way road",
        "illegal_overtake" to "Illegal / unsafe overtaking",
        "night_no_lights" to "Night riding without lights outside city",
        "no_yield" to "Failure to yield right-of-way",
        "speed_20_30" to "Speeding +20 to 30 km/h",
        "no_helmet" to "Riding without certified helmet",
        "phone" to "Hand-held phone while riding"
    ),

    fineTierTitleFmt = { deg -> "Class $deg Infraction" },
    fineStandardLabel = "Standard",
    fine24hLabel = "24h / Spot",
    fine15dLabel = "15 Days",
    fineCourtFmt = { range -> "Court fine: $range" },
    fineExamplesMap = mapOf(
        1 to "Red light / STOP, +30–<50 km/h, wrong way, illegal overtake, bald tires, faulty brakes, no lights at night outside town.",
        2 to "Hand-held phone, +20–<30 km/h, failure to yield, <125 cc or mopeds on autoroute, bus/bike lane or sidewalk riding.",
        3 to "Missing/uncertified helmet, safety gear or vehicle conformity issues (Art. 46–48, 64–65, 93)."
    ),
    seriousOffencesTitle = "Major Penalties for Riders",
    seriousOffencesItems = listOf(
        "No valid licence / wrong category (Art. 148–149)" to "2,000–4,000 MAD + up to 3-month ban + immobilized (recidivism: 8,000–20,000 MAD).",
        "Missing 50 cc ownership deed (Art. 65, 160)" to "2,000–6,000 MAD + vehicle impound until regularized.",
        "Missing / non-compliant plate (Art. 161)" to "2,000–12,000 MAD + impound.",
        "Late ownership transfer (Art. 59, 118)" to "Buyer: 30 days • Seller: 15 days. Late fee: 500 MAD + 10%/month."
    ),
    autorouteTitle = "Autoroute (Highway) Restriction",
    autorouteBody = "Mopeds, motorcycles under 125 cc, and any vehicle unable to maintain at least 60 km/h are forbidden on Moroccan autoroutes (Art. 185.6 & 185.8).",
    radarTitle = "Radar Speed Tolerance",
    radarBody = "Measured speed has a 10% tolerance margin, capped at 7 km/h (Art. 195).",
    carriedDocsTitle = "Mandatory Carried Documents",
    carriedDocsBody = "Licence (AM / A1 / A / B), Registration (Carte Grise) or Cyclomoteur Ownership Deed (Titre de propriété — required for ≤50 cc & ≤4 kW EV), valid Insurance Certificate, and Technical Inspection certificate if applicable.",
    impoundTitle = "Immediate Impound Triggers (Art. 111)",
    impoundBody = "No/wrong licence, expired/no insurance, missing or fake plate, forged documents, unapproved modifications, hit-and-run, or radar detector.",

    stoppingCalcTitle = "Stopping Distance Estimator",
    stoppingCalcSub = "Formula from Ministry Cards 17–18. Double speed = 4× stopping distance.",
    speedLabelFmt = { s -> "Speed: $s km/h" },
    reactionLabel = "Reaction (1s)",
    dryBrakeLabel = "Dry braking",
    dryTotalLabel = "Dry total",
    bendTotalLabel = "In a bend",
    speedDoubledTip = "Keep a 2-second following gap (“Un Hippopotame” ×2) and 1.50 m lateral passing space outside town.",
    safetyTipsTitle = "Key Two-Wheeler Safety Rules",
    safetyTips = listOf(
        "Alcohol Limit (Card 11)" to "0.20 g/L blood (0.10 mg/L breath). Alcohol + cannabis raises fatal crash risk 14×.",
        "Certified Helmet (Card 02)" to "Full-face (~1,300 g) recommended, snug fit, fastened chin strap, intact shell, clear tool-free visor. Most effective below 50 km/h impact.",
        "Cold Checks (Card 04)" to "Check tire pressure cold (+0.3 bar if ridden >3 km; typical 1.9–2.9 bar). Min brake pads: 3–5 mm. Top-case load ≤5 kg.",
        "3-Stage Vision (Card 14)" to "Scan 2 s ahead (correction), 4 s (positioning), and 10 s+ (anticipation).",
        "Night, Rain & Fatigue (Cards 26–29)" to "First rain after drought is slickest. Low beam ~30–50 m (max ~70 km/h at night). Break 10–20 min every 2 hours.",
        "Eco-Riding (Card 30)" to "Smooth throttle & proper tire pressure save 25–40% fuel. Stop engine if idling >20 s."
    ),
    pasTitle = "P.A.S. Crash Protocol (Card 28)",
    pasBody = "1. Protect — secure the scene to prevent secondary crashes.\n2. Alert — call emergency services with exact location & injuries.\n3. Assist — keep the victim warm & calm. Do NOT remove their helmet or give water unless imminent fire/danger.",
    emergencyTitle = "Morocco Emergency Numbers",
    emergencyLabelMap = mapOf(
        "civil_protection" to "Protection Civile (Ambulance / Fire)",
        "police" to "Police",
        "gendarmerie" to "Gendarmerie Royale (rural/roads)",
        "adm" to "Autoroutes du Maroc (ADM)"
    ),
    sourcesTitle = "Official Reference Documents",
    sourceTitleMap = mapOf(
        "law_52_05" to "Law 52-05 (Highway Code) amended by Law 116.14",
        "moto_guide" to "Ministry of Equipment & Transport — Moto Instructor Guide"
    ),
    sourceSubMap = mapOf(
        "law_52_05" to "Consolidated edition • BO n° 6490 (11 Aug 2016)",
        "moto_guide" to "30 pedagogical training cards for motorcycles"
    ),

    communitySourceBtn = "Open Source Link",
    emergencyDialSection = "Local Emergency Numbers"
)

private val FrLicenceStrings = LicenceUiStrings(
    cardTitle = "Guides pays & Code de la route",
    cardSubBundledMa = "Guide complet Maroc (Permis AM/A1/A, points, amendes & sécurité) intégré hors ligne.",
    cardSubDownloaded = "Pack communautaire enregistré localement sur cet appareil.",
    cardSubNotBundled = "Guide non intégré. Téléchargez un pack communautaire ou consultez l’exemple Maroc.",
    badgeBundled = "Hors ligne",
    badgeDownloaded = "Téléchargé",
    badgeOnDemand = "À la demande",
    openLicenceGuideBtn = "Permis & Code",
    openInsuranceGuideBtn = "Guide Assurance",
    previewMoroccoGuideBtn = "Voir le guide Maroc",
    downloadCountryPackBtn = "Télécharger le pack",
    checkingPack = "Vérification…",
    contributeOnGitHubBtn = "Contribuer sur GitHub",
    scooterPackLabel = "Pack du scooter sélectionné",
    scooterPackCheckBtn = "Vérifier",
    scooterPackCachedFmt = { v -> "En cache v$v" },
    scooterPackNotCached = "Catalogue intégré actif • aucun pack distant en cache",
    clearCacheFmt = { n -> "Vider $n pack${if (n > 1) "s" else ""} en cache" },
    cacheClearedMsgFmt = { n -> "$n pack${if (n > 1) "s" else ""} supprimé${if (n > 1) "s" else ""} du cache" },
    packDownloadedFmt = { name, ver -> "Pack $name (v$ver) enregistré pour lecture hors ligne." },
    packNotPublishedFmt = { name -> "Aucun pack communautaire publié pour $name sur GitHub pour le moment." },
    packNetworkErrorFmt = { err -> "Impossible de joindre le dépôt communautaire ($err)." },
    packVersionFmt = { v -> "Pack communautaire v$v" },
    downloadedGuideBadge = "Pack communautaire",
    requiredPermisBadgeFmt = { cat -> "Permis $cat" },

    sheetTitle = "Permis & Code — Maroc",
    sheetSubMa = "Loi 52-05 (modifiée par 116.14) • Guide 30 fiches",
    tabPermis = "Permis",
    tabPoints = "Points",
    tabFines = "Amendes",
    tabSafety = "Sécurité",
    disclaimer = "Synthèse indicative issue de la loi 52-05 / 116.14 (BO n° 6490, août 2016) et du guide moto du Ministère du Transport. Vérifiez toujours les mises à jour réglementaires.",

    cyclomoteurCalloutTitle = "Catégorie Cyclomoteur au Maroc (≤ 50 cm³ & Élec. ≤ 4 kW)",
    cyclomoteurCalloutBody = "Au Maroc, les scooters thermiques ≤ 50 cm³ et électriques ≤ 4 kW (≤ 45 km/h) relèvent de la même catégorie Cyclomoteur : assurance RC cyclomoteur obligatoire, casque homologué, titre de propriété / carte grise et Permis AM (ou B / A1 / A).",
    yourScooterBadge = "Votre scooter",
    minAgeFmt = { age -> "$age ans min." },
    exemptPracticalBadge = "Sans épreuve pratique",
    probationBadgeFmt = { yrs, pts -> "Probatoire $yrs ans • $pts pts" },
    grantsBadgeFmt = { g -> "Inclut : $g" },
    catTitleMap = mapOf(
        "AM" to "Cyclomoteurs (≤50 cm³ / ≤4 kW)",
        "A1" to "Motocyclettes légères (≤125 cm³)",
        "A" to "Toutes motos (>125 cm³)",
        "B" to "Auto + Cyclomoteurs AM"
    ),
    catDescMap = mapOf(
        "AM" to "Cyclomoteurs thermiques ≤50 cm³ et électriques ≤4 kW (≤45 km/h), ainsi que quadricycles légers (≤350 kg à vide, ≤200 kg charge utile).",
        "A1" to "Motocyclettes légères ≤125 cm³ ou ≤15 kW. L’ancien permis « J » ouvre droit à A1.",
        "A" to "Toutes les motocyclettes sans limite de cylindrée ni de puissance.",
        "B" to "Voitures (≤8 places, ≤3 500 kg PTC), tricycles à moteur, quadricycles lourds et cyclomoteurs AM (≤50 cm³ & ≤4 kW élec.)."
    ),
    catNoteMap = mapOf(
        "AM" to "Dispensé de l’épreuve pratique (épreuve théorique obligatoire). Valable pour 50 cm³ et électrique ≤4 kW.",
        "A1" to "Mineurs 16–17 ans : accord du représentant légal requis.",
        "A" to "Donne automatiquement droit aux catégories A1 et AM.",
        "B" to "Pratique si vous avez déjà le permis B pour conduire un 50 cm³ ou un électrique ≤4 kW."
    ),
    foreignTitle = "Permis étrangers & MRE",
    foreignBody = "Les MRE et résidents étrangers peuvent conduire avec un permis étranger valide pendant 1 an max à compter de leur résidence au Maroc. Ensuite : échange (si accord bilatéral) ou examen marocain.",
    idpNote = "Permis international : réservé aux visiteurs étrangers (1 an max) — NON valable pour les résidents au Maroc.",
    renewalTitle = "Visite médicale & renouvellement",
    renewalBody = "Certificat médical obligatoire avant l’examen. Visite périodique tous les 10 ans (tous les 2 ans après 65 ans). Carte électronique valable 10 ans (renouvellement sous 3 mois ; changement d’adresse/identité sous 2 mois).",

    pointsProbationTitle = "Probatoire",
    pointsProbationValue = "20 pts • 2 ans",
    pointsFullTitle = "Définitif",
    pointsFullValue = "30 pts max",
    pointsRecoveryTitle = "Récupération des points",
    pointsRecoveryBody = "• Stage de sécurité agréé : +4 pts (1 fois tous les 3 ans, plafonné au max).\n• 1 an sans infraction : +4 pts automatiques.\n• 2 ans sans infraction (solde <8 pts) : relevé à 12 pts.\n• 3 ans sans infraction : solde rétabli à 30 pts.\n• Solde nul = annulation (6 mois d’attente + stage obligatoire).",
    pointsCapsTitle = "Plafond de retrait par contrôle",
    pointsCapsBody = "Contraventions : 8 pts max • Délits : 10 pts max (16 pts si blessures graves/décès) • Mixte : 14 pts max.",
    pointsTableTitle = "Retraits clés motards / scooters (Art. 99)",
    misdemeanorTag = "Délit",
    deductionLabelMap = mapOf(
        "dui" to "Alcool/drogues ou refus de dépistage",
        "hit_and_run" to "Délit de fuite après accident",
        "speed_50" to "Excès de vitesse ≥50 km/h",
        "suspended_ride" to "Conduite malgré suspension / rétention",
        "red_light" to "Feu rouge ou panneau STOP grillé",
        "speed_30_50" to "Excès de vitesse +30 à <50 km/h",
        "wrong_way" to "Sens interdit",
        "illegal_overtake" to "Dépassement dangereux / interdit",
        "night_no_lights" to "Nuit sans éclairage hors agglomération",
        "no_yield" to "Refus de priorité",
        "speed_20_30" to "Excès de vitesse +20 à 30 km/h",
        "no_helmet" to "Défaut de casque homologué",
        "phone" to "Téléphone tenu en main"
    ),

    fineTierTitleFmt = { deg -> "Contravention ${deg}e classe" },
    fineStandardLabel = "Standard",
    fine24hLabel = "24h / Imméd.",
    fine15dLabel = "15 jours",
    fineCourtFmt = { range -> "Tribunal : $range" },
    fineExamplesMap = mapOf(
        1 to "Feu rouge / STOP, +30–<50 km/h, sens interdit, dépassement interdit, pneus lisses, freins défaillants, nuit sans feux hors ville.",
        2 to "Téléphone en main, +20–<30 km/h, refus de priorité, cyclomoteur / <125 cm³ sur autoroute, voie bus/piste cyclable ou trottoir.",
        3 to "Casque non homologué, équipements de sécurité ou conformité du véhicule (Art. 46–48, 64–65, 93)."
    ),
    seriousOffencesTitle = "Sanctions majeures deux-roues",
    seriousOffencesItems = listOf(
        "Sans permis valide / mauvaise catégorie (Art. 148–149)" to "2 000–4 000 MAD + interdiction jusqu’à 3 mois + immobilisation (récidive : 8 000–20 000 MAD).",
        "Absence de titre de propriété 50 cm³ (Art. 65, 160)" to "2 000–6 000 MAD + mise en fourrière.",
        "Absence ou défaut de plaque (Art. 161)" to "2 000–12 000 MAD + mise en fourrière.",
        "Transfert de propriété tardif (Art. 59, 118)" to "Acheteur : 30 j • Vendeur : 15 j. Pénalité : 500 MAD + 10 %/mois."
    ),
    autorouteTitle = "Accès interdit sur autoroute",
    autorouteBody = "Les cyclomoteurs, motos <125 cm³ et tout véhicule ne pouvant maintenir 60 km/h minimum sont interdits sur les autoroutes marocaines (Art. 185.6 & 185.8).",
    radarTitle = "Marge de tolérance radar",
    radarBody = "La vitesse mesurée bénéficie d’une marge de 10 %, plafonnée à 7 km/h (Art. 195).",
    carriedDocsTitle = "Documents obligatoires à présenter",
    carriedDocsBody = "Permis (AM / A1 / A / B), Carte grise ou titre de propriété (obligatoire pour 50 cm³ & électrique ≤4 kW), Attestation d’assurance valide et visite technique si applicable.",
    impoundTitle = "Mise en fourrière immédiate (Art. 111)",
    impoundBody = "Défaut/mauvais permis, défaut d’assurance, plaque absente/fausse, faux documents, modifications non homologuées, délit de fuite ou détecteur de radar.",

    stoppingCalcTitle = "Estimateur de distance d’arrêt",
    stoppingCalcSub = "Formule des fiches 17–18 du Ministère. Vitesse ×2 = distance ×4.",
    speedLabelFmt = { s -> "Vitesse : $s km/h" },
    reactionLabel = "Réaction (1 s)",
    dryBrakeLabel = "Freinage sec",
    dryTotalLabel = "Total sec",
    bendTotalLabel = "En virage",
    speedDoubledTip = "Gardez 2 secondes d’écart (« Un Hippopotame » ×2) et 1,50 m latéral en dépassement hors ville.",
    safetyTipsTitle = "Règles essentielles de sécurité moto",
    safetyTips = listOf(
        "Alcoolémie limite (Fiche 11)" to "0,20 g/L sang (0,10 mg/L air expiré). Alcool + cannabis multiplient par 14 le risque mortel.",
        "Casque homologué (Fiche 02)" to "Intégral (~1 300 g) recommandé, ajusté, jugulaire attachée, coque intacte, écran clair sans outil. Efficace surtout <50 km/h.",
        "Vérifications à froid (Fiche 04)" to "Pression pneus à froid (+0,3 bar si >3 km roulés ; plage typique 1,9–2,9 bar). Plaquettes min : 3–5 mm. Top-case ≤5 kg.",
        "Vision en 3 temps (Fiche 14)" to "2 s devant (correction), 4 s (placement) et 10 s+ (anticipation).",
        "Nuit, pluie & fatigue (Fiches 26–29)" to "Première pluie très glissante. Feux de croisement ~30–50 m (max ~70 km/h la nuit). Pause 10–20 min toutes les 2 h.",
        "Éco-conduite (Fiche 30)" to "Accélération douce et bonne pression économisent 25–40 % de carburant. Coupez le moteur si arrêt >20 s."
    ),
    pasTitle = "Protocole d’urgence P.A.S. (Fiche 28)",
    pasBody = "1. Protéger — sécuriser la zone contre le sur-accident.\n2. Alerter — appeler les secours avec lieu précis et état des blessés.\n3. Secourir — couvrir et rassurer. NE PAS retirer le casque ni donner à boire sauf danger imminent (incendie).",
    emergencyTitle = "Numéros d’urgence au Maroc",
    emergencyLabelMap = mapOf(
        "civil_protection" to "Protection Civile (Ambulance / Pompiers)",
        "police" to "Police",
        "gendarmerie" to "Gendarmerie Royale (routes)",
        "adm" to "Autoroutes du Maroc (ADM)"
    ),
    sourcesTitle = "Documents officiels de référence",
    sourceTitleMap = mapOf(
        "law_52_05" to "Loi 52-05 (Code de la route) modifiée par la loi 116.14",
        "moto_guide" to "Ministère Équipement & Transport — Guide moniteur moto"
    ),
    sourceSubMap = mapOf(
        "law_52_05" to "Version consolidée • BO n° 6490 (11 août 2016)",
        "moto_guide" to "30 fiches pédagogiques motos"
    ),

    communitySourceBtn = "Ouvrir la source",
    emergencyDialSection = "Numéros d’urgence locaux"
)

private val ArLicenceStrings = LicenceUiStrings(
    cardTitle = "أدلة البلدان وقانون السير",
    cardSubBundledMa = "الدليل المغربي الكامل (رخصة AM/A1/A، النقط، الغرامات والسلامة) مدمج دون أنترنت.",
    cardSubDownloaded = "حزمة مجتمعية محفوظة محلياً على هذا الجهاز.",
    cardSubNotBundled = "الدليل غير مدمج حالياً. حمّل حزمة مجتمعية عند الطلب أو تصفح دليل المغرب.",
    badgeBundled = "مدمج دون أنترنت",
    badgeDownloaded = "محمّل",
    badgeOnDemand = "عند الطلب",
    openLicenceGuideBtn = "الرخصة ومدونة السير",
    openInsuranceGuideBtn = "دليل التأمين",
    previewMoroccoGuideBtn = "معاينة دليل المغرب",
    downloadCountryPackBtn = "تحميل الحزمة",
    checkingPack = "جارٍ التحقق…",
    contributeOnGitHubBtn = "المساهمة على GitHub",
    scooterPackLabel = "حزمة الدراجة المختارة",
    scooterPackCheckBtn = "تحقق",
    scooterPackCachedFmt = { v -> "محفوظة v$v" },
    scooterPackNotCached = "الكتالوج المدمج مفعّل • لا توجد حزمة خارجية محفوظة",
    clearCacheFmt = { n -> "مسح $n حزمة محفوظة" },
    cacheClearedMsgFmt = { n -> "تم مسح $n حزمة من الذاكرة المؤقتة" },
    packDownloadedFmt = { name, ver -> "تم حفظ حزمة $name (v$ver) للقراءة دون أنترنت." },
    packNotPublishedFmt = { name -> "لا توجد حزمة مجتمعية منشورة بعد لـ $name على GitHub." },
    packNetworkErrorFmt = { err -> "تعذر الاتصال بالمستودع المجتمعي ($err)." },
    packVersionFmt = { v -> "حزمة مجتمعية v$v" },
    downloadedGuideBadge = "حزمة مجتمعية",
    requiredPermisBadgeFmt = { cat -> "صنف $cat" },

    sheetTitle = "رخصة السياقة ومدونة السير",
    sheetSubMa = "القانون 52.05 (المعدّل بـ 116.14) • دليل 30 بطاقة",
    tabPermis = "الأصناف",
    tabPoints = "النقط",
    tabFines = "الغرامات",
    tabSafety = "السلامة",
    disclaimer = "ملخص مرجعي من القانون 52.05 / 116.14 (الجريدة الرسمية 6490، غشت 2016) ودليل مدرب الدراجات النارية لوزارة التجهيز والنقل. يُرجى التحقق دائماً من آخر التعديلات القانونية.",

    cyclomoteurCalloutTitle = "فئة الدراجة بمحرك بالمغرب (≤ 50 سم³ و ≤ 4 kW كهربائي)",
    cyclomoteurCalloutBody = "بالمغرب، تخضع الدراجات الحرارية ≤ 50 سم³ والكهربائية ≤ 4 كيلوواط (≤ 45 كلم/س) لنفس قواعد فئة الدراجة بمحرك (Cyclomoteur): تأمين المسؤولية المدنية إلزامي، خوذة معتمدة، سند الملكية / البطاقة الرمادية، ورخصة AM (أو B / A1 / A).",
    yourScooterBadge = "دراجتك",
    minAgeFmt = { age -> "$age سنة+" },
    exemptPracticalBadge = "معفى من الامتحان التطبيقي",
    probationBadgeFmt = { yrs, pts -> "اختبارية $yrs سنوات • $pts نقطة" },
    grantsBadgeFmt = { g -> "تخوّل أيضاً: $g" },
    catTitleMap = mapOf(
        "AM" to "الدراجات بمحرك (≤50 سم³ / ≤4 kW)",
        "A1" to "الدراجات النارية الخفيفة (≤125 سم³)",
        "A" to "جميع الدراجات النارية (>125 سم³)",
        "B" to "السيارات + دراجات AM"
    ),
    catDescMap = mapOf(
        "AM" to "الدراجات بمحرك حراري ≤50 سم³ والكهربائية ≤4 كيلوواط (≤45 كلم/س) والدراجات الرباعية الخفيفة (≤350 كغ فارغة).",
        "A1" to "الدراجات النارية الخفيفة التي لا تتجاوز 125 سم³ أو 15 كيلوواط. الرخصة القديمة «J» تخول A1.",
        "A" to "جميع الدراجات النارية دون حد لأسطوانة المحرك أو القوة.",
        "B" to "السيارات (≤8 مقاعد، ≤3500 كغ)، ثلاثيات ورباعيات ثقيلة، وتخول أيضاً سياقة صنف AM (≤50 سم³ و ≤4 kW كهربائي)."
    ),
    catNoteMap = mapOf(
        "AM" to "معفاة من الاختبار التطبيقي (الاختبار النظري إجباري). تشمل الحراري ≤50 سم³ والكهربائي ≤4 kW.",
        "A1" to "القاصرون من 16 إلى 17 سنة يشترط موافقة النائب الشرعي.",
        "A" to "تخول تلقائياً سياقة صنفي A1 و AM.",
        "B" to "مفيدة إذا كنت تتوفر على رخصة السيارة وتقود سكوتر 50 سم³ أو كهربائي ≤4 kW."
    ),
    foreignTitle = "الرخص الأجنبية ومغاربة العالم",
    foreignBody = "يمكن للمغاربة القاطنين بالخارج والمقيمين الأجانب السياقة برخصة أجنبية صالحة لمدة أقصاها سنة واحدة من بدء الإقامة، وبعدها يجب استبدالها (عند وجود اتفاقية) أو اجتياز الامتحان المغربي.",
    idpNote = "رخصة السياقة الدولية: مخصصة للزوار الأجانب فقط (لمدة أقصاها سنة) — ولا تصلح للمقيمين بالمغرب.",
    renewalTitle = "الفحص الطبي وتجديد البطاقة",
    renewalBody = "شهادة طبية إجبارية قبل الامتحان. فحص طبي دوري كل 10 سنوات (وكل سنتين لمن تجاوز 65 سنة). صلاحية الحامل الإلكتروني 10 سنوات (التجديد خلال 3 أشهر؛ وتغيير العنوان/الهوية خلال شهرين).",

    pointsProbationTitle = "فترة اختبارية",
    pointsProbationValue = "20 نقطة • سنتان",
    pointsFullTitle = "رخصة نهائية",
    pointsFullValue = "30 نقطة كحد أقصى",
    pointsRecoveryTitle = "استرجاع النقط",
    pointsRecoveryBody = "• دورة في السلامة الطرقية: +4 نقط (مرة كل 3 سنوات، في حدود السقف).\n• سنة بدون مخالفة: +4 نقط تلقائياً.\n• سنتان بدون مخالفة (إذا بقي أقل من 8 نقط): يرفع الرصيد إلى 12 نقطة.\n• 3 سنوات بدون مخالفة: استرجاع الرصيد الكامل (30 نقطة).\n• نفاد الرصيد يلغي الرخصة (انتظار 6 أشهر + دورة إجبارية).",
    pointsCapsTitle = "الحد الأقصى للخصم في المراقبة الواحدة",
    pointsCapsBody = "المخالفات: 8 نقط • الجنح: 10 نقط (16 نقطة في الجروح الخطيرة أو القتل) • المراقبة المختلطة: 14 نقطة.",
    pointsTableTitle = "أهم خصم النقط للدراجين (المادة 99)",
    misdemeanorTag = "جنحة",
    deductionLabelMap = mapOf(
        "dui" to "السياقة تحت تأثير الكحول/المخدرات أو رفض الاختبار",
        "hit_and_run" to "الفرار بعد حادثة سير",
        "speed_50" to "تجاوز السرعة بـ 50 كلم/س فأكثر",
        "suspended_ride" to "السياقة أثناء توقيف أو الاحتفاظ بالرخصة",
        "red_light" to "عدم احترام الضوء الأحمر أو علامة قف",
        "speed_30_50" to "تجاوز السرعة من +30 إلى أقل من 50 كلم/س",
        "wrong_way" to "السير في الاتجاه الممنوع",
        "illegal_overtake" to "التجاوز المعيب / غير القانوني",
        "night_no_lights" to "السير ليلاً بدون إنارة خارج المدار الحضري",
        "no_yield" to "عدم احترام حق الأسبقية",
        "speed_20_30" to "تجاوز السرعة من +20 إلى 30 كلم/س",
        "no_helmet" to "عدم ارتداء خوذة معتمدة",
        "phone" to "استعمال الهاتف باليد أثناء السياقة"
    ),

    fineTierTitleFmt = { deg -> "مخالفة من الدرجة $deg" },
    fineStandardLabel = "العادية",
    fine24hLabel = "24 س / فورية",
    fine15dLabel = "15 يوماً",
    fineCourtFmt = { range -> "المحكمة: $range" },
    fineExamplesMap = mapOf(
        1 to "الضوء الأحمر/قف، +30 إلى <50 كلم/س، الاتجاه الممنوع، التجاوز المعيب، تآكل الإطارات، عيب الفرامل، غياب الإنارة ليلاً خارج المدينة.",
        2 to "الهاتف باليد، +20 إلى <30 كلم/س، عدم الأسبقية، دخول الدراجات <125 سم³ إلى الطريق السيار، المسالك المخصصة أو الرصيف.",
        3 to "غياب الخوذة المعتمدة، تجهيزات السلامة، أو عدم مطابقة المركبة (المواد 46–48، 64–65، 93)."
    ),
    seriousOffencesTitle = "عقوبات جسيمة تخص الدراجات",
    seriousOffencesItems = listOf(
        "بدون رخصة أو صنف غير مطابق (المادتان 148–149)" to "2,000–4,000 درهم + منع حتى 3 أشهر + توقيف الدراجة (العود: 8,000–20,000 درهم).",
        "غياب سند الملكية لدراجة 50 سم³ (المادتان 65 و160)" to "2,000–6,000 درهم + إيداع بالمحجز.",
        "غياب الصفيحة أو الترقيم (المادة 161)" to "2,000–12,000 درهم + إيداع بالمحجز.",
        "تأخير نقل الملكية (المادتان 59 و118)" to "المشتري: 30 يوماً • البائع: 15 يوماً. الغرامة: 500 درهم + 10% عن كل شهر."
    ),
    autorouteTitle = "منع الولوج إلى الطريق السيار",
    autorouteBody = "يُمنع دخول الدراجات بمحرك والدراجات النارية أقل من 125 سم³، وكل مركبة لا تستطيع الحفاظ على سرعة 60 كلم/س على الأقل إلى الطريق السيار (المادة 185.6 و185.8).",
    radarTitle = "هامش خطأ الرادار",
    radarBody = "تُعتمد نسبة هامش 10% من السرعة المقاسة بحد أقصى لا يتجاوز 7 كلم/س (المادة 195).",
    carriedDocsTitle = "الوثائق الإجبارية أثناء السير",
    carriedDocsBody = "رخصة السياقة (AM / A1 / A / B)، البطاقة الرمادية أو سند الملكية (إلزامي لـ ≤50 سم³ والكهربائي ≤4 kW)، شهادة التأمين السارية، وشهادة المراقبة التقنية عند الاقتضاء.",
    impoundTitle = "حالات الإيداع الفوري بالمحجز (المادة 111)",
    impoundBody = "غياب الرخصة أو صنف غير مطابق، انعدام التأمين، صفيحة مفقودة أو مزورة، وثائق مزورة، تعديلات غير مصادق عليها، الفرار، أو كاشف الرادار.",

    stoppingCalcTitle = "حاسبة مسافة التوقف",
    stoppingCalcSub = "صيغة البطاقتين 17–18 من دليل الوزارة. مضاعفة السرعة = 4 أضعاف المسافة.",
    speedLabelFmt = { s -> "السرعة: $s كلم/س" },
    reactionLabel = "رد الفعل (1 ث)",
    dryBrakeLabel = "الحصر (جاف)",
    dryTotalLabel = "الإجمالي (جاف)",
    bendTotalLabel = "في المنعرج",
    speedDoubledTip = "حافظ على مسافة ثانيتين («Un Hippopotame» مرتين) و1.50 م جانبياً عند التجاوز خارج المدينة.",
    safetyTipsTitle = "قواعد السلامة الأساسية للدراجين",
    safetyTips = listOf(
        "نسبة الكحول القانونية (البطاقة 11)" to "0.20 غ/لتر في الدم (0.10 ملغ/لتر في النفس). الجمع بين الكحول والقنب يضاعف خطر الحوادث المميتة 14 مرة.",
        "الخوذة المعتمدة (البطاقة 02)" to "يُوصى بالخوذة الكاملة (~1300 غ)، محكمة التثبيت، بشريط ذقن مشدود وزجاج شفاف سهل الإزالة. أكثر فاعلية تحت 50 كلم/س.",
        "فحوصات باردة (البطاقة 04)" to "قس ضغط الإطارات باردة (+0.3 بار إن قطعت أكثر من 3 كلم؛ المعدل 1.9–2.9 بار). سمك الصفائح ≥ 3–5 ملم. الصندوق الخلفي ≤ 5 كغ.",
        "الرؤية في 3 أوقات (البطاقة 14)" to "2 ث أمامك (التصحيح)، 4 ث (التموضع)، وأكثر من 10 ث (الاستباق).",
        "الليل والمطر والتعب (البطاقات 26–29)" to "أول مطر بعد الجفاف هو الأكثر انزلاقاً. أضواء التقابل ~30–50 م (السرعة ≤ 70 كلم/س ليلاً). استراحة 10–20 دقيقة كل ساعتين.",
        "السياقة الاقتصادية (البطاقة 30)" to "السياقة السلسة وضغط الإطارات يوفران 25–40% من الوقود. أطفئ المحرك عند التوقف لأكثر من 20 ثانية."
    ),
    pasTitle = "بروتوكول الطوارئ P.A.S. (البطاقة 28)",
    pasBody = "1. أحمي — أمّن مكان الحادث لتفادي حادثة مركبة.\n2. أشعر — اتصل بالإسعاف وحدد المكان وعدد المصابين.\n3. أغيث — غطِّ المصاب وهدّئه. لا تنزع الخوذة ولا تعطهِ الماء إلا في خطر حريق أو انفجار وشيك.",
    emergencyTitle = "أرقام الطوارئ بالمغرب",
    emergencyLabelMap = mapOf(
        "civil_protection" to "الوقاية المدنية (الإسعاف / المطافئ)",
        "police" to "الشرطة",
        "gendarmerie" to "الدرك الملكي",
        "adm" to "الطرق السيارة بالمغرب (ADM)"
    ),
    sourcesTitle = "المصادر الرسمية المعتمدة",
    sourceTitleMap = mapOf(
        "law_52_05" to "القانون 52.05 (مدونة السير) المعدّل بالقانون 116.14",
        "moto_guide" to "وزارة التجهيز والنقل — دليل مدرب الدراجات النارية"
    ),
    sourceSubMap = mapOf(
        "law_52_05" to "صيغة محينة • الجريدة الرسمية 6490 (11 غشت 2016)",
        "moto_guide" to "30 بطاقة بيداغوجية لتعليم سياقة الدراجات النارية"
    ),

    communitySourceBtn = "فتح المصدر",
    emergencyDialSection = "أرقام الطوارئ المحلية"
)

fun licenceStringsFor(language: AppLanguage): LicenceUiStrings = when (language) {
    AppLanguage.EN -> EnLicenceStrings
    AppLanguage.FR -> FrLicenceStrings
    AppLanguage.AR -> ArLicenceStrings
}

val LocalLicenceUiStrings = staticCompositionLocalOf { EnLicenceStrings }
