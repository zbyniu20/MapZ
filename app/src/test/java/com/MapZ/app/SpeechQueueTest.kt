package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechQueueTest {


    @Test
    fun zwykleKomunikatyIdaPoKolei() {
        val q = SpeechQueue()
        assertEquals(SpeechQueue.Offer.QUEUED, q.offer("a", false, 0))
        val a = q.poll(0)!!
        assertEquals("a", a.text)
        assertEquals(SpeechQueue.Offer.QUEUED, q.offer("b", false, 100))
        assertTrue(q.finish(a.id, 200))
        assertEquals("b", q.poll(200)!!.text)
    }

    @Test
    fun pilnyPrzerywaZwyklyIWyrzucaZwykleOczekujace() {
        val q = SpeechQueue()
        q.offer("zwykly", false, 0)
        q.poll(0)
        q.offer("oczekujacy", false, 10)
        assertEquals(SpeechQueue.Offer.INTERRUPT, q.offer("pilny", true, 20))
        assertNull(q.current)
        assertEquals("pilny", q.poll(20)!!.text)
        assertFalse(q.hasFresh(20))
    }

    @Test
    fun pilnyNieUcinaPilnego() {
        val q = SpeechQueue()
        q.offer("p1", true, 0)
        q.poll(0)
        assertEquals(SpeechQueue.Offer.QUEUED, q.offer("p2", true, 10))
        assertEquals("p1", q.current!!.text)
    }

    @Test
    fun identycznyPilnyNieUcinaTrwajacego() {
        val q = SpeechQueue()
        q.offer("skręć", true, 0)
        q.poll(0)
        assertEquals(SpeechQueue.Offer.DROPPED, q.offer("skręć", true, 6_000))
        assertEquals("skręć", q.current!!.text)
    }

    @Test
    fun przeterminowanePomijane() {
        val q = SpeechQueue(maxAgeMs = 3_500)
        q.offer("Za 800 metrów", false, 0)
        assertFalse(q.hasFresh(4_000))
        assertNull(q.poll(4_000))
    }

    @Test
    fun deduplikacjaWOknie() {
        val q = SpeechQueue(dedupMs = 4_000)
        q.offer("x", false, 0)
        val x = q.poll(0)!!
        q.finish(x.id, 500)
        assertEquals(SpeechQueue.Offer.DROPPED, q.offer("x", false, 1_000))
        assertEquals(SpeechQueue.Offer.QUEUED, q.offer("x", false, 5_000))
    }

    @Test
    fun pustyTekstOdrzucony() {
        assertEquals(SpeechQueue.Offer.DROPPED, SpeechQueue().offer("   ", false, 0))
    }

    @Test
    fun przepelnienieWyrzucaNajstarszyZwykly() {
        val q = SpeechQueue(maxPending = 2)
        q.offer("a", false, 0)
        q.offer("b", false, 1)
        q.offer("c", false, 2)
        assertEquals("b", q.poll(2)!!.text)
    }

    @Test
    fun obcyIdentyfikatorNieKonczyBiezacego() {
        val q = SpeechQueue()
        q.offer("a", false, 0)
        val a = q.poll(0)!!
        assertFalse(q.finish("lead-x", 10))
        assertEquals(a.id, q.current!!.id)
    }

    @Test
    fun wstepCiszyPoDluzszejPrzerwie() {
        val q = SpeechQueue(leadInGapMs = 5_000)
        assertTrue(q.needsLeadIn(0))
        q.offer("a", false, 0)
        val a = q.poll(0)!!
        q.finish(a.id, 1_000)
        assertFalse(q.needsLeadIn(3_000))
        assertTrue(q.needsLeadIn(7_000))
    }

    @Test
    fun clearOproznia() {
        val q = SpeechQueue()
        q.offer("a", false, 0)
        q.poll(0)
        q.offer("b", true, 5)
        q.clear(10)
        assertTrue(q.isIdle)
    }

    @Test
    fun requeueFrontPomijaDeduplikacje() {
        val q = SpeechQueue()
        q.offer("a", false, 0)
        val a = q.poll(0)!!
        q.requeueFront(a)
        assertNull(q.current)
        assertEquals("a", q.poll(10)!!.text)
    }
}
