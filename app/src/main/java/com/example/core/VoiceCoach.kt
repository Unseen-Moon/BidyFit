package com.example.core

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import java.util.Locale

/**
 * Zero-permission on-device Voice Coach built on Android TextToSpeech.
 * Speaks live exercise instructions, rest timers, form cues, AI Coach advice,
 * and key in-app confirmations when enabled.
 */
class VoiceCoach(
    context: Context,
    initialEnabled: Boolean = true,
) {
    @Volatile
    var enabled: Boolean = initialEnabled

    private var tts: TextToSpeech? = null
    private var isReady: Boolean = false
    private var pendingUtterance: String? = null

    init {
        val appContext = context.applicationContext
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val localeResult = engine.setLanguage(Locale.US)
                if (localeResult == TextToSpeech.LANG_MISSING_DATA || localeResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.language = Locale.getDefault()
                }
                engine.setSpeechRate(0.98f)
                engine.setPitch(0.97f)
                isReady = true
                pendingUtterance?.let { text ->
                    pendingUtterance = null
                    if (enabled) speakNow(text, flush = true)
                }
            }
        }
    }

    fun speak(text: String, flush: Boolean = true) {
        if (!enabled || text.isBlank()) return
        val cleaned = sanitizeForSpeech(text)
        if (!isReady) {
            pendingUtterance = cleaned
            return
        }
        speakNow(cleaned, flush)
    }

    /**
     * Reads text out loud even when passive voice announcements are muted — used when
     * the user explicitly taps a "Listen" / speaker button.
     */
    fun speakExplicit(text: String) {
        if (text.isBlank()) return
        val cleaned = sanitizeForSpeech(text)
        if (!isReady) {
            pendingUtterance = cleaned
            return
        }
        speakNow(cleaned, flush = true)
    }

    fun stop() {
        pendingUtterance = null
        tts?.stop()
    }

    fun shutdown() {
        pendingUtterance = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }

    private fun speakNow(text: String, flush: Boolean) {
        val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        tts?.speak(text, mode, null, "formcoach_${System.nanoTime()}")
    }

    private fun sanitizeForSpeech(raw: String): String =
        raw.replace("·", ", ")
            .replace("—", ", ")
            .replace("–", " to ")
            .replace("->", " to ")
            .replace(Regex("[*_`#]+"), "")
            .replace(Regex("\\s+"), " ")
            .trim()
}

val LocalVoiceCoach = compositionLocalOf<VoiceCoach?> { null }

@Composable
fun ProvideVoiceCoach(
    enabled: Boolean,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    var coach by remember(context) { mutableStateOf<VoiceCoach?>(null) }

    DisposableEffect(context) {
        val instance = VoiceCoach(context, initialEnabled = enabled)
        coach = instance
        onDispose {
            instance.shutdown()
            coach = null
        }
    }

    LaunchedEffect(coach, enabled) {
        coach?.let {
            it.enabled = enabled
            if (!enabled) it.stop()
        }
    }

    CompositionLocalProvider(LocalVoiceCoach provides coach, content = content)
}
