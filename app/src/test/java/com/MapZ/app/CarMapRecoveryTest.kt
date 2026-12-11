package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CarMapRecoveryTest {
    @Test
    fun backoffGrowsAndStopsAfterLimit() {
        assertEquals(1_000L, CarMapRecovery.backoffMs(1))
        assertEquals(3_000L, CarMapRecovery.backoffMs(2))
        assertEquals(8_000L, CarMapRecovery.backoffMs(3))
        assertNull(CarMapRecovery.backoffMs(4))
        assertNull(CarMapRecovery.backoffMs(0))
    }
}
