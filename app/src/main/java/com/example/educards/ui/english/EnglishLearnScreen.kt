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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.data.EnglishStore
import com.example.educards.ui.BigButton
import com.example.educards.ui.CardWhite
import com.example.educards.ui.CircleButton
import com.example.educards.ui.Cream
import com.example.educards.ui.DisplayFamily
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.Teal
import com.example.educards.util.Speaker
import com.example.educards.util.rememberSpeaker
import kotlinx.coroutines.launch

@Composable
fun EnglishLearnScreen(
    level: EnglishLevel,
    onBack: () -> Unit,
    onExam: () -> Unit
) {
    val context = LocalContext.current.applicationContext
    val store = remember { EnglishStore(context) }
    val speaker = rememberSpeaker()
    val items = remember(level) { store.ensureSession(level) }

    if (items.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KidsTopBar(title = "${level.label}单词", onBack = onBack)
            Spacer(Modifier.weight(1f))
            Text("暂时没有可以学习的单词啦", style = MaterialTheme.typography.titleMedium, color = InkSoft)
            Spacer(Modifier.weight(1f))
        }
        return
    }

    val pagerState = rememberPagerState(pageCount = { items.size })
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage.coerceIn(0, items.lastIndex)
    val isLast = currentPage == items.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = "${level.label}单词",
            subtitle = "${currentPage + 1} / ${items.size} · 学完马上考试",
            onBack = onBack,
            onSpeak = { speaker.speakEnglish(items[currentPage].word) }
        )
        LinearProgressIndicator(
            progress = { (currentPage + 1f) / items.size },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = level.color,
            trackColor = Color.White
        )
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            pageSpacing = 14.dp
        ) { page ->
            WordCard(
                item = items[page],
                level = level,
                store = store,
                speaker = speaker
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BigButton(
                text = if (isLast) "学完啦，去考试" else "下一个",
                color = level.color
            ) {
                if (isLast) onExam() else scope.launch {
                    pagerState.animateScrollToPage(currentPage + 1)
                }
            }
        }
    }
}

@Composable
private fun WordCard(
    item: EnglishWord,
    level: EnglishLevel,
    store: EnglishStore,
    speaker: Speaker
) {
    var favoriteCount by rememberSaveable(item.word) {
        mutableIntStateOf(store.favoriteCount(item.word))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(30.dp))
            .background(CardWhite)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(level.color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(level.emoji, fontSize = 30.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            item.word,
            fontSize = 42.sp,
            lineHeight = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Ink
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                item.phonetic,
                fontSize = 19.sp,
                color = InkSoft,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.width(8.dp))
            CircleButton("🔊") { speaker.speakEnglish(item.word) }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            item.meaning,
            fontSize = 24.sp,
            color = Ink,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(level.color.copy(alpha = 0.10f))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
        Spacer(Modifier.height(18.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(InkSoft.copy(alpha = 0.15f))
        )
        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("例句", style = MaterialTheme.typography.labelMedium, color = InkSoft)
            Spacer(Modifier.weight(1f))
            Text(
                "🔊 读整句",
                fontSize = 15.sp,
                color = Teal,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Teal.copy(alpha = 0.12f))
                    .clickable { speaker.speakEnglish(item.example, rate = 0.82f) }
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            item.example,
            fontSize = 20.sp,
            lineHeight = 29.sp,
            color = Ink,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { speaker.speakEnglish(item.example, rate = 0.82f) }
                .padding(4.dp)
        )
        Text(
            item.exampleCn,
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp)
        )
        Spacer(Modifier.height(18.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(level.color.copy(alpha = 0.12f))
                .clickable {
                    favoriteCount = store.collect(item.word)
                    speaker.speakEnglish(item.word)
                }
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(if (favoriteCount > 0) "⭐" else "☆", fontSize = 24.sp)
            Text(
                "收藏次数 $favoriteCount",
                fontSize = 17.sp,
                color = Ink
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "点单词或 🔊 听发音，点例句听整句",
            style = MaterialTheme.typography.bodySmall,
            color = InkSoft.copy(alpha = 0.7f)
        )
        Spacer(Modifier.height(4.dp))
    }
}
