package com.example.ui.i18n

import com.example.data.local.ExpenseCategory
import com.example.data.local.ServiceRecord
import com.example.ui.viewmodel.ActivityItem
import com.example.ui.viewmodel.ActivityType
import com.example.ui.viewmodel.EvolutionMilestoneNode
import com.example.ui.viewmodel.MilestoneState
import com.example.ui.viewmodel.PersonalizedCareItem
import com.example.ui.viewmodel.UsedBaselineItem
import java.util.Locale

/**
 * Pure, JVM-testable trilingual (FR default, AR RTL, EN) localizer for catalog maintenance items,
 * personalized schedule summaries, used-scooter baseline checks, care evolution nodes,
 * brand countries, cooling descriptors, and recent activity rows.
 */
object MaintenanceLocalizer {

    private val titleFr: Map<String, String> = mapOf(
        "1,000 km break-in check" to "Révision rodage 1 000 km",
        "air & cvt filters" to "Filtre à air & mousse CVT",
        "air cleaner element" to "Élément filtre à air",
        "air filter & cvt foam" to "Filtre à air & mousse CVT",
        "air filter & spark plug" to "Filtre à air & bougie",
        "air filter element" to "Élément filtre à air",
        "battery charge & terminals" to "Charge batterie & cosses",
        "battery health & cell balancing" to "Santé batterie & équilibrage",
        "bolts, nuts & steering" to "Visserie, écrous & direction",
        "brake fluid" to "Liquide de frein",
        "brake fluid & pads/shoes" to "Liquide de frein & plaquettes/mâchoires",
        "brake fluid flush" to "Purge liquide de frein",
        "brake pads & discs" to "Plaquettes & disques de frein",
        "brake pads & dot 4 fluid" to "Plaquettes & liquide DOT 4",
        "brake pads & fluid" to "Plaquettes & liquide de frein",
        "brake system & free play" to "Système de freinage & garde",
        "break-in service" to "Révision de rodage",
        "break-in service (1,000 km)" to "Révision de rodage (1 000 km)",
        "break-in service (300 km)" to "Révision de rodage (300 km)",
        "carburetor inspection" to "Contrôle carburateur",
        "charger, port & controller check" to "Chargeur, port & contrôleur",
        "clutch & variator check" to "Contrôle embrayage & variateur",
        "coolant flush" to "Vidange liquide de refroidissement",
        "drive belt & cvt" to "Courroie & transmission CVT",
        "drive belt & cvt rollers" to "Courroie & galets CVT",
        "drive belt & rollers" to "Courroie & galets",
        "drive chain lube & slack" to "Chaîne : graissage & tension",
        "dry centrifugal cvt belt & rollers" to "Courroie CVT & galets",
        "dual-channel abs & tcs brakes" to "Freins ABS double canal & TCS",
        "engine oil change" to "Vidange huile moteur",
        "engine oil strainer" to "Crépine d'huile moteur",
        "final gear oil" to "Huile de transmission finale",
        "front & rear disc brake fluid" to "Liquide de frein disques AV/AR",
        "fuel filter screen" to "Filtre à carburant",
        "liquid cooling system flush" to "Purge refroidissement liquide",
        "radiator coolant" to "Liquide radiateur",
        "spark plug" to "Bougie d'allumage",
        "steering bearings, forks & shocks" to "Direction, fourche & amortisseurs",
        "tire pressure & tread" to "Pression & usure des pneus",
        "tire tread & pressure" to "Usure & pression des pneus",
        "tires (120/70-12 av/ar)" to "Pneus (120/70-12 AV/AR)",
        "tires (dot age) & steering" to "Pneus (âge DOT) & direction",
        "transmission gear oil" to "Huile de transmission",
        "v-belt / drive belt" to "Courroie de transmission",
        "valve clearance check" to "Jeu aux soupapes"
    )

    private val titleAr: Map<String, String> = mapOf(
        "1,000 km break-in check" to "فحص التليين 1,000 كم",
        "air & cvt filters" to "فلتر الهواء وفلتر CVT",
        "air cleaner element" to "عنصر فلتر الهواء",
        "air filter & cvt foam" to "فلتر الهواء وإسفنجة CVT",
        "air filter & spark plug" to "فلتر الهواء وشمعة الإشعال",
        "air filter element" to "عنصر فلتر الهواء",
        "battery charge & terminals" to "شحن البطارية والأقطاب",
        "battery health & cell balancing" to "صحة البطارية وموازنة الخلايا",
        "bolts, nuts & steering" to "البراغي والصواميل والمقود",
        "brake fluid" to "زيت الفرامل",
        "brake fluid & pads/shoes" to "زيت الفرامل والأقراص/الأحذية",
        "brake fluid flush" to "تبديل زيت الفرامل",
        "brake pads & discs" to "تيل وأقراص الفرامل",
        "brake pads & dot 4 fluid" to "تيل الفرامل وزيت DOT 4",
        "brake pads & fluid" to "تيل وزيت الفرامل",
        "brake system & free play" to "نظام الفرامل وخلوص المقبض",
        "break-in service" to "صيانة التليين الأولى",
        "break-in service (1,000 km)" to "صيانة التليين (1,000 كم)",
        "break-in service (300 km)" to "صيانة التليين (300 كم)",
        "carburetor inspection" to "فحص الكاربوراتور",
        "charger, port & controller check" to "فحص الشاحن والمنفذ والمتحكم",
        "clutch & variator check" to "فحص القابض والفارياتور",
        "coolant flush" to "تغيير سائل التبريد",
        "drive belt & cvt" to "سير القيادة وناقل CVT",
        "drive belt & cvt rollers" to "سير القيادة وبكرات CVT",
        "drive belt & rollers" to "سير القيادة والبكرات",
        "drive chain lube & slack" to "تزييت وضبط شد السلسلة",
        "dry centrifugal cvt belt & rollers" to "سير CVT الجاف والبكرات",
        "dual-channel abs & tcs brakes" to "فرامل ABS ثنائي القناة وTCS",
        "engine oil change" to "تغيير زيت المحرك",
        "engine oil strainer" to "مصفاة زيت المحرك",
        "final gear oil" to "زيت التروس النهائية",
        "front & rear disc brake fluid" to "زيت فرامل الأقراص الأمامية/الخلفية",
        "fuel filter screen" to "مصفاة الوقود",
        "liquid cooling system flush" to "تبديل سائل التبريد",
        "radiator coolant" to "سائل المبرد (الرادياتير)",
        "spark plug" to "شمعة الإشعال",
        "steering bearings, forks & shocks" to "رولمان المقود والشوكة والمساعدين",
        "tire pressure & tread" to "ضغط ونقشة الإطارات",
        "tire tread & pressure" to "نقشة وضغط الإطارات",
        "tires (120/70-12 av/ar)" to "الإطارات (120/70-12 أمامي/خلفي)",
        "tires (dot age) & steering" to "الإطارات (تاريخ DOT) والمقود",
        "transmission gear oil" to "زيت ناقل الحركة",
        "v-belt / drive belt" to "سير النقل (V-Belt)",
        "valve clearance check" to "فحص خلوص الصمامات"
    )

    private val actionFr: Map<String, String> = mapOf(
        "adjust" to "Régler",
        "clean" to "Nettoyer",
        "clean / lube" to "Nettoyer / Graisser",
        "clean / replace" to "Nettoyer / Remplacer",
        "first service" to "1re révision",
        "inspect" to "Contrôler",
        "inspect / adjust" to "Contrôler / Régler",
        "inspect / balance" to "Contrôler / Équilibrer",
        "inspect / flush" to "Contrôler / Purger",
        "inspect / tighten" to "Contrôler / Serrer",
        "replace" to "Remplacer",
        "tighten / grease" to "Serrer / Graisser"
    )

    private val actionAr: Map<String, String> = mapOf(
        "adjust" to "ضبط",
        "clean" to "تنظيف",
        "clean / lube" to "تنظيف / تزييت",
        "clean / replace" to "تنظيف / استبدال",
        "first service" to "أول صيانة",
        "inspect" to "فحص",
        "inspect / adjust" to "فحص / ضبط",
        "inspect / balance" to "فحص / موازنة",
        "inspect / flush" to "فحص / تبديل",
        "inspect / tighten" to "فحص / شد",
        "replace" to "استبدال",
        "tighten / grease" to "شد / تشحيم"
    )

    fun localizeTaskTitle(rawTitle: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return rawTitle
        val key = rawTitle.trim().lowercase(Locale.ROOT)
        val map = if (lang == AppLanguage.FR) titleFr else titleAr
        map[key]?.let { return it }
        // Handle composite service record titles joined with " + "
        if (rawTitle.contains(" + ")) {
            return rawTitle.split(" + ").joinToString(" + ") { part ->
                map[part.trim().lowercase(Locale.ROOT)] ?: part.trim()
            }
        }
        return rawTitle
    }

    fun localizeAction(rawAction: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return rawAction
        val key = rawAction.trim().lowercase(Locale.ROOT)
        return (if (lang == AppLanguage.FR) actionFr else actionAr)[key] ?: rawAction
    }

    fun localizeGuideDetails(rawDetails: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN || rawDetails.isBlank()) return rawDetails
        var text = rawDetails
        val replacements: List<Pair<String, String>> = if (lang == AppLanguage.FR) {
            listOf(
                "Seller's manual" to "Manuel vendeur",
                "Maroc Passport:" to "Passeport Maroc :",
                "Passport:" to "Passeport :",
                "Manual:" to "Manuel :",
                "Recommended:" to "Recommandé :",
                "Initial engine & gear oil change, clean oil strainer, tighten bolts & nuts." to "Première vidange moteur & transmission, nettoyage crépine, serrage visserie.",
                "Keep speed below 30 km/h for first 1,000 km." to "Garder une allure modérée (rodage progressif) sur les 1 000 premiers km.",
                "Initial oil change, filter screen clean & fastener check" to "Première vidange, nettoyage crépine et contrôle visserie",
                "Change initial engine & gear oil; check bolts" to "Première vidange huile moteur & transmission ; contrôle visserie",
                "Replace factory engine oil" to "Remplacer l'huile moteur d'usine",
                "check coolant, dual discs & fasteners" to "contrôler liquide refroidissement, disques AV/AR et visserie",
                "check coolant level, brakes & fasteners" to "contrôler niveau refroidissement, freins et visserie",
                "Initial change at" to "Première vidange à",
                "then every" to "puis tous les",
                "every 2 years" to "tous les 2 ans",
                "every year" to "chaque année",
                "every service" to "à chaque révision",
                "every" to "tous les",
                "Clean foam/paper element" to "Nettoyer l'élément mousse/papier",
                "Inspect/clean" to "Contrôler/nettoyer",
                "Inspect and clean" to "Contrôler et nettoyer",
                "Inspect & adjust idle" to "Contrôler & régler le ralenti",
                "Inspect front disc & rear drum pads/shoes" to "Contrôler plaquettes disque AV & mâchoires tambour AR",
                "Rear brake lever free play:" to "Garde levier frein arrière :",
                "Flush & refill silicate-free ethylene-glycol coolant" to "Purger et remplir avec liquide sans silicate",
                "Replace silicate-free ethylene-glycol coolant" to "Remplacer le liquide de refroidissement sans silicate",
                "Flush DOT 4 brake fluid" to "Purger le liquide de frein DOT 4",
                "Replace DOT 4 brake fluid" to "Remplacer le liquide de frein DOT 4",
                "replace DOT 4 at" to "remplacer le DOT 4 à",
                "Inspect belt wear & clean CVT dust regularly" to "Contrôler l'usure courroie et dépoussiérer le carter CVT",
                "Inspect V-belt width, variator rollers, and clutch shoes; clean CVT dust" to "Contrôler largeur courroie, galets variateur & mâchoires ; dépoussiérer le CVT",
                "Inspect sport CVT belt, variator rollers, and clutch; blow out belt dust" to "Contrôler courroie CVT, galets & embrayage ; souffler la poussière",
                "Inspect every 10,000 km for cracks or glazing" to "Contrôler tous les 10 000 km (fissures ou glaçage)",
                "Clean oil strainer screen" to "Nettoyer la crépine d'huile",
                "clean mesh strainer" to "nettoyer la crépine",
                "clean oil strainer screen" to "nettoyer la crépine d'huile",
                "Check intake/exhaust clearances around" to "Contrôler jeu admission/échappement vers",
                "Cold check: intake" to "À froid : admission",
                "exhaust" to "échappement",
                "(check earlier if idle stalls)" to "(contrôler plus tôt si calage au ralenti)",
                "(sooner in dusty city traffic)" to "(plus tôt en circulation poussiéreuse)",
                "sooner in dusty" to "plus tôt en milieu poussiéreux",
                "replace every" to "remplacer tous les",
                "Replace every" to "Remplacer tous les",
                "clean every" to "nettoyer tous les",
                "Clean every" to "Nettoyer tous les",
                "inspect at" to "contrôler à",
                "Inspect at" to "Contrôler à",
                "check/adjust clutch at" to "contrôler/régler embrayage à",
                "inspect clutch & variator" to "contrôler embrayage & variateur",
                "Check dipstick" to "Vérifier la jauge",
                "gap" to "écartement",
                "Front" to "AV",
                "Rear" to "AR",
                "1 rider" to "1 pers.",
                "2 riders" to "2 pers.",
                "Never exceed" to "Ne jamais dépasser",
                "Protect painted surfaces with towels; never mix brands." to "Protéger les carénages ; ne jamais mélanger les liquides.",
                "fill 700 ml only" to "remplir 700 ml uniquement",
                "fill 100 ml only" to "remplir 100 ml uniquement",
                "gear oil" to "huile transmission",
                "engine oil" to "huile moteur",
                "brake pads" to "plaquettes de frein",
                "spark plug" to "bougie",
                "tube" to "tube",
                "exchange" to "vidange",
                "full" to "complet"
            )
        } else {
            listOf(
                "Seller's manual" to "دليل المالك",
                "Maroc Passport:" to "دفتر المغرب:",
                "Passport:" to "دفتر الصيانة:",
                "Manual:" to "الدليل:",
                "Recommended:" to "موصى به:",
                "Initial engine & gear oil change, clean oil strainer, tighten bolts & nuts." to "أول تغيير لزيت المحرك والنقل، تنظيف المصفاة، وشد البراغي.",
                "Keep speed below 30 km/h for first 1,000 km." to "حافظ على قيادة هادئة وتدريجية خلال أول 1,000 كم للتليين.",
                "Initial oil change, filter screen clean & fastener check" to "أول تغيير زيت، تنظيف المصفاة وفحص البراغي",
                "Change initial engine & gear oil; check bolts" to "تغيير زيت المحرك والنقل الأولي وفحص البراغي",
                "Replace factory engine oil" to "استبدال زيت المصنع",
                "check coolant, dual discs & fasteners" to "وفحص سائل التبريد والأقراص والبراغي",
                "check coolant level, brakes & fasteners" to "وفحص سائل التبريد والفرامل والبراغي",
                "Initial change at" to "أول تغيير عند",
                "then every" to "ثم كل",
                "every 2 years" to "كل سنتين",
                "every year" to "كل سنة",
                "every service" to "في كل صيانة",
                "every" to "كل",
                "Clean foam/paper element" to "تنظيف عنصر الفلتر",
                "Inspect/clean" to "فحص/تنظيف",
                "Inspect and clean" to "فحص وتنظيف",
                "Inspect & adjust idle" to "فحص وضبط سرعة التباطؤ",
                "Inspect front disc & rear drum pads/shoes" to "فحص تيل القرص الأمامي وأحذية الطبل الخلفي",
                "Rear brake lever free play:" to "خلوص مقبض الفرامل الخلفية:",
                "Flush & refill silicate-free ethylene-glycol coolant" to "تبديل وتعبئة سائل تبريد خالٍ من السيليكات",
                "Replace silicate-free ethylene-glycol coolant" to "تغيير سائل التبريد الخالي من السيليكات",
                "Flush DOT 4 brake fluid" to "تبديل زيت الفرامل DOT 4",
                "Replace DOT 4 brake fluid" to "تغيير زيت الفرامل DOT 4",
                "replace DOT 4 at" to "تغيير DOT 4 عند",
                "Inspect belt wear & clean CVT dust regularly" to "فحص تآكل السير وتنظيف غبار CVT بانتظام",
                "Inspect V-belt width, variator rollers, and clutch shoes; clean CVT dust" to "فحص عرض السير وبكرات الفارياتور والقابض وتنظيف غبار CVT",
                "Inspect sport CVT belt, variator rollers, and clutch; blow out belt dust" to "فحص سير CVT والبكرات والقابض ونفخ الغبار",
                "Inspect every 10,000 km for cracks or glazing" to "فحص كل 10,000 كم للتشققات أو التصلّب",
                "Clean oil strainer screen" to "تنظيف مصفاة زيت المحرك",
                "clean mesh strainer" to "وتنظيف المصفاة",
                "clean oil strainer screen" to "وتنظيف مصفاة الزيت",
                "Check intake/exhaust clearances around" to "فحص خلوص صمامات السحب والعادم عند",
                "Cold check: intake" to "فحص على البارد: السحب",
                "exhaust" to "العادم",
                "(check earlier if idle stalls)" to "(افحص مبكراً عند توقف المحرك في التباطؤ)",
                "(sooner in dusty city traffic)" to "(أقرب في أجواء المدينة المغبرة)",
                "sooner in dusty" to "أقرب في الأجواء المغبرة",
                "replace every" to "استبدال كل",
                "Replace every" to "استبدال كل",
                "clean every" to "تنظيف كل",
                "Clean every" to "تنظيف كل",
                "inspect at" to "فحص عند",
                "Inspect at" to "فحص عند",
                "check/adjust clutch at" to "فحص/ضبط القابض عند",
                "inspect clutch & variator" to "فحص القابض والفارياتور",
                "Check dipstick" to "فحص مقياس الزيت",
                "gap" to "خلوص",
                "Front" to "أمامي",
                "Rear" to "خلفي",
                "1 rider" to "سائق",
                "2 riders" to "راكبان",
                "Never exceed" to "لا تتجاوز أبداً",
                "Protect painted surfaces with towels; never mix brands." to "احمِ الأجزاء المطلية ولا تخلط الأنواع.",
                "fill 700 ml only" to "تعبئة 700 مل فقط",
                "fill 100 ml only" to "تعبئة 100 مل فقط",
                "gear oil" to "زيت النقل",
                "engine oil" to "زيت المحرك",
                "brake pads" to "تيل الفرامل",
                "spark plug" to "شمعة الإشعال",
                "tube" to "أنبوب",
                "exchange" to "تغيير",
                "full" to "كامل"
            )
        }
        for ((src, dst) in replacements) {
            if (text.contains(src)) {
                text = text.replace(src, dst)
            }
        }
        return text
    }

    fun formatShortDays(days: Int, lang: AppLanguage): String {
        val d = days.coerceAtLeast(0)
        return when (lang) {
            AppLanguage.EN -> when {
                d >= 365 -> {
                    val yrs = d / 365
                    val mos = (d % 365) / 30
                    if (mos > 0) "${yrs}y ${mos}m" else "${yrs}y"
                }
                d >= 60 -> "${d / 30} mo"
                else -> "${d}d"
            }
            AppLanguage.FR -> when {
                d >= 365 -> {
                    val yrs = d / 365
                    val mos = (d % 365) / 30
                    if (mos > 0) "$yrs an${if (yrs > 1) "s" else ""} $mos mois" else "$yrs an${if (yrs > 1) "s" else ""}"
                }
                d >= 60 -> "${d / 30} mois"
                else -> "$d j"
            }
            AppLanguage.AR -> when {
                d >= 365 -> {
                    val yrs = d / 365
                    val mos = (d % 365) / 30
                    if (mos > 0) "$yrs سنة $mos شهر" else "$yrs سنة"
                }
                d >= 60 -> "${d / 30} شهر"
                else -> "$d يوم"
            }
        }
    }

    fun localizeTriggerSummary(
        item: PersonalizedCareItem,
        distanceUnit: String,
        lang: AppLanguage
    ): String {
        if (lang == AppLanguage.EN) return item.triggerSummary
        val remKm = item.remainingKm
        val remDays = item.remainingDays
        val overdueByKm = remKm != null && remKm <= 0.0
        val overdueByTime = remDays != null && remDays <= 0
        val soonByKm = remKm != null && item.guideItem.intervalKm != null &&
            remKm <= maxOf(item.guideItem.intervalKm * 0.2, 200.0)
        val soonByTime = remDays != null && remDays <= 21

        return when (lang) {
            AppLanguage.FR -> when {
                overdueByKm && overdueByTime -> "Échu ($distanceUnit & durée)"
                overdueByKm -> "Dépassé de ${(-remKm!!).toInt()} $distanceUnit"
                overdueByTime -> "Dépassé de ${-remDays!!} j"
                soonByKm && remKm != null -> "Dans ${remKm.toInt()} $distanceUnit"
                soonByTime && remDays != null -> "Dans $remDays j"
                remKm != null && remDays != null -> "Dans ${remKm.toInt()} $distanceUnit ou ${formatShortDays(remDays, lang)}"
                remKm != null -> "Dans ${remKm.toInt()} $distanceUnit"
                remDays != null -> "Dans ${formatShortDays(remDays, lang)}"
                else -> "Planifié"
            }
            AppLanguage.AR -> when {
                overdueByKm && overdueByTime -> "مستحق (المسافة والمدة)"
                overdueByKm -> "متأخر بـ ${(-remKm!!).toInt()} $distanceUnit"
                overdueByTime -> "متأخر بـ ${-remDays!!} يوم"
                soonByKm && remKm != null -> "بعد ${remKm.toInt()} $distanceUnit"
                soonByTime && remDays != null -> "بعد $remDays يوم"
                remKm != null && remDays != null -> "بعد ${remKm.toInt()} $distanceUnit أو ${formatShortDays(remDays, lang)}"
                remKm != null -> "بعد ${remKm.toInt()} $distanceUnit"
                remDays != null -> "بعد ${formatShortDays(remDays, lang)}"
                else -> "مجدول"
            }
            AppLanguage.EN -> item.triggerSummary
        }
    }

    fun localizeUsedBaseline(item: UsedBaselineItem, lang: AppLanguage): Pair<String, String> {
        if (lang == AppLanguage.EN) return item.title to item.reason
        val localizedTitle = localizeTaskTitle(item.title, lang)
        val reason = when (item.id) {
            "used_check_0" -> when (lang) {
                AppLanguage.FR -> "Âge et grade inconnus du précédent propriétaire — repartez sur une base saine"
                AppLanguage.AR -> "عمر ونوع الزيت السابق غير معروفين — ابدأ بقاعدة نظيفة"
                AppLanguage.EN -> item.reason
            }
            "used_check_1" -> when (lang) {
                AppLanguage.FR -> "Remise à zéro économique de la transmission finale (niveau & fuites)"
                AppLanguage.AR -> "تجديد منخفض التكلفة لنقل الحركة النهائي (المستوى والتسربات)"
                AppLanguage.EN -> item.reason
            }
            "used_check_2" -> when (lang) {
                AppLanguage.FR -> "Contrôler l'épaisseur des plaquettes, disques et ressenti au levier"
                AppLanguage.AR -> "افحص سمك التيل والأقراص واستجابة مقبض الفرامل"
                AppLanguage.EN -> item.reason
            }
            "used_check_3" -> when (lang) {
                AppLanguage.FR -> "Vérifier craquelures de courroie, glaçage et usure des galets"
                AppLanguage.AR -> "تحقق من تشققات السير وتآكل البكرات والفارياتور"
                AppLanguage.EN -> item.reason
            }
            "used_check_4" -> when (lang) {
                AppLanguage.FR -> "Retrouver des démarrages à froid nets et une consommation optimale"
                AppLanguage.AR -> "لاستعادة التشغيل البارد السلس واستهلاك الوقود المثالي"
                AppLanguage.EN -> item.reason
            }
            "used_check_5" -> when (lang) {
                AppLanguage.FR -> "Contrôler la date DOT des pneus, la sculpture et le jeu de direction"
                AppLanguage.AR -> "افحص تاريخ تصنيع الإطارات DOT والنقشة وخلوص المقود"
                AppLanguage.EN -> item.reason
            }
            else -> item.reason
        }
        return localizedTitle to reason
    }

    data class LocalizedEvolutionNode(
        val label: String,
        val timeHint: String?,
        val items: List<String>
    )

    fun localizeEvolutionNode(
        node: EvolutionMilestoneNode,
        distanceUnit: String,
        scooterAgeDays: Int?,
        lang: AppLanguage
    ): LocalizedEvolutionNode {
        if (lang == AppLanguage.EN) {
            return LocalizedEvolutionNode(node.label, node.timeHint, node.items)
        }
        val label = if (node.isCurrentMarker) {
            when (lang) {
                AppLanguage.FR -> "Vous êtes ici • ${node.milestoneKm.toInt()} $distanceUnit"
                AppLanguage.AR -> "أنت هنا • ${node.milestoneKm.toInt()} $distanceUnit"
                AppLanguage.EN -> node.label
            }
        } else {
            "${node.milestoneKm.toInt()} $distanceUnit"
        }

        val timeHint = if (node.isCurrentMarker) {
            scooterAgeDays?.let {
                when (lang) {
                    AppLanguage.FR -> "Âge : ${formatShortDays(it, lang)}"
                    AppLanguage.AR -> "العمر: ${formatShortDays(it, lang)}"
                    AppLanguage.EN -> node.timeHint
                }
            }
        } else {
            node.timeHint?.let { raw ->
                localizeShortTimeHint(raw, lang)
            }
        }

        val items = node.items.map { entry ->
            if (entry.equals("Routine inspection", ignoreCase = true)) {
                when (lang) {
                    AppLanguage.FR -> "Contrôle de routine"
                    AppLanguage.AR -> "فحص دوري"
                    AppLanguage.EN -> entry
                }
            } else {
                // Format is "Title (ActionWord)"
                val parenIdx = entry.lastIndexOf(" (")
                if (parenIdx > 0 && entry.endsWith(")")) {
                    val rawTitle = entry.substring(0, parenIdx)
                    val rawActionWord = entry.substring(parenIdx + 2, entry.length - 1)
                    val locTitle = localizeTaskTitle(rawTitle, lang)
                    val locAction = localizeAction(rawActionWord, lang)
                    "$locTitle ($locAction)"
                } else {
                    localizeTaskTitle(entry, lang)
                }
            }
        }
        return LocalizedEvolutionNode(label = label, timeHint = timeHint, items = items)
    }

    private fun localizeShortTimeHint(raw: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return raw
        var s = raw
        if (lang == AppLanguage.FR) {
            s = s.replace(" mo", " mois")
            s = Regex("""(\d+)y\s+(\d+)m""").replace(s) { m -> "${m.groupValues[1]} a ${m.groupValues[2]} m" }
            s = Regex("""(\d+)y\b""").replace(s) { m -> "${m.groupValues[1]} an${if (m.groupValues[1] != "1") "s" else ""}" }
            s = Regex("""(\d+)d\b""").replace(s) { m -> "${m.groupValues[1]} j" }
        } else {
            s = s.replace(" mo", " شهر")
            s = Regex("""(\d+)y\s+(\d+)m""").replace(s) { m -> "${m.groupValues[1]} سنة ${m.groupValues[2]} شهر" }
            s = Regex("""(\d+)y\b""").replace(s) { m -> "${m.groupValues[1]} سنة" }
            s = Regex("""(\d+)d\b""").replace(s) { m -> "${m.groupValues[1]} يوم" }
        }
        return s
    }

    fun localizeCountry(country: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return country
        return when (country.trim().lowercase(Locale.ROOT)) {
            "taiwan" -> if (lang == AppLanguage.FR) "Taïwan" else "تايوان"
            "japan" -> if (lang == AppLanguage.FR) "Japon" else "اليابان"
            "china" -> if (lang == AppLanguage.FR) "Chine" else "الصين"
            "italy" -> if (lang == AppLanguage.FR) "Italie" else "إيطاليا"
            "france" -> if (lang == AppLanguage.FR) "France" else "فرنسا"
            "germany" -> if (lang == AppLanguage.FR) "Allemagne" else "ألمانيا"
            "morocco" -> if (lang == AppLanguage.FR) "Maroc" else "المغرب"
            else -> country
        }
    }

    fun localizeCooling(cooling: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN || cooling.isBlank()) return cooling
        var text = cooling
        val pairs = if (lang == AppLanguage.FR) {
            listOf(
                "Air / Liquid-cooled" to "Air / Liquide",
                "Liquid-cooled" to "Refroidi liquide",
                "Air-cooled" to "Refroidi par air",
                "Electric Hub Motor" to "Moteur moyeu électrique",
                "Twin" to "Bicylindre"
            )
        } else {
            listOf(
                "Air / Liquid-cooled" to "تبريد هوائي / سائل",
                "Liquid-cooled" to "تبريد سائل",
                "Air-cooled" to "تبريد هوائي",
                "Electric Hub Motor" to "محرك كهربائي مدمج",
                "Twin" to "ثنائي الأسطوانات"
            )
        }
        for ((src, dst) in pairs) {
            if (text.contains(src)) text = text.replace(src, dst)
        }
        return text
    }

    fun localizeServiceRecordTitle(record: ServiceRecord, lang: AppLanguage): String {
        if (record.title.isNotBlank()) return record.title
        if (record.tasks.isEmpty()) {
            return when (lang) {
                AppLanguage.FR -> "Entretien"
                AppLanguage.AR -> "صيانة"
                AppLanguage.EN -> "Service"
            }
        }
        return record.tasks.joinToString(" + ") { localizeTaskTitle(it, lang) }
    }

    fun localizeActivityItem(
        item: ActivityItem,
        extraStrings: ExtraStrings,
        lang: AppLanguage
    ): Pair<String, String> {
        val localizedTitle = when (item.type) {
            ActivityType.FUEL -> if (item.title == "Fuel Fill-Up") extraStrings.fuelFillUpFallback else item.title
            ActivityType.SERVICE -> localizeTaskTitle(item.title, lang)
            ActivityType.EXPENSE -> item.title
        }
        val localizedSubtitle = when (item.type) {
            ActivityType.EXPENSE -> {
                val matchedCat = ExpenseCategory.entries.firstOrNull { it.label.equals(item.subtitle, ignoreCase = true) }
                matchedCat?.localized(extraStrings) ?: item.subtitle
            }
            else -> item.subtitle
        }
        return localizedTitle to localizedSubtitle
    }
}
