package com.example.educards.util

import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

private const val TAG = "EduSpeaker"

class Speaker(private val tts: TextToSpeech?) {
    fun speak(text: String, pitch: Float = 1f, rate: Float = 1f) {
        speakIn(Locale.SIMPLIFIED_CHINESE, text, pitch, rate)
    }

    /** 英语单词与例句朗读。 */
    fun speakEnglish(text: String, rate: Float = 0.9f) {
        speakIn(Locale.US, text, 1f, rate)
    }

    private fun speakIn(locale: Locale, text: String, pitch: Float, rate: Float) {
        val engine = tts ?: run {
            Log.w(TAG, "speak skipped: TTS is null")
            return
        }
        runCatching {
            var target = locale
            val available = engine.isLanguageAvailable(target)
            Log.d(TAG, "locale=$target available=$available")
            if (available < TextToSpeech.LANG_AVAILABLE && target != Locale.ENGLISH) {
                val fallback = engine.isLanguageAvailable(Locale.ENGLISH)
                Log.d(TAG, "fallback=${Locale.ENGLISH} available=$fallback")
                if (fallback >= TextToSpeech.LANG_AVAILABLE) target = Locale.ENGLISH
            }
            val languageResult = engine.setLanguage(target)
            engine.setPitch(pitch)
            engine.setSpeechRate(rate)
            val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, text)
            Log.d(TAG, "speak text=$text setLanguage=$languageResult result=$result")
        }.onFailure { Log.e(TAG, "speak failed", it) }
    }
}

@Composable
fun rememberSpeaker(): Speaker {
    val context = LocalContext.current.applicationContext
    var engine by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(Unit) {
        var created: TextToSpeech? = null
        created = TextToSpeech(context) { status ->
            Log.d(
                TAG,
                "init status=$status engine=${created?.defaultEngine} " +
                    "us=${created?.isLanguageAvailable(Locale.US)} " +
                    "zh=${created?.isLanguageAvailable(Locale.SIMPLIFIED_CHINESE)}"
            )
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
