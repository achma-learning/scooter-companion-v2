package com.example.data.permis

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import kotlin.random.Random

/** NARSA's exam topics, grouped the way a rider studies them. Keys match the JSON file. */
enum class PermisTheme(val key: String) {
    SIGNS("signs"),
    PRIORITY("priority"),
    SPEED("speed"),
    MANEUVER("maneuver"),
    RIDER("rider"),
    VEHICLE("vehicle"),
    DRIVER("driver"),
    LAW("law"),
    MOTORWAY("motorway"),
    HAZARD("hazard"),
    ACCIDENT("accident");

    companion object {
        fun fromKey(key: String): PermisTheme? = entries.firstOrNull { it.key == key }
    }
}

/** The first answer is the right one; [PermisExam.order] decides how they are shown. */
data class PermisText(val question: String, val answers: List<String>, val why: String)

data class PermisQuestion(
    val id: String,
    val theme: PermisTheme,
    /** "D38" = décret 2-10-420 art. 38, "L99" = loi 52-05 art. 99, "G17" = official guide, card 17. */
    val source: String,
    /** What the app draws above the question (see RoadSign); empty for none. */
    val sign: String,
    val fr: PermisText,
    val ar: PermisText
)

/**
 * The question bank: original questions written from the published law, decree and ministry guide
 * (never copied from NARSA's exam bank or from another app). Add yours in
 * assets/permis/questions.json; PermisTest checks the file.
 */
object PermisQuestions {
    private const val FILE = "permis/questions.json"

    @Volatile
    private var cache: List<PermisQuestion>? = null

    fun load(context: Context): List<PermisQuestion> = cache ?: parse(
        context.assets.open(FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
    ).also { cache = it }

    fun parse(json: String): List<PermisQuestion> {
        val rows = JSONObject(json).getJSONArray("questions")
        return (0 until rows.length()).map { i ->
            val o = rows.getJSONObject(i)
            PermisQuestion(
                id = o.getString("id"),
                theme = requireNotNull(PermisTheme.fromKey(o.getString("theme"))) { "Unknown theme in ${o.getString("id")}" },
                source = o.getString("source"),
                sign = o.optString("sign", ""),
                fr = text(o.getJSONObject("fr")),
                ar = text(o.getJSONObject("ar"))
            )
        }
    }

    private fun text(o: JSONObject) = PermisText(
        question = o.getString("question"),
        answers = o.getJSONArray("answers").let { a: JSONArray -> (0 until a.length()).map { a.getString(it) } },
        why = o.getString("why")
    )
}

object PermisExam {
    /** NARSA's format for A and A1: 46 questions, 38 right answers to pass. */
    const val QUESTIONS = 46
    const val PASS_MARK = 38

    private const val MIN_PER_THEME = 2

    /** A mock exam: every theme comes up, the rest is drawn at random. */
    fun draw(bank: List<PermisQuestion>, random: Random): List<PermisQuestion> {
        val shuffled = bank.shuffled(random)
        val base = shuffled.groupBy { it.theme }.values.flatMap { it.take(MIN_PER_THEME) }
        return (base + (shuffled - base.toSet())).take(QUESTIONS).shuffled(random)
    }

    /** The order answers are shown in: stable within one session, different in the next. */
    fun order(question: PermisQuestion, seed: Int): List<Int> =
        question.fr.answers.indices.shuffled(Random(seed * 31 + question.id.hashCode()))

    fun isRight(answer: Int): Boolean = answer == 0
}
