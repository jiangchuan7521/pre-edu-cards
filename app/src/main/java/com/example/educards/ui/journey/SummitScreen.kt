package com.example.educards.ui.journey

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.ui.BigButton
import com.example.educards.ui.Confetti
import com.example.educards.ui.Cream
import com.example.educards.ui.DancingEmoji
import com.example.educards.ui.DisplayFamily
import com.example.educards.ui.Ink
import com.example.educards.ui.InkSoft
import com.example.educards.ui.Orange
import com.example.educards.ui.TealDeep
import com.example.educards.util.rememberSpeaker

@Composable
fun SummitScreen(mountainIndex: Int, onDone: () -> Unit) {
    val mountain = Mountains[mountainIndex.coerceIn(Mountains.indices)]
    val speaker = rememberSpeaker()

    LaunchedEffect(Unit) {
        speaker.speak(
            "${mountain.animalName}说：你真厉害，恭喜你小朋友！",
            pitch = 1.35f,
            rate = 0.95f
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        Confetti(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "登上${mountain.name}啦！",
                fontFamily = DisplayFamily,
                fontSize = 40.sp,
                color = Ink
            )
            Spacer(Modifier.height(10.dp))
            DancingEmoji(mountain.animal, fontSize = 120.sp)
            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.9f))
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "“你真厉害，恭喜你小朋友！”",
                    fontSize = 22.sp,
                    color = TealDeep,
                    textAlign = TextAlign.Center
                )
                Text(
                    "—— ${mountain.animalName}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSoft
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "第 ${mountainIndex + 1} 座山完成，下一个小伙伴在山里等你",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(34.dp))
            BigButton("继续出发", Orange) { onDone() }
        }
    }
}