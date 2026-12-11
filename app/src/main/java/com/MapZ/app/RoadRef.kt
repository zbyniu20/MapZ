package com.MapZ.app

/** Rodzaj numeru drogi: od niego zależy kolor plakietki (jak na tablicach: autostrady niebieskie, europejskie zielone, krajowe żółte). */
internal enum class RoadRefKind { MOTORWAY, EURO, NATIONAL }

internal data class RoadRefInfo(val label: String, val kind: RoadRefKind)

/** Stan prędkości względem limitu: od niego zależy kolor obwódki znaku ograniczenia. */
internal enum class SpeedState { NONE, OK, OVER, FAR_OVER }

internal object RoadRef {
    /** Powyżej limitu o tyle km/h pokazujemy baner „zdecydowanie za szybko” (ten sam próg ma obwódka znaku). */
    const val FAR_OVER_KMH = 20

    // Całe pole musi być numerem (A7, N240, E22, S8, DK7, DW 123, B96); zwykła nazwa ulicy nie pasuje
    private val RE = Regex("^(A|S|E|N|DK|DW|B)\\s?(\\d{1,4})([A-Za-z])?$")

    fun parse(text: String?): RoadRefInfo? {
        val t = text?.trim()?.replace(' ', ' ') ?: return null
        val m = RE.matchEntire(t) ?: return null
        val prefix = m.groupValues[1]
        val kind = when (prefix) {
            "A", "S" -> RoadRefKind.MOTORWAY
            "E" -> RoadRefKind.EURO
            else -> RoadRefKind.NATIONAL
        }
        return RoadRefInfo(prefix + m.groupValues[2] + m.groupValues[3], kind)
    }

    fun speedState(speedKmh: Int?, limit: Int?): SpeedState = when {
        limit == null || speedKmh == null -> SpeedState.NONE
        speedKmh > limit + FAR_OVER_KMH -> SpeedState.FAR_OVER
        speedKmh > limit -> SpeedState.OVER
        else -> SpeedState.OK
    }

    /** Kolory plakietki: tło i tekst (ARGB). */
    fun background(kind: RoadRefKind): Int = when (kind) {
        RoadRefKind.MOTORWAY -> 0xFF1A5FB4.toInt()
        RoadRefKind.EURO -> 0xFF1E7A3C.toInt()
        RoadRefKind.NATIONAL -> 0xFFF6C700.toInt()
    }

    fun foreground(kind: RoadRefKind): Int = if (kind == RoadRefKind.NATIONAL) 0xFF1A1A1A.toInt() else 0xFFFFFFFF.toInt()

    /** Kolor obwódki stanu prędkości: zielony w limicie, bursztynowy powyżej, czerwony przy dużym przekroczeniu. */
    fun stateColor(state: SpeedState): Int = when (state) {
        SpeedState.OK -> 0xFF2FA84F.toInt()
        SpeedState.OVER -> 0xFFF0A020.toInt()
        SpeedState.FAR_OVER -> 0xFFD62828.toInt()
        SpeedState.NONE -> 0
    }
}
