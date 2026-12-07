package com.MapZ.app

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** Klasy nazw miejscowości z kafli mapy, które bierzemy pod uwagę. */
internal val PLACE_CLASSES = setOf("city", "town", "village", "suburb", "hamlet", "neighbourhood", "quarter")

/** Co o miejscu, w którym jesteś, wiemy w jeździe bez trasy (panel auta): droga, miejscowość i limit. */
internal data class FreeDriveInfo(val road: String? = null, val place: String? = null, val limitKmh: Int? = null)

/** Odcinek drogi z kafla mapy, blisko pojazdu: [distPx] to odległość od pojazdu na ekranie. */
internal data class RoadCandidate(val name: String?, val ref: String?, val cls: String, val distPx: Float)

/** Nazwa miejscowości z kafla mapy: [distPx] to odległość od pojazdu na ekranie. */
internal data class PlaceCandidate(val name: String, val cls: String, val distPx: Float)

/** Wybór drogi i miejscowości z cech mapy (czysta logika, bez MapLibre). */
internal object RoadPicker {
    private val roadRank = listOf("motorway", "trunk", "primary", "secondary", "tertiary", "minor", "residential", "service")
    private val bigPlaces = setOf("city", "town", "village")

    /** Droga pod pojazdem: numer (np. „N242”) albo nazwa. Dalej niż [maxPx] od pojazdu nie zgadujemy. */
    fun road(candidates: List<RoadCandidate>, maxPx: Float = 70f): String? {
        val named = candidates.filter { it.distPx <= maxPx && (!it.name.isNullOrBlank() || !it.ref.isNullOrBlank()) }
        val nearest = named.minOfOrNull { it.distPx } ?: return null
        // Ulice równoległe w podobnej odległości (do 12 px od najbliższej): wyższa klasa drogi wygrywa
        val best = named.filter { it.distPx <= nearest + 12f }
            .minWith(compareBy({ roadRank.indexOf(it.cls).let { r -> if (r < 0) 99 else r } }, { it.distPx }))
        return best.ref?.takeIf { it.isNotBlank() } ?: best.name
    }

    /** Najbliższe miasto, miasteczko albo wieś; dopiero gdy nie ma żadnej, najbliższa mniejsza nazwa. */
    fun place(candidates: List<PlaceCandidate>): String? {
        val named = candidates.filter { it.name.isNotBlank() }
        val pool = named.filter { it.cls in bigPlaces }.ifEmpty { named }
        return pool.minByOrNull { it.distPx }?.name
    }

    /** „N242 · Heerhugowaard”: elementy, których nie znamy, pomijamy. */
    fun join(road: String?, place: String?): String =
        listOfNotNull(road?.takeIf { it.isNotBlank() }, place?.takeIf { it.isNotBlank() }).joinToString(" · ")

    /** Kierunek jazdy jako skrót strony świata (0° = północ). */
    fun compass(bearingDeg: Double): String {
        val names = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val i = Math.floorMod(Math.round(bearingDeg / 45.0).toInt(), 8)
        return names[i]
    }
}

/** GPX z kilku ostatnich punktów (wejście do /match serwera). */
internal fun trailGpx(points: List<GeoPoint>): String {
    val sb = StringBuilder("""<?xml version="1.0" encoding="UTF-8"?><gpx version="1.1" creator="MapZ"><trk><trkseg>""")
    points.forEach { sb.append("<trkpt lat=\"").append(it.lat).append("\" lon=\"").append(it.lon).append("\"/>") }
    return sb.append("</trkseg></trk></gpx>").toString()
}

/**
 * Limit prędkości w jeździe bez trasy: z krótkiego śladu GPS serwer (/match) odczytuje limit drogi, którą jedziesz.
 * Zapytanie najwyżej co [MIN_GAP_MS] i dopiero po przejechaniu [MIN_MOVE_M], więc to kilka drobnych żądań na godzinę.
 * Limit jest ważny przez [VALID_MS] albo [VALID_M] jazdy; potem znika, zamiast pokazywać nieaktualną wartość.
 */
internal class FreeDriveLimitSource(private val scope: CoroutineScope) {
    var limitKmh: Int? = null
        private set
    private val trail = ArrayDeque<GeoPoint>()
    private var lastCallMs = 0L
    private var lastCallPoint: GeoPoint? = null
    private var limitAtMs = 0L
    private var limitPoint: GeoPoint? = null
    private var job: Job? = null

    /** Zwraca true, gdy limit się zmienił (panel ma się odświeżyć). */
    fun onLocation(loc: GeoPoint?, speedKmh: Int?, online: Boolean, nowMs: Long, changed: () -> Unit): Boolean {
        if (loc == null) return false
        val last = trail.lastOrNull()
        if (last == null || Geo.distance(last, loc) >= TRAIL_STEP_M) {
            trail.addLast(loc)
            while (trail.size > TRAIL_MAX) trail.removeFirst()
        }
        var dirty = false
        val lp = limitPoint
        if (limitKmh != null && (nowMs - limitAtMs > VALID_MS || (lp != null && Geo.distance(lp, loc) > VALID_M))) {
            limitKmh = null
            dirty = true
        }
        val moved = lastCallPoint?.let { Geo.distance(it, loc) } ?: Double.MAX_VALUE
        if (online && (speedKmh ?: 0) >= 15 && trail.size >= 4 && job?.isActive != true &&
            nowMs - lastCallMs >= MIN_GAP_MS && moved >= MIN_MOVE_M) {
            lastCallMs = nowMs
            lastCallPoint = loc
            val points = trail.toList()
            job = scope.launch {
                val found = try {
                    RouteApi.matchTrack(trailGpx(points), "auto").speedLimits.lastOrNull()?.kmh
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null    // brak limitu to nie błąd: po prostu nie pokazujemy znaku
                }
                if (found != limitKmh) {
                    limitKmh = found
                    limitAtMs = android.os.SystemClock.elapsedRealtime()
                    limitPoint = points.last()
                    changed()
                } else if (found != null) {
                    limitAtMs = android.os.SystemClock.elapsedRealtime()
                    limitPoint = points.last()
                }
            }
        }
        return dirty
    }

    fun reset() {
        job?.cancel()
        trail.clear()
        limitKmh = null
        lastCallPoint = null
    }

    private companion object {
        const val TRAIL_STEP_M = 25.0
        const val TRAIL_MAX = 8
        const val MIN_GAP_MS = 45_000L
        const val MIN_MOVE_M = 250.0
        const val VALID_MS = 120_000L
        const val VALID_M = 800.0
    }
}
