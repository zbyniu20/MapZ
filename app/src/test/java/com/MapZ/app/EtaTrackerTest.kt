package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Sprawdzamy godzinę przyjazdu (teraz + wynik), bo tak liczy ją aplikacja (arrivalClock). */
class EtaTrackerTest {
    private val min = 60_000L

    @Test fun onSchedule_arrivalUnchanged() {
        val t = EtaTracker()
        assertEquals(20 * min, t.adjust(0, 20 * min))
        // po 5 min jazdy plan też zszedł o 5 min: przyjazd w tym samym miejscu
        assertEquals(5 * min + 15 * min, 5 * min + t.adjust(5 * min, 15 * min))
    }

    @Test fun shortStop_movesArrivalByAboutTheStop_notTwice() {
        val t = EtaTracker()
        t.adjust(0, 20 * min)
        // minuta na światłach na starcie: za mało danych, czas do celu bez zmian, przyjazd przesuwa sam zegar
        assertEquals(20 * min, t.adjust(min, 20 * min))
    }

    @Test fun slowRide_stretchesRemainingTime() {
        val t = EtaTracker()
        t.adjust(0, 30 * min)
        // 10 min jazdy, plan zszedł tylko o 5 min (jedziemy dwa razy wolniej)
        val r = t.adjust(10 * min, 25 * min)
        assertTrue(r > 25 * min)
        assertTrue(r <= (25 * min * 1.3).toLong())
    }

    @Test fun fastRide_shortensRemainingTime() {
        val t = EtaTracker()
        t.adjust(0, 30 * min)
        // 5 min jazdy, plan zszedł o 10 min
        val r = t.adjust(5 * min, 20 * min)
        assertTrue(r < 20 * min)
        assertTrue(r >= (20 * min * 0.85).toLong())
    }

    @Test fun routeChange_keepsPace_andReportsAdjustment() {
        val t = EtaTracker()
        t.adjust(0, 30 * min)
        val slow = t.adjust(10 * min, 25 * min)
        t.onRouteChanged()
        val after = t.adjust(11 * min, 10 * min)
        assertTrue(after > 10 * min)   // zostaje wolniejsze tempo
        assertEquals(after - 10 * min, t.adjustmentMs)
        assertTrue(slow > 25 * min)
    }

    @Test fun longStop_doesNotInflatePaceAfterwards() {
        val t = EtaTracker()
        var now = 0L
        t.adjust(now, 30 * min)
        // 25 min postoju (fixy co 10 s, plan stoi w miejscu)
        while (now < 25 * min) { now += 10_000L; t.adjust(now, 30 * min) }
        // potem jazda zgodnie z planem: 3 min jazdy = 3 min planu
        var planned = 30 * min
        var last = 0L
        repeat(18) { now += 10_000L; planned -= 10_000L; last = t.adjust(now, planned) }
        // tempo bliskie 1 (nie maksymalne 1,3): wynik w granicach 15% planu
        assertTrue(last <= (planned * 1.15).toLong())
    }

    @Test fun nearDestination_convergesToZero() {
        val t = EtaTracker()
        t.adjust(0, 30 * min)
        t.adjust(20 * min, 20 * min)   // wolno
        assertEquals(0L, t.adjust(40 * min, 0L))
    }
}
