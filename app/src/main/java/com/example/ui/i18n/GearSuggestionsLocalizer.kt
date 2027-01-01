package com.example.ui.i18n

import com.example.data.catalog.GearSuggestion

/**
 * Pure, JVM-testable trilingual (FR default, AR RTL, EN) localizer for all 27
 * GearSuggestionsCatalog entries (top cases, helmets, intercoms, gloves, jacket,
 * Michelin City Grip 2 tires, and IPONE oils & cleaners).
 */
object GearSuggestionsLocalizer {

    private data class LocalizedGear(
        val title: String,
        val badge: String?,
        val highlights: List<String>,
        val description: String,
        val priceUsdLabel: String? = null,
        val priceMadLabel: String? = null
    )

    private val frMap: Map<String, LocalizedGear> = mapOf(
        "top_case_29l" to LocalizedGear(
            title = "Top-case 29 L (Guide taille)",
            badge = "Compact",
            highlights = listOf("29 Litres", "Format ville compact"),
            description = "Un coffre léger et compact qui accueille facilement les affaires du quotidien sans alourdir la conduite en trafic urbain serré."
        ),
        "top_case_33l" to LocalizedGear(
            title = "Top-case 33 L (Idéal urbain)",
            badge = "Meilleur choix",
            highlights = listOf("33 Litres", "Choix optimal"),
            description = "Le format idéal pour les trajets quotidiens — équilibre parfait entre rangement d'un casque, aérodynamique et stabilité sur porte-bagages 50cc–125cc."
        ),
        "top_case_36l" to LocalizedGear(
            title = "Top-case 36 L (Guide taille)",
            badge = "Grand",
            highlights = listOf("36 Litres", "Spacieux"),
            description = "Un peu plus spacieux, très pratique si vous transportez régulièrement des courses, un sac ou un casque plus volumineux."
        ),
        "givi_micro2_30l" to LocalizedGear(
            title = "GIVI 30 L Monolock (Micro 2)",
            badge = "GIVI • 650 MAD",
            highlights = listOf("30 Litres", "Monolock", "GIVI Italie"),
            description = "Top-case compact GIVI 30 L Monolock (charnière Micro 2) disponible chez Culture Moto. Format léger idéal pour la ville en 50cc–125cc."
        ),
        "givi_roll_tail_bag_33l" to LocalizedGear(
            title = "Sac de selle GIVI Roll 33 L",
            badge = "GIVI • Étanche",
            highlights = listOf("33 Litres", "Fermeture roll-top", "Bagage souple"),
            description = "Sac arrière étanche GIVI 33 L à fermeture enroulable chez Culture Moto — se sangle sur la selle passager ou le porte-bagages pour les escapades sans coffre rigide."
        ),
        "givi_top_case_36l" to LocalizedGear(
            title = "GIVI 36 L Top-case (Catadioptres rouges)",
            badge = "GIVI • Populaire",
            highlights = listOf("36 Litres", "Catadioptres rouges", "Casque + affaires"),
            description = "Top-case noir GIVI 36 L très populaire chez Culture Moto avec catadioptres rouges haute visibilité. Loge un casque intégral ou jet + gants et tenue de pluie."
        ),
        "givi_top_case_36l_smoked" to LocalizedGear(
            title = "GIVI 36 L Top-case (Fumé Tech)",
            badge = "GIVI • Fumé",
            highlights = listOf("36 Litres", "Catadioptres fumés", "Look sobre"),
            description = "Édition catadioptres fumés/métallisés du GIVI 36 L chez Culture Moto — style discret parfait pour les scooters noir mat, gris ou maxi-scooters modernes."
        ),
        "givi_leg_bag_3l" to LocalizedGear(
            title = "Sacoche de jambe GIVI 3 L",
            badge = "GIVI • 480 MAD",
            highlights = listOf("3 Litres", "Accès rapide", "Papiers & téléphone"),
            description = "Sacoche de cuisse compacte GIVI 3 L chez Culture Moto pour garder carte grise, attestation d'assurance, téléphone, portefeuille et monnaie à portée de main."
        ),
        "givi_cargo_bag_15l" to LocalizedGear(
            title = "Sac Cargo étanche GIVI 15 L",
            badge = "GIVI • Étanche",
            highlights = listOf("15 Litres", "100 % étanche", "Plancher plat / porte-bagages"),
            description = "Sac cargo étanche GIVI 15 L disponible chez Culture Moto — se pose sur le plancher plat ou le porte-bagages pour protéger PC et documents sous la pluie hivernale."
        ),
        "givi_high_vis_vest_en1150" to LocalizedGear(
            title = "Gilet Haute Visibilité GIVI (EN 1150)",
            badge = "GIVI • EN 1150",
            highlights = listOf("Certifié EN 1150", "Visibilité nocturne", "Fermeture zip"),
            description = "Gilet moto haute visibilité GIVI certifié EN 1150 qui ne flotte pas à haute vitesse. Indispensable de nuit, par brouillard et sur routes périurbaines au Maroc."
        ),
        "givi_windscreen_kymco_dtx360" to LocalizedGear(
            title = "Bulle haute GIVI pour KYMCO DTX 360",
            badge = "GIVI • DTX 360",
            highlights = listOf("Protection touring", "KYMCO DTX 360", "Montage direct"),
            description = "Pare-brise touring GIVI spécifique au KYMCO DTX 360 chez Culture Moto — réduit efficacement la pression du vent et la fatigue sur voie rapide."
        ),
        "givi_monolock_45l" to LocalizedGear(
            title = "GIVI 45 L Monolock / V45 Arena",
            badge = "GIVI • XL",
            highlights = listOf("45 Litres", "Monolock", "Touring"),
            description = "Grand top-case touring GIVI 45 L (V45 Arena Tech ~2 200 MAD ; Riviera 46 L ~2 000 MAD). Vérifiez la charge max de votre porte-bagages (ex. 5 kg sur petits scooters)."
        ),
        "jet_helmet_double_visor" to LocalizedGear(
            title = "Casque Jet (Double visière)",
            badge = "ECE 22.06",
            highlights = listOf("Certifié ECE 22.06", "Visière claire + solaire", "Premier choix"),
            description = "Le point de départ idéal en ville : choisissez un casque jet avec visière claire externe + écran solaire interne, homologué ECE 22.06. Un budget supérieur offre coque plus solide, optique plus nette et meilleure ventilation."
        ),
        "ls2_airflow_jet" to LocalizedGear(
            title = "LS2 Airflow (OF562) Jet",
            badge = "Jet Budget • 800 MAD",
            highlights = listOf("Homologué ECE", "Coque HPTT légère", "Top rapport qualité/prix"),
            description = "Référence budget des casques jet urbains au Maroc (~800 MAD). Coque HPTT légère (~950 g), visière anti-rayures, double ventilation supérieure, boucle micrométrique et intérieur lavable."
        ),
        "nolan_n40_5_06_034" to LocalizedGear(
            title = "Nolan N40-5 06 Crosswalk N-Com (034)",
            badge = "ECE 22.06 • Jet",
            highlights = listOf("Coque Lexan", "Écran solaire VPS", "Prédisposé N-Com"),
            description = "Casque jet urbain italien de référence chez Culture Moto. Norme ECE 22.06, coque polycarbonate Lexan durable, visière ultra-large + pare-soleil VPS, ventilation AirBooster et intérieur Clima Comfort lavable."
        ),
        "nolan_n40_5_06_035" to LocalizedGear(
            title = "Nolan N40-5 06 Crosswalk N-Com (035)",
            badge = "ECE 22.06 • Jet",
            highlights = listOf("Ventilation AirBooster", "Visière large claire", "Visières dispo (~104 MAD)"),
            description = "Second coloris du Nolan N40-5 06 Crosswalk chez Culture Moto. Facile à entretenir dans le temps grâce aux pièces disponibles localement (visière claire ~104 MAD), prédisposition N-Com et garnitures démontables."
        ),
        "nolan_n70_2_gt_convertible" to LocalizedGear(
            title = "Nolan N70-2 GT 06 Convertible",
            badge = "ECE 22.06 P/J",
            highlights = listOf("6 configurations", "Mentonnière amovible", "VPS + N-Com"),
            description = "Casque crossover italien polyvalent chez Culture Moto (3 167 MAD). Passe du mode jet aéré l'été en ville à l'intégral avec mentonnière amovible sur route rapide — double homologation ECE 22.06 P/J."
        ),
        "nolan_n120_1_modular" to LocalizedGear(
            title = "Nolan N120-1 (Modulable 180°)",
            badge = "ECE 22.06 P/J",
            highlights = listOf("Basculant 180°", "Double norme P/J", "Montée en gamme"),
            description = "Modulable haut de gamme chez Culture Moto (~3 900–4 500 MAD). La mentonnière bascule à 180° vers l'arrière pour un équilibre parfait en position ouverte ; norme ECE 22.06 P/J, écran solaire VPS et Pinlock."
        ),
        "ls2_advant_modular" to LocalizedGear(
            title = "LS2 Advant (FF906) Modulable",
            badge = "Populaire au Maroc",
            highlights = listOf("Mentonnière 180°", "Coque KPA • P/J", "Compatible Pinlock"),
            description = "Le modulable le plus populaire au Maroc pour monter en gamme après un jet. Double homologation ECE 22.06 P/J, coque KPA légère, mentonnière rotative 180°, écran solaire, Pinlock et extraction d'urgence."
        ),
        "intercom_budget_solo" to LocalizedGear(
            title = "Kit Bluetooth Budget (Solo / GPS)",
            badge = "Meilleur rapport",
            highlights = listOf("GPS mains libres", "Bluetooth 5.0+", "Résistant à l'eau"),
            description = "Kit casque Bluetooth abordable pour les trajets solo en ville. Guidage GPS vocal, appels mains libres et musique dans le casque en gardant les deux mains sur le guidon."
        ),
        "intercom_mid_duo" to LocalizedGear(
            title = "Intercom Pilote & Passager (BT 5.1)",
            badge = "Duo 2 voies",
            highlights = listOf("Pilote + passager", "Réduction de bruit", "Autonomie 8–12 h"),
            description = "Intercom Bluetooth clair pour échanger avec un passager ou un second scooter jusqu'à 500–800 m. Réduction du bruit du vent CVC/DSP, boutons physiques utilisables avec gants et charge USB-C."
        ),
        "intercom_premium_mesh" to LocalizedGear(
            title = "Intercom Premium Mesh / N-Com",
            badge = "Cardo • Sena • N-Com",
            highlights = listOf("Groupe Mesh", "Haut-parleurs HD", "Étanche IP67"),
            description = "Systèmes haut de gamme (Cardo Spirit/Freecom, Sena ou Nolan N-Com) pour sorties route et balades en groupe. Intégration casque propre, boîtier étanche IP67, son HD et commandes vocales."
        ),
        "riding_gloves_duo" to LocalizedGear(
            title = "Duo de Gants Moto (Été + Hiver)",
            badge = "Toutes saisons",
            highlights = listOf("Coques CE", "Paire été ventilée", "Paire hiver isolée"),
            description = "Prévoyez deux paires homologuées CE : des gants d'été respirants pour les après-midis chauds au Maroc et des gants coupe-vent isolés pour les matins d'hiver."
        ),
        "riding_jacket_weatherproof" to LocalizedGear(
            title = "Blouson Moto CE (Toutes saisons / Mesh)",
            badge = "CE Niveau 1/2",
            highlights = listOf("Protections CE épaules/coudes", "Poche dorsale", "Textile / Mesh ventilé"),
            description = "Protection essentielle contre l'abrasion et les chocs (~1 200–2 500 MAD). Choisissez un blouson certifié EN 17092 textile ou mesh été avec protections CE Niveau 1/2, poche dorsale et doublure pluie/thermique."
        ),
        "michelin_city_grip_2" to LocalizedGear(
            title = "Michelin City Grip 2",
            badge = "Référence pluie & hiver",
            highlights = listOf("Gomme silice pluie", "Lamelles dents de requin", "12\" / 13\" / 14\" / 16\""),
            description = "La référence pneu scooter au Maroc (~450–650 MAD par pneu en 12\", 13\", 14\" et 16\"). Gomme silice et lamelles dents de requin pour freiner bien plus court sur bitume urbain poli, bandes blanches et pluie d'hiver.",
            priceUsdLabel = "~$ 45–65 / pneu",
            priceMadLabel = "450–650 MAD / pneu"
        ),
        "ipone_r4000_scoot_10w40" to LocalizedGear(
            title = "IPONE R4000 Scoot 10W-40 (1 L)",
            badge = "IPONE • 91 MAD",
            highlights = listOf("Semi-synthèse 4T", "JASO MB • API SP", "Scooters 50cc–125cc"),
            description = "L'huile 10W-40 4 temps faible friction de référence chez Culture Moto pour scooters à variateur sec (KYMCO, SYM, Yamaha). Protège efficacement dans le trafic urbain marocain."
        ),
        "ipone_r4000_rs_10w40" to LocalizedGear(
            title = "IPONE R4000 RS 10W-40 (1 L)",
            badge = "IPONE • 100 MAD",
            highlights = listOf("Renforcée Ester", "Haute température", "125cc–400cc & usage intensif"),
            description = "Huile semi-synthétique 10W-40 renforcée aux esters chez Culture Moto (100 MAD / 1 L). Idéale pour maxi-scooters 125cc–400cc, fortes chaleurs d'été et trajets intensifs."
        ),
        "ipone_r4000_rs_10w30" to LocalizedGear(
            title = "IPONE R4000 RS 10W-30 (1 L — Honda)",
            badge = "IPONE • Spéc. Honda",
            highlights = listOf("SAE 10W-30", "Honda PCX / SH / Forza", "Formule Ester"),
            description = "Viscosité constructeur 10W-30 chez Culture Moto (100 MAD / 1 L) adaptée aux moteurs Honda eSP/eSP+ (SH 125i, SH 350i, PCX 125, Forza, ADV 350) pour démarrages vifs et sobriété."
        ),
        "ipone_transcoot_125ml" to LocalizedGear(
            title = "IPONE Transcoot 80W-90 (Tube 125 ml)",
            badge = "IPONE • 47 MAD",
            highlights = listOf("Tube canule 125 ml", "API GL-5", "1 vidange exacte"),
            description = "Tube souple pré-dosé 125 ml avec canule chez Culture Moto (47 MAD). Dosage parfait pour KYMCO Agility 50, SYM Orbit II / Symphony 50 et transmissions 125cc sans seringue."
        ),
        "ipone_trans4_80w90_1l" to LocalizedGear(
            title = "IPONE Trans 4 80W-90 (Bidon 1 L)",
            badge = "IPONE • 111 MAD",
            highlights = listOf("1 Litre (~6–8 vidanges)", "API GL-5", "Économique"),
            description = "Bidon atelier économique 1 L d'huile de transmission finale IPONE 80W-90 (111 MAD chez Culture Moto) — couvre 6 à 8 vidanges de réducteur scooter."
        ),
        "ipone_trans4_80w140_1l" to LocalizedGear(
            title = "IPONE Trans 4 80W-140 (1 L — Renforcée)",
            badge = "IPONE • 140 MAD",
            highlights = listOf("SAE 80W-140", "Fortes chaleurs / SYM 85W-140", "API GL-5"),
            description = "Huile de boîte renforcée haute viscosité 80W-140 (140 MAD chez Culture Moto) conseillée pour la chaleur estivale, les charges lourdes et les modèles SYM/KYMCO exigeant 85W-140."
        ),
        "ipone_sos_tyre_200ml" to LocalizedGear(
            title = "IPONE SOS Tyre Anti-crevaison (200 ml)",
            badge = "IPONE • 80 MAD",
            highlights = listOf("Secours sous la selle", "Colmate & regonfle", "Spécial Tubeless"),
            description = "Bombe anti-crevaison compacte 200 ml (80 MAD chez Culture Moto) qui colmate et regonfle un pneu tubeless sur le bord de la route pour rejoindre un réparateur en sécurité."
        ),
        "ipone_cleaners_full_protect" to LocalizedGear(
            title = "Nettoyants Freins / Carbu / Injecteur & Full Protect",
            badge = "IPONE • Entretien atelier",
            highlights = listOf("Nettoyant Freins & Carbu", "Nettoyant Injecteur", "Full Protect anti-corrosion"),
            description = "Sprays essentiels chez Culture Moto : Brake Cleaner contre les freins qui grincent, Carbu/Injector Cleaner tous les 3 000–5 000 km pour un ralenti stable, et Full Protect anti-humidité en ville côtière."
        )
    )

    private val arMap: Map<String, LocalizedGear> = mapOf(
        "top_case_29l" to LocalizedGear(
            title = "صندوق خلفي 29 لتر (دليل الحجم)",
            badge = "مدمج",
            highlights = listOf("29 لتر", "حجم حضري مدمج"),
            description = "صندوق خفيف وصغير يتسع بسهولة للأغراض اليومية دون إعاقة المناورة في زحام المدينة."
        ),
        "top_case_33l" to LocalizedGear(
            title = "صندوق خلفي 33 لتر (المثالي للمدينة)",
            badge = "الاختيار الأمثل",
            highlights = listOf("33 لتر", "توازن مثالي"),
            description = "الحجم المثالي للتنقل اليومي — توازن ممتاز بين تخزين الخوذة والانسيابية وثبات الحامل الخلفي لسكوترات 50cc–125cc."
        ),
        "top_case_36l" to LocalizedGear(
            title = "صندوق خلفي 36 لتر (دليل الحجم)",
            badge = "كبير",
            highlights = listOf("36 لتر", "واسع"),
            description = "أوسع قليلاً ومناسب جداً إذا كنت تنقل مشتريات إضافية أو حقيبة أو خوذة أكبر بانتظام."
        ),
        "givi_micro2_30l" to LocalizedGear(
            title = "GIVI 30 لتر Monolock (Micro 2)",
            badge = "GIVI • 650 درهم",
            highlights = listOf("30 لتر", "Monolock", "GIVI إيطاليا"),
            description = "صندوق GIVI مدمج 30 لتر بنظام Monolock متوفر لدى Culture Moto. مثالي وخفيف للتنقل اليومي بسكوترات 50cc–125cc."
        ),
        "givi_roll_tail_bag_33l" to LocalizedGear(
            title = "حقيبة خلفية GIVI Roll 33 لتر",
            badge = "GIVI • مقاومة للماء",
            highlights = listOf("33 لتر", "إغلاق ملتف", "حقيبة مرنة"),
            description = "حقيبة خلفية GIVI مقاومة للماء بسعة 33 لتر لدى Culture Moto — تُثبّت بأحزمة على المقعد أو الحامل الخلفي للرحلات دون صندوق صلب دائم."
        ),
        "givi_top_case_36l" to LocalizedGear(
            title = "صندوق GIVI 36 لتر (عاكسات حمراء)",
            badge = "GIVI • الأكثر طلباً",
            highlights = listOf("36 لتر", "عاكسات حمراء", "خوذة + أغراض"),
            description = "صندوق GIVI أسود 36 لتر الأكثر شعبية لدى Culture Moto بعاكسات حمراء واضحة. يتسع لخوذة كاملة أو مفتوحة مع قفازات وملابس مطر."
        ),
        "givi_top_case_36l_smoked" to LocalizedGear(
            title = "صندوق GIVI 36 لتر (عاكسات دخانية)",
            badge = "GIVI • دخاني",
            highlights = listOf("36 لتر", "عاكسات دخانية", "مظهر أنيق"),
            description = "نسخة العاكسات الدخانية من صندوق GIVI 36 لتر لدى Culture Moto — تصميم هادئ يناسب السكوترات السوداء والرمادية والحديثة."
        ),
        "givi_leg_bag_3l" to LocalizedGear(
            title = "حقيبة فخذ GIVI 3 لتر",
            badge = "GIVI • 480 درهم",
            highlights = listOf("3 لتر", "وصول سريع", "الوثائق والهاتف"),
            description = "حقيبة فخذ عملية 3 لتر من GIVI لدى Culture Moto للوصول الفوري للبطاقة الرمادية وشهادة التأمين والهاتف والمحفظة."
        ),
        "givi_cargo_bag_15l" to LocalizedGear(
            title = "حقيبة GIVI Cargo 15 لتر ضد الماء",
            badge = "GIVI • مقاومة للماء",
            highlights = listOf("15 لتر", "ضد الماء 100%", "أرضية مسطحة / حامل"),
            description = "حقيبة GIVI مقاومة للماء بسعة 15 لتر لدى Culture Moto — توضع على الأرضية المسطحة أو الحامل الخلفي لحماية الحاسوب والوثائق في المطر."
        ),
        "givi_high_vis_vest_en1150" to LocalizedGear(
            title = "سترة عاكسة للسلامة GIVI (EN 1150)",
            badge = "GIVI • EN 1150",
            highlights = listOf("معيار EN 1150", "رؤية ليلية", "سحاب محكم"),
            description = "سترة GIVI عاكسة معتمدة EN 1150 لا ترفرف مع الرياح. ضرورية للقيادة الليلية والضباب والطرق شبه الحضرية بالمغرب."
        ),
        "givi_windscreen_kymco_dtx360" to LocalizedGear(
            title = "واقي رياح GIVI لـ KYMCO DTX 360",
            badge = "GIVI • DTX 360",
            highlights = listOf("حماية للطريق", "KYMCO DTX 360", "تركيب مباشر"),
            description = "زجاج أمامي مرتفع من GIVI مخصص لـ KYMCO DTX 360 لدى Culture Moto — يقلل ضغط الهواء والإرهاق على الطرق السريعة."
        ),
        "givi_monolock_45l" to LocalizedGear(
            title = "صندوق GIVI 45 لتر Monolock / V45 Arena",
            badge = "GIVI • كبير XL",
            highlights = listOf("45 لتر", "Monolock", "للرحلات"),
            description = "صندوق رحلات كبير 45 لتر من GIVI لدى Culture Moto (حوالي 2,000–2,200 درهم). تحقّق من الحد الأقصى لحمولة الحامل الخلفي (مثلاً 5 كغ للسكوترات الصغيرة)."
        ),
        "jet_helmet_double_visor" to LocalizedGear(
            title = "خوذة Jet (واقي مزدوج)",
            badge = "ECE 22.06",
            highlights = listOf("معيار ECE 22.06", "واقي شفاف + شمسي", "بداية مثالية"),
            description = "الخيار المثالي لبداية القيادة الحضرية: اختر خوذة Jet بواقي خارجي شفاف وواقي شمسي داخلي ومعيار ECE 22.06 الحديث."
        ),
        "ls2_airflow_jet" to LocalizedGear(
            title = "خوذة LS2 Airflow (OF562) Jet",
            badge = "اقتصادية • 800 درهم",
            highlights = listOf("معيار ECE", "هيكل HPTT خفيف", "أفضل قيمة"),
            description = "الخوذة الاقتصادية الأكثر انتشاراً في المغرب (~800 درهم). هيكل HPTT خفيف (~950 غ)، واقي مقاوم للخدش، فتحتا تهوية وبطانة قابلة للغسل."
        ),
        "nolan_n40_5_06_034" to LocalizedGear(
            title = "Nolan N40-5 06 Crosswalk N-Com (034)",
            badge = "ECE 22.06 • Jet",
            highlights = listOf("هيكل Lexan", "واقي شمسي VPS", "جاهز لـ N-Com"),
            description = "خوذة Jet إيطالية مرجعية لدى Culture Moto. معيار ECE 22.06، هيكل بولي كربونات Lexan متين، واقي واسع + شمسي VPS وتهوية AirBooster."
        ),
        "nolan_n40_5_06_035" to LocalizedGear(
            title = "Nolan N40-5 06 Crosswalk N-Com (035)",
            badge = "ECE 22.06 • Jet",
            highlights = listOf("تهوية AirBooster", "واقي شفاف واسع", "قطع متوفرة (~104 درهم)"),
            description = "لون ثانٍ من خوذة Nolan N40-5 06 Crosswalk لدى Culture Moto مع توفر محلي ممتاز لقطع الغيار (الواقي الشفاف ~104 درهم) وبطانة قابلة للإزالة."
        ),
        "nolan_n70_2_gt_convertible" to LocalizedGear(
            title = "Nolan N70-2 GT 06 قابلة للتحويل",
            badge = "ECE 22.06 P/J",
            highlights = listOf("6 وضعيات", "واقي ذقن قابل للفك", "VPS + N-Com"),
            description = "خوذة إيطالية متعددة الاستخدامات لدى Culture Moto (3,167 درهم). تتحول بين Jet صيفية بالمدينة وخوذة كاملة للطرق السريعة بمعيار ECE 22.06 P/J."
        ),
        "nolan_n120_1_modular" to LocalizedGear(
            title = "Nolan N120-1 (فك متحرك 180°)",
            badge = "ECE 22.06 P/J",
            highlights = listOf("طي 180° للخلف", "اعتماد مزدوج P/J", "ترقية فاخرة"),
            description = "ترقية فاخرة متوفرة لدى Culture Moto (3,900–4,500 درهم). واقي الذقن ينقلب 180° للخلف لتوازن مثالي مع اعتماد ECE 22.06 P/J وواقي VPS وPinlock."
        ),
        "ls2_advant_modular" to LocalizedGear(
            title = "LS2 Advant (FF906) قابلة للفتح",
            badge = "الأكثر شعبية بالمغرب",
            highlights = listOf("واقي ذقن 180°", "هيكل KPA • P/J", "جاهز لـ Pinlock"),
            description = "الخوذة القابلة للفتح الأكثر شعبية في المغرب للانتقال من خوذة Jet. تجمع معيار ECE 22.06 P/J وهيكل KPA خفيف وواقي شمسي ودعم Pinlock."
        ),
        "intercom_budget_solo" to LocalizedGear(
            title = "سماعة بلوتوث اقتصادية (فردي / GPS)",
            badge = "أفضل قيمة",
            highlights = listOf("GPS دون استخدام اليدين", "بلوتوث 5.0+", "مقاوم للماء"),
            description = "سماعة بلوتوث عملية داخل الخوذة للتنقل الفردي: توجيهات GPS ومكالمات دون لمس الهاتف مع بقاء اليدين على المقود."
        ),
        "intercom_mid_duo" to LocalizedGear(
            title = "إنتركوم السائق والمرافق (BT 5.1)",
            badge = "ثنائي الاتجاه",
            highlights = listOf("سائق + مرافق", "عزل الضوضاء", "بطارية 8–12 ساعة"),
            description = "إنتركوم بلوتوث واضح للتحدث مع المرافق أو سكوتر آخر حتى 500–800 م مع عزل ضوضاء الرياح وأزرار سهلة بالقفازات وشحن USB-C."
        ),
        "intercom_premium_mesh" to LocalizedGear(
            title = "إنتركوم فاخر Mesh / N-Com",
            badge = "Cardo • Sena • N-Com",
            highlights = listOf("تواصل جماعي Mesh", "سماعات HD", "مقاوم للماء IP67"),
            description = "أنظمة تواصل رائدة (Cardo أو Sena أو Nolan N-Com) للرحلات الجماعية والطرق السريعة بصوت HD ومقاومة IP67 وأوامر صوتية."
        ),
        "riding_gloves_duo" to LocalizedGear(
            title = "زوجان من قفازات القيادة (صيف + شتاء)",
            badge = "كل الفصول",
            highlights = listOf("حماية مفاصل CE", "زوج صيفي مهوّى", "زوج شتوي دافئ"),
            description = "احتفظ بزوجين معتمدين CE: قفازات صيفية مهواة لحرارة النهار بالمغرب وقفازات شتوية مقاومة للرياح لصباحات البرد."
        ),
        "riding_jacket_weatherproof" to LocalizedGear(
            title = "سترة دراجة CE (كل الفصول / شبكية)",
            badge = "CE مستوى 1/2",
            highlights = listOf("واقيات كتف ومرفق CE", "جيب لواقي الظهر", "قماش / شبك مهوّى"),
            description = "حماية أساسية ضد الاحتكاك والصدمات على الطرق المغربية (~1,200–2,500 درهم). اختر سترة معتمدة EN 17092 بواقيات CE وبطانة مطر قابلة للإزالة."
        ),
        "michelin_city_grip_2" to LocalizedGear(
            title = "إطارات Michelin City Grip 2",
            badge = "مرجع المطر والشتاء",
            highlights = listOf("مركّب سيليكا للمطر", "شقوق ثبات عالية", "12\" / 13\" / 14\" / 16\""),
            description = "الترقية المرجعية لإطارات السكوتر بالمغرب (~450–650 درهم للإطار). تركيبة السيليكا تقلص مسافة الفرملة بشكل واضح على الإسفلت المبلل والخطوط البيضاء.",
            priceUsdLabel = "~$ 45–65 / إطار",
            priceMadLabel = "450–650 درهم / إطار"
        ),
        "ipone_r4000_scoot_10w40" to LocalizedGear(
            title = "IPONE R4000 Scoot 10W-40 (1 لتر)",
            badge = "IPONE • 91 درهم",
            highlights = listOf("نصف تخليقي 4T", "JASO MB • API SP", "سكوترات 50cc–125cc"),
            description = "زيت 10W-40 المرجعي لدى Culture Moto لمحركات السكوتر رباعية الأشواط ذات القابض الجاف (KYMCO وSYM وYamaha) لحماية عالية في زحام المدينة."
        ),
        "ipone_r4000_rs_10w40" to LocalizedGear(
            title = "IPONE R4000 RS 10W-40 (1 لتر)",
            badge = "IPONE • 100 درهم",
            highlights = listOf("معزز بالإستر Ester", "حماية الحرارة العالية", "125cc–400cc واستخدام مكثف"),
            description = "زيت نصف تخليقي 10W-40 معزز بالإستر لدى Culture Moto (100 درهم/لتر). مثالي لسكوترات 125cc–400cc وموجات حر الصيف والتنقل المكثف."
        ),
        "ipone_r4000_rs_10w30" to LocalizedGear(
            title = "IPONE R4000 RS 10W-30 (1 لتر — Honda)",
            badge = "IPONE • معيار Honda",
            highlights = listOf("SAE 10W-30", "Honda PCX / SH / Forza", "تركيبة Ester"),
            description = "لزوجة المصنع 10W-30 لدى Culture Moto (100 درهم/لتر) مصممة لمحركات Honda eSP/eSP+ (SH 125i وSH 350i وPCX وForza وADV 350)."
        ),
        "ipone_transcoot_125ml" to LocalizedGear(
            title = "IPONE Transcoot 80W-90 (أنبوب 125 مل)",
            badge = "IPONE • 47 درهم",
            highlights = listOf("أنبوب بفوهة 125 مل", "API GL-5", "تعبئة واحدة دقيقة"),
            description = "أنبوب مرن جاهز بسعة 125 مل لدى Culture Moto (47 درهم). مثالي لتغيير زيت التروس النهائية لـ KYMCO Agility 50 وSYM 50cc و125cc دون حقنة."
        ),
        "ipone_trans4_80w90_1l" to LocalizedGear(
            title = "IPONE Trans 4 80W-90 (عبوة 1 لتر)",
            badge = "IPONE • 111 درهم",
            highlights = listOf("1 لتر (~6–8 تغييرات)", "API GL-5", "أوفر سعر"),
            description = "عبوة اقتصادية 1 لتر من زيت التروس IPONE 80W-90 لدى Culture Moto (111 درهم) — تكفي لـ 6 إلى 8 تغييرات لزيت نقل الحركة."
        ),
        "ipone_trans4_80w140_1l" to LocalizedGear(
            title = "IPONE Trans 4 80W-140 (1 لتر — شاق)",
            badge = "IPONE • 140 درهم",
            highlights = listOf("SAE 80W-140", "حرارة الصيف / SYM 85W-140", "API GL-5"),
            description = "زيت تروس عالي اللزوجة 80W-140 لدى Culture Moto (140 درهم) موصى به لحرارة الصيف والأحمال الثقيلة وطرازات SYM وKYMCO التي تتطلب 85W-140."
        ),
        "ipone_sos_tyre_200ml" to LocalizedGear(
            title = "IPONE SOS Tyre لإصلاح الثقب (200 مل)",
            badge = "IPONE • 80 درهم",
            highlights = listOf("طوارئ تحت المقعد", "يسد الثقب وينفخ", "لإطارات Tubeless"),
            description = "بخاخ طوارئ مدمج 200 مل (80 درهم لدى Culture Moto) يسد ثقب الإطار Tubeless وينفخه مؤقتاً للوصول بأمان إلى ورشة الإصلاح."
        ),
        "ipone_cleaners_full_protect" to LocalizedGear(
            title = "منظفات الفرامل / الكاربوراتور / البخاخ وFull Protect",
            badge = "IPONE • عناية الورشة",
            highlights = listOf("منظف فرامل وكاربوراتور", "منظف البخاخ EFI", "حماية ضد الرطوبة والصدأ"),
            description = "بخاخات صيانة أساسية لدى Culture Moto: منظف الفرامل لإزالة الصرير، ومنظف الكاربوراتور/البخاخ كل 3,000–5,000 كم، وFull Protect للحماية في المدن الساحلية."
        )
    )

    fun localize(suggestion: GearSuggestion, lang: AppLanguage): GearSuggestion {
        if (lang == AppLanguage.EN) return suggestion
        val entry = (if (lang == AppLanguage.FR) frMap else arMap)[suggestion.id] ?: return suggestion
        return suggestion.copy(
            title = entry.title,
            badge = entry.badge ?: suggestion.badge,
            highlights = entry.highlights,
            description = entry.description,
            priceUsdLabel = entry.priceUsdLabel ?: suggestion.priceUsdLabel,
            priceMadLabel = entry.priceMadLabel ?: suggestion.priceMadLabel
        )
    }
}
