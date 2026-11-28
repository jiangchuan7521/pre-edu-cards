package com.example.educards.ui.journey

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.example.educards.data.LearningStore
import com.example.educards.ui.BigButton
import com.example.educards.ui.CorrectGreen
import com.example.educards.ui.Cream
import com.example.educards.ui.DancingEmoji
import com.example.educards.ui.DisplayFamily
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.Orange
import com.example.educards.ui.Teal
import com.example.educards.ui.WordChip
import com.example.educards.ui.WrongRed
import com.example.educards.ui.hanzi.HanziItem
import com.example.educards.ui.hanzi.HanziItems
import com.example.educards.util.OfflineSpeech
import com.example.educards.util.Speaker
import com.example.educards.util.SpeechSession
import com.example.educards.util.rememberSpeaker
import kotlinx.coroutines.delay
import kotlin.random.Random

data class ExamOutcome(
    val correctChars: Int,
    val totalChars: Int,
    val newTotalSteps: Int,
    val mountainIndex: Int,
    val stepNumber: Int,
    val summit: Boolean,
    val rewardFood: String?,
    val finishedAll: Boolean
)

@Composable
fun ExamScreen(onBack: () -> Unit, onDone: () -> Unit, onSummit: (Int) -> Unit) {
    val context = LocalContext.current
    val store = remember { LearningStore(context) }
    val speaker = rememberSpeaker()
    val items = remember { store.ensureSession() }

    if (items.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KidsTopBar(title = "汉字小考", onBack = onBack)
            Spacer(Modifier.weight(1f))
            Text("暂时没有要考的字啦", style = MaterialTheme.typography.titleMedium, color = InkSoft)
            Spacer(Modifier.weight(1f))
        }
        return
    }

    var index by rememberSaveable { mutableIntStateOf(0) }
    var correctChars by remember { mutableIntStateOf(0) }
    var outcome by remember { mutableStateOf<ExamOutcome?>(null) }

    fun advance() {
        if (index + 1 >= items.size) {
            if (outcome == null) {
                outcome = buildOutcome(store, correctChars, items.size, items.map { it.char })
                store.clearPending()
            }
        } else {
            index += 1
        }
    }

    val result = outcome
    if (result != null) {
        ExamResult(result, speaker = speaker, onDone = onDone, onSummit = onSummit)
        return
    }

    val item = items[index.coerceIn(0, items.lastIndex)]
    var solved by remember(item.char) { mutableStateOf(false) }
    var wrongChoice by remember(item.char) { mutableStateOf<String?>(null) }
    var hintVisible by remember(item.char) { mutableStateOf(false) }
    var usedCount by remember(item.char) { mutableIntStateOf(store.stat(item.char).tests) }
    val options = remember(item.char) { pinyinOptions(item) }
    val attemptsLeft = (LearningStore.MAX_TESTS - usedCount).coerceAtLeast(0)
    val exhausted = usedCount >= LearningStore.MAX_TESTS && !solved

    fun registerAttempt(correct: Boolean, choice: String?) {
        if (solved || usedCount >= LearningStore.MAX_TESTS) return
        store.recordTest(item.char, correct)
        usedCount = store.stat(item.char).tests
        if (correct) {
            solved = true
            correctChars += 1
            speaker.speak("答对了")
        } else {
            wrongChoice = choice
            hintVisible = true
        }
    }

    var listening by remember { mutableStateOf(false) }
    var holding by remember { mutableStateOf(false) }
    var speechStatus by remember(item.char) { mutableStateOf<String?>(null) }
    var activeSession by remember { mutableStateOf<SpeechSession?>(null) }
    val grammar = remember { HanziItems.joinToString(",", "[", "]") { "\"${it.char}\"" } }

    LaunchedEffect(Unit) {
        if (OfflineSpeech.isReady) return@LaunchedEffect
        speechStatus = "语音模型准备中…"
        OfflineSpeech.ensureLoaded(context) { ok ->
            speechStatus = if (ok) "准备好了，按住话筒读字吧"
            else "语音模型加载失败，可以点拼音作答"
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activeSession?.cancel()
            activeSession = null
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) speechStatus = "需要麦克风权限才能语音答题"
    }

    fun onMicPressStart() {
        if (solved || exhausted) return
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            speechStatus = "允许麦克风后，再按住说话"
            return
        }
        if (!OfflineSpeech.isReady) {
            if (!OfflineSpeech.isLoading) {
                OfflineSpeech.ensureLoaded(context) { }
            }
            speechStatus = if (OfflineSpeech.isLoading) "语音模型准备中…稍等一下"
            else "语音暂时不可用，可以点拼音作答"
            return
        }
        val session = OfflineSpeech.createSession(grammar)
        if (session == null) {
            speechStatus = "语音暂时不可用，可以点拼音作答"
            return
        }
        activeSession?.cancel()
        activeSession = session
        holding = true
        listening = true
        speechStatus = "正在听…松手结束"
        session.start { message ->
            listening = false
            holding = false
            speechStatus = message
        }
    }

    fun onMicPressEnd() {
        holding = false
        if (!listening) return
        listening = false
        val session = activeSession ?: return
        activeSession = null
        speechStatus = "识别中…"
        session.finish { words ->
            val heard = words.filter { it.confidence >= 0.5f }.ifEmpty { words }
            val hit = heard.firstOrNull { speechMatches(it.word, item) }
            if (hit != null) {
                speechStatus = "说得真棒！"
                registerAttempt(true, null)
            } else {
                val best = heard.maxByOrNull { it.confidence }?.word
                speechStatus = if (best.isNullOrBlank()) "没听清，再读一遍吧"
                else "听到「$best」，再试一次吧"
            }
        }
    }

    LaunchedEffect(solved) {
        if (solved) {
            delay(850)
            activeSession?.cancel()
            activeSession = null
            listening = false
            holding = false
            advance()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = "汉字小考",
            subtitle = "第 ${index + 1} / ${items.size} 题 · 答对 $correctChars 个",
            onBack = onBack,
            onSpeak = { speaker.speak(item.char) }
        )
        LinearProgressIndicator(
            progress = { index / items.size.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Orange,
            trackColor = Color.White
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.5f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Text(item.char, fontFamily = DisplayFamily, fontSize = 96.sp, color = Ink)
            }
            Spacer(Modifier.height(14.dp))
            Text("这个字读什么？", style = MaterialTheme.typography.titleMedium, color = InkSoft)
            Text(
                "这个字还能试 $attemptsLeft 次",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft.copy(alpha = 0.75f)
            )
            Text(
                "不认识拼音也没关系，按住 🎤 读出来",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                options.forEach { option ->
                    val isCorrectOne = option == item.pinyin
                    val background = when {
                        solved && isCorrectOne -> CorrectGreen
                        !solved && wrongChoice == option -> WrongRed
                        else -> Color.White
                    }
                    Box(
                        modifier = Modifier
                            .width(236.dp)
                            .height(62.dp)
                            .alpha(if (exhausted) 0.45f else 1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(background)
                            .clickable(enabled = !solved && !exhausted) {
                                registerAttempt(isCorrectOne, option)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (solved && isCorrectOne) "$option ✓" else option,
                            style = MaterialTheme.typography.titleLarge,
                            color = Ink
                        )
                    }
                }
            }
            Spacer(Modifier.weight(0.5f))
            if (exhausted) {
                Text(
                    "试满 5 次啦，先把这个字记一记，下次再学它",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                BigButton("下一个", Teal) { advance() }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .width(122.dp)
                            .height(52.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (listening) Orange else Color.White)
                            .pointerInput(solved, exhausted) {
                                detectTapGestures(
                                    onPress = {
                                        onMicPressStart()
                                        tryAwaitRelease()
                                        onMicPressEnd()
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (listening) "松手结束" else "🎤 按住说话",
                            color = if (listening) Color.White else Ink,
                            fontSize = 16.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(122.dp)
                            .height(52.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White)
                            .clickable(enabled = !solved) { registerAttempt(false, null) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🤔 不会", color = Ink, fontSize = 16.sp)
                    }
                }
                speechStatus?.let { status ->
                    Spacer(Modifier.height(8.dp))
                    Text(
                        status,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Box(Modifier.height(30.dp), contentAlignment = Alignment.Center) {
                if (solved) {
                    Text("答对啦！", style = MaterialTheme.typography.titleMedium, color = Teal)
                }
            }
            Spacer(Modifier.weight(0.4f))
        }
    }

    if (hintVisible) {
        Dialog(onDismissRequest = { hintVisible = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color.White)
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(item.emoji, fontSize = 40.sp)
                Text(item.char, fontFamily = DisplayFamily, fontSize = 72.sp, color = Ink)
                Text(item.pinyin, style = MaterialTheme.typography.titleLarge, color = InkSoft)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item.words.forEach { word ->
                        WordChip(word) { speaker.speak(word) }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    if (exhausted) "先记住它，以后遇到再考你"
                    else "记住它的读音，再试一次吧",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                BigButton(
                    text = if (exhausted) "下一个" else "再试试",
                    color = if (exhausted) Teal else Orange
                ) {
                    hintVisible = false
                    if (exhausted) advance()
                }
            }
        }
    }
}

@Composable
private fun ExamResult(
    outcome: ExamOutcome,
    speaker: Speaker,
    onDone: () -> Unit,
    onSummit: (Int) -> Unit
) {
    val mountain = Mountains[outcome.mountainIndex]
    LaunchedEffect(Unit) {
        val text = when {
            outcome.finishedAll -> "太厉害了，六座大山全部爬完啦！"
            outcome.summit -> "太厉害了，你登上${mountain.name}啦！"
            else -> buildString {
                append("恭喜你，你又可以走一步啦！现在是${mountain.name}第${outcome.stepNumber}个台阶")
                if (outcome.stepNumber < mountain.steps) {
                    append("，下一个是第${outcome.stepNumber + 1}个台阶")
                }
                outcome.rewardFood?.let { food ->
                    append("。${mountain.animalName}奖励你${foodName(food)}")
                }
                append("。")
            }
        }
        speaker.speak(text)
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (outcome.summit) {
            Text("🎉", fontSize = 64.sp)
            Text("到山顶啦！", fontFamily = DisplayFamily, fontSize = 44.sp, color = Ink)
            Text(
                if (outcome.finishedAll) "六座山全部爬完，太厉害了！"
                else "爬完了${mountain.name}",
                style = MaterialTheme.typography.bodyLarge,
                color = InkSoft
            )
        } else {
            Text("👣", fontSize = 56.sp)
            Text("爬上一台阶！", fontFamily = DisplayFamily, fontSize = 40.sp, color = Ink)
            Text(
                "${mountain.name} · 第 ${outcome.stepNumber} / ${mountain.steps} 台阶",
                style = MaterialTheme.typography.bodyLarge,
                color = InkSoft
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "这次考试答对 ${outcome.correctChars} / ${outcome.totalChars} 个字",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft
        )

        outcome.rewardFood?.let { food ->
            Spacer(Modifier.height(18.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .padding(vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DancingEmoji(mountain.animal, fontSize = 44.sp)
                Text(
                    "${mountain.animalName} 奖励你一份好吃的",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
                Text(food, fontSize = 36.sp)
                Text(
                    "${mountain.animalName}吃得真开心！",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
            }
        }

        Spacer(Modifier.height(30.dp))
        if (outcome.summit) {
            BigButton("去山顶庆祝", Orange) { onSummit(outcome.mountainIndex) }
        } else {
            BigButton("回到山路", Teal) { onDone() }
        }
    }
}

private fun pinyinOptions(item: HanziItem): List<String> {
    val random = Random(item.char.hashCode())
    val pool = HanziItems
        .filter { it.char != item.char && it.pinyin != item.pinyin }
        .map { it.pinyin }
        .distinct()
        .shuffled(random)
    return (listOf(item.pinyin) + pool.take(2)).shuffled(random)
}

private val toneFold = mapOf(
    'ā' to 'a', 'á' to 'a', 'ǎ' to 'a', 'à' to 'a',
    'ē' to 'e', 'é' to 'e', 'ě' to 'e', 'è' to 'e',
    'ī' to 'i', 'í' to 'i', 'ǐ' to 'i', 'ì' to 'i',
    'ō' to 'o', 'ó' to 'o', 'ǒ' to 'o', 'ò' to 'o',
    'ū' to 'u', 'ú' to 'u', 'ǔ' to 'u', 'ù' to 'u',
    'ǖ' to 'v', 'ǘ' to 'v', 'ǚ' to 'v', 'ǜ' to 'v', 'ü' to 'v'
)

// 语音识别返回多是汉字而非拼音，所以既接受本字，也放宽到同音字和直接读拼音
private fun speechMatches(spoken: String, item: HanziItem): Boolean {
    if (spoken.isBlank()) return false
    if (spoken.contains(item.char)) return true
    val target = item.pinyin.lowercase().map { toneFold[it] ?: it }
        .filter { it in 'a'..'z' }.joinToString("")
    val heard = spoken.lowercase().map { toneFold[it] ?: it }
        .filter { it in 'a'..'z' }.joinToString("")
    if (target.isNotEmpty() && heard.contains(target)) return true
    return HanziItems.any { it.pinyin == item.pinyin && it.char != item.char && spoken.contains(it.char) }
}

private fun buildOutcome(
    store: LearningStore,
    correctChars: Int,
    totalChars: Int,
    chars: List<String>
): ExamOutcome {
    val newTotal = store.addStep().coerceAtMost(TotalSteps)
    store.saveStepChars(newTotal, chars)
    val summitIndex = Mountains.indices.firstOrNull { cumulativeEnd(it) == newTotal }
    val finishedAll = newTotal >= TotalSteps
    val completed = locate((newTotal - 1).coerceIn(0, TotalSteps))
    val mountain = completed.mountain
    val stepNumber = completed.stepsDone + 1
    val summit = summitIndex != null || finishedAll
    val food = if (!summit) rewardFoodFor(mountain, stepNumber) else null
    if (food != null) store.addReward()
    return ExamOutcome(
        correctChars = correctChars,
        totalChars = totalChars,
        newTotalSteps = newTotal,
        mountainIndex = completed.mountainIndex,
        stepNumber = stepNumber,
        summit = summit,
        rewardFood = food,
        finishedAll = finishedAll
    )
}