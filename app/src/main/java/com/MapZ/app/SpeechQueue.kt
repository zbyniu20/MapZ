package com.MapZ.app

/**
 * Kolejka komunikatów głosowych z priorytetami, bez zależności od Androida (testowalna).
 *
 * Zasady:
 * - zwykły komunikat czeka w kolejce za bieżącym (nie ucina go),
 * - pilny ([offer] z urgent=true) przerywa tylko bieżący komunikat o niższym priorytecie
 *   i wyrzuca z kolejki zwykłe, bo w chwili wypowiedzenia byłyby nieaktualne,
 * - komunikaty starsze niż [maxAgeMs] są pomijane ("Za 800 m", gdy jesteśmy już 300 m dalej),
 * - identyczny tekst w oknie [dedupMs] jest odrzucany, a pilny nigdy nie ucina identycznego pilnego.
 *
 * Klasa NIE jest wątkowo-bezpieczna: wywołujący (VoiceGuide) synchronizuje dostęp.
 */
class SpeechQueue(
    private val maxAgeMs: Long = 3_500L,
    private val dedupMs: Long = 4_000L,
    private val maxPending: Int = 3,
    private val leadInGapMs: Long = 5_000L,
) {
    class Item(val id: String, val text: String, val urgent: Boolean, val at: Long)

    enum class Offer {
        /** Odrzucony (pusty, duplikat). */
        DROPPED,

        /** Dodany do kolejki; mówić po zakończeniu bieżącego. */
        QUEUED,

        /** Pilny: bieżący (zwykły) komunikat został porzucony, trzeba natychmiast mówić dalej (flush). */
        INTERRUPT,
    }

    private val pending = ArrayList<Item>()
    private var counter = 0L
    private var lastText: String? = null
    private var lastAt = 0L
    private var lastEnd: Long? = null

    /** Komunikat aktualnie wypowiadany (od [poll] do [finish]). */
    var current: Item? = null
        private set

    val pendingCount: Int get() = pending.size
    val isIdle: Boolean get() = current == null && pending.isEmpty()

    fun offer(text: String, urgent: Boolean, now: Long): Offer {
        val t = text.trim()
        if (t.isEmpty()) return Offer.DROPPED
        val cur = current
        // Ten sam tekst co bieżący albo oczekujący: nie powtarzaj i nie ucinaj.
        if (cur != null && cur.text == t) return Offer.DROPPED
        if (pending.any { it.text == t }) return Offer.DROPPED
        if (t == lastText && now - lastAt < dedupMs) return Offer.DROPPED
        lastText = t
        lastAt = now

        val item = Item("moto-${++counter}", t, urgent, now)
        if (urgent) {
            val interrupt = cur != null && !cur.urgent
            if (interrupt) {
                current = null
                lastEnd = now
            }
            // Zwykłe oczekujące są nieaktualne wobec pilnego.
            pending.removeAll { !it.urgent }
            pending.add(pending.count { it.urgent }, item)
            while (pending.size > maxPending) pending.removeAt(0)
            return if (interrupt) Offer.INTERRUPT else Offer.QUEUED
        }
        pending.add(item)
        // Przepełnienie: wyrzuć najstarszy zwykły (pilne zostają).
        while (pending.size > maxPending) {
            val idx = pending.indexOfFirst { !it.urgent }
            pending.removeAt(if (idx >= 0) idx else 0)
        }
        return Offer.QUEUED
    }

    /** Usuwa przeterminowane i mówi, czy jest coś do wypowiedzenia. */
    fun hasFresh(now: Long): Boolean {
        pending.removeAll { now - it.at > if (it.urgent) maxAgeMs * 2 else maxAgeMs }
        return pending.isNotEmpty()
    }

    /** Pobiera następny świeży komunikat i czyni go bieżącym; null gdy brak. */
    fun poll(now: Long): Item? {
        if (!hasFresh(now)) return null
        val item = pending.removeAt(0)
        current = item
        return item
    }

    /** Oddaje komunikat na początek (np. po błędzie silnika), pomijając deduplikację. */
    fun requeueFront(item: Item) {
        if (current?.id == item.id) current = null
        pending.add(0, item)
    }

    /** Koniec wypowiedzi [id]; true, gdy dotyczyła bieżącego (inne identyfikatory są ignorowane). */
    fun finish(id: String?, now: Long): Boolean {
        val cur = current ?: return false
        if (cur.id != id) return false
        current = null
        lastEnd = now
        return true
    }

    /** Czyści wszystko (utrata fokusu, ręczne wyciszenie). */
    fun clear(now: Long) {
        if (current != null) lastEnd = now
        current = null
        pending.clear()
    }

    /**
     * Czy przed komunikatem wstawić chwilę ciszy: po dłuższej przerwie głośnik/słuchawka Bluetooth (A2DP)
     * dopiero się budzi i ucina początek zdania.
     */
    fun needsLeadIn(now: Long): Boolean {
        val end = lastEnd ?: return true
        return now - end > leadInGapMs
    }
}
