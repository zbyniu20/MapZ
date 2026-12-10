package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PanelPrefsTest {
    @Test fun smallPanels_leaveAtLeast60PercentForMap() {
        // typowy telefon poziomo ma ok. 800 dp szerokości
        assertTrue(PanelPrefsLogic.mapShare("small", 800f) >= 0.6f)
        assertTrue(PanelPrefsLogic.mapShare("normal", 800f) >= 0.6f)   // kolumna jest wąska także w ustawieniu normalnym
    }

    @Test fun opacity_isClamped() {
        assertEquals(0.6f, PanelPrefsLogic.opacity(10), 0.001f)
        assertEquals(1f, PanelPrefsLogic.opacity(150), 0.001f)
    }

    @Test fun fields_roundTripAndIgnoreJunk() {
        val set = setOf(PanelField.TRIP, PanelField.CLOCK)
        assertEquals(set, PanelInfo.parse(PanelInfo.encode(set)))
        assertEquals(setOf(PanelField.GPS), PanelInfo.parse("xx, GPS"))
    }

    @Test fun line_fixedOrderAndSkipsMissingData() {
        val all = PanelField.values().toSet()
        assertEquals("12:30 · bat. 80% · GPS ±5 m · jazda 1 h 5 min",
            PanelInfo.line(all, "12:30", 80, 4.6f, 65 * 60_000L))
        assertEquals("12:30 · jazda 0 min", PanelInfo.line(all, "12:30", null, null, 0L))
        assertNull(PanelInfo.line(emptySet(), "12:30", 80, 5f, 0L))
    }

    // --- położenie znacznika pojazdu w poziomie ---

    private fun vehicleX(w: Float, frac: Float, cutout: Float, d: Float): Float =
        (PanelPrefsLogic.landscapeLeftPadding(w, frac, cutout, d) + w) / 2f   // środek obszaru bez lewego marginesu

    @Test fun vehicle_isRightOfPanelEdgeAndInTargetBand() {
        val d = 2.6f; val w = 2400f
        for (cutout in listOf(0f, 100f, 160f)) {
            val x = vehicleX(w, PanelPrefsLogic.NORMAL_FRACTION, cutout, d)
            val edge = minOf(w * PanelPrefsLogic.NORMAL_FRACTION, PanelPrefsLogic.MAX_PANEL_DP * d) + cutout + 12f * d
            assertTrue("znacznik $x przy krawędzi $edge", x >= edge)            // dolna karta go nie zasłania
            assertTrue(x / w in 0.50f..0.62f)
        }
    }

    @Test fun vehicle_smallPanelsStayNotAtCenter() {
        val x = vehicleX(2400f, PanelPrefsLogic.SMALL_FRACTION, 0f, 2.6f)
        assertTrue(x / 2400f >= PanelPrefsLogic.MIN_VEHICLE_X - 1e-4f)
    }

    @Test fun vehicle_zeroWidthIsSafe() {
        assertEquals(0f, PanelPrefsLogic.landscapeLeftPadding(0f, 0.46f, 0f, 2.6f), 0f)
    }

    @Test fun panelWidth_isCappedOnWidePhones() {
        assertEquals(330f, PanelPrefsLogic.panelWidthDp(1000f, PanelPrefsLogic.NORMAL_FRACTION), 1e-4f)   // 34% = 340 dp > limit
        assertEquals(PanelPrefsLogic.NORMAL_FRACTION * 800f, PanelPrefsLogic.panelWidthDp(800f, PanelPrefsLogic.NORMAL_FRACTION), 1e-4f)
    }

    @Test fun landscapePanels_leaveAtLeastHalfOfTheMap() {
        for (screen in listOf(640f, 800f, 1000f)) assertTrue(PanelPrefsLogic.mapShare("normal", screen) >= 0.5f)
    }
}
