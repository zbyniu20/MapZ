package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SavedStateCodecTest {

    @Test fun placeRoundTrips() {
        val p = Place("Marconistraat 15", "1704 RH Heerhugowaard", GeoPoint(52.6, 4.8), "Heerhugowaard")
        assertEquals(p, decodePlace(encodePlace(p)))
    }

    @Test fun nullPlaceEncodesToEmptyAndDecodesToNull() {
        assertEquals(emptyList<Any>(), encodePlace(null))
        assertNull(decodePlace(emptyList<Any>()))
    }

    @Test fun waypointRoundTrips() {
        val w = Waypoint(GeoPoint(50.1, 19.9), "Meta (start pętli)")
        assertEquals(w, decodeWaypoint(encodeWaypoint(w)))
    }

    @Test fun malformedDataIsRejectedNotCrashing() {
        assertNull(decodePlace(listOf("a", "b", "x", 1.0, "c")))
        assertNull(decodeWaypoint(listOf(1.0, "y", "z")))
        assertNull(decodeWaypoint(listOf(1.0)))
    }
}
