package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Test

class CurveSummaryTextTest {
    @Test fun straightRoute_hasNoZeros() {
        assertEquals("Prosta, spokojna trasa: bez ostrych zakrętów", curveSummaryText(0, 0))
    }

    @Test fun curvyRoute_keepsNumbers() {
        assertEquals("12 zakr. · 18% krętej", curveSummaryText(12, 18))
        assertEquals("0 zakr. · 3% krętej", curveSummaryText(0, 3))
    }
}
