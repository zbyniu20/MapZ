package com.MapZ.app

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

    // --- roadClassZoom / laneJunctionZoom ---

    @Test fun roadClassZoom_fasterRoadMeansFurther() {
        val city = roadClassZoom(50, 50, 5000.0)
        val rural = roadClassZoom(80, 80, 5000.0)
        val motorway = roadClassZoom(120, 120, 5000.0)
        assertTrue(city > rural && rural > motorway)
        assertEquals(17.2, city, 1e-9)
        assertEquals(15.0, motorway, 1e-9)
    }

    @Test fun roadClassZoom_standstill_isCloser() {
        assertEquals(17.5, roadClassZoom(0, 50, 5000.0), 1e-9)
    }

    @Test fun roadClassZoom_rightBeforeManeuver_zoomsIn() {
        assertEquals(18.0, roadClassZoom(120, 120, 50.0), 1e-9)
        assertTrue(roadClassZoom(120, 120, 250.0) > roadClassZoom(120, 120, 800.0))
    }

    @Test fun roundaboutZoomCap_neverExceedsCap_phoneAndCar() {
        val cap = NavTuning.ROUNDABOUT_ZOOM_CAP
        val wrongLane = listOf(Lane("↑", true), Lane("→", false))
        for (speed in listOf(0, 30, 50, 90)) {
            for (toNext in listOf(20.0, 80.0, 150.0, 250.0, 400.0)) {
                val cruise = roadClassZoom(speed, null, Double.MAX_VALUE)
                // Telefon: PhoneZoom.approach + pasy; auto: roadClassZoom z odległością do manewru + pasy
                val phone = roundaboutZoomCap(laneJunctionZoom(PhoneZoom.approach(cruise, speed, toNext, Double.MAX_VALUE, false), wrongLane, toNext), Sign.ROUNDABOUT)
                val car = roundaboutZoomCap(laneJunctionZoom(roadClassZoom(speed, null, toNext), wrongLane, toNext), Sign.ROUNDABOUT)
                assertTrue("telefon v=$speed d=$toNext zoom=$phone", phone <= cap + 1e-9)
                assertTrue("auto v=$speed d=$toNext zoom=$car", car <= cap + 1e-9)
            }
        }
        // Inne manewry bez zmian; sufit nie przybliża
        assertEquals(18.9, roundaboutZoomCap(18.9, Sign.LEFT), 1e-9)
        assertEquals(16.0, roundaboutZoomCap(16.0, Sign.ROUNDABOUT), 1e-9)
        assertEquals(18.9, roundaboutZoomCap(18.9, null), 1e-9)
    }

    @Test fun laneJunctionZoom_onlyWithLanesAndCloseToManeuver() {
        val lanes = listOf(Lane("↑", true), Lane("↱", false))
        assertEquals(16.0, laneJunctionZoom(16.0, null, 100.0), 1e-9)          // brak pasów
        assertEquals(16.0, laneJunctionZoom(16.0, lanes, 400.0), 1e-9)         // za daleko
        assertEquals(18.9, laneJunctionZoom(16.0, lanes, 150.0), 1e-9)         // w pełni
        assertEquals(17.45, laneJunctionZoom(16.0, lanes, 225.0), 1e-9)        // w połowie
        assertEquals(18.95, laneJunctionZoom(18.95, lanes, 100.0), 1e-9)       // nigdy nie oddala
        assertEquals(16.0, laneJunctionZoom(16.0, listOf(Lane("↑", true), Lane("↑", true)), 100.0), 1e-9) // wszystkie pasy pasują: bez zbliżenia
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

    @Test fun rampZoomCap_limitsOnlyHighwayEntryAndExit() {
        val cap = NavTuning.RAMP_ZOOM_CAP
        assertEquals(cap, rampZoomCap(19.0, RouteApi.ENTRY_LEAD + " na A7 › Hoorn"), 1e-9)
        assertEquals(cap, rampZoomCap(19.0, "Zjedź zjazdem na A7"), 1e-9)
        // niżej niż sufit: bez zmian
        assertEquals(15.0, rampZoomCap(15.0, RouteApi.ENTRY_LEAD + " na A7"), 1e-9)
        // zwykły skręt i brak tekstu: bez sufitu
        assertEquals(19.0, rampZoomCap(19.0, "Skręć w prawo na Havenweg"), 1e-9)
        assertEquals(19.0, rampZoomCap(19.0, null), 1e-9)
    }
}
