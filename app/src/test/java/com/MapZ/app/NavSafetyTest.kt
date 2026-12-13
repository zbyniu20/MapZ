package com.MapZ.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class NavSafetyTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private val a = GeoPoint(52.93, 5.03)
    private val b = GeoPoint(52.91, 5.03)
    private fun route() = RouteResult(listOf(a, b), 2000.0, 120_000L, emptyList())

    // --- Dodatki trasy nie przechodzą na następną jazdę ---

    @Test
    fun withoutRouteExtras_clearsRoadHazardsFromPreviousRide() {
        val old = NavSession.State(
            navigating = true,
            roadHazards = listOf(RoadHazard(b, RoadHazardKind.LEVEL_CROSSING, 1500.0)),
            hazardText = "Przejazd kolejowy", trafficDelaySec = 120
        )
        val cleared = old.withoutRouteExtras()
        assertTrue(cleared.roadHazards.isEmpty())
        assertEquals(null, cleared.hazardText)
        assertEquals(0, cleared.trafficDelaySec)
    }

    @Test
    fun withoutRouteExtras_keepsRideIndependentFields() {
        val st = NavSession.State(navigating = true, location = a, recording = true)
        val cleared = st.withoutRouteExtras()
        assertEquals(a, cleared.location)
        assertTrue(cleared.recording)
        assertTrue(cleared.navigating)
    }

    // --- Wynik z tła trafia tylko do trasy, dla której go liczono ---

    @Test
    fun acceptsResultFor_sameRouteWhileNavigating() {
        val r = route()
        assertTrue(NavSession.State(navigating = true, route = r).acceptsResultFor(r))
    }

    @Test
    fun acceptsResultFor_rejectsOtherRouteEvenWithEqualContent() {
        val old = route()
        val current = route()   // ta sama treść, ale nowa trasa (np. po ponownym starcie)
        assertFalse(NavSession.State(navigating = true, route = current).acceptsResultFor(old))
    }

    @Test
    fun acceptsResultFor_rejectsAfterStop() {
        val r = route()
        assertFalse(NavSession.State(navigating = false, route = r).acceptsResultFor(r))
    }

    // --- Utrata sieci w trakcie przeliczania ---

    @Test
    fun offline_cancelsOnlyPlainActiveReroute() {
        assertTrue(shouldCancelRerouteWhenOffline(jobActive = true, plainReroute = true))
        assertFalse("przeliczanie z dodanym przystankiem zostaje",
            shouldCancelRerouteWhenOffline(jobActive = true, plainReroute = false))
        assertFalse(shouldCancelRerouteWhenOffline(jobActive = false, plainReroute = true))
    }

    // --- Wyjątek w zadaniu w tle nie zamyka aplikacji ---

    @Test
    fun crashSafeScope_reportsErrorAndKeepsWorking() {
        val errors = mutableListOf<Throwable>()
        val scope = crashSafeScope(Dispatchers.Unconfined) { errors.add(it) }
        scope.launch { throw IllegalStateException("błąd stacji paliw") }
        var secondRan = false
        scope.launch { secondRan = true }
        assertEquals(1, errors.size)
        assertEquals("błąd stacji paliw", errors.first().message)
        assertTrue("zakres działa dalej", scope.isActive)
        assertTrue("kolejne zadanie się wykonało", secondRan)
    }

    // --- Zapis przejazdu w całości albo wcale ---

    @Test
    fun writeTextAtomically_writesAndLeavesNoTempFile() {
        val dir = tmp.newFolder("rides")
        val target = File(dir, "1700000000000.json")
        writeTextAtomically(target, """{"id":"1700000000000"}""")
        assertEquals("""{"id":"1700000000000"}""", target.readText())
        assertFalse(File(dir, "1700000000000.json.tmp").exists())
    }

    @Test
    fun writeTextAtomically_replacesExistingFile() {
        val dir = tmp.newFolder("rides2")
        val target = File(dir, "r.json")
        target.writeText("stary")
        writeTextAtomically(target, "nowy")
        assertEquals("nowy", target.readText())
        assertEquals(listOf("r.json"), dir.list()!!.toList())
    }

    // --- Autoukrywanie przycisków w aucie ---

    @Test
    fun carControls_scheduleHideWhenNavigatingAndNothingPending() {
        // start jazdy z ekranu auta albo odtworzona mapa: odliczanie nie trwa, a przyciski są widoczne
        assertTrue(needsHideSchedule(navigating = true, controlsHidden = false, hidePending = false))
    }

    @Test
    fun carControls_noDoubleScheduleOrScheduleWhenHiddenOrIdle() {
        assertFalse("odliczanie już trwa", needsHideSchedule(navigating = true, controlsHidden = false, hidePending = true))
        assertFalse("już schowane", needsHideSchedule(navigating = true, controlsHidden = true, hidePending = false))
        assertFalse("bez nawigacji przyciski zostają", needsHideSchedule(navigating = false, controlsHidden = false, hidePending = false))
    }

    // --- Potwierdzenie usunięcia mapy offline ---

    @Test
    fun offlineDeleteMessage_namesMapAndSize() {
        val text = offlineDeleteMessage("Cała Holandia", 450L * 1_048_576)
        assertTrue(text, text.contains("Cała Holandia"))
        assertTrue(text, text.contains("450 MB"))
        assertTrue(text, text.contains("internetu"))
    }

    @Test fun resumeStampRefreshesAfterInterval() {
        assertFalse(resumeStampStale(nowMs = 9 * 60_000L, lastSavedMs = 0L))
        assertTrue(resumeStampStale(nowMs = 10 * 60_000L, lastSavedMs = 0L))
    }
}
