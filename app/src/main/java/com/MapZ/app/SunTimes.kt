package com.MapZ.app

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Pozycja słońca (uproszczone wzory astronomiczne, dokładność ok. 1°): wystarcza do automatycznego trybu dzień/noc.
 * Czysta logika bez Androida, testowana w SunTimesTest.
 */
object SunTimes {
    /** Wysokość słońca nad horyzontem w stopniach (ujemna: słońce pod horyzontem). */
    fun elevationDeg(timeMs: Long, lat: Double, lon: Double): Double {
        val rad = PI / 180.0
        val n = timeMs / 86_400_000.0 + 2440587.5 - 2451545.0            // dni od J2000
        val meanLon = mod(280.46 + 0.9856474 * n, 360.0)
        val g = mod(357.528 + 0.9856003 * n, 360.0) * rad
        val eclLon = (meanLon + 1.915 * sin(g) + 0.020 * sin(2 * g)) * rad
        val eps = (23.439 - 0.0000004 * n) * rad
        val decl = asin(sin(eps) * sin(eclLon))
        val ra = atan2(cos(eps) * sin(eclLon), cos(eclLon))
        val gmstDeg = mod(18.697374558 + 24.06570982441908 * n, 24.0) * 15.0
        val ha = (gmstDeg + lon) * rad - ra
        val latR = lat * rad
        return asin(sin(latR) * sin(decl) + cos(latR) * cos(decl) * cos(ha)) / rad
    }

    /** Azymut słońca w stopniach (0 = północ, 90 = wschód); razem z [elevationDeg] daje kierunek, z którego świeci. */
    fun azimuthDeg(timeMs: Long, lat: Double, lon: Double): Double {
        val rad = PI / 180.0
        val n = timeMs / 86_400_000.0 + 2440587.5 - 2451545.0
        val meanLon = mod(280.46 + 0.9856474 * n, 360.0)
        val g = mod(357.528 + 0.9856003 * n, 360.0) * rad
        val eclLon = (meanLon + 1.915 * sin(g) + 0.020 * sin(2 * g)) * rad
        val eps = (23.439 - 0.0000004 * n) * rad
        val decl = asin(sin(eps) * sin(eclLon))
        val ra = atan2(cos(eps) * sin(eclLon), cos(eclLon))
        val gmstDeg = mod(18.697374558 + 24.06570982441908 * n, 24.0) * 15.0
        val ha = (gmstDeg + lon) * rad - ra
        val latR = lat * rad
        val az = atan2(sin(ha), cos(ha) * sin(latR) - kotlin.math.tan(decl) * cos(latR)) / rad + 180.0
        return mod(az, 360.0)
    }

    /**
     * Czy słońce świeci kierowcy w oczy: nisko nad horyzontem (0–[maxElevDeg]) i w kierunku jazdy
     * (do [halfWidthDeg] od kursu). Wysokie słońce nad głową nie oślepia, a pod horyzontem go nie ma.
     */
    fun glaringAhead(timeMs: Long, lat: Double, lon: Double, bearingDeg: Double, maxElevDeg: Double = 15.0, halfWidthDeg: Double = 25.0): Boolean {
        val el = elevationDeg(timeMs, lat, lon)
        if (el < 0.0 || el > maxElevDeg) return false
        var d = Math.abs(azimuthDeg(timeMs, lat, lon) - bearingDeg) % 360.0
        if (d > 180.0) d = 360.0 - d
        return d <= halfWidthDeg
    }

    /**
     * Czy mapa ma być jasna: słońce wyżej niż 3° pod horyzontem (zmierzch cywilny jeszcze daje światło).
     * Bez znanej pozycji: stałe godziny 7:00–19:59 w [fallbackHour].
     */
    fun isDaylight(timeMs: Long, lat: Double?, lon: Double?, fallbackHour: Int): Boolean =
        if (lat == null || lon == null) fallbackHour in 7..19 else elevationDeg(timeMs, lat, lon) > -3.0

    /**
     * Jeden motyw dla mapy, paneli i ekranu samochodu: "light" / "dark" wprost, a "auto" według słońca
     * w danym miejscu i dniu (jak w Mapach Google: ciemno od zmierzchu do świtu).
     */
    fun isDark(theme: String, timeMs: Long, lat: Double?, lon: Double?, fallbackHour: Int): Boolean = when (theme) {
        "dark" -> true
        "light" -> false
        else -> !isDaylight(timeMs, lat, lon, fallbackHour)
    }

    private fun mod(x: Double, m: Double): Double = ((x % m) + m) % m
}
