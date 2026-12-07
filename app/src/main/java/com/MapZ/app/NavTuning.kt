package com.MapZ.app

/**
 * Progi i współczynniki nawigacji w jednym miejscu (wcześniej rozsiane po plikach).
 * Stałe radarów są obok logiki: [CameraGeometry] (odległość od trasy, oś kierunku) i [CameraPlacement] (okno widoczności).
 */
object NavTuning {
    // --- Koniec trasy ---

    /** Poniżej tylu metrów do celu zaczynamy odliczać, czy nawigację zakończyć (GPS często staje 30-50 m przed celem). */
    const val ARRIVE_NEAR_M = 50.0
    /** Tyle trwa postój (prędkość poniżej [ARRIVE_STOPPED_KMH]) w pobliżu celu, zanim kończymy nawigację. */
    const val ARRIVE_STOPPED_HOLD_MS = 6_000L
    /** Najdłużej tyle wisimy w pobliżu celu (nawet w ruchu), potem kończymy: nie pokazujemy w nieskończoność „40 m do celu”. */
    const val ARRIVE_NEAR_MAX_MS = 25_000L
    const val ARRIVE_STOPPED_KMH = 5

    /** Czy należy uznać cel za osiągnięty, mimo że silnik trasy jeszcze go nie zgłosił ([nearSinceMs] = od kiedy jesteśmy w pobliżu, 0 = nie jesteśmy). */
    fun finishedNearDestination(remainingM: Double, nearSinceMs: Long, nowMs: Long, speedKmh: Int?): Boolean {
        if (remainingM >= ARRIVE_NEAR_M || nearSinceMs <= 0L) return false
        val held = nowMs - nearSinceMs
        return held >= ARRIVE_NEAR_MAX_MS || (held >= ARRIVE_STOPPED_HOLD_MS && (speedKmh ?: 0) <= ARRIVE_STOPPED_KMH)
    }

    // --- Ostrzeżenia o zagrożeniach i radarach (NavSession.checkHazards) ---

    /** Baner ostrzeżenia pojawia się z tej odległości, ale nie później niż [HAZARD_SHOW_SEC] sekund przed zagrożeniem. */
    const val HAZARD_SHOW_MIN_M = 1200.0
    const val HAZARD_SHOW_SEC = 30.0

    /** Komunikat głosowy: ta odległość albo [HAZARD_SAY_SEC] sekund przed zagrożeniem (co większe). */
    const val HAZARD_SAY_MIN_M = 900.0
    const val HAZARD_SAY_SEC = 20.0

    // --- Pasy ruchu ---

    /** Pasy ruchu pokazujemy, gdy do manewru zostało mniej niż tyle metrów. */
    const val LANES_SHOW_M = 900.0

    /** Zbliżenie na skrzyżowanie z pasami: zaczyna się z tej odległości, w pełni jest od [LANE_ZOOM_FULL_M]. */
    const val LANE_ZOOM_START_M = 300.0
    const val LANE_ZOOM_FULL_M = 150.0

    /** Docelowy zoom przy skrzyżowaniu z pasami (widać układ pasów). */
    const val LANE_ZOOM_TARGET = 18.9

    // --- Android Auto ---

    /** Auto widzi mapę z większej odległości niż telefon: przesunięcie zoomu względem telefonu. */
    const val CAR_ZOOM_OFFSET = -1.6

    /** Telefon w nawigacji pokazuje mapę dalej niż dotąd, bliżej widoku auta (ta sama skala co w aucie, więc ta sama szerokość widocznej drogi). */
    const val PHONE_ZOOM_OFFSET = -1.6

    /** Jak długo wisi propozycja szybszej trasy, zanim sama zniknie (bez odpowiedzi = odrzucona). */
    const val ALT_OFFER_CAR_MS = 15_000L
    const val ALT_OFFER_PHONE_MS = 30_000L
}
