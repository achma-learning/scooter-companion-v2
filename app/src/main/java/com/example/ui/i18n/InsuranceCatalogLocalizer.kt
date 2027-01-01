package com.example.ui.i18n

import com.example.data.catalog.AcapsInsurer
import com.example.data.catalog.AgeCapRow
import com.example.data.catalog.InsuranceDeadline
import com.example.data.catalog.InsuranceGuarantee
import com.example.data.catalog.InsuranceHabit
import com.example.data.catalog.InsuranceOfficialSource

/**
 * Pure, JVM-testable trilingual (FR default, AR RTL, EN) localizer for InsuranceKnowledgeCatalog
 * entries displayed inside InsuranceGuideSheet.
 */
object InsuranceCatalogLocalizer {

    fun localizeGuarantee(g: InsuranceGuarantee, lang: AppLanguage): InsuranceGuarantee {
        if (lang == AppLanguage.EN) return g
        return when (g.code) {
            "R1" -> if (lang == AppLanguage.FR) g.copy(
                title = "Responsabilité Civile",
                summary = "Obligatoire (Loi n° 17-99 & Arrêté n° 1053-06). Couvre les dommages corporels et matériels causés aux tiers.",
                scooterTip = "Ne couvre 0 DH pour vos propres blessures ni votre scooter. Ne roulez jamais sans l'attestation valide sur vous."
            ) else g.copy(
                title = "المسؤولية المدنية (RC)",
                subtitleFr = "Responsabilité Civile (RC)",
                summary = "إجبارية بموجب القانون 17-99 والقرار 1053-06. تغطي الأضرار البدنية والمادية التي تلحق بالغير.",
                scooterTip = "لا تغطي إصاباتك الشخصية ولا دراجتك بدرهم واحد. لا تقد أبداً دون شهادة التأمين السارية معك."
            )
            "R20" -> if (lang == AppLanguage.FR) g.copy(
                title = "Protection Conducteur & Passagers",
                summary = "Couvre vos propres blessures et passagers transportés à titre gratuit : décès, IPP (Annexe 2) et frais médicaux en complément CNSS/mutuelle.",
                scooterTip = "Priorité n°1 en scooter ! En cas de glissade seul sur gravier/huile ou délit de fuite, la RC (R1) ne paie rien — vérifiez le capital R20 sur vos CP."
            ) else g.copy(
                title = "حماية السائق والركاب (PCP)",
                summary = "تغطي إصاباتك الشخصية والمرافقين المجانيين: الوفاة، العجز الدائم والمصاريف الطبية تكميلياً للتغطية الصحية.",
                scooterTip = "الأولوية رقم 1 في السكوتر! عند الانزلاق بمفردك أو فرار المتسبب لا تدفع R1 شيئاً — تحقق من رأسمال R20 في الشروط الخاصة."
            )
            "R2" -> if (lang == AppLanguage.FR) g.copy(
                title = "Protection Juridique",
                summary = "L'assureur assure votre défense pénale et exerce les recours contre le tiers identifié à ses frais.",
                scooterTip = "Exclut amendes, cautions et infractions. Précieux face au choc urbain typique : un automobiliste qui conteste sa responsabilité."
            ) else g.copy(
                title = "الحماية القانونية",
                summary = "يتكفل المؤمِّن بالدفاع عنك وملاحقة الغير المتسبب قانونياً على نفقته لاسترداد تعويضك.",
                scooterTip = "لا تشمل الغرامات والمخالفات. مهمة جداً في حوادث المدينة عند إنكار سائق السيارة للمسؤولية."
            )
            "R9" -> if (lang == AppLanguage.FR) g.copy(
                title = "Vol & Tentative de vol",
                summary = "Couvre la disparition ou détérioration après vol + jusqu'à 500 MAD/an pour refaire carte grise, permis et CIN + frais de récupération agréés.",
                scooterTip = "Clause clé (CG p.19) : exige un antivol forcé ! Clés laissées sur le contact, vol familial ou vol isolé de rétros/roues sont exclus sans extension."
            ) else g.copy(
                title = "السرقة ومحاولة السرقة",
                summary = "تغطي فقدان الدراجة أو تلفها بسبب السرقة + حتى 500 درهم/سنة لتجديد الوثائق المسروقة ومصاريف الاسترجاع المعتمدة.",
                scooterTip = "شرط مهم: تتطلب إثبات كسر قفل ضد السرقة! ترك المفاتيح على الدراجة أو سرقة المرايا/العجلات وحدها مستثناة ما لم تُضف كملحق."
            )
            "R8" -> if (lang == AppLanguage.FR) g.copy(
                title = "Incendie & Explosion",
                summary = "Couvre les dommages causés par incendie, explosion ou foudre (faites confirmer par écrit le contenu sous selle ou top-case).",
                scooterTip = "Exclut les courts-circuits limités au seul faisceau/électronique et le vol pendant un incendie. Non cumulable avec R10."
            ) else g.copy(
                title = "الحريق والانفجار",
                summary = "تغطي أضرار الحريق والانفجار والصواعق (اطلب تأكيداً مكتوباً بخصوص الأغراض داخل الصندوق).",
                scooterTip = "تستثني التماس الكهربائي المحدود بالأسلاك وحدها والسرقة أثناء الحريق. لا تُجمع مع R10."
            )
            "R14" -> if (lang == AppLanguage.FR) g.copy(
                title = "Actes de vandalisme",
                summary = "Dégradations volontaires commises par un tiers. Exclues par défaut sauf mention explicite sur vos Conditions Particulières (CP).",
                scooterTip = "Nécessite un dépôt de plainte auprès de la police. Utile si votre scooter stationne dehors la nuit."
            ) else g.copy(
                title = "أعمال التخريب",
                summary = "الأضرار المتعمدة من طرف الغير. مستثناة افتراضياً ما لم تُدرج صراحة في الشروط الخاصة.",
                scooterTip = "تتطلب تقديم شكاية لدى الشرطة. مفيدة إذا كنت تركن السكوتر في الشارع ليلاً."
            )
            "R3" -> if (lang == AppLanguage.FR) g.copy(
                title = "Dommages Tous Risques",
                summary = "Couvre les dommages accidentels y compris chute seul, incendie, vol et bris. Non cumulable avec R4–R11.",
                scooterTip = "Rarement économique sur petit scooter ; vérifiez les extensions : Rachat de vétusté, Vol rétros/roues, Inondation."
            ) else g.copy(
                title = "تأمين جميع الأخطار",
                summary = "يغطي الحوادث بما فيها السقوط الفردي والحريق والسرقة. لا يُجمع مع R4–R11.",
                scooterTip = "نادراً ما يكون اقتصادياً للسكوترات الصغيرة، لكن تحقق من ملحقات الإعفاء من التقادم والفيضانات."
            )
            "R4–R7" -> if (lang == AppLanguage.FR) g.copy(
                title = "Variantes Collision & Dommages",
                summary = "R4/R5 couvrent chocs et chutes d'objets ; R6/R7 exigent une collision avec un véhicule identifié (constat amiable) ou piéton/cycliste (PV).",
                scooterTip = "Remplissez toujours un constat amiable signé ou attendez le PV de police dès qu'un tiers est impliqué."
            ) else g.copy(
                title = "ضمانات التصادم والأضرار",
                summary = "R4/R5 تغطي الصدمات؛ وR6/R7 تتطلب تصادماً مع مركبة محددة (معاينة ودية) أو راجل/دراج (محضر شرطة).",
                scooterTip = "حرّر دائماً معاينة ودية موقعة أو انتظر محضر الشرطة عند وجود طرف ثالث."
            )
            "R10" -> if (lang == AppLanguage.FR) g.copy(
                title = "Vol & Incendie (1er événement)",
                summary = "Formule plus économique couvrant soit le vol SOIT l'incendie — selon le premier sinistre survenu. Non cumulable avec R8/R9.",
                scooterTip = "Dès qu'un des deux sinistres est indemnisé, l'autre garantie cesse automatiquement."
            ) else g.copy(
                title = "السرقة والحريق (أول حادث)",
                summary = "صيغة أقل تكلفة تغطي السرقة أو الحريق أيهما يقع أولاً. لا تُجمع مع R8 أو R9.",
                scooterTip = "بمجرد التعويض عن أحد الحادثين تنتهي التغطية الأخرى تلقائياً."
            )
            "R11–R13" -> if (lang == AppLanguage.FR) g.copy(
                title = "Bris de glaces, Inondation & Climat",
                summary = "R11 couvre pare-brise/bulle (si étendu 2-roues). R12 couvre inondations anormales. R13 couvre tempêtes, grêle, séismes.",
                scooterTip = "La traversée d'oueds en crue ou routes fermées reste toujours exclue même avec R12."
            ) else g.copy(
                title = "الزجاج والفيضانات والكوارث المناخية",
                summary = "R11 لواقي الريح (إن شمل الدراجات)، R12 للفيضانات غير العادية، وR13 للعواصف والبرد والزلازل.",
                scooterTip = "عبور الأودية المغمورة أو الطرق المغلقة مستثنى دائماً حتى مع R12."
            )
            "R15–R18" -> if (lang == AppLanguage.FR) g.copy(
                title = "Perte totale & Valeur majorée",
                summary = "R15 majore l'indemnité au-delà de la valeur vénale en perte totale. R16–R18 couvrent uniquement la perte totale (véhicules neufs).",
                scooterTip = "Vérifiez auprès de votre agence si R15–R18 sont proposés aux deux-roues."
            ) else g.copy(
                title = "الخسارة الكلية والقيمة المضافة",
                summary = "R15 تضيف تعويضاً فوق القيمة السوقية عند الخسارة الكلية؛ وR16–R18 للخسارة الكلية فقط (غالباً للدراجات الجديدة).",
                scooterTip = "تأكد من وكالتك هل تشمل هذه الخيارات الدراجات النارية أم تقتصر على السيارات."
            )
            else -> g
        }
    }

    fun localizeDeadline(d: InsuranceDeadline, lang: AppLanguage): InsuranceDeadline {
        if (lang == AppLanguage.EN) return d
        return when (d.value) {
            "5 days" -> if (lang == AppLanguage.FR) d.copy("5 jours", "Déclaration de sinistre", "Délai maximal pour déclarer tout accident (sous peine de déchéance). Par écrit ou verbalement contre récépissé.")
            else d.copy("5 أيام", "التصريح بالحادث", "أقصى أجل للتصريح بأي حادث تحت طائلة سقوط الحق. كتابياً أو شفهياً مقابل وصل.")
            "24 h" -> if (lang == AppLanguage.FR) d.copy("24 h", "Déclaration de vol", "Déclarer le vol à l'assureur sous 24 h (hors week-ends/fériés). Prévenir Police/Gendarmerie immédiatement et faire opposition.")
            else d.copy("24 ساعة", "التصريح بالسرقة", "أبلغ شركة التأمين خلال 24 ساعة (دون العطل). بلّغ الشرطة أو الدرك فوراً وقدّم تعرضاً.")
            "> 500 MAD" -> if (lang == AppLanguage.FR) d.copy("> 500 MAD", "Expert avant réparation", "Ne jamais réparer avant le passage de l'expert si les dégâts dépassent 500 MAD — un carénage + rétro dépassent vite ce seuil.")
            else d.copy("> 500 درهم", "الخبير قبل الإصلاح", "لا تُصلح قبل معاينة خبير التأمين إذا تجاوزت الأضرار 500 درهم — الغطاء والمرآة يتجاوزان ذلك بسهولة.")
            "8 days" -> if (lang == AppLanguage.FR) d.copy("8 jours", "Modifications / Récupération", "Déclarer tout changement moteur/cylindrée (si non fait avant) ou la récupération d'un scooter volé sous 8 jours.")
            else d.copy("8 أيام", "التعديلات / الاسترجاع", "صرّح بأي تعديل في سعة المحرك أو عند استرجاع دراجة مسروقة خلال 8 أيام.")
            "30 days" -> if (lang == AppLanguage.FR) d.copy("30 jours", "Préavis résiliation / Délai vol", "Envoyer le préavis de résiliation 30 jours avant échéance (LRAR/récépissé). Le délai d'indemnisation vol est aussi de 30 jours.")
            else d.copy("30 يوماً", "إشعار الإلغاء / انتظار السرقة", "أرسل إشعار الإلغاء قبل 30 يوماً من الانتهاء. مهلة تعويض السرقة هي أيضاً 30 يوماً.")
            "60 days" -> if (lang == AppLanguage.FR) d.copy("60 jours", "Préavis hausse de prime", "L'assureur doit vous prévenir par lettre recommandée ≥ 60 jours avant échéance pour augmenter la prime ; vous pouvez résilier à J-30.")
            else d.copy("60 يوماً", "إشعار زيادة القسط", "يجب على المؤمِّن إخطارك برسالة مضمونة قبل 60 يوماً على الأقل لرفع القسط، ويمكنك الإلغاء قبل 30 يوماً.")
            "2 / 5 yrs" -> if (lang == AppLanguage.FR) d.copy("2 / 5 ans", "Délai de prescription", "Toute action dérivant du contrat se prescrit par 2 ans (porté à 5 ans pour les dommages corporels R20).")
            else d.copy("2 / 5 سنوات", "أجل التقادم", "يسقط الحق القانوني بعد سنتين (ويمتد إلى 5 سنوات لتعويضات الإصابات البدنية R20).")
            "2/3 value" -> if (lang == AppLanguage.FR) d.copy("2/3 valeur", "Réforme économique", "Si les réparations dépassent les 2/3 de la valeur vénale, le scooter est déclaré en perte totale économique.")
            else d.copy("ثلثا القيمة", "الخسارة الاقتصادية الكلية", "إذا تجاوزت تكلفة الإصلاح ثلثي القيمة السوقية تُعتبر الدراجة في حالة خسارة كلية.")
            "Day 0" -> if (lang == AppLanguage.FR) d.copy("Jour 0", "Échéance de renouvellement", "Payez AVANT l'échéance pour conserver votre réduction fidélité 2 ans sans interruption (1 jour de retard la remet à 0 !).")
            else d.copy("اليوم 0", "تاريخ التجديد", "ادفع قبل انتهاء الصلاحية للحفاظ على تخفيض الوفاء (تأخير يوم واحد يصفره!).")
            "+10 days" -> if (d.title.contains("Notice", ignoreCase = true)) {
                if (lang == AppLanguage.FR) d.copy("+10 jours", "Mise en demeure", "L'assureur peut envoyer une lettre recommandée de mise en demeure (Art. 21, Loi n° 17-99).")
                else d.copy("+10 أيام", "إنذار رسمي بالدفع", "يمكن للمؤمِّن إرسال رسالة إنذار مضمونة (المادة 21 من القانون 17-99).")
            } else {
                if (lang == AppLanguage.FR) d.copy("+10 jours", "Résiliation (Jour 30)", "La résiliation prend effet 30 jours après la mise en demeure. La garantie ne reprend qu'à midi le lendemain du paiement complet.")
                else d.copy("+10 أيام", "فسخ العقد (اليوم 30)", "يسري الفسخ في اليوم 30 بعد الإنذار، ولا تعود التغطية إلا ظهر اليوم الموالي للأداء الكامل.")
            }
            "+20 days" -> if (lang == AppLanguage.FR) d.copy("+20 jours", "Garantie suspendue", "Vous n'êtes PLUS couvert, mais vous restez redevable de la totalité de la prime annuelle.")
            else d.copy("+20 يوماً", "تعليق التغطية", "لم تعد مغطى بالتأمين، ومع ذلك تبقى مديناً بكامل القسط السنوي.")
            else -> d
        }
    }

    fun localizeHabit(h: InsuranceHabit, lang: AppLanguage): InsuranceHabit {
        if (lang == AppLanguage.EN) return h
        val key = h.title
        return when {
            key.contains("Cylindrée") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "La cylindrée est contractuelle",
                "Pour les 2- et 3-roues, la cylindrée est un élément essentiel du risque. Toute modification (débridage, kit) doit être déclarée par lettre recommandée avant (ou sous 8 jours)."
            ) else InsuranceHabit(
                "سعة المحرك شرط تعاقدي",
                "في الدراجات ذات العجلتين، سعة المحرك عنصر أساسي في الخطر. أي تعديل يجب التصريح به برسالة مضمونة مسبقاً (أو خلال 8 أيام)."
            )
            key.contains("Mirrors & Wheels") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Rétroviseurs & roues exclus par défaut",
                "En Vol (R9), le vol isolé des rétroviseurs ou roues/pneus est exclu sauf extension payante explicitement portée sur vos CP."
            ) else InsuranceHabit(
                "المرايا والعجلات غير مشمولة افتراضياً",
                "في ضمان السرقة R9، سرقة المرايا أو العجلات وحدها مستثناة ما لم تضف ملحقاً صريحاً في العقد."
            )
            key.contains("Top-Case") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Piège top-case, casque & effets personnels",
                "Les CG définissent les effets personnels comme placés dans l'habitacle/coffre d'une voiture. Demandez confirmation écrite pour un top-case ou coffre sous selle."
            ) else InsuranceHabit(
                "الصندوق الخلفي والخوذة والأغراض الشخصية",
                "العقود تعرّف الأغراض الشخصية عادةً داخل مقصورة السيارة. اطلب تأكيداً مكتوباً لتغطية ما بداخل الصندوق أو تحت المقعد."
            )
            key.contains("Added Electronics") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Électronique ajoutée (GPS / Dashcam)",
                "Traceurs GPS et caméras ne sont couverts que s'ils sont fixés à demeure ET montés d'origine ou déclarés expressément."
            ) else InsuranceHabit(
                "الإلكترونيات المضافة (GPS / كاميرا)",
                "أجهزة التتبع والكاميرات لا تُغطى إلا إذا كانت مثبتة دائماً ومصرحاً بها صراحة عند التركيب."
            )
            key.contains("Never Admit Fault") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Ne jamais reconnaître sa faute sur place",
                "Une reconnaissance de responsabilité privée n'engage pas l'assureur — elle n'engage que vous. Décrivez simplement les faits objectivement."
            ) else InsuranceHabit(
                "لا تعترف بالخطأ في عين المكان",
                "الاعتراف الشخصي بالمسؤولية لا يُلزم شركة التأمين بل يُلزمك وحدك. اكتفِ بوصف الوقائع بموضوعية."
            )
            key.contains("Don't Repair > 500") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Ne pas réparer > 500 MAD avant l'expert",
                "Réparer avant détruit la preuve des dégâts et empêche l'expertise. Attendez la visite de l'expert mandaté."
            ) else InsuranceHabit(
                "لا تُصلح > 500 درهم قبل الخبير",
                "الإصلاح المسبق يزيل دليل الضرر ويمنع المعاينة. انتظر زيارة خبير التأمين."
            )
            key.contains("Contest Lowball") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Contester une offre faible (Expertise contradictoire)",
                "Vous pouvez mandater votre propre expert. En cas de désaccord, un troisième expert tranche à la majorité (frais partagés 50/50)."
            ) else InsuranceHabit(
                "الطعن في التعويض المنخفض (خبرة مضادة)",
                "يمكنك تعيين خبيرك الخاص. وعند الاختلاف يحسم خبير ثالث بالأغلبية (التكلفة مناصفة 50/50)."
            )
            key.contains("Never Settle Privately") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Ne pas transiger seul avec le tiers",
                "Après indemnisation, l'assureur exerce son recours (subrogation). Signer un accord privé peut réduire ou annuler votre indemnité."
            ) else InsuranceHabit(
                "لا تتصالح بشكل منفرد مع الطرف الآخر",
                "بعد تعويضك تحل شركة التأمين محلك قانونياً. التنازل الخاص قد ينقص أو يلغي تعويضك."
            )
            key.contains("Go Cold") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Ne laissez pas traîner un litige",
                "La prescription est de 2 ans (5 ans pour les blessures R20). Passé ce délai, tout recours juridique est perdu."
            ) else InsuranceHabit(
                "لا تترك النزاع يتقادم",
                "أجل التقادم سنتان (و5 سنوات لإصابات R20). بعد انقضائه تسقط حقوقك القانونية."
            )
            key.contains("Paid Delivery") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "La livraison rémunérée annule la couverture perso",
                "Livrer repas ou colis (transport à titre onéreux) avec une police personnelle annule la garantie. Déclarez l'usage professionnel !"
            ) else InsuranceHabit(
                "التوصيل التجاري يُلغي التأمين الشخصي",
                "توصيل الطلبات أو الطرود بعقد شخصي يُسقط التغطية وقت الحاجة. صرّح بالاستعمال المهني!"
            )
            key.contains("Expired / Missing License") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Permis expiré / absent ou alcool / stupéfiants",
                "Un permis expiré équivaut à une absence de permis au contrat. Couverture nulle (sauf incendie, vol ou violence)."
            ) else InsuranceHabit(
                "رخصة منتهية / مفقودة أو كحول / مخدرات",
                "الرخصة المنتهية تُعامل كغياب للرخصة في العقد وتُلغي التغطية (باستثناء السرقة أو الحريق)."
            )
            key.contains("No Attestation") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Sans attestation sur soi = risque de refus",
                "Le Titre III exclut les dommages lorsque l'attestation/plaque réglementaire fait défaut — la preuve vous incombe."
            ) else InsuranceHabit(
                "غياب شهادة التأمين معك = خطر رفض التعويض",
                "عدم حمل الشهادة السارية أو اللوحة القانونية وقت الحادث يعرضك لرفض الضمان."
            )
            key.contains("Races, Oueds") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Courses, oueds & routes fermées",
                "Aucune couverture lors de courses, rallyes, traversées d'oueds/gués ou circulation sur routes/ponts déclarés impraticables."
            ) else InsuranceHabit(
                "السباقات والأودية والطرق المغلقة",
                "لا تغطية أثناء السباقات أو عبور الأودية أو السير في طرق وجسور معلنة مغلقة."
            )
            key.contains("Natural Disasters") -> if (lang == AppLanguage.FR) InsuranceHabit(
                "Catastrophes naturelles & garde en atelier",
                "Inondations, grêle, tempêtes et séismes sont exclus sans R12/R13. Les dégâts confiés à un garagiste relèvent de SA RC pro."
            ) else InsuranceHabit(
                "الكوارث الطبيعية وعهدة الورشة",
                "الفيضانات والبرد والعواصف مستثناة دون R12/R13. الأضرار أثناء وجود الدراجة عند الميكانيكي يغطيها تأمين ورشته."
            )
            else -> h
        }
    }

    fun localizeAgeBracket(row: AgeCapRow, lang: AppLanguage): AgeCapRow {
        if (lang == AppLanguage.EN) return row
        val bracket = when (row.ageBracket) {
            "Under 5 years" -> if (lang == AppLanguage.FR) "Moins de 5 ans" else "أقل من 5 سنوات"
            "5 to 12 years" -> if (lang == AppLanguage.FR) "De 5 à 12 ans" else "من 5 إلى 12 سنة"
            "12 to 70 years" -> if (lang == AppLanguage.FR) "De 12 à 70 ans" else "من 12 إلى 70 سنة"
            "Over 70 years" -> if (lang == AppLanguage.FR) "Plus de 70 ans" else "أكثر من 70 سنة"
            else -> row.ageBracket
        }
        return row.copy(ageBracket = bracket)
    }

    fun localizeSceneStep(index: Int, raw: String, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return raw
        val fr = listOf(
            "Relever les deux numéros de police et d'attestation",
            "Noter la date, l'heure exacte, le lieu et la météo / état de la route",
            "Photographier positions des véhicules, dégâts, plaques et traces de freinage",
            "Noter nom, adresse et numéro de permis du conducteur sur place",
            "Recueillir noms et téléphones des témoins avant leur départ",
            "Décrire précisément causes, circonstances et éventuelles blessures"
        )
        val ar = listOf(
            "تدوين رقمي عقدي التأمين ورقمي الشهادتين",
            "تسجيل التاريخ والوقت الدقيق والمكان وحالة الطريق والطقس",
            "تصوير وضعية المركبات والأضرار واللوحات وآثار الفرملة",
            "تدوين اسم السائق وعنوانه ورقم رخصته في عين المكان",
            "جمع أسماء وأرقام هواتف الشهود قبل مغادرتهم",
            "توثيق الأسباب والظروف وأي إصابات بدقة"
        )
        return (if (lang == AppLanguage.FR) fr else ar).getOrElse(index) { raw }
    }

    fun localizeInsurerClassNote(insurer: AcapsInsurer, lang: AppLanguage): String {
        if (lang == AppLanguage.EN) return insurer.classNote
        return when {
            insurer.shortName.contains("Sanlam", ignoreCase = true) -> if (lang == AppLanguage.FR) {
                "CG Assur'Auto de référence (42 pages) utilisées pour ce guide. Agréments : 7° Corporels, 10° Corps, 11° RC Auto, 20° Vol, 27° Protection juridique."
            } else {
                "الشروط العامة المرجعية المعتمدة لهذا الدليل. الاعتمادات: 7° بدني، 10° هيكل، 11° مسؤولية مدنية، 20° سرقة، 27° حماية قانونية."
            }
            insurer.shortName.equals("MCMA", ignoreCase = true) -> if (lang == AppLanguage.FR) {
                "Agréments : 7° Corporels, 10° Corps, 11° RC Auto (incl. défense & recours), 20° Vol. La branche 27° autonome n'est pas listée sur sa fiche ACAPS."
            } else {
                "الاعتمادات: 7° بدني، 10° هيكل، 11° مسؤولية مدنية (تشمل الدفاع والرجوع)، 20° سرقة. فرع الحماية القانونية 27° المستقل غير مدرج ببطاقة ACAPS."
            }
            else -> if (lang == AppLanguage.FR) {
                "Agréments ACAPS : 7° Corporels, 10° Corps, 11° RC Auto, 20° Vol, 27° Protection juridique."
            } else {
                "اعتمادات ACAPS: 7° بدني، 10° هيكل، 11° مسؤولية مدنية، 20° سرقة، 27° حماية قانونية."
            }
        }
    }

    fun localizeOfficialSource(src: InsuranceOfficialSource, lang: AppLanguage): InsuranceOfficialSource {
        if (lang == AppLanguage.EN) return src
        return when {
            src.title.contains("17-99") -> if (lang == AppLanguage.FR) src.copy(
                title = "Code des Assurances (Loi n° 17-99)",
                subtitle = "Texte juridique officiel consolidé (PDF ACAPS)"
            ) else src.copy(
                title = "مدونة التأمينات (القانون رقم 17-99)",
                subtitle = "النص القانوني الرسمي الموحّد (PDF ACAPS)"
            )
            src.title.contains("1053-06") -> if (lang == AppLanguage.FR) src.copy(
                title = "Arrêté n° 1053-06 (Conditions types RC Auto)",
                subtitle = "Conditions générales types officielles de la RC Auto (PDF ACAPS)"
            ) else src.copy(
                title = "القرار رقم 1053-06 (الشروط النموذجية للتأمين)",
                subtitle = "الشروط النموذجية الرسمية للمسؤولية المدنية للسيارات والدراجات"
            )
            src.title.contains("Public Guide") -> if (lang == AppLanguage.FR) src.copy(
                title = "ACAPS — Guide public Assurance Auto",
                subtitle = "Conseils grand public de l'autorité marocaine de contrôle"
            ) else src.copy(
                title = "ACAPS — دليل العموم لتأمين المركبات",
                subtitle = "إرشادات المستهلك من هيئة مراقبة التأمينات بالمغرب"
            )
            src.title.contains("Licensed Insurers") -> if (lang == AppLanguage.FR) src.copy(
                title = "ACAPS — Liste des assureurs agréés",
                subtitle = "Vérifier qu'un assureur ou intermédiaire est agréé au Maroc"
            ) else src.copy(
                title = "ACAPS — لائحة شركات التأمين المعتمدة",
                subtitle = "التحقق من اعتماد أي شركة تأمين أو وسيط بالمغرب"
            )
            src.title.contains("Le360") -> if (lang == AppLanguage.FR) src.copy(
                title = "Le360 — Évolution tarifs RC Auto 2027",
                subtitle = "Hausse annoncée d'environ 10 % HT à partir du 1er janvier 2027"
            ) else src.copy(
                title = "Le360 — تحديث تعريفة التأمين الإجباري 2027",
                subtitle = "زيادة مرتقبة بنحو 10% ابتداءً من فاتح يناير 2027"
            )
            src.title.contains("NARSA") -> if (lang == AppLanguage.FR) src.copy(
                title = "NARSA — Sécurité Routière Maroc",
                subtitle = "Portail officiel sécurité routière, permis et immatriculation"
            ) else src.copy(
                title = "NARSA — الوكالة الوطنية للسلامة الطرقية",
                subtitle = "البوابة الرسمية للسلامة الطرقية ورخص السياقة والترقيم"
            )
            else -> src
        }
    }
}
