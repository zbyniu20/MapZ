package com.motonav.app

import okhttp3.FormBody
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.concurrent.TimeUnit

private val extrasClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(40, TimeUnit.SECONDS)
    .build()

/** Punkty co około [stepM] metrów wzdłuż trasy (do zapytań o stacje i pogodę). */
fun samplePointsAlong(route: RouteResult, stepM: Double, max: Int): List<GeoPoint> {
    if (route.points.size < 2) return route.points
    val engine = NavigationEngine(route)
    val total = engine.totalM
    val count = (total / stepM).toInt().coerceIn(1, max - 1)
    return (0..count).map { i -> engine.pointAlong(total * i / count) }
}

// =====================================================================
// Stacje paliw wzdłuż trasy (dane OpenStreetMap, serwer Overpass)
// =====================================================================

data class FuelStation(
    val name: String,
    val point: GeoPoint,
    val distanceFromStartM: Double
)

object FuelSearch {

    private const val OVERPASS_URL = "https://overpass-api.de/api/interpreter"

    /** Funkcja blokująca: wywołuj tylko w tle. Szuka stacji do ok. 700 m od trasy. */
    fun alongRoute(route: RouteResult): List<FuelStation> {
        val samples = samplePointsAlong(route, stepM = 1500.0, max = 150)
        val coords = samples.joinToString(",") {
            String.format(Locale.US, "%.5f,%.5f", it.lat, it.lon)
        }
        val query = "[out:json][timeout:25];node[\"amenity\"=\"fuel\"](around:700,$coords);out body 80;"

        val request = Request.Builder()
            .url(OVERPASS_URL)
            .header("User-Agent", "MotoNav/1.0 (prywatna aplikacja)")
            .post(FormBody.Builder().add("data", query).build())
            .build()

        val engine = NavigationEngine(route)
        extrasClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Wyszukiwarka stacji niedostępna (kod ${response.code})")
            val json = JSONObject(response.body?.string() ?: "{}")
            val elements = json.optJSONArray("elements") ?: return emptyList()
            val list = mutableListOf<FuelStation>()
            for (i in 0 until elements.length()) {
                val e = elements.getJSONObject(i)
                val tags = e.optJSONObject("tags")
                val name = listOf(tags?.optString("brand", ""), tags?.optString("name", ""))
                    .firstOrNull { !it.isNullOrBlank() } ?: "Stacja paliw"
                val p = GeoPoint(e.getDouble("lat"), e.getDouble("lon"))
                // Odległość od startu: liczymy, gdzie na trasie leży stacja
                val along = engine.totalM - engine.update(p).remainingM
                list.add(FuelStation(name, p, along))
            }
            return list.sortedBy { it.distanceFromStartM }
        }
    }
}

// =====================================================================
// Pogoda na trasie (darmowe Open-Meteo, bez klucza)
// =====================================================================

data class WeatherPoint(
    val label: String,
    val temperatureC: Int,
    val rainChance: Int,
    val windKmh: Int
)

object WeatherService {

    /** Pogoda na starcie, w połowie i na mecie, o godzinie, kiedy tam będziesz. Funkcja blokująca. */
    fun alongRoute(route: RouteResult): List<WeatherPoint> {
        if (route.points.size < 2) return emptyList()
        val engine = NavigationEngine(route)
        val places = listOf(
            Triple("Start", engine.pointAlong(0.0), 0L),
            Triple("Połowa", engine.pointAlong(engine.totalM / 2), route.timeMs / 2),
            Triple("Cel", engine.pointAlong(engine.totalM), route.timeMs)
        )

        val url = "https://api.open-meteo.com/v1/forecast".toHttpUrl().newBuilder()
            .addQueryParameter("latitude", places.joinToString(",") { String.format(Locale.US, "%.4f", it.second.lat) })
            .addQueryParameter("longitude", places.joinToString(",") { String.format(Locale.US, "%.4f", it.second.lon) })
            .addQueryParameter("hourly", "temperature_2m,precipitation_probability,wind_speed_10m")
            .addQueryParameter("forecast_days", "2")
            .addQueryParameter("timezone", "Europe/Amsterdam")
            .build()

        val request = Request.Builder().url(url).header("User-Agent", "MotoNav/1.0").build()
        extrasClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Pogoda niedostępna (kod ${response.code})")
            val body = response.body?.string() ?: return emptyList()
            // Przy kilku miejscach Open-Meteo zwraca listę, przy jednym pojedynczy obiekt
            val results: List<JSONObject> = if (body.trimStart().startsWith("[")) {
                val arr = org.json.JSONArray(body)
                (0 until arr.length()).map { arr.getJSONObject(it) }
            } else listOf(JSONObject(body))

            val zone = ZoneId.of("Europe/Amsterdam")
            val fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:00")
            return places.mapIndexedNotNull { i, (label, _, offsetMs) ->
                val hourly = results.getOrNull(i)?.optJSONObject("hourly") ?: return@mapIndexedNotNull null
                val target = LocalDateTime.now(zone).plus(offsetMs, ChronoUnit.MILLIS).format(fmt)
                val times = hourly.getJSONArray("time")
                var idx = 0
                for (t in 0 until times.length()) {
                    if (times.getString(t) == target) { idx = t; break }
                }
                WeatherPoint(
                    label = label,
                    temperatureC = hourly.getJSONArray("temperature_2m").optDouble(idx, 0.0).toInt(),
                    rainChance = hourly.getJSONArray("precipitation_probability").optInt(idx, 0),
                    windKmh = hourly.getJSONArray("wind_speed_10m").optDouble(idx, 0.0).toInt()
                )
            }
        }
    }

    fun icon(rainChance: Int): String = when {
        rainChance >= 60 -> "🌧"
        rainChance >= 30 -> "🌦"
        else -> "☀"
    }
}
