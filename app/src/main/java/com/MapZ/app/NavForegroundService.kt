package com.MapZ.app

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Usługa w tle podczas nawigacji.
 * Pokazuje stałe powiadomienie z następnym manewrem i czasem dojazdu.
 * Powiadomienie jest widoczne także na ekranie blokady, a przycisk „Zakończ” zatrzymuje nawigację.
 * Stuknięcie w powiadomienie otwiera aplikację.
 */
class NavForegroundService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var collector: Job? = null
    private var lastText: String? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val enabled = androidx.core.app.NotificationManagerCompat.from(this).areNotificationsEnabled()
        android.util.Log.i("MotoNavNotif", "Usługa startuje, powiadomienia włączone: $enabled")
        if (intent?.action == ACTION_STOP) {
            if (NavSession.state.value.navigating) NavSession.stop()
            if (NavSession.state.value.recording) NavSession.stopRecording()
            finish()
            return START_NOT_STICKY
        }

        // Android wymaga startForeground() od razu po starcie usługi
        val st = NavSession.state.value
        if (!showForeground(buildNotification(st))) {
            // Bez pierwszego planu system i tak zabiłby proces po kilku sekundach: kończymy usługę.
            // GPS dalej działa w NavSession, nawigacja nie ginie, traci tylko ochronę w tle.
            finish()
            return START_NOT_STICKY
        }

        if (collector == null) {
            collector = scope.launch {
                NavSession.state.collect { state ->
                    if (!state.navigating && !state.recording) {
                        finish()
                    } else {
                        // Stan zmienia się kilka razy na sekundę (GPS), a tekst powiadomienia dużo rzadziej:
                        // powiadomienie (z PendingIntentami) budujemy dopiero, gdy tekst się zmienił
                        val (title, text) = notificationTexts(state)
                        val key = "$title|$text"
                        if (key != lastText) {
                            lastText = key
                            getSystemService(NotificationManager::class.java)
                                .notify(NOTIFICATION_ID, buildNotification(title, text))
                        }
                    }
                }
            }
        }
        return START_NOT_STICKY
    }

    /** Zatrzymuje usługę i zdejmuje powiadomienie. */
    private fun finish() {
        collector?.cancel()
        collector = null
        try {
            stopForeground(Service.STOP_FOREGROUND_REMOVE)
        } catch (e: Exception) { }
        stopSelf()
    }

    override fun onDestroy() {
        collector?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    /** Wchodzi na pierwszy plan. Zwraca false, gdy się nie udało (wtedy usługa musi się zakończyć). */
    private fun showForeground(n: Notification): Boolean {
        try {
            val type = if (Build.VERSION.SDK_INT >= 29 && hasLocationPermission()) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            } else 0
            ServiceCompat.startForeground(this, NOTIFICATION_ID, n, type)
            return true
        } catch (e: Exception) {
            android.util.Log.e("NavForegroundService", "startForeground z typem lokalizacji nie powiodło się", e)
        }
        // Typ 0 przy deklaracji foregroundServiceType="location" jest odrzucany od Androida 14, więc tylko na starszych
        if (Build.VERSION.SDK_INT < 34) {
            try {
                ServiceCompat.startForeground(this, NOTIFICATION_ID, n, 0)
                return true
            } catch (e2: Exception) {
                android.util.Log.e("NavForegroundService", "startForeground bez typu też nie powiodło się", e2)
            }
        }
        return false
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    private var oldChannelRemoved = false

    private fun ensureChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        if (!oldChannelRemoved) {   // migracja tylko raz na proces, a nie przy każdej zmianie tekstu powiadomienia
            manager.deleteNotificationChannel(OLD_CHANNEL_ID)
            oldChannelRemoved = true
        }
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                // DEFAULT: powiadomienie w zwykłej liście, a nie w sekcji "Ciche".
                // Dźwięk i wibracja wyłączone, bo to stały komunikat nawigacji.
                NotificationChannel(CHANNEL_ID, "Nawigacja", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Stałe powiadomienie podczas nawigacji"
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                    setSound(null, null)
                    enableVibration(false)
                    setShowBadge(false)
                }
            )
        }
    }

    private fun buildNotification(st: NavSession.State): Notification {
        val (title, text) = notificationTexts(st)
        return buildNotification(title, text)
    }

    private fun buildNotification(title: String, text: String): Notification {
        ensureChannel()

        val openApp = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, NavForegroundService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_mapz)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openApp)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Zakończ", stopIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    /** Tytuł i treść powiadomienia dla danego stanu (tanie obliczenie, bez budowania powiadomienia). */
    private fun notificationTexts(st: NavSession.State): Pair<String, String> {
        val p = st.progress
        val title: String
        val text: String
        when {
            !st.navigating && st.recording -> {
                val min = (System.currentTimeMillis() - st.recordStartMs) / 60000
                title = "MapZ nagrywa przejazd"
                text = "${formatDistanceShort(st.recordedM)} · $min min"
            }
            st.arrived -> {
                title = "Jesteś u celu"
                text = "Dotarłeś do celu"
            }
            p == null -> {
                title = "MapZ prowadzi do celu"
                text = "Szukam pozycji…"
            }
            else -> {
                val next = p.nextInstruction
                val dist = formatDistanceShort(p.distanceToNextM)
                title = if (next != null) "$dist · ${next.text}" else "Za $dist · jedź dalej"
                text = "${formatDuration(p.remainingTimeMs)} · ${formatDistanceShort(p.remainingM)} · " +
                        "przyjazd ${arrivalClock(p.remainingTimeMs)}"
            }
        }
        return title to text
    }

    companion object {
        // Nowy identyfikator kanału: Android nie zmienia ważności istniejącego kanału
        private const val CHANNEL_ID = "motonav_nav_v2"
        private const val OLD_CHANNEL_ID = "motonav_navigation"
        private const val NOTIFICATION_ID = 42
        const val ACTION_STOP = "com.MapZ.app.STOP_NAVIGATION"

        fun start(context: Context) {
            try {
                ContextCompat.startForegroundService(context, Intent(context, NavForegroundService::class.java))
            } catch (e: Exception) {
                // Błąd zostaje w Logcat (filtr: MotoNavNotif), a nawigacja dalej działa
                android.util.Log.e("MotoNavNotif", "Nie udało się uruchomić usługi powiadomienia", e)
            }
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, NavForegroundService::class.java))
            } catch (e: Exception) { }
        }
    }
}