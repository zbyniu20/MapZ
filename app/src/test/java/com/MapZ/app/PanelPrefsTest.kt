package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PanelPrefsTest {
    @Test fun smallPanels_leaveAtLeast60PercentForMap() {
        // typowy telefon poziomo ma ok. 800 dp szerokości
        assertTrue(PanelPrefsLogic.mapShare("small", 800f) >= 0.6f)
        assertTrue(PanelPrefsLogic.mapShare("normal", 800f) < 0.6f)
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

    @Test fun landscapeLeftPad_markerNearCentreButClearOfColumn() {
        // 2000 px, kolumna 46% + 160 px wycięcia i marginesu: krawędź 1080, +40 px luzu = 1120, margines = 240 (znacznik ok. 56%)
        assertEquals(240.0, PanelPrefsLogic.landscapeLeftPadPx(2000.0, 0.46f, 160.0, 40.0), 1e-6)
        // wąska kolumna bez wycięcia: krawędź 732 + 40 < środek, znacznik dokładnie w środku
        assertEquals(0.0, PanelPrefsLogic.landscapeLeftPadPx(2000.0, 0.36f, 12.0, 40.0), 1e-6)
        // szeroka kolumna (60%): krawędź 1212 + 40 = 1252, margines = 2·1252 − 2000 = 504
        assertEquals(504.0, PanelPrefsLogic.landscapeLeftPadPx(2000.0, 0.60f, 12.0, 40.0), 1e-6)
    }
}
