package com.MapZ.app

/**
 * Korekta czasu dojazdu o rzeczywiste tempo jazdy, jak w Mapach Google.
 *
 * Godzina przyjazdu to „teraz + czas do celu”, więc postój na światłach przesuwa ją już sam przez upływ zegara
 * (czas do celu liczony z odległości stoi w miejscu, a zegar idzie). Tu poprawiamy tylko PRZYSZŁĄ część trasy:
 * jeśli jedziesz wolniej niż plan, pozostały czas jest proporcjonalnie dłuższy, jeśli szybciej, krótszy.
 * Tempo to stosunek rzeczywistego czasu do planowanego od startu, wygładzony stałą [PRIOR_MS], żeby jedno
 * czerwone światło nie zmieniało go gwałtownie, i ograniczony do [MIN_PACE]..[MAX_PACE].
 * Czysta logika bez Androida, testowana w EtaTrackerTest.
 */
class EtaTracker {
    private var startMs = -1L
    private var startPlannedMs = 0L
    private var basePace = 1.0
    private var lastPace = 1.0
    private var lastNowMs = 0L
    private var lastPlannedMs = 0L
    private var idleSinceMs = 0L
    private var excludedMs = 0L

    /** O ile zmieniono czas względem planu trasy (ms, dodatni = dłużej). */
    var adjustmentMs = 0L
        private set

    /** Nowa nawigacja: zaczynamy od planu. */
    fun reset() {
        startMs = -1L
        basePace = 1.0
        lastPace = 1.0
        adjustmentMs = 0L
    }

    /** Nowa trasa w trakcie jazdy: serwer podaje świeży czas, ale dotychczasowe tempo zostaje, aż nazbiera się nowych danych. */
    fun onRouteChanged() {
        basePace = lastPace
        startMs = -1L
        adjustmentMs = 0L
    }

    /**
     * @param plannedRemainingMs czas do celu według trasy (bez korekty)
     * @return czas do celu po uwzględnieniu tempa jazdy
     */
    fun adjust(nowMs: Long, plannedRemainingMs: Long): Long {
        if (startMs < 0L) {
            startMs = nowMs
            startPlannedMs = plannedRemainingMs
            lastNowMs = nowMs
            lastPlannedMs = plannedRemainingMs
            idleSinceMs = nowMs
            excludedMs = 0L
        }
        // Postój dłuższy niż IDLE_MS (tankowanie, przerwa) nie jest „wolną jazdą”: nie liczy się do tempa
        if (plannedRemainingMs < lastPlannedMs - MOVED_MS) {
            idleSinceMs = nowMs
            lastPlannedMs = plannedRemainingMs
        } else if (nowMs - idleSinceMs > IDLE_MS) {
            excludedMs += (nowMs - lastNowMs).coerceAtLeast(0L)
        }
        lastNowMs = nowMs
        val elapsed = (nowMs - startMs - excludedMs).coerceAtLeast(0L)
        val plannedElapsed = (startPlannedMs - plannedRemainingMs).coerceAtLeast(0L)
        // Pierwsze minuty to za mało danych (start, pierwsze światła): zostaje poprzednie tempo
        val pace = if (plannedElapsed < MIN_SAMPLE_MS) basePace
        else ((elapsed + PRIOR_MS * basePace) / (plannedElapsed + PRIOR_MS)).coerceIn(MIN_PACE, MAX_PACE)
        lastPace = pace
        val adjusted = (plannedRemainingMs * pace).toLong()
        adjustmentMs = adjusted - plannedRemainingMs
        return adjusted
    }

    private companion object {
        const val MIN_SAMPLE_MS = 120_000L
        const val PRIOR_MS = 420_000L
        const val IDLE_MS = 60_000L      // dłużej bez postępu trasy niż światła: to przerwa, nie wolna jazda
        const val MOVED_MS = 3_000L      // tyle planowego czasu trasy musi ubyć, by uznać ruch
        const val MIN_PACE = 0.85
        const val MAX_PACE = 1.3
    }
}
