package com.MapZ.app

import org.json.JSONObject
import java.util.Locale

/** Rodzaj stałego zagrożenia przy drodze (dane OpenStreetMap). */
enum class RoadHazardKind(val title: String, val spoken: String?) {
    LEVEL_CROSSING("Przejazd kolejowy", "Przejazd kolejowy"),
    SCHOOL("Szkoła", null)          // tylko pasek: komunikat głosowy przy każdej szkole byłby uciążliwy
}

/** Zagrożenie leżące na trasie: [alongM] to odległość od początku trasy. */
data class RoadHazard(val point: GeoPoint, val kind: RoadHazardKind, val alongM: Double)

/**
 * Przejazdy kolejowe i szkoły przy trasie (Overpass). Przejścia dla pieszych pomijamy celowo: w mieście są co kilkadziesiąt
 * metrów, więc ostrzeżenie byłoby fałszywym alarmem. Wołać z wątku IO.
 */
object RoadHazardSearch {
    private const val CHUNK_M = 40_000.0
    private const val MAX_CHUNKS = 6
    private const val MAX_OFF_ROUTE_M = 35.0

    suspend fun alongRoute(route: RouteResult): List<RoadHazard> {
        if (route.points.size < 2) return emptyList()
        val engine = NavigationEngine(route, computeCurves = false)
        val total = engine.totalM
        val count = Math.ceil(total / CHUNK_M).toInt().coerceIn(1, MAX_CHUNKS)
        val found = LinkedHashMap<String, JSONObject>()
        for (i in 0 until count) {
            val start = i * CHUNK_M
            val poly = engine.segment(start, minOf(total, start + CHUNK_M))
            if (poly.size < 2) continue
            val bbox = String.format(
                Locale.US, "%.5f,%.5f,%.5f,%.5f",
                poly.minOf { it.lat } - 0.001, poly.minOf { it.lon } - 0.002, poly.maxOf { it.lat } + 0.001, poly.maxOf { it.lon } + 0.002
            )
            val query = "[out:json][timeout:20];(" +
                    "node[\"railway\"=\"level_crossing\"]($bbox);" +
                    "nwr[\"amenity\"=\"school\"]($bbox);" +
                    ");out center;"
            val els = try {
                overpassFast(query, timeoutS = 20).optJSONArray("elements")
            } catch (e: kotlin.coroutines.cancellation.CancellationException) {
                throw e
            } catch (e: Exception) {
                null    // odcinek bez odpowiedzi: ostrzeżenia tylko z pozostałych
            } ?: continue
            for (k in 0 until els.length()) {
                val e = els.getJSONObject(k)
                found[e.optString("type") + ":" + e.optLong("id")] = e
            }
        }
        return select(found.values.mapNotNull { parse(it) }, route)
    }

    /** Element z Overpassa sprowadzony do tego, co potrzebne: położenie (punkt albo środek obszaru) i znaczniki. */
    internal class Osm(val lat: Double, val lon: Double, val railway: String?, val amenity: String?)

    private fun parse(e: JSONObject): Osm? {
        val tags = e.optJSONObject("tags") ?: return null
        val center = e.optJSONObject("center")
        val lat = if (e.has("lat")) e.getDouble("lat") else center?.optDouble("lat", Double.NaN) ?: return null
        val lon = if (e.has("lon")) e.getDouble("lon") else center?.optDouble("lon", Double.NaN) ?: return null
        return Osm(lat, lon, tags.optString("railway").ifBlank { null }, tags.optString("amenity").ifBlank { null })
    }

    /** Zagrożenia z odpowiedzi Overpassa, które leżą przy trasie (czysta funkcja, testowana bez sieci i JSON-a). */
    internal fun select(elements: List<Osm>, route: RouteResult): List<RoadHazard> {
        val measure = NavigationEngine(route, computeCurves = false)
        val out = mutableListOf<RoadHazard>()
        for (e in elements) {
            val kind = when {
                e.railway == "level_crossing" -> RoadHazardKind.LEVEL_CROSSING
                e.amenity == "school" -> RoadHazardKind.SCHOOL
                else -> continue
            }
            if (e.lat.isNaN() || e.lon.isNaN()) continue
            val p = GeoPoint(e.lat, e.lon)
            val pr = measure.update(p)
            if (pr.distanceToRouteM > MAX_OFF_ROUTE_M) continue
            out.add(RoadHazard(p, kind, measure.totalM - pr.remainingM))
        }
        return out.sortedBy { it.alongM }
    }
}
