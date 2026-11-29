package com.example.educards.ui.english

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.data.EnglishStore
import com.example.educards.ui.BigButton
import com.example.educards.ui.CorrectGreen
import com.example.educards.ui.Cream
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.WrongRed
import com.example.educards.util.Speaker
import com.example.educards.util.rememberSpeaker
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class ExamPart(val title: String, val instruction: String) {
    MEANING("第一关 · 选意思", "选出单词的正确意思"),
    LISTEN("第二关 · 听音选词", "听发音，选出正确的单词"),
    FILL("第三关 · 句子填空", "选出句子里缺少的单词")
}

data class EngQuestion(
    val word: EnglishWord,
    val part: ExamPart,
    val options: List<String>
) {
    val answer: String get() = if (part == ExamPart.MEANING) word.meaning else word.word
    val blankedExample: String get() = blankWord(word.example, word.word)
}

data class QuizResult(
    val correct: Int,
    val total: Int,
    val partCorrect: Map<ExamPart, Int>,
    val partTotal: Map<ExamPart, Int>,
    val wrongWords: List<EnglishWord>
) {
    val scorePercent: Int get() = if (total == 0) 0 else correct * 100 / total
}

fun blankWord(example: String, word: String): String =
    Regex("\\b${Regex.escape(word)}\\b", RegexOption.IGNORE_CASE).replace(example, "______")

fun buildQuestions(
    words: List<EnglishWord>,
    parts: List<ExamPart>,
    seed: Int
): List<EngQuestion> {
    val random = Random(seed)
    val meanings = EnglishWords.map { it.meaning }.distinct()
    val allWords = EnglishWords.map { it.word }.distinct()
    return parts.flatMap { part ->
        words.map { word ->
            val answer = if (part == ExamPart.MEANING) word.meaning else word.word
            val pool = if (part == ExamPart.MEANING) meanings else allWords
            val distractors = pool.filter { it != answer }.shuffled(random).take(3)
            EngQuestion(word, part, (distractors + answer).shuffled(random))
        }
    }
}

@Composable
fun EnglishExamScreen(
    level: EnglishLevel,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val store = remember { EnglishStore(context) }
    val speaker = rememberSpeaker()
    val items = remember(level) {
        store.pendingSession()?.takeIf { it.first == level }?.second
            ?: store.ensureSession(level)
    }
    var result by remember { mutableStateOf<QuizResult?>(null) }

    val finished = result
    if (finished != null) {
        ExamResult(level = level, result = finished, onDone = onDone)
        return
    }

    if (items.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KidsTopBar(title = "${level.label}单词考试", onBack = onBack)
            Spacer(Modifier.weight(1f))
            Text("暂时没有要考的单词啦", style = MaterialTheme.typography.titleMedium, color = InkSoft)
            Spacer(Modifier.weight(1f))
        }
        return
    }

    val questions = remember(items) {
        buildQuestions(
            words = items,
            parts = ExamPart.values().toList(),
            seed = items.map { it.word }.hashCode()
        )
    }
    QuizFlow(
        title = "${level.label}单词考试",
        subtitle = "30 题 · 选意思 / 听音选词 / 句子填空",
        questions = questions,
        store = store,
        speaker = speaker,
        accent = level.color,
        onBack = onBack,
        onFinish = { outcome ->
            store.completeSession()
            result = outcome
        }
    )
}

@Composable
internal fun QuizFlow(
    title: String,
    subtitle: String,
    questions: List<EngQuestion>,
    store: EnglishStore,
    speaker: Speaker,
    accent: Color,
    onBack: () -> Unit,
    onFinish: (QuizResult) -> Unit
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var chosen by remember { mutableStateOf<String?>(null) }
    var correct by remember { mutableIntStateOf(0) }
    val partCorrect = remember { mutableStateMapOf<ExamPart, Int>() }
    val partTotal = remember { mutableStateMapOf<ExamPart, Int>() }
    val wrongWords = remember { mutableStateListOf<EnglishWord>() }

    val safeIndex = index.coerceIn(0, questions.lastIndex.coerceAtLeast(0))
    val question = questions[safeIndex]
    val answered = chosen != null
    val isCorrect = chosen == question.answer

    LaunchedEffect(safeIndex) {
        if (question.part == ExamPart.LISTEN && chosen == null) {
            delay(200)
            speaker.speakEnglish(question.word.word)
        }
    }

    LaunchedEffect(chosen) {
        if (chosen == null) return@LaunchedEffect
        delay(1200)
        if (safeIndex >= questions.lastIndex) {
            onFinish(
                QuizResult(
                    correct = correct,
                    total = questions.size,
                    partCorrect = partCorrect.toMap(),
                    partTotal = partTotal.toMap(),
                    wrongWords = wrongWords.toList()
                )
            )
        } else {
            chosen = null
            index = safeIndex + 1
        }
    }

    fun choose(option: String) {
        if (chosen != null) return
        chosen = option
        val current = questions[safeIndex]
        partTotal[current.part] = (partTotal[current.part] ?: 0) + 1
        if (option == current.answer) {
            correct += 1
            partCorrect[current.part] = (partCorrect[current.part] ?: 0) + 1
            speaker.speak("答对了")
        } else {
            wrongWords.add(current.word)
            store.recordWrong(current.word.word)
            speaker.speak("答错了")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = title,
            subtitle = "第 ${safeIndex + 1} / ${questions.size} 题 · 答对 $correct",
            onBack = onBack
        )
        LinearProgressIndicator(
            progress = { (safeIndex + 1f) / questions.size },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = accent,
            trackColor = Color.White
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(accent.copy(alpha = 0.14f))
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(question.part.title, color = Ink, fontSize = 15.sp)
                Spacer(Modifier.width(8.dp))
                Text(question.part.instruction, color = InkSoft, fontSize = 12.sp)
            }
            Spacer(Modifier.height(12.dp))
            PromptCard(question = question, speaker = speaker)
            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                question.options.forEach { option ->
                    val optionBackground = when {
                        answered && option == question.answer -> CorrectGreen
                        answered && option == chosen -> WrongRed
                        else -> Color.White
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(optionBackground)
                            .clickable(enabled = !answered) { choose(option) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (answered && option == question.answer) "$option ✓" else option,
                            fontSize = if (question.part == ExamPart.MEANING) 17.sp else 19.sp,
                            color = Ink,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    !answered -> Text(
                        when (question.part) {
                            ExamPart.LISTEN -> "点喇叭可以反复听"
                            ExamPart.FILL -> "想一想，哪个单词最合适"
                            ExamPart.MEANING -> "选一个最合适的意思"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft
                    )
                    isCorrect -> Text(
                        "✅ 答对啦！",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink
                    )
                    else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "❌ 正确答案：${question.answer}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink
                        )
                        Text(
                            "这个单词已加入收藏",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun PromptCard(question: EngQuestion, speaker: Speaker) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 132.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(Color.White)
            .padding(horizontal = 18.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        when (question.part) {
            ExamPart.MEANING -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    question.word.word,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold,
                    color = Ink
                )
                Text(question.word.phonetic, fontSize = 16.sp, color = InkSoft)
            }
            ExamPart.LISTEN -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F3FF))
                        .clickable { speaker.speakEnglish(question.word.word) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("🔊", fontSize = 32.sp)
                }
                Spacer(Modifier.height(6.dp))
                Text("点我听发音", style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }
            ExamPart.FILL -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    question.blankedExample,
                    fontSize = 20.sp,
                    lineHeight = 29.sp,
                    color = Ink,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "💡 ${question.word.meaning}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
            }
        }
    }
}

@Composable
private fun ExamResult(level: EnglishLevel, result: QuizResult, onDone: () -> Unit) {
    val medal = when {
        result.scorePercent >= 90 -> "🏆"
        result.scorePercent >= 70 -> "🎉"
        else -> "💪"
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(medal, fontSize = 64.sp)
        Text("考试完成", fontFamily = com.example.educards.ui.DisplayFamily, fontSize = 40.sp, color = Ink)
        Text(
            "${level.label}单词 · 答对 ${result.correct} / ${result.total} 题",
            style = MaterialTheme.typography.titleMedium,
            color = InkSoft
        )
        Text(
            "得分 ${result.scorePercent} 分",
            style = MaterialTheme.typography.bodyLarge,
            color = Ink
        )
        Spacer(Modifier.height(18.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExamPart.values().forEach { part ->
                val total = result.partTotal[part] ?: return@forEach
                Text(
                    "${part.title.substringBefore(" · ")}  ${result.partCorrect[part] ?: 0} / $total",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ink
                )
            }
        }
        if (result.wrongWords.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Text(
                "本次错词（收藏次数已增加）",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft
            )
            Text(
                result.wrongWords.distinctBy { it.word }
                    .joinToString("  ") { "${it.word} ⭐" },
                fontSize = 17.sp,
                color = Ink,
                textAlign = TextAlign.Center,
                lineHeight = 26.sp
            )
        }
        Spacer(Modifier.height(26.dp))
        BigButton("回到英语角", level.color) { onDone() }
    }
}
