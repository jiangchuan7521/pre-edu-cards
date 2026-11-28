package com.example.educards.ui.math

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.ui.ArrowButton
import com.example.educards.ui.Cream
import com.example.educards.ui.DisplayFamily
import com.example.educards.ui.EduCardColors
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.Orange
import com.example.educards.ui.PagerDots
import com.example.educards.util.rememberSpeaker
import kotlinx.coroutines.launch

private val ChineseNumerals = listOf("零", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十")

@Composable
fun NumberCardsScreen(onBack: () -> Unit) {
    val speaker = rememberSpeaker()
    val numbers = remember { (0..10).toList() }
    val pagerState = rememberPagerState(pageCount = { numbers.size })
    val scope = rememberCoroutineScope()
    val current = numbers[pagerState.currentPage]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = "认数字",
            subtitle = "${pagerState.currentPage + 1} / ${numbers.size}",
            onBack = onBack,
            onSpeak = { speaker.speak(ChineseNumerals[current]) }
        )
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
            pageSpacing = 14.dp
        ) { page ->
            NumberCard(numbers[page], EduCardColors[page % EduCardColors.size])
        }
        PagerDots(numbers.size, pagerState.currentPage, Modifier.padding(vertical = 8.dp))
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
            ArrowButton("▶", enabled = pagerState.currentPage < numbers.size - 1) {
                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun NumberCard(number: Int, color: Color) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .shadow(6.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(color)
            .padding(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            number.toString(),
            fontFamily = DisplayFamily,
            fontSize = 116.sp,
            lineHeight = 120.sp,
            color = Ink
        )
        Text(ChineseNumerals[number], fontFamily = DisplayFamily, fontSize = 38.sp, color = InkSoft)
        Spacer(Modifier.height(14.dp))
        TenFrame(number)
        Spacer(Modifier.height(14.dp))
        if (number == 0) {
            Text("一个也没有", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
        } else {
            Text(
                "🍎".repeat(number),
                fontSize = 22.sp,
                color = InkSoft,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TenFrame(count: Int) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(2) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(5) { col ->
                    val index = row * 5 + col
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.6f))
                            .border(1.dp, InkSoft.copy(alpha = 0.25f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index < count) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Orange)
                            )
                        }
                    }
                }
            }
        }
    }
}
