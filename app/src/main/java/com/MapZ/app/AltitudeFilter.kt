package com.MapZ.app

import kotlin.math.pow

/** Wysokość z ciśnienia wg atmosfery wzorcowej (jak SensorManager.getAltitude): 0 m przy 1013,25 hPa. Błąd bezwzględny jest duży, ale zmiany względne są dokładne. */
fun pressureAltitudeM(hPa: Double): Double = 44_330.0 * (1.0 - (hPa / 1013.25).pow(1.0 / 5.255))

/**
 * Wysokość nad poziomem morza do pola „Wys.” (czysta logika, bez Androida).
 *
 * Z barometrem: zmiany względne pochodzą z ciśnienia (gładkie, bez skoków GNSS), a poziom bazowy jest powoli kotwiczony
 * wysokością z GNSS, ale tylko z odczytów o małej niedokładności pionowej. Dryf na postoju i skoki na płaskiej trasie
 * są wtedy rzędu pojedynczych metrów, a nie szumu GNSS.
 * Bez barometru: sam GNSS, bez odczytów o słabej dokładności pionowej, mocniej wygładzany na postoju;
 * gdy od dłuższej chwili nie ma wiarygodnego odczytu, [current] zwraca null (pole znika zamiast wprowadzać w błąd).
 */
class AltitudeFilter {
    companion object {
        /** Odczyty GNSS gorsze niż tyle (niedokładność pionowa, m) odrzucamy. Bez podanej niedokładności odczyt przyjmujemy jak dotąd. */
        const val MAX_ACC_M = 12f
        /** Tylko odczyty co najmniej tak dokładne kotwiczą barometr. */
        const val ANCHOR_ACC_M = 8f
        private const val ANCHOR_REF_ACC_M = 5.0
        private const val ANCHOR_TAU_S = 180.0
        private const val BARO_ALPHA = 0.1                 // wygładzanie szumu ciśnienia (ok. 0,1 hPa ≈ 1 m)
        private const val GNSS_ALPHA_MOVING = 0.2
        private const val GNSS_ALPHA_STILL = 0.03
        private const val STILL_SPEED_MS = 1.0
        /** Po tylu ms bez wiarygodnego odczytu GNSS (a bez barometru) pole się chowa. */
        const val STALE_MS = 90_000L
        private const val BARO_FRESH_MS = 10_000L
    }

    private var baro: Double? = null
    private var baroMs = 0L
    private var offset: Double? = null
    private var anchorMs = 0L
    private var gnss: Double? = null
    private var gnssMs = 0L

    /** Odczyt ciśnienia (hPa) z barometru. */
    fun onPressure(hPa: Double, tMs: Long) {
        if (hPa < 300.0 || hPa > 1100.0) return
        val h = pressureAltitudeM(hPa)
        val prev = baro
        baro = if (prev == null || tMs - baroMs > BARO_FRESH_MS * 6) h else prev + (h - prev) * BARO_ALPHA
        baroMs = tMs
    }

    /** Wysokość nad poziomem morza z GNSS, jej niedokładność pionowa (null = nieznana) i prędkość (null = nieznana). */
    fun onGnss(mslM: Double, vertAccM: Float?, speedMs: Double?, tMs: Long) {
        if (vertAccM != null && vertAccM > MAX_ACC_M) return
        val still = speedMs != null && speedMs < STILL_SPEED_MS
        val alpha = if (still) GNSS_ALPHA_STILL else GNSS_ALPHA_MOVING
        val g = gnss
        gnss = if (g == null || tMs - gnssMs > STALE_MS) mslM else g + (mslM - g) * alpha
        gnssMs = tMs

        // Kotwiczenie barometru: tylko dokładne odczyty, powoli (szum GNSS uśrednia się, a dryf pogodowy ciśnienia jest wolniejszy)
        val b = baro
        if (b != null && tMs - baroMs <= BARO_FRESH_MS && vertAccM != null && vertAccM <= ANCHOR_ACC_M) {
            val target = mslM - b
            val o = offset
            if (o == null) {
                offset = target
            } else {
                val dtS = ((tMs - anchorMs) / 1000.0).coerceIn(0.0, 30.0)
                val w = (ANCHOR_REF_ACC_M / vertAccM.toDouble().coerceAtLeast(1.0)).pow(2.0)
                offset = o + (target - o) * (dtS / ANCHOR_TAU_S * w).coerceAtMost(0.5)
            }
            anchorMs = tMs
        }
    }

    /** Wysokość do pokazania albo null, gdy nie ma wiarygodnej wartości. */
    fun current(tMs: Long): Double? {
        val b = baro
        val o = offset
        if (b != null && o != null && tMs - baroMs <= BARO_FRESH_MS) return b + o
        val g = gnss ?: return null
        return if (tMs - gnssMs <= STALE_MS) g else null
    }

    /** True, gdy wysokość pochodzi z barometru zakotwiczonego GNSS-em. */
    fun usingBarometer(tMs: Long): Boolean = baro != null && offset != null && tMs - baroMs <= BARO_FRESH_MS
}
