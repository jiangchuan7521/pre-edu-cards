package com.example.educards.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.educards.R

val Cream = Color(0xFFFFF7E8)
val Ink = Color(0xFF4A3426)
val InkSoft = Color(0xFF8A7360)
val Orange = Color(0xFFFF9F5A)
val OrangeDeep = Color(0xFFE97F3A)
val Teal = Color(0xFF4FB3A9)
val TealDeep = Color(0xFF2F8F86)
val Blue = Color(0xFF6C8EEF)
val CardWhite = Color(0xFFFFFDF8)
val CorrectGreen = Color(0xFF8ED1A2)
val WrongRed = Color(0xFFFFB3B3)

val DisplayFamily = FontFamily(Font(R.font.ma_shan_zheng))

val EduCardColors = listOf(
    Color(0xFFFFF1D6),
    Color(0xFFE6F6F1),
    Color(0xFFFDE7EA),
    Color(0xFFEAEAFD),
    Color(0xFFFFF6DA),
    Color(0xFFE8F3FF)
)

private val EduColorScheme = lightColorScheme(
    primary = Orange,
    onPrimary = Color.White,
    secondary = Teal,
    onSecondary = Color.White,
    tertiary = Blue,
    background = Cream,
    onBackground = Ink,
    surface = CardWhite,
    onSurface = Ink
)

@Composable
fun EduTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EduColorScheme,
        typography = Typography(),
        content = content
    )
}
