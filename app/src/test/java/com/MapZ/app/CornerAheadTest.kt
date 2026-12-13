package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Testy wykrywania zakrętów do wstęgi w aucie: kierunek, ostrość, łączenie, szum, manewry. */
class CornerAheadTest {

    private val step = CurveProfile.STEP_M

    /** Siatka krzywizny ze znakiem: [totalM] metrów, w podanych łukach (od, do, k) krzywizna k, poza nimi 0. */
    private fun grid(totalM: Double, vararg arcs: Triple<Double, Double, Double>, noise: (Int) -> Double = { 0.0 }): List<SignedCurvePoint> =
        (0..(totalM / step).toInt()).map { i ->
            val s = i * step
            val base = arcs.firstOrNull { s >= it.first && s <= it.second }?.third ?: 0.0
            SignedCurvePoint(s, base + noise(i))
        }

    @Test fun leftArcGivesLeftCornerWithRightSeverity() {
        // R = 50 m, skręt 90° (długość ok. 80 m): klasa 4 (40-70 m)
        val c = CornerAhead.detect(grid(600.0, Triple(200.0, 280.0, 1.0 / 50.0)))
        assertEquals(1, c.size)
        assertTrue(c[0].left)
        assertEquals(4, c[0].severity)
        assertEquals(50.0, c[0].radiusM, 1.0)
        assertEquals(92.0, c[0].angleDeg, 12.0)
    }

    @Test fun rightArcGivesRightCorner() {
        val c = CornerAhead.detect(grid(600.0, Triple(200.0, 280.0, -1.0 / 30.0)))
        assertEquals(1, c.size)
        assertFalse(c[0].left)
        assertEquals(5, c[0].severity)   // R = 30 m: klasa 5 (25-40 m)
    }

    @Test fun severityThresholds() {
        assertEquals(6, CornerAhead.severityOf(24.9))
        assertEquals(5, CornerAhead.severityOf(25.0))
        assertEquals(5, CornerAhead.severityOf(39.9))
        assertEquals(4, CornerAhead.severityOf(40.0))
        assertEquals(3, CornerAhead.severityOf(70.0))
        assertEquals(2, CornerAhead.severityOf(120.0))
        assertEquals(1, CornerAhead.severityOf(200.0))
        assertEquals(0, CornerAhead.severityOf(350.0))
    }

    @Test fun straightRoadGivesNothing() {
        assertTrue(CornerAhead.detect(grid(1000.0)).isEmpty())
    }

    @Test fun gentleBendIsClassOneAndNotListed() {
        // R = 300 m na 300 m: klasa 1 nie trafia na listę
        assertTrue(CornerAhead.detect(grid(800.0, Triple(200.0, 500.0, 1.0 / 300.0))).isEmpty())
    }

    @Test fun smallDeflectionIsIgnored() {
        // Ostry, ale króciutki łuk (łącznie < 20°) to szum geometrii
        assertTrue(CornerAhead.detect(grid(400.0, Triple(200.0, 210.0, 1.0 / 60.0))).isEmpty())
    }

    @Test fun sBendGivesTwoCornersOppositeDirections() {
        val c = CornerAhead.detect(grid(600.0, Triple(200.0, 260.0, 1.0 / 45.0), Triple(270.0, 330.0, -1.0 / 45.0)))
        assertEquals(2, c.size)
        assertTrue(c[0].left)
        assertFalse(c[1].left)
        assertTrue(c[0].startM < c[1].startM)
    }

    @Test fun closeSameDirectionArcsAreMerged() {
        val c = CornerAhead.detect(grid(600.0, Triple(200.0, 250.0, 1.0 / 50.0), Triple(270.0, 320.0, 1.0 / 40.0)))
        assertEquals(1, c.size)
        assertEquals(40.0, c[0].radiusM, 1.0)   // najostrzejszy łuk wyznacza ostrość
    }

    @Test fun farSameDirectionArcsStaySeparate() {
        val c = CornerAhead.detect(grid(800.0, Triple(200.0, 250.0, 1.0 / 50.0), Triple(330.0, 380.0, 1.0 / 50.0)))
        assertEquals(2, c.size)
    }

    @Test fun cornerKeyIsStableWhenWindowSlides() {
        val total = 1500.0
        val all = grid(total, Triple(600.0, 680.0, 1.0 / 50.0))
        val a = CornerAhead.detect(all.filter { it.alongM in 200.0..1200.0 }).single()
        val b = CornerAhead.detect(all.filter { it.alongM in 330.0..1330.0 }).single()
        assertEquals(a.key, b.key)
        assertEquals(a.severity, b.severity)
    }

    @Test fun cornerCutByWindowStartIsSkipped() {
        // Okno zaczyna się w środku zakrętu: jego początek byłby przesunięty, więc go nie ma
        val all = grid(1000.0, Triple(300.0, 400.0, 1.0 / 50.0))
        assertTrue(CornerAhead.detect(all.filter { it.alongM >= 350.0 }).isEmpty())
    }

    @Test fun cornerTouchingWindowEndIsSkipped() {
        val all = grid(1000.0, Triple(300.0, 400.0, 1.0 / 50.0))
        assertTrue(CornerAhead.detect(all.filter { it.alongM <= 360.0 }).isEmpty())
    }

    @Test fun noiseAroundStraightDoesNotCreateCorners() {
        val c = CornerAhead.detect(grid(1000.0, noise = { i -> if (i % 2 == 0) 0.0015 else -0.0015 }))
        assertTrue(c.isEmpty())
    }

    @Test fun noiseInsideArcStillGivesOneCorner() {
        val c = CornerAhead.detect(grid(800.0, Triple(200.0, 400.0, 1.0 / 60.0), noise = { i -> if (i % 3 == 0) 0.004 else -0.004 }))
        assertEquals(1, c.size)
        assertEquals(1, c.count { it.left })
    }

    @Test fun hysteresisKeepsOneCornerWhenCurvatureDipsBelowEnter() {
        // 0,006 / 0,0025 na przemian: drugi odczyt jest poniżej progu wejścia, ale powyżej wyjścia
        val c = CornerAhead.detect(grid(600.0, Triple(200.0, 400.0, 0.006), noise = { i -> if (i % 2 == 0) 0.0 else -0.0035 }))
        assertEquals(1, c.size)
    }

    @Test fun junctionTurnIsDroppedWhenItIsAManeuver() {
        // Skręt o 90° na skrzyżowaniu wygląda jak łuk o R ok. 12 m (klasa 6), ale jest manewrem z karty
        val g = grid(600.0, Triple(300.0, 330.0, 1.0 / 12.0))
        assertEquals(1, CornerAhead.detect(g).size)
        assertTrue(CornerAhead.detect(g, listOf(315.0 to 30.0)).isEmpty())
    }

    @Test fun roundaboutUsesWiderMargin() {
        val g = grid(700.0, Triple(300.0, 340.0, 1.0 / 20.0))
        assertTrue(CornerAhead.detect(g, listOf(250.0 to 70.0)).isEmpty())   // manewr 50 m przed łukiem, margines 70 m
        assertEquals(1, CornerAhead.detect(g, listOf(250.0 to 30.0)).size)   // zwykły margines 30 m: nie sięga
    }

    @Test fun upcomingDropsCornerWhenDistanceReachesZeroAndAddsNext() {
        val corners = (1..6).map { Corner(it * 300.0, it * 300.0 + 60.0, true, 3, 80.0, 60.0) }
        assertEquals(listOf(300L, 600L, 900L, 1200L), CornerAhead.upcoming(corners, 0.0).map { it.key })
        // 10 m przed początkiem: jeszcze jest, 4 m przed (na ekranie „0 m”): już go nie ma, dochodzi następny
        assertEquals(300L, CornerAhead.upcoming(corners, 290.0).first().key)
        assertEquals(listOf(600L, 900L, 1200L, 1500L), CornerAhead.upcoming(corners, 296.0).map { it.key })
        // Wewnątrz zakrętu lista już pokazuje następne
        assertEquals(600L, CornerAhead.upcoming(corners, 330.0).first().key)
    }

    @Test fun upcomingRespectsHorizonAndMax() {
        val corners = listOf(
            Corner(100.0, 150.0, true, 3, 80.0, 40.0),
            Corner(6000.0, 6050.0, false, 6, 20.0, 90.0)
        )
        assertEquals(listOf(100L), CornerAhead.upcoming(corners, 0.0).map { it.key })   // drugi poza horyzontem 5 km
        // Z 1500 m pierwszy jest już minięty, a drugi (6000 m) mieści się w horyzoncie 5 km
        assertEquals(listOf(6000L), CornerAhead.upcoming(corners, 1500.0).map { it.key })
        // Limit liczby: 6 bliskich zakrętów daje najwyżej 4
        val many = (1..6).map { Corner(it * 100.0, it * 100.0 + 30.0, true, 3, 80.0, 40.0) }
        assertEquals(CornerAhead.MAX_SHOWN, CornerAhead.upcoming(many, 0.0).size)
    }

    // --- krzywizna ze znakiem z geometrii trasy ---

    private val lat0 = 52.0
    private val lon0 = 5.0
    private val mPerDegLat = 111_195.0
    private val mPerDegLon = 111_195.0 * cos(Math.toRadians(52.0))
    private fun p(x: Double, y: Double) = GeoPoint(lat0 + y / mPerDegLat, lon0 + x / mPerDegLon)

    /** Prosta 200 m na północ, potem łuk o promieniu [r] m i kącie [deg]: w lewo albo w prawo, potem znów prosta 200 m. */
    private fun arcRoute(r: Double, deg: Double, left: Boolean): NavigationEngine {
        val pts = ArrayList<GeoPoint>()
        for (y in 0..200 step 10) pts.add(p(0.0, y.toDouble()))
        val sgn = if (left) -1.0 else 1.0
        val cx = sgn * r
        var th = 2.0
        val end = Math.toRadians(deg)
        while (th / 180.0 * PI < end) {
            val a = th / 180.0 * PI
            pts.add(p(cx - sgn * r * cos(a), 200.0 + r * sin(a)))
            th += 2.0
        }
        val a = end
        val ex = cx - sgn * r * cos(a); val ey = 200.0 + r * sin(a)
        pts.add(p(ex, ey))
        for (d in 10..200 step 10) pts.add(p(ex + sgn * d * sin(a), ey + d * cos(a)))
        return NavigationEngine(RouteResult(pts, 1000.0, 60_000, emptyList()), computeCurves = false)
    }

    @Test fun signedCurvatureIsPositiveForLeftAndNegativeForRight() {
        val left = arcRoute(100.0, 90.0, left = true)
        val right = arcRoute(100.0, 90.0, left = false)
        val mid = 200.0 + PI * 100.0 / 4   // środek łuku
        assertEquals(0.01, CurveProfile.signedCurvatureAt(left, mid), 0.0006)
        assertEquals(-0.01, CurveProfile.signedCurvatureAt(right, mid), 0.0006)
        assertEquals(0.0, CurveProfile.signedCurvatureAt(left, 100.0), 1e-6)   // prosta przed łukiem
    }

    @Test fun signedCurvatureMatchesDirectionConventionOfDetectedCurves() {
        // Curve.direction: -1 = w lewo, +1 = w prawo; krzywizna ze znakiem: plus = w lewo
        val e = NavigationEngine(arcRoute(40.0, 120.0, left = true).route)
        val c = e.curves.firstOrNull()
        assertTrue("silnik wykrył zakręt", c != null)
        assertEquals(-1, c!!.direction)
        val mid = (c.startAlongM + c.endAlongM) / 2
        assertTrue(CurveProfile.signedCurvatureAt(e, mid) > 0.0)
    }

    @Test fun builtGridGivesLeftCornerForLeftArcRoute() {
        val e = arcRoute(50.0, 90.0, left = true)
        val corners = CornerAhead.detect(CurveProfile.buildSigned(e, 0.0, 600.0))
        assertEquals(1, corners.size)
        assertTrue(corners[0].left)
        assertTrue("ostrość 3-5 dla R = 50 m: ${corners[0].severity} (R=${corners[0].radiusM})", corners[0].severity in 3..5)
    }

    @Test fun singleSharpVertexOnSparseGeometryIsNotClassSix() {
        // Dwa odcinki po 200 m ze załamaniem 30° w jednym punkcie (rzadka geometria z serwera)
        val a = Math.toRadians(30.0)
        val pts = listOf(p(0.0, 0.0), p(0.0, 200.0), p(200.0 * sin(a), 200.0 + 200.0 * cos(a)), p(400.0 * sin(a), 200.0 + 400.0 * cos(a)))
        val e = NavigationEngine(RouteResult(pts, 600.0, 60_000, emptyList()), computeCurves = false)
        val corners = CornerAhead.detect(CurveProfile.buildSigned(e, 0.0, 600.0))
        assertTrue("załamanie 30° nie jest klasą 6: $corners", corners.all { it.severity < 6 })
    }
}
