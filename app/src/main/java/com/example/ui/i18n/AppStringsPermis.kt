package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import com.example.data.permis.PermisTheme

/** The permis A screen. The questions themselves exist in French and Arabic only, like the sources. */
data class PermisStrings(
    val title: String,
    val subtitle: String,
    val cardSubFmt: (Int) -> String,
    val progressFmt: (Int, Int) -> String,
    val examTitle: String,
    val examSubFmt: (Int, Int) -> String,
    val bestFmt: (Int, Int) -> String,
    val startExam: String,
    val mistakesTitle: String,
    val mistakesFmt: (Int) -> String,
    val noMistakes: String,
    val byTheme: String,
    val allThemes: String,
    val questionLanguage: String,
    val questionFmt: (Int, Int) -> String,
    val right: String,
    val wrong: String,
    val next: String,
    val finish: String,
    val passed: String,
    val failed: String,
    val scoreFmt: (Int, Int) -> String,
    val neededFmt: (Int) -> String,
    val reviewWrong: String,
    val backToMenu: String,
    val leaveTitle: String,
    val leaveBody: String,
    val leave: String,
    val stay: String,
    val elsewhere: String,
    val perminou: String,
    val perminouSub: String,
    val youtube: String,
    val youtubeSub: String,
    val disclaimer: String,
    val sourceDecree: String,
    val sourceLaw: String,
    val sourceGuide: String,
    val themes: Map<PermisTheme, String>
) {
    fun source(code: String): String {
        val number = code.drop(1).trimStart('0')
        return when (code.first()) {
            'D' -> "$sourceDecree $number"
            'L' -> "$sourceLaw $number"
            else -> "$sourceGuide $number"
        }
    }
}

private val English = PermisStrings(
    title = "Permis A exam",
    subtitle = "Practise for the Moroccan motorcycle theory test",
    cardSubFmt = { "$it questions with explanations, and a mock exam" },
    progressFmt = { known, total -> "$known of $total questions known" },
    examTitle = "Mock exam",
    examSubFmt = { n, pass -> "$n questions, $pass right answers to pass. Same format as NARSA for A and A1. Answers are shown at the end." },
    bestFmt = { score, n -> "Best score: $score/$n" },
    startExam = "Start the exam",
    mistakesTitle = "My mistakes",
    mistakesFmt = { if (it == 1) "1 question to review" else "$it questions to review" },
    noMistakes = "Questions you get wrong will wait for you here.",
    byTheme = "Practise by topic",
    allThemes = "All topics",
    questionLanguage = "Questions in",
    questionFmt = { i, n -> "Question $i of $n" },
    right = "Right",
    wrong = "Wrong",
    next = "Next",
    finish = "See the result",
    passed = "You pass",
    failed = "Not yet",
    scoreFmt = { score, n -> "$score / $n" },
    neededFmt = { "$it needed to pass" },
    reviewWrong = "Review my mistakes",
    backToMenu = "Back to the menu",
    leaveTitle = "Leave the exam?",
    leaveBody = "Your answers to this exam will be lost.",
    leave = "Leave",
    stay = "Keep going",
    elsewhere = "Practise elsewhere",
    perminou = "Perminou, NARSA's official platform",
    perminouSub = "Lessons and tests. Your driving school has to activate the account.",
    youtube = "Permis A questions on YouTube",
    youtubeSub = "Opens a search. Anyone can post there: check answers against the law.",
    disclaimer = "These are original practice questions, not NARSA's exam questions. They come from law 52-05, decree 2-10-420 (2010 text) and the ministry's motorcycle teaching guide. Rules can change: your driving school has the last word.",
    sourceDecree = "Decree 2-10-420, art.",
    sourceLaw = "Law 52-05, art.",
    sourceGuide = "Official motorcycle guide, card",
    themes = mapOf(
        PermisTheme.SIGNS to "Signs and lights",
        PermisTheme.PRIORITY to "Right of way",
        PermisTheme.SPEED to "Speed and distances",
        PermisTheme.MANEUVER to "Overtaking, turning, parking",
        PermisTheme.RIDER to "Rider, passenger, gear",
        PermisTheme.VEHICLE to "The motorcycle and its papers",
        PermisTheme.DRIVER to "Alcohol, fatigue, phone",
        PermisTheme.LAW to "Licence, points, penalties",
        PermisTheme.MOTORWAY to "Motorway",
        PermisTheme.HAZARD to "Night, weather, rail crossings",
        PermisTheme.ACCIDENT to "Accident and first aid"
    )
)

private val French = PermisStrings(
    title = "Examen du permis A",
    subtitle = "Préparez l'épreuve théorique moto du Maroc",
    cardSubFmt = { "$it questions expliquées et un examen blanc" },
    progressFmt = { known, total -> "$known questions sues sur $total" },
    examTitle = "Examen blanc",
    examSubFmt = { n, pass -> "$n questions, $pass bonnes réponses pour réussir : le format NARSA pour A et A1. Les réponses s'affichent à la fin." },
    bestFmt = { score, n -> "Meilleur score : $score/$n" },
    startExam = "Commencer l'examen",
    mistakesTitle = "Mes erreurs",
    mistakesFmt = { if (it <= 1) "$it question à revoir" else "$it questions à revoir" },
    noMistakes = "Les questions ratées vous attendront ici.",
    byTheme = "S'entraîner par thème",
    allThemes = "Tous les thèmes",
    questionLanguage = "Questions en",
    questionFmt = { i, n -> "Question $i sur $n" },
    right = "Bonne réponse",
    wrong = "Mauvaise réponse",
    next = "Suivante",
    finish = "Voir le résultat",
    passed = "Examen réussi",
    failed = "Pas encore",
    scoreFmt = { score, n -> "$score / $n" },
    neededFmt = { "Il en faut $it pour réussir" },
    reviewWrong = "Revoir mes erreurs",
    backToMenu = "Retour au menu",
    leaveTitle = "Quitter l'examen ?",
    leaveBody = "Vos réponses à cet examen seront perdues.",
    leave = "Quitter",
    stay = "Continuer",
    elsewhere = "S'entraîner ailleurs",
    perminou = "Perminou, la plateforme officielle de la NARSA",
    perminouSub = "Cours et tests. L'auto-école doit activer le compte.",
    youtube = "Questions du permis A sur YouTube",
    youtubeSub = "Ouvre une recherche. Chacun peut y publier : vérifiez les réponses avec la loi.",
    disclaimer = "Ce sont des questions d'entraînement originales, pas celles de l'examen NARSA. Elles viennent de la loi 52-05, du décret 2-10-420 (texte de 2010) et du guide officiel d'enseignement moto. Les règles peuvent changer : votre auto-école a le dernier mot.",
    sourceDecree = "Décret 2-10-420, art.",
    sourceLaw = "Loi 52-05, art.",
    sourceGuide = "Guide officiel moto, fiche",
    themes = mapOf(
        PermisTheme.SIGNS to "Panneaux et feux",
        PermisTheme.PRIORITY to "Priorités",
        PermisTheme.SPEED to "Vitesse et distances",
        PermisTheme.MANEUVER to "Dépasser, tourner, stationner",
        PermisTheme.RIDER to "Motard, passager, équipement",
        PermisTheme.VEHICLE to "La moto et ses papiers",
        PermisTheme.DRIVER to "Alcool, fatigue, téléphone",
        PermisTheme.LAW to "Permis, points, sanctions",
        PermisTheme.MOTORWAY to "Autoroute",
        PermisTheme.HAZARD to "Nuit, météo, passage à niveau",
        PermisTheme.ACCIDENT to "Accident et secours"
    )
)

private val Arabic = PermisStrings(
    title = "امتحان رخصة السياقة «أ»",
    subtitle = "استعد للامتحان النظري للدراجات النارية بالمغرب",
    cardSubFmt = { "أسئلة مع الشرح ($it) وامتحان تجريبي" },
    progressFmt = { known, total -> "الأسئلة المحفوظة: $known من $total" },
    examTitle = "امتحان تجريبي",
    examSubFmt = { n, pass -> "عدد الأسئلة $n، ويلزم $pass جوابا صحيحا للنجاح: نفس نظام نارسا للصنفين «أ» و«أ1». تظهر الأجوبة في النهاية." },
    bestFmt = { score, n -> "أفضل نتيجة: $score/$n" },
    startExam = "ابدأ الامتحان",
    mistakesTitle = "أخطائي",
    mistakesFmt = { "أسئلة للمراجعة: $it" },
    noMistakes = "الأسئلة التي تخطئ فيها ستجدها هنا.",
    byTheme = "التدرب حسب الموضوع",
    allThemes = "كل المواضيع",
    questionLanguage = "لغة الأسئلة",
    questionFmt = { i, n -> "السؤال $i من $n" },
    right = "جواب صحيح",
    wrong = "جواب خاطئ",
    next = "التالي",
    finish = "عرض النتيجة",
    passed = "ناجح",
    failed = "ليس بعد",
    scoreFmt = { score, n -> "$score من $n" },
    neededFmt = { "يلزم $it للنجاح" },
    reviewWrong = "مراجعة أخطائي",
    backToMenu = "العودة إلى القائمة",
    leaveTitle = "مغادرة الامتحان؟",
    leaveBody = "ستضيع أجوبتك في هذا الامتحان.",
    leave = "مغادرة",
    stay = "متابعة",
    elsewhere = "التدرب في مكان آخر",
    perminou = "برمينو، المنصة الرسمية لنارسا",
    perminouSub = "دروس واختبارات. يجب أن تفعّل مؤسسة تعليم السياقة الحساب.",
    youtube = "أسئلة رخصة «أ» على يوتيوب",
    youtubeSub = "يفتح بحثا. يمكن لأي شخص النشر هناك: تحقق من الأجوبة بالرجوع إلى القانون.",
    disclaimer = "هذه أسئلة تدريبية أصلية وليست أسئلة امتحان نارسا. مصدرها القانون 52-05 والمرسوم 2-10-420 (نص 2010) والدليل الرسمي لتعليم سياقة الدراجات النارية. قد تتغير القواعد: الكلمة الأخيرة لمؤسسة تعليم السياقة.",
    sourceDecree = "المرسوم 2-10-420، المادة",
    sourceLaw = "القانون 52-05، المادة",
    sourceGuide = "الدليل الرسمي للدراجات النارية، البطاقة",
    themes = mapOf(
        PermisTheme.SIGNS to "العلامات والأضواء",
        PermisTheme.PRIORITY to "الأسبقية",
        PermisTheme.SPEED to "السرعة والمسافات",
        PermisTheme.MANEUVER to "التجاوز والانعطاف والوقوف",
        PermisTheme.RIDER to "السائق والراكب والتجهيزات",
        PermisTheme.VEHICLE to "الدراجة ووثائقها",
        PermisTheme.DRIVER to "الكحول والتعب والهاتف",
        PermisTheme.LAW to "الرخصة والنقط والعقوبات",
        PermisTheme.MOTORWAY to "الطريق السيار",
        PermisTheme.HAZARD to "الليل والطقس والسكة الحديدية",
        PermisTheme.ACCIDENT to "الحوادث والإسعاف"
    )
)

fun permisStringsFor(language: AppLanguage): PermisStrings = when (language) {
    AppLanguage.EN -> English
    AppLanguage.FR -> French
    AppLanguage.AR -> Arabic
}

val permisStrings: PermisStrings
    @Composable
    @ReadOnlyComposable
    get() = permisStringsFor(LocalAppStrings.current.language)
