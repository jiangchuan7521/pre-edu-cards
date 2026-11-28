package com.example.educards.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class CheerCharacter(val name: String, val emoji: String, val pitch: Float)

val CheerCharacters: List<CheerCharacter> = listOf(
    CheerCharacter("小猪佩奇", "🐷", 1.45f),
    CheerCharacter("超级飞侠乐迪", "✈️", 1.2f),
    CheerCharacter("汪汪队", "🐶", 1.5f),
    CheerCharacter("熊大", "🐻", 0.8f),
    CheerCharacter("熊二", "🐻‍❄️", 0.7f)
)

private data class Burst(val x: Float, val y: Float, val color: Color, val delayMs: Long)

private const val BURST_PERIOD = 2300L
private const val BURST_LIFE = 1100L

@Composable
private fun rememberFrameMillis(): State<Long> = produceState(0L) {
    val start = withFrameNanos { it }
    while (true) {
        withFrameNanos { now -> value = (now - start) / 1_000_000 }
    }
}

/** 循环绽放的烟花，铺满父容器，不拦截点击。 */
@Composable
fun Fireworks(modifier: Modifier = Modifier) {
    val palette = listOf(
        Color(0xFFFFD54F),
        Color(0xFFF06292),
        Color(0xFF6C8EEF),
        Color(0xFF4DB6AC),
        Color(0xFFFF8A65),
        Color(0xFFBA68C8)
    )
    val bursts = remember {
        val random = Random(7)
        List(9) { i ->
            Burst(
                x = 0.12f + random.nextFloat() * 0.76f,
                y = 0.10f + random.nextFloat() * 0.42f,
                color = palette[i % palette.size],
                delayMs = i * 260L
            )
        }
    }
    val time by rememberFrameMillis()
    Canvas(modifier) {
        if (time <= 0L) return@Canvas
        val unit = size.minDimension
        bursts.forEach { burst ->
            val age = (time - burst.delayMs).mod(BURST_PERIOD)
            if (age > BURST_LIFE) return@forEach
            val progress = age / BURST_LIFE.toFloat()
            val alpha = (1f - progress).coerceIn(0f, 1f)
            val center = Offset(burst.x * size.width, burst.y * size.height)
            repeat(20) { k ->
                val angle = k * (2 * PI / 20) + burst.delayMs / 320.0
                val dist = unit * 0.19f * progress
                drawCircle(
                    color = burst.color.copy(alpha = alpha * 0.9f),
                    radius = 3.2.dp.toPx() * (0.45f + 0.55f * alpha),
                    center = Offset(
                        center.x + cos(angle).toFloat() * dist,
                        center.y + sin(angle).toFloat() * dist + unit * 0.06f * progress * progress
                    )
                )
            }
            drawCircle(Color.White.copy(alpha = alpha * 0.8f), 2.dp.toPx(), center)
        }
    }
}

/** 飘落的彩色小圆片，用于登顶庆祝。 */
@Composable
fun Confetti(modifier: Modifier = Modifier) {
    val colors = listOf(
        Color(0xFFFFD54F),
        Color(0xFFF06292),
        Color(0xFF6C8EEF),
        Color(0xFF4DB6AC),
        Color(0xFFFF8A65)
    )
    val time by rememberFrameMillis()
    Canvas(modifier) {
        if (time <= 0L) return@Canvas
        val seconds = time / 1000f
        repeat(64) { i ->
            val speed = 0.06f + (i % 8) * 0.014f
            val phase = (seconds * speed + i * 0.137f).mod(1f)
            val x = ((i * 53) % 100) / 100f * size.width +
                sin(seconds * 1.3f + i).toFloat() * 14.dp.toPx()
            val y = phase * (size.height + 40.dp.toPx()) - 20.dp.toPx()
            drawCircle(
                color = colors[i % colors.size].copy(alpha = 0.85f),
                radius = 3.5.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}

/** 会摇摆跳舞的 emoji（山顶的小动物、满分喝彩的角色）。 */
@Composable
fun DancingEmoji(
    emoji: String,
    fontSize: TextUnit = 96.sp,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "dance")
    val rotation by transition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(tween(430), RepeatMode.Reverse),
        label = "danceRotation"
    )
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(tween(620), RepeatMode.Reverse),
        label = "danceScale"
    )
    Text(
        text = emoji,
        fontSize = fontSize,
        modifier = modifier.graphicsLayer {
            rotationZ = rotation
            scaleX = scale
            scaleY = scale
        }
    )
}