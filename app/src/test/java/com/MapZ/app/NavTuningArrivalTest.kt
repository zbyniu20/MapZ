package com.MapZ.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NavTuningArrivalTest {
    private val t0 = 1_000_000L

    @Test fun farFromDestination_neverFinishes() {
        assertFalse(NavTuning.finishedNearDestination(120.0, t0, t0 + 60_000, 0))
    }

    @Test fun nearButJustArrived_waits() {
        assertFalse(NavTuning.finishedNearDestination(40.0, t0, t0 + 2_000, 0))
    }

    @Test fun nearAndStopped_finishesAfterShortHold() {
        assertTrue(NavTuning.finishedNearDestination(40.0, t0, t0 + NavTuning.ARRIVE_STOPPED_HOLD_MS, 0))
    }

    @Test fun nearAndMoving_finishesOnlyAfterLongHold() {
        assertFalse(NavTuning.finishedNearDestination(40.0, t0, t0 + NavTuning.ARRIVE_STOPPED_HOLD_MS, 30))
        assertTrue(NavTuning.finishedNearDestination(40.0, t0, t0 + NavTuning.ARRIVE_NEAR_MAX_MS, 30))
    }

    @Test fun notYetNear_returnsFalse() {
        assertFalse(NavTuning.finishedNearDestination(30.0, 0L, t0, 0))
    }
}
