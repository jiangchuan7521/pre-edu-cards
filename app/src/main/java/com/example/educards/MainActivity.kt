package com.example.educards

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.educards.ui.Cream
import com.example.educards.ui.EduTheme
import com.example.educards.ui.HomeScreen
import com.example.educards.ui.hanzi.HanziScreen
import com.example.educards.ui.journey.ExamScreen
import com.example.educards.ui.journey.JourneyScreen
import com.example.educards.ui.journey.LearnScreen
import com.example.educards.ui.journey.SummitScreen
import com.example.educards.ui.math.GameScreen
import com.example.educards.ui.math.MathMenuScreen
import com.example.educards.ui.math.NumberCardsScreen
import com.example.educards.ui.math.Op

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EduTheme {
                App()
            }
        }
    }
}

@Composable
private fun App() {
    var screen by rememberSaveable { mutableStateOf("home") }
    var summitIndex by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = screen != "home") {
        screen = when (screen) {
            "numbers", "add", "sub" -> "math"
            "browse", "learn", "exam", "summit" -> "journey"
            else -> "home"
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
        ) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    (fadeIn(tween(220)) + slideInHorizontally { it / 12 }) togetherWith
                        (fadeOut(tween(150)) + slideOutHorizontally { -it / 12 })
                },
                label = "nav"
            ) { current ->
                when (current) {
                    "journey" -> JourneyScreen(
                        onBack = { screen = "home" },
                        onLearn = { screen = "learn" },
                        onBrowse = { screen = "browse" }
                    )
                    "browse" -> HanziScreen(onBack = { screen = "journey" })
                    "learn" -> LearnScreen(
                        onBack = { screen = "journey" },
                        onExam = { screen = "exam" }
                    )
                    "exam" -> ExamScreen(
                        onBack = { screen = "journey" },
                        onDone = { screen = "journey" },
                        onSummit = { index ->
                            summitIndex = index
                            screen = "summit"
                        }
                    )
                    "summit" -> SummitScreen(
                        mountainIndex = summitIndex,
                        onDone = { screen = "journey" }
                    )
                    "math" -> MathMenuScreen(
                        onBack = { screen = "home" },
                        onNumbers = { screen = "numbers" },
                        onAdd = { screen = "add" },
                        onSub = { screen = "sub" }
                    )
                    "numbers" -> NumberCardsScreen(onBack = { screen = "math" })
                    "add" -> GameScreen(op = Op.ADD, onBack = { screen = "math" })
                    "sub" -> GameScreen(op = Op.SUB, onBack = { screen = "math" })
                    else -> HomeScreen(
                        onHanzi = { screen = "journey" },
                        onMath = { screen = "math" }
                    )
                }
            }
        }
    }
}