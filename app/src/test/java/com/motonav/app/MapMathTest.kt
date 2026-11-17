package com.motonav.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/** Testy czystych funkcji z MapMath.kt oraz parsowania tekstu manewru (GmNav.kt). */
class MapMathTest {

    @Before fun resetHysteresis() { ZoomHysteresis.longSegment = false }

    // --- visibleAheadTargetM ---

    @Test fun visibleAhead_city_isNull() {
        assertNull(visibleAheadTargetM(limitKmh = 50, speedKmh = 40, distToNextM = 300.0))
        assertNull(visibleAheadTargetM(null, null, null))
    }

    @Test fun visibleAhead_motorway_is3km() {
        assertEquals(3000.0, visibleAheadTargetM(120, 110, 5000.0)!!, 0.0)
    }

    @Test fun visibleAhead_countryRoad_shortSegment_is1500() {
        assertEquals(1500.0, visibleAheadTargetM(80, 80, 400.0)!!, 0.0)
    }

    @Test fun visibleAhead_longSegment_hysteresis() {
        assertEquals(2000.0, visibleAheadTargetM(80, 80, 1200.0)!!, 0.0)   // powyżej 1100 m: długi odcinek
        assertEquals(2000.0, visibleAheadTargetM(80, 80, 1000.0)!!, 0.0)   // 900–1100 m: zostaje (histereza)
        assertEquals(1500.0, visibleAheadTargetM(80, 80, 800.0)!!, 0.0)    // poniżej 900 m: wraca
    }

    @Test fun visibleAhead_usesSpeedWhenNoLimit() {
        assertEquals(3000.0, visibleAheadTargetM(null, 130, null)!!, 0.0)
    }

    // --- zoomToShowAhead ---

    @Test fun zoomToShowAhead_roundTrip() {
        val lat = 52.0
        val density = 3.0
        val px = 1500.0
        val zoom = 15.0
        val distM = 78271.52 * Math.cos(Math.toRadians(lat)) * px / (density * Math.pow(2.0, zoom))
        assertEquals(zoom, zoomToShowAhead(lat, px, density, distM), 1e-6)
    }

    @Test fun zoomToShowAhead_largerDistance_meansSmallerZoom() {
        val near = zoomToShowAhead(52.0, 1500.0, 3.0, 500.0)
        val far = zoomToShowAhead(52.0, 1500.0, 3.0, 3000.0)
        assertTrue(far < near)
        assertEquals(Math.log(6.0) / Math.log(2.0), near - far, 1e-6)
    }

    @Test fun zoomToShowAhead_zeroPixels_isFinite() {
        assertTrue(zoomToShowAhead(52.0, 0.0, 3.0, 500.0).isFinite())
    }

    // --- googleStyleZoom ---

    @Test fun googleStyleZoom_fasterMeansFurther() {
        val slow = googleStyleZoom(5, null, 5000.0, 5000.0)
        val mid = googleStyleZoom(60, null, 5000.0, 5000.0)
        val fast = googleStyleZoom(130, null, 5000.0, 5000.0)
        assertTrue(slow > mid && mid > fast)
        assertEquals(16.8, slow, 1e-9)
        assertEquals(14.0, fast, 1e-9)
    }

    @Test fun googleStyleZoom_motorwayIsHalfLevelFurther() {
        val city = googleStyleZoom(100, 50, 5000.0, 5000.0)
        val motorway = googleStyleZoom(100, 120, 5000.0, 5000.0)
        assertEquals(0.5, city - motorway, 1e-9)
    }

    @Test fun googleStyleZoom_approachingManeuver_zoomsInSmoothly() {
        val far = googleStyleZoom(100, null, 700.0, 9999.0)
        val mid = googleStyleZoom(100, null, 375.0, 9999.0)
        val near = googleStyleZoom(100, null, 100.0, 9999.0)
        assertEquals(14.5, far, 1e-9)
        assertEquals(17.4, near, 1e-9)
        assertEquals((14.5 + 17.4) / 2, mid, 1e-9)
    }

    @Test fun googleStyleZoom_curveCountsLikeManeuver() {
        assertEquals(17.4, googleStyleZoom(100, null, 9999.0, 100.0), 1e-9)
    }

    @Test fun googleStyleZoom_nullSpeed_isStandstill() {
        assertEquals(16.8, googleStyleZoom(null, null, 9999.0, 9999.0), 1e-9)
    }

    // --- parseInstruction / splitInstruction / rampKind ---

    @Test fun parseInstruction_leadRoadAndDirection() {
        val p = parseInstruction("Skręć w prawo na N99 › Den Helder")
        assertEquals("Skręć w prawo", p.lead)
        assertEquals("N99", p.road)
        assertEquals("Den Helder", p.sub)
        assertEquals("N99", p.headline)
    }

    @Test fun parseInstruction_noStreet() {
        val p = parseInstruction("Skręć w lewo")
        assertEquals("Skręć w lewo", p.lead)
        assertNull(p.road)
        assertNull(p.sub)
        assertEquals("Skręć w lewo", p.headline)
    }

    @Test fun parseInstruction_oldFormatWithoutArrow() {
        val p = parseInstruction("Skręć w lewo na Molenstraat")
        assertEquals("Skręć w lewo", p.lead)
        assertEquals("Molenstraat", p.road)
        assertNull(p.sub)
    }

    @Test fun parseInstruction_emptyDirectionAfterArrow_isNull() {
        assertNull(parseInstruction("Jedź prosto › ").sub)
    }

    @Test fun parseInstruction_trailingNa_isNotSplit() {
        // „ na ” na samym końcu nie ma za sobą nazwy drogi
        val p = parseInstruction("Skręć w prawo na ")
        assertNull(p.road)
    }

    @Test fun parseInstruction_emptyString_doesNotCrash() {
        val p = parseInstruction("")
        assertEquals("", p.lead)
        assertNull(p.road)
    }

    @Test fun parseInstruction_nonBreakingSpaceEntryLead_isNotSplitAtNa() {
        // „Wjedź na autostradę” ma twardą spację przed „autostradę”, więc nie wolno tego dzielić na „Wjedź” + „autostradę”
        val p = parseInstruction(RouteApi.ENTRY_LEAD + " na A2 › Utrecht")
        assertEquals(RouteApi.ENTRY_LEAD, p.lead)
        assertEquals("A2", p.road)
        assertEquals("Utrecht", p.sub)
    }

    @Test fun splitInstruction_withAndWithoutStreet() {
        assertEquals("Skręć w lewo" to "Molenstraat", splitInstruction("Skręć w lewo na Molenstraat"))
        assertEquals(null to "Skręć w lewo", splitInstruction("Skręć w lewo"))
    }

    @Test fun rampKind_onlyExitIsRamp() {
        assertEquals(1, rampKind("Zjedź zjazdem na A2 › Utrecht"))
        assertEquals(0, rampKind(RouteApi.ENTRY_LEAD + " na A2"))
        assertEquals(0, rampKind("Skręć w prawo"))
        assertEquals(0, rampKind(null))
    }
}
