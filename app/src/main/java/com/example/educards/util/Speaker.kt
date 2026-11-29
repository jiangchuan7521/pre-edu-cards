package com.example.educards.util

import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

class Speaker(private val tts: TextToSpeech?) {
    fun speak(text: String, pitch: Float = 1f, rate: Float = 1f) {
        speakIn(Locale.SIMPLIFIED_CHINESE, text, pitch, rate)
    }

    /** 英语单词与例句朗读。 */
    fun speakEnglish(text: String, rate: Float = 0.9f) {
        speakIn(Locale.US, text, 1f, rate)
    }

    private fun speakIn(locale: Locale, text: String, pitch: Float, rate: Float) {
        val engine = tts ?: return
        runCatching {
            engine.language = locale
            engine.setPitch(pitch)
            engine.setSpeechRate(rate)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, text)
        }
    }
}

@Composable
fun rememberSpeaker(): Speaker {
    val context = LocalContext.current.applicationContext
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        val created = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.SIMPLIFIED_CHINESE
            }
        }
        engine = created
        onDispose {
            created.stop()
            created.shutdown()
        }
    }
    return remember(engine) { Speaker(engine) }
}
