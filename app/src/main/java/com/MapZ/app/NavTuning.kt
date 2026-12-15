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
    const val ARRIVE_STOPPED_HOLD_MS = 3_000L
    /** Najdłużej tyle wisimy w pobliżu celu (nawet w ruchu), potem kończymy: nie pokazujemy w nieskończoność „40 m do celu”. */
    const val ARRIVE_NEAR_MAX_MS = 12_000L
    const val ARRIVE_STOPPED_KMH = 5
    /** Tyle po „Jesteś u celu” trwa ekran dojazdu, zanim nawigacja kończy się sama i pokazuje podsumowanie. */
    const val ARRIVE_SCREEN_MS = 2_500L

    /** Czy należy uznać cel za osiągnięty, mimo że silnik trasy jeszcze go nie zgłosił ([nearSinceMs] = od kiedy jesteśmy w pobliżu, 0 = nie jesteśmy). */
    fun finishedNearDestination(remainingM: Double, nearSinceMs: Long, nowMs: Long, speedKmh: Int?): Boolean {
        if (remainingM >= ARRIVE_NEAR_M || nearSinceMs <= 0L) return false
        val held = nowMs - nearSinceMs
        return held >= ARRIVE_NEAR_MAX_MS || (held >= ARRIVE_STOPPED_HOLD_MS && (speedKmh ?: 0) <= ARRIVE_STOPPED_KMH)
    }

    /** Pozycja znacznika pojazdu w poziomie jako ułamek wysokości od góry (0,5 = środek, większa wartość = niżej, więcej mapy przed nim). */
    const val LANDSCAPE_VEHICLE_Y = 0.70

    // --- Karta manewru: zwijanie przy odległym skręcie (pion) ---

    /** Najmniejsza odległość do manewru (m), od której karta jest pełna, niezależnie od prędkości. */
    const val CARD_FULL_MIN_M = 1_200.0
    /** Albo tyle sekund jazdy do manewru (przy dużej prędkości pełna karta wcześniej niż 1,2 km). */
    const val CARD_FULL_SECONDS = 40.0
    /** Zwiń dopiero po oddaleniu się o ten ułamek progu (histereza: karta nie miga na granicy). */
    const val CARD_COLLAPSE_HYSTERESIS = 1.15
    private const val CARD_FULL_MAX_M = 3_000.0

    /** Od jakiej odległości do manewru karta jest pełna: max(1,2 km, 40 s jazdy), nie więcej niż 3 km. */
    fun cardFullDistanceM(speedKmh: Int?): Double =
        ((speedKmh ?: 0).coerceAtLeast(0) / 3.6 * CARD_FULL_SECONDS).coerceIn(CARD_FULL_MIN_M, CARD_FULL_MAX_M)

    /**
     * Czy karta manewru ma być zwinięta do jednej linii (strzałka, odległość, nazwa). [wasCollapsed] = poprzedni stan:
     * rozwijamy przy progu, a zwijamy dopiero po przekroczeniu progu · [CARD_COLLAPSE_HYSTERESIS].
     */
    fun cardCollapsed(distanceM: Double, speedKmh: Int?, wasCollapsed: Boolean): Boolean {
        val full = cardFullDistanceM(speedKmh)
        return if (wasCollapsed) distanceM > full else distanceM > full * CARD_COLLAPSE_HYSTERESIS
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

    /** Karta manewru na telefonie ma stałą wysokość (dp), niezależnie od treści: pion i poziom. Treść dopasowuje się do ramki. */
    const val TURN_CARD_HEIGHT_PORTRAIT_DP = 148
    const val TURN_CARD_HEIGHT_LANDSCAPE_DP = 96

    /**
     * Sufit zoomu drogowego (przed przesunięciem [CAR_ZOOM_OFFSET]/[PHONE_ZOOM_OFFSET], czyli ok. 16,0 na ekranie), gdy następnym
     * manewrem jest rondo: bez niego mapa pokazywała prawie samo rondo. Do strojenia na drodze: ±0,3.
     */
    const val ROUNDABOUT_ZOOM_CAP = 17.6

    /**
     * Sufit zoomu drogowego (jak [ROUNDABOUT_ZOOM_CAP]), gdy następnym manewrem jest wjazd na autostradę albo zjazd z niej: na rampie
     * trzeba widzieć całą rampę i pas włączenia się, a przy 130 km/h za bliski kadr zostawia mało drogi przed pojazdem. Niżej niż rondo.
     */
    const val RAMP_ZOOM_CAP = 16.8

    // --- Android Auto ---

    /**
     * Przybliżanie kamery przy manewrach (skrzyżowania, ronda, pasy ruchu, rampy) i oddalanie, gdy karta pasów zasłania górę mapy.
     * Wyłączone: zoom zależy tylko od rodzaju drogi i prędkości, więc jest taki sam na całej trasie, na telefonie i w aucie,
     * bez skoków przy skrzyżowaniach i rondach. Włączenie przywraca poprzednie zachowanie (wzór w [navRoadZoom]).
     */
    const val MANEUVER_ZOOM = false

    /** Auto widzi mapę z większej odległości niż telefon: przesunięcie zoomu względem telefonu. */
    const val CAR_ZOOM_OFFSET = -1.6

    /** Telefon w nawigacji pokazuje mapę dalej niż dotąd, bliżej widoku auta (ta sama skala co w aucie, więc ta sama szerokość widocznej drogi). */
    const val PHONE_ZOOM_OFFSET = -1.6

    /** Jak długo wisi propozycja szybszej trasy, zanim sama zniknie (bez odpowiedzi = odrzucona). */
    const val ALT_OFFER_CAR_MS = 15_000L
    const val ALT_OFFER_PHONE_MS = 30_000L
}
