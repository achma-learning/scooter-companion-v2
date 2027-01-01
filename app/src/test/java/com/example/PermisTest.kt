package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.permis.PermisExam
import com.example.data.permis.PermisProgress
import com.example.data.permis.PermisQuestions
import com.example.data.permis.PermisTheme
import com.example.ui.components.drawableSigns
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.random.Random

/** Guards the question bank: run it after adding questions to assets/permis/questions.json. */
@RunWith(RobolectricTestRunner::class)
class PermisTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val bank = PermisQuestions.load(context)

    @Test
    fun everyQuestionIsComplete() {
        assertEquals("ids must be unique", bank.size, bank.map { it.id }.toSet().size)
        bank.forEach { q ->
            assertTrue(q.id, Regex("[DLG]\\d+").matches(q.source))
            assertTrue("${q.id}: sign '${q.sign}' can't be drawn", q.sign.isEmpty() || q.sign in drawableSigns)
            assertEquals("${q.id}: same answers in both languages", q.fr.answers.size, q.ar.answers.size)
            listOf(q.fr, q.ar).forEach { t ->
                assertTrue(q.id, t.question.isNotBlank() && t.why.isNotBlank())
                assertTrue(q.id, t.answers.size in 2..4 && t.answers.none { it.isBlank() })
                assertEquals("${q.id}: two identical answers", t.answers.size, t.answers.toSet().size)
            }
        }
    }

    @Test
    fun aMockExamFollowsTheOfficialFormat() {
        repeat(20) { seed ->
            val exam = PermisExam.draw(bank, Random(seed))
            assertEquals(46, exam.size)
            assertEquals(46, exam.map { it.id }.toSet().size)
            assertEquals(PermisTheme.entries.toSet(), exam.map { it.theme }.toSet())
        }
    }

    @Test
    fun theRightAnswerMovesAround() {
        val positions = bank.map { PermisExam.order(it, seed = 7).indexOf(0) }
        assertTrue(positions.toSet().size > 1)
        assertEquals(PermisExam.order(bank[0], 7), PermisExam.order(bank[0], 7))
    }

    @Test
    fun aMistakeLeavesTheListOnceAnsweredRight() {
        val progress = PermisProgress(context)
        progress.record(mapOf("a" to false, "b" to true))
        assertEquals(setOf("a"), progress.load().mistakes)
        progress.record(mapOf("a" to true))
        assertEquals(emptySet<String>(), progress.load().mistakes)
        assertEquals(setOf("a", "b"), progress.load().known)
        progress.recordExam(40)
        progress.recordExam(30)
        assertEquals(40, progress.load().bestExam)
        assertEquals(30, progress.load().lastExam)
    }
}
