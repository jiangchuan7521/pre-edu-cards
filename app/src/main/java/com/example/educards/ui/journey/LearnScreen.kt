package com.example.educards.ui.journey

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.data.LearningStore
import com.example.educards.ui.BigButton
import com.example.educards.ui.Cream
import com.example.educards.ui.DisplayFamily
import com.example.educards.ui.EduCardColors
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.Teal
import com.example.educards.ui.WordChip
import com.example.educards.util.rememberSpeaker

@Composable
fun LearnScreen(onBack: () -> Unit, onExam: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val store = remember { LearningStore(context) }
    val speaker = rememberSpeaker()
    val items = remember { store.ensureSession() }
    var index by rememberSaveable { mutableIntStateOf(0) }

    if (items.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KidsTopBar(title = "学习生字", onBack = onBack)
            Spacer(Modifier.weight(1f))
            Text("暂时没有可以学习的字啦", style = MaterialTheme.typography.titleMedium, color = InkSoft)
            Spacer(Modifier.weight(1f))
        }
        return
    }

    val safeIndex = index.coerceIn(0, items.lastIndex)
    val item = items[safeIndex]
    val isLast = safeIndex == items.lastIndex
    val cardColor = EduCardColors[safeIndex % EduCardColors.size]

    LaunchedEffect(item.char) { speaker.speak(item.char) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = "学习生字",
            subtitle = "${safeIndex + 1} / ${items.size}",
            onBack = onBack,
            onSpeak = { speaker.speak(item.char) }
        )
        LinearProgressIndicator(
            progress = { (safeIndex + 1f) / items.size },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Teal,
            trackColor = Color.White
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(32.dp))
                    .background(cardColor)
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(item.emoji, fontSize = 40.sp)
                }
                Text(
                    item.char,
                    fontFamily = DisplayFamily,
                    fontSize = 116.sp,
                    lineHeight = 122.sp,
                    color = Ink
                )
                Text(
                    item.pinyin,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkSoft,
                    letterSpacing = 2.sp
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    item.words.forEach { word ->
                        WordChip(word) { speaker.speak(word) }
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    "跟着读一读，记住这个字",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BigButton(
                text = if (isLast) "学完啦，去考试" else "下一个",
                color = Teal
            ) {
                if (isLast) onExam() else index += 1
            }
        }
    }
}