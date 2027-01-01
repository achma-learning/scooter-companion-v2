package com.example.ui.i18n

import androidx.compose.runtime.Composable

/**
 * Trilingual (FR default, AR RTL, EN) strings for Pass 3 features:
 * - 125cc+ technical spec badges (EFI, Liquid-cooled, Front & Rear ABS)
 * - On-demand offline model packs status & manual sheet labels
 * - Nationwide Morocco Points de Vente & Ateliers directory
 * - Brand engineering philosophies guide (BMW, Yamaha, Honda, KYMCO, SYM)
 */
data class Pass3Strings(
    // Spec badges
    val badgeEfi: String,
    val badgeLiquidCooled: String,
    val badgeDualDiscAbs: String,
    val badgeTcs: String,
    val badgeHstc: String,

    // EV <4 kW ONEE vs 50cc thermal comparison & monthly storage tip
    val evVsThermalTitle: String,
    val evVsThermalFmt: (String, String) -> String,
    val evStorageRuleTitle: String,
    val evStorageRuleBody: String,

    // On-demand offline model packs
    val modelPackTitle: String,
    val modelPackOfflineReady: String,
    val modelPackCatalogFallback: String,
    val modelPackSyncing: String,
    val modelPackRefreshBtn: String,
    val modelPackSummaryLabel: String,
    val modelPackTorqueLabel: String,
    val modelPackManualLinkBtn: String,
    val modelPackSingleCachedHint: String,
    val modelPackVersionFmt: (String, String) -> String,

    // Nationwide Morocco Dealers & Workshops Sheet
    val dealersTitle: String,
    val dealersSubtitleFmt: (Int, Int) -> String,
    val dealersSearchHint: String,
    val dealersAllCities: String,
    val dealersFilterAll: String,
    val dealersFilterWorkshop: String,
    val dealersKymcoPriorityNote: String,
    val dealersCfmotoPriorityNote: String,
    val dealersShowroomBadge: String,
    val dealersWorkshopBadge: String,
    val dealersCountFmt: (Int) -> String,
    val dealersEmptyMessage: String,
    val dealersCallBtn: String,
    val dealersMapsBtn: String,
    val dealersWazeBtn: String,
    val dealersViewAllOnlineBtn: String,
    val dealersBannerTitle: String,
    val dealersBannerSub: String,
    val dealersBannerAction: String,

    // Brand Engineering Philosophies
    val brandPhilCardTitle: String,
    val brandPhilCardSub: String,
    val brandPhilSheetTitle: String,
    val brandPhilSheetIntro: String,
    val brandPhilKeyStrengthLabel: String,
    val brandPhilRiderHabitLabel: String,
    val brandPhilOpenBtn: String
)

private val FrenchPass3Strings = Pass3Strings(
    badgeEfi = "EFI",
    badgeLiquidCooled = "Liquide",
    badgeDualDiscAbs = "ABS AV/AR",
    badgeTcs = "TCS",
    badgeHstc = "HSTC",

    evVsThermalTitle = "Coût ONEE / 100 km vs 50cc essence",
    evVsThermalFmt = { evCost, thermalCost -> "≈ $evCost MAD / 100 km (ONEE ~1,40 MAD/kWh) contre ≈ $thermalCost MAD / 100 km pour un 50cc essence (~2,5 L/100 km)." },
    evStorageRuleTitle = "Stationnement prolongé : appoint mensuel",
    evStorageRuleBody = "Si le scooter reste à l'arrêt plus de 2–3 semaines, laissez la batterie vers 50–60 % et faites un appoint chaque mois pour éviter une décharge profonde.",

    modelPackTitle = "Pack modèle hors ligne",
    modelPackOfflineReady = "Téléchargé hors ligne",
    modelPackCatalogFallback = "Mode catalogue intégré (hors ligne)",
    modelPackSyncing = "Téléchargement du pack…",
    modelPackRefreshBtn = "Mettre à jour",
    modelPackSummaryLabel = "Résumé manuel propriétaire",
    modelPackTorqueLabel = "Couples de serrage clés",
    modelPackManualLinkBtn = "Ouvrir la fiche / manuel officiel",
    modelPackSingleCachedHint = "Seul le pack de votre scooter actif est conservé sur l'appareil ; les anciens packs sont supprimés automatiquement au changement de modèle.",
    modelPackVersionFmt = { v, date -> "Pack v$v • MàJ $date" },

    dealersTitle = "Points de Vente & Ateliers Maroc",
    dealersSubtitleFmt = { dealers, cities -> "$dealers points vérifiés dans $cities villes • Réseau Culture Moto, CFMOTO & ateliers" },
    dealersSearchHint = "Rechercher par ville, nom ou adresse…",
    dealersAllCities = "Toutes les villes",
    dealersFilterAll = "Tous",
    dealersFilterWorkshop = "Atelier",
    dealersKymcoPriorityNote = "Showrooms & ateliers KYMCO prioritaires affichés en tête (Casablanca 2 Mars, El Fida, GMC MOB, Mot'Art, Marrakech).",
    dealersCfmotoPriorityNote = "Showrooms & SAV officiels CFMOTO Maroc affichés en tête (Casablanca Belvédère & Marrakech Av. Prince My Abdellah).",
    dealersShowroomBadge = "Showroom",
    dealersWorkshopBadge = "Atelier",
    dealersCountFmt = { n -> "$n point${if (n > 1) "s" else ""} trouvé${if (n > 1) "s" else ""}" },
    dealersEmptyMessage = "Aucun point de vente ne correspond à ces filtres. Essayez une autre ville ou réinitialisez la recherche.",
    dealersCallBtn = "Appeler",
    dealersMapsBtn = "Maps",
    dealersWazeBtn = "Waze",
    dealersViewAllOnlineBtn = "Voir tous les points de vente en ligne",
    dealersBannerTitle = "Réseau Culture Moto, CFMOTO & Ateliers Maroc",
    dealersBannerSub = "78 points de vente & ateliers dans 26 villes (KYMCO, YADEA, CFMOTO, GIVI, IPONE, NOLAN) — appel, Maps & Waze en 1 clic.",
    dealersBannerAction = "Points de vente & RDV Maroc",

    brandPhilCardTitle = "Philosophies des Grandes Marques",
    brandPhilCardSub = "BMW Motorrad, Yamaha, Honda, KYMCO & SYM : ce qui fait durer chaque mécanique",
    brandPhilSheetTitle = "Philosophies des Grandes Marques",
    brandPhilSheetIntro = "Comprendre la philosophie d'ingénierie de chaque constructeur aide à choisir le bon scooter et à appliquer les bons réflexes d'entretien sur nos routes marocaines.",
    brandPhilKeyStrengthLabel = "ADN d'ingénierie",
    brandPhilRiderHabitLabel = "Réflexe longévité",
    brandPhilOpenBtn = "Explorer les 5 marques"
)

private val ArabicPass3Strings = Pass3Strings(
    badgeEfi = "حقن EFI",
    badgeLiquidCooled = "تبريد سائل",
    badgeDualDiscAbs = "ABS أمامي/خلفي",
    badgeTcs = "تحكم TCS",
    badgeHstc = "تحكم HSTC",

    evVsThermalTitle = "تكلفة ONEE / 100 كم مقابل 50cc بنزين",
    evVsThermalFmt = { evCost, thermalCost -> "≈ $evCost درهم / 100 كم (ONEE ~1.40 درهم/kWh) مقابل ≈ $thermalCost درهم / 100 كم لسكوتر بنزين 50cc (~2.5 لتر/100 كم)." },
    evStorageRuleTitle = "التوقف الطويل: شحن تنشيطي شهري",
    evStorageRuleBody = "إذا بقي السكوتر متوقفاً أكثر من 2–3 أسابيع، احتفظ بالشحن بين 50–60% وأعد تنشيطه مرة كل شهر لتفادي التفريغ العميق.",

    modelPackTitle = "حزمة الطراز دون إنترنت",
    modelPackOfflineReady = "محفوظة للقراءة دون إنترنت",
    modelPackCatalogFallback = "الكتالوج المدمج (وضع دون إنترنت)",
    modelPackSyncing = "جارٍ تنزيل الحزمة…",
    modelPackRefreshBtn = "تحديث",
    modelPackSummaryLabel = "ملخص دليل المالك",
    modelPackTorqueLabel = "عزوم الشد الأساسية",
    modelPackManualLinkBtn = "فتح الدليل / الصفحة الرسمية",
    modelPackSingleCachedHint = "يتم الاحتفاظ بحزمة السكوتر النشط فقط على الجهاز، وتُحذف الحزم السابقة تلقائياً عند تغيير الطراز.",
    modelPackVersionFmt = { v, date -> "الحزمة v$v • تحديث $date" },

    dealersTitle = "نقاط البيع والورشات في المغرب",
    dealersSubtitleFmt = { dealers, cities -> "$dealers نقطة موثقة في $cities مدينة • شبكة Culture Moto وCFMOTO والورشات" },
    dealersSearchHint = "ابحث بالمدينة أو الاسم أو العنوان…",
    dealersAllCities = "كل المدن",
    dealersFilterAll = "الكل",
    dealersFilterWorkshop = "ورشة",
    dealersKymcoPriorityNote = "تظهر صالات عرض وورشات KYMCO الرسمية أولاً (الدار البيضاء 2 مارس، الفداء، GMC MOB، Mot'Art، مراكش).",
    dealersCfmotoPriorityNote = "تظهر صالات عرض وخدمات ما بعد البيع الرسمية لـ CFMOTO المغرب أولاً (الدار البيضاء بلفيدير ومراكش).",
    dealersShowroomBadge = "معرض رسمي",
    dealersWorkshopBadge = "ورشة صيانة",
    dealersCountFmt = { n -> "تم العثور على $n نقطة" },
    dealersEmptyMessage = "لا توجد نقاط بيع مطابقة لهذا البحث. جرّب مدينة أخرى أو أعد ضبط الفلاتر.",
    dealersCallBtn = "اتصال",
    dealersMapsBtn = "خرائط Google",
    dealersWazeBtn = "Waze",
    dealersViewAllOnlineBtn = "عرض جميع نقاط البيع على الإنترنت",
    dealersBannerTitle = "شبكة Culture Moto وCFMOTO والورشات بالمغرب",
    dealersBannerSub = "78 نقطة بيع وورشة في 26 مدينة (KYMCO، YADEA، CFMOTO، GIVI، IPONE، NOLAN) — اتصال وخرائط وWaze بنقرة واحدة.",
    dealersBannerAction = "نقاط البيع والمواعيد بالمغرب",

    brandPhilCardTitle = "فلسفات العلامات الكبرى",
    brandPhilCardSub = "BMW Motorrad وYamaha وHonda وKYMCO وSYM: أسرار الموثوقية وطول العمر",
    brandPhilSheetTitle = "فلسفات العلامات الكبرى",
    brandPhilSheetIntro = "فهم فلسفة التصميم لدى كل مصنّع يساعدك على اختيار السكوتر الأنسب وتطبيق عادات الصيانة الصحيحة على طرق المغرب.",
    brandPhilKeyStrengthLabel = "الهوية الهندسية",
    brandPhilRiderHabitLabel = "عادة الإطالة في العمر",
    brandPhilOpenBtn = "استكشاف العلامات الخمس"
)

private val EnglishPass3Strings = Pass3Strings(
    badgeEfi = "EFI",
    badgeLiquidCooled = "Liquid",
    badgeDualDiscAbs = "Front & Rear ABS",
    badgeTcs = "TCS",
    badgeHstc = "HSTC",

    evVsThermalTitle = "ONEE Cost / 100 km vs 50cc Petrol",
    evVsThermalFmt = { evCost, thermalCost -> "≈ $evCost MAD / 100 km (ONEE ~1.40 MAD/kWh) vs ≈ $thermalCost MAD / 100 km for a typical 50cc petrol scooter (~2.5 L/100 km)." },
    evStorageRuleTitle = "Long storage: monthly top-up",
    evStorageRuleBody = "If parked for more than 2–3 weeks, leave the battery around 50–60% and top it up once a month to avoid deep discharge.",

    modelPackTitle = "Offline Model Pack",
    modelPackOfflineReady = "Saved for offline reading",
    modelPackCatalogFallback = "Built-in catalog fallback (offline)",
    modelPackSyncing = "Downloading pack…",
    modelPackRefreshBtn = "Refresh",
    modelPackSummaryLabel = "Owner's Manual Summary",
    modelPackTorqueLabel = "Key Torque Specs",
    modelPackManualLinkBtn = "Open official spec / manual",
    modelPackSingleCachedHint = "Only your active scooter's pack is stored on device; older packs are pruned automatically when switching models.",
    modelPackVersionFmt = { v, date -> "Pack v$v • Updated $date" },

    dealersTitle = "Morocco Points of Sale & Workshops",
    dealersSubtitleFmt = { dealers, cities -> "$dealers verified locations across $cities cities • Culture Moto, CFMOTO & workshops" },
    dealersSearchHint = "Search by city, dealer name, or address…",
    dealersAllCities = "All cities",
    dealersFilterAll = "All",
    dealersFilterWorkshop = "Workshop",
    dealersKymcoPriorityNote = "Official KYMCO showrooms & workshops prioritized first (Casablanca 2 Mars, El Fida, GMC MOB, Mot'Art, Marrakech).",
    dealersCfmotoPriorityNote = "Official CFMOTO Maroc showrooms & SAV prioritized first (Casablanca Belvédère & Marrakech Av. Prince My Abdellah).",
    dealersShowroomBadge = "Showroom",
    dealersWorkshopBadge = "Workshop",
    dealersCountFmt = { n -> "$n location${if (n != 1) "s" else ""} found" },
    dealersEmptyMessage = "No points of sale match these filters. Try another city or reset your search.",
    dealersCallBtn = "Call",
    dealersMapsBtn = "Maps",
    dealersWazeBtn = "Waze",
    dealersViewAllOnlineBtn = "View all points of sale online",
    dealersBannerTitle = "Culture Moto, CFMOTO & Workshops Morocco",
    dealersBannerSub = "78 dealers & workshops across 26 cities (KYMCO, YADEA, CFMOTO, GIVI, IPONE, NOLAN) — 1-tap call, Maps & Waze.",
    dealersBannerAction = "Morocco Dealers & RDV",

    brandPhilCardTitle = "Major Brand Philosophies",
    brandPhilCardSub = "BMW Motorrad, Yamaha, Honda, KYMCO & SYM: engineering DNA & longevity habits",
    brandPhilSheetTitle = "Major Brand Philosophies",
    brandPhilSheetIntro = "Understanding how each manufacturer engineers its scooters helps you pick the right machine and apply the maintenance habits that keep it reliable for years.",
    brandPhilKeyStrengthLabel = "Engineering DNA",
    brandPhilRiderHabitLabel = "Longevity Habit",
    brandPhilOpenBtn = "Explore 5 Brands"
)

fun pass3StringsFor(language: AppLanguage): Pass3Strings = when (language) {
    AppLanguage.FR -> FrenchPass3Strings
    AppLanguage.AR -> ArabicPass3Strings
    AppLanguage.EN -> EnglishPass3Strings
}

val pass3Strings: Pass3Strings
    @Composable get() = pass3StringsFor(LocalAppStrings.current.language)
