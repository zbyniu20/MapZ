package com.MapZ.app

import kotlin.math.abs
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AltitudeFilterTest {

    /** Ciśnienie (hPa) na wysokości [h] m w atmosferze wzorcowej (odwrotność [pressureAltitudeM]). */
    private fun pressureAt(h: Double) = 1013.25 * Math.pow(1.0 - h / 44_330.0, 5.255)

    @Test fun pressureAltitude_isZeroAtStandardPressureAndRoundTrips() {
        assertEquals(0.0, pressureAltitudeM(1013.25), 1e-9)
        assertEquals(-4.0, pressureAltitudeM(pressureAt(-4.0)), 1e-6)
        assertEquals(120.0, pressureAltitudeM(pressureAt(120.0)), 1e-6)
        // Ok. 12 hPa na 100 m
        assertEquals(100.0, pressureAltitudeM(1013.25 - 12.0), 5.0)
    }

    /** Postój: GNSS szumi o ±4 m (niedokładność 4 m), barometr ±0,3 m. Wysokość nie może się ruszać o więcej niż 2 m w 5 minut. */
    @Test fun barometer_stationaryDrift_withinTwoMetersIn5Min() {
        val rnd = Random(42)
        val f = AltitudeFilter()
        val trueAlt = -3.0
        var min = Double.MAX_VALUE
        var max = -Double.MAX_VALUE
        for (s in 0..(600 + 300)) {
            val t = s * 1000L
            f.onPressure(pressureAt(trueAlt) + (rnd.nextDouble() - 0.5) * 0.06, t)
            f.onGnss(trueAlt + (rnd.nextDouble() - 0.5) * 8.0, 4f, 0.0, t)
            if (s >= 600) {
                val v = f.current(t)!!
                min = minOf(min, v); max = maxOf(max, v)
            }
        }
        assertTrue("dryf ${max - min} m", max - min <= 2.0)
        assertTrue(f.usingBarometer(900_000L))
    }

    /** Płaska trasa w polderze (10 km ≈ 10 min): GNSS ze stałym błędem i szumem, wysokość zmienia się o ≤ 3 m. */
    @Test fun barometer_flatRoute_changesWithinThreeMeters() {
        val rnd = Random(7)
        val f = AltitudeFilter()
        val trueAlt = -2.0
        var min = Double.MAX_VALUE
        var max = -Double.MAX_VALUE
        for (s in 0..1200) {
            val t = s * 1000L
            f.onPressure(pressureAt(trueAlt) + (rnd.nextDouble() - 0.5) * 0.08, t)
            f.onGnss(trueAlt + 4.0 + (rnd.nextDouble() - 0.5) * 10.0, 5f, 16.7, t)
            if (s >= 120) {
                val v = f.current(t)!!
                min = minOf(min, v); max = maxOf(max, v)
            }
        }
        assertTrue("zakres ${max - min} m", max - min <= 3.0)
    }

    /** Wjazd na wiadukt: zmiana ciśnienia o ok. 8 m widać od razu, a nie z opóźnieniem GNSS. */
    @Test fun barometer_followsRelativeChange() {
        val f = AltitudeFilter()
        for (s in 0..300) {
            val t = s * 1000L
            f.onPressure(pressureAt(0.0), t)
            f.onGnss(0.0, 3f, 10.0, t)
        }
        val before = f.current(300_000L)!!
        for (s in 301..315) {
            val t = s * 1000L
            f.onPressure(pressureAt(8.0), t)
            f.onGnss(0.0, 3f, 10.0, t)   // GNSS jeszcze „nie widzi” wzniesienia
        }
        val after = f.current(315_000L)!!
        assertTrue("zmiana ${after - before} m", after - before in 4.5..8.5)
    }

    /** Słabe odczyty GNSS nie kotwiczą barometru. */
    @Test fun barometer_notAnchoredByPoorGnss() {
        val f = AltitudeFilter()
        for (s in 0..60) {
            val t = s * 1000L
            f.onPressure(pressureAt(0.0), t)
            f.onGnss(30.0, 20f, 10.0, t)   // niedokładność 20 m: odrzucone
        }
        assertFalse(f.usingBarometer(60_000L))
        assertNull(f.current(60_000L))
    }

    // --- bez barometru ---

    @Test fun noBarometer_acceptsGoodGnssAndSmoothsStill() {
        val f = AltitudeFilter()
        f.onGnss(10.0, 3f, 0.0, 0L)
        assertEquals(10.0, f.current(0L)!!, 1e-9)
        // Postój: skok o 6 m w jednym odczycie przesuwa wynik o niecałe 0,3 m
        f.onGnss(16.0, 3f, 0.0, 1000L)
        assertTrue(abs(f.current(1000L)!! - 10.0) < 0.3)
    }

    @Test fun noBarometer_poorAccuracyIsIgnoredAndHidesAfterTimeout() {
        val f = AltitudeFilter()
        f.onGnss(5.0, 3f, 10.0, 0L)
        assertNotNull(f.current(0L))
        f.onGnss(40.0, 25f, 10.0, 30_000L)   // odrzucony, wartość zostaje
        assertEquals(5.0, f.current(30_000L)!!, 1e-9)
        assertNull(f.current(AltitudeFilter.STALE_MS + 1L))   // dawno bez wiarygodnego odczytu: pole znika
    }

    @Test fun noBarometer_unknownAccuracyBehavesAsBefore() {
        val f = AltitudeFilter()
        f.onGnss(2.0, null, null, 0L)
        assertEquals(2.0, f.current(0L)!!, 1e-9)
    }

    @Test fun noData_isNull() {
        assertNull(AltitudeFilter().current(0L))
    }
}
