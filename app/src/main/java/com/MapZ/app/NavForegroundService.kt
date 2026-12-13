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
import androidx.car.app.notification.CarAppExtender
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Usługa w tle podczas nawigacji.
 * Pokazuje stałe powiadomienie z następnym manewrem i czasem dojazdu (ten sam czas co na telefonie i w aucie:
 * [NavSession.State.etaMs]). Powiadomienie jest widoczne także na ekranie blokady, a przycisk „Zakończ” zatrzymuje
 * nawigację. Stuknięcie w powiadomienie otwiera aplikację. Przy podłączonym samochodzie to samo powiadomienie
 * (z manewrem) trafia też na ekran auta przez [CarAppExtender].
 */
class NavForegroundService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var collector: Job? = null
    private var finishWatcher: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    // Zawsze START_NOT_STICKY: po ubiciu procesu NavSession jest pusty, więc wskrzeszona usługa trzymałaby powiadomienie
    // bez jazdy i GPS-u. Wznowienie robi oferta „Wznów nawigację?” (zapisany stan jazdy), nie system.
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            if (NavSession.state.value.navigating) NavSession.stop()
            if (NavSession.state.value.recording) NavSession.stopRecording()
            finish()
            return START_NOT_STICKY
        }

        // Android wymaga startForeground() od razu po starcie usługi
        val st = NavSession.state.value
        // Zdjęcie powiadomienia gestem po zakończeniu jazdy nie ma wskrzeszać usługi
        if (intent?.action == ACTION_REPOST && !st.navigating && !st.recording) {
            finish()
            return START_NOT_STICKY
        }
        if (!showForeground(buildNotification(notificationContent(st)))) {
            // Bez pierwszego planu system i tak zabiłby proces po kilku sekundach: kończymy usługę.
            // GPS dalej działa w NavSession, nawigacja nie ginie, traci tylko ochronę w tle.
            reportIssue("Nie udało się uruchomić usługi nawigacji w tle. Zostaw aplikację otwartą.")
            finish()
            return START_NOT_STICKY
        }
        reportIssue(null)

        if (collector == null) {
            // Stan zmienia się kilka razy na sekundę (GPS), a treść powiadomienia dużo rzadziej: powiadamiamy tylko przy
            // zmianie treści (zaokrąglona odległość, minuta przyjazdu, manewr) i najwyżej raz na sekundę. conflate()
            // zostawia w kolejce najnowszą treść, więc ostatnia zmiana (np. „Jesteś u celu”) nigdy nie przepada.
            collector = scope.launch {
                NavSession.state
                    .map { notificationContent(it) }
                    .distinctUntilChanged()
                    .conflate()
                    .collect { content ->
                        getSystemService(NotificationManager::class.java)
                            .notify(NOTIFICATION_ID, buildNotification(content))
                        delay(MIN_NOTIFY_INTERVAL_MS)
                    }
            }
            // Koniec jazdy i nagrywania zdejmuje powiadomienie od razu, bez czekania na odstęp
            finishWatcher = scope.launch {
                NavSession.state
                    .map { it.navigating || it.recording }
                    .distinctUntilChanged()
                    .collect { active -> if (!active) finish() }
            }
        }
        return START_NOT_STICKY
    }

    /** Zatrzymuje usługę i zdejmuje powiadomienie. */
    private fun finish() {
        collector?.cancel()
        collector = null
        finishWatcher?.cancel()
        finishWatcher = null
        try {
            stopForeground(Service.STOP_FOREGROUND_REMOVE)
        } catch (e: Exception) { logIgnored("NavForegroundService", e) }
        stopSelf()
    }

    override fun onDestroy() {
        collector?.cancel()
        finishWatcher?.cancel()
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

    private var oldChannelsRemoved = false

    private fun ensureChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        if (!oldChannelsRemoved) {   // migracja tylko raz na proces, a nie przy każdej zmianie tekstu powiadomienia
            OLD_CHANNEL_IDS.forEach { manager.deleteNotificationChannel(it) }
            oldChannelsRemoved = true
        }
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                // DEFAULT bez dźwięku i wibracji: ikona MapZ zostaje na pasku stanu (przy LOW system ją chowa w sekcji cichych
                // powiadomień), a aktualizacje co sekundę nie dzwonią ani nie wyskakują, bo powiadomienie jest „only alert once”.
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

    private fun buildNotification(c: NotifContent): Notification {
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

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_mapz)
            .setContentTitle(c.title)
            .setContentText(c.text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(c.text))
            .setContentIntent(openApp)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Zakończ", stopIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            // Android 14+ pozwala zdjąć powiadomienie usługi pierwszoplanowej gestem: wtedy publikujemy je ponownie, póki trwa jazda
            .setDeleteIntent(
                PendingIntent.getService(
                    this, 2,
                    Intent(this, NavForegroundService::class.java).setAction(ACTION_REPOST),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )

        // Samochód: ten sam manewr w powiadomieniu na ekranie auta. Ważność LOW, żeby aktualizacje co sekundę
        // nie wyskakiwały jako powiadomienia „heads-up” przy każdej zmianie odległości.
        try {
            val car = CarAppExtender.Builder()
                .setContentTitle(c.title)
                .setContentText(c.text)
                .setSmallIcon(R.drawable.ic_stat_mapz)
                .setContentIntent(openApp)
                .setImportance(NotificationManagerCompat.IMPORTANCE_LOW)
            maneuverBitmap(c)?.let { car.setLargeIcon(it) }
            builder.extend(car.build())
        } catch (e: Exception) {
            android.util.Log.w("NavForegroundService", "Powiadomienie dla auta pominięte", e)
        }
        return builder.build()
    }

    /** Ikona manewru do powiadomienia w aucie (biała, jak w pasku stanu hosta). */
    private fun maneuverBitmap(c: NotifContent): android.graphics.Bitmap? {
        val sign = c.sign ?: return null
        return try {
            CockpitManeuverIcons.bitmap(sign, 128, android.graphics.Color.WHITE, c.kind)
        } catch (e: Exception) {
            null
        }
    }

    /** Treść powiadomienia dla danego stanu (tanie obliczenie, bez budowania powiadomienia). */
    private fun notificationContent(st: NavSession.State): NotifContent {
        val p = st.progress
        return when {
            !st.navigating && st.recording -> {
                val min = (System.currentTimeMillis() - st.recordStartMs) / 60000
                NotifContent("MapZ nagrywa przejazd", "${formatDistanceShort(st.recordedM)} · $min min", null, 0)
            }
            st.arrived -> NotifContent("Jesteś u celu", "Dotarłeś do celu", Sign.FINISH, 0)
            p == null -> NotifContent("MapZ prowadzi do celu", "Szukam pozycji…", null, 0)
            else -> {
                val next = p.nextInstruction
                val dist = formatDistanceShort(p.distanceToNextM)
                val title = if (next != null) "$dist · ${next.text}" else "Za $dist · jedź dalej"
                // Jeden czas dojazdu dla wszystkich ekranów (z korkami): st.etaMs
                val text = "${formatDuration(st.etaMs)} · ${formatDistanceShort(p.remainingM)} · " +
                        "przyjazd ${arrivalClock(st.etaMs)}"
                NotifContent(title, text, next?.sign ?: Sign.CONTINUE, rampKind(next?.text, next?.sign ?: Int.MIN_VALUE))
            }
        }
    }

    /** Treść powiadomienia; porównywana przy odfiltrowaniu powtórzeń (data class). */
    private data class NotifContent(val title: String, val text: String, val sign: Int?, val kind: Int)

    companion object {
        // Nowy identyfikator kanału (v4, ważność DEFAULT bez dźwięku): Android nie pozwala zmienić ważności istniejącego
        // kanału, więc stare kanały usuwamy, a nowy zakładamy od zera
        private const val CHANNEL_ID = "motonav_nav_v4"
        private val OLD_CHANNEL_IDS = listOf("motonav_navigation", "motonav_nav_v2", "motonav_nav_v3")
        private const val NOTIFICATION_ID = 42
        private const val MIN_NOTIFY_INTERVAL_MS = 1_000L
        const val ACTION_STOP = "com.MapZ.app.STOP_NAVIGATION"
        /** Powiadomienie zdjęte gestem: usługa publikuje je ponownie (obsługa jak zwykły start). */
        const val ACTION_REPOST = "com.MapZ.app.REPOST_NOTIFICATION"

        private val _issue = MutableStateFlow<String?>(null)

        /**
         * Powód, dla którego nie udało się uruchomić usługi w tle (np. start z tła zablokowany przez system), albo null.
         * Czytają go ekrany (auto pokazuje komunikat na mapie); NavSession może go dołączyć do State.message.
         */
        val issue: StateFlow<String?> = _issue

        private fun reportIssue(text: String?) { _issue.value = text }

        /** Zwraca false, gdy system odrzucił start usługi pierwszoplanowej (powód w [issue]). */
        fun start(context: Context): Boolean = try {
            ContextCompat.startForegroundService(context, Intent(context, NavForegroundService::class.java))
            true
        } catch (e: Exception) {
            // Od Androida 12 start z tła bywa zabroniony. Nawigacja dalej działa, ale proces nie jest chroniony.
            reportIssue("Nawigacja w tle może się zatrzymać: system nie pozwolił uruchomić usługi. Zostaw aplikację otwartą.")
            false
        }

        fun stop(context: Context) {
            try {
                context.stopService(Intent(context, NavForegroundService::class.java))
            } catch (e: Exception) { logIgnored("NavForegroundService", e) }
            reportIssue(null)
        }
    }
}
