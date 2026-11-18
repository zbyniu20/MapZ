package com.MapZ.app

/**
 * Progi i współczynniki nawigacji w jednym miejscu (wcześniej rozsiane po plikach).
 * Stałe radarów są obok logiki: [CameraGeometry] (odległość od trasy, oś kierunku) i [CameraPlacement] (okno widoczności).
 */
object NavTuning {
    // --- Ostrzeżenia o zagrożeniach i radarach (NavSession.checkHazards) ---

    /** Baner ostrzeżenia pojawia się z tej odległości, ale nie później niż [HAZARD_SHOW_SEC] sekund przed zagrożeniem. */
    const val HAZARD_SHOW_MIN_M = 1200.0
    const val HAZARD_SHOW_SEC = 30.0

    /** Komunikat głosowy: ta odległość albo [HAZARD_SAY_SEC] sekund przed zagrożeniem (co większe). */
    const val HAZARD_SAY_MIN_M = 900.0
    const val HAZARD_SAY_SEC = 20.0

    // --- Pasy ruchu ---

    /** Pasy ruchu pokazujemy, gdy do manewru zostało mniej niż tyle metrów. */
    const val LANES_SHOW_M = 500.0

    /** Zbliżenie na skrzyżowanie z pasami: zaczyna się z tej odległości, w pełni jest od [LANE_ZOOM_FULL_M]. */
    const val LANE_ZOOM_START_M = 300.0
    const val LANE_ZOOM_FULL_M = 150.0

    /** Docelowy zoom przy skrzyżowaniu z pasami (widać układ pasów). */
    const val LANE_ZOOM_TARGET = 18.9

    // --- Android Auto ---

    /** Auto widzi mapę z większej odległości niż telefon: przesunięcie zoomu względem telefonu. */
    const val CAR_ZOOM_OFFSET = -1.6
}
