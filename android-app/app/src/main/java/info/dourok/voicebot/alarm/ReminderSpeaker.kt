package info.dourok.voicebot.alarm

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import info.dourok.voicebot.domain.voice.AppLog
import java.util.Locale

/**
 * Speaks a reminder's label repeatedly while the alarm rings.
 *
 * The R1 ROM may not ship a Vietnamese TTS engine. If TTS is unavailable the alarm tone still
 * rings, so the reminder is never silent; when a Vietnamese voice exists, the label is spoken
 * every few seconds until AlarmRinger stops (top button, panel, or the reminder.stop tool).
 */
object ReminderSpeaker {
    private val main = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var ready = false
    private var label = ""
    private var repeat: Runnable? = null

    fun start(context: Context, text: String) {
        if (text.isBlank()) return
        stop()
        label = text.trim()
        val app = context.applicationContext
        main.post {
            tts = TextToSpeech(app) { status ->
                ready = status == TextToSpeech.SUCCESS
                if (ready) {
                    val result = tts?.setLanguage(Locale("vi", "VN"))
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        AppLog.w("Loa không có giọng đọc tiếng Việt; nhắc việc vẫn phát tiếng chuông")
                        ready = false
                    }
                }
                if (ready) speakLoop()
            }
        }
    }

    private fun speakLoop() {
        val runnable = object : Runnable {
            override fun run() {
                val engine = tts ?: return
                if (!ready || label.isEmpty()) return
                engine.speak(label, TextToSpeech.QUEUE_FLUSH, null, "luc-r1-reminder")
                main.postDelayed(this, REPEAT_MS)
            }
        }
        repeat = runnable
        main.post(runnable)
    }

    fun stop() {
        main.post {
            repeat?.let { main.removeCallbacks(it) }
            repeat = null
            label = ""
            ready = false
            try { tts?.stop() } catch (_: Exception) { }
            try { tts?.shutdown() } catch (_: Exception) { }
            tts = null
        }
    }

    private const val REPEAT_MS = 8_000L
}
