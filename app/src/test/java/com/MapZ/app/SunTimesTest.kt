package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class SunTimesTest {
    private fun ms(iso: String) = Instant.parse(iso).toEpochMilli()
    private val warsawLat = 52.23
    private val warsawLon = 21.01

    @Test fun summerNoon_sunHigh() {
        // przesilenie letnie, południe słoneczne w Warszawie ok. 10:05 UTC: wysokość ok. 61°
        assertEquals(61.0, SunTimes.elevationDeg(ms("2026-06-21T10:05:00Z"), warsawLat, warsawLon), 3.0)
    }

    @Test fun winterNoon_sunLow() {
        // przesilenie zimowe, południe ok. 11:05 UTC: wysokość ok. 14°
        assertEquals(14.0, SunTimes.elevationDeg(ms("2026-12-21T11:05:00Z"), warsawLat, warsawLon), 3.0)
    }

    @Test fun winterAfternoon_isDarkAtHalfPastFiveLocal() {
        // 17:30 czasu lokalnego w grudniu (16:30 UTC): już po zmierzchu, choć stare godziny 7–19 dawały „dzień”
        assertFalse(SunTimes.isDaylight(ms("2026-12-21T16:30:00Z"), warsawLat, warsawLon, fallbackHour = 17))
    }

    @Test fun summerEvening_isStillDayAtNine() {
        // 21:00 czasu lokalnego w czerwcu (19:00 UTC): jeszcze widno, a stałe godziny kończyły dzień o 20:00
        assertTrue(SunTimes.isDaylight(ms("2026-06-21T19:00:00Z"), warsawLat, warsawLon, fallbackHour = 21))
    }

    @Test fun withoutPosition_usesFixedHours() {
        assertTrue(SunTimes.isDaylight(0L, null, null, fallbackHour = 12))
        assertFalse(SunTimes.isDaylight(0L, null, null, fallbackHour = 22))
    }

    @Test fun theme_explicitChoicesIgnoreTheSun() {
        val noon = ms("2026-06-21T10:05:00Z")
        assertTrue(SunTimes.isDark("dark", noon, warsawLat, warsawLon, 12))
        assertFalse(SunTimes.isDark("light", ms("2026-12-21T16:30:00Z"), warsawLat, warsawLon, 17))
    }

    @Test fun theme_autoFollowsTheSun() {
        assertFalse(SunTimes.isDark("auto", ms("2026-06-21T10:05:00Z"), warsawLat, warsawLon, 12))   // południe: jasny
        assertTrue(SunTimes.isDark("auto", ms("2026-12-21T16:30:00Z"), warsawLat, warsawLon, 17))    // po zmierzchu: ciemny
        assertTrue(SunTimes.isDark("auto", 0L, null, null, 23))                                       // bez pozycji: stałe godziny
        assertFalse(SunTimes.isDark("auto", 0L, null, null, 12))
    }
}
