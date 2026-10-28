package com.motonav.app

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat

/**
 * Usługa działająca w czasie nawigacji.
 * Dzięki niej GPS, głos i prowadzenie działają przy zgaszonym ekranie telefonu
 * i gdy aplikację widać tylko w Android Auto.
 */
class NavForegroundService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Android wymaga wywołania startForeground() w ciągu 5 sekund od startu usługi.
        // Dlatego zawsze wywołujemy je (nawet w razie błędu), inaczej system zamyka aplikację.
        val notification = try {
            buildNotification()
        } catch (e: Exception) {
            null
        }
        if (notification == null) {
            fallbackForeground()
            return START_NOT_STICKY
        }
        try {
            val type = if (Build.VERSION.SDK_INT >= 29) ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION else 0
            ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, type)
        } catch (e: Exception) {
            fallbackForeground()
        }
        return START_NOT_STICKY
    }

    private fun buildNotification(): android.app.Notification {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Nawigacja", NotificationManager.IMPORTANCE_LOW)
        )
        val openApp = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("MotoNav prowadzi do celu")
            .setContentText("Nawigacja działa w tle")
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_NAVIGATION)
            .setContentIntent(openApp)
            .build()
    }

    /** Awaryjnie: zwykłe powiadomienie bez typu usługi, żeby system nie zgłosił błędu. */
    private fun fallbackForeground() {
        try {
            val n = NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_mylocation)
                .setContentTitle("MotoNav")
                .setContentText("Nawigacja działa")
                .setOngoing(true)
                .build()
            ServiceCompat.startForeground(this, NOTIFICATION_ID, n, 0)
        } catch (e: Exception) {
            // ostatnia deska ratunku: nic więcej nie da się zrobić
        }
    }

    companion object {
        private const val CHANNEL_ID = "motonav_navigation"
        private const val NOTIFICATION_ID = 42

        fun start(context: Context) {
            // Bez zgody na lokalizację usługi nie uruchamiamy (system by ją zamknął z błędem)
            val granted = ContextCompat.checkSelfPermission(context,
                android.Manifest.permission.ACCESS_FINE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) return
            try {
                ContextCompat.startForegroundService(context, Intent(context, NavForegroundService::class.java))
            } catch (e: Exception) {
                // Nie udało się uruchomić usługi - nawigacja dalej działa przy włączonym ekranie
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, NavForegroundService::class.java))
        }
    }
}
