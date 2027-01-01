package com.example.data.permis

import android.content.Context

data class PermisStats(
    /** Answered right the last time. */
    val known: Set<String> = emptySet(),
    /** Answered wrong the last time: what "my mistakes" goes through. */
    val mistakes: Set<String> = emptySet(),
    val bestExam: Int? = null,
    val lastExam: Int? = null
)

/** Study progress, kept on the phone. */
class PermisProgress(context: Context) {
    private val prefs = context.getSharedPreferences("permis_progress", Context.MODE_PRIVATE)

    fun load() = PermisStats(
        known = prefs.getStringSet(KNOWN, null).orEmpty().toSet(),
        mistakes = prefs.getStringSet(MISTAKES, null).orEmpty().toSet(),
        bestExam = prefs.getInt(BEST, -1).takeIf { it >= 0 },
        lastExam = prefs.getInt(LAST, -1).takeIf { it >= 0 }
    )

    fun record(results: Map<String, Boolean>) {
        val now = load()
        val right = results.filterValues { it }.keys
        val wrong = results.keys - right
        prefs.edit()
            .putStringSet(KNOWN, now.known + right - wrong)
            .putStringSet(MISTAKES, now.mistakes + wrong - right)
            .apply()
    }

    fun recordExam(score: Int) {
        prefs.edit().putInt(LAST, score).putInt(BEST, maxOf(score, prefs.getInt(BEST, -1))).apply()
    }

    private companion object {
        const val KNOWN = "known"
        const val MISTAKES = "mistakes"
        const val BEST = "best_exam"
        const val LAST = "last_exam"
    }
}
