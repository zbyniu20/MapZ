package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavTuningSpeedTest {
    @Test fun cardFullDistance_isTimeBasedAboveMinimum() {
        assertEquals(1_200.0, NavTuning.cardFullDistanceM(50), 1e-9)      // 50 km/h · 40 s = 556 m < 1,2 km
        assertEquals(1_200.0, NavTuning.cardFullDistanceM(null), 1e-9)
        assertEquals(1_200.0, NavTuning.cardFullDistanceM(100), 1e-9)     // 100 km/h · 40 s = 1111 m < 1,2 km, więc minimum
        assertEquals(40.0 * 140 / 3.6, NavTuning.cardFullDistanceM(140), 1e-6)   // ok. 1556 m
        assertEquals(3_000.0, NavTuning.cardFullDistanceM(400), 1e-9)
    }

    @Test fun cardCollapsed_hasHysteresis() {
        // daleko: zwinięta; przy progu rozwija się; po rozwinięciu zwija się dopiero 15% dalej
        assertTrue(NavTuning.cardCollapsed(6_800.0, 60, wasCollapsed = true))
        assertFalse(NavTuning.cardCollapsed(1_100.0, 60, wasCollapsed = true))
        assertFalse(NavTuning.cardCollapsed(1_300.0, 60, wasCollapsed = false))      // była pełna: jeszcze nie zwijaj
        assertTrue(NavTuning.cardCollapsed(1_400.0, 60, wasCollapsed = false))       // 1,15 · 1,2 km = 1,38 km
    }
}
