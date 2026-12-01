package com.MapZ.app

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

/** Wyjście głosowe nawigacji: szew pozwalający podstawić inną implementację (testy, urządzenie bez TTS). */
interface SpeechOut {
    fun speak(text: String)

    /** Jak [speak], ale z priorytetem: [urgent] (np. skręt za chwilę) przerywa to, co mówione; zwykłe komunikaty czekają w kolejce. */
    fun speak(text: String, urgent: Boolean) = speak(text)
    fun setPreferredVoice(name: String)
    fun voiceOptions(): List<Pair<String, String>>
}

/**
 * Komunikaty głosowe.
 * - wybiera najlepszy dostępny polski głos (najwyższa jakość, głosy online brzmią najnaturalniej),
 * - mówi kanałem "nawigacja": w Android Auto i przez Bluetooth słychać go jak w Mapach Google,
 * - na czas komunikatu ścisza muzykę zamiast jej przerywać.
 */
class VoiceGuide(context: Context) : TextToSpeech.OnInitListener, SpeechOut {

    private val appContext = context.applicationContext
    private val tts = TextToSpeech(appContext, this)
    private val audio = appContext.getSystemService(AudioManager::class.java)
    private var ready = false
    private var preferred = ""

    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(attributes)
        .build()

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        tts.setAudioAttributes(attributes)
        tts.setSpeechRate(1.05f)
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) = releaseFocus()

            @Deprecated("Wymagane przez starsze Androidy")
            override fun onError(utteranceId: String?) = releaseFocus()
        })
        ready = true
        applyVoice()
    }

    /** Polskie głosy zainstalowane w telefonie, od najlepszego. */
    fun polishVoices(): List<Voice> = try {
        tts.voices
            ?.filter { it.locale.language == "pl" && !it.features.contains("notInstalled") }
            ?.sortedByDescending { score(it) }
            ?: emptyList()
    } catch (e: Exception) {
        emptyList()
    }

    /** Nazwy do wyświetlenia w ustawieniach: (nazwa techniczna, opis). */
    override fun voiceOptions(): List<Pair<String, String>> =
        polishVoices().mapIndexed { i, v ->
            val kind = if (v.isNetworkConnectionRequired) "online, najlepsza jakość" else "offline"
            v.name to "Głos ${i + 1} ($kind)"
        }

    override fun setPreferredVoice(name: String) {
        preferred = name
        if (ready) applyVoice()
    }

    private fun score(v: Voice): Int =
        v.quality + (if (v.isNetworkConnectionRequired) 50 else 0) - v.latency / 10

    private fun applyVoice() {
        val voices = polishVoices()
        val chosen = voices.firstOrNull { it.name == preferred } ?: voices.firstOrNull()
        if (chosen != null) {
            tts.voice = chosen
        } else {
            val result = tts.setLanguage(Locale.forLanguageTag("pl-PL"))
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.getDefault())
            }
        }
    }

    override fun speak(text: String) {
        if (!ready || text.isBlank()) return
        try {
            audio.requestAudioFocus(focusRequest)
        } catch (e: Exception) { }
        // Gdy silnik mowy odmówi, żaden callback nie zwolni fokusu: muzyka zostałaby wyciszona
        if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "moto-${System.nanoTime()}") != TextToSpeech.SUCCESS) {
            releaseFocus()
        }
    }

    private fun releaseFocus() {
        try {
            audio.abandonAudioFocusRequest(focusRequest)
        } catch (e: Exception) { }
    }

    fun shutdown() {
        releaseFocus()
        tts.stop()
        tts.shutdown()
    }
}
