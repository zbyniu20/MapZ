package com.motonav.app

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import kotlin.math.abs
import kotlin.math.log2

/** Jeden krok ruchu: gdzie jest pojazd, jak obrócony i jak ustawiona kamera. */
data class FollowFrame(
    val lat: Double,
    val lon: Double,
    val bearing: Double,
    val zoom: Double,
    val tilt: Double,
    val padLeft: Double,
    val padTop: Double,
    val padRight: Double,
    val padBottom: Double,
    val moveCamera: Boolean,
    val along: Double? = null,      // pozycja na trasie (metry od startu), gdy jedziesz po trasie
    val routeGen: Int = 0           // numer trasy (zmienia się po przeliczeniu)
)

/**
 * Płynny, jednostajny ruch pojazdu i kamery.
 * GPS podaje pozycję co ok. sekundę. Zamiast skakać, każdy nowy odczyt jest osiągany
 * liniowo od bieżącego położenia w czasie równym odstępowi między odczytami.
 * Efekt: stałe tempo ruchu i płynny zoom, bez przystanków i przeskoków.
 */
class SmoothFollower(private val onFrame: (FollowFrame) -> Unit) {

    /** Punkt i kierunek drogi w danym miejscu trasy: ruch po łukach drogi zamiast na skróty. */
    var routeProjector: ((Double) -> Pair<GeoPoint, Double>?)? = null

    private val handler = Handler(Looper.getMainLooper())
    private var target: FollowFrame? = null
    private var from: FollowFrame? = null
    private var current: FollowFrame? = null
    private var t0 = 0L
    private var intervalMs = 1000L
    private var frameMs = 16L
    private var lastTargetMs = 0L
    private var wanted = false
    private var running = false

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            step()
            if (running) handler.postDelayed(this, frameMs)   // 60 kl./s w ruchu, 30 kl./s przy powolnych zmianach
        }
    }

    fun start() {
        wanted = true
        kick()
    }

    fun stop() {
        wanted = false
        running = false
        handler.removeCallbacks(tick)
    }

    /** Nowy odczyt pozycji: od bieżącego położenia płynnie do niego w czasie ok. 1 s. */
    fun setTarget(frame: FollowFrame) {
        val now = SystemClock.uptimeMillis()
        val c = current
        target = frame
        if (c == null || abs(frame.lat - c.lat) > 0.01 || abs(frame.lon - c.lon) > 0.01) {
            // Pierwszy odczyt albo duży skok (przerwa w GPS): ustawiamy od razu
            current = frame
            from = frame
            running = false
            onFrame(frame)
            lastTargetMs = now
            return
        }
        from = c
        t0 = now
        intervalMs = (now - lastTargetMs).coerceIn(400L, 2000L)
        // Pełne 60 klatek tylko wtedy, gdy obraz naprawdę się zmienia (jazda, obrót, zoom)
        val moveM = Geo.distance(GeoPoint(c.lat, c.lon), GeoPoint(frame.lat, frame.lon))
        val turn = abs(((frame.bearing - c.bearing + 540.0) % 360.0) - 180.0)
        frameMs = if (moveM > 3.0 || turn > 2.0 || abs(frame.zoom - c.zoom) > 0.05 || abs(frame.tilt - c.tilt) > 1.0) 16L else 33L
        lastTargetMs = now
        kick()
    }

    private fun kick() {
        if (wanted && !running && target != null && from != null) {
            running = true
            handler.post(tick)
        }
    }

    private fun step() {
        val t = target ?: return
        val f0 = from ?: return
        val f = ((SystemClock.uptimeMillis() - t0).toDouble() / intervalMs).coerceIn(0.0, 1.0)
        val frame = lerp(f0, t, f)
        current = frame
        onFrame(frame)
        if (f >= 1.0) running = false
    }

    private fun lerp(a: FollowFrame, b: FollowFrame, f: Double): FollowFrame {
        val dBearing = ((b.bearing - a.bearing + 540.0) % 360.0) - 180.0
        fun mix(x: Double, y: Double) = x + (y - x) * f
        // Jazda po trasie: przesuwamy się wzdłuż drogi (także po łuku zakrętu), ze stałą prędkością
        val aAl = a.along
        val bAl = b.along
        val proj = routeProjector
        if (aAl != null && bAl != null && proj != null && a.routeGen == b.routeGen && abs(bAl - aAl) < 400.0) {
            val al = mix(aAl, bAl)
            val pb = proj(al)
            if (pb != null) {
                return FollowFrame(
                    lat = pb.first.lat,
                    lon = pb.first.lon,
                    bearing = pb.second,
                    zoom = mix(a.zoom, b.zoom),
                    tilt = mix(a.tilt, b.tilt),
                    padLeft = mix(a.padLeft, b.padLeft),
                    padTop = mix(a.padTop, b.padTop),
                    padRight = mix(a.padRight, b.padRight),
                    padBottom = mix(a.padBottom, b.padBottom),
                    moveCamera = b.moveCamera,
                    along = al,
                    routeGen = b.routeGen
                )
            }
        }
        return FollowFrame(
            lat = mix(a.lat, b.lat),
            lon = mix(a.lon, b.lon),
            bearing = (a.bearing + dBearing * f + 360.0) % 360.0,
            zoom = mix(a.zoom, b.zoom),
            tilt = mix(a.tilt, b.tilt),
            padLeft = mix(a.padLeft, b.padLeft),
            padTop = mix(a.padTop, b.padTop),
            padRight = mix(a.padRight, b.padRight),
            padBottom = mix(a.padBottom, b.padBottom),
            moveCamera = b.moveCamera,
            // Po dojściu do celu pamiętamy jego pozycję na trasie: kolejny odcinek znów jedzie po drodze,
            // a nie po prostej między punktami (wcześniej ruch „po cięciwie” zostawał już do końca jazdy)
            along = if (f >= 1.0) b.along else null,
            routeGen = if (f >= 1.0) b.routeGen else 0
        )
    }
}

/**
 * Oddalenie zależne od rodzaju drogi (w skali zoomu, ujemne = mapa się oddala):
 * droga krajowa ×3, autostrada ×4 (w miastach bez zmian).
 */
fun roadZoomBonus(limitKmh: Int?, speedKmh: Int?): Double {
    val ref = limitKmh ?: speedKmh ?: 0
    return when {
        ref >= 100 -> -log2(4.0)  // autostrada: oddalenie ×4
        ref >= 70 -> -log2(3.0)   // droga krajowa: oddalenie ×3
        else -> 0.0               // miasto
    }
}


/** Pomija klatki, w których nic się widocznie nie zmienia (mniej pracy dla mapy, ta sama płynność). */
class FrameGate {
    private var last: FollowFrame? = null

    fun changed(f: FollowFrame): Boolean {
        val l = last
        val moved = l == null ||
                abs(f.lat - l.lat) > 2e-7 || abs(f.lon - l.lon) > 2e-7 ||
                abs(((f.bearing - l.bearing + 540.0) % 360.0) - 180.0) > 0.1 ||
                abs(f.zoom - l.zoom) > 0.003 || abs(f.tilt - l.tilt) > 0.1 ||
                abs(f.padTop - l.padTop) > 0.5 || abs(f.padBottom - l.padBottom) > 0.5 ||
                abs(f.padLeft - l.padLeft) > 0.5 || abs(f.padRight - l.padRight) > 0.5 ||
                f.moveCamera != l.moveCamera
        if (moved) last = f
        return moved
    }
}