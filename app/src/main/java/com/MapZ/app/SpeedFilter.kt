package com.MapZ.app

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.roundToInt

/**
 * Wygładzanie prędkości pokazywanej na liczniku. Prędkość Dopplera z GPS potrafi wahać się o kilka km/h także przy stałej
 * prędkości (tempomat), a samo obcinanie do liczby całkowitej dokłada przeskoki o 1. Filtr:
 *  - uśrednia wykładniczo ze stałą czasową [calmTauS] (niezależnie od częstości odczytów),
 *  - przy prawdziwej zmianie prędkości (różnica > [jumpKmh]) podąża szybko ([fastTauS]), żeby licznik nie spóźniał się przy hamowaniu,
 *  - zmienia wyświetlaną liczbę dopiero, gdy wygładzona wartość odejdzie od niej o [holdKmh] (histereza),
 *  - na postoju (odczyt < [stopKmh]) pokazuje 0 bez opóźnienia.
 * Czysta logika bez zależności od Androida, żeby dało się ją testować jednostkowo.
 */
class SpeedFilter(
    private val calmTauS: Double = 2.5,
    private val fastTauS: Double = 0.6,
    private val jumpKmh: Double = 6.0,
    private val holdKmh: Double = 1.6,
    private val stopKmh: Double = 3.0,
    private val gapResetMs: Long = 5_000L,
) {
    private var smooth = 0.0
    private var shown = 0
    private var lastMs = Long.MIN_VALUE

    /** Zwraca prędkość do wyświetlenia (km/h) po kolejnym odczycie [rawMs] (m/s) z chwili [nowMs] (ms, zegar rosnący). */
    fun update(rawMs: Double, nowMs: Long): Int {
        val raw = (rawMs * 3.6).coerceAtLeast(0.0)
        val first = lastMs == Long.MIN_VALUE || nowMs - lastMs > gapResetMs || nowMs < lastMs
        if (first) {
            smooth = raw
            shown = raw.roundToInt()
        } else {
            val dtS = ((nowMs - lastMs) / 1000.0).coerceIn(0.05, 5.0)
            val tau = if (abs(raw - smooth) > jumpKmh) fastTauS else calmTauS
            smooth += (raw - smooth) * (1.0 - exp(-dtS / tau))
            if (abs(smooth - shown) >= holdKmh) shown = smooth.roundToInt()
        }
        lastMs = nowMs
        if (raw < stopKmh) {   // postój: bez opóźnienia i bez „pełzania” wokół zera
            smooth = raw
            shown = if (raw < 1.0) 0 else raw.roundToInt()
        }
        return shown
    }

    fun reset() {
        lastMs = Long.MIN_VALUE
        smooth = 0.0
        shown = 0
    }
}
