package com.example.educards.ui.english

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.data.EnglishStore
import com.example.educards.ui.Cream
import com.example.educards.ui.DisplayFamily
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.Orange
import com.example.educards.ui.Teal

@Composable
fun EnglishHomeScreen(
    accountName: String?,
    onBack: () -> Unit,
    onLevel: (EnglishLevel) -> Unit,
    onWrongBoard: () -> Unit,
    onDaily: () -> Unit,
    onFavorites: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val store = remember { EnglishStore(context) }
    val dailyDone = store.isDailyDone()
    val dailyScore = store.dailyScore()
    val wrongTotal = store.wrongTotal()
    val favoriteWords = store.favoriteWords()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = "英语单词",
            subtitle = "${accountName ?: "小朋友"} · 每次 10 个词",
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DailyCard(
                    done = dailyDone,
                    score = dailyScore,
                    onClick = onDaily
                )
            }
            item {
                Text(
                    "选一个学段",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
            }
            items(EnglishLevel.values().toList()) { level ->
                LevelRow(
                    level = level,
                    learned = store.learnedCount(level),
                    total = wordsOf(level).size,
                    onClick = { onLevel(level) }
                )
            }
            item {
                Text(
                    "复习与挑战",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
            }
            item {
                EnglishMenuRow(
                    emoji = "🔥",
                    title = "错题榜单",
                    subtitle = if (wrongTotal == 0) "还没有错题，继续保持" else "累计错题 $wrongTotal 次，答错自动收藏",
                    onClick = onWrongBoard
                )
            }
            item {
                EnglishMenuRow(
                    emoji = "⭐",
                    title = "我的收藏",
                    subtitle = if (favoriteWords.isEmpty()) "还没有收藏的单词" else "${favoriteWords.size} 个单词被收藏",
                    onClick = onFavorites
                )
            }
            item {
                Text(
                    "小提示：学完 10 个词马上考试；每天最后记得来打榜，把错词收藏次数降回 1。",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyCard(done: Boolean, score: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Orange.copy(alpha = 0.92f), Color(0xFFF2B84B))
                )
            )
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🏆", fontSize = 40.sp)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(
                if (done) "今日已打榜" else "今日每日打榜",
                fontFamily = DisplayFamily,
                fontSize = 28.sp,
                color = Color.White
            )
            Text(
                if (done) "得分 $score 分 · 收藏次数已降为 1" else "Top 10 错词 · 选意思 + 选单词",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.92f)
            )
        }
        Text(if (done) "查看" else "去挑战", color = Color.White, fontSize = 15.sp)
        Text(" ›", color = Color.White, fontSize = 22.sp)
    }
}

@Composable
private fun LevelRow(
    level: EnglishLevel,
    learned: Int,
    total: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(level.color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Text(level.emoji, fontSize = 24.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(level.label, fontFamily = DisplayFamily, fontSize = 26.sp, color = Ink)
                Spacer(Modifier.width(8.dp))
                Text(level.subtitle, style = MaterialTheme.typography.bodySmall, color = InkSoft)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else learned.toFloat() / total },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = level.color,
                trackColor = level.color.copy(alpha = 0.15f)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text("$learned / $total", style = MaterialTheme.typography.bodySmall, color = InkSoft)
            Text("›", fontSize = 24.sp, color = InkSoft.copy(alpha = 0.5f))
        }
    }
}

@Composable
internal fun EnglishMenuRow(
    emoji: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Teal.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 22.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = InkSoft)
        }
        Text("›", fontSize = 26.sp, color = InkSoft.copy(alpha = 0.5f))
    }
}
