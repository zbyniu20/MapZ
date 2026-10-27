package com.motonav.app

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

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Wyznacza trasę przez podane punkty. Funkcja blokująca:
     * wywołuj ją tylko w tle (Dispatchers.IO).
     *
     * Profile: "auto" (najszybsza), "kreta", "bardzo" (bardzo kręta).
     */
    fun route(waypoints: List<GeoPoint>, profile: String, avoid: AvoidOptions = AvoidOptions()): RouteResult {
        require(waypoints.size >= 2) { "Potrzebne są co najmniej 2 punkty" }
        val body = baseBody(waypoints, profile, avoid)
        return send(body)
    }

    /**
     * Pętla (wycieczka z powrotem do startu) o podanej długości.
     * Zmiana "seed" daje inną pętlę z tego samego miejsca.
     */
    fun roundTrip(start: GeoPoint, distanceM: Int, seed: Long, profile: String, avoid: AvoidOptions): RouteResult {
        val body = baseBody(listOf(start), profile, avoid)
            .put("algorithm", "round_trip")
            .put("round_trip.distance", distanceM)
            .put("round_trip.seed", seed)
        return try {
            send(body)
        } catch (e: Exception) {
            // Niektóre ustawienia serwera wymagają wyłączenia przyspieszenia LM dla pętli
            send(body.put("lm.disable", true))
        }
    }

    private fun baseBody(waypoints: List<GeoPoint>, profile: String, avoid: AvoidOptions): JSONObject {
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
        // "Bardzo kręta": jeszcze mocniej omijamy proste odcinki, drogi główne i zabudowę
        if (profile == "bardzo") {
            priority.put(rule("curvature >= 0.95", "0.5"))
            priority.put(rule("road_class == PRIMARY || road_class == SECONDARY", "0.6"))
            priority.put(rule("road_class == RESIDENTIAL || urban_density == RESIDENTIAL", "0.6"))
        }
        // Unikanie: bardzo mocno zniechęcamy do danych dróg (ale nie blokujemy całkiem,
        // żeby trasa dała się wyznaczyć, jeśli nie ma innego wyjścia)
        if (avoid.highways) priority.put(rule("road_class == MOTORWAY || road_class == TRUNK", "0.01"))
        if (avoid.ferries) priority.put(rule("road_environment == FERRY", "0.01"))
        if (avoid.unpaved) priority.put(
            rule("surface == GRAVEL || surface == UNPAVED || surface == DIRT || surface == GROUND || surface == SAND", "0.01")
        )
        if (priority.length() > 0) body.put("custom_model", JSONObject().put("priority", priority))
        return body
    }

    private fun send(body: JSONObject): RouteResult {
        val request = Request.Builder()
            .url("${SERVER_URL.trim().trimEnd('/')}/route")
            .post(body.toString().toRequestBody("application/json".toMediaType()))
            .build()

        client.newCall(request).execute().use { response ->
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
