package com.MapZ.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RainHintTest {
    @Test fun windingProfilesGetHintWhenRainLikely() {
        assertTrue(suggestFastestForRain("kreta", 50))
        assertTrue(suggestFastestForRain("bardzo", 90))
    }

    @Test fun noHintForFastestProfile() {
        assertFalse(suggestFastestForRain("auto", 100))
    }

    @Test fun noHintBelowThreshold() {
        assertFalse(suggestFastestForRain("kreta", 49))
        assertFalse(suggestFastestForRain("bardzo", 0))
    }
}
