package com.example.ui.i18n

import androidx.compose.runtime.Composable

/**
 * A single practical checklist section in the Moroccan <=50cc & <4 kW
 * Cyclomoteur Essentials card (FR default, AR proper RTL, EN).
 */
data class CycloEssentialsSection(
    val id: String,
    val title: String,
    val badge: String,
    val summary: String,
    val items: List<String>
)

/**
 * Trilingual (FR default, AR RTL, EN) strings for Pass 6:
 * - Zero-leak localized snackbars & micro-labels (T012)
 * - Moroccan <=50cc thermal & <4 kW electric cyclomoteur practical essentials
 */
data class Pass6Strings(
    // Snackbars (MainActivity)
    val snackMarkedDoneAtFmt: (String, Int, String) -> String,
    val snackBaselineCheckedFmt: (String) -> String,
    val snackAddedGuideRemindersFmt: (Int, String) -> String,
    val snackAllGuideRemindersExistFmt: (String) -> String,
    val snackPurchaseDateUpdated: String,
    val snackSavedUsedModelFmt: (String, Int) -> String,
    val snackSavedModelAddedRemindersFmt: (String, Int, Int) -> String,
    val snackSavedModelRemindersUpToDateFmt: (String, Int) -> String,
    val snackSavedModelSpecsFmt: (String, Int) -> String,
    val snackEngineOilDoneFmt: (Int, String) -> String,
    val snackTransmissionOilDoneFmt: (Int, String) -> String,

    // Micro-labels & draft expense notes
    val oilShort: String,
    val dayUnitShort: String,
    val recommendedBadgeNoteFmt: (String) -> String,
    val recommendedGearNote: String,
    val engineOilChangeNoteFmt: (String, String, Int) -> String,
    val gearboxChangeNoteFmt: (String, Int) -> String,

    // Moroccan <=50cc & <4 kW Cyclomoteur Practical Essentials Card
    val cycloCardTitle: String,
    val cycloCardSubtitle: String,
    val cycloBadgeLabel: String,
    val cycloProgressFmt: (Int, Int) -> String,
    val cycloResetBtn: String,
    val cycloEvSpecificTipTitle: String,
    val cycloEvSpecificTipBody: String,
    val cycloThermalOilTipTitle: String,
    val cycloThermalOilTipBody: String,
    val cycloSections: List<CycloEssentialsSection>
)

private val FrenchPass6Strings = Pass6Strings(
    snackMarkedDoneAtFmt = { title, odo, unit -> "« $title » validé à $odo $unit" },
    snackBaselineCheckedFmt = { title -> "« $title » vérifié — base d'entretien mise à jour" },
    snackAddedGuideRemindersFmt = { count, model -> "$count rappel${if (count > 1) "s" else ""} ajouté${if (count > 1) "s" else ""} depuis le guide $model" },
    snackAllGuideRemindersExistFmt = { model -> "Tous les rappels du guide $model sont déjà ajoutés" },
    snackPurchaseDateUpdated = "Date de mise en circulation enregistrée — suivi personnalisé",
    snackSavedUsedModelFmt = { model, year -> "$model ($year • Occasion) enregistré — check-list Jour 1 prête dans Entretien" },
    snackSavedModelAddedRemindersFmt = { model, year, added -> "$model ($year) enregistré + $added rappel${if (added > 1) "s" else ""} ajouté${if (added > 1) "s" else ""}" },
    snackSavedModelRemindersUpToDateFmt = { model, year -> "$model ($year) enregistré — rappels déjà à jour" },
    snackSavedModelSpecsFmt = { model, year -> "Fiche & guide $model ($year) enregistrés" },
    snackEngineOilDoneFmt = { odo, unit -> "Vidange huile moteur validée à $odo $unit" },
    snackTransmissionOilDoneFmt = { odo, unit -> "Vidange huile transmission validée à $odo $unit" },

    oilShort = "Huile",
    dayUnitShort = "j",
    recommendedBadgeNoteFmt = { badge -> "Recommandé ($badge)" },
    recommendedGearNote = "Équipement recommandé",
    engineOilChangeNoteFmt = { viscosity, std, ml -> "$viscosity $std • Vidange $ml ml" },
    gearboxChangeNoteFmt = { sku, ml -> "Réf. $sku • Vidange transmission $ml ml" },

    cycloCardTitle = "Essentiels Cyclomoteur Maroc (≤50cc & <4 kW)",
    cycloCardSubtitle = "Réflexes pratiques Permis AM, NARSA, assurance & rodage ville (Casablanca / Marrakech)",
    cycloBadgeLabel = "Maroc ≤50cc / <4 kW",
    cycloProgressFmt = { done, total -> "$done / $total points vérifiés" },
    cycloResetBtn = "Réinitialiser",
    cycloEvSpecificTipTitle = "Spécial Électrique <4 kW (Yadea / TAILG)",
    cycloEvSpecificTipBody = "Même règle Permis AM + homologation NARSA + plaque cyclomoteur + assurance RC obligatoire que le 50cc. Rechargez à l'abri de la chaleur (20–80 % au quotidien) et vérifiez la pression des pneus tous les 15 jours.",
    cycloThermalOilTipTitle = "Spécial 50cc 4T (KYMCO Agility 50 / SYM 50cc)",
    cycloThermalOilTipBody = "Huile moteur IPONE R4000 Scoot 10W-40 (JASO MB, ~700 ml à la vidange) tous les 2 000 km + huile transmission IPONE Transcoot 80W-90 (tube 125 ml, ~100–110 ml) tous les 5 000 km.",
    cycloSections = listOf(
        CycloEssentialsSection(
            id = "narsa",
            title = "Permis AM & Dossier NARSA",
            badge = "Légal",
            summary = "Papiers obligatoires pour circuler sereinement en ≤50cc thermique ou <4 kW électrique",
            items = listOf(
                "Permis AM (dès 14 ans) ou permis B/A1/A valide sur soi à chaque trajet",
                "Titre de propriété / Carte Grise NARSA & certificat d'homologation conformes au numéro de châssis (VIN)",
                "Plaque d'immatriculation cyclomoteur homologuée, lisible et solidement fixée à l'arrière",
                "Garder une copie numérique (onglet Documents) de la CIN, carte grise et reçu d'achat"
            )
        ),
        CycloEssentialsSection(
            id = "road_readiness",
            title = "Assurance Cyclomoteur & Prêt pour la Route",
            badge = "Sécurité",
            summary = "Contrôles rapides anti-amende et adhérence sur chaussée marocaine",
            items = listOf(
                "Attestation d'assurance RC (R1) originale en cours de validité toujours sur soi (+ option R20 conducteur recommandée)",
                "Casque homologué ECE 22.06 attaché + blouson moto CE & gants (obligatoire conducteur et passager)",
                "Vérifier rétroviseurs, feu de croisement, feu stop, clignotants et klaxon avant de partir",
                "Pneus : pression à froid contrôlée tous les 15 jours — Michelin City Grip 2 recommandé pour l'adhérence sur sol mouillé et bandes blanches"
            )
        ),
        CycloEssentialsSection(
            id = "rodage_care",
            title = "Rodage 50cc, Démarrage à Froid & Poussière Urbaine",
            badge = "Entretien",
            summary = "Prolonger la durée de vie moteur dans le trafic dense de Casablanca & Marrakech",
            items = listOf(
                "Rodage (0–500 / 1 000 km) : monter en régime progressivement sans jamais ouvrir poignée en coin à froid",
                "Démarrage à froid : laisser tourner 30 à 60 secondes au ralenti et rouler doux les 2 premiers kilomètres",
                "Poussière urbaine (Casablanca / Marrakech) : nettoyer le filtre à air & mousse CVT tous les 2 000 km",
                "Vidanges 4T 50cc : IPONE R4000 10W-40 (700–800 ml) + contrôle jauge tous les 1 000 km & huile transmission Transcoot 80W-90 (100–110 ml)"
            )
        )
    )
)

private val ArabicPass6Strings = Pass6Strings(
    snackMarkedDoneAtFmt = { title, odo, unit -> "تم تسجيل « $title » عند $odo $unit" },
    snackBaselineCheckedFmt = { title -> "تم التحقق من « $title » وتحديث سجل الصيانة" },
    snackAddedGuideRemindersFmt = { count, model -> "تمت إضافة $count تذكير من دليل $model" },
    snackAllGuideRemindersExistFmt = { model -> "جميع تذكيرات دليل $model مضافة بالفعل" },
    snackPurchaseDateUpdated = "تم تحديث تاريخ بدء السير — تم تخصيص جدول الصيانة",
    snackSavedUsedModelFmt = { model, year -> "تم حفظ $model ($year • مستعمل) — قائمة فحص اليوم الأول جاهزة في الصيانة" },
    snackSavedModelAddedRemindersFmt = { model, year, added -> "تم حفظ $model ($year) وإضافة $added تذكير صيانة" },
    snackSavedModelRemindersUpToDateFmt = { model, year -> "تم حفظ $model ($year) — التذكيرات محدّثة بالفعل" },
    snackSavedModelSpecsFmt = { model, year -> "تم حفظ مواصفات ودليل $model ($year)" },
    snackEngineOilDoneFmt = { odo, unit -> "تم تسجيل تغيير زيت المحرك عند $odo $unit" },
    snackTransmissionOilDoneFmt = { odo, unit -> "تم تسجيل تغيير زيت ناقل الحركة عند $odo $unit" },

    oilShort = "الزيت",
    dayUnitShort = "يوم",
    recommendedBadgeNoteFmt = { badge -> "موصى به ($badge)" },
    recommendedGearNote = "تجهيز موصى به",
    engineOilChangeNoteFmt = { viscosity, std, ml -> "$viscosity $std • تغيير $ml مل" },
    gearboxChangeNoteFmt = { sku, ml -> "مرجع $sku • تغيير زيت النقل $ml مل" },

    cycloCardTitle = "أساسيات الدراجة الخفيفة بالمغرب (≤50cc و <4 kW)",
    cycloCardSubtitle = "دليل عملي لرخصة AM وNARSA والتأمين والتليين في مدن المغرب (الدار البيضاء / مراكش)",
    cycloBadgeLabel = "المغرب ≤50cc / <4 kW",
    cycloProgressFmt = { done, total -> "تم التحقق من $done / $total نقطة" },
    cycloResetBtn = "إعادة ضبط",
    cycloEvSpecificTipTitle = "خاص بالسكوتر الكهربائي <4 kW (Yadea / TAILG)",
    cycloEvSpecificTipBody = "نفس قواعد رخصة AM ومصادقة NARSA واللوحة الخلفية وتأمين RC الإجباري مثل 50cc. اشحن بعيداً عن الحرارة المباشرة (20–80% يومياً) وراقب ضغط الإطارات كل أسبوعين.",
    cycloThermalOilTipTitle = "خاص بمحركات 50cc رباعية الأشواط (KYMCO Agility 50 / SYM 50cc)",
    cycloThermalOilTipBody = "زيت المحرك IPONE R4000 Scoot 10W-40 (معيار JASO MB، حوالي 700 مل عند التغيير) كل 2,000 كم + زيت النقل IPONE Transcoot 80W-90 (أنبوب 125 مل، 100–110 مل) كل 5,000 كم.",
    cycloSections = listOf(
        CycloEssentialsSection(
            id = "narsa",
            title = "رخصة السياقة AM وملف NARSA",
            badge = "قانوني",
            summary = "الوثائق الإلزامية للسير القانوني بدراجة ≤50cc بنزين أو <4 kW كهربائية",
            items = listOf(
                "حمل رخصة السياقة AM (من 14 سنة) أو رخصة B/A1/A سارية المفعول في كل رحلة",
                "سند الملكية / البطاقة الرمادية NARSA وشهادة المصادقة المطابقة لرقم الهيكل (VIN)",
                "لوحة ترقيم الدراجة الخفيفة مطابقة للمعايير، واضحة ومثبتة بإحكام في الخلف",
                "الاحتفاظ بنسخة رقمية (قسم الوثائق) من البطاقة الوطنية والبطاقة الرمادية وفاتورة الشراء"
            )
        ),
        CycloEssentialsSection(
            id = "road_readiness",
            title = "تأمين الدراجة والجاهزية للطريق",
            badge = "سلامة",
            summary = "فحوصات سريعة لتفادي المخالفات وضمان الثبات على الطرق المغربية",
            items = listOf(
                "شهادة التأمين الأصلية (RC / R1) سارية المفعول معك دائماً (+ ضمان السائق R20 موصى به بشدة)",
                "خوذة مصادق عليها ECE 22.06 مربوطة جيداً + سترة حماية CE وقفازات (إلزامية للسائق والمرافق)",
                "التحقق من المرايا والأضواء الأمامية وضوء الفرامل والإشارات والمنبّه قبل الانطلاق",
                "الإطارات: فحص الضغط على البارد كل 15 يوماً — يُنصح بإطارات Michelin City Grip 2 للثبات على الطرق المبللة"
            )
        ),
        CycloEssentialsSection(
            id = "rodage_care",
            title = "تليين 50cc، التشغيل البارد وغبار المدينة",
            badge = "صيانة",
            summary = "لإطالة عمر المحرك في زحام الدار البيضاء ومراكش",
            items = listOf(
                "فترة التليين (أول 500–1,000 كم): رفع السرعة تدريجياً دون فتح المقبض بالكامل والمحرك بارد",
                "التشغيل البارد صباحاً: اترك المحرك يدور 30–60 ثانية ثم سر بهدوء خلال أول كيلومترين",
                "غبار المدينة (الدار البيضاء / مراكش): نظّف فلتر الهواء وإسفنجة الـ CVT كل 2,000 كم",
                "زيوت 50cc 4T: زيت IPONE R4000 10W-40 (700–800 مل) مع فحص المستوى كل 1,000 كم وزيت النقل Transcoot 80W-90 (100–110 مل)"
            )
        )
    )
)

private val EnglishPass6Strings = Pass6Strings(
    snackMarkedDoneAtFmt = { title, odo, unit -> "Marked \"$title\" done at $odo $unit" },
    snackBaselineCheckedFmt = { title -> "Checked \"$title\" & updated service baseline" },
    snackAddedGuideRemindersFmt = { count, model -> "Added $count reminder${if (count != 1) "s" else ""} from $model guide" },
    snackAllGuideRemindersExistFmt = { model -> "All $model guide reminders are already added" },
    snackPurchaseDateUpdated = "Updated registration date — Care schedule personalized",
    snackSavedUsedModelFmt = { model, year -> "Saved $model ($year • Used) — Day-1 checklist ready in Care" },
    snackSavedModelAddedRemindersFmt = { model, year, added -> "Saved $model ($year) & added $added reminder${if (added != 1) "s" else ""}" },
    snackSavedModelRemindersUpToDateFmt = { model, year -> "Saved $model ($year) — reminders already up to date" },
    snackSavedModelSpecsFmt = { model, year -> "Saved $model ($year) specs & guide" },
    snackEngineOilDoneFmt = { odo, unit -> "Marked Engine Oil changed at $odo $unit" },
    snackTransmissionOilDoneFmt = { odo, unit -> "Marked Transmission Gear Oil changed at $odo $unit" },

    oilShort = "Oil",
    dayUnitShort = "d",
    recommendedBadgeNoteFmt = { badge -> "Recommended ($badge)" },
    recommendedGearNote = "Recommended gear",
    engineOilChangeNoteFmt = { viscosity, std, ml -> "$viscosity $std • $ml ml change" },
    gearboxChangeNoteFmt = { sku, ml -> "SKU $sku • $ml ml gearbox change" },

    cycloCardTitle = "Morocco Cyclomoteur Essentials (≤50cc & <4 kW)",
    cycloCardSubtitle = "Practical Permis AM, NARSA, insurance & city break-in habits (Casablanca / Marrakech)",
    cycloBadgeLabel = "Morocco ≤50cc / <4 kW",
    cycloProgressFmt = { done, total -> "$done / $total checks completed" },
    cycloResetBtn = "Reset",
    cycloEvSpecificTipTitle = "Electric <4 kW Tip (Yadea / TAILG)",
    cycloEvSpecificTipBody = "Same Permis AM, NARSA homologation, cyclomoteur plate, and mandatory RC insurance rules as 50cc petrol. Charge away from direct heat (20–80% daily) and check cold tire pressure every 2 weeks.",
    cycloThermalOilTipTitle = "50cc 4-Stroke Oil Tip (KYMCO Agility 50 / SYM 50cc)",
    cycloThermalOilTipBody = "Use IPONE R4000 Scoot 10W-40 (JASO MB, ~700 ml oil change) every 2,000 km + IPONE Transcoot 80W-90 (125 ml nozzle tube, ~100–110 ml fill) every 5,000 km.",
    cycloSections = listOf(
        CycloEssentialsSection(
            id = "narsa",
            title = "Permis AM & NARSA Paperwork",
            badge = "Legal",
            summary = "Mandatory registration & licensing checks for ≤50cc petrol and <4 kW electric scooters",
            items = listOf(
                "Carry a valid Permis AM (from age 14) or valid B / A1 / A driving licence on every ride",
                "NARSA registration / titre de propriété & homologation certificate matching the frame VIN",
                "Compliant cyclomoteur rear licence plate, clean, legible, and securely mounted",
                "Store digital backups (Documents tab) of your CIN, carte grise, and purchase invoice"
            )
        ),
        CycloEssentialsSection(
            id = "road_readiness",
            title = "Cyclomoteur Insurance & Road Readiness",
            badge = "Safety",
            summary = "Quick anti-fine checks and wet-road grip readiness across Morocco",
            items = listOf(
                "Valid original RC (R1) insurance attestation on board at all times (+ R20 rider cover strongly advised)",
                "Fastened ECE 22.06 certified helmet + CE riding jacket & gloves (mandatory for rider and passenger)",
                "Check mirrors, headlight, brake light, indicators, and horn before setting off",
                "Tires: check cold pressure every 2 weeks — Michelin City Grip 2 recommended for wet urban asphalt and painted lines"
            )
        ),
        CycloEssentialsSection(
            id = "rodage_care",
            title = "50cc Break-In (Rodage), Cold Starts & Urban Dust",
            badge = "Care",
            summary = "Keep small-displacement engines healthy in Casablanca & Marrakech traffic",
            items = listOf(
                "Break-in (first 500–1,000 km): build RPM progressively and avoid full-throttle starts on a cold engine",
                "Cold-start routine: let the engine idle 30–60 seconds and ride gently for the first 2 km",
                "Urban dust (Casablanca / Marrakech): clean air filter & CVT cooling foam every 2,000 km",
                "4T 50cc fluids: IPONE R4000 10W-40 (700–800 ml) + dipstick check every 1,000 km & Transcoot 80W-90 gear oil (100–110 ml)"
            )
        )
    )
)

fun pass6StringsFor(language: AppLanguage): Pass6Strings = when (language) {
    AppLanguage.FR -> FrenchPass6Strings
    AppLanguage.AR -> ArabicPass6Strings
    AppLanguage.EN -> EnglishPass6Strings
}

val pass6Strings: Pass6Strings
    @Composable get() = pass6StringsFor(LocalAppStrings.current.language)
