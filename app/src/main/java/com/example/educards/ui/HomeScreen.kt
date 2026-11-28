package com.example.educards.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.heightIn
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

@Composable
fun HomeScreen(onHanzi: () -> Unit, onMath: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(52.dp))
        Text("🐣", fontSize = 62.sp)
        Spacer(Modifier.height(4.dp))
        Text("卡片小课堂", fontFamily = DisplayFamily, fontSize = 44.sp, color = Ink)
        Text(
            "选一张卡片，开始今天的学习吧",
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft
        )
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
            SubjectCard("语文", "📖", "识字 · 爬山闯关", Teal, onHanzi, Modifier.weight(1f))
            SubjectCard("数学", "🔢", "数数 · 加减", Orange, onMath, Modifier.weight(1f))
        }
        Spacer(Modifier.weight(1f))
        Text(
            "适合幼儿园大班 · 一二年级",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft,
            modifier = Modifier.padding(bottom = 26.dp)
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
            .heightIn(min = 210.dp)
            .shadow(8.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.85f), color)))
            .clickable { onClick() }
            .padding(vertical = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 54.sp)
        Spacer(Modifier.height(10.dp))
        Text(title, fontFamily = DisplayFamily, fontSize = 40.sp, color = Color.White)
        Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
    }
}
