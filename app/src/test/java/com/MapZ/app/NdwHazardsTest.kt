package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos

class NdwHazardsTest {
    private val lat0 = 52.0
    private val lon0 = 5.0
    private val mPerDegLat = 111_195.0
    private val mPerDegLon = 111_195.0 * cos(Math.toRadians(52.0))
    private fun p(xM: Double, yM: Double) = GeoPoint(lat0 + yM / mPerDegLat, lon0 + xM / mPerDegLon)

    // Trasa 1 km na północ.
    private val route = RouteResult((0..10).map { p(0.0, it * 100.0) }, 1000.0, 60_000, emptyList())
    private val now = 1_800_000_000L

    private fun item(xM: Double, yM: Double, cat: Int, bearing: Int?): NdwHazards.Item {
        val g = p(xM, yM)
        return NdwHazards.Item(g.lat, g.lon, cat, bearing)
    }

    private fun select(vararg items: NdwHazards.Item, fetchedAt: Long = now - 60) =
        NdwHazards.select(items.toList(), fetchedAt, route, now)

    @Test fun incidentOnRouteInDrivingDirection_isKept() {
        val r = select(item(0.0, 500.0, 1, 0))
        assertEquals(1, r.size)
        assertEquals(1, r[0].category)
        assertEquals(500.0, r[0].alongM, 5.0)
    }

    @Test fun incidentWithoutBearing_isKept() = assertEquals(1, select(item(0.0, 300.0, 14, null)).size)

    @Test fun oppositeCarriageway_isDropped() = assertTrue(select(item(0.0, 500.0, 1, 180)).isEmpty())

    @Test fun incidentAwayFromRoute_isDropped() = assertTrue(select(item(100.0, 500.0, 20, 0)).isEmpty())

    @Test fun staleFile_isIgnored() = assertTrue(select(item(0.0, 500.0, 1, 0), fetchedAt = now - 21 * 60).isEmpty())

    @Test fun results_areSortedAlongRoute() {
        val r = select(item(0.0, 800.0, 1, 0), item(0.0, 200.0, 14, 0))
        assertEquals(listOf(14, 1), r.map { it.category })
    }
}
