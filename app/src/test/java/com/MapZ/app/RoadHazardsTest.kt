package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RoadHazardsTest {

    // Prosta trasa na wschód, ok. 2,2 km wzdłuż równoleżnika 52°N
    private val route = RouteResult(
        points = (0..20).map { GeoPoint(52.0, 4.0 + it * 0.001) },
        distanceM = 2_200.0, timeMs = 200_000L, instructions = emptyList()
    )

    private fun osm(lat: Double, lon: Double, railway: String? = null, amenity: String? = null) =
        RoadHazardSearch.Osm(lat, lon, railway, amenity)

    @Test
    fun levelCrossingOnRoute_isSelected_withAlongDistance() {
        val out = RoadHazardSearch.select(listOf(osm(52.0, 4.01, railway = "level_crossing")), route)
        assertEquals(1, out.size)
        assertEquals(RoadHazardKind.LEVEL_CROSSING, out[0].kind)
        assertTrue(out[0].alongM in 600.0..800.0)
    }

    @Test
    fun hazardFarFromRoute_isIgnored() {
        assertTrue(RoadHazardSearch.select(listOf(osm(52.01, 4.01, railway = "level_crossing")), route).isEmpty())
    }

    @Test
    fun school_isSelected() {
        assertEquals(RoadHazardKind.SCHOOL, RoadHazardSearch.select(listOf(osm(52.0, 4.015, amenity = "school")), route).single().kind)
    }

    @Test
    fun otherElements_areIgnored() {
        assertTrue(RoadHazardSearch.select(listOf(osm(52.0, 4.01)), route).isEmpty())
    }

    @Test
    fun sun_lowAndAhead_glares_butNotWhenBehindOrHigh() {
        // Amsterdam, 21 czerwca ok. 19:30 UTC: słońce nisko na północnym zachodzie
        val t = java.time.ZonedDateTime.of(2026, 6, 21, 19, 30, 0, 0, java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
        val az = SunTimes.azimuthDeg(t, 52.37, 4.9)
        assertTrue("azymut $az", az in 270.0..325.0)
        assertTrue(SunTimes.glaringAhead(t, 52.37, 4.9, az))
        assertFalse(SunTimes.glaringAhead(t, 52.37, 4.9, (az + 180) % 360))
        val noon = java.time.ZonedDateTime.of(2026, 6, 21, 11, 0, 0, 0, java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
        assertFalse(SunTimes.glaringAhead(noon, 52.37, 4.9, SunTimes.azimuthDeg(noon, 52.37, 4.9)))
    }

    @Test
    fun curveSeries_afterStraight_titleSaysSo() {
        val s = CurveSeries(100.0, 1, 40.0, true, true, 30, 1.0, listOf(1.0), "bardzo ostry zakręt w lewo", afterStraight = true)
        assertEquals("Bardzo ostry zakręt w lewo po długiej prostej", s.title())
        assertEquals(s.title(), s.spoken())
    }
}
