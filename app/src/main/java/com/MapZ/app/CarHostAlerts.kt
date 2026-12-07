package com.MapZ.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.car.app.notification.CarAppExtender
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/** Jeden alert dla kierowcy: [key] identyfikuje zdarzenie (to samo zdarzenie nie powtarza się), reszta to treść. */
internal data class CarAlert(val key: String, val title: String, val text: String)

/** Wybiera, o czym ostrzec: szybsza trasa, objazd, fotoradar / odcinkowy pomiar, korek. Czysta funkcja stanu. */
internal object CarAlertPicker {

    fun pick(s: NavSession.State): CarAlert? {
        if (!s.navigating || s.arrived) return null
        s.altOffer?.let {
            return CarAlert("alt-${it.gen}-${it.savingMin}", "Szybsza trasa", "Omija korek, oszczędzasz ${it.savingMin} min. Otwórz MapZ, aby zmienić trasę.")
        }
        if (s.rerouting) return CarAlert("reroute", "Objazd", "Przeliczam trasę…")
        val text = s.hazardText ?: return null
        val dist = if (s.hazardDistanceM > 5) " za ${formatDistanceShort(s.hazardDistanceM)}" else ""
        return when (s.hazardKind) {
            "camera" -> CarAlert("hz-camera-$text", "Fotoradar", "$text$dist")
            "section" -> CarAlert("hz-section-$text", "Odcinkowy pomiar prędkości", "$text$dist")
            "traffic" -> CarAlert("hz-traffic-$text", "Korek", "$text$dist")
            "roadhazard" -> CarAlert("hz-road-$text", "Uwaga na drodze", "$text$dist")
            else -> null   // zakręty zostają w aplikacji: w powiadomieniach byłyby szumem
        }
    }
}

/**
 * Powiadomienia „heads-up” na ekranie auta, gdy MapZ nie jest na wierzchu (kierowca ma otwartą inną aplikację).
 * Gdy nasza mapa jest widoczna, ostrzeżenia rysuje sama (karty na mapie), więc tu nic nie wysyłamy.
 * Ta sama sprawa nie powtarza się, a kolejne powiadomienia dzieli co najmniej [MIN_GAP_MS].
 */
internal class CarHostAlerts(private val context: Context) {
    private var lastKey: String? = null
    private var lastPostMs = 0L

    /** Wołać przy każdej zmianie stanu. [mapVisible]: czy nasza mapa jest teraz na ekranie auta. */
    fun onState(s: NavSession.State, mapVisible: Boolean) {
        val alert = CarAlertPicker.pick(s)
        if (alert == null) { lastKey = null; return }
        if (mapVisible || alert.key == lastKey) return
        val now = SystemClock.elapsedRealtime()
        if (now - lastPostMs < MIN_GAP_MS) return
        if (post(alert)) {
            lastKey = alert.key
            lastPostMs = now
        }
    }

    private fun post(a: CarAlert): Boolean {
        return try {
            val manager = context.getSystemService(NotificationManager::class.java)
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                manager.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "Ostrzeżenia w aucie", NotificationManager.IMPORTANCE_HIGH).apply {
                        description = "Fotoradar, korek i objazd, gdy MapZ nie jest na ekranie auta"
                    }
                )
            }
            val openApp = PendingIntent.getActivity(
                context, 2,
                Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            val n = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_mapz)
                .setContentTitle(a.title)
                .setContentText(a.text)
                .setContentIntent(openApp)
                .setAutoCancel(true)
                .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setTimeoutAfter(TIMEOUT_MS)
                .extend(
                    CarAppExtender.Builder()
                        .setContentTitle(a.title)
                        .setContentText(a.text)
                        .setSmallIcon(R.drawable.ic_stat_mapz)
                        .setContentIntent(openApp)
                        .setImportance(NotificationManagerCompat.IMPORTANCE_HIGH)
                        .build()
                )
                .build()
            val compat = NotificationManagerCompat.from(context)
            if (!compat.areNotificationsEnabled()) return false
            compat.notify(NOTIFICATION_ID, n)   // stały numer: nowy alert zastępuje poprzedni
            true
        } catch (e: SecurityException) {
            false   // brak zgody na powiadomienia: następna zmiana spróbuje ponownie
        } catch (e: Exception) {
            android.util.Log.w("MotoNavCar", "Alert dla auta pominięty", e)
            false
        }
    }

    private companion object {
        const val CHANNEL_ID = "motonav_car_alerts"
        const val NOTIFICATION_ID = 4711
        const val MIN_GAP_MS = 20_000L
        const val TIMEOUT_MS = 15_000L
    }
}
