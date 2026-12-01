package com.MapZ.app

import java.util.Random
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedFilterTest {
    private fun kmh(v: Double) = v / 3.6

    @Test
    fun staleTempomatZSzumemPlusMinusTrzyNieSkacze() {
        val f = SpeedFilter()
        val rnd = Random(7)
        var t = 0L
        val shown = ArrayList<Int>()
        // 60 s jazdy 100 km/h, odczyt co 0,5 s z szumem równomiernym +-3 km/h
        repeat(120) {
            val raw = kmh(100.0 + (rnd.nextDouble() * 6.0 - 3.0))
            shown += f.update(raw, t)
            t += 500
        }
        val settled = shown.drop(10)
        val spread = (settled.max() - settled.min())
        assertTrue("rozrzut $spread km/h", spread <= 2)
        val changes = settled.zipWithNext().count { (a, b) -> a != b }
        assertTrue("zmian licznika: $changes", changes <= 6)
        assertTrue(settled.all { abs(it - 100) <= 2 })
    }

    @Test
    fun obcinanieNieZanizaPrawdziwejPredkosci() {
        val f = SpeedFilter()
        // 27,77 m/s = 99,97 km/h: zaokrąglenie daje 100 (obcięcie dawało 99)
        assertEquals(100, f.update(27.77, 0))
    }

    @Test
    fun przyspieszanieIHamowanieNieSpozniaSieZbytnio() {
        val f = SpeedFilter()
        var t = 0L
        repeat(10) { f.update(kmh(50.0), t); t += 500 }
        var last = 0
        repeat(6) { last = f.update(kmh(90.0), t); t += 500 }   // 3 s po skoku do 90
        assertTrue("po 3 s: $last", last >= 85)
        repeat(6) { last = f.update(kmh(50.0), t); t += 500 }
        assertTrue("po hamowaniu: $last", last <= 55)
    }

    @Test
    fun postojDaZeroBezOpoznienia() {
        val f = SpeedFilter()
        var t = 0L
        repeat(10) { f.update(kmh(60.0), t); t += 500 }
        assertEquals(0, f.update(kmh(0.4), t))
    }

    @Test
    fun poDlugiejPrzerwieStartujeOdNowegoOdczytu() {
        val f = SpeedFilter()
        f.update(kmh(30.0), 0)
        assertEquals(120, f.update(kmh(120.0), 20_000))
    }

    @Test
    fun resetCzysciStan() {
        val f = SpeedFilter()
        f.update(kmh(80.0), 0)
        f.reset()
        assertEquals(40, f.update(kmh(40.0), 100))
    }
}
