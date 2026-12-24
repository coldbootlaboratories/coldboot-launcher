package coldboot.launcher.data

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Offline Japanese pronunciation speaker backed by Android's built-in TextToSpeech engine.
 * Fails silently if the device lacks a Japanese TTS voice pack so it never crashes.
 */
class KanaPronouncer(context: Context) {
    @Volatile
    private var ready = false

    private val tts: TextToSpeech? = runCatching {
        TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ready = true
            }
        }
    }.getOrNull()

    fun speakJapanese(text: String) {
        if (!ready || text.isBlank()) return
        runCatching {
            tts?.let { engine ->
                engine.language = Locale.JAPANESE
                engine.setSpeechRate(0.85f)
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "coldboot_kana_${System.nanoTime()}")
            }
        }
    }

    fun shutdown() {
        ready = false
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
    }
}
