package com.motonav.app

import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** Czego unikać na trasie (Opcje trasy). */
data class AvoidOptions(
    val highways: Boolean = false,
    val ferries: Boolean = false,
    val unpaved: Boolean = false
) {
    val any get() = highways || ferries || unpaved
}

object RouteApi {

    // Adres serwera jest w osobnym pliku ServerConfig.kt

    private val client = Net.base.newBuilder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Wyznacza trasę przez podane punkty. Funkcja blokująca:
     * wywołuj ją tylko w tle (Dispatchers.IO).
     *
     * Profile: "auto" (najszybsza), "kreta", "bardzo" (bardzo kręta).
     */
    fun route(
        waypoints: List<GeoPoint>,
        profile: String,
        avoid: AvoidOptions = AvoidOptions(),
        blocked: List<GeoPoint> = emptyList()   // zamknięte drogi do ominięcia (z TomToma)
    ): RouteResult {
        require(waypoints.size >= 2) { "Potrzebne są co najmniej 2 punkty" }
        return try {
            sendWithFallback { ex -> baseBody(waypoints, profile, avoid, blocked, ex) }
        } catch (e: Exception) {
            // Gdy nie da się ominąć zamknięcia (np. jedyna droga), liczymy zwykłą trasę
            if (blocked.isNotEmpty()) sendWithFallback { ex -> baseBody(waypoints, profile, avoid, emptyList(), ex) } else throw e
        }
    }

    /**
     * Pętla (wycieczka z powrotem do startu) o podanej długości.
     * Serwer losuje kierunek. Gdy wylosowany punkt wypadnie np. w morzu
     * (częste przy wybrzeżu i na Afsluitdijk), próbujemy kilka razy z innym losowaniem.
     */
    fun roundTrip(start: GeoPoint, distanceM: Int, seed: Long, profile: String, avoid: AvoidOptions): RouteResult {
        var lastError: Exception? = null
        for (attempt in 0 until 8) {
            val build = { ex: Boolean ->
                baseBody(listOf(start), profile, avoid, emptyList(), ex)
                    .put("algorithm", "round_trip")
                    .put("round_trip.distance", distanceM)
                    .put("round_trip.seed", seed + attempt * 7919)
            }
            try {
                return sendWithFallback(build)
            } catch (e: Exception) {
                lastError = e
                // Niektóre ustawienia serwera wymagają wyłączenia przyspieszenia LM dla pętli
                if (e.message?.contains("lm", ignoreCase = true) == true ||
                    e.message?.contains("not supported", ignoreCase = true) == true
                ) {
                    try {
                        return sendWithFallback { ex -> build(ex).put("lm.disable", true) }
                    } catch (e2: Exception) {
                        lastError = e2
                    }
                }
            }
        }
        val msg = lastError?.message ?: ""
        if (msg.contains("Could not find a valid point", ignoreCase = true) ||
            msg.contains("Cannot find point", ignoreCase = true)
        ) {
            error("Nie udało się wyznaczyć pętli z tego miejsca — wokół jest dużo wody lub brak dróg. " +
                    "Spróbuj krótszej pętli albo zacznij kawałek dalej w głąb lądu.")
        }
        throw lastError ?: IllegalStateException("Nie udało się wyznaczyć pętli")
    }

    private fun baseBody(
        waypoints: List<GeoPoint>,
        profile: String,
        avoid: AvoidOptions,
        blocked: List<GeoPoint> = emptyList(),
        extras: Boolean = true
    ): JSONObject {
        val points = JSONArray()
        waypoints.forEach { points.put(JSONArray().put(it.lon).put(it.lat)) }

        val body = JSONObject()
            .put("points", points)
            .put("profile", if (profile == "bardzo") "kreta" else profile)
            .put("points_encoded", false)
            .put("locale", "pl")
            .put("instructions", true)
            .put("details", JSONArray().put("max_speed"))

        val priority = JSONArray()
        // "Kręta": mocniej niż na serwerze omijamy proste odcinki i drogi szybkiego ruchu
        if (profile == "kreta") {
            priority.put(rule("curvature >= 0.95", "0.65"))
            priority.put(rule("road_class == MOTORWAY || road_class == TRUNK", "0.35"))
        }
        // "Bardzo kręta": proste odcinki, drogi główne i zabudowa są silnie omijane
        if (profile == "bardzo") {
            priority.put(rule("curvature >= 0.95", "0.3"))
            priority.put(rule("curvature >= 0.85 && curvature < 0.95", "0.55"))
            priority.put(rule("road_class == MOTORWAY || road_class == TRUNK", "0.12"))
            priority.put(rule("road_class == PRIMARY || road_class == SECONDARY", "0.45"))
            priority.put(rule("road_class == RESIDENTIAL || urban_density == RESIDENTIAL", "0.45"))
            priority.put(rule("road_class == LIVING_STREET || urban_density == CITY", "0.3"))
        }
        // Wszystkie profile: bez ścieżek rowerowych i pieszych, bez parkingów, dojazdów do stacji
        // i dróg prywatnych (tylko gdy cel leży właśnie tam)
        if (extras) {
            priority.put(rule(
                "road_class == CYCLEWAY || road_class == PATH || road_class == FOOTWAY || " +
                        "road_class == PEDESTRIAN || road_class == BRIDLEWAY || road_class == STEPS", "0"))
            priority.put(rule("road_class == SERVICE", "0.05"))
            // Bez zawracania w punktach pośrednich (trasa przejeżdża przez punkt, a nie wjeżdża i wraca)
            if (waypoints.size > 2) body.put("pass_through", true)
            priority.put(rule("road_class == TRACK", "0.02"))
            priority.put(rule("road_access == PRIVATE || road_access == DESTINATION || road_access == DELIVERY", "0.1"))
        }
        // Unikanie: bardzo mocno zniechęcamy do danych dróg (ale nie blokujemy całkiem,
        // żeby trasa dała się wyznaczyć, jeśli nie ma innego wyjścia)
        if (avoid.highways) priority.put(rule("road_class == MOTORWAY || road_class == TRUNK", "0.01"))
        if (avoid.ferries) priority.put(rule("road_environment == FERRY", "0.01"))
        if (avoid.unpaved) priority.put(
            rule("surface == GRAVEL || surface == UNPAVED || surface == DIRT || surface == GROUND || surface == SAND", "0.01")
        )
        // Zamknięte drogi: mały kwadrat (ok. 80 m) wokół każdego zamknięcia, przez który trasa nie przejdzie
        val areas = JSONArray()
        blocked.take(20).forEachIndexed { i, p ->
            val dLat = 0.0004
            val dLon = 0.0006
            val ring = JSONArray()
                .put(JSONArray().put(p.lon - dLon).put(p.lat - dLat))
                .put(JSONArray().put(p.lon + dLon).put(p.lat - dLat))
                .put(JSONArray().put(p.lon + dLon).put(p.lat + dLat))
                .put(JSONArray().put(p.lon - dLon).put(p.lat + dLat))
                .put(JSONArray().put(p.lon - dLon).put(p.lat - dLat))
            areas.put(
                JSONObject().put("type", "Feature").put("id", "closed$i").put("properties", JSONObject())
                    .put("geometry", JSONObject().put("type", "Polygon").put("coordinates", JSONArray().put(ring)))
            )
            priority.put(rule("in_closed$i", "0"))
        }

        if (priority.length() > 0) {
            val model = JSONObject().put("priority", priority)
            if (areas.length() > 0) model.put("areas", JSONObject().put("type", "FeatureCollection").put("features", areas))
            body.put("custom_model", model)
        }
        return body
    }

    /**
     * Dokładne odwzorowanie śladu GPX (np. z Kurvigera, MyRoute-app, Calimoto):
     * serwer dopasowuje ślad do dróg i zwraca trasę z komunikatami głosowymi.
     */
    fun matchTrack(gpx: String, profile: String): RouteResult {
        val url = "${SERVER_URL.trim().trimEnd('/')}/match".toHttpUrl().newBuilder()
            .addQueryParameter("profile", if (profile == "bardzo") "kreta" else profile)
            .addQueryParameter("points_encoded", "false")
            .addQueryParameter("locale", "pl")
            .addQueryParameter("instructions", "true")
            .addQueryParameter("details", "max_speed")
            .addQueryParameter("gps_accuracy", "50")
            .build()
        val request = Request.Builder()
            .url(url)
            .post(gpx.toRequestBody("application/gpx+xml".toMediaType()))
            .build()
        return execute(request)
    }

    /** Czy serwer zna wszystkie użyte cechy dróg (jeśli nie, wysyłamy zapytanie bez dodatkowych reguł). */
    @Volatile
    private var extrasSupported = true

    private fun sendWithFallback(build: (Boolean) -> JSONObject): RouteResult {
        if (extrasSupported) {
            try {
                return send(build(true))
            } catch (e: IllegalStateException) {
                val m = (e.message ?: "").lowercase()
                // Tylko błąd w regułach (np. serwer nie zna „road_access”), a nie np. brak drogi w pobliżu punktu
                val modelError = listOf("road_access", "compile", "custom_model", "not available",
                    "encoded value", "pass_through").any { it in m }
                if (!modelError) throw e
                extrasSupported = false
            }
        }
        return send(build(false))
    }

    private fun send(body: JSONObject): RouteResult {
        val request = Request.Builder()
            .url("${SERVER_URL.trim().trimEnd('/')}/route")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .build()
        return execute(request)
    }

    /** Hasło serwera (wysyłane w nagłówku). Ustawiane z ustawień aplikacji. */
    @Volatile
    var serverKey: String = ""

    /**
     * Zapytanie z ponowieniem przy chwilowym braku sieci (np. tunel, słaby zasięg):
     * do 3 prób z rosnącą przerwą. Nie ponawiamy, gdy serwer odpowiedział błędem.
     */
    private fun callWithRetry(request: Request): okhttp3.Response {
        var last: java.io.IOException? = null
        repeat(3) { attempt ->
            try {
                return client.newCall(request).execute()
            } catch (e: java.net.UnknownHostException) {
                last = e
            } catch (e: java.net.ConnectException) {
                last = e
            } catch (e: java.net.NoRouteToHostException) {
                last = e
            } catch (e: java.net.SocketException) {
                last = e
            }
            if (attempt < 2) Thread.sleep(800L * (attempt + 1))
        }
        throw last ?: java.io.IOException("Brak połączenia z serwerem tras")
    }

    private fun execute(original: Request): RouteResult {
        val request = if (serverKey.isBlank()) original
        else original.newBuilder().header("X-MotoNav-Key", serverKey).build()
        callWithRetry(request).use { response ->
            if (response.code == 403) error("Serwer odrzucił połączenie: sprawdź „Hasło serwera” w ustawieniach")
            val text = response.body?.string() ?: error("Pusta odpowiedź serwera")
            val json = try {
                JSONObject(text)
            } catch (e: Exception) {
                error("Serwer nie odpowiada poprawnie (kod ${response.code}). Sprawdź, czy serwer działa (Started) i czy port 8989 jest Public.")
            }
            if (!response.isSuccessful) {
                error(json.optString("message", "Błąd serwera ${response.code}"))
            }

            val path = json.getJSONArray("paths").getJSONObject(0)

            // Punkty trasy. GraphHopper zwraca [długość, szerokość].
            val coords = path.getJSONObject("points").getJSONArray("coordinates")
            val routePoints = (0 until coords.length()).map { i ->
                val c = coords.getJSONArray(i)
                GeoPoint(lat = c.getDouble(1), lon = c.getDouble(0))
            }

            // Manewry
            val instructionsJson = path.optJSONArray("instructions")
            val instructions = if (instructionsJson == null) emptyList() else
                (0 until instructionsJson.length()).map { i ->
                    val ins = instructionsJson.getJSONObject(i)
                    Instruction(
                        text = ins.optString("text", ""),
                        sign = ins.optInt("sign", 0),
                        distanceM = ins.optDouble("distance", 0.0),
                        startIndex = ins.getJSONArray("interval").getInt(0)
                    )
                }

            // Ograniczenia prędkości: [[od, do, km/h], ...]
            val limitsJson = path.optJSONObject("details")?.optJSONArray("max_speed")
            val limits = mutableListOf<SpeedInterval>()
            if (limitsJson != null) {
                for (i in 0 until limitsJson.length()) {
                    val item = limitsJson.getJSONArray(i)
                    if (item.isNull(2)) continue
                    val kmh = item.optDouble(2, Double.NaN)
                    if (!kmh.isNaN() && kmh > 0 && kmh < 200) {
                        limits.add(SpeedInterval(item.getInt(0), item.getInt(1), kmh.toInt()))
                    }
                }
            }

            return RouteResult(
                points = routePoints,
                distanceM = path.getDouble("distance"),
                timeMs = path.getLong("time"),
                instructions = instructions,
                speedLimits = limits
            )
        }
    }

    private fun rule(condition: String, multiplyBy: String) =
        JSONObject().put("if", condition).put("multiply_by", multiplyBy)
}
