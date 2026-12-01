package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Testy silnika nawigacji: geometria, postęp po trasie, zjechanie z trasy, wykrywanie zakrętów. */
class NavigationEngineTest {

    private val lat0 = 52.0
    private val lon0 = 5.0
    private val mPerDegLat = 111_195.0
    private val mPerDegLon = 111_195.0 * cos(Math.toRadians(52.0))

    /** Punkt w metrach od początku układu: x = na wschód, y = na północ. */
    private fun p(xM: Double, yM: Double) = GeoPoint(lat0 + yM / mPerDegLat, lon0 + xM / mPerDegLon)

    /** Prosta trasa na północ, [lengthM] metrów, punkt co 100 m. */
    private fun straight(lengthM: Int, instructions: List<Instruction> = emptyList()): RouteResult {
        val pts = (0..lengthM / 100).map { p(0.0, it * 100.0) }
        return RouteResult(pts, lengthM.toDouble(), 60_000, instructions)
    }

    // --- Geo ---

    @Test fun distance_oneDegreeOfLatitude_isAbout111km() {
        val d = Geo.distance(GeoPoint(52.0, 5.0), GeoPoint(53.0, 5.0))
        assertEquals(111_195.0, d, 300.0)
    }

    @Test fun distance_samePoint_isZero() {
        assertEquals(0.0, Geo.distance(GeoPoint(52.0, 5.0), GeoPoint(52.0, 5.0)), 0.001)
    }

    @Test fun bearing_cardinalDirections() {
        val a = GeoPoint(52.0, 5.0)
        assertEquals(0.0, Geo.bearing(a, GeoPoint(52.01, 5.0)), 0.5)
        assertEquals(90.0, Geo.bearing(a, GeoPoint(52.0, 5.01)), 0.5)
        assertEquals(180.0, Geo.bearing(a, GeoPoint(51.99, 5.0)), 0.5)
        assertEquals(270.0, Geo.bearing(a, GeoPoint(52.0, 4.99)), 0.5)
    }

    @Test fun projectOnSegment_middleAndOffset() {
        val a = p(0.0, 0.0)
        val b = p(0.0, 100.0)
        val (t, d) = Geo.projectOnSegment(p(20.0, 50.0), a, b)
        assertEquals(0.5, t, 0.01)
        assertEquals(20.0, d, 0.5)
    }

    @Test fun projectOnSegment_beyondEnd_isClampedToEnd() {
        val a = p(0.0, 0.0)
        val b = p(0.0, 100.0)
        val (t, d) = Geo.projectOnSegment(p(0.0, 150.0), a, b)
        assertEquals(1.0, t, 1e-9)
        assertEquals(50.0, d, 0.5)
    }

    @Test fun projectOnSegment_zeroLengthSegment_doesNotCrash() {
        val a = p(0.0, 0.0)
        val (t, d) = Geo.projectOnSegment(p(10.0, 0.0), a, a)
        assertEquals(0.0, t, 1e-9)
        assertEquals(10.0, d, 0.5)
    }

    // --- NavigationEngine: postęp ---

    @Test fun update_atStart_remainingIsWholeRoute() {
        val e = NavigationEngine(straight(1000))
        val pr = e.update(p(0.0, 0.0))
        assertEquals(e.totalM, pr.remainingM, 1.0)
        assertEquals(0.0, pr.alongM, 1.0)
        assertTrue(pr.distanceToRouteM < 1.0)
        assertTrue(!pr.arrived)
    }

    @Test fun update_nearEnd_isArrived() {
        val e = NavigationEngine(straight(1000))
        assertTrue(e.update(p(0.0, 990.0)).arrived)
        assertTrue(!e.update(p(0.0, 900.0)).arrived)
    }

    @Test fun update_offRoute_reportsDistanceToRoute() {
        val e = NavigationEngine(straight(1000))
        val pr = e.update(p(300.0, 500.0))
        assertEquals(300.0, pr.distanceToRouteM, 3.0)
    }

    @Test fun update_nextInstructionSkipsContinue() {
        val ins = listOf(
            Instruction("Jedź prosto", Sign.CONTINUE, 400.0, 2),
            Instruction("Skręć w prawo na Dorpsstraat", Sign.RIGHT, 600.0, 5),
            Instruction("Cel", Sign.FINISH, 0.0, 10)
        )
        val e = NavigationEngine(straight(1000, ins))
        val pr = e.update(p(0.0, 100.0))
        assertEquals(Sign.RIGHT, pr.nextInstruction?.sign)
        assertEquals(400.0, pr.distanceToNextM, 3.0)
    }

    @Test fun update_afterPassingManeuver_nextIsFollowing() {
        val ins = listOf(
            Instruction("Skręć w prawo", Sign.RIGHT, 600.0, 5),
            Instruction("Cel", Sign.FINISH, 0.0, 10)
        )
        val e = NavigationEngine(straight(1000, ins))
        val pr = e.update(p(0.0, 700.0))
        assertEquals(Sign.FINISH, pr.nextInstruction?.sign)
    }

    @Test fun update_thenInstruction_onlyWhenCloseTogether() {
        val close = listOf(
            Instruction("Skręć w lewo", Sign.LEFT, 100.0, 3),
            Instruction("Skręć w prawo", Sign.RIGHT, 100.0, 5),
            Instruction("Cel", Sign.FINISH, 0.0, 10)
        )
        val prClose = NavigationEngine(straight(1000, close)).update(p(0.0, 0.0))
        assertEquals(Sign.RIGHT, prClose.thenInstruction?.sign)
        assertEquals(200.0, prClose.thenDistanceM, 3.0)

        // odstęp 2400 m > 1500 m, więc „Potem…” nie ma
        val longPts = (0..30).map { p(0.0, it * 100.0) }
        val longRoute = RouteResult(
            longPts, 3000.0, 60_000, listOf(
                Instruction("Skręć w lewo", Sign.LEFT, 100.0, 1),
                Instruction("Skręć w prawo", Sign.RIGHT, 100.0, 25),
                Instruction("Cel", Sign.FINISH, 0.0, 30)
            )
        )
        assertNull(NavigationEngine(longRoute).update(p(0.0, 0.0)).thenInstruction)
    }

    @Test fun update_viaPoint_reportsStopDistance() {
        val ins = listOf(
            Instruction("Punkt pośredni", Sign.VIA_REACHED, 0.0, 4),
            Instruction("Cel", Sign.FINISH, 0.0, 10)
        )
        val pr = NavigationEngine(straight(1000, ins)).update(p(0.0, 100.0))
        assertEquals(300.0, pr.stopDistanceM ?: -1.0, 3.0)
        assertEquals(4, pr.stopPointIndex)
        assertTrue(pr.stopTimeMs > 0)
    }

    @Test fun update_remainingTimeScalesWithDistance() {
        val e = NavigationEngine(straight(1000))
        val half = e.update(p(0.0, 500.0)).remainingTimeMs
        assertEquals(30_000.0, half.toDouble(), 1500.0)
    }

    @Test fun update_speedLimit_comesFromInterval() {
        val r = straight(1000).copy(speedLimits = listOf(SpeedInterval(0, 5, 50), SpeedInterval(5, 10, 80)))
        val e = NavigationEngine(r)
        assertEquals(50, e.update(p(0.0, 100.0)).speedLimitKmh)
        assertEquals(80, e.update(p(0.0, 700.0)).speedLimitKmh)
        assertEquals(80.0, e.limitAt(900.0) ?: -1.0, 0.0)
    }

    @Test fun update_emptyRoute_isNotArrivedAndDoesNotCrash() {
        val e = NavigationEngine(RouteResult(emptyList(), 0.0, 0, emptyList()))
        val pr = e.update(p(0.0, 0.0))
        assertFalse(pr.arrived)   // brak trasy to nie cel
    }

    @Test fun update_singlePointRoute_doesNotCrash() {
        val e = NavigationEngine(RouteResult(listOf(p(0.0, 0.0)), 0.0, 0, emptyList()))
        assertFalse(e.update(p(0.0, 0.0)).arrived)
    }

    // --- czas z instrukcji (interpolacja po dystansie) ---

    @Test fun update_remainingTime_usesInstructionTimes() {
        // 1000 m: pierwsze 200 m zajmuje 60 s (miasto), kolejne 800 m tylko 40 s (autostrada); proporcja dystansu dałaby 20 s po 200 m
        val ins = listOf(
            Instruction("Jedź prosto", Sign.CONTINUE, 200.0, 0, timeMs = 60_000),
            Instruction("Skręć w prawo", Sign.RIGHT, 800.0, 2, timeMs = 40_000),
            Instruction("Cel", Sign.FINISH, 0.0, 10, timeMs = 0)
        )
        val e = NavigationEngine(straight(1000, ins).copy(timeMs = 100_000), computeCurves = false)
        assertEquals(100_000.0, e.update(p(0.0, 0.0)).remainingTimeMs.toDouble(), 500.0)
        assertEquals(40_000.0, e.update(p(0.0, 200.0)).remainingTimeMs.toDouble(), 1500.0)
        assertEquals(20_000.0, e.update(p(0.0, 600.0)).remainingTimeMs.toDouble(), 1500.0)
    }

    @Test fun update_shortRemainder_isNeverTruncatedToZero() {
        // 90 m do celu przy planie 1 s: dolna granica 110 km/h to ok. 2,9 s (a nie 2 s po obcięciu do pełnych sekund)
        val e = NavigationEngine(straight(1000).copy(timeMs = 10_000), computeCurves = false)
        val t = e.update(p(0.0, 910.0)).remainingTimeMs
        assertTrue("czas $t", t >= 2_900)
    }

    @Test fun routeOverlapShare_identicalAndDifferentRoutes() {
        val a = straight(2000)
        assertEquals(1.0, routeOverlapShare(a, straight(2000)), 0.01)
        val far = RouteResult((0..20).map { p(500.0, it * 100.0) }, 2000.0, 60_000, emptyList())
        assertEquals(0.0, routeOverlapShare(a, far), 0.01)
    }

    @Test fun routeOverlapShare_reversedDirection_isNotOverlap() {
        val a = straight(2000)
        val back = RouteResult(a.points.reversed(), 2000.0, 60_000, emptyList())
        assertEquals(0.0, routeOverlapShare(a, back), 0.05)
    }

    // --- kierunek jazdy przy trasie tam i z powrotem ---

    @Test fun update_outAndBackRoute_headingPicksCorrectLeg() {
        // 1 km na północ po x=0, potem 1 km na południe po x=20 m. Punkt pośrodku (x=10) jest tak samo blisko obu odcinków.
        val pts = (0..10).map { p(0.0, it * 100.0) } + (10 downTo 0).map { p(20.0, it * 100.0) }
        val e = NavigationEngine(RouteResult(pts, 2000.0, 120_000, emptyList()), computeCurves = false)
        val mid = p(10.0, 500.0)

        val out = e.update(mid, heading = 0.0)
        assertTrue("jadąc na północ powinniśmy być na odcinku w tamtą stronę, a jest along=${out.alongM}", out.alongM < 1000.0)

        val e2 = NavigationEngine(RouteResult(pts, 2000.0, 120_000, emptyList()), computeCurves = false)
        val back = e2.update(mid, heading = 180.0)
        assertTrue("jadąc na południe powinniśmy być na odcinku powrotnym, a jest along=${back.alongM}", back.alongM > 1000.0)
    }

    // --- pointAlong / bearingAlong / segment ---

    @Test fun pointAlong_isClampedAndInterpolated() {
        val e = NavigationEngine(straight(1000))
        assertEquals(0.0, Geo.distance(e.pointAlong(-50.0), p(0.0, 0.0)), 0.5)
        assertEquals(0.0, Geo.distance(e.pointAlong(5000.0), p(0.0, 1000.0)), 0.5)
        assertEquals(0.0, Geo.distance(e.pointAlong(250.0), p(0.0, 250.0)), 0.5)
    }

    @Test fun bearingAlong_straightNorth() {
        assertEquals(0.0, NavigationEngine(straight(1000)).bearingAlong(300.0), 0.5)
    }

    @Test fun segment_reversedRange_isEmpty() {
        val e = NavigationEngine(straight(1000))
        assertTrue(e.segment(500.0, 400.0).isEmpty())
        assertTrue(e.segment(100.0, 300.0).size >= 3)
    }

    @Test fun alongOfIndex_matchesCumulativeDistance() {
        val e = NavigationEngine(straight(1000))
        assertEquals(500.0, e.alongOfIndex(5), 2.0)
        assertEquals(e.totalM, e.alongOfIndex(999), 0.001)   // poza zakresem: ostatni punkt
    }

    // --- wykrywanie zakrętów ---

    /** Trasa: 200 m na północ, ćwierć okręgu o promieniu [radius] w prawo, potem 200 m na wschód. */
    private fun routeWithArc(radius: Double, instructions: (Int) -> List<Instruction> = { emptyList() }): RouteResult {
        val pts = mutableListOf<GeoPoint>()
        for (y in 0..200 step 10) pts.add(p(0.0, y.toDouble()))
        val steps = 30
        for (k in 1..steps) {
            val th = (PI / 2) * k / steps
            pts.add(p(radius - radius * cos(th), 200.0 + radius * sin(th)))
        }
        val endX = radius
        for (x in 10..200 step 10) pts.add(p(endX + x, 200.0 + radius))
        return RouteResult(pts, 600.0, 60_000, instructions(200 / 10 + steps / 2))
    }

    @Test fun curves_straightRoute_hasNone() {
        assertTrue(NavigationEngine(straight(2000)).curves.isEmpty())
    }

    @Test fun curves_sharpRightBend_isDetected() {
        val e = NavigationEngine(routeWithArc(30.0))
        assertEquals(1, e.curves.size)
        val c = e.curves[0]
        assertEquals(1, c.direction)
        assertTrue("kąt łuku ${c.angleDeg}", c.angleDeg in 70.0..110.0)
        assertTrue("promień ${c.radiusM}", c.radiusM < 60.0)
        assertTrue(c.startAlongM in 100.0..230.0)
    }

    @Test fun curves_gentleBend_isIgnored() {
        assertTrue(NavigationEngine(routeWithArc(200.0)).curves.isEmpty())
    }

    @Test fun curves_atManeuver_isSuppressed() {
        val r = routeWithArc(30.0) { idx -> listOf(Instruction("Skręć w prawo", Sign.RIGHT, 200.0, idx)) }
        assertTrue(NavigationEngine(r).curves.isEmpty())
    }

    @Test fun curves_computeCurvesFalse_isEmpty() {
        assertTrue(NavigationEngine(routeWithArc(30.0), computeCurves = false).curves.isEmpty())
    }

    @Test fun update_nextCurve_isReportedWithin800m() {
        val e = NavigationEngine(routeWithArc(30.0))
        val pr = e.update(p(0.0, 50.0))
        assertNotNull(pr.nextCurve)
        assertTrue(pr.distanceToCurveM in 50.0..200.0)
    }

    @Test fun curveDescribe_wording() {
        assertEquals("ostry zakręt w lewo", Curve(0.0, 50.0, -1, 40.0, 90.0, false).describe())
        assertEquals("bardzo ostry zakręt w prawo", Curve(0.0, 50.0, 1, 20.0, 90.0, false).describe())
        assertEquals("zacieśniający się zakręt w prawo", Curve(0.0, 50.0, 1, 20.0, 90.0, true).describe())
    }

    // --- Sign ---

    @Test fun signArrow_coversAllKnownSigns() {
        assertEquals("⬅", Sign.arrow(Sign.LEFT))
        assertEquals("➡", Sign.arrow(Sign.RIGHT))
        assertEquals("⟳", Sign.arrow(Sign.ROUNDABOUT))
        assertEquals("🏁", Sign.arrow(Sign.FINISH))
        assertEquals("⬆", Sign.arrow(12345))
    }
}
