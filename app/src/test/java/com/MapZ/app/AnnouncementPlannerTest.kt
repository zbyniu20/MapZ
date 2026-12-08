package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Testy zapowiedzi głosowych i formatowania odległości. */
class AnnouncementPlannerTest {

    private fun progress(ins: Instruction?, distM: Double) = NavProgress(
        distanceToRouteM = 0.0, remainingM = 5000.0, remainingTimeMs = 0,
        nextInstruction = ins, distanceToNextM = distM, arrived = false
    )

    private val right = Instruction("Skręć w prawo na Dorpsstraat", Sign.RIGHT, 500.0, 7)

    @Test fun noInstruction_saysNothing() {
        assertNull(AnnouncementPlanner().check(progress(null, 100.0)))
    }

    @Test fun farAway_saysNothing() {
        assertNull(AnnouncementPlanner().check(progress(right, 2000.0)))
    }

    @Test fun earlyAnnouncement_hasDistanceAndNoStreetName() {
        assertEquals("Za 500 metrów skręć w prawo", AnnouncementPlanner().check(progress(right, 500.0)))
    }

    @Test fun sameStage_isSaidOnlyOnce() {
        val pl = AnnouncementPlanner()
        assertEquals("Za 500 metrów skręć w prawo", pl.check(progress(right, 500.0)))
        assertNull(pl.check(progress(right, 480.0)))
        assertNull(pl.check(progress(right, 350.0)))
    }

    @Test fun midStage_inTown_isSaidOnceAt300m() {
        val pl = AnnouncementPlanner()
        assertEquals("Za 500 metrów skręć w prawo", pl.check(progress(right, 500.0), speedMs = 10.0))
        assertEquals("Za 300 metrów skręć w prawo", pl.check(progress(right, 295.0), speedMs = 10.0))
        assertNull(pl.check(progress(right, 250.0), speedMs = 10.0))
        assertEquals("Skręć w prawo", pl.check(progress(right, 40.0), speedMs = 10.0))
    }

    @Test fun midStage_atHighwaySpeed_isSkipped() {
        val pl = AnnouncementPlanner()
        assertEquals("Za 800 metrów skręć w prawo", pl.check(progress(right, 790.0), speedMs = 25.0))
        assertNull(pl.check(progress(right, 295.0), speedMs = 25.0))
    }

    @Test fun thenInstruction_closeBehind_isAppended() {
        val left = Instruction("Skręć w lewo", Sign.LEFT, 100.0, 12)
        val p = progress(right, 40.0).copy(thenInstruction = left, thenDistanceM = 120.0)
        assertEquals("Skręć w prawo, a następnie skręć w lewo", AnnouncementPlanner().check(p))
        val far = progress(right, 40.0).copy(thenInstruction = left, thenDistanceM = 600.0)
        assertEquals("Skręć w prawo", AnnouncementPlanner().check(far))
    }

    @Test fun roundaboutDirection_isSpokenWithoutServerNumber() {
        // Serwer podał 1. zjazd, ale trasa idzie prosto: karta i głos mówią o kierunku, nie o numerze
        val text = Roundabout.lead(1, Roundabout.DIR_STRAIGHT) + " na Dorpsstraat"
        val round = Instruction(text, Sign.ROUNDABOUT, 300.0, 15)
        assertEquals("Za 150 metrów na rondzie jedź prosto", AnnouncementPlanner().check(progress(round, 150.0)))
        assertEquals("Na rondzie wybierz 2. zjazd na Dorpsstraat", Roundabout.lead(2, Roundabout.DIR_STRAIGHT) + " na Dorpsstraat")
    }

    @Test fun roundaboutExit_isSpokenAsOrdinalWord() {
        val round = Instruction("Na rondzie wybierz 2. zjazd na Dorpsstraat", Sign.ROUNDABOUT, 300.0, 15)
        assertEquals("Za 150 metrów na rondzie wybierz drugi zjazd", AnnouncementPlanner().check(progress(round, 150.0)))
    }

    @Test fun nearAnnouncement_isShortCommand() {
        val pl = AnnouncementPlanner()
        pl.check(progress(right, 500.0))
        assertEquals("Skręć w prawo", pl.check(progress(right, 50.0)))
        assertNull(pl.check(progress(right, 30.0)))
    }

    @Test fun skippingEarlyStage_stillSaysNear() {
        assertEquals("Skręć w prawo", AnnouncementPlanner().check(progress(right, 40.0)))
    }

    @Test fun finish_saysDestinationAhead() {
        val fin = Instruction("Cel", Sign.FINISH, 0.0, 20)
        val pl = AnnouncementPlanner()
        assertEquals("Za 300 metrów cel", pl.check(progress(fin, 300.0)))
        assertEquals("Cel przed Tobą", pl.check(progress(fin, 40.0)))
    }

    @Test fun fasterSpeed_announcesEarlier() {
        // 25 m/s ≈ 90 km/h: „z wyprzedzeniem” od 800 m (próg minimalny), „teraz” od ok. 112 m
        val pl = AnnouncementPlanner()
        assertNull(pl.check(progress(right, 900.0), speedMs = 0.0))
        assertEquals("Skręć w prawo", AnnouncementPlanner().check(progress(right, 100.0), speedMs = 25.0))
        assertNull(AnnouncementPlanner().check(progress(right, 100.0).copy(nextInstruction = null), speedMs = 25.0))
    }

    @Test fun spokenDistance_rounding() {
        fun say(d: Double, speed: Double = 0.0) = AnnouncementPlanner().check(progress(right, d), speed)
        assertEquals("Za 150 metrów skręć w prawo", say(140.0))
        assertEquals("Za 300 metrów skręć w prawo", say(320.0))
        assertEquals("Za 1 kilometr skręć w prawo", say(980.0, speed = 33.0))
        assertEquals("Za półtora kilometra skręć w prawo", say(1400.0, speed = 50.0))
    }

    @Test fun highwayExit_includesExitNumber() {
        val exit = Instruction("Zjedź zjazdem na A2 › Utrecht", Sign.KEEP_RIGHT, 500.0, 9).also { it.exitNo = "12" }
        val said = AnnouncementPlanner().check(progress(exit, 500.0))
        assertEquals("Za 500 metrów zjedź zjazdem, numer 12", said)
    }

    @Test fun differentManeuvers_areTrackedSeparately() {
        val pl = AnnouncementPlanner()
        val left = Instruction("Skręć w lewo", Sign.LEFT, 300.0, 11)
        assertEquals("Skręć w prawo", pl.check(progress(right, 40.0)))
        assertEquals("Skręć w lewo", pl.check(progress(left, 40.0)))
    }

    // --- formatDistanceShort ---

    @Test fun formatDistanceShort_metersAndKilometers() {
        assertEquals("340 m", formatDistanceShort(342.0))
        assertEquals("0 m", formatDistanceShort(3.0))
        assertEquals("2,4 km", formatDistanceShort(2400.0))
        assertEquals("1,0 km", formatDistanceShort(1000.0))
    }

    @Test fun formatDistanceShort_justBelowKilometer_neverShows1000m() {
        // 999 m zaokrągla się do „1000 m”, a powinno być „1,0 km”
        val s = formatDistanceShort(999.0)
        assertEquals("1,0 km", s)
    }
}
