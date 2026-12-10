package com.MapZ.app

import androidx.compose.ui.graphics.Color
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * Pilnuje kontrastu (WCAG) tekstu, akcentów i ostrzeżeń we wszystkich czterech paletach
 * (Klasyczny/Bursztyn × ciemny/jasny) na telefonie i w aucie, żeby zmiana stylu nie obniżyła
 * czytelności w pełnym słońcu bez ostrzeżenia.
 */
class ContrastTest {
    private companion object {
        const val MAIN_TEXT = 7.0
        const val SECONDARY = 5.5
        const val ACCENT_WARNING = 5.5
        const val ICON = 4.5
        /** Elementy graficzne bez tekstu (tor licznika, kreski): WCAG 1.4.11. */
        const val GRAPHIC = 3.0
    }

    private val combos = listOf(
        Triple("Klasyczny ciemny", false, false), Triple("Klasyczny jasny", false, true),
        Triple("Bursztyn ciemny", true, false), Triple("Bursztyn jasny", true, true)
    )

    @After fun reset() { CockpitMode.amber = false; CockpitMode.light = false }

    private fun channel(v: Float): Double {
        val c = v.toDouble()
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun luminance(c: Color): Double =
        0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)

    private fun ratio(a: Color, b: Color): Double {
        val x = luminance(a); val y = luminance(b)
        return (maxOf(x, y) + 0.05) / (minOf(x, y) + 0.05)
    }

    private fun check(failures: MutableList<String>, name: String, fg: Color, bg: Color, min: Double, what: String) {
        val r = ratio(fg, bg)
        if (r < min) failures += "$name: $what ${"%.2f".format(r)}:1 < $min:1"
    }

    @Test fun phonePalettesMeetContrast() {
        val failures = mutableListOf<String>()
        for ((name, amber, light) in combos) {
            CockpitMode.amber = amber; CockpitMode.light = light
            val c = if (light) GmColors.Light else GmColors.Dark
            check(failures, name, c.sheetText, c.sheet, MAIN_TEXT, "tekst główny na panelu")
            check(failures, name, c.speedText, c.speedBg, MAIN_TEXT, "prędkość na tarczy")
            check(failures, name, c.sheetSub, c.sheet, SECONDARY, "tekst pomocniczy na panelu")
            check(failures, name, c.cardSub, c.card, SECONDARY, "tekst pomocniczy na karcie")
            check(failures, name, c.eta, c.sheet, ACCENT_WARNING, "czas dojazdu")
            check(failures, name, Cockpit.Accent, c.sheet, ACCENT_WARNING, "akcent jako tekst")
            check(failures, name, Cockpit.Danger, c.sheet, ACCENT_WARNING, "czerwień ostrzeżeń")
            check(failures, name, Cockpit.SoftRed, c.sheet, ACCENT_WARNING, "czerwień błędów")
            check(failures, name, Cockpit.Cool, c.sheet, ACCENT_WARNING, "niebieski odcinków")
            check(failures, name, Cockpit.SpeedOk, c.sheet, ACCENT_WARNING, "prędkość w limicie (zielona)")
            check(failures, name, Cockpit.SpeedWarn, c.sheet, ACCENT_WARNING, "prędkość ponad limit do 10 km/h (żółta)")
            check(failures, name, c.buttonIcon, c.button, ICON, "ikona przycisku")
            check(failures, name, Cockpit.Text, Cockpit.Panel, MAIN_TEXT, "tekst na Panel")
            check(failures, name, Cockpit.TextDim, Cockpit.Inset, SECONDARY, "tekst pomocniczy na Inset")
            check(failures, name, Cockpit.OnAccent, Cockpit.AccentFill, ICON, "napis na wypełnieniu akcentu")
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test fun carPalettesMeetContrast() {
        val failures = mutableListOf<String>()
        for ((name, amber, light) in combos) {
            CockpitMode.amber = amber; CockpitMode.light = light
            val p = CarPalette(light)
            val bg = Color(p.card)
            check(failures, "auto $name", Color(p.text), bg, MAIN_TEXT, "tekst główny")
            check(failures, "auto $name", Color(p.sub), bg, SECONDARY, "tekst pomocniczy")
            check(failures, "auto $name", Color(p.accent), bg, ACCENT_WARNING, "akcent")
            check(failures, "auto $name", Color(p.danger), bg, ACCENT_WARNING, "czerwień ostrzeżeń")
            check(failures, "auto $name", Color(p.speedOk), bg, ACCENT_WARNING, "prędkość zielona")
            check(failures, "auto $name", Color(p.speedWarn), bg, ACCENT_WARNING, "prędkość żółta")
            check(failures, "auto $name", Color(p.maneuver), bg, ACCENT_WARNING, "ikona manewru")
            if (light) check(failures, "auto $name", Color(p.track), bg, GRAPHIC, "tor i nieaktywne kreski licznika")
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}
