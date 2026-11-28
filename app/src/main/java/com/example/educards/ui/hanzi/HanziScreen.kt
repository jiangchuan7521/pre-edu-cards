package com.example.educards.ui.hanzi

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.ui.ArrowButton
import com.example.educards.ui.Cream
import com.example.educards.ui.DisplayFamily
import com.example.educards.ui.EduCardColors
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.Teal
import com.example.educards.ui.WordChip
import com.example.educards.util.Speaker
import com.example.educards.util.rememberSpeaker
import kotlinx.coroutines.launch

@Composable
fun HanziScreen(onBack: () -> Unit) {
    val speaker = rememberSpeaker()
    val pagerState = rememberPagerState(pageCount = { HanziItems.size })
    val scope = rememberCoroutineScope()
    val current = HanziItems[pagerState.currentPage]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = "认汉字",
            subtitle = "${pagerState.currentPage + 1} / ${HanziItems.size}",
            onBack = onBack,
            onSpeak = { speaker.speak(current.char) }
        )
        LinearProgressIndicator(
            progress = { (pagerState.currentPage + 1f) / HanziItems.size },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Teal,
            trackColor = Color.White
        )
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp),
            pageSpacing = 14.dp
        ) { page ->
            HanziCard(
                item = HanziItems[page],
                color = EduCardColors[page % EduCardColors.size],
                speaker = speaker
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 44.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ArrowButton("◀", enabled = pagerState.currentPage > 0) {
                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
            }
            ArrowButton("▶", enabled = pagerState.currentPage < HanziItems.size - 1) {
                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
internal fun HanziCard(item: HanziItem, color: Color, speaker: Speaker) {
    var flipped by rememberSaveable(item.char) { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(420),
        label = "cardFlip"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 4.dp)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .shadow(6.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(color)
            .clickable { flipped = !flipped }
    ) {
        if (rotation <= 90f) {
            HanziFront(item, speaker)
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                HanziBack(item, speaker)
            }
        }
    }
}

@Composable
private fun HanziFront(item: HanziItem, speaker: Speaker) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(90.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Text(item.emoji, fontSize = 40.sp)
        }
        Text(
            item.char,
            fontFamily = DisplayFamily,
            fontSize = 108.sp,
            lineHeight = 114.sp,
            color = Ink
        )
        Text(
            item.pinyin,
            style = MaterialTheme.typography.titleMedium,
            color = InkSoft,
            letterSpacing = 2.sp
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            item.words.forEach { word ->
                WordChip(word) { speaker.speak(word) }
            }
        }
        Spacer(Modifier.weight(1f))
        Text(
            "点卡片翻面 · 点词语跟读",
            style = MaterialTheme.typography.labelSmall,
            color = InkSoft.copy(alpha = 0.65f),
            modifier = Modifier.padding(bottom = 2.dp)
        )
    }
}

@Composable
private fun HanziBack(item: HanziItem, speaker: Speaker) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(item.emoji, fontSize = 48.sp)
        Spacer(Modifier.height(2.dp))
        Text("组词", style = MaterialTheme.typography.labelMedium, color = InkSoft)
        Spacer(Modifier.height(6.dp))
        item.words.forEach { word ->
            Text(
                word,
                fontFamily = DisplayFamily,
                fontSize = 50.sp,
                color = Ink,
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { speaker.speak(word) }
                    .padding(horizontal = 20.dp, vertical = 4.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "点词语或 🔊 听一听",
            style = MaterialTheme.typography.labelSmall,
            color = InkSoft.copy(alpha = 0.65f)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            item.char,
            fontFamily = DisplayFamily,
            fontSize = 26.sp,
            color = InkSoft.copy(alpha = 0.55f)
        )
    }
}
