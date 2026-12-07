package com.MapZ.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext

/** Miejsce przy trasie: [aheadM] to przybliżona droga od pojazdu do punktu trasy najbliższego temu miejscu. */
data class RoutePoi(val place: Place, val aheadM: Double)

/**
 * Wyszukiwanie miejsc (kawa, parking, WC, sklep...) przy trasie przed pojazdem, dla ekranu auta.
 * Zapytania idą w kilku punktach trasy (kategoria ma promień ok. 5 km), a wyniki zostają tylko te
 * w wąskim korytarzu przy samej trasie, posortowane wg drogi do przodu.
 */
object RoutePoiSearch {
    const val CORRIDOR_M = 1500.0       // najdalej tyle metrów od trasy
    const val QUERY_STEP_M = 8000.0     // co ile metrów trasy pytamy serwer
    const val MAX_AHEAD_M = 30_000.0    // jak daleko przed pojazd sięgamy
    const val CORRIDOR_STEP_M = 1000.0  // gęstość punktów korytarza

    /**
     * Czysta logika: z [candidates] zostawia miejsca w odległości do [corridorM] od któregoś z punktów [corridor]
     * (punkt i leży [firstAheadM] + i × [stepM] metrów przed pojazdem), bez duplikatów, najbliższe z przodu pierwsze.
     */
    fun nearRoute(
        candidates: List<Place>,
        corridor: List<GeoPoint>,
        stepM: Double,
        firstAheadM: Double,
        corridorM: Double = CORRIDOR_M
    ): List<RoutePoi> {
        if (corridor.isEmpty()) return emptyList()
        val seen = HashSet<String>()
        val out = ArrayList<RoutePoi>()
        for (p in candidates) {
            val key = "${(p.point.lat * 20000).toLong()}:${(p.point.lon * 20000).toLong()}"
            if (!seen.add(key)) continue
            var best = -1
            var bestD = Double.MAX_VALUE
            for (i in corridor.indices) {
                val d = Geo.distance(p.point, corridor[i])
                if (d < bestD) { bestD = d; best = i }
            }
            if (best >= 0 && bestD <= corridorM) out.add(RoutePoi(p, firstAheadM + best * stepM))
        }
        return out.sortedBy { it.aheadM }
    }

    /**
     * Miejsca z kategorii [category] przy trasie przed pojazdem (od [alongM] metrów od startu).
     * Rzuca wyjątek tylko wtedy, gdy zawiodły wszystkie zapytania (brak sieci / serwery nie odpowiadają).
     */
    suspend fun ahead(route: RouteResult, alongM: Double, category: PoiCategory): List<RoutePoi> =
        withContext(Dispatchers.Default) {
            val engine = NavigationEngine(route, computeCurves = false)
            val from = alongM.coerceIn(0.0, engine.totalM)
            val to = minOf(engine.totalM, from + MAX_AHEAD_M)
            if (to - from < 50.0) return@withContext emptyList()
            val count = ((to - from) / CORRIDOR_STEP_M).toInt().coerceAtLeast(1)
            val step = (to - from) / count
            val corridor = (0..count).map { engine.pointAlong(from + step * it) }
            val every = (QUERY_STEP_M / step).toInt().coerceAtLeast(1)
            val centers = corridor.filterIndexed { i, _ -> i % every == 0 }.take(4)

            val results = coroutineScope {
                centers.map { c -> async(Dispatchers.IO) { runCatching { PoiSearch.nearby(c, category) } } }.awaitAll()
            }
            val ok = results.filter { it.isSuccess }
            if (ok.isEmpty()) throw (results.firstOrNull()?.exceptionOrNull() ?: IllegalStateException("brak wyników"))
            nearRoute(ok.flatMap { it.getOrDefault(emptyList()) }, corridor, step, 0.0)
        }
}
