package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TripProgressTest {
    @Test fun singleRoute_isAlongOverTotal() {
        val p = TripProgress()
        assertEquals(0.25f, p.update(1, 250.0, 750.0), 1e-6f)
        assertEquals(0.5f, p.update(1, 500.0, 500.0), 1e-6f)
    }

    @Test fun reroute_neverDropsAndCountsPreviousDistance() {
        val p = TripProgress()
        val before = p.update(1, 5_500.0, 4_500.0)          // 55%
        // zjazd z trasy: nowa trasa liczy od zera, do celu zostało 5 000 m
        val after = p.update(2, 20.0, 5_000.0)
        assertTrue("było $before, jest $after", after >= before)
        // dystans z poprzedniej trasy wchodzi do przejechanego: (5500+20) / (5500+20+5000)
        val later = p.update(2, 1_000.0, 4_020.0)
        assertEquals(6_500.0 / 10_520.0, later.toDouble(), 1e-3)
    }

    @Test fun progressIsMonotoneOverSequence() {
        val p = TripProgress()
        val seq = listOf(
            Triple(1, 1_000.0, 9_000.0), Triple(1, 5_000.0, 5_000.0), Triple(2, 0.0, 6_000.0),
            Triple(2, 500.0, 5_500.0), Triple(3, 0.0, 9_000.0), Triple(3, 3_000.0, 6_000.0)
        )
        var prev = 0f
        for ((g, a, r) in seq) {
            val v = p.update(g, a, r)
            assertTrue("spadek z $prev do $v", v >= prev)
            prev = v
        }
    }

    @Test fun newRouteContinuingAlong_isNotCountedTwice() {
        val p = TripProgress()
        p.update(1, 3_000.0, 7_000.0)
        // nowa trasa (np. szybsza) z zachowanym dotychczasowym przebiegiem: along kontynuuje się od 3 000
        val v = p.update(2, 3_100.0, 6_000.0)
        assertEquals(3_100.0 / 9_100.0, v.toDouble(), 1e-3)
    }

    @Test fun reset_startsNewTripFromZero() {
        val p = TripProgress()
        p.update(1, 9_000.0, 1_000.0)
        p.reset()
        assertEquals(0.1f, p.update(5, 100.0, 900.0), 1e-6f)
    }
}
