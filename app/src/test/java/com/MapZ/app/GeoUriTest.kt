package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class GeoUriTest {

    @Test fun plainCoordinates() {
        val t = GeoUri.parse("geo:52.2297,21.0122")!!
        assertEquals(GeoPoint(52.2297, 21.0122), t.point)
        assertNull(t.label)
        assertNull(t.query)
    }

    @Test fun coordinatesWithLabelQuery() {
        val t = GeoUri.parse("geo:50.0647,19.9450?q=Rynek+G%C5%82%C3%B3wny")!!
        assertEquals(GeoPoint(50.0647, 19.9450), t.point)
        assertEquals("Rynek Główny", t.label)
        assertNull(t.query)
    }

    @Test fun zeroZeroWithTextQueryMeansSearch() {
        val t = GeoUri.parse("geo:0,0?q=ul.%20Pi%C4%99kna%2010%2C+Warszawa")!!
        assertNull(t.point)
        assertEquals("ul. Piękna 10, Warszawa", t.query)
    }

    @Test fun queryCarryingCoordinatesAndLabel() {
        val t = GeoUri.parse("geo:0,0?q=52.1,21.0(Dom%20Kasi)")!!
        assertEquals(GeoPoint(52.1, 21.0), t.point)
        assertEquals("Dom Kasi", t.label)
        assertNull(t.query)
    }

    @Test fun queryCoordinatesWithoutLabel() {
        val t = GeoUri.parse("geo:0,0?q=52.1,21.0")!!
        assertEquals(GeoPoint(52.1, 21.0), t.point)
        assertNull(t.label)
    }

    @Test fun uncertaintyParameterIsIgnored() {
        val t = GeoUri.parse("geo:52.1,21.0;u=35?z=12")!!
        assertEquals(GeoPoint(52.1, 21.0), t.point)
    }

    @Test fun schemeIsCaseInsensitiveAndTrimmed() {
        assertNotNull(GeoUri.parse("  GEO:1.5,2.5 "))
    }

    @Test fun negativeCoordinates() {
        val t = GeoUri.parse("geo:-33.86,151.21")!!
        assertEquals(GeoPoint(-33.86, 151.21), t.point)
    }

    @Test fun outOfRangeIsRejected() {
        assertNull(GeoUri.parse("geo:91.0,21.0"))
        assertNull(GeoUri.parse("geo:52.0,181.0"))
        assertNull(GeoUri.parse("geo:0,0?q=95.0,10.0")!!.point)   // poza zakresem: traktujemy jak tekst
    }

    @Test fun garbageIsRejected() {
        assertNull(GeoUri.parse(null))
        assertNull(GeoUri.parse(""))
        assertNull(GeoUri.parse("https://example.com"))
        assertNull(GeoUri.parse("geo:abc,def"))
        assertNull(GeoUri.parse("geo:0,0"))
        assertNull(GeoUri.parse("geo:0,0?q="))
    }

    @Test fun placeFromTarget() {
        val p = GeoUri.parse("geo:52.5,21.5?q=Kawiarnia")!!.toPlace()!!
        assertEquals("Kawiarnia", p.name)
        assertEquals(GeoPoint(52.5, 21.5), p.point)
        assertNull(GeoUri.parse("geo:0,0?q=tekst")!!.toPlace())
    }

    @Test fun longLabelIsTruncated() {
        val t = GeoUri.parse("geo:50.0,19.0?q=" + "x".repeat(500))!!
        assertEquals(GeoUri.MAX_LABEL, t.label!!.length)
        val s = GeoUri.parse("geo:0,0?q=" + "y".repeat(500))!!
        assertEquals(GeoUri.MAX_LABEL, s.query!!.length)
    }
}
