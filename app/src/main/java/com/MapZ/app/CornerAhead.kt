package com.MapZ.app

import kotlin.math.abs
import kotlin.math.roundToLong

/**
 * Zakręt przed pojazdem (wstęga zakrętów w aucie): kierunek, ostrość 2–6 i położenie na trasie.
 * [key] (początek zakrętu, zaokrąglony do metra) jest stały, gdy pojazd jedzie, więc widok rozpoznaje ten sam zakręt
 * i animuje tylko przesunięcie, bez migania.
 */
data class Corner(
    val startM: Double,
    val endM: Double,
    val left: Boolean,
    /** 2–6 (6 = najostrzejszy). Klasa 1 (łagodny łuk) nie trafia na listę. */
    val severity: Int,
    val radiusM: Double,
    val angleDeg: Double
) {
    val key: Long get() = startM.roundToLong()
}

/**
 * Wykrywanie kolejnych zakrętów z krzywizny ze znakiem ([CurveProfile.buildSigned]): czysta logika, bez Androida.
 *
 * Zakręt to ciąg siatki o tym samym znaku, w którym |k| przekracza próg wejścia (z histerezą wyjścia). Łuki o tym samym
 * kierunku, oddzielone krótkim odcinkiem, łączymy w jeden; zmiana znaku (zakręt „S”) zawsze rozdziela. Odrzucamy
 * łuki o małym łącznym skręcie (szum geometrii) i te, które wypadają na manewr (skrzyżowanie, rondo): ten pokazuje karta
 * manewru. Progi ostrości są wstępne i wymagają kalibracji na trasach.
 */
object CornerAhead {
    /** |k| powyżej tego (promień poniżej 350 m) zaczyna zakręt. */
    const val ENTER_K = 1.0 / 350.0
    /** Zakręt trwa, dopóki |k| jest powyżej tego (promień poniżej 450 m): histereza przeciw drganiom na progu. */
    const val EXIT_K = 1.0 / 450.0
    /** Łuki tego samego kierunku bliższe niż tyle metrów łączymy w jeden zakręt. */
    const val MERGE_GAP_M = 25.0
    /** Mniejszy łączny skręt (stopnie) to szum albo łagodne ugięcie drogi, nie zakręt. */
    const val MIN_ANGLE_DEG = 20.0
    /** Do ilu zakrętów pokazujemy na wstędze. */
    const val MAX_SHOWN = 4
    /** Jak daleko przed pojazdem szukamy zakrętów do wstęgi (m). Duży, bo na prostych odcinkach kolejny zakręt bywa za kilka km, a lista ma się uzupełniać. */
    const val HORIZON_M = 5000.0

    /** Ostrość 1–6 z najmniejszego promienia: 6 < 25 m, 5 < 40, 4 < 70, 3 < 120, 2 < 200, 1 < 350, 0 = prosta. */
    fun severityOf(radiusM: Double): Int = when {
        radiusM < 25.0 -> 6
        radiusM < 40.0 -> 5
        radiusM < 70.0 -> 4
        radiusM < 120.0 -> 3
        radiusM < 200.0 -> 2
        radiusM < 350.0 -> 1
        else -> 0
    }

    private class Run(var from: Int, var to: Int, val left: Boolean, var maxK: Double, var angle: Double)

    /**
     * Wszystkie zakręty (klasa ≥ 2) w podanej próbce siatki. [maneuverZones]: (odległość manewru, margines), jak w
     * [NavigationEngine.maneuverZones]. Zakręt dotykający końca próbki jest pomijany (jego zasięg jest jeszcze niepełny),
     * tak samo jak ten przycięty przez jej początek.
     */
    fun detect(samples: List<SignedCurvePoint>, maneuverZones: List<Pair<Double, Double>> = emptyList()): List<Corner> {
        if (samples.size < 3) return emptyList()
        val step = samples[1].alongM - samples[0].alongM
        if (step <= 0.0) return emptyList()
        val runs = ArrayList<Run>()
        var cur: Run? = null
        for (i in samples.indices) {
            val k = samples[i].k
            val a = abs(k)
            val c = cur
            if (c != null) {
                if (a >= EXIT_K && (k > 0) == c.left) {
                    c.to = i; c.maxK = maxOf(c.maxK, a); c.angle += a * step
                    continue
                }
                runs.add(c); cur = null
            }
            if (a >= ENTER_K) cur = Run(i, i, k > 0, a, a * step)
        }
        val tail = cur
        if (tail != null) {
            // Zakręt dotyka końca próbki: zasięg i ostrość nie są jeszcze pewne
            runs.add(tail)
        }
        // Łączenie bliskich łuków tego samego kierunku
        val merged = ArrayList<Run>()
        for (r in runs) {
            val prev = merged.lastOrNull()
            if (prev != null && prev.left == r.left && (r.from - prev.to) * step <= MERGE_GAP_M) {
                prev.to = r.to; prev.maxK = maxOf(prev.maxK, r.maxK); prev.angle += r.angle
            } else merged.add(r)
        }
        val lastIdx = samples.size - 1
        val out = ArrayList<Corner>()
        for (r in merged) {
            if (r.to >= lastIdx) continue
            // Zakręt przycięty przez początek próbki ma niepewny początek (klucz by się przesuwał): pomijamy, chyba że to początek trasy
            if (r.from == 0 && samples[0].alongM > 0.0) continue
            val angleDeg = Math.toDegrees(r.angle)
            if (angleDeg < MIN_ANGLE_DEG) continue
            val start = samples[r.from].alongM
            val end = samples[r.to].alongM
            if (maneuverZones.any { (a, margin) -> a in (start - margin)..(end + margin) }) continue
            val radius = 1.0 / r.maxK
            val sev = severityOf(radius)
            if (sev < 2) continue
            out.add(Corner(start, end, r.left, sev, radius, angleDeg))
        }
        return out
    }

    /** Gdy do początku zakrętu zostaje mniej niż tyle metrów (na ekranie „0 m”), zakręt znika, a lista przesuwa się na następny. */
    const val ENTERED_WITHIN_M = 5.0

    /**
     * Zakręty do pokazania: te, do których początku jest jeszcze co najmniej [ENTERED_WITHIN_M] (wjazd w zakręt, „0 m”,
     * zdejmuje go z listy od razu), najwyżej [max], w kolejności jazdy i nie dalej niż [horizonM].
     */
    fun upcoming(
        corners: List<Corner>, alongM: Double, max: Int = MAX_SHOWN, horizonM: Double = HORIZON_M
    ): List<Corner> = corners
        .filter { it.startM - alongM >= ENTERED_WITHIN_M && it.startM - alongM <= horizonM }
        .sortedBy { it.startM }
        .take(max)
}
