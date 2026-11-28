package com.example.educards.ui.math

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.ui.BigButton
import com.example.educards.ui.CheerCharacters
import com.example.educards.ui.CorrectGreen
import com.example.educards.ui.Cream
import com.example.educards.ui.DancingEmoji
import com.example.educards.ui.DisplayFamily
import com.example.educards.ui.Fireworks
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.Orange
import com.example.educards.ui.Teal
import com.example.educards.ui.TealDeep
import com.example.educards.ui.WrongRed
import com.example.educards.util.Speaker
import com.example.educards.util.rememberSpeaker
import kotlinx.coroutines.delay
import kotlin.random.Random

enum class Op(val title: String, val symbol: String) {
    ADD("加法闯关", "+"),
    SUB("减法闯关", "−")
}

data class Question(val a: Int, val b: Int, val op: Op) {
    val answer: Int = if (op == Op.ADD) a + b else a - b
}

internal fun buildQuestions(op: Op, count: Int = 10): List<Question> {
    val random = Random(System.nanoTime())
    val result = mutableListOf<Question>()
    var last: Question? = null
    while (result.size < count) {
        val question = if (op == Op.ADD) {
            val a = random.nextInt(1, 10)
            val b = random.nextInt(1, 11 - a)
            Question(a, b, op)
        } else {
            val a = random.nextInt(2, 11)
            val b = random.nextInt(1, a + 1)
            Question(a, b, op)
        }
        if (last?.a != question.a || last?.b != question.b) {
            result += question
            last = question
        }
    }
    return result
}

internal fun optionSet(question: Question): List<Int> {
    val values = linkedSetOf(question.answer)
    while (values.size < 4) {
        values += Random.nextInt(0, 11)
    }
    return values.shuffled()
}

@Composable
fun GameScreen(op: Op, onBack: () -> Unit) {
    var round by rememberSaveable { mutableIntStateOf(0) }
    val questions = remember(op, round) { buildQuestions(op) }
    var index by remember(op, round) { mutableIntStateOf(0) }
    var firstTry by remember(op, round) { mutableIntStateOf(0) }
    var wrongTries by remember(op, round, index) { mutableIntStateOf(0) }
    var wrongChoice by remember(op, round, index) { mutableStateOf<Int?>(null) }
    var solved by remember(op, round, index) { mutableStateOf(false) }
    val speaker = rememberSpeaker()

    if (index >= questions.size) {
        Celebration(
            correct = firstTry,
            total = questions.size,
            speaker = speaker,
            onAgain = { round += 1 },
            onBack = onBack
        )
        return
    }

    val question = questions[index]
    val options = remember(op, round, index) { optionSet(question) }

    LaunchedEffect(solved) {
        if (solved) {
            delay(900)
            index += 1
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = op.title,
            subtitle = "第 ${index + 1} / ${questions.size} 题 · 已得 ⭐ $firstTry",
            onBack = onBack
        )
        LinearProgressIndicator(
            progress = { index / questions.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = if (op == Op.ADD) Orange else Teal,
            trackColor = Color.White
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.5f))
            Equation(question, solved)
            Spacer(Modifier.height(12.dp))
            Visual(question)
            Spacer(Modifier.height(6.dp))
            if (question.op == Op.SUB) {
                Text(
                    "划线的是被拿走的 ${question.b} 个",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
            }
            Spacer(Modifier.weight(0.5f))
            Box(Modifier.height(36.dp), contentAlignment = Alignment.Center) {
                when {
                    solved -> Text(
                        "答对啦！+1 ⭐",
                        style = MaterialTheme.typography.titleMedium,
                        color = TealDeep
                    )
                    wrongTries > 0 -> Text(
                        "数一数上面的图案，再试一次吧 😊",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoft
                    )
                }
            }
            Options(
                options = options,
                answer = question.answer,
                solved = solved,
                wrongChoice = wrongChoice,
                onPick = { value ->
                    if (!solved) {
                        if (value == question.answer) {
                            solved = true
                            if (wrongTries == 0) firstTry += 1
                            speaker.speak("答对了")
                        } else {
                            wrongTries += 1
                            wrongChoice = value
                        }
                    }
                }
            )
            Spacer(Modifier.weight(0.7f))
        }
    }
}

@Composable
private fun Equation(question: Question, solved: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val parts = listOf(
            question.a.toString(),
            question.op.symbol,
            question.b.toString(),
            "=",
            if (solved) question.answer.toString() else "?"
        )
        parts.forEachIndexed { position, part ->
            Text(
                text = part,
                fontSize = if (position == parts.lastIndex) 50.sp else 44.sp,
                fontFamily = if (position % 2 == 0) DisplayFamily else FontFamily.Default,
                color = if (position == parts.lastIndex && solved) TealDeep else Ink
            )
            if (position < parts.lastIndex) {
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}

@Composable
private fun Visual(question: Question) {
    val text = buildAnnotatedString {
        if (question.op == Op.ADD) {
            append("🍎".repeat(question.a))
            append("  +  ")
            append("🍎".repeat(question.b))
        } else {
            append("🍎".repeat(question.answer))
            withStyle(
                SpanStyle(
                    color = Color(0x59C06C6C),
                    textDecoration = TextDecoration.LineThrough
                )
            ) {
                append("🍎".repeat(question.b))
            }
        }
    }
    Text(
        text = text,
        fontSize = 30.sp,
        lineHeight = 44.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
    )
}

@Composable
private fun Options(
    options: List<Int>,
    answer: Int,
    solved: Boolean,
    wrongChoice: Int?,
    onPick: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        options.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                pair.forEach { value ->
                    val background = when {
                        solved && value == answer -> CorrectGreen
                        !solved && wrongChoice == value -> WrongRed
                        else -> Color.White
                    }
                    Box(
                        modifier = Modifier
                            .width(124.dp)
                            .height(70.dp)
                            .shadow(3.dp, RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                            .background(background)
                            .clickable(enabled = !solved) { onPick(value) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (solved && value == answer) "$value ✓" else value.toString(),
                            fontFamily = DisplayFamily,
                            fontSize = 32.sp,
                            color = Ink
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Celebration(
    correct: Int,
    total: Int,
    speaker: Speaker,
    onAgain: () -> Unit,
    onBack: () -> Unit
) {
    val perfect = correct >= total
    val cheer = remember(perfect) { if (perfect) CheerCharacters.random() else null }
    LaunchedEffect(perfect) {
        cheer?.let {
            speaker.speak(
                "${it.name}说：你真厉害，恭喜你全做对了！",
                pitch = it.pitch,
                rate = 0.95f
            )
        }
    }
    val stars = when {
        correct >= 9 -> 3
        correct >= 6 -> 2
        else -> 1
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        if (perfect) {
            Fireworks(Modifier.fillMaxSize())
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (perfect && cheer != null) {
                DancingEmoji(cheer.emoji, fontSize = 82.sp)
                Spacer(Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.92f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "“你真厉害，恭喜你全做对了！”",
                        fontSize = 21.sp,
                        color = TealDeep,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "—— ${cheer.name} 为你喝彩",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoft
                    )
                }
                Spacer(Modifier.height(10.dp))
            } else {
                Text("🎉", fontSize = 72.sp)
                Spacer(Modifier.height(4.dp))
            }
            Text("太棒了！", fontFamily = DisplayFamily, fontSize = 48.sp, color = Ink)
            Text(
                "第一次就答对 $correct / $total 题",
                style = MaterialTheme.typography.bodyLarge,
                color = InkSoft
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { i ->
                    Text(if (i < stars) "⭐" else "☆", fontSize = 44.sp)
                }
            }
            Spacer(Modifier.height(44.dp))
            BigButton("再玩一次", Orange) { onAgain() }
            Spacer(Modifier.height(14.dp))
            BigButton("返回", Teal) { onBack() }
        }
    }
}
