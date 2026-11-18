package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraGeometryTest {
    // Trasa idzie prosto na północ wzdłuż południka 5,0 (ok. 1,1 km).
    private val route = listOf(GeoPoint(51.000, 5.0), GeoPoint(51.005, 5.0), GeoPoint(51.010, 5.0))

    /** Punkt na wysokości 51,005 przesunięty o [eastM] metrów na wschód (po prawej stronie jazdy na północ). */
    private fun cam(eastM: Double) = GeoPoint(51.005, 5.0 + eastM / (111_320.0 * Math.cos(Math.toRadians(51.0))))

    @Test fun onTheRoad_isMine() = assertTrue(CameraGeometry.onMyCarriageway(route, cam(0.0), null))

    @Test fun rightSideWithin30m_isMine() = assertTrue(CameraGeometry.onMyCarriageway(route, cam(25.0), null))

    @Test fun rightSideBeyond30m_isNotMine() = assertFalse(CameraGeometry.onMyCarriageway(route, cam(40.0), null))

    @Test fun leftSideNear_isMine() = assertTrue(CameraGeometry.onMyCarriageway(route, cam(-8.0), null))

    @Test fun leftSideFar_isOppositeCarriageway() = assertFalse(CameraGeometry.onMyCarriageway(route, cam(-25.0), null))

    @Test fun directionAlongOrAgainstRoute_isAccepted() {
        assertTrue(CameraGeometry.onMyCarriageway(route, cam(0.0), 0.0))     // zgodnie z ruchem
        assertTrue(CameraGeometry.onMyCarriageway(route, cam(0.0), 180.0))   // kamera patrzy przeciwnie: też nasz pas
        assertTrue(CameraGeometry.onMyCarriageway(route, cam(0.0), 20.0))
    }

    @Test fun directionAcrossRoute_isSideStreet() {
        assertFalse(CameraGeometry.onMyCarriageway(route, cam(0.0), 90.0))
        assertFalse(CameraGeometry.onMyCarriageway(route, cam(0.0), 270.0))
    }

    @Test fun directionDoesNotRescueOppositeCarriageway() =
        assertFalse(CameraGeometry.onMyCarriageway(route, cam(-25.0), 0.0))

    @Test fun veryFarPoint_hasNoNearestSegment() = assertNull(CameraGeometry.nearestSegment(route, GeoPoint(52.0, 6.0)))

    @Test fun compass_parsesDegreesAndNames() {
        assertEquals(90.0, CameraGeometry.compassToDegrees("90")!!, 1e-9)
        assertEquals(350.0, CameraGeometry.compassToDegrees("-10")!!, 1e-9)
        assertEquals(45.0, CameraGeometry.compassToDegrees("NE")!!, 1e-9)
        assertEquals(225.0, CameraGeometry.compassToDegrees("south-west")!!, 1e-9)
        assertEquals(120.0, CameraGeometry.compassToDegrees("120;300")!!, 1e-9)
        assertNull(CameraGeometry.compassToDegrees("backward"))
        assertNull(CameraGeometry.compassToDegrees(""))
        assertNull(CameraGeometry.compassToDegrees(null))
    }
}
