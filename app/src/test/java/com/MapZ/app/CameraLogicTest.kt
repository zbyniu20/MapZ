package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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

    @Test fun autoReturn_navigation_never() {
        val idle = CameraReturn.IDLE_MS
        assertFalse(CameraReturn.due(true, 3_000, idle, 800.0, 50))
        assertFalse(CameraReturn.due(true, 60_000, idle, 800.0, 50))  // sama bezczynność nie cofa mapy w nawigacji
        assertFalse(CameraReturn.due(true, 500, idle, 20.0, 50))      // nawet tuż przed manewrem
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

    /** Punkt w metrach od początku układu: x na wschód, y na północ (szerokość ok. 52°). */
    private fun m(x: Double, y: Double) = GeoPoint(52.0 + y / 111_320.0, 5.0 + x / (111_320.0 * Math.cos(Math.toRadians(52.0))))

    /** Dojazd z południa na północ (wjazd na rondo w (0,0)), zjazd w punkcie [exit] i dalej drogą w kierunku [after]. */
    private fun roundaboutRoute(exit: Pair<Double, Double>, after: Pair<Double, Double>): List<GeoPoint> = listOf(
        m(0.0, -40.0), m(0.0, -20.0), m(0.0, 0.0),                       // dojazd, start = 2
        m(exit.first / 2, exit.second / 2),                              // pierścień
        m(exit.first, exit.second),                                      // zjazd, end = 4
        m(exit.first + after.first, exit.second + after.second),
        m(exit.first + 2 * after.first, exit.second + 2 * after.second)
    )

    private fun dirOf(exit: Pair<Double, Double>, after: Pair<Double, Double>): Int {
        val t = Roundabout.turnDeg(roundaboutRoute(exit, after), 2, 4)
        assertNotNull(t)
        return Roundabout.directionOf(t!!)
    }

    @Test fun roundabout_directionFromGeometry() {
        assertEquals(Roundabout.DIR_RIGHT, dirOf(12.0 to 0.0, 20.0 to 0.0))
        assertEquals(Roundabout.DIR_STRAIGHT, dirOf(0.0 to 25.0, 0.0 to 20.0))
        assertEquals(Roundabout.DIR_LEFT, dirOf(-12.0 to 0.0, -20.0 to 0.0))
        // Rondo wielkoramienne: zjazd „prawie prosto” (ok. 25° w prawo) to wciąż prosto
        assertEquals(Roundabout.DIR_STRAIGHT, dirOf(10.0 to 25.0, 9.0 to 20.0))
    }

    /**
     * Rondo o promieniu [r] m: wjazd z południa (0,0) kursem na północ, obieg przeciwnie do ruchu wskazówek, zjazd po obrocie
     * o [sweep]° i prosta droga w głąb przez 80 m. Punkty co ok. 4 m, jak w gęstej trasie z serwera.
     */
    private fun ringRoute(r: Double, sweep: Int): List<GeoPoint> {
        val pts = mutableListOf(m(0.0, -60.0), m(0.0, -40.0), m(0.0, -20.0), m(0.0, 0.0))   // start = 3
        val steps = Math.ceil(Math.toRadians(sweep.toDouble()) * r / 4.0).toInt()
        for (k in 1..steps) {
            val th = Math.toRadians(-90.0 + sweep * k / steps.toDouble())
            pts += m(r * Math.cos(th), r + r * Math.sin(th))
        }
        val th = Math.toRadians(-90.0 + sweep)
        val cx = r * Math.cos(th); val cy = r + r * Math.sin(th)
        // Droga zjazdowa idzie promieniście od środka ronda
        for (d in 4..80 step 4) pts += m(cx + Math.cos(th) * d, cy + Math.sin(th) * d)
        return pts
    }

    @Test fun roundabout_directionIndependentOfRingRadius() {
        for (r in listOf(15.0, 25.0, 40.0, 60.0)) {
            for ((sweep, want) in listOf(90 to Roundabout.DIR_RIGHT, 180 to Roundabout.DIR_STRAIGHT, 270 to Roundabout.DIR_LEFT)) {
                val pts = ringRoute(r, sweep)
                val t = Roundabout.turnDeg(pts, 3, pts.size - 1)
                assertNotNull("R=$r sweep=$sweep", t)
                assertEquals("R=$r sweep=$sweep turn=$t", want, Roundabout.directionOf(t!!))
            }
        }
    }

    @Test fun roundabout_uncertainGeometryTrustsServerExitNumber() {
        // Skręt ok. 50° leży tuż za granicą „prosto”: przy numerze zjazdu 2 (prosto) ufamy numerowi
        assertEquals(Roundabout.DIR_STRAIGHT, Roundabout.resolveDirection(50.0, 2))
        // Wyraźna sprzeczność (geometria 90° w prawo, numer 2): rozstrzyga geometria, jak dotąd (przypadek Verlaat)
        assertEquals(Roundabout.DIR_RIGHT, Roundabout.resolveDirection(90.0, 2))
        // Bez numeru decyduje geometria; bez geometrii numer
        assertEquals(Roundabout.DIR_RIGHT, Roundabout.resolveDirection(50.0, 0))
        assertEquals(Roundabout.DIR_STRAIGHT, Roundabout.resolveDirection(null, 2))
        assertNull(Roundabout.resolveDirection(null, 0))
    }

    @Test fun roundabout_turnNullWithoutPointsOnBothSides() {
        val pts = roundaboutRoute(0.0 to 25.0, 0.0 to 20.0)
        assertNull(Roundabout.turnDeg(pts, 0, 4))                        // brak dojazdu przed startem
        assertNull(Roundabout.turnDeg(pts.take(5), 2, 4))                // trasa kończy się na zjeździe: brak drogi za nim
        assertNull(Roundabout.turnDeg(pts, 4, 2))
    }

    /**
     * Instrukcja ronda z serwera sięga do następnego manewru (w prawdziwej odpowiedzi 460 m i 2519 m), a pierścień ma ok. 20 m.
     * Kierunek ma wyjść ze zjazdu z pierścienia, a nie z dalszego skrętu za rondem.
     */
    @Test fun roundabout_instructionRunningPastTheRing_usesRingExit() {
        val pts = listOf(
            m(0.0, -40.0), m(0.0, -20.0), m(0.0, 0.0),                   // dojazd, start = 2
            m(6.0, 6.0), m(12.0, 0.0),                                    // pierścień, zjazd w prawo (ok. 20 m łuku)
            m(112.0, 0.0), m(212.0, 0.0), m(312.0, 0.0), m(412.0, 0.0), m(512.0, 0.0),   // 500 m prosto na wschód
            m(512.0, 100.0)                                               // dopiero tu skręt w lewo: koniec instrukcji ronda
        )
        val t = Roundabout.turnDeg(pts, 2, pts.size - 1)
        assertNotNull(t)
        assertEquals(Roundabout.DIR_RIGHT, Roundabout.directionOf(t!!))
    }

    @Test fun roundabout_turnAngleFromServer_calibratedOnRealResponse() {
        // Prawdziwa odpowiedź: 1. zjazd −1,58 rad (w prawo), 2. zjazd −3,29 rad (prosto); skręt geometryczny wyszedł ok. +87° i −5°
        assertEquals(89.5, Roundabout.turnDegFromRingAngle(-1.58), 0.1)
        assertEquals(-8.5, Roundabout.turnDegFromRingAngle(-3.29), 0.1)
        assertEquals(Roundabout.DIR_RIGHT, Roundabout.directionOf(Roundabout.turnDegFromRingAngle(-1.58)))
        assertEquals(Roundabout.DIR_STRAIGHT, Roundabout.directionOf(Roundabout.turnDegFromRingAngle(-3.29)))
        assertEquals(Roundabout.DIR_LEFT, Roundabout.directionOf(Roundabout.turnDegFromRingAngle(-4.71)))
        // Rondo wieloramienne: obrót o 216° (3. zjazd z 5) to nadal prosto, nie w lewo jak z numeru
        assertEquals(Roundabout.DIR_STRAIGHT, Roundabout.directionOf(Roundabout.turnDegFromRingAngle(Math.toRadians(-216.0))))
        // Ruch lewostronny (obrót zgodnie ze wskazówkami): lustrzanie
        assertEquals(Roundabout.DIR_LEFT, Roundabout.directionOf(Roundabout.turnDegFromRingAngle(1.58)))
    }

    @Test fun roundabout_leadKeepsNumberOnlyWhenItMatchesGeometry() {
        // Zwykłe rondo czteroramienne: numer zgodny z geometrią, tekst jak dotąd
        assertEquals("Na rondzie wybierz 1. zjazd", Roundabout.lead(1, Roundabout.DIR_RIGHT))
        assertEquals("Na rondzie wybierz 2. zjazd", Roundabout.lead(2, Roundabout.DIR_STRAIGHT))
        assertEquals("Na rondzie wybierz 3. zjazd", Roundabout.lead(3, Roundabout.DIR_LEFT))
        // Verlaat: serwer podał 1, a trasa idzie na wprost
        assertEquals(Roundabout.LEAD_STRAIGHT, Roundabout.lead(1, Roundabout.DIR_STRAIGHT))
        assertEquals(Roundabout.LEAD_RIGHT, Roundabout.lead(2, Roundabout.DIR_RIGHT))
        assertEquals(Roundabout.LEAD_LEFT, Roundabout.lead(2, Roundabout.DIR_LEFT))
        // Rondo 6-ramienne: 3. zjazd to prosto, nie w lewo
        assertEquals(Roundabout.LEAD_STRAIGHT, Roundabout.lead(3, Roundabout.DIR_STRAIGHT))
        // Rondo 5+ ramion: 4. zjazd w lewo zgadza się z geometrią (tak jak 288° na ikonie)
        assertEquals("Na rondzie wybierz 4. zjazd", Roundabout.lead(4, Roundabout.DIR_LEFT))
        // Bez geometrii: jak przed zmianą
        assertEquals("Na rondzie wybierz 2. zjazd", Roundabout.lead(2, null))
        assertEquals("Wjedź na rondo", Roundabout.lead(0, null))
        // Znamy kierunek, nie mamy numeru
        assertEquals(Roundabout.LEAD_STRAIGHT, Roundabout.lead(0, Roundabout.DIR_STRAIGHT))
    }

    @Test fun roundabout_directionRoundTripsThroughLead() {
        assertEquals(Roundabout.DIR_RIGHT, Roundabout.directionFromLead(Roundabout.LEAD_RIGHT))
        assertEquals(Roundabout.DIR_STRAIGHT, Roundabout.directionFromLead(Roundabout.LEAD_STRAIGHT))
        assertEquals(Roundabout.DIR_LEFT, Roundabout.directionFromLead(Roundabout.LEAD_LEFT))
        assertEquals(0, Roundabout.directionFromLead("Na rondzie wybierz 2. zjazd"))
        assertEquals(0, Roundabout.directionFromLead(null))
        // Z ulicą po „ na ” polecenie wciąż się rozpoznaje po parsowaniu karty
        assertEquals(Roundabout.DIR_STRAIGHT, Roundabout.directionFromLead(parseInstruction(Roundabout.LEAD_STRAIGHT + " na Dorpsstraat").lead))
    }
}
