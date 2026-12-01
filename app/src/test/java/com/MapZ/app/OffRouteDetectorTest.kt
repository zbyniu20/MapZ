package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Testy wykrywania zjechania z trasy i zawracania (szum GPS nie może wywoływać przeliczania). */
class OffRouteDetectorTest {

    private val here = GeoPoint(52.0, 5.0)

    /** Punkt [dxM] metrów na wschód od [here]. */
    private fun east(dxM: Double) = GeoPoint(52.0, 5.0 + dxM / (111_195.0 * Math.cos(Math.toRadians(52.0))))

    private fun fix(
        d: OffRouteDetector, nowMs: Long, dist: Double, acc: Float? = 8f, speed: Double? = 12.0,
        pos: GeoPoint = here, finished: Long = 0L
    ) = d.onFix(nowMs, dist, acc, speed, pos, finished)

    @Test fun nearRoute_isNone() {
        val d = OffRouteDetector()
        assertEquals(OffRouteDecision.NONE, fix(d, 1000, 10.0))
        assertEquals(OffRouteDecision.NONE, fix(d, 2000, 35.0))
    }

    @Test fun weakAccuracy_isIgnored() {
        val d = OffRouteDetector()
        // odczyt gorszy niż 50 m nie liczy się, nawet bardzo daleko od trasy
        assertEquals(OffRouteDecision.NONE, fix(d, 1000, 300.0, acc = 60f))
        assertEquals(OffRouteDecision.NONE, fix(d, 1500, 300.0, acc = 90f))
    }

    @Test fun threshold_growsWithAccuracy() {
        val d = OffRouteDetector()
        // dokładność 40 m: próg 60 m, więc 55 m od trasy to jeszcze nie zjazd (nawet po czasie)
        assertEquals(OffRouteDecision.NONE, fix(d, 1000, 55.0, acc = 40f))
        assertEquals(OffRouteDecision.NONE, fix(d, 2000, 55.0, acc = 40f))
        assertEquals(OffRouteDecision.NONE, fix(d, 4000, 55.0, acc = 40f))
    }

    @Test fun twoFastReadings_doNotConfirm() {
        val d = OffRouteDetector()
        // dwa odczyty w odstępie 0,5 s i bez przesunięcia: za wcześnie (potrzeba 3 s albo 25 m)
        assertEquals(OffRouteDecision.NONE, fix(d, 1000, 60.0))
        assertEquals(OffRouteDecision.NONE, fix(d, 1500, 60.0))
    }

    @Test fun confirmedByTime() {
        val d = OffRouteDetector()
        assertEquals(OffRouteDecision.NONE, fix(d, 1000, 60.0))
        assertEquals(OffRouteDecision.NONE, fix(d, 2000, 60.0))
        assertEquals(OffRouteDecision.NONE, fix(d, 3000, 60.0))
        assertEquals(OffRouteDecision.REROUTE_CERTAIN, fix(d, 4000, 60.0))
    }

    @Test fun confirmedByDistanceTravelled() {
        val d = OffRouteDetector()
        assertEquals(OffRouteDecision.NONE, fix(d, 1000, 50.0, pos = east(0.0)))
        assertEquals(OffRouteDecision.NONE, fix(d, 1500, 50.0, pos = east(10.0)))
        // 30 m od pierwszego odczytu poza trasą, a dopiero 1 s: wystarczy droga
        val r = fix(d, 2000, 50.0, pos = east(30.0))
        assertEquals(OffRouteDecision.REROUTE, r)   // 50 m to jeszcze nie „pewny” zjazd (od 60 m)
    }

    @Test fun backOnRoute_resetsTimer() {
        val d = OffRouteDetector()
        fix(d, 1000, 60.0)
        fix(d, 2000, 60.0)
        fix(d, 2500, 5.0)   // wróciłeś
        assertEquals(OffRouteDecision.NONE, fix(d, 3500, 60.0))   // liczymy od nowa
        assertEquals(OffRouteDecision.NONE, fix(d, 5000, 60.0))
    }

    @Test fun farOff_needsKnownAccuracy() {
        val d = OffRouteDetector()
        // daleko od trasy, dokładność znana: od razu
        assertEquals(OffRouteDecision.REROUTE_CERTAIN, fix(d, 1000, 200.0, acc = 10f))
        // dokładność nieznana (np. odczyt bez accuracy): ścieżka „od razu” wyłączona, decyduje czas
        val d2 = OffRouteDetector()
        assertEquals(OffRouteDecision.NONE, fix(d2, 1000, 200.0, acc = null))
        assertEquals(OffRouteDecision.NONE, fix(d2, 2000, 200.0, acc = null))
        assertEquals(OffRouteDecision.NONE, fix(d2, 3000, 200.0, acc = null))
        assertEquals(OffRouteDecision.REROUTE_CERTAIN, fix(d2, 4000, 200.0, acc = null))
    }

    @Test fun standing_stillUsesBiggerThreshold() {
        val d = OffRouteDetector()
        // na postoju (0,3 m/s) próg to 60 m: 50 m nie jest zjazdem, nawet po długim czasie
        for (t in 1..10) assertEquals(OffRouteDecision.NONE, fix(d, t * 1000L, 50.0, speed = 0.3))
        // 80 m i ponad 3 s: zjazd
        val d2 = OffRouteDetector()
        fix(d2, 1000, 80.0, speed = 0.3)
        fix(d2, 2500, 80.0, speed = 0.3)
        assertEquals(OffRouteDecision.REROUTE_CERTAIN, fix(d2, 4000, 80.0, speed = 0.3))
    }

    @Test fun gapInReadings_givesOneFixGrace() {
        val d = OffRouteDetector()
        fix(d, 1000, 10.0)
        // przerwa 5 s (tunel): pierwszy odczyt po niej, nawet daleko od trasy, dostaje karencję
        assertEquals(OffRouteDecision.NONE, fix(d, 6000, 200.0, acc = 10f))
        assertEquals(OffRouteDecision.REROUTE_CERTAIN, fix(d, 6500, 200.0, acc = 10f))
    }

    @Test fun pause_countsFromRerouteEnd() {
        val d = OffRouteDetector()
        // przeliczanie skończyło się 2 s temu: jeszcze nie przeliczamy ponownie
        assertEquals(OffRouteDecision.NONE, fix(d, 10_000, 200.0, acc = 10f, finished = 8_000))
        assertEquals(OffRouteDecision.NONE, fix(d, 12_000, 200.0, acc = 10f, finished = 8_000))
        assertEquals(OffRouteDecision.REROUTE_CERTAIN, fix(d, 13_500, 200.0, acc = 10f, finished = 8_000))
    }

    @Test fun uTurn_needsSpeedAndTimeOrDistance() {
        val d = OffRouteDetector()
        assertFalse(d.onHeading(1000, 175.0, 10.0, east(0.0), 0))
        assertFalse(d.onHeading(2000, 175.0, 10.0, east(10.0), 0))
        assertTrue(d.onHeading(4200, 175.0, 10.0, east(30.0), 0))   // 3,2 s w złą stronę
        // za wolno: nie liczymy
        val slow = OffRouteDetector()
        assertFalse(slow.onHeading(1000, 175.0, 1.0, east(0.0), 0))
        assertFalse(slow.onHeading(9000, 175.0, 1.0, east(0.0), 0))
    }

    @Test fun uTurn_byDistance() {
        val d = OffRouteDetector()
        assertFalse(d.onHeading(1000, 170.0, 12.0, east(0.0), 0))
        assertTrue(d.onHeading(2000, 170.0, 12.0, east(45.0), 0))   // tylko 1 s, ale 45 m
    }

    @Test fun uTurn_resetByNormalHeading() {
        val d = OffRouteDetector()
        d.onHeading(1000, 170.0, 12.0, east(0.0), 0)
        d.onHeading(2000, 10.0, 12.0, east(10.0), 0)     // jedziesz dobrze: zerujemy
        assertFalse(d.onHeading(4500, 170.0, 12.0, east(15.0), 0))
    }
}
