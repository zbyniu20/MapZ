package com.MapZ.app

import androidx.car.app.navigation.model.Maneuver
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CarLogicTest {

    // --- motyw dzień/noc ---

    // 1 grudnia 2026, 12:00 UTC: Holandia (52,9 N, 5,0 E) ma dzień; 22:00 UTC to już noc
    private val noon = 1796126400000L
    private val night = noon + 10 * 3_600_000L

    @Test fun carNightFollowsPhoneThemeInAutoMode() {
        assertFalse(CarNight.resolve("auto", noon, 52.94, 5.04, 12))
        assertTrue(CarNight.resolve("auto", night, 52.94, 5.04, 23))
    }

    @Test fun carNightExplicitThemeBeatsSun() {
        assertTrue(CarNight.resolve("dark", noon, 52.94, 5.04, 12))
        assertFalse(CarNight.resolve("light", night, 52.94, 5.04, 23))
    }

    @Test fun carDark_explicitThemeWinsOverSignals() {
        assertTrue(CarNight.carDark("dark", hostDark = false, sunDark = false))
        assertFalse(CarNight.carDark("light", hostDark = true, sunDark = true))
    }

    @Test fun carDark_auto_hostSaysNight() {
        assertTrue(CarNight.carDark("auto", hostDark = true, sunDark = false))
    }

    @Test fun carDark_auto_hostSaysDayAfterSunset_staysDark() {
        // radio aftermarketowe zgłasza „dzień” po zachodzie słońca: mapa i tak ma być ciemna
        assertTrue(CarNight.carDark("auto", hostDark = false, sunDark = true))
        assertTrue(CarNight.carDark("auto", hostDark = null, sunDark = true))
    }

    @Test fun carDark_auto_dayWhenBothSayDay() {
        assertFalse(CarNight.carDark("auto", hostDark = false, sunDark = false))
        assertFalse(CarNight.carDark("auto", hostDark = null, sunDark = false))
    }

    @Test fun carNightMatchesPhoneDecisionForSameInputs() {
        // telefon liczy SunTimes.isDark z pozycją zaokrągloną do 0,5°; auto musi dać ten sam wynik
        val lat = 52.9367; val lon = 5.0437
        for (h in 0..23) {
            val t = noon + (h - 12) * 3_600_000L
            val phone = SunTimes.isDark("auto", t, Math.round(lat * 2) / 2.0, Math.round(lon * 2) / 2.0, h)
            assertTrue(phone == CarNight.resolve("auto", t, lat, lon, h))
        }
    }

    // --- bramka ruchu kamery ---

    @Test fun motionGateSkipsStandstillAndSubPixelJitter() {
        val g = FrameMotionGate(pixelRatio = 2.0)
        assertTrue(g.changed(52.0, 21.0, 17.0, 90.0, 40.0))          // pierwsza klatka zawsze
        assertFalse(g.changed(52.0, 21.0, 17.0, 90.0, 40.0))         // postój
        assertFalse(g.changed(52.0 + 1e-8, 21.0, 17.0, 90.05, 40.0)) // szum poniżej progu
    }

    @Test fun motionGatePassesRealMovementRotationAndZoom() {
        val g = FrameMotionGate(pixelRatio = 2.0)
        g.changed(52.0, 21.0, 17.0, 90.0, 40.0)
        assertTrue(g.changed(52.0 + 0.0001, 21.0, 17.0, 90.0, 40.0)) // ok. 11 m przy zoomie 17 to dziesiątki pikseli
        assertTrue(g.changed(52.0001, 21.0, 17.0, 91.0, 40.0))       // obrót o 1°
        assertTrue(g.changed(52.0001, 21.0, 17.5, 91.0, 40.0))       // zoom
        assertTrue(g.changed(52.0001, 21.0, 17.5, 91.0, 41.0))       // pochylenie
    }

    @Test fun motionGateAccumulatesSlowDrift() {
        val g = FrameMotionGate(pixelRatio = 2.0)
        g.changed(52.0, 21.0, 17.0, 0.0, 0.0)
        var passed = false
        for (i in 1..2000) if (g.changed(52.0 + i * 1e-7, 21.0, 17.0, 0.0, 0.0)) { passed = true; break }
        assertTrue(passed)
    }

    @Test fun motionGateHandlesBearingWrap() {
        val g = FrameMotionGate(pixelRatio = 2.0)
        g.changed(52.0, 21.0, 17.0, 359.95, 0.0)
        assertFalse(g.changed(52.0, 21.0, 17.0, 0.02, 0.0))          // 0,07° przez zero, nie 360°
    }

    // --- pasek stanu ---

    @Test fun statusPickerPriority() {
        assertEquals(CarBannerKind.MESSAGE, CarStatusPicker.pick("Powiadomienia wyłączone", true, true, false)?.kind)
        assertEquals(CarBannerKind.NO_GPS, CarStatusPicker.pick(null, true, true, false)?.kind)
        assertEquals(CarBannerKind.OFFLINE, CarStatusPicker.pick(null, true, false, false)?.kind)
        assertEquals(CarBannerKind.MESSAGE, CarStatusPicker.pick(null, true, false, true, lite = true)?.kind)   // tryb uproszczony
        assertEquals(CarBannerKind.OFFLINE, CarStatusPicker.pick(null, true, false, false, lite = true)?.kind)   // ważniejsze błędy mają pierwszeństwo
        assertNull(CarStatusPicker.pick(null, true, false, true))
    }

    @Test fun statusPickerIgnoresGpsAndNetworkOutsideNavigation() {
        assertNull(CarStatusPicker.pick(null, false, true, false))
        assertNotNull(CarStatusPicker.pick("x", false, true, false))
        assertNull(CarStatusPicker.pick("  ", false, false, true))
    }

    @Test fun messageFaderHidesAfterTimeoutAndKeepsPerText() {
        val f = MessageFader(visibleMs = 1000)
        assertEquals("a", f.visible("a", 0))
        assertEquals("a", f.visible("a", 999))
        assertNull(f.visible("a", 1000))
        assertNull(f.visible("a", 5000))        // ten sam tekst nie wraca
        assertEquals("b", f.visible("b", 5001)) // nowy tekst znowu widać
        assertNull(f.visible(null, 5002))
        assertEquals("a", f.visible("a", 6000)) // po zniknięciu i ponownym pojawieniu liczymy od nowa
    }

    @Test fun messageFaderRemainingMs() {
        val f = MessageFader(visibleMs = 1000)
        f.visible("a", 100)
        assertEquals(700L, f.remainingMs(400))
        assertEquals(0L, f.remainingMs(5000))
        f.visible(null, 6000)
        assertEquals(0L, f.remainingMs(6001))
    }

    // --- bramka updateTrip ---

    @Test fun tripGateFirstCallAlwaysPasses() {
        val g = TripUpdateGate()
        assertTrue(g.shouldUpdate("0|3|2", 500.0, 100, false, 0))
    }

    @Test fun tripGateManeuverChangeBypassesInterval() {
        val g = TripUpdateGate()
        g.shouldUpdate("0|3|2", 500.0, 100, false, 0)
        assertTrue(g.shouldUpdate("0|9|-2", 480.0, 100, false, 10))
    }

    @Test fun tripGateNeedsDistanceStepOrEtaChange() {
        val g = TripUpdateGate()
        g.shouldUpdate("k", 500.0, 100, false, 0)
        assertFalse(g.shouldUpdate("k", 495.0, 100, false, 2000))    // tylko 5 m
        assertTrue(g.shouldUpdate("k", 480.0, 100, false, 2000))     // 20 m
        assertFalse(g.shouldUpdate("k", 479.0, 100, false, 2100))    // za wcześnie i za mało
        assertTrue(g.shouldUpdate("k", 478.0, 101, false, 4000))     // zmiana minuty przyjazdu
    }

    @Test fun tripGateThrottlesBigJumpsToOncePerInterval() {
        val g = TripUpdateGate()
        g.shouldUpdate("k", 500.0, 100, false, 0)
        assertFalse(g.shouldUpdate("k", 300.0, 100, false, 400))
        assertTrue(g.shouldUpdate("k", 300.0, 100, false, 1000))
    }

    @Test fun tripGateLoadingTransitionsPass() {
        val g = TripUpdateGate()
        g.shouldUpdate("k", 500.0, 100, false, 0)
        assertTrue(g.shouldUpdate("k", 500.0, 100, true, 10))
        assertTrue(g.shouldUpdate("k", 500.0, 100, false, 20))
    }

    // --- mapowanie manewrów ---

    @Test fun maneuverMapBasicSigns() {
        assertEquals(Maneuver.TYPE_TURN_NORMAL_LEFT, CarManeuverMap.typeFor(Sign.LEFT, 0))
        assertEquals(Maneuver.TYPE_TURN_NORMAL_RIGHT, CarManeuverMap.typeFor(Sign.RIGHT, 0))
        assertEquals(Maneuver.TYPE_TURN_SHARP_LEFT, CarManeuverMap.typeFor(Sign.SHARP_LEFT, 0))
        assertEquals(Maneuver.TYPE_TURN_SLIGHT_RIGHT, CarManeuverMap.typeFor(Sign.SLIGHT_RIGHT, 0))
        assertEquals(Maneuver.TYPE_KEEP_LEFT, CarManeuverMap.typeFor(Sign.KEEP_LEFT, 0))
        assertEquals(Maneuver.TYPE_U_TURN_RIGHT, CarManeuverMap.typeFor(Sign.U_TURN_RIGHT, 0))
        assertEquals(Maneuver.TYPE_STRAIGHT, CarManeuverMap.typeFor(Sign.CONTINUE, 0))
        assertEquals(Maneuver.TYPE_DESTINATION, CarManeuverMap.typeFor(Sign.FINISH, 0))
        assertEquals(Maneuver.TYPE_UNKNOWN, CarManeuverMap.typeFor(1234, 0))
    }

    @Test fun maneuverMapRoundaboutNeedsExitNumberOtherwiseEnterOnly() {
        assertEquals(Maneuver.TYPE_ROUNDABOUT_ENTER_AND_EXIT_CCW, CarManeuverMap.typeFor(Sign.ROUNDABOUT, 2))
        assertEquals(Maneuver.TYPE_ROUNDABOUT_ENTER_CCW, CarManeuverMap.typeFor(Sign.ROUNDABOUT, 0))
    }

    @Test fun roundaboutExitParsedFromInstructionLead() {
        assertEquals(2, CarManeuverMap.roundaboutExit("Wjedź na rondo i zjedź 2. zjazdem na Dorpsstraat"))
        assertEquals(0, CarManeuverMap.roundaboutExit("Skręć w lewo na Dorpsstraat"))
        assertEquals(0, CarManeuverMap.roundaboutExit(null))
    }
}
