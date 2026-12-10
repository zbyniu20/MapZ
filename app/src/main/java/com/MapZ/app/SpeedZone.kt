package com.MapZ.app

/** Strefa prędkości względem limitu: kolor liczby prędkości na telefonie i w aucie. */
enum class SpeedZone { NONE, OK, WARN, OVER }

object SpeedZones {
    /** Do tylu km/h ponad limit liczba jest żółta (ostrzeżenie); powyżej jest czerwona. */
    const val WARN_MAX_KMH = 10

    /**
     * W limicie (do włącznie) = [SpeedZone.OK] (zielona), do [WARN_MAX_KMH] ponad limit = [SpeedZone.WARN] (żółta), więcej =
     * [SpeedZone.OVER] (czerwona). Bez limitu albo bez prędkości = [SpeedZone.NONE] (kolor podstawowy). Jedna reguła dla telefonu
     * i auta, w nawigacji i w jeździe bez trasy.
     */
    fun zone(speedKmh: Int?, limitKmh: Int?): SpeedZone {
        if (speedKmh == null || limitKmh == null) return SpeedZone.NONE
        val excess = speedKmh - limitKmh
        return when {
            excess <= 0 -> SpeedZone.OK
            excess <= WARN_MAX_KMH -> SpeedZone.WARN
            else -> SpeedZone.OVER
        }
    }

    /** Kolor (ARGB) zielony i żółty dla panelu jasnego albo ciemnego; każdy ma kontrast ≥ 5,5:1 na panelach (patrz ContrastTest). */
    fun okArgb(light: Boolean): Int = if (light) 0xFF166628.toInt() else 0xFF4ADE80.toInt()
    fun warnArgb(light: Boolean): Int = if (light) 0xFF7A5800.toInt() else 0xFFFFD60A.toInt()
}
