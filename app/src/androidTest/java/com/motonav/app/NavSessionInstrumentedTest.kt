package com.motonav.app

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.cos

/**
 * Test na prawdziwym telefonie: NavSession w trybie testowym (symulacja jazdy po trasie).
 * Wymaga włączonego w ustawieniach aplikacji „trybu testowego” (inaczej testy są pomijane).
 * Trasa ma jeden punkt docelowy, żeby nie dopisywać nic do historii tras w aplikacji.
 */
@RunWith(AndroidJUnit4::class)
class NavSessionInstrumentedTest {

    private val inst = InstrumentationRegistry.getInstrumentation()
    private val mPerDegLat = 111_195.0
    private val mPerDegLon = 111_195.0 * cos(Math.toRadians(52.9))

    private fun p(xM: Double, yM: Double) = GeoPoint(52.9 + yM / mPerDegLat, 5.0 + xM / mPerDegLon)

    private fun route(lengthM: Int = 600): RouteResult {
        val pts = (0..lengthM / 100).map { p(0.0, it * 100.0) }
        return RouteResult(
            pts, lengthM.toDouble(), 60_000,
            listOf(
                Instruction("Skręć w prawo na Testweg", Sign.RIGHT, 300.0, 3),
                Instruction("Cel", Sign.FINISH, 0.0, pts.size - 1)
            )
        )
    }

    private fun onMain(block: () -> Unit) = inst.runOnMainSync(block)

    private fun waitFor(timeoutMs: Long, cond: () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < end) {
            if (cond()) return true
            Thread.sleep(200)
        }
        return cond()
    }

    @Before fun setUp() {
        onMain { NavSession.init(inst.targetContext) }
        assumeTrue("Tryb testowy (symulacja) jest wyłączony w ustawieniach aplikacji", NavSession.state.value.simulate)
        onMain { NavSession.stop() }
    }

    @After fun tearDown() {
        onMain { NavSession.stop() }
    }

    private fun startRoute(r: RouteResult = route()) =
        onMain { NavSession.start(r, listOf(Waypoint(r.points.last(), "Test")), "auto") }

    @Test fun start_setsNavigatingAndProducesProgress() {
        startRoute()
        assertTrue(NavSession.state.value.navigating)
        assertTrue("brak postępu po 10 s", waitFor(10_000) { NavSession.state.value.progress != null })
        val pr = NavSession.state.value.progress!!
        assertTrue(pr.remainingM <= 600.0)
        assertNotNull(NavSession.state.value.route)
    }

    @Test fun simulation_reachesDestinationAndMarksArrived() {
        onMain { NavSession.setSimSpeed(200) }
        startRoute()
        assertTrue("brak dojazdu po 40 s", waitFor(40_000) { NavSession.state.value.arrived })
        val st = NavSession.state.value
        assertTrue(st.progress!!.remainingM < 30.0)
    }

    @Test fun simulation_progressMovesForward() {
        onMain { NavSession.setSimSpeed(100) }
        startRoute(route(2000))
        assertTrue(waitFor(10_000) { NavSession.state.value.progress != null })
        val first = NavSession.state.value.progress!!.alongM
        Thread.sleep(3_000)
        val later = NavSession.state.value.progress!!.alongM
        assertTrue("trasa nie posuwa się naprzód: $first -> $later", later > first + 20.0)
    }

    @Test fun stop_clearsNavigationState() {
        startRoute()
        assertTrue(waitFor(10_000) { NavSession.state.value.progress != null })
        onMain { NavSession.stop() }
        val st = NavSession.state.value
        assertFalse(st.navigating)
        assertFalse(st.arrived)
        assertNull(st.progress)
        assertNull(st.route)
    }

    @Test fun stop_haltsSimulation() {
        onMain { NavSession.setSimSpeed(100) }
        startRoute(route(2000))
        assertTrue(waitFor(10_000) { NavSession.state.value.progress != null })
        onMain { NavSession.stop() }
        Thread.sleep(2_500)
        assertNull("po stop() nie może pojawić się nowy postęp", NavSession.state.value.progress)
        assertFalse(NavSession.state.value.navigating)
    }

    @Test fun restart_resetsToNewRoute() {
        startRoute(route(600))
        assertTrue(waitFor(10_000) { NavSession.state.value.progress != null })
        val gen = NavSession.currentRouteGen()
        startRoute(route(1200))
        assertTrue(NavSession.currentRouteGen() > gen)
        assertEquals(1200.0, NavSession.state.value.route!!.distanceM, 0.1)
        assertFalse(NavSession.state.value.arrived)
    }

    @Test fun setSimSpeed_isClamped() {
        onMain { NavSession.setSimSpeed(5) }
        assertEquals(10, NavSession.state.value.simSpeedKmh)
        onMain { NavSession.setSimSpeed(500) }
        assertEquals(200, NavSession.state.value.simSpeedKmh)
        onMain { NavSession.setSimSpeed(60) }
        assertEquals(60, NavSession.state.value.simSpeedKmh)
    }

    @Test fun nextManeuver_isReportedFromRoute() {
        onMain { NavSession.setSimSpeed(30) }
        startRoute()
        assertTrue(waitFor(10_000) { NavSession.state.value.progress != null })
        val pr = NavSession.state.value.progress!!
        assertEquals(Sign.RIGHT, pr.nextInstruction?.sign)
        assertTrue(pr.distanceToNextM in 0.0..320.0)
    }

    @Test fun addStop_recalculatesRouteViaServer() {
        // Prawdziwe współrzędne (Alkmaar), bo przeliczenie trasy pyta serwer routingu
        val a = GeoPoint(52.6324, 4.7494)
        val b = GeoPoint(52.6324, 4.7494 + 0.012)   // ok. 800 m na wschód
        val r = RouteResult(listOf(a, b), 810.0, 90_000, listOf(Instruction("Cel", Sign.FINISH, 0.0, 1)))
        onMain { NavSession.setSimSpeed(10) }
        onMain { NavSession.start(r, listOf(Waypoint(b, "Test")), "auto") }
        assertTrue(waitFor(10_000) { NavSession.state.value.progress != null })
        val gen = NavSession.currentRouteGen()
        onMain { NavSession.addStop(GeoPoint(52.6324, 4.7494 + 0.008), "Test stop") }
        assertTrue("brak nowej trasy po 30 s", waitFor(30_000) { NavSession.currentRouteGen() > gen })
        assertTrue("przeliczanie nie kończy się", waitFor(10_000) { !NavSession.state.value.rerouting })
        assertNotNull(NavSession.state.value.route)
        assertEquals(2, NavSession.state.value.waypoints.size)
    }

    @Test fun clearMessage_removesMessage() {
        onMain { NavSession.clearMessage() }
        assertNull(NavSession.state.value.message)
    }
}
