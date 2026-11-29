package com.example.educards.ui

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.data.Account

@Composable
fun HomeScreen(
    account: Account?,
    onHanzi: () -> Unit,
    onMath: () -> Unit,
    onEnglish: () -> Unit,
    onAccount: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "你好，${account?.name ?: "小朋友"}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink
                )
                Text(
                    "今天想学点什么？",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft
                )
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .clickable { onAccount() }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(account?.avatar ?: "🙂", fontSize = 18.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    account?.name ?: "选账号",
                    fontSize = 13.sp,
                    color = Ink
                )
                Text(" · 切换", fontSize = 11.sp, color = InkSoft)
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("🐣", fontSize = 50.sp)
        Text("卡片小课堂", fontFamily = DisplayFamily, fontSize = 38.sp, color = Ink)
        Text(
            "选一张卡片，开始今天的学习吧",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft
        )
        Spacer(Modifier.weight(0.6f))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            SubjectCard(
                title = "语文",
                emoji = "📖",
                subtitle = "识字 · 爬山闯关",
                color = Teal,
                onClick = onHanzi,
                modifier = Modifier.weight(1f)
            )
            SubjectCard(
                title = "数学",
                emoji = "🔢",
                subtitle = "数数 · 加减",
                color = Orange,
                onClick = onMath,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(14.dp))
        EnglishCard(onClick = onEnglish)
        Spacer(Modifier.weight(0.6f))
        Text(
            "适合幼儿园大班 · 小学 · 中学",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            modifier = Modifier.padding(bottom = 20.dp)
        )
    }
}

@Composable
private fun SubjectCard(
    title: String,
    emoji: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(178.dp)
            .shadow(8.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.85f), color)))
            .clickable { onClick() }
            .padding(vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 46.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, fontFamily = DisplayFamily, fontSize = 36.sp, color = Color.White)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.9f))
    }
}

@Composable
private fun EnglishCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(102.dp)
            .shadow(8.dp, RoundedCornerShape(26.dp))
            .clip(RoundedCornerShape(26.dp))
            .background(Brush.horizontalGradient(listOf(Blue, TealDeep)))
            .clickable { onClick() }
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(58.dp)
                .height(58.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Text("📘", fontSize = 30.sp)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text("英语", fontFamily = DisplayFamily, fontSize = 34.sp, color = Color.White)
            Text(
                "单词 · 发音 · 考试 · 错题打榜",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
        Text("›", fontSize = 30.sp, color = Color.White)
    }
}
