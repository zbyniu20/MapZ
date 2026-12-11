package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RoadRefTest {
    @Test
    fun parse_recognisesRoadNumbers() {
        assertEquals(RoadRefInfo("A7", RoadRefKind.MOTORWAY), RoadRef.parse("A7"))
        assertEquals(RoadRefInfo("S8", RoadRefKind.MOTORWAY), RoadRef.parse("S 8"))
        assertEquals(RoadRefInfo("E22", RoadRefKind.EURO), RoadRef.parse("E22"))
        assertEquals(RoadRefInfo("N240", RoadRefKind.NATIONAL), RoadRef.parse(" N240 "))
        assertEquals(RoadRefInfo("DK7", RoadRefKind.NATIONAL), RoadRef.parse("DK7"))
        assertEquals(RoadRefInfo("DW123", RoadRefKind.NATIONAL), RoadRef.parse("DW 123"))
        assertEquals(RoadRefInfo("B96", RoadRefKind.NATIONAL), RoadRef.parse("B96"))
    }

    @Test
    fun parse_ignoresStreetNames() {
        assertNull(RoadRef.parse("Zuid Geesterweg"))
        assertNull(RoadRef.parse("Havenweg"))
        assertNull(RoadRef.parse("A7 w kierunku Alkmaar"))
        assertNull(RoadRef.parse("Zjazd 3 · A7"))
        assertNull(RoadRef.parse("N"))
        assertNull(RoadRef.parse(null))
    }

    @Test
    fun speedState_followsLimitAndBannerThreshold() {
        assertEquals(SpeedState.NONE, RoadRef.speedState(60, null))
        assertEquals(SpeedState.NONE, RoadRef.speedState(null, 50))
        assertEquals(SpeedState.OK, RoadRef.speedState(50, 50))
        assertEquals(SpeedState.OVER, RoadRef.speedState(51, 50))
        assertEquals(SpeedState.OVER, RoadRef.speedState(70, 50))
        assertEquals(SpeedState.FAR_OVER, RoadRef.speedState(71, 50))
    }
}
