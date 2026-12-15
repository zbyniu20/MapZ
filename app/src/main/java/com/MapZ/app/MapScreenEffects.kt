package com.MapZ.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import com.MapZ.app.MapHelpers.isLocationGranted
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Calendar

/*
 * Małe, samodzielne kawałki ekranu mapy wyniesione z MapScreen.kt.
 * Nie dotykają stanu mapy ani trasy, więc można je czytać i zmieniać osobno.
 */

/** Przy starcie prosi o lokalizację (i powiadomienia na Androidzie 13+), jeśli jeszcze ich nie mamy. */
@Composable
fun RequestStartupPermissions() {
    val context = LocalContext.current
    var hasLocationPermission by remember { mutableStateOf(isLocationGranted(context)) }
    var notificationsDenied by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasLocationPermission = result[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                result[Manifest.permission.ACCESS_COARSE_LOCATION] == true || isLocationGranted(context)
        NavSession.updateGps()
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        // Bez pozwolenia (albo z samym przybliżonym) nawigacja nie będzie działać dokładnie: mówimy to wprost
        val warning = when {
            !hasLocationPermission ->
                "Bez dostępu do lokalizacji nawigacja nie ruszy. Włącz go w ustawieniach telefonu: Aplikacje → MapZ → Uprawnienia."
            !fine ->
                "Masz tylko przybliżoną lokalizację (błąd rzędu kilometra). Do nawigacji wybierz „Dokładna” w uprawnieniach MapZ."
            else -> null
        }
        if (warning != null) android.widget.Toast.makeText(context, warning, android.widget.Toast.LENGTH_LONG).show()
        // Odmowa powiadomień: stałe powiadomienie nawigacji się nie pokaże, więc mówimy to wprost i dajemy przycisk do ustawień
        if (Build.VERSION.SDK_INT >= 33 && result[Manifest.permission.POST_NOTIFICATIONS] == false) notificationsDenied = true
    }

    // Po włączeniu powiadomień w ustawieniach (powrót do aplikacji) powiadomienie nawigacji pojawia się od razu, bez restartu
    var notificationsWereOff by remember { mutableStateOf(!NotificationManagerCompat.from(context).areNotificationsEnabled()) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val enabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (!enabled) {
            notificationsWereOff = true
        } else if (notificationsWereOff) {
            notificationsWereOff = false
            notificationsDenied = false
            val st = NavSession.state.value
            if (st.navigating || st.recording) NavForegroundService.start(context)
        }
    }

    if (notificationsDenied) {
        CockpitDialog(
            kicker = "POWIADOMIENIA",
            title = "Powiadomienia są wyłączone",
            onDismiss = { notificationsDenied = false },
            actions = {
                CockpitOutlineButton(onClick = { notificationsDenied = false }, modifier = Modifier.weight(1f)) { Text("Później") }
                CockpitStartButton(
                    onClick = {
                        notificationsDenied = false
                        try {
                            context.startActivity(
                                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                    .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            )
                        } catch (e: Exception) { logIgnored("MapScreenEffects", e) }
                    },
                    enabled = true, modifier = Modifier.weight(1f), label = "Otwórz ustawienia", icon = null
                )
            }
        ) {
            Text(
                "Bez powiadomień nie zobaczysz nawigacji na pasku stanu i ekranie blokady: manewru, odległości i godziny przyjazdu. " +
                    "Włącz powiadomienia MapZ w ustawieniach telefonu.",
                fontSize = 15.sp, color = Cockpit.Text
            )
        }
    }

    LaunchedEffect(Unit) {
        val needsNotifications = Build.VERSION.SDK_INT >= 33 &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
        if (!hasLocationPermission || needsNotifications) {
            permissionLauncher.launch(
                buildList {
                    add(Manifest.permission.ACCESS_FINE_LOCATION)
                    add(Manifest.permission.ACCESS_COARSE_LOCATION)
                    if (Build.VERSION.SDK_INT >= 33) add(Manifest.permission.POST_NOTIFICATIONS)
                }.toTypedArray()
            )
        }
    }
}

/** Ekran telefonu nie gaśnie, dopóki [enabled] (u nas: w czasie nawigacji). */
@Composable
fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}

/** Bieżący czas w ms, odświeżany co minutę: pozwala zmienić motyw dokładnie o zmierzchu, a nie dopiero o pełnej godzinie. */
@Composable
fun rememberMinuteNow(): Long {
    var now by remember { mutableStateOf(System.currentTimeMillis() / 60_000L * 60_000L) }
    LaunchedEffect(Unit) {
        while (isActive) {
            now = System.currentTimeMillis() / 60_000L * 60_000L
            delay(30_000)
        }
    }
    return now
}

/** Aktualna godzina (0-23), odświeżana co minutę. Służy do automatycznego stylu mapy dzień / noc. */
@Composable
fun rememberHourNow(): Int {
    var hour by remember { mutableStateOf(Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) }
    LaunchedEffect(Unit) {
        while (isActive) {
            hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            delay(60_000)
        }
    }
    return hour
}

/**
 * Zoom nawigacji zależny od rodzaju drogi i prędkości, jak w Mapach Google:
 * autostrada = mapa daleko, miasto = blisko, a przy wolnej jeździe lub postoju jeszcze bliżej.
 * Rodzaj drogi poznajemy po limicie prędkości (autostrada 100-130, droga N 80-90, miasto 50, osiedle 30).
 * Bez limitu przyjmujemy prędkość jazdy. Wartości są płynnie interpolowane (bez skoków).
 */
internal fun roadClassZoom(speedKmh: Int?, limitKmh: Int?, nearestEventM: Double): Double {
    // Tabela: limit (km/h) -> zoom przy normalnej jeździe po prostej
    val table = listOf(
        30.0 to 17.2,    // osiedle, strefa 30: jak miasto, żeby zmiana limitu na skrzyżowaniu nie zmieniała skali mapy
        50.0 to 17.2,    // miasto
        70.0 to 16.7,    // droga podmiejska
        80.0 to 16.4,    // droga N / lokalna szybka
        100.0 to 15.7,   // droga ekspresowa
        120.0 to 15.0,   // autostrada
        130.0 to 14.8
    )
    val v = (limitKmh?.takeIf { it > 0 } ?: speedKmh?.takeIf { it > 0 } ?: 50).toDouble()
    var base = when {
        v <= table.first().first -> table.first().second
        v >= table.last().first -> table.last().second
        else -> {
            var out = table.last().second
            for (i in 0 until table.size - 1) {
                val (v0, z0) = table[i]
                val (v1, z1) = table[i + 1]
                if (v <= v1) { out = z0 + (z1 - z0) * (v - v0) / (v1 - v0); break }
            }
            out
        }
    }
    // Wolna jazda lub postój: mapa bliżej (do +0.3 przy 0 km/h, zanika przy 30 km/h), jak w Google
    val speed = (speedKmh ?: 50).coerceAtLeast(0).toDouble()
    base += ((30.0 - speed) / 30.0).coerceIn(0.0, 1.0) * 0.3
    // Zbliżanie do manewru: im bliżej, tym większe przybliżenie (płynnie, do 18.0 tuż przed skrętem)
    val top = 18.0
    val mid = 16.9
    val near = when {
        nearestEventM < 120 -> top
        nearestEventM < 400 -> top - (nearestEventM - 120) / (400 - 120) * (top - mid)
        nearestEventM < 900 -> mid - (nearestEventM - 400) / (900 - 400) * (mid - base).coerceAtLeast(0.0)
        else -> base
    }
    return minOf(maxOf(base, near), top + 0.2)
}

/**
 * Zoom drogowy nawigacji, wspólny dla telefonu i Android Auto (przed przesunięciem PHONE_/CAR_ZOOM_OFFSET).
 * Przy [NavTuning.MANEUVER_ZOOM] = false (domyślnie) to samo przybliżenie na całej trasie: tylko rodzaj drogi i prędkość
 * ([roadClassZoom] bez zbliżania do manewru). Przy true dochodzi przybliżanie przy manewrze, pasach, rondzie i rampie.
 */
internal fun navRoadZoom(
    speedKmh: Int?, limitKmh: Int?, toNextM: Double, toCurveM: Double, curveVerySharp: Boolean,
    lanes: List<Lane>?, nextSign: Int?, nextText: String?
): Double {
    val cruise = roadClassZoom(speedKmh, limitKmh, Double.MAX_VALUE)
    if (!NavTuning.MANEUVER_ZOOM) return cruise
    return rampZoomCap(roundaboutZoomCap(
        laneJunctionZoom(PhoneZoom.approach(cruise, speedKmh, toNextM, toCurveM, curveVerySharp), lanes, toNextM),
        nextSign
    ), nextText)
}

/**
 * Zbliżenie na skrzyżowanie z pasami ruchu: od ok. 300 m przed manewrem mapa płynnie przybliża się do ~18,9
 * (od ok. 150 m jest już w pełni), żeby było widać układ pasów i to, w którym pasie się znaleźć.
 */
internal fun laneJunctionZoom(zoom: Double, lanes: List<Lane>?, toNextM: Double): Double {
    // Zbliżenie tylko tam, gdzie wybór pasa ma znaczenie (są pasy niewłaściwe); gdy wszystkie pasy pasują, droga jest ważniejsza
    if (lanes.isNullOrEmpty() || lanes.all { it.valid } || toNextM > NavTuning.LANE_ZOOM_START_M) return zoom
    val k = ((NavTuning.LANE_ZOOM_START_M - toNextM) / (NavTuning.LANE_ZOOM_START_M - NavTuning.LANE_ZOOM_FULL_M)).coerceIn(0.0, 1.0)
    return maxOf(zoom, zoom + (NavTuning.LANE_ZOOM_TARGET - zoom) * k)
}

/**
 * Sufit zoomu przed rondem ([NavTuning.ROUNDABOUT_ZOOM_CAP]): na rondzie ma być widać cały pierścień i drogę przed i za nim.
 * Stosować na końcu (po [laneJunctionZoom]), żeby i zbliżenie na pasy nie przekraczało sufitu. [nextSign] = Sign następnego manewru.
 */
internal fun roundaboutZoomCap(zoom: Double, nextSign: Int?): Double =
    if (nextSign == Sign.ROUNDABOUT) minOf(zoom, NavTuning.ROUNDABOUT_ZOOM_CAP) else zoom

/**
 * Sufit zoomu przed rampą autostradową ([NavTuning.RAMP_ZOOM_CAP]): wjazd na autostradę i zjazd z niej. Rampę rozpoznajemy po tekście
 * następnego manewru (lead zaczyna się od [RouteApi.ENTRY_LEAD] albo „Zjedź zjazdem”). Stosować po [roundaboutZoomCap].
 */
internal fun rampZoomCap(zoom: Double, nextText: String?): Double {
    val lead = nextText?.let { parseInstruction(it).lead } ?: return zoom
    val ramp = lead.startsWith(RouteApi.ENTRY_LEAD) || lead.startsWith("Zjedź zjazdem")
    return if (ramp) minOf(zoom, NavTuning.RAMP_ZOOM_CAP) else zoom
}

/**
 * Kolor cienkiej linii wariantu trasy (pod styl Cockpit). Wybrana trasa ma własny, gruby, niebieski rysunek,
 * więc cienkie linie unikają niebieskiego i limonki: Najszybsza = stalowa szarość, Kręta = pomarańcz, Bardzo kręta = fiolet.
 */
internal fun variantLineColor(profile: String): String = RouteBubbles.variantHex(profile)   // te same kolory ma kropka w dymku
