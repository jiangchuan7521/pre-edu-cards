package com.example.educards.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.educards.data.Account
import com.example.educards.data.DefaultAccounts

private val AccountColors = listOf(Teal, Orange, Blue)

@Composable
fun AccountScreen(
    current: Account?,
    onPick: (Account) -> Unit,
    onBack: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        if (current != null && onBack != null) {
            KidsTopBar(
                title = "切换账号",
                subtitle = "当前：${current.name}",
                onBack = onBack
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("🐣", fontSize = 64.sp)
            Text(
                "谁在学呀？",
                fontFamily = DisplayFamily,
                fontSize = 44.sp,
                color = Ink
            )
            Text(
                "点一下名字直接进入，不需要密码",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft
            )
            Spacer(Modifier.size(26.dp))
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                DefaultAccounts.forEach { account ->
                    val color = AccountColors[account.colorIndex % AccountColors.size]
                    val selected = current?.id == account.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(if (selected) 8.dp else 4.dp, RoundedCornerShape(26.dp))
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color.White)
                            .then(
                                if (selected) Modifier.border(3.dp, color, RoundedCornerShape(26.dp))
                                else Modifier
                            )
                            .clickable { onPick(account) }
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(color.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(account.avatar, fontSize = 34.sp)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    account.name,
                                    fontFamily = DisplayFamily,
                                    fontSize = 32.sp,
                                    color = Ink
                                )
                                if (selected) {
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "当前",
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(color)
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                "进去学习",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSoft
                            )
                        }
                        Text("›", fontSize = 30.sp, color = color)
                    }
                }
            }
            Spacer(Modifier.size(22.dp))
            Text(
                "三个账号的学习进度分开保存",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft
            )
        }
    }
}
