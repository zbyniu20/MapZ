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

    // --- pasy przed rondem: pas zewnętrzny (prawo, prosto), wewnętrzny (prosto, lewo) ---

    // turn:lanes w OSM idzie od lewego pasa do prawego: najpierw wewnętrzny (prosto, lewo), potem zewnętrzny (prosto, prawo)
    private val roundaboutTags = "through;left|through;right"

    private fun roundaboutLanes(dir: Int) =
        LaneAssist.lanesFromTags(roundaboutTags, LaneAssist.wantedFor(Sign.ROUNDABOUT, dir)!!)!!.map { it.valid }

    @Test fun roundabout_right_highlightsOuterLaneOnly() {
        assertEquals(listOf(false, true), roundaboutLanes(Roundabout.DIR_RIGHT))
        assertEquals("Jedź prawym pasem", laneHint(LaneAssist.lanesFromTags(roundaboutTags, LaneAssist.wantedFor(Sign.ROUNDABOUT, Roundabout.DIR_RIGHT)!!)!!))
    }

    @Test fun roundabout_straight_highlightsBothLanes() {
        assertEquals(listOf(true, true), roundaboutLanes(Roundabout.DIR_STRAIGHT))
        // Wszystkie pasy pasują: karta pokazuje „Dowolny pas”, a nie pustą podpowiedź
        assertEquals("Dowolny pas", laneHintOrAny(LaneAssist.lanesFromTags(roundaboutTags, LaneAssist.wantedFor(Sign.ROUNDABOUT, Roundabout.DIR_STRAIGHT)!!)!!))
    }

    @Test fun roundabout_straight_twoLanes_bothHighlightedWithAnyLaneHint() {
        // Prosto przez rondo, dwa pasy, oba dopuszczają jazdę prosto: oba podświetlone, podpowiedź „Dowolny pas”
        val lanes = LaneAssist.lanesFromTags("through;left|through;right", LaneAssist.wantedFor(Sign.ROUNDABOUT, Roundabout.DIR_STRAIGHT)!!)!!
        assertEquals(listOf(true, true), lanes.map { it.valid })
        assertEquals("Dowolny pas", laneHintOrAny(lanes))
    }

    @Test fun roundabout_left_highlightsInnerLaneOnly() {
        assertEquals(listOf(true, false), roundaboutLanes(Roundabout.DIR_LEFT))
    }

    @Test fun roundabout_withoutKnownDirection_hasNoLanes() {
        assertNull(LaneAssist.wantedFor(Sign.ROUNDABOUT, 0))
    }

    @Test fun roundabout_withoutTurnLanesInOsm_drawsNothing() {
        // Brak turn:lanes: lanesFor nie ma czego przekazać (null); jeden pas to nie jest układ pasów
        assertNull(LaneAssist.lanesFromTags("through", LaneAssist.wantedFor(Sign.ROUNDABOUT, Roundabout.DIR_STRAIGHT)!!))
        // Dane o skrętach, a kierunek ronda ich nie zawiera: nic nie rysujemy
        assertNull(LaneAssist.lanesFromTags("left|left", LaneAssist.wantedFor(Sign.ROUNDABOUT, Roundabout.DIR_RIGHT)!!))
    }

    @Test fun existingTurnsAreUnchanged() {
        assertEquals(setOf("left", "sharp_left"), LaneAssist.wantedFor(Sign.LEFT))
        assertEquals(setOf("through", "none", ""), LaneAssist.wantedFor(Sign.CONTINUE))
        assertNull(LaneAssist.wantedFor(Sign.FINISH))
    }

    @Test fun directionOfText_fromLeadOrNumber() {
        assertEquals(Roundabout.DIR_STRAIGHT, Roundabout.directionOfText(Roundabout.LEAD_STRAIGHT + " na Dorpsstraat"))
        assertEquals(Roundabout.DIR_RIGHT, Roundabout.directionOfText("Na rondzie wybierz 1. zjazd"))
        assertEquals(Roundabout.DIR_LEFT, Roundabout.directionOfText("Na rondzie wybierz 3. zjazd na Dorpsstraat › Hoorn"))
        assertEquals(0, Roundabout.directionOfText("Wjedź na rondo"))
        assertEquals(0, Roundabout.directionOfText(null))
    }
}
