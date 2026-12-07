package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FreeDriveInfoTest {

    @Test
    fun road_prefersRefOverName_andIgnoresFarRoads() {
        val c = listOf(
            RoadCandidate("Provincialeweg", "N242", "primary", 8f),
            RoadCandidate("Zijstraat", null, "residential", 60f)
        )
        assertEquals("N242", RoadPicker.road(c))
        assertNull(RoadPicker.road(listOf(RoadCandidate("Daleko", null, "minor", 200f))))
    }

    @Test
    fun road_sameDistance_higherClassWins() {
        val c = listOf(
            RoadCandidate("Boczna", null, "residential", 10f),
            RoadCandidate("Główna", null, "secondary", 12f)
        )
        assertEquals("Główna", RoadPicker.road(c))
    }

    @Test
    fun road_unnamedSegmentsAreSkipped() {
        assertNull(RoadPicker.road(listOf(RoadCandidate(null, " ", "minor", 5f))))
    }

    @Test
    fun place_prefersTownOverNearerHamlet_butFallsBack() {
        val c = listOf(PlaceCandidate("Osada", "hamlet", 40f), PlaceCandidate("Heerhugowaard", "town", 300f))
        assertEquals("Heerhugowaard", RoadPicker.place(c))
        assertEquals("Osada", RoadPicker.place(listOf(PlaceCandidate("Osada", "hamlet", 40f))))
        assertNull(RoadPicker.place(emptyList()))
    }

    @Test
    fun join_skipsMissingParts() {
        assertEquals("N242 · Heerhugowaard", RoadPicker.join("N242", "Heerhugowaard"))
        assertEquals("Heerhugowaard", RoadPicker.join(null, "Heerhugowaard"))
        assertEquals("", RoadPicker.join(" ", null))
    }

    @Test
    fun compass_wrapsAroundNorth() {
        assertEquals("N", RoadPicker.compass(359.0))
        assertEquals("NE", RoadPicker.compass(45.0))
        assertEquals("W", RoadPicker.compass(270.0))
    }

    @Test
    fun trailGpx_hasOnePointPerFix() {
        val gpx = trailGpx(listOf(GeoPoint(52.0, 4.0), GeoPoint(52.1, 4.1)))
        assertEquals(2, "<trkpt".toRegex().findAll(gpx).count())
        assertTrue(gpx.contains("lat=\"52.1\""))
    }
}
