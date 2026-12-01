package com.MapZ.app

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Choreographer
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.log2
import kotlin.math.sin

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
    val routeGen: Int = 0,          // numer trasy (zmienia się po przeliczeniu)
    val speedMps: Double? = null,   // prędkość z GPS (m/s): dzięki niej ruch płynie dalej między odczytami
    val northUp: Boolean = false,   // true: bearing to tylko kierunek jazdy (strzałka), a kamera zostaje skierowana na północ
    val accuracyM: Float? = null,   // dokładność odczytu GPS (m): martwa strefa na postoju i promień koła dokładności
    val bearingKnown: Boolean = true // false: kierunek niewiarygodny, strzałki nie rysujemy (neutralny znacznik)
)

/**
 * Płynny, naturalny ruch pojazdu i kamery.
 *
 * GPS podaje pozycję co ok. sekundę. Zamiast dochodzić do każdego odczytu osobnym odcinkiem
 * (co dawało zmiany tempa i przystanki), znacznik jedzie ciągle: jego prędkość zmienia się łagodnie
 * (jak sprężyna z tłumieniem), a między odczytami dojeżdża dalej według prędkości z GPS.
 * Na trasie ruch idzie dokładnie po drodze (także po łukach zakrętów), nigdy po prostej „na skróty”.
 * Kierunek, zoom i przesunięcie kamery są wygładzone w czasie, a klatki liczone w rytm odświeżania ekranu.
 */
class SmoothFollower(
    /** Najkrótszy odstęp między klatkami: telefon ok. 60 klatek/s, ekran samochodu 30 (tyle, ile i tak pokaże). */
    private val minFrameNs: Long = MIN_FRAME_NS,
    private val onFrame: (FollowFrame) -> Unit
) {

    /** Punkt i kierunek drogi w danym miejscu trasy: ruch po łukach drogi zamiast na skróty. */
    var routeProjector: ((Double) -> Pair<GeoPoint, Double>?)? = null

    private val handler = Handler(Looper.getMainLooper())
    private var choreographer: Choreographer? = null

    private var target: FollowFrame? = null
    private var fixMs = 0L            // kiedy ostatnio zmieniła się zmierzona pozycja
    private var wanted = false
    private var running = false
    private var initialized = false
    private var lastNs = 0L

    // Pokazywany stan (to, co widać na ekranie)
    private var lat = 0.0
    private var lon = 0.0
    private var bearing = 0.0
    private var zoom = 0.0
    private var tilt = 0.0
    private var padL = 0.0
    private var padT = 0.0
    private var padR = 0.0
    private var padB = 0.0

    // Ruch po trasie: pozycja i prędkość wzdłuż trasy (metry, m/s)
    private var inRoute = false
    private var sAlong = 0.0
    private var vAlong = 0.0
    private var routeGen = 0
    // Przesunięcie na czas przejścia z ruchu swobodnego na trasę (zanika, żeby nie było skoku)
    private var offLat = 0.0
    private var offLon = 0.0

    // Ruch swobodny (poza trasą): prędkość w stopniach na sekundę
    private var vLat = 0.0
    private var vLon = 0.0
    // Ekstrapolacja w ruchu swobodnym ma histerezę (włącza się od ok. 7,6 km/h, wyłącza poniżej 5 km/h)
    private var extrapOn = false
    private val zoomFilter = ZoomFilter()

    private val frameCb = object : Choreographer.FrameCallback {
        override fun doFrame(frameTimeNanos: Long) {
            if (!running) return
            val keep = step(frameTimeNanos)
            if (keep && running) choreographer?.postFrameCallback(this) else running = false
        }
    }

    fun start() {
        wanted = true
        kick()
    }

    /** Wymusza jedną klatkę z bieżącą pozycją (np. gdy właśnie załadował się styl mapy). */
    fun refresh() {
        if (initialized) kick()
    }

    fun stop() {
        wanted = false
        running = false
        handler.removeCallbacksAndMessages(null)
        choreographer?.removeFrameCallback(frameCb)
    }

    /** Nowy odczyt pozycji. Może być wywołany kilka razy dla tego samego odczytu: nie psuje to ruchu. */
    fun setTarget(raw: FollowFrame) {
        val old = target
        var frame = raw
        val speed = raw.speedMps
        if (initialized && old != null && speed != null) {
            // Martwa strefa na postoju: dryf GPS rzędu kilku metrów nie przesuwa celu (znacznik stoi, a nie „pływa”)
            val moved = movedM(old, raw)
            if (FollowerMath.inDeadZone(speed, moved, raw.accuracyM)) frame = raw.copy(lat = old.lat, lon = old.lon, along = old.along)
        }
        target = frame
        extrapOn = FollowerMath.extrapolationOn(extrapOn, (frame.speedMps ?: 0.0).coerceAtLeast(0.0))
        if (!initialized || abs(frame.lat - lat) > 0.01 || abs(frame.lon - lon) > 0.01) {
            // Pierwszy odczyt albo duży skok (przerwa w GPS): ustawiamy od razu
            snapTo(frame)
            return
        }
        if (old == null || !samePosition(old, frame)) fixMs = SystemClock.uptimeMillis()
        kick()
    }

    /** O ile metrów nowy odczyt różni się od dotychczasowego celu (wzdłuż trasy, a poza trasą w linii prostej). */
    private fun movedM(a: FollowFrame, b: FollowFrame): Double {
        val aa = a.along
        val ba = b.along
        if (aa != null && ba != null && a.routeGen == b.routeGen) return abs(ba - aa)
        val dLat = (b.lat - a.lat) * M_PER_DEG
        val dLon = (b.lon - a.lon) * M_PER_DEG * cos(Math.toRadians(a.lat))
        return Math.hypot(dLat, dLon)
    }

    private fun samePosition(a: FollowFrame, b: FollowFrame): Boolean {
        val aa = a.along
        val ba = b.along
        return if (aa != null && ba != null && a.routeGen == b.routeGen) abs(aa - ba) < 0.02
        else abs(a.lat - b.lat) < 2e-8 && abs(a.lon - b.lon) < 2e-8
    }

    private fun snapTo(f: FollowFrame) {
        initialized = true
        fixMs = SystemClock.uptimeMillis()
        lat = f.lat; lon = f.lon; bearing = f.bearing
        zoom = f.zoom; tilt = f.tilt
        padL = f.padLeft; padT = f.padTop; padR = f.padRight; padB = f.padBottom
        offLat = 0.0; offLon = 0.0; vLat = 0.0; vLon = 0.0
        val al = f.along
        inRoute = al != null && routeProjector != null
        sAlong = al ?: 0.0
        vAlong = (f.speedMps ?: 0.0).coerceAtLeast(0.0)
        routeGen = f.routeGen
        zoomFilter.reset()
        onFrame(f)
        kick()
    }

    private fun kick() {
        if (!wanted || running || target == null) return
        running = true
        lastNs = 0L
        handler.post {
            if (running) {
                val c = choreographer ?: Choreographer.getInstance().also { choreographer = it }
                c.postFrameCallback(frameCb)
            }
        }
    }

    /** Jedna klatka. Zwraca false, gdy wszystko stoi w miejscu (wtedy przestajemy liczyć klatki). */
    private fun step(ns: Long): Boolean {
        val t = target ?: return false
        // Przy ekranach 90/120 Hz liczymy ok. 60 klatek/s: mapa nie nadąża szybciej, a rytm zostaje równy
        if (lastNs != 0L && ns - lastNs < minFrameNs) return true
        val dt = if (lastNs == 0L) 0.016 else ((ns - lastNs) / 1e9).coerceIn(0.001, 0.1)
        lastNs = ns

        val nowMs = SystemClock.uptimeMillis()
        // Do ok. 2 s po odczycie jedziemy dalej z prędkością z GPS (np. gdy odczyt się spóźnia); potem hamujemy łagodnie
        val te = ((nowMs - fixMs) / 1000.0).coerceIn(0.0, MAX_EXTRAP_S)
        val live = te < MAX_EXTRAP_S
        val rawSpeed = (t.speedMps ?: 0.0).coerceAtLeast(0.0)
        val speed = if (live) rawSpeed else 0.0
        var settled = speed <= 0.05

        // --- Kamera: zoom (asymetrycznie, wolniej niż pozycja), pochylenie i marginesy dochodzą płynnie ---
        val kCam = 1.0 - exp(-dt / CAMERA_TAU_S)
        zoom = zoomFilter.step(zoom, t.zoom, dt, nowMs)
        tilt += (t.tilt - tilt) * kCam
        padL += (t.padLeft - padL) * kCam
        padT += (t.padTop - padT) * kCam
        padR += (t.padRight - padR) * kCam
        padB += (t.padBottom - padB) * kCam
        if (abs(t.zoom - zoom) > 0.002 || abs(t.tilt - tilt) > 0.05 ||
            abs(t.padLeft - padL) > 0.3 || abs(t.padTop - padT) > 0.3 ||
            abs(t.padRight - padR) > 0.3 || abs(t.padBottom - padB) > 0.3) settled = false

        // --- Pozycja ---
        val wasRoute = inRoute
        val proj = routeProjector
        val ta = t.along
        var desiredBearing = t.bearing
        var routed = false
        if (ta != null && proj != null) {
            if (!inRoute || routeGen != t.routeGen || abs(ta - sAlong) > 400.0) {
                // Wejście na trasę albo nowa trasa: zaczynamy od zmierzonego miejsca,
                // a różnicę względem tego, co było widać, rozmywamy w czasie (bez skoku)
                val p0 = proj(ta)
                if (p0 != null) {
                    offLat = lat - p0.first.lat
                    offLon = lon - p0.first.lon
                    if (abs(offLat) > 0.0006 || abs(offLon) > 0.0009) { offLat = 0.0; offLon = 0.0 }
                    sAlong = ta
                    vAlong = speed
                    routeGen = t.routeGen
                    inRoute = true
                } else {
                    inRoute = false
                }
            }
            if (inRoute) {
                // Sprężyna z tłumieniem: pozycja dąży do przewidywanej, a prędkość do prędkości z GPS
                val sPred = ta + speed * te
                val e = sPred - sAlong
                // Prędkość sprężyny ograniczona do ok. 3× prędkości z GPS, nigdy ujemna; przy błędzie > 70 m przeskok
                val st = FollowerMath.stepAlong(sAlong, vAlong, sPred, speed, dt, OMEGA)
                sAlong = st.s
                vAlong = st.v
                val pb = proj(sAlong)
                if (pb != null) {
                    val k = exp(-dt / OFFSET_TAU_S)
                    offLat *= k
                    offLon *= k
                    lat = pb.first.lat + offLat
                    lon = pb.first.lon + offLon
                    desiredBearing = pb.second
                    routed = true
                    if (abs(e) > 0.05 || abs(vAlong - speed) > 0.05 ||
                        abs(offLat) > 2e-7 || abs(offLon) > 2e-7) settled = false
                } else {
                    inRoute = false
                }
            }
        } else {
            inRoute = false
        }

        if (!routed) {
            // Poza trasą: ta sama sprężyna, ale po szerokości i długości geograficznej
            val cosLat = cos(Math.toRadians(lat)).coerceAtLeast(0.2)
            if (wasRoute) {
                // Zejście z trasy: zachowujemy kierunek i tempo ruchu, żeby nie było przystanku
                val r = Math.toRadians(bearing)
                vLat = vAlong * cos(r) / M_PER_DEG
                vLon = vAlong * sin(r) / (M_PER_DEG * cosLat)
                offLat = 0.0
                offLon = 0.0
            }
            val br = Math.toRadians(t.bearing)
            // Prędkość docelowa: poniżej progu ekstrapolacji (z histerezą) i po MAX_EXTRAP_S zero. Pozycję docelową zostawiamy
            // w miejscu ekstrapolacji (te jest ograniczone), więc po 2 s znacznik się zatrzymuje, a nie cofa („gumka”)
            val extrapSpeed = if (extrapOn) rawSpeed else 0.0
            val velSpeed = if (live) extrapSpeed else 0.0
            val tvLat = velSpeed * cos(br) / M_PER_DEG
            val tvLon = velSpeed * sin(br) / (M_PER_DEG * cosLat)
            val eLat = t.lat + extrapSpeed * cos(br) / M_PER_DEG * te - lat
            val eLon = t.lon + extrapSpeed * sin(br) / (M_PER_DEG * cosLat) * te - lon
            val errM = Math.hypot(eLat * M_PER_DEG, eLon * M_PER_DEG * cosLat)
            if (errM > FollowerMath.SNAP_M) {
                lat += eLat; lon += eLon; vLat = tvLat; vLon = tvLon
            } else {
                vLat += (OMEGA * OMEGA * eLat + 2.0 * OMEGA * (tvLat - vLat)) * dt
                vLon += (OMEGA * OMEGA * eLon + 2.0 * OMEGA * (tvLon - vLon)) * dt
                val capped = FollowerMath.clampMagnitude(vLon * M_PER_DEG * cosLat, vLat * M_PER_DEG, FollowerMath.speedCap(rawSpeed))
                vLon = capped.first / (M_PER_DEG * cosLat)
                vLat = capped.second / M_PER_DEG
                lat += vLat * dt
                lon += vLon * dt
            }
            if (abs(eLat) > 2e-7 || abs(eLon) > 2e-7 ||
                abs(vLat - tvLat) > 5e-7 || abs(vLon - tvLon) > 5e-7) settled = false
        }

        // --- Kierunek: łagodny obrót po najkrótszej drodze (na zakręcie kamera nie „strzela”) ---
        val db = ((desiredBearing - bearing) % 360.0 + 540.0) % 360.0 - 180.0
        bearing = ((bearing + db * (1.0 - exp(-dt / BEARING_TAU_S))) % 360.0 + 360.0) % 360.0
        if (abs(db) > 0.05) settled = false

        onFrame(
            FollowFrame(
                lat = lat, lon = lon, bearing = bearing, zoom = zoom, tilt = tilt,
                padLeft = padL, padTop = padT, padRight = padR, padBottom = padB,
                moveCamera = t.moveCamera,
                along = if (inRoute) sAlong else null,
                routeGen = if (inRoute) routeGen else 0,
                speedMps = t.speedMps,
                northUp = t.northUp,
                accuracyM = t.accuracyM,
                bearingKnown = t.bearingKnown
            )
        )
        return !settled
    }

    private companion object {
        const val OMEGA = 3.5                    // sztywność sprężyny: mniej = łagodniej, więcej = szybciej dogania GPS
        const val MAX_EXTRAP_S = 2.0             // jak długo jedziemy dalej bez nowego odczytu
        const val CAMERA_TAU_S = 0.35            // czas dochodzenia pochylenia i marginesów (zoom: ZoomFilter, wolniej i asymetrycznie)
        const val BEARING_TAU_S = 0.18           // czas dochodzenia kierunku
        const val OFFSET_TAU_S = 0.7             // zanikanie przesunięcia przy wejściu na trasę
        const val MIN_FRAME_NS = 14_500_000L     // ok. 60 klatek/s
        const val M_PER_DEG = 111_320.0          // metrów na stopień szerokości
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


/**
 * Pochylenie kamery w nawigacji zależne od prędkości (w stopniach).
 * Wolno (miasto): 40°, szybko (od 90 km/h): 58° - motocyklista patrzy dalej przed siebie.
 * Tuż przed manewrem (ostatnie 150 m) wraca łagodnie do 40°, żeby skrzyżowanie było czytelne.
 * Funkcja jest ciągła (bez progów), więc kamera nie szarpie przy wahaniach prędkości z GPS.
 */
fun navTilt(speedKmh: Int?, nearestManeuverM: Double): Double {
    val v = (speedKmh ?: 0).coerceIn(10, 90)
    val bySpeed = 40.0 + (v - 10) / 80.0 * 18.0
    val approach = ((nearestManeuverM - 50.0) / 100.0).coerceIn(0.0, 1.0)   // 0 przy <=50 m, 1 przy >=150 m
    return 40.0 + (bySpeed - 40.0) * approach
}


/** Pomija klatki, w których nic się widocznie nie zmienia (mniej pracy dla mapy, ta sama płynność). */
class FrameGate {
    private var last: FollowFrame? = null

    /** Zapomina ostatnią klatkę: następna zostanie uznana za zmienioną. */
    fun reset() {
        last = null
    }

    fun changed(f: FollowFrame): Boolean {
        val l = last
        val moved = l == null ||
                abs(f.lat - l.lat) > 2e-7 || abs(f.lon - l.lon) > 2e-7 ||
                abs(((f.bearing - l.bearing + 540.0) % 360.0) - 180.0) > 0.1 ||
                abs(f.zoom - l.zoom) > 0.003 || abs(f.tilt - l.tilt) > 0.1 ||
                abs(f.padTop - l.padTop) > 0.5 || abs(f.padBottom - l.padBottom) > 0.5 ||
                abs(f.padLeft - l.padLeft) > 0.5 || abs(f.padRight - l.padRight) > 0.5 ||
                f.moveCamera != l.moveCamera || f.northUp != l.northUp || f.bearingKnown != l.bearingKnown ||
                f.accuracyM != l.accuracyM
        if (moved) last = f
        return moved
    }
}
