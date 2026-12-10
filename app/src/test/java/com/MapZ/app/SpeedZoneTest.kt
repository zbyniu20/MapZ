package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Test

class SpeedZoneTest {
    @Test fun withinLimit_isGreen() {
        assertEquals(SpeedZone.OK, SpeedZones.zone(30, 50))
        assertEquals(SpeedZone.OK, SpeedZones.zone(50, 50))
        assertEquals(SpeedZone.OK, SpeedZones.zone(0, 50))
    }

    @Test fun upToTenOver_isYellow() {
        assertEquals(SpeedZone.WARN, SpeedZones.zone(51, 50))
        assertEquals(SpeedZone.WARN, SpeedZones.zone(50 + SpeedZones.WARN_MAX_KMH, 50))
    }

    @Test fun moreThanTenOver_isRed() {
        assertEquals(SpeedZone.OVER, SpeedZones.zone(50 + SpeedZones.WARN_MAX_KMH + 1, 50))
        assertEquals(SpeedZone.OVER, SpeedZones.zone(130, 50))
    }

    @Test fun withoutLimitOrSpeed_isNeutral() {
        assertEquals(SpeedZone.NONE, SpeedZones.zone(80, null))
        assertEquals(SpeedZone.NONE, SpeedZones.zone(null, 50))
    }
}
