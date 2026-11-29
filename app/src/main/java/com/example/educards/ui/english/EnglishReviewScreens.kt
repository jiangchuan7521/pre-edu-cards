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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.KidsTopBar
import com.example.educards.ui.Orange
import com.example.educards.util.rememberSpeaker

@Composable
fun EnglishWrongBoardScreen(onBack: () -> Unit, onDaily: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val store = remember { EnglishStore(context) }
    val speaker = rememberSpeaker()
    val top = remember { store.topWrong(20) }
    val favorites = remember { store.favoriteCounts() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = "错题榜单",
            subtitle = "答错自动收藏 · 每天打榜降回 1 次",
            onBack = onBack
        )
        if (top.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🌟", fontSize = 56.sp)
                Text(
                    "还没有错题，真棒！",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkSoft
                )
                Text(
                    "考完试答错的单词会出现在这里",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft.copy(alpha = 0.75f)
                )
            }
        } else {
            Text(
                "按错误次数排名，最多显示前 20 个",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(top) { index, entry ->
                    val (word, wrong) = entry
                    val medal = when (index) {
                        0 -> "🥇"
                        1 -> "🥈"
                        2 -> "🥉"
                        else -> "${index + 1}"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .clickable { speaker.speakEnglish(word.word) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            medal,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Orange,
                            modifier = Modifier.width(34.dp)
                        )
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    word.word,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Ink
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(word.phonetic, fontSize = 12.sp, color = InkSoft)
                            }
                            Text(word.meaning, style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                "错 $wrong 次",
                                fontSize = 12.sp,
                                color = Color(0xFFD46A6A)
                            )
                            Text(
                                "⭐ ${favorites[word.word] ?: 0}",
                                fontSize = 13.sp,
                                color = InkSoft
                            )
                        }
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
            BigButton("去每日打榜", Orange) { onDaily() }
        }
    }
}

@Composable
fun EnglishFavoritesScreen(onBack: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val store = remember { EnglishStore(context) }
    val speaker = rememberSpeaker()
    val favorites = remember { store.favoriteWords() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        KidsTopBar(
            title = "我的收藏",
            subtitle = "答错或手动收藏都会累计次数",
            onBack = onBack
        )
        if (favorites.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("⭐", fontSize = 56.sp)
                Text(
                    "还没有收藏的单词",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkSoft
                )
                Text(
                    "学习卡片上点「收藏」，或答错题就会自动收藏",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(favorites) { entry ->
                    val (word, count) = entry
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White)
                            .clickable { speaker.speakEnglish(word.word) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.width(42.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("⭐", fontSize = 22.sp)
                        }
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    word.word,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Ink
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(word.phonetic, fontSize = 12.sp, color = InkSoft)
                            }
                            Text(word.meaning, style = MaterialTheme.typography.bodySmall, color = InkSoft)
                        }
                        Text(
                            "收藏 $count 次",
                            fontSize = 13.sp,
                            color = Orange
                        )
                    }
                }
            }
        }
    }
}
