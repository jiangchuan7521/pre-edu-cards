package com.example.educards.ui.english

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.data.EnglishStore
import com.example.educards.ui.BigButton
import com.example.educards.ui.Cream
import com.example.educards.ui.DisplayFamily
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.Orange
import com.example.educards.util.rememberSpeaker

private const val PASS_PERCENT = 80

@Composable
fun EnglishDailyScreen(onBack: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val store = remember { EnglishStore(context) }
    val speaker = rememberSpeaker()
    val words = remember { store.dailyWords() }
    var started by rememberSaveable { mutableStateOf(false) }
    var result by remember { mutableStateOf<QuizResult?>(null) }
    var doneToday by remember { mutableStateOf(store.isDailyDone()) }
    var bestScore by remember { mutableIntStateOf(store.dailyScore()) }

    val finished = result
    if (finished != null) {
        val passed = finished.scorePercent >= PASS_PERCENT
        LaunchedEffect(finished) {
            if (passed) {
                store.finishDaily(words, finished.scorePercent)
                doneToday = true
                bestScore = finished.scorePercent
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(if (passed) "🏆" else "💪", fontSize = 64.sp)
            Text(
                if (passed) "打榜通过！" else "还差一点点",
                fontFamily = DisplayFamily,
                fontSize = 40.sp,
                color = Ink
            )
            Text(
                "答对 ${finished.correct} / ${finished.total} 题 · 得分 ${finished.scorePercent} 分",
                style = MaterialTheme.typography.titleMedium,
                color = InkSoft
            )
            Spacer(Modifier.height(12.dp))
            Text(
                if (passed) "这 10 个单词的收藏次数已经变为 1，明天再来挑战新的榜单吧！"
                else "答对 $PASS_PERCENT% 以上算通过（$PASS_PERCENT 分）。再练一次就能成功！",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(26.dp))
            BigButton(if (passed) "回到英语角" else "再打一次", Orange) {
                if (passed) onBack() else {
                    result = null
                    started = false
                }
            }
        }
        return
    }

    if (started) {
        val questions = remember(words) {
            buildQuestions(
                words = words,
                parts = listOf(ExamPart.MEANING, ExamPart.LISTEN),
                seed = words.map { it.word }.hashCode() * 31
            )
        }
        QuizFlow(
            title = "每日打榜",
            subtitle = "Top 10 错词 · 选意思 + 选单词",
            questions = questions,
            store = store,
            speaker = speaker,
            accent = Orange,
            onBack = { started = false },
            onFinish = { result = it }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = "每日打榜",
            subtitle = if (doneToday) "今日已完成 · 得分 $bestScore 分" else "每天最后来一次",
            onBack = onBack,
            onSpeak = { speaker.speak("今天我们来打榜，选出错得最多的十个单词") }
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .padding(16.dp)
        ) {
            Text(
                "今日榜单 Top ${words.size}",
                fontFamily = DisplayFamily,
                fontSize = 26.sp,
                color = Ink
            )
            Text(
                "共 ${words.size * 2} 题：选意思 ${words.size} 题 + 选单词 ${words.size} 题；答对 $PASS_PERCENT% 即通过。",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft
            )
            if (doneToday) {
                Text(
                    "今天已经打榜成功，收藏次数已经降为 1。",
                    style = MaterialTheme.typography.bodySmall,
                    color = Orange,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(words) { index, word ->
                val wrong = store.wrongCounts()[word.word] ?: 0
                val favorite = store.favoriteCount(word.word)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${index + 1}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Orange,
                        modifier = Modifier.width(26.dp)
                    )
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(word.word, fontSize = 20.sp, color = Ink, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Text(word.phonetic, fontSize = 13.sp, color = InkSoft)
                        }
                        Text(word.meaning, style = MaterialTheme.typography.bodySmall, color = InkSoft)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        if (wrong > 0) {
                            Text("错 $wrong 次", fontSize = 12.sp, color = Color(0xFFD46A6A))
                        }
                        Text("⭐ $favorite", fontSize = 13.sp, color = InkSoft)
                    }
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BigButton(if (doneToday) "再挑战一次" else "开始打榜", Orange) {
                started = true
            }
        }
    }
}
