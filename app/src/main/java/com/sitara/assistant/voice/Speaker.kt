package com.sitara.assistant.voice

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.UUID

class Speaker(private val context: Context) {

    private var tts: TextToSpeech? = null
    @Volatile var ready: Boolean = false
        private set

    init {
        tts = TextToSpeech(context) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) tts?.let(::configure)
        }
        // The callback can fire before the constructor returns; configure in
        // both places so the voice and listener are always applied once.
        if (ready) tts?.let(::configure)
    }

    private fun configure(engine: TextToSpeech) {
        runCatching { engine.language = Locale.getDefault() }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit
            override fun onDone(utteranceId: String?) = Unit
            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) = Unit
        })
    }

    fun speak(text: String, rate: Float = 1f, pitch: Float = 1f) {
        val clean = cleanForSpeech(text)
        if (clean.isBlank()) return
        val engine = tts ?: return
        engine.setSpeechRate(rate.coerceIn(0.5f, 2f))
        engine.setPitch(pitch.coerceIn(0.5f, 2f))
        engine.speak(clean.take(4_000), TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
    }

    fun stop() {
        runCatching { tts?.stop() }
    }

    fun voices(): List<Pair<String, String>> {
        val engine = tts ?: return emptyList()
        return runCatching {
            engine.voices
                ?.filter { !it.isNetworkConnectionRequired }
                ?.map { it.name to it.locale.displayName }
                ?.sortedBy { it.second }
                .orEmpty()
        }.getOrDefault(emptyList())
    }

    fun shutdown() {
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
        ready = false
    }

    private fun cleanForSpeech(text: String): String =
        text.replace(Regex("```[\\s\\S]*?```"), " code block ")
            .replace(Regex("[#*_>`~|]"), " ")
            .replace(Regex("\\[(.*?)]\\(.*?\\)"), "$1")
            .replace(Regex("\\s+"), " ")
            .trim()
}
