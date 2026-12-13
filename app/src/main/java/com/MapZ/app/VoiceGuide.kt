package com.MapZ.app

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import java.util.Locale

/** Wyjście głosowe nawigacji: szew pozwalający podstawić inną implementację (testy, urządzenie bez TTS). */
interface SpeechOut {
    fun speak(text: String)

    /** [urgent]=true: pilny komunikat (np. manewr, kamera) może przerwać zwykły; domyślnie jak zwykły. */
    fun speak(text: String, urgent: Boolean) = speak(text)

    /** Przerywa mówione zdanie i czyści kolejkę (np. po wyciszeniu głosu). */
    fun stopSpeaking() {}

    fun setPreferredVoice(name: String)
    fun voiceOptions(): List<Pair<String, String>>
}

/**
 * Komunikaty głosowe.
 * - wybiera najlepszy dostępny polski głos (najwyższa jakość, głosy online brzmią najnaturalniej),
 * - mówi kanałem "nawigacja": w Android Auto i przez Bluetooth słychać go jak w Mapach Google,
 * - na czas komunikatów ścisza muzykę zamiast jej przerywać; fokus trzyma do opróżnienia kolejki,
 * - kolejkuje komunikaty wg priorytetu ([SpeechQueue]), pomija przeterminowane i duplikaty,
 * - przed pierwszym komunikatem po przerwie wstawia krótką ciszę (Bluetooth nie ucina początku zdania).
 *
 * Dostęp do kolejki i fokusu jest serializowany blokadą [lock]: callbacki silnika mowy przychodzą
 * z wątku binder, a [speak] z głównego.
 *
 * @param speechRate tempo mowy (1,0 = normalne).
 */
class VoiceGuide(
    context: Context,
    private val speechRate: Float = 1.05f,
) : SpeechOut {

    private val appContext = context.applicationContext
    private val audio = appContext.getSystemService(AudioManager::class.java)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val lock = Any()
    private val queue = SpeechQueue()

    private var engine: TextToSpeech? = null
    private var engineGen = 0
    private var ready = false
    private var engineFailedAt = 0L
    private var preferred = ""

    private var focusHeld = false
    private var awaitingFocus = false

    /** Brak polskiego głosu w silniku: komunikaty są pomijane zamiast czytane angielskim głosem. */
    @Volatile
    var polishVoiceMissing = false
        private set

    /** Wywoływany (na głównym wątku) gdy okaże się, że brak polskiego głosu; do pokazania komunikatu użytkownikowi. */
    @Volatile
    var onPolishVoiceMissing: (() -> Unit)? = null

    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
        .setAudioAttributes(attributes)
        .setAcceptsDelayedFocusGain(true)
        .setOnAudioFocusChangeListener({ change -> onFocusChange(change) }, mainHandler)
        .build()

    private val idleRelease = Runnable {
        synchronized(lock) {
            if (queue.isIdle) releaseEngineLocked()
        }
    }

    init {
        synchronized(lock) { createEngineLocked() }
    }

    // ---------- silnik ----------

    private fun createEngineLocked() {
        val gen = ++engineGen
        ready = false
        engine = TextToSpeech(appContext) { status -> onEngineInit(gen, status) }
    }

    private fun onEngineInit(gen: Int, status: Int) = synchronized(lock) {
        if (gen != engineGen) return@synchronized
        val tts = engine ?: return@synchronized
        if (status != TextToSpeech.SUCCESS) {
            engineFailedAt = SystemClock.elapsedRealtime()
            runCatching { tts.shutdown() }
            engine = null
            return@synchronized
        }
        tts.setAudioAttributes(attributes)
        tts.setSpeechRate(speechRate)
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) = utteranceEnded(utteranceId, reinit = false)
            override fun onStop(utteranceId: String?, interrupted: Boolean) =
                utteranceEnded(utteranceId, reinit = false)

            override fun onError(utteranceId: String?, errorCode: Int) =
                utteranceEnded(utteranceId, reinit = errorCode == TextToSpeech.ERROR_SERVICE)

            @Deprecated("Wymagane przez starsze Androidy")
            override fun onError(utteranceId: String?) = utteranceEnded(utteranceId, reinit = false)
        })
        ready = true
        applyVoiceLocked()
        startNextLocked(flush = false)
    }

    /** Odtwarza silnik po awarii albo po zwolnieniu z bezczynności; false, gdy trzeba chwilę poczekać. */
    private fun ensureEngineLocked(): Boolean {
        if (engine != null) return ready
        val now = SystemClock.elapsedRealtime()
        if (engineFailedAt != 0L && now - engineFailedAt < ENGINE_RETRY_MS) return false
        createEngineLocked()
        return false
    }

    private fun reinitEngineLocked() {
        val old = engine
        engine = null
        ready = false
        engineGen++
        runCatching { old?.stop() }
        runCatching { old?.shutdown() }
        engineFailedAt = 0L
        createEngineLocked()
    }

    private fun releaseEngineLocked() {
        val old = engine ?: return
        engine = null
        ready = false
        engineGen++
        runCatching { old.stop() }
        runCatching { old.shutdown() }
        releaseFocusLocked()
    }

    // ---------- głosy ----------

    /** Polskie głosy zainstalowane w telefonie, od najlepszego. */
    fun polishVoices(): List<Voice> = try {
        synchronized(lock) { engine }?.voices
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

    override fun setPreferredVoice(name: String) = synchronized(lock) {
        preferred = name
        if (ready) applyVoiceLocked()
    }

    private fun score(v: Voice): Int =
        v.quality + (if (v.isNetworkConnectionRequired) 50 else 0) - v.latency / 10

    private fun applyVoiceLocked() {
        val tts = engine ?: return
        val voices = polishVoices()
        val chosen = voices.firstOrNull { it.name == preferred } ?: voices.firstOrNull()
        var missing = false
        if (chosen != null) {
            tts.voice = chosen
        } else {
            val result = tts.setLanguage(Locale.forLanguageTag("pl-PL"))
            // Bez polskiego głosu nie czytamy polskiego tekstu angielskim: lepiej milczeć i dać znać.
            missing = result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED
        }
        val was = polishVoiceMissing
        polishVoiceMissing = missing
        if (missing && !was) mainHandler.post { onPolishVoiceMissing?.invoke() }
    }

    // ---------- mówienie ----------

    override fun speak(text: String) = speak(text, urgent = false)

    override fun speak(text: String, urgent: Boolean) = synchronized(lock) {
        val now = SystemClock.elapsedRealtime()
        mainHandler.removeCallbacks(idleRelease)
        when (queue.offer(text, urgent, now)) {
            SpeechQueue.Offer.DROPPED -> {}
            SpeechQueue.Offer.INTERRUPT -> startNextLocked(flush = true)
            SpeechQueue.Offer.QUEUED -> if (queue.current == null) startNextLocked(flush = false)
        }
        scheduleIdleReleaseIfIdleLocked()
    }

    override fun stopSpeaking() = synchronized(lock) {
        queue.clear(SystemClock.elapsedRealtime())
        awaitingFocus = false
        runCatching { engine?.stop() }
        releaseFocusLocked()
        scheduleIdleReleaseIfIdleLocked()
    }

    /** Wypowiada następny świeży komunikat; przy pustej kolejce zwalnia fokus. */
    private fun startNextLocked(flush: Boolean) {
        val now = SystemClock.elapsedRealtime()
        if (queue.current != null && !flush) return
        if (!queue.hasFresh(now)) {
            if (queue.current == null) releaseFocusLocked()
            return
        }
        if (!ensureEngineLocked()) return // onEngineInit wznowi
        val tts = engine ?: return
        if (polishVoiceMissing) {
            queue.clear(now)
            releaseFocusLocked()
            return
        }
        if (!focusHeld) {
            when (requestFocusLocked()) {
                AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> focusHeld = true
                AudioManager.AUDIOFOCUS_REQUEST_DELAYED -> {
                    awaitingFocus = true // np. trwa rozmowa: wznowimy po AUDIOFOCUS_GAIN, o ile komunikat nie wygaśnie
                    return
                }
                // Odmowa (rozmowa telefoniczna): nie mów, komunikat byłby i tak nieaktualny.
                else -> {
                    queue.clear(now)
                    return
                }
            }
        }
        val item = queue.poll(now) ?: return
        var mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
        if (queue.needsLeadIn(now)) {
            tts.playSilentUtterance(LEAD_IN_MS, mode, "lead-${item.id}")
            mode = TextToSpeech.QUEUE_ADD
        }
        if (tts.speak(item.text, mode, null, item.id) != TextToSpeech.SUCCESS) {
            // Silnik odmówił (martwa usługa): odtwórz go, komunikat zostaje w kolejce na ponowną próbę.
            queue.requeueFront(item)
            reinitEngineLocked()
        }
    }

    private fun utteranceEnded(id: String?, reinit: Boolean) = synchronized(lock) {
        val finished = queue.finish(id, SystemClock.elapsedRealtime())
        if (reinit) reinitEngineLocked()
        if (finished && !reinit) startNextLocked(flush = false)
        scheduleIdleReleaseIfIdleLocked()
    }

    // ---------- fokus audio ----------

    private fun requestFocusLocked(): Int = try {
        audio.requestAudioFocus(focusRequest)
    } catch (e: Exception) {
        AudioManager.AUDIOFOCUS_REQUEST_FAILED
    }

    private fun releaseFocusLocked() {
        focusHeld = false
        awaitingFocus = false
        try {
            audio.abandonAudioFocusRequest(focusRequest)
        } catch (e: Exception) { logIgnored("VoiceGuide", e) }
    }

    private fun onFocusChange(change: Int) {
        when (change) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> stopSpeaking() // rozmowa, inna aplikacja: nie dogaduj po fakcie
            AudioManager.AUDIOFOCUS_GAIN -> synchronized(lock) {
                if (awaitingFocus) {
                    awaitingFocus = false
                    focusHeld = true
                    startNextLocked(flush = false)
                }
            }
        }
    }

    private fun scheduleIdleReleaseIfIdleLocked() {
        if (queue.isIdle) {
            mainHandler.removeCallbacks(idleRelease)
            mainHandler.postDelayed(idleRelease, IDLE_RELEASE_MS)
        }
    }

    /** Zwalnia silnik mowy i fokus; kolejny [speak] odtworzy silnik. */
    fun release() = synchronized(lock) {
        mainHandler.removeCallbacks(idleRelease)
        queue.clear(SystemClock.elapsedRealtime())
        releaseEngineLocked()
        releaseFocusLocked()
    }

    fun shutdown() = release()

    private companion object {
        const val LEAD_IN_MS = 400L
        const val IDLE_RELEASE_MS = 5 * 60_000L
        const val ENGINE_RETRY_MS = 10_000L
    }
}
