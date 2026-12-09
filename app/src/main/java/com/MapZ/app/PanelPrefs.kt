package com.MapZ.app

import androidx.compose.runtime.compositionLocalOf

/**
 * Ustawienia wyglądu paneli nawigacji (rozmiar w poziomie, przezroczystość), dla GmNav.
 * Podawane przez [LocalPanelPrefs] z MapScreen, żeby nie rozdymać podpisów ekranów.
 */
data class PanelPrefs(val widthFraction: Float = PanelPrefsLogic.NORMAL_FRACTION, val opacity: Float = 1f)

val LocalPanelPrefs = compositionLocalOf { PanelPrefs() }

object PanelPrefsLogic {
    /** Szerokość lewej kolumny paneli w poziomie jako ułamek szerokości ekranu. */
    const val NORMAL_FRACTION = 0.46f
    const val SMALL_FRACTION = 0.36f

    fun widthFraction(size: String): Float = if (size == "small") SMALL_FRACTION else NORMAL_FRACTION

    /**
     * Lewy margines kamery w poziomie. Znacznik ma stać jak najbliżej środka ekranu (tak jak w aucie), ale nie pod lewą
     * kolumną paneli: x = max(środek, prawa krawędź kolumny + [gapPx]). Margines „przesuwa” środek widoku o połowę
     * swojej wartości, więc leftPad = 2·x − szerokość.
     */
    fun landscapeLeftPadPx(widthPx: Double, columnFraction: Float, columnInsetPx: Double, gapPx: Double): Double {
        val columnRight = widthPx * columnFraction + columnInsetPx
        val x = maxOf(widthPx / 2.0, columnRight + gapPx)
        return (2.0 * x - widthPx).coerceAtLeast(0.0)
    }

    /** Przezroczystość z ustawień (procenty) jako ułamek 0,6-1; mniej niż 60% robi panel nieczytelnym. */
    fun opacity(percent: Int): Float = percent.coerceIn(60, 100) / 100f

    /** Ułamek szerokości ekranu zostający na mapę przy lewej kolumnie panelu (z marginesem 24 dp na szerokości [screenDp]). */
    fun mapShare(size: String, screenDp: Float): Float = 1f - widthFraction(size) - 24f / screenDp
}

/** Dodatkowe pola panelu jazdy do wyboru w Ustawieniach (jedna linijka pod licznikiem). */
enum class PanelField(val label: String) {
    CLOCK("Godzina"),
    BATTERY("Bateria telefonu"),
    GPS("Dokładność GPS"),
    TRIP("Czas jazdy")
}

object PanelInfo {
    fun encode(set: Set<PanelField>): String = PanelField.values().filter { it in set }.joinToString(",") { it.name }

    fun parse(text: String): Set<PanelField> =
        text.split(',').mapNotNull { n -> PanelField.values().firstOrNull { it.name == n.trim() } }.toSet()

    /**
     * Linijka z wybranych pól w stałej kolejności (godzina, bateria, GPS, czas jazdy); pola bez danych są pomijane.
     * [clock] to gotowa godzina „HH:mm”, [batteryPct] procent baterii, [gpsAccM] dokładność w metrach, [tripMs] czas jazdy.
     */
    fun line(fields: Set<PanelField>, clock: String, batteryPct: Int?, gpsAccM: Float?, tripMs: Long): String? {
        val parts = mutableListOf<String>()
        if (PanelField.CLOCK in fields) parts.add(clock)
        if (PanelField.BATTERY in fields && batteryPct != null) parts.add("bat. $batteryPct%")
        if (PanelField.GPS in fields && gpsAccM != null) parts.add("GPS ±${Math.round(gpsAccM)} m")
        if (PanelField.TRIP in fields) {
            val min = (tripMs / 60_000L).coerceAtLeast(0L)
            parts.add(if (min >= 60) "jazda ${min / 60} h ${min % 60} min" else "jazda $min min")
        }
        return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ")
    }
}
