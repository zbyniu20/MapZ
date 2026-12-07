package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CarAlertPickerTest {

    private fun nav(
        hazardKind: String? = null,
        hazardText: String? = null,
        distance: Double = 0.0,
        rerouting: Boolean = false,
        navigating: Boolean = true
    ) = NavSession.State(
        navigating = navigating, rerouting = rerouting,
        hazardKind = hazardKind, hazardText = hazardText, hazardDistanceM = distance
    )

    @Test
    fun notNavigating_noAlert() {
        assertNull(CarAlertPicker.pick(nav(hazardKind = "camera", hazardText = "Fotoradar 50", navigating = false)))
    }

    @Test
    fun camera_alertsWithDistanceInText_butKeyDoesNotDependOnDistance() {
        val far = CarAlertPicker.pick(nav("camera", "Fotoradar 50", 800.0))!!
        val near = CarAlertPicker.pick(nav("camera", "Fotoradar 50", 200.0))!!
        assertEquals("Fotoradar", far.title)
        assertEquals(far.key, near.key)
    }

    @Test
    fun curve_isNotAlerted() {
        assertNull(CarAlertPicker.pick(nav("curve", "Ostry zakręt w lewo", 150.0)))
    }

    @Test
    fun rerouting_alertsAsDetour() {
        assertEquals("Objazd", CarAlertPicker.pick(nav(rerouting = true))!!.title)
    }

    @Test
    fun noHazard_noAlert() {
        assertNull(CarAlertPicker.pick(nav()))
    }
}
