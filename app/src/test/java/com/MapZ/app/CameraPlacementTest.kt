package com.MapZ.app

import com.MapZ.app.CameraPlacement.MODE_BADGE
import com.MapZ.app.CameraPlacement.MODE_FULL
import com.MapZ.app.CameraPlacement.MODE_HIDDEN
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraPlacementTest {
    // Widok 1000 x 600; plakietka 200 x 80, odznaka 60 x 60; karta w lewym górnym rogu 0..300 x 0..200.
    private val card = listOf(CameraPlacement.Box(0, 0, 300, 200))
    private fun mode(x: Float, y: Float, prev: Int = MODE_HIDDEN, cards: List<CameraPlacement.Box> = card) =
        CameraPlacement.chooseMode(x, y, 200, 80, 60, 60, prev, 1000, 600, cards, margin = 16)

    @Test fun freeSpace_fullPlaque() = assertEquals(MODE_FULL, mode(600f, 400f))

    @Test fun nearTopCard_fallsBackToBadge() {
        // Plakietka (80 px wysokości) wchodziłaby w kartę (do y=200), odznaka (60 px) już nie
        assertEquals(MODE_BADGE, mode(150f, 290f, cards = listOf(CameraPlacement.Box(0, 0, 300, 200))))
    }

    @Test fun overTheCard_isHidden() = assertEquals(MODE_HIDDEN, mode(150f, 120f))

    @Test fun outsideTheView_isHidden() {
        assertEquals(MODE_HIDDEN, mode(5f, 400f))      // plakietka wystaje poza lewą krawędź
        assertEquals(MODE_HIDDEN, mode(600f, 700f))    // poniżej dolnej krawędzi
    }

    @Test fun hysteresis_staysFullWhereItWouldNotEnter() {
        // Tuż przy zapasie od karty: nowa plakietka by nie weszła (margin 16), ale już pokazana zostaje
        val y = 200f + 80f + 10f   // górna krawędź 10 px pod kartą: mniej niż margin
        assertEquals(MODE_BADGE, mode(150f, y, prev = MODE_HIDDEN))
        assertEquals(MODE_FULL, mode(150f, y, prev = MODE_FULL))
    }

    @Test fun window_aroundVehicle() {
        assertTrue(CameraPlacement.inWindow(1500.0, 1000.0))
        assertTrue(CameraPlacement.inWindow(900.0, 1000.0))        // tuż za nami
        assertFalse(CameraPlacement.inWindow(5000.0, 1000.0))      // za daleko przed nami
        assertFalse(CameraPlacement.inWindow(100.0, 1000.0))       // dawno minięty
        assertTrue(CameraPlacement.inWindow(99999.0, null))        // bez nawigacji: bez okna
    }

    @Test fun phoneHidden_hasHysteresis() {
        assertTrue(CameraPlacement.hiddenUnderStack(tileTop = 90f, limitY = 100f, wasHidden = false, hysteresisPx = 24f))
        assertFalse(CameraPlacement.hiddenUnderStack(tileTop = 110f, limitY = 100f, wasHidden = false, hysteresisPx = 24f))
        // Schowana wraca dopiero z zapasem 24 px
        assertTrue(CameraPlacement.hiddenUnderStack(tileTop = 110f, limitY = 100f, wasHidden = true, hysteresisPx = 24f))
        assertFalse(CameraPlacement.hiddenUnderStack(tileTop = 130f, limitY = 100f, wasHidden = true, hysteresisPx = 24f))
    }
}
