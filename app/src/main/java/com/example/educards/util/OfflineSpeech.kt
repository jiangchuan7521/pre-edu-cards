package com.example.educards.util

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import org.vosk.LibVosk
import org.vosk.LogLevel
import org.vosk.Model
import org.vosk.Recognizer
import org.vosk.android.StorageService

data class SpokenWord(val word: String, val confidence: Float)

class SpeechSession internal constructor(private val recognizer: Recognizer) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private val closed = java.util.concurrent.atomic.AtomicBoolean(false)
    @Volatile private var capturing = false
    private var worker: Thread? = null

    @Suppress("MissingPermission")
    fun start(onError: (String) -> Unit) {
        val minBuffer = AudioRecord.getMinBufferSize(
            OfflineSpeech.SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuffer <= 0) {
            onError("麦克风打不开，可以点拼音作答")
            close()
            return
        }
        val bufferSize = minBuffer * 2
        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                OfflineSpeech.SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )
        } catch (t: Throwable) {
            onError("麦克风打不开，可以点拼音作答")
            close()
            return
        }
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            onError("麦克风打不开，可以点拼音作答")
            close()
            return
        }
        capturing = true
        worker = Thread {
            try {
                recorder.startRecording()
                val buffer = ByteArray(bufferSize)
                while (capturing) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) recognizer.acceptWaveForm(buffer, read)
                }
            } catch (_: Throwable) {
            } finally {
                runCatching { recorder.stop() }
                recorder.release()
            }
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun finish(onResult: (List<SpokenWord>) -> Unit) {
        if (closed.get()) return
        capturing = false
        val captureThread = worker
        Thread {
            runCatching { captureThread?.join(1500) }
            val words = if (closed.get()) emptyList() else runCatching {
                OfflineSpeech.parseWords(recognizer.finalResult)
            }.getOrDefault(emptyList())
            close()
            mainHandler.post { onResult(words) }
        }.apply {
            isDaemon = true
            start()
        }
    }

    fun cancel() {
        if (closed.get()) return
        capturing = false
        val captureThread = worker
        Thread {
            runCatching { captureThread?.join(1500) }
            close()
        }.apply {
            isDaemon = true
            start()
        }
    }

    private fun close() {
        if (!closed.compareAndSet(false, true)) return
        runCatching { recognizer.close() }
    }
}

object OfflineSpeech {

    const val SAMPLE_RATE = 16000
    private const val ASSET_DIR = "model-cn"
    private const val TARGET_DIR = "vosk-model-cn"

    private val mainHandler = Handler(Looper.getMainLooper())
    private var model: Model? = null
    private var loading = false
    private var failed = false
    private val waiting = mutableListOf<(Boolean) -> Unit>()

    val isReady: Boolean get() = model != null
    val isLoading: Boolean get() = loading

    fun ensureLoaded(context: Context, onDone: (Boolean) -> Unit) {
        synchronized(this) {
            if (model != null) {
                onDone(true)
                return
            }
            if (failed) {
                onDone(false)
                return
            }
            if (loading) {
                waiting += onDone
                return
            }
            loading = true
            waiting += onDone
        }
        LibVosk.setLogLevel(LogLevel.WARNINGS)
        val appContext = context.applicationContext
        StorageService.unpack(
            appContext,
            ASSET_DIR,
            TARGET_DIR,
            { loaded ->
                val callbacks = synchronized(this) {
                    model = loaded
                    loading = false
                    failed = false
                    waiting.toList().also { waiting.clear() }
                }
                mainHandler.post { callbacks.forEach { it(true) } }
            },
            {
                val callbacks = synchronized(this) {
                    failed = true
                    loading = false
                    waiting.toList().also { waiting.clear() }
                }
                mainHandler.post { callbacks.forEach { it(false) } }
            }
        )
    }

    fun createSession(grammarJson: String): SpeechSession? {
        val current = model ?: return null
        return runCatching {
            val recognizer = Recognizer(current, SAMPLE_RATE.toFloat(), grammarJson)
            recognizer.setWords(true)
            SpeechSession(recognizer)
        }.getOrNull()
    }

    internal fun parseWords(json: String?): List<SpokenWord> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONObject(json).optJSONArray("result") ?: return emptyList()
            (0 until array.length()).mapNotNull { index ->
                val item = array.optJSONObject(index) ?: return@mapNotNull null
                val word = item.optString("word")
                if (word.isBlank()) null
                else SpokenWord(word, item.optDouble("conf", 0.0).toFloat())
            }
        }.getOrDefault(emptyList())
    }
}