package com.motonav.app

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/** Mówi wskazówki nawigacji na głos, po polsku (jeśli telefon ma polski głos). */
class VoiceGuide(context: Context) : TextToSpeech.OnInitListener {

    private val tts = TextToSpeech(context.applicationContext, this)
    private var ready = false

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) return
        val result = tts.setLanguage(Locale.forLanguageTag("pl-PL"))
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Brak polskiego głosu: mówimy domyślnym językiem telefonu
            tts.setLanguage(Locale.getDefault())
        }
        ready = true
    }

    fun speak(text: String) {
        if (!ready || text.isBlank()) return
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "moto-${System.nanoTime()}")
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}