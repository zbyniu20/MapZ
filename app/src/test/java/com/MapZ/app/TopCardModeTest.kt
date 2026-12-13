package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TopCardModeTest {
    @Test fun farManeuverIsCompact() {
        assertTrue(TopCardMode.compact(false, 9600.0))
        assertTrue(TopCardMode.compact(true, 1000.0))
    }

    @Test fun nearManeuverIsFull() {
        assertFalse(TopCardMode.compact(true, 499.0))
        assertFalse(TopCardMode.compact(false, 120.0))
    }

    @Test fun betweenThresholdsKeepsPreviousMode() {
        for (d in listOf(500.0, 750.0, 999.0)) {
            assertTrue(TopCardMode.compact(true, d))
            assertFalse(TopCardMode.compact(false, d))
        }
    }

    @Test fun jitterOnEdgesDoesNotFlicker() {
        // Zbliżanie: 1100 -> 1000 -> 990 -> 1005 -> 700 -> 505 -> 495 -> 510: cienka aż do 495, potem pełna i już bez powrotu
        var compact = true
        val seen = ArrayList<Boolean>()
        for (d in listOf(1100.0, 1000.0, 990.0, 1005.0, 700.0, 505.0, 495.0, 510.0, 700.0)) {
            compact = TopCardMode.compact(compact, d)
            seen += compact
        }
        assertEquals(listOf(true, true, true, true, true, true, false, false, false), seen)
    }
}
