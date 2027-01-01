package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Replay
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.permis.PermisExam
import com.example.data.permis.PermisQuestion
import com.example.data.permis.PermisStats
import com.example.data.permis.PermisText
import com.example.data.permis.PermisTheme
import com.example.ui.components.RoadSign
import com.example.ui.components.ScooterCard
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.PermisStrings
import com.example.ui.i18n.garageStrings
import com.example.ui.i18n.permisStrings
import com.example.ui.theme.StatusOkGreen
import com.example.ui.theme.StatusOverdueRed
import kotlin.random.Random

private const val PERMINOU_URL = "https://perminou.narsa.gov.ma/"
private const val YOUTUBE_URL =
    "https://www.youtube.com/results?search_query=%D8%A3%D8%B3%D8%A6%D9%84%D8%A9+%D8%B1%D8%AE%D8%B5%D8%A9+%D8%A7%D9%84%D8%B3%D9%8A%D8%A7%D9%82%D8%A9+%D8%B5%D9%86%D9%81+A+%D8%A7%D9%84%D9%85%D8%BA%D8%B1%D8%A8"

private const val MODE_MENU = "menu"
private const val MODE_TRAIN = "train"
private const val MODE_EXAM = "exam"
private const val MODE_RESULT = "result"

/**
 * Practice for the permis A theory test. Training shows the answer at once; the mock exam only at
 * the end, like the real one. The session survives a screen rotation.
 */
@Composable
fun PermisScreen(
    questions: List<PermisQuestion>,
    stats: PermisStats,
    onAnswered: (Map<String, Boolean>) -> Unit,
    onExamFinished: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ps = permisStrings
    val appLanguage = LocalAppStrings.current.language
    var arabic by rememberSaveable { mutableStateOf(appLanguage == AppLanguage.AR) }
    var mode by rememberSaveable { mutableStateOf(MODE_MENU) }
    var seed by rememberSaveable { mutableIntStateOf(0) }
    var ids by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    // One entry per question answered so far: the index of the answer chosen (0 = right).
    var answers by rememberSaveable { mutableStateOf(arrayListOf<Int>()) }
    var index by rememberSaveable { mutableIntStateOf(0) }
    var askLeave by remember { mutableStateOf(false) }
    val byId = remember(questions) { questions.associateBy { it.id } }

    fun start(newMode: String, session: List<PermisQuestion>, newSeed: Int) {
        seed = newSeed
        ids = ArrayList(session.map { it.id })
        answers = arrayListOf()
        index = 0
        mode = newMode
    }

    fun train(pool: List<PermisQuestion>) {
        val newSeed = Random.nextInt()
        if (pool.isNotEmpty()) start(MODE_TRAIN, pool.shuffled(Random(newSeed)), newSeed)
    }

    fun leave() {
        when (mode) {
            MODE_MENU -> onBack()
            MODE_EXAM -> askLeave = true
            else -> mode = MODE_MENU
        }
    }

    BackHandler(enabled = mode != MODE_MENU) { leave() }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(onClick = ::leave, modifier = Modifier.testTag("permis_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = garageStrings.back)
            }
            Column {
                Text(ps.title, style = MaterialTheme.typography.headlineMedium)
                if (mode == MODE_MENU) {
                    Text(ps.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        val session = ids.mapNotNull { byId[it] }
        when {
            mode == MODE_MENU || session.isEmpty() -> PermisMenu(
                ps = ps,
                questions = questions,
                stats = stats,
                arabic = arabic,
                onArabic = { arabic = it },
                onExam = {
                    val newSeed = Random.nextInt()
                    start(MODE_EXAM, PermisExam.draw(questions, Random(newSeed)), newSeed)
                },
                onTrain = ::train
            )

            mode == MODE_RESULT -> PermisResult(
                ps = ps,
                session = session,
                answers = answers,
                arabic = arabic,
                onReview = { train(session.filterIndexed { i, _ -> !PermisExam.isRight(answers[i]) }) },
                onMenu = { mode = MODE_MENU }
            )

            else -> PermisQuestionPage(
                ps = ps,
                question = session[index],
                position = index,
                total = session.size,
                seed = seed,
                arabic = arabic,
                chosen = answers.getOrNull(index),
                showCorrection = mode == MODE_TRAIN,
                onChoose = { answer ->
                    // In training the first answer is final; in the exam it can be changed.
                    if (mode == MODE_TRAIN && answers.size > index) return@PermisQuestionPage
                    answers = ArrayList(answers.take(index) + answer)
                    if (mode == MODE_TRAIN) onAnswered(mapOf(session[index].id to PermisExam.isRight(answer)))
                },
                onNext = {
                    if (index < session.lastIndex) {
                        index++
                    } else if (mode == MODE_EXAM) {
                        onAnswered(session.mapIndexed { i, q -> q.id to PermisExam.isRight(answers[i]) }.toMap())
                        onExamFinished(answers.count(PermisExam::isRight))
                        mode = MODE_RESULT
                    } else {
                        mode = MODE_MENU
                    }
                }
            )
        }
    }

    if (askLeave) {
        AlertDialog(
            onDismissRequest = { askLeave = false },
            title = { Text(ps.leaveTitle) },
            text = { Text(ps.leaveBody) },
            confirmButton = { TextButton(onClick = { askLeave = false; mode = MODE_MENU }) { Text(ps.leave) } },
            dismissButton = { Button(onClick = { askLeave = false }) { Text(ps.stay) } }
        )
    }
}

private fun PermisQuestion.text(arabic: Boolean): PermisText = if (arabic) ar else fr

/** Question text keeps its own reading direction, whatever the app's language. */
@Composable
private fun QuestionDirection(arabic: Boolean, content: @Composable () -> Unit) = CompositionLocalProvider(
    LocalLayoutDirection provides if (arabic) LayoutDirection.Rtl else LayoutDirection.Ltr,
    content = content
)

@Composable
private fun PermisMenu(
    ps: PermisStrings,
    questions: List<PermisQuestion>,
    stats: PermisStats,
    arabic: Boolean,
    onArabic: (Boolean) -> Unit,
    onExam: () -> Unit,
    onTrain: (List<PermisQuestion>) -> Unit
) {
    val uri = LocalUriHandler.current
    val known = questions.count { it.id in stats.known }
    val mistakes = questions.filter { it.id in stats.mistakes }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(ps.progressFmt(known, questions.size), style = MaterialTheme.typography.titleSmall)
                LinearProgressIndicator(
                    progress = { if (questions.isEmpty()) 0f else known.toFloat() / questions.size },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    drawStopIndicator = {}
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ps.questionLanguage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FilterChip(selected = !arabic, onClick = { onArabic(false) }, label = { Text("Français") })
                    FilterChip(
                        selected = arabic,
                        onClick = { onArabic(true) },
                        label = { Text("العربية") },
                        modifier = Modifier.testTag("permis_arabic_chip")
                    )
                }
            }
        }
        item {
            ScooterCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(ps.examTitle, style = MaterialTheme.typography.titleMedium)
                    Text(
                        ps.examSubFmt(PermisExam.QUESTIONS, PermisExam.PASS_MARK),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    stats.bestExam?.let {
                        Text(
                            ps.bestFmt(it, PermisExam.QUESTIONS),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (it >= PermisExam.PASS_MARK) StatusOkGreen else MaterialTheme.colorScheme.primary
                        )
                    }
                    Button(
                        onClick = onExam,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("permis_start_exam")
                    ) { Text(ps.startExam) }
                }
            }
        }
        item {
            DetailLinkCard(
                icon = Icons.Outlined.Replay,
                title = ps.mistakesTitle,
                subtitle = if (mistakes.isEmpty()) ps.noMistakes else ps.mistakesFmt(mistakes.size),
                testTag = "permis_mistakes",
                onClick = { onTrain(mistakes) }
            )
        }
        item { Text(ps.byTheme, style = MaterialTheme.typography.titleMedium) }
        item { ThemeRow(ps.allThemes, questions, stats, "permis_theme_all") { onTrain(questions) } }
        items(PermisTheme.entries, key = { it.key }) { theme ->
            val pool = questions.filter { it.theme == theme }
            ThemeRow(ps.themes[theme].orEmpty(), pool, stats, "permis_theme_${theme.key}") { onTrain(pool) }
        }
        item { Text(ps.elsewhere, style = MaterialTheme.typography.titleMedium) }
        item {
            DetailLinkCard(Icons.Outlined.School, ps.perminou, ps.perminouSub, "permis_perminou") {
                runCatching { uri.openUri(PERMINOU_URL) }
            }
        }
        item {
            DetailLinkCard(Icons.AutoMirrored.Outlined.OpenInNew, ps.youtube, ps.youtubeSub, "permis_youtube") {
                runCatching { uri.openUri(YOUTUBE_URL) }
            }
        }
        item {
            Text(ps.disclaimer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ThemeRow(title: String, pool: List<PermisQuestion>, stats: PermisStats, tag: String, onClick: () -> Unit) {
    ScooterCard(modifier = Modifier.fillMaxWidth().testTag(tag), onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            val known = pool.count { it.id in stats.known }
            Text(
                "$known/${pool.size}",
                style = MaterialTheme.typography.labelLarge,
                color = if (known == pool.size) StatusOkGreen else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PermisQuestionPage(
    ps: PermisStrings,
    question: PermisQuestion,
    position: Int,
    total: Int,
    seed: Int,
    arabic: Boolean,
    chosen: Int?,
    showCorrection: Boolean,
    onChoose: (Int) -> Unit,
    onNext: () -> Unit
) {
    val text = question.text(arabic)
    val order = remember(question.id, seed) { PermisExam.order(question, seed) }
    val corrected = showCorrection && chosen != null
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(remember(question.id) { ScrollState(0) })
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LinearProgressIndicator(
                progress = { (position + 1f) / total },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                drawStopIndicator = {}
            )
            Text(
                ps.questionFmt(position + 1, total),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (question.sign.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { RoadSign(question.sign) }
            }
            QuestionDirection(arabic) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text.question, style = MaterialTheme.typography.titleLarge, modifier = Modifier.testTag("permis_question"))
                    order.forEach { answer ->
                        AnswerCard(
                            label = text.answers[answer],
                            selected = chosen == answer,
                            color = when {
                                !corrected -> null
                                PermisExam.isRight(answer) -> StatusOkGreen
                                chosen == answer -> StatusOverdueRed
                                else -> null
                            },
                            tag = "permis_answer_$answer",
                            onClick = { onChoose(answer) }
                        )
                    }
                }
            }
            if (corrected && chosen != null) {
                val right = PermisExam.isRight(chosen)
                Text(
                    if (right) ps.right else ps.wrong,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (right) StatusOkGreen else StatusOverdueRed
                )
                Explanation(ps, question, arabic)
            }
        }
        Button(
            onClick = onNext,
            enabled = chosen != null,
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp).height(52.dp).testTag("permis_next")
        ) {
            Text(
                when {
                    position < total - 1 -> ps.next
                    showCorrection -> ps.backToMenu
                    else -> ps.finish
                }
            )
        }
    }
}

@Composable
private fun Explanation(ps: PermisStrings, question: PermisQuestion, arabic: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        QuestionDirection(arabic) {
            Text(question.text(arabic).why, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth())
        }
        Text(ps.source(question.source), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun AnswerCard(label: String, selected: Boolean, color: Color?, tag: String, onClick: () -> Unit) {
    val accent = color ?: MaterialTheme.colorScheme.primary
    Surface(
        onClick = onClick,
        selected = selected,
        shape = MaterialTheme.shapes.medium,
        color = if (selected || color != null) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected || color != null) 2.dp else 1.dp, if (selected || color != null) accent else MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth().testTag(tag)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
        )
    }
}

@Composable
private fun PermisResult(
    ps: PermisStrings,
    session: List<PermisQuestion>,
    answers: List<Int>,
    arabic: Boolean,
    onReview: () -> Unit,
    onMenu: () -> Unit
) {
    val score = answers.count(PermisExam::isRight)
    val passed = score >= PermisExam.PASS_MARK
    val color = if (passed) StatusOkGreen else StatusOverdueRed
    val wrong = session.filterIndexed { i, _ -> !PermisExam.isRight(answers[i]) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            ScooterCard(modifier = Modifier.fillMaxWidth(), containerColor = color.copy(alpha = 0.1f)) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(if (passed) ps.passed else ps.failed, style = MaterialTheme.typography.titleLarge, color = color)
                    Text(
                        ps.scoreFmt(score, session.size),
                        style = MaterialTheme.typography.displayMedium,
                        modifier = Modifier.testTag("permis_score")
                    )
                    Text(ps.neededFmt(PermisExam.PASS_MARK), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (wrong.isNotEmpty()) {
            item {
                Button(onClick = onReview, modifier = Modifier.fillMaxWidth().height(48.dp).testTag("permis_review")) {
                    Text("${ps.reviewWrong} (${wrong.size})")
                }
            }
        }
        item { OutlinedButton(onClick = onMenu, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text(ps.backToMenu) } }
        items(wrong, key = { it.id }) { question ->
            val text = question.text(arabic)
            ScooterCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (question.sign.isNotEmpty()) RoadSign(question.sign, size = 56.dp)
                    QuestionDirection(arabic) {
                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text.question, style = MaterialTheme.typography.titleSmall)
                            Text(text.answers.first(), style = MaterialTheme.typography.bodyMedium, color = StatusOkGreen)
                        }
                    }
                    Explanation(ps, question, arabic)
                }
            }
        }
    }
}
