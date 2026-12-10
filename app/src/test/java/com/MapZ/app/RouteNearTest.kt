package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteNearTest {
    @Test fun boundary_isNextStepAheadOfVehicle() {
        assertEquals(60.0, RouteNear.boundary(0.0, 5_000.0), 1e-9)
        assertEquals(60.0, RouteNear.boundary(59.9, 5_000.0), 1e-9)
        assertEquals(120.0, RouteNear.boundary(60.0, 5_000.0), 1e-9)
        assertEquals(5_000.0, RouteNear.boundary(4_990.0, 5_000.0), 1e-9)   // nie dalej niż meta
    }

    @Test fun boundary_alwaysAheadOfVehicleAndWithinStep() {
        for (a in listOf(0.0, 13.0, 59.99, 60.0, 1234.5, 4_900.0)) {
            val b = RouteNear.boundary(a, 10_000.0)
            assertTrue(b > a && b - a <= RouteNear.STEP_M)
        }
    }

    @Test fun remap_keepsColoursOnTheSameRoad() {
        // trasa 1000 m: krętość rośnie od 0 do 1 na pierwszej połowie, potem stała 1
        val stops = listOf(0.0 to 0.0, 0.5 to 1.0, 1.0 to 1.0)
        val r = RouteNear.remapStops(stops, 1000.0, 250.0)
        assertEquals(0.5, r.first().second, 1e-9)     // w punkcie 250 m wartość 0,5
        assertEquals(0.0, r.first().first, 1e-9)
        assertEquals(1.0, r.last().first, 1e-9)
        // przystanek 500 m (p=0,5) leży po przycięciu na (500-250)/750 = 1/3
        assertTrue(r.any { Math.abs(it.first - 1.0 / 3.0) < 1e-9 && it.second == 1.0 })
        assertTrue(r.zipWithNext().all { it.first.first < it.second.first })
    }

    @Test fun remap_nearEnd_staysValid() {
        val stops = listOf(0.0 to 0.2, 1.0 to 0.8)
        val r = RouteNear.remapStops(stops, 500.0, 500.0)
        assertEquals(2, r.size)
        assertEquals(0.8, r[0].second, 1e-9)
    }
}
