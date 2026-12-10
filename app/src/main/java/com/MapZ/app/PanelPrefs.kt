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
    const val NORMAL_FRACTION = 0.34f
    const val SMALL_FRACTION = 0.28f
    /** Bezwzględny limit szerokości kolumny (dp): na szerokich telefonach ułamek dawał połowę ekranu zasłoniętą panelami. */
    const val MAX_PANEL_DP = 330f

    /** Szerokość lewej kolumny paneli (dp) na ekranie szerokim na [screenDp]: ułamek, ale nie więcej niż [MAX_PANEL_DP]. */
    fun panelWidthDp(screenDp: Float, fraction: Float): Float = minOf(screenDp * fraction, MAX_PANEL_DP)

    fun widthFraction(size: String): Float = if (size == "small") SMALL_FRACTION else NORMAL_FRACTION

    /** Przezroczystość z ustawień (procenty) jako ułamek 0,6-1; mniej niż 60% robi panel nieczytelnym. */
    fun opacity(percent: Int): Float = percent.coerceIn(60, 100) / 100f

    /** Dolna karta w poziomie ma z lewej margines wycięcia ekranu i tyle dp wewnętrznego odstępu (GmNav: wycięcie + padding 12 dp). */
    const val PANEL_PADDING_DP = 12f
    /** Odstęp znacznika pojazdu od prawej krawędzi kolumny paneli. */
    const val VEHICLE_GAP_DP = 40f
    /** Znacznik nie stoi dalej niż ten ułamek szerokości (poza tym zbyt blisko prawej krawędzi), ani bliżej niż [MIN_VEHICLE_X] (patrz niżej). */
    const val MAX_VEHICLE_X = 0.62f
    /** Najmniejszy ułamek szerokości dla znacznika (kolumna paneli jest teraz wąska: do ok. 40% szerokości, nie więcej niż [MAX_PANEL_DP]). */
    const val MIN_VEHICLE_X = 0.50f

    /**
     * Lewy margines kamery (px) w poziomie, tak by znacznik pojazdu stał na prawo od faktycznej prawej krawędzi kolumny paneli:
     * krawędź = szer · [widthFraction] + [cutoutPx] + [PANEL_PADDING_DP], znacznik x = krawędź + [VEHICLE_GAP_DP], w granicach
     * [MIN_VEHICLE_X]..[MAX_VEHICLE_X] szerokości. Kamera centruje środek obszaru bez lewego marginesu, więc margines = 2·x − szer.
     * [density] = piksele na dp. Ta sama pozycja ma być w aucie (CarMapRenderer).
     */
    fun landscapeLeftPadding(widthPx: Float, widthFraction: Float, cutoutPx: Float, density: Float): Float {
        if (widthPx <= 0f) return 0f
        val edge = minOf(widthPx * widthFraction, MAX_PANEL_DP * density) + cutoutPx + PANEL_PADDING_DP * density
        val x = (edge + VEHICLE_GAP_DP * density).coerceIn(widthPx * MIN_VEHICLE_X, widthPx * MAX_VEHICLE_X)
        return 2f * x - widthPx
    }

    /** Ułamek szerokości ekranu zostający na mapę przy lewej kolumnie panelu (z marginesem 24 dp na szerokości [screenDp]). */
    fun mapShare(size: String, screenDp: Float): Float = 1f - panelWidthDp(screenDp, widthFraction(size)) / screenDp - 24f / screenDp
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
