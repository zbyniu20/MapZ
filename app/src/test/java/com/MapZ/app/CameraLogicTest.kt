package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Testy czystej logiki kamery, znacznika i porównania tras ([CameraLogic.kt]). */
class CameraLogicTest {

    // --- tryb śledzenia ---

    @Test fun followMode_cycle() {
        assertEquals(FollowMode.NORTH_UP, FollowMode.OFF.next())
        assertEquals(FollowMode.HEADING, FollowMode.NORTH_UP.next())
        assertEquals(FollowMode.NORTH_UP, FollowMode.HEADING.next())
        assertEquals(FollowMode.HEADING, FollowMode.NORTH_UP.toggleCompass())
        assertEquals(FollowMode.NORTH_UP, FollowMode.HEADING.toggleCompass())
        assertEquals(FollowMode.NORTH_UP, FollowMode.OFF.toggleCompass())
        assertEquals(FollowMode.HEADING, FollowMode.forNavigation(false))
        assertEquals(FollowMode.NORTH_UP, FollowMode.forNavigation(true))
        assertFalse(FollowMode.OFF.tracking)
    }

    // --- automatyczny powrót kamery ---

    @Test fun autoReturn_navigation_idleOrNearManeuver() {
        val idle = CameraReturn.IDLE_MS
        assertFalse(CameraReturn.due(true, 3_000, idle, 800.0, 50))
        assertTrue(CameraReturn.due(true, 8_000, idle, 800.0, 50))
        assertTrue(CameraReturn.due(true, 500, idle, 149.0, 50))      // tuż przed manewrem: od razu
        assertFalse(CameraReturn.due(true, 500, idle, 150.0, 50))
    }

    @Test fun autoReturn_freeDrive_onlyWhileMoving() {
        val idle = CameraReturn.IDLE_MS
        assertFalse(CameraReturn.due(false, 20_000, idle, Double.MAX_VALUE, 0))   // zaparkowany: zostaw mapę
        assertTrue(CameraReturn.due(false, 9_000, idle, Double.MAX_VALUE, 30))
        assertFalse(CameraReturn.due(false, 2_000, idle, Double.MAX_VALUE, 30))
    }

    // --- zoom zależny od czasu do manewru ---

    @Test fun lead_isTimeBasedAboveMinimum() {
        assertEquals(200.0, PhoneZoom.leadM(30), 1e-9)               // wolno: stała
        assertEquals(200.0, PhoneZoom.leadM(null), 1e-9)
        assertEquals(1200.0 / 3.6, PhoneZoom.leadM(120), 1e-6)       // 120 km/h × 10 s
    }

    @Test fun approach_scalesWithSpeed() {
        val cruise = 15.0
        // Ta sama odległość 250 m: wolno jesteśmy już przy manewrze (z bliska), szybko jeszcze nie tak blisko
        val slow = PhoneZoom.approach(cruise, 40, 250.0, Double.MAX_VALUE, false)
        val fast = PhoneZoom.approach(cruise, 120, 250.0, Double.MAX_VALUE, false)
        assertTrue(fast > slow || fast == 18.0)      // szybciej = manewr za 7,5 s, wcześniej pełne przybliżenie
        assertEquals(18.0, PhoneZoom.approach(cruise, 120, 150.0, Double.MAX_VALUE, false), 1e-9)
        assertEquals(cruise, PhoneZoom.approach(cruise, 120, 5000.0, Double.MAX_VALUE, false), 1e-9)
    }

    @Test fun approach_curveOnlyWhenVerySharp() {
        val cruise = 16.0
        val plain = PhoneZoom.approach(cruise, 60, 5000.0, 100.0, false)
        val sharp = PhoneZoom.approach(cruise, 60, 5000.0, 100.0, true)
        assertEquals(cruise, plain, 1e-9)            // zwykły zakręt nie rusza zoomu
        assertTrue(sharp > cruise)                    // bardzo ostry tak
        // ...ale słabiej niż skrzyżowanie w tej samej odległości
        assertTrue(sharp < PhoneZoom.approach(cruise, 60, 100.0, Double.MAX_VALUE, false))
    }

    // --- asymetria zoomu ---

    @Test fun zoomFilter_zoomsInFasterThanOut() {
        val up = ZoomFilter().step(16.0, 17.0, 0.1, 0L) - 16.0
        val down = 17.0 - ZoomFilter().step(17.0, 16.0, 0.1, 0L)
        assertTrue(up > down)
    }

    @Test fun zoomFilter_holdsAfterManeuver() {
        val f = ZoomFilter()
        var z = f.step(17.0, 18.0, 0.1, 1_000)       // manewr: zoom manewrowy uzbraja podtrzymanie
        assertTrue(z > 17.0)
        z = 18.0
        // po manewrze cel spada do 16, ale przez 3 s zoom stoi
        assertEquals(18.0, f.step(z, 16.0, 0.1, 2_000), 1e-9)
        assertTrue(f.step(z, 16.0, 0.1, 4_500) < 18.0)   // po podtrzymaniu zaczyna się oddalać
    }

    // --- martwa strefa, histereza, sprężyna ---

    @Test fun deadZone_onlyAtStandstill() {
        assertTrue(FollowerMath.inDeadZone(0.3, 4.0, null))
        assertFalse(FollowerMath.inDeadZone(0.3, 6.0, null))              // dalej niż 5 m
        assertTrue(FollowerMath.inDeadZone(0.3, 8.0, 20f))                // accuracy/2 = 10 m
        assertFalse(FollowerMath.inDeadZone(2.0, 1.0, null))              // jedziemy
    }

    @Test fun extrapolation_hasHysteresis() {
        assertFalse(FollowerMath.extrapolationOn(false, 1.8))   // 6,5 km/h: jeszcze nie
        assertTrue(FollowerMath.extrapolationOn(false, 2.2))    // 7,9 km/h
        assertTrue(FollowerMath.extrapolationOn(true, 1.6))     // zostaje włączona (powyżej 5 km/h)
        assertFalse(FollowerMath.extrapolationOn(true, 1.2))
    }

    @Test fun stepAlong_neverGoesBackwardAndCapsSpeed() {
        // Cel „za” znacznikiem: prędkość spada do 0, ale pozycja nie cofa się
        var a = FollowerMath.Along(100.0, 10.0)
        repeat(200) { a = FollowerMath.stepAlong(a.s, a.v, 95.0, 0.0, 0.016, 3.5) }
        assertTrue(a.s >= 100.0)
        assertTrue(a.v >= 0.0)
        // Duży zaległy błąd (ale < 70 m): prędkość nie przekracza 3x prędkości
        val s = FollowerMath.stepAlong(0.0, 0.0, 60.0, 10.0, 0.5, 3.5)
        assertTrue(s.v <= FollowerMath.speedCap(10.0) + 1e-9)
    }

    @Test fun stepAlong_snapsOnLargeError() {
        val s = FollowerMath.stepAlong(0.0, 5.0, 500.0, 12.0, 0.016, 3.5)
        assertEquals(500.0, s.s, 1e-9)
        assertEquals(12.0, s.v, 1e-9)
    }

    @Test fun clampMagnitude_limitsVector() {
        val (x, y) = FollowerMath.clampMagnitude(30.0, 40.0, 5.0)
        assertEquals(5.0, Math.hypot(x, y), 1e-9)
        assertEquals(3.0, x, 1e-9)
        assertEquals(1.0 to 2.0, FollowerMath.clampMagnitude(1.0, 2.0, 5.0))
    }

    @Test fun buildings_followRealTiltWithHysteresis() {
        assertFalse(FollowerMath.buildingsOn(false, 8.0))
        assertTrue(FollowerMath.buildingsOn(false, 40.0))
        assertTrue(FollowerMath.buildingsOn(true, 8.0))   // histereza
        assertFalse(FollowerMath.buildingsOn(true, 3.0))
    }

    @Test fun accuracyRadius_scalesWithZoom() {
        assertEquals(0.0, FollowerMath.accuracyRadiusFactor(null, 52.0), 0.0)
        val k = FollowerMath.accuracyRadiusFactor(30f, 52.0)
        // 30 m przy zoomie 17 na 52°N: 78271,52 * cos(52°) / 2^17 = ok. 0,368 m/px, czyli ok. 81 px
        val px = k * Math.pow(2.0, 17.0)
        assertEquals(30.0 / (78271.52 * Math.cos(Math.toRadians(52.0)) / Math.pow(2.0, 17.0)), px, 1e-6)
        assertTrue(px in 70.0..95.0)
    }

    // --- geometria trasy ---

    private val line = (0..10).map { GeoPoint(52.0 + it * 0.001, 21.0) }   // ok. 1,1 km prosto na północ

    @Test fun slice_between() {
        val cum = RouteSlices.cumulative(line)
        val total = cum.last()
        val s = RouteSlices.slice(line, cum, 100.0, 300.0)
        assertTrue(s.size >= 2)
        assertEquals(200.0, Geo.distance(s.first(), s.last()), 1.0)
        assertTrue(RouteSlices.slice(line, cum, 300.0, 300.0).isEmpty())
        assertEquals(line.last(), RouteSlices.slice(line, cum, total - 50.0, total + 500.0).last())
    }

    @Test fun remaining_startsAtPosition() {
        val here = GeoPoint(52.0045, 21.0)
        val rest = RouteSlices.remaining(line, 500.0, here)
        assertEquals(here, rest.first())
        assertEquals(line.last(), rest.last())
        assertTrue(rest.size < line.size)
    }

    @Test fun offRoadTail_detectsDestinationAwayFromRoad() {
        assertTrue(RouteSlices.offRoadTail(GeoPoint(52.0, 21.0), GeoPoint(52.001, 21.0)))   // ok. 110 m
        assertFalse(RouteSlices.offRoadTail(GeoPoint(52.0, 21.0), GeoPoint(52.0001, 21.0))) // ok. 11 m
    }

    // --- porównanie tras ---

    @Test fun deltaText_formats() {
        assertEquals("+12 min · +8,5 km", RouteCompare.deltaText(12 * 60_000L, 8_500.0))
        assertEquals("+3 min", RouteCompare.deltaText(3 * 60_000L, 400.0))
        assertEquals("+40 km", RouteCompare.deltaText(10_000L, 40_000.0))
        assertEquals("−5 min · −2 km", RouteCompare.deltaText(-5 * 60_000L, -2_000.0))
        assertNull(RouteCompare.deltaText(10_000L, 300.0))
    }

    private fun route(vararg pts: GeoPoint) = RouteResult(pts.toList(), 1000.0, 60_000L, emptyList())

    @Test fun coverage_identicalAndDifferent() {
        val a = line
        val shifted = line.map { GeoPoint(it.lat, it.lon + 0.01) }       // ok. 690 m obok
        assertEquals(1.0, RouteCompare.coverage(a, a), 1e-9)
        assertEquals(0.0, RouteCompare.coverage(a, shifted), 1e-9)
    }

    @Test fun duplicates_detectedOnlyForNearlyIdentical() {
        val fastest = RouteResult(line, 1100.0, 100_000L, emptyList())
        val same = RouteResult(line.map { GeoPoint(it.lat, it.lon + 0.00005) }, 1100.0, 100_000L, emptyList())   // ok. 3 m obok
        val other = RouteResult(line.map { GeoPoint(it.lat, it.lon + 0.01) }, 1500.0, 140_000L, emptyList())
        val d = RouteCompare.duplicatesOf(mapOf("auto" to fastest, "kreta" to same, "bardzo" to other), "auto")
        assertEquals(setOf("kreta"), d)
    }

    // --- rondo ---

    @Test fun roundabout_exitAngles() {
        assertEquals(90.0, Roundabout.sweepDeg(1), 1e-9)
        assertEquals(180.0, Roundabout.sweepDeg(2), 1e-9)
        assertEquals(270.0, Roundabout.sweepDeg(3), 1e-9)
        assertEquals(288.0, Roundabout.sweepDeg(4), 1e-9)       // rondo pięcioramienne
        assertEquals(300.0, Roundabout.sweepDeg(5), 1e-9)
        assertEquals(0.0, Roundabout.iconAngleDeg(1), 1e-9)
        assertEquals(-90.0, Roundabout.iconAngleDeg(2), 1e-9)
        // Kąt rośnie monotonicznie z numerem zjazdu
        assertTrue((1..7).map { Roundabout.sweepDeg(it) }.zipWithNext().all { (a, b) -> b > a })
    }
}
