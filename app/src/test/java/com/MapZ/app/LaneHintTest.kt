package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LaneHintTest {
    private fun lanes(vararg valid: Boolean) = valid.map { Lane("↑", it) }

    @Test fun noValidOrAllValid_hasNoHint() {
        assertNull(laneHint(lanes(false, false, false)))
        assertNull(laneHint(lanes(true, true, true)))
        assertNull(laneHint(emptyList()))
    }

    @Test fun singleLeftOrRight() {
        assertEquals("Jedź lewym pasem", laneHint(lanes(true, false, false, false)))
        assertEquals("Jedź prawym pasem", laneHint(lanes(false, false, false, true)))
    }

    @Test fun singleMiddle() = assertEquals("Jedź pasem 2 z 4", laneHint(lanes(false, true, false, false)))

    @Test fun leftAndRightGroups() {
        assertEquals("Jedź lewymi pasami (1–2 z 4)", laneHint(lanes(true, true, false, false)))
        assertEquals("Jedź prawymi pasami (3–4 z 4)", laneHint(lanes(false, false, true, true)))
    }

    @Test fun middleGroup() = assertEquals("Jedź pasami 2–3 z 4", laneHint(lanes(false, true, true, false)))
}
