package com.MapZ.app

/*
 * Czysta geometria fotoradarów względem trasy (bez Androida i bez JSON-a), żeby dało się ją testować.
 */
object CameraGeometry {

    /** Do tylu metrów od linii trasy radar jest „na mojej drodze” z dowolnej strony. */
    const val NEAR_ANY_SIDE_M = 12.0

    /** Po prawej stronie kierunku jazdy (ruch prawostronny) bierzemy radary do tylu metrów, np. słupek przy poboczu. */
    const val NEAR_RIGHT_SIDE_M = 30.0

    /** Tag kierunku bardziej niż tyle stopni od osi trasy oznacza poprzeczną drogę (nie naszą). */
    const val MAX_AXIS_DIFF_DEG = 45.0

    /**
     * Czy fotoradar pilnuje MOJEGO pasa ruchu (jezdni, którą jedzie trasa), a nie przeciwnej jezdni czy bocznej ulicy.
     *  - Odległość: do 12 m od linii trasy z dowolnej strony albo do 30 m po prawej. Radar po lewej dalej niż 12 m
     *    to zwykle przeciwna jezdnia dwupasmówki.
     *  - Kierunek z OSM ([directionDeg], stopnie): w danych bywa raz kierunkiem ruchu, raz kierunkiem, w który patrzy
     *    kamera (sprawdzone na ok. 100 radarach przy drogach jednokierunkowych: 62% zgodnych, 37% przeciwnych),
     *    więc traktujemy go jako OŚ: odrzucamy tylko radar skierowany mniej więcej prostopadle do trasy.
     */
    fun onMyCarriageway(route: List<GeoPoint>, p: GeoPoint, directionDeg: Double?): Boolean {
        if (route.size < 2) return true
        val near = nearestSegment(route, p) ?: return true
        if (directionDeg != null) {
            val diff = Math.abs(((directionDeg - near.bearing + 540.0) % 360.0) - 180.0)   // 0..180
            val axisDiff = minOf(diff, 180.0 - diff)                                        // 0..90 niezależnie od zwrotu
            if (axisDiff > MAX_AXIS_DIFF_DEG) return false
        }
        return near.distanceM <= NEAR_ANY_SIDE_M || (near.rightSide && near.distanceM <= NEAR_RIGHT_SIDE_M)
    }

    class Nearest(val distanceM: Double, val bearing: Double, val rightSide: Boolean)

    /** Najbliższy odcinek trasy: odległość, kierunek odcinka (0 = północ) i czy punkt leży po jego prawej stronie. */
    fun nearestSegment(route: List<GeoPoint>, p: GeoPoint): Nearest? {
        val cosLat = Math.cos(Math.toRadians(p.lat))
        val mx = 111_320.0 * cosLat
        val my = 110_540.0
        var bestD = Double.MAX_VALUE
        var bestBearing = 0.0
        var bestCross = 0.0
        val reject = 150.0   // odcinki o ramce dalej niż tyle metrów od punktu pomijamy bez liczenia
        var i = 0
        while (i < route.size - 1) {
            val a = route[i]; val b = route[i + 1]
            i++
            val ax = (a.lon - p.lon) * mx; val ay = (a.lat - p.lat) * my
            val bx = (b.lon - p.lon) * mx; val by = (b.lat - p.lat) * my
            if ((ax > reject && bx > reject) || (ax < -reject && bx < -reject) ||
                (ay > reject && by > reject) || (ay < -reject && by < -reject)) continue
            val dx = bx - ax; val dy = by - ay
            val len2 = dx * dx + dy * dy
            if (len2 < 1e-6) continue
            val t = ((-ax) * dx + (-ay) * dy) / len2
            val tc = t.coerceIn(0.0, 1.0)
            val d = Math.hypot(ax + dx * tc, ay + dy * tc)
            if (d < bestD) {
                bestD = d
                bestBearing = (Math.toDegrees(Math.atan2(dx, dy)) + 360.0) % 360.0
                bestCross = dx * (-ay) - dy * (-ax)   // < 0: punkt po prawej stronie kierunku odcinka
            }
        }
        if (bestD == Double.MAX_VALUE) return null
        return Nearest(bestD, bestBearing, bestCross < 0)
    }

    /** „90”, „NE”, „north-east” → stopnie; „forward”/„backward”/inne → null. */
    fun compassToDegrees(s: String?): Double? {
        val t = s?.trim()?.lowercase()?.replace(';', ' ')?.split(' ')?.firstOrNull().orEmpty()
        if (t.isEmpty()) return null
        t.toDoubleOrNull()?.let { return ((it % 360.0) + 360.0) % 360.0 }
        return when (t) {
            "n", "north" -> 0.0
            "ne", "north-east", "northeast" -> 45.0
            "e", "east" -> 90.0
            "se", "south-east", "southeast" -> 135.0
            "s", "south" -> 180.0
            "sw", "south-west", "southwest" -> 225.0
            "w", "west" -> 270.0
            "nw", "north-west", "northwest" -> 315.0
            else -> null
        }
    }
}
