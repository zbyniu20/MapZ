package com.MapZ.app

import androidx.car.app.navigation.model.Maneuver

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow

// =====================================================================
// Czysta logika ekranu samochodu (bez Androida), żeby dało się ją testować jednostkowo
// =====================================================================

/**
 * Dzień/noc na ekranie auta: dokładnie ten sam motyw co na telefonie (Ustawienia → Motyw: Auto / Jasny / Ciemny; Auto = słońce
 * w miejscu i dniu roku). Sygnału dzień/noc od samego Android Auto (np. DHU zawsze zgłasza noc) celowo nie używamy.
 * Pozycję do liczenia słońca zaokrąglamy do 0,5° jak w MapScreen, żeby oba ekrany zawsze zgadzały się co do motywu.
 */
internal object CarNight {
    fun resolve(theme: String, timeMs: Long, lat: Double?, lon: Double?, fallbackHour: Int): Boolean =
        SunTimes.isDark(theme, timeMs, lat?.let { Math.round(it * 2) / 2.0 }, lon?.let { Math.round(it * 2) / 2.0 }, fallbackHour)

    /**
     * Czy ekran auta ma być ciemny. „dark” i „light” (wybór w Ustawieniach) wygrywają zawsze. W trybie „auto” noc zgłasza
     * host Android Auto ([hostDark]) ALBO słońce ([sunDark]): radia aftermarketowe nie zawsze zgłaszają noc, a jasna mapa
     * po zmroku oślepia, więc wystarczy jeden sygnał nocy. Koszt: listy i okna rysowane przez hosta mogą zostać jasne przy
     * ciemnej mapie.
     */
    fun carDark(theme: String, hostDark: Boolean?, sunDark: Boolean): Boolean = when (theme) {
        "dark" -> true
        "light" -> false
        else -> hostDark == true || sunDark
    }
}

/**
 * Bramka ruchu kamery: mapa auta przelicza płytki fotoradarów i latarnię tylko wtedy, gdy obraz naprawdę się
 * przesunął (o co najmniej [minPx] pikseli), obrócił, pochylił albo zmienił zoom. Przy stałej pozycji (postój)
 * oszczędza to rzutowanie punktów 30 razy na sekundę. Ostatnia „przyjęta” klatka zostaje punktem odniesienia,
 * więc powolny dryf też w końcu przekroczy próg.
 */
internal class FrameMotionGate(private val pixelRatio: Double, private val minPx: Double = 1.0) {
    private var has = false
    private var lat = 0.0
    private var lon = 0.0
    private var zoom = 0.0
    private var bearing = 0.0
    private var tilt = 0.0

    fun changed(lat: Double, lon: Double, zoom: Double, bearing: Double, tilt: Double): Boolean {
        if (has) {
            val dyM = (lat - this.lat) * 111_320.0
            val dxM = (lon - this.lon) * 111_320.0 * cos(Math.toRadians(lat))
            val metersPerPx = 78_271.517 * cos(Math.toRadians(lat)) / 2.0.pow(zoom) / pixelRatio
            val movedPx = Math.hypot(dxM, dyM) / metersPerPx.coerceAtLeast(1e-9)
            var db = abs(bearing - this.bearing) % 360.0
            if (db > 180.0) db = 360.0 - db
            if (movedPx < minPx && abs(zoom - this.zoom) < 0.003 && db < 0.15 && abs(tilt - this.tilt) < 0.3) return false
        }
        has = true
        this.lat = lat; this.lon = lon; this.zoom = zoom; this.bearing = bearing; this.tilt = tilt
        return true
    }

    fun reset() { has = false }
}

/** Rodzaj paska stanu na mapie auta (kolor dobiera widok). */
internal enum class CarBannerKind { MESSAGE, NO_GPS, OFFLINE }

internal data class CarBanner(val text: String, val kind: CarBannerKind)

/**
 * Który komunikat pokazać na wąskim pasku na mapie auta, w kolejności ważności:
 * komunikat sesji ([message], z wygaszaniem), brak GPS, brak sieci. Brak GPS i sieci liczą się tylko w trakcie jazdy.
 */
internal object CarStatusPicker {
    fun pick(message: String?, navigating: Boolean, gpsStale: Boolean, online: Boolean, lite: Boolean = false): CarBanner? = when {
        !message.isNullOrBlank() -> CarBanner(message, CarBannerKind.MESSAGE)
        navigating && gpsStale -> CarBanner("Brak GPS", CarBannerKind.NO_GPS)
        navigating && !online -> CarBanner("Brak sieci", CarBannerKind.OFFLINE)
        lite -> CarBanner("Tryb uproszczony (słabe radio): mapa bez budynków", CarBannerKind.MESSAGE)
        else -> null
    }
}

/**
 * Wygaszanie komunikatu sesji tylko po stronie auta: ten sam tekst jest widoczny [visibleMs] od pierwszego zobaczenia.
 * Nie kasujemy komunikatu w NavSession (telefon ma z niego własny pożytek).
 */
internal class MessageFader(private val visibleMs: Long = 7_000L) {
    private var last: String? = null
    private var since = 0L

    fun visible(message: String?, nowMs: Long): String? {
        if (message != last) { last = message; since = nowMs }
        return if (message != null && nowMs - since < visibleMs) message else null
    }

    /** Ile jeszcze ms komunikat będzie widoczny (do zaplanowania odświeżenia), albo 0. */
    fun remainingMs(nowMs: Long): Long = if (last == null) 0L else (visibleMs - (nowMs - since)).coerceAtLeast(0L)
}

/**
 * Kiedy wołać NavigationManager.updateTrip: host ogranicza częstość aktualizacji, więc wysyłamy tylko przy zmianie
 * manewru (albo trasy), skoku odległości o więcej niż [distStepM] albo zmianie minuty przyjazdu, i nie częściej niż
 * co [minIntervalMs]. Zmiana manewru i przejście w stan ładowania omijają odstęp czasowy.
 */
internal class TripUpdateGate(private val minIntervalMs: Long = 1_000L, private val distStepM: Double = 10.0) {
    private var has = false
    private var key = ""
    private var dist = 0.0
    private var arrivalMin = 0L
    private var loading = false
    private var lastMs = 0L

    fun shouldUpdate(maneuverKey: String, distanceToNextM: Double, arrivalMinute: Long, isLoading: Boolean, nowMs: Long): Boolean {
        val urgent = !has || maneuverKey != key || isLoading != loading
        val due = nowMs - lastMs >= minIntervalMs
        val moved = abs(distanceToNextM - dist) > distStepM || arrivalMinute != arrivalMin
        if (!(urgent || (due && moved))) return false
        has = true
        key = maneuverKey; dist = distanceToNextM; arrivalMin = arrivalMinute; loading = isLoading; lastMs = nowMs
        return true
    }

    fun reset() { has = false }
}

/** Zamiana kodu manewru (GraphHopper, [Sign]) na typ manewru hosta Android Auto ([androidx.car.app.navigation.model.Maneuver]). */
internal object CarManeuverMap {
    // Wartości stałych z Maneuver.TYPE_* (kompilator je wstawia, więc test nie ładuje klas Androida)
    private const val UNKNOWN = Maneuver.TYPE_UNKNOWN
    private const val STRAIGHT = Maneuver.TYPE_STRAIGHT

    /**
     * [exitNo] to numer zjazdu z ronda (0 = nieznany). Ruch prawostronny, więc rondo jedzie się przeciwnie do ruchu
     * wskazówek zegara (CCW). Typ „wjazd i zjazd” wymaga numeru zjazdu większego od zera, więc bez numeru dajemy sam wjazd.
     */
    fun typeFor(sign: Int, exitNo: Int, exitAngle: Int = 0): Int {
        return when (sign) {
            Sign.U_TURN_LEFT, Sign.U_TURN_UNKNOWN -> Maneuver.TYPE_U_TURN_LEFT
            Sign.U_TURN_RIGHT -> Maneuver.TYPE_U_TURN_RIGHT
            Sign.KEEP_LEFT -> Maneuver.TYPE_KEEP_LEFT
            Sign.KEEP_RIGHT -> Maneuver.TYPE_KEEP_RIGHT
            Sign.SHARP_LEFT -> Maneuver.TYPE_TURN_SHARP_LEFT
            Sign.SHARP_RIGHT -> Maneuver.TYPE_TURN_SHARP_RIGHT
            Sign.LEFT -> Maneuver.TYPE_TURN_NORMAL_LEFT
            Sign.RIGHT -> Maneuver.TYPE_TURN_NORMAL_RIGHT
            Sign.SLIGHT_LEFT -> Maneuver.TYPE_TURN_SLIGHT_LEFT
            Sign.SLIGHT_RIGHT -> Maneuver.TYPE_TURN_SLIGHT_RIGHT
            Sign.CONTINUE, Sign.VIA_REACHED -> STRAIGHT
            Sign.FINISH -> Maneuver.TYPE_DESTINATION
            Sign.ROUNDABOUT -> when {
                exitNo > 0 -> Maneuver.TYPE_ROUNDABOUT_ENTER_AND_EXIT_CCW
                exitAngle > 0 -> Maneuver.TYPE_ROUNDABOUT_ENTER_AND_EXIT_CCW_WITH_ANGLE   // kierunek z geometrii, bez numeru
                else -> Maneuver.TYPE_ROUNDABOUT_ENTER_CCW
            }
            else -> UNKNOWN
        }
    }

    /** Kąt zjazdu (stopnie od wjazdu, przeciwnie do ruchu wskazówek) dla polecenia z samym kierunkiem; 0, gdy ma numer zjazdu. */
    fun roundaboutExitAngle(text: String?): Int {
        val lead = text?.let { parseInstruction(it).lead } ?: return 0
        return when (Roundabout.directionFromLead(lead)) {
            Roundabout.DIR_RIGHT -> 90
            Roundabout.DIR_STRAIGHT -> 180
            Roundabout.DIR_LEFT -> 270
            else -> 0
        }
    }

    /** Numer zjazdu z ronda z treści polecenia („… zjedź 2. zjazdem …”) albo 0. */
    fun roundaboutExit(text: String?): Int {
        val lead = text?.let { parseInstruction(it).lead } ?: return 0
        return Regex("(\\d+)\\.").find(lead)?.groupValues?.get(1)?.toIntOrNull()?.takeIf { it in 1..20 } ?: 0
    }
}
