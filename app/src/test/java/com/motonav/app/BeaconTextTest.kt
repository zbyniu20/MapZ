package com.motonav.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BeaconTextTest {

    @Test fun rounded_nullForNoDistance() {
        assertNull(beaconDistanceRounded(null))
        assertNull(beaconDistanceRounded(0.0))
        assertNull(beaconDistanceRounded(-5.0))
    }

    @Test fun rounded_stepsGrowWithDistance() {
        assertEquals(45, beaconDistanceRounded(47.9))     // co 5 m do 100 m
        assertEquals(340, beaconDistanceRounded(349.0))   // co 10 m do 1 km
        assertEquals(1200, beaconDistanceRounded(1260.0)) // dalej co 100 m
    }

    @Test fun text_metersAndKilometers() {
        assertEquals("Potem 350 m", beaconDistanceText(350))
        assertEquals("Potem 1,2 km", beaconDistanceText(1200))
        assertEquals("Potem 2,0 km", beaconDistanceText(2000))
    }

    @Test fun street_skipsContinueAndFinish() {
        assertNull(beaconStreetOf(null))
        assertNull(beaconStreetOf(Instruction("Jedź prosto", Sign.CONTINUE, 100.0, 1)))
        assertNull(beaconStreetOf(Instruction("Cel", Sign.FINISH, 0.0, 2)))
    }

    @Test fun street_takesRoadFromTurnInstruction() {
        val i = Instruction("Skręć w prawo na Testweg", Sign.RIGHT, 300.0, 3)
        assertEquals(parseInstruction(i.text).road, beaconStreetOf(i))
    }
}
