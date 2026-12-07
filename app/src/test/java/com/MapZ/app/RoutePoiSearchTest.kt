package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Test

class RoutePoiSearchTest {

    // Trasa na wschód co ok. 1 km (0,0146° długości na 52°N)
    private val corridor = (0..5).map { GeoPoint(52.0, 5.0 + it * 0.0146) }

    private fun place(name: String, lat: Double, lon: Double) = Place(name, "", GeoPoint(lat, lon))

    @Test
    fun nearRoute_dropsPlacesOutsideCorridor() {
        val near = place("blisko", 52.004, 5.0146)       // ok. 450 m od trasy
        val far = place("daleko", 52.03, 5.0146)         // ok. 3,3 km od trasy
        val r = RoutePoiSearch.nearRoute(listOf(far, near), corridor, 1000.0, 0.0)
        assertEquals(listOf("blisko"), r.map { it.place.name })
    }

    @Test
    fun nearRoute_sortsByDistanceAheadAndComputesIt() {
        val late = place("pozniej", 52.0, 5.0584)        // przy punkcie 4
        val early = place("wczesniej", 52.0, 5.0146)     // przy punkcie 1
        val r = RoutePoiSearch.nearRoute(listOf(late, early), corridor, 1000.0, 200.0)
        assertEquals(listOf("wczesniej", "pozniej"), r.map { it.place.name })
        assertEquals(1200.0, r[0].aheadM, 1.0)
        assertEquals(4200.0, r[1].aheadM, 1.0)
    }

    @Test
    fun nearRoute_removesDuplicates() {
        val a = place("A", 52.0, 5.0146)
        val b = place("A kopia", 52.0, 5.0146)
        assertEquals(1, RoutePoiSearch.nearRoute(listOf(a, b), corridor, 1000.0, 0.0).size)
    }

    @Test
    fun nearRoute_emptyCorridor_returnsNothing() {
        assertEquals(0, RoutePoiSearch.nearRoute(listOf(place("x", 52.0, 5.0)), emptyList(), 1000.0, 0.0).size)
    }
}
