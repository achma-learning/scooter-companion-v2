package com.example.ui.i18n

/**
 * Localized strings (EN / FR / AR) for Fuel price hints, Engine Oil Care steps,
 * and Transmission Gear Oil Care steps that were previously hardcoded in English.
 */
object CareDetailStrings {

    // ---- Fuel price input hints & quick chips ----
    fun fuelEditingSaved(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Editing saved station price"
        AppLanguage.FR -> "Modification du prix enregistré"
        AppLanguage.AR -> "تعديل سعر المحطة المحفوظ"
    }

    fun fuelPrefilledLast(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Pre-filled from your last station fill-up • editable"
        AppLanguage.FR -> "Pré-rempli d'après votre dernier plein • modifiable"
        AppLanguage.AR -> "معبّأ تلقائيًا من آخر تعبئة وقود • قابل للتعديل"
    }

    fun fuelUsingCountryRef(lang: AppLanguage, countryName: String): String = when (lang) {
        AppLanguage.EN -> "Using $countryName ref (dailyfuels.com) • editable"
        AppLanguage.FR -> "Prix de référence $countryName (dailyfuels.com) • modifiable"
        AppLanguage.AR -> "السعر المرجعي لـ $countryName (dailyfuels.com) • قابل للتعديل"
    }

    fun fuelCustomPrice(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Custom station price"
        AppLanguage.FR -> "Prix personnalisé de la station"
        AppLanguage.AR -> "سعر محطة مخصص"
    }

    fun fuelEnterPricePerUnit(lang: AppLanguage, volumeUnit: String): String = when (lang) {
        AppLanguage.EN -> "Enter your station's price per $volumeUnit"
        AppLanguage.FR -> "Saisissez le prix par $volumeUnit à la station"
        AppLanguage.AR -> "أدخل سعر المحطة لكل $volumeUnit"
    }

    fun fuelLastChip(lang: AppLanguage, formattedPrice: String): String = when (lang) {
        AppLanguage.EN -> "Last: $formattedPrice"
        AppLanguage.FR -> "Dernier : $formattedPrice"
        AppLanguage.AR -> "الأخير: $formattedPrice"
    }

    fun fuelRefChip(lang: AppLanguage, countryCode: String, formattedPrice: String): String = when (lang) {
        AppLanguage.EN -> "$countryCode ref: $formattedPrice"
        AppLanguage.FR -> "Réf. $countryCode : $formattedPrice"
        AppLanguage.AR -> "مرجع $countryCode: $formattedPrice"
    }

    // ---- Engine Oil Care Sheet ----
    fun fourStrokeLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "4-Stroke Engine"
        AppLanguage.FR -> "Moteur 4 temps"
        AppLanguage.AR -> "محرك رباعي الأشواط"
    }

    fun engineOilSteps(lang: AppLanguage, changeVolumeMl: Int, productName: String): List<String> = when (lang) {
        AppLanguage.EN -> listOf(
            "Place the scooter on its main stand on level ground with the engine off and slightly warm (avoid hot exhaust burns).",
            "Remove the oil dipstick and place a drain pan under the engine.",
            "Remove the drain bolt and drain the old oil completely. Clean the oil strainer screen and reinstall it.",
            "Reinstall and tighten the drain bolt, then refill about $changeVolumeMl ml of $productName.",
            "Firmly reinstall the dipstick, start & warm up briefly, stop for 20–30 seconds, then re-check the level by inserting the dipstick WITHOUT screwing it in."
        )
        AppLanguage.FR -> listOf(
            "Placez le scooter sur la béquille centrale sur sol plat, moteur coupé et tiède (attention aux brûlures sur le pot).",
            "Dévissez la jauge d'huile et placez un bac de récupération sous le moteur.",
            "Retirez le bouchon de vidange et laissez l'ancienne huile s'écouler entièrement. Nettoyez la crépine et remontez-la.",
            "Resserrez le bouchon de vidange, puis versez environ $changeVolumeMl ml de $productName.",
            "Revissez la jauge, démarrez brièvement, coupez le moteur 20 à 30 secondes puis vérifiez le niveau en posant la jauge SANS la visser."
        )
        AppLanguage.AR -> listOf(
            "ضع السكوتر على الحامل الأوسط على أرض مستوية والمحرك مطفأ ودافئ قليلًا (تجنب لمس العادم الساخن).",
            "انزع مقياس الزيت وضع وعاء التصريف أسفل المحرك.",
            "فك برغي التصريف واترك الزيت القديم يخرج بالكامل، ثم نظّف المصفاة الشبكية وأعد تركيبها.",
            "أعد تركيب وشد برغي التصريف، ثم املأ نحو $changeVolumeMl مل من $productName.",
            "أعد تركيب المقياس بإحكام، شغّل المحرك قليلًا ثم أطفئه 20–30 ثانية وأعد فحص المستوى بإدخال المقياس دون ربطه."
        )
    }

    fun engineOilBottleWarning(
        lang: AppLanguage,
        bottlesNeeded: Int,
        totalBoughtMl: Int,
        changeVolumeMl: Int,
        leftoverMl: Int,
        breakInNote: String
    ): String {
        val base = when (lang) {
            AppLanguage.EN -> if (bottlesNeeded == 1) {
                "Do not pour the full 1 L bottle in — refill only $changeVolumeMl ml (~$leftoverMl ml left over)."
            } else {
                "Requires $bottlesNeeded× 1 L bottles ($totalBoughtMl ml total) — refill only $changeVolumeMl ml (~$leftoverMl ml left over for top-ups)."
            }
            AppLanguage.FR -> if (bottlesNeeded == 1) {
                "Ne versez pas tout le bidon de 1 L — mettez uniquement $changeVolumeMl ml (il restera ~$leftoverMl ml)."
            } else {
                "Prévoir $bottlesNeeded bidons de 1 L ($totalBoughtMl ml au total) — mettez uniquement $changeVolumeMl ml (~$leftoverMl ml restants pour l'appoint)."
            }
            AppLanguage.AR -> if (bottlesNeeded == 1) {
                "لا تسكب عبوة 1 لتر بالكامل — املأ $changeVolumeMl مل فقط (سيتبقى نحو $leftoverMl مل)."
            } else {
                "يتطلب $bottlesNeeded عبوات سعة 1 لتر ($totalBoughtMl مل إجمالًا) — املأ $changeVolumeMl مل فقط (يتبقى نحو $leftoverMl مل للتزويد)."
            }
        }
        return if (breakInNote.isNotBlank()) "$base $breakInNote" else base
    }

    fun engineOilBreakInSpec(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "300, 1,000, 3,000 km • Seller's Manual: SAE 15W-40 API SF/SG • Maroc Passport: 15W-50 early"
        AppLanguage.FR -> "300, 1 000, 3 000 km • Manuel vendeur : SAE 15W-40 API SF/SG • Passeport Maroc : 15W-50 rodage"
        AppLanguage.AR -> "300، 1,000، 3,000 كم • دليل البائع: SAE 15W-40 API SF/SG • دفتر المغرب: 15W-50 للتليين"
    }

    fun engineOilRegularInterval(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Every 2,000 km (p.38 emission tip: 1,000 km) • SAE 15W-40 API SF/SG / Passport 10W-40 JASO MB from 5,000 km • Check dipstick every 1,000 km"
        AppLanguage.FR -> "Tous les 2 000 km (p.38 conseil émissions : 1 000 km) • SAE 15W-40 API SF/SG / Passeport 10W-40 JASO MB dès 5 000 km • Jauge tous les 1 000 km"
        AppLanguage.AR -> "كل 2,000 كم (ص 38 نصيحة الانبعاثات: 1,000 كم) • SAE 15W-40 API SF/SG أو دفتر 10W-40 JASO MB من 5,000 كم • فحص المقياس كل 1,000 كم"
    }

    // ---- Transmission Gear Oil Care Sheet ----
    fun gearboxLabel(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Gearbox / Final Drive"
        AppLanguage.FR -> "Boîte relais / Transmission finale"
        AppLanguage.AR -> "علبة التروس / ناقل الحركة الخلفي"
    }

    fun transmissionSteps(lang: AppLanguage, changeVolumeMl: Int, productName: String): List<String> = when (lang) {
        AppLanguage.EN -> listOf(
            "Place the scooter on its main stand on level ground. After stopping the engine, wait 2–3 minutes so the oil settles.",
            "Put a drain pan beneath the rear gearbox, remove the check/filler bolt first, then remove the lower drain bolt.",
            "Let the old gear oil drain completely. Reinstall and securely tighten the drain bolt.",
            "Squeeze in about $changeVolumeMl ml of $productName through the check-bolt hole until the oil reaches the lower edge of the hole.",
            "Reinstall and tighten the check bolt securely, wipe off any residue with a clean rag, and inspect for leaks."
        )
        AppLanguage.FR -> listOf(
            "Placez le scooter sur la béquille centrale sur sol plat. Après l'arrêt du moteur, patientez 2 à 3 minutes.",
            "Placez un bac sous le réducteur arrière, retirez d'abord la vis supérieure de remplissage, puis la vis inférieure de vidange.",
            "Laissez l'ancienne huile de pont s'écouler entièrement. Remontez et serrez fermement la vis de vidange.",
            "Injectez environ $changeVolumeMl ml de $productName par l'orifice de remplissage jusqu'au bord inférieur du trou.",
            "Resserrez la vis de remplissage, essuyez toute trace d'huile avec un chiffon propre et vérifiez l'absence de fuite."
        )
        AppLanguage.AR -> listOf(
            "ضع السكوتر على الحامل الأوسط على أرض مستوية، وانتظر 2–3 دقائق بعد إطفاء المحرك حتى يستقر الزيت.",
            "ضع وعاء التصريف أسفل علبة التروس الخلفية، فك برغي التعبئة العلوي أولًا ثم برغي التصريف السفلي.",
            "اترك زيت التروس القديم يخرج بالكامل، ثم أعد تركيب وشد برغي التصريف بإحكام.",
            "اضغط نحو $changeVolumeMl مل من $productName عبر فتحة الفحص حتى يصل الزيت إلى حافتها السفلية.",
            "أعد تركيب وشد برغي الفحص بإحكام، امسح أي بقايا زيت بقطعة قماش نظيفة وتأكد من عدم وجود تسريب."
        )
    }

    fun transmissionTubeWarning(
        lang: AppLanguage,
        tubesNeeded: Int,
        bottleVolumeMl: Int,
        changeVolumeMl: Int,
        totalBoughtMl: Int,
        leftoverMl: Int
    ): String = when (lang) {
        AppLanguage.EN -> if (tubesNeeded == 1) {
            "Do not squeeze the entire $bottleVolumeMl ml tube in. Fill only $changeVolumeMl ml to the lower edge of the check-bolt hole (~$leftoverMl ml stays left over)."
        } else {
            "Requires $tubesNeeded× $bottleVolumeMl ml tubes ($totalBoughtMl ml total). Fill only $changeVolumeMl ml to the lower edge of the check-bolt hole (~$leftoverMl ml stays left over)."
        }
        AppLanguage.FR -> if (tubesNeeded == 1) {
            "Ne videz pas tout le tube de $bottleVolumeMl ml. Remplissez uniquement $changeVolumeMl ml jusqu'au bord inférieur de l'orifice (~$leftoverMl ml restants)."
        } else {
            "Prévoir $tubesNeeded tubes de $bottleVolumeMl ml ($totalBoughtMl ml au total). Remplissez uniquement $changeVolumeMl ml (~$leftoverMl ml restants)."
        }
        AppLanguage.AR -> if (tubesNeeded == 1) {
            "لا تفرغ الأنبوب بالكامل ($bottleVolumeMl مل). املأ $changeVolumeMl مل فقط حتى الحافة السفلية لفتحة الفحص (يتبقى نحو $leftoverMl مل)."
        } else {
            "يتطلب $tubesNeeded أنابيب سعة $bottleVolumeMl مل ($totalBoughtMl مل إجمالًا). املأ $changeVolumeMl مل فقط (يتبقى نحو $leftoverMl مل)."
        }
    }

    fun driversManualTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Seller's Manual (p.33 / p.39)"
        AppLanguage.FR -> "Manuel vendeur (p.33 / p.39)"
        AppLanguage.AR -> "دليل البائع الممسوح (ص 33 / 39)"
    }

    fun driversManualSpec(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "300 km (p.39 also 1,000 km), then every 5,000 km • SAE 90 (100 ml / 110 ml full)"
        AppLanguage.FR -> "300 km (p.39 aussi 1 000 km), puis tous les 5 000 km • SAE 90 (100 ml / 110 ml total)"
        AppLanguage.AR -> "300 كم (ص 39 أيضًا 1,000 كم)، ثم كل 5,000 كم • SAE 90 (100 مل / 110 مل كلي)"
    }

    fun marocPassportTitle(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "Morocco Warranty Passport"
        AppLanguage.FR -> "Passeport garantie Maroc"
        AppLanguage.AR -> "دفتر الضمان بالمغرب"
    }

    fun marocPassportSpec(lang: AppLanguage): String = when (lang) {
        AppLanguage.EN -> "300 km, 1,000 km, then every 2,000 km • 80W-90"
        AppLanguage.FR -> "300 km, 1 000 km, puis tous les 2 000 km • 80W-90"
        AppLanguage.AR -> "300 كم، 1,000 كم، ثم كل 2,000 كم • 80W-90"
    }
}
