package com.MapZ.app

import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Zdarzenia z NDW (Holandia): wypadki, pojazdy i przeszkody na jezdni. Serwer (mapz-ndw-update) co 2 minuty pobiera
 * dane z opendata.ndw.nu i odfiltrowuje mało pewne zgłoszenia; tu czytamy ten mały plik i zostawiamy to,
 * co leży na naszej trasie i w naszym kierunku. Wynik ma ten sam typ co utrudnienia z TomToma, więc korzysta z tych
 * samych ostrzeżeń (kategorie: 1 wypadek, 14 pojazd na drodze, 20 przeszkoda).
 */
object NdwHazards {

    private const val MAX_AGE_S = 20 * 60     // dane starsze niż 20 min ignorujemy (serwer przestał je odświeżać)
    private const val MAX_OFF_ROUTE_M = 40.0

    /** Wołać z wątku IO. Rzuca wyjątek, gdy serwer nie odpowiada. */
    suspend fun alongRoute(route: RouteResult): List<TrafficIncident> {
        if (route.points.size < 2) return emptyList()
        val request = Request.Builder().url(NDW_URL).header("User-Agent", "MapZ/1.0").build()
        val client = Net.base.newBuilder().callTimeout(15, TimeUnit.SECONDS).build()
        val json = client.newCall(request).await().use { r ->
            if (!r.isSuccessful) throw java.io.IOException("HTTP ${r.code}")
            JSONObject(r.body?.string() ?: throw java.io.IOException("pusta odpowiedź"))
        }
        val fetchedAt = json.optLong("fetched_at")
        val arr = json.optJSONArray("items") ?: return emptyList()
        val items = (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Item(o.getDouble("lat"), o.getDouble("lon"), o.getInt("c"), if (o.isNull("b")) null else o.getInt("b"))
        }
        return select(items, fetchedAt, route, System.currentTimeMillis() / 1000)
    }

    /** Jedno zgłoszenie z pliku serwera: położenie, kategoria i (jeśli znany) kierunek ruchu w stopniach. */
    internal class Item(val lat: Double, val lon: Double, val category: Int, val bearing: Int?)

    /**
     * Zdarzenia, które leżą na trasie i w jej kierunku (czysta funkcja, bez sieci i JSON-a).
     * [fetchedAtSec] i [nowSec]: czas pobrania pliku przez serwer i bieżący czas (sekundy Unix).
     */
    internal fun select(items: List<Item>, fetchedAtSec: Long, route: RouteResult, nowSec: Long): List<TrafficIncident> {
        if (nowSec - fetchedAtSec > MAX_AGE_S || route.points.size < 2) return emptyList()
        val minLat = route.points.minOf { it.lat } - 0.001
        val maxLat = route.points.maxOf { it.lat } + 0.001
        val minLon = route.points.minOf { it.lon } - 0.002
        val maxLon = route.points.maxOf { it.lon } + 0.002
        val measure = NavigationEngine(route, computeCurves = false)
        val result = mutableListOf<TrafficIncident>()
        for (o in items) {
            if (o.lat !in minLat..maxLat || o.lon !in minLon..maxLon) continue
            val p = GeoPoint(o.lat, o.lon)
            val pr = measure.update(p)
            if (pr.distanceToRouteM > MAX_OFF_ROUTE_M) continue
            val along = measure.totalM - pr.remainingM
            // Kierunek jazdy zdarzenia: druga jezdnia autostrady nas nie dotyczy
            if (o.bearing != null) {
                var diff = Math.abs(o.bearing - measure.bearingAlong(along)) % 360
                if (diff > 180) diff = 360 - diff
                if (diff > 100) continue
            }
            result.add(TrafficIncident(p, o.category, "", 0, 0, along))
        }
        return result.sortedBy { it.alongM }
    }
}
