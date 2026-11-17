package com.motonav.app

import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Jeden wspólny klient sieciowy dla całej aplikacji: wspólna pula połączeń i wątków.
 * Kolejne zapytania do tego samego serwera korzystają z już otwartego połączenia, więc są szybsze.
 */
object Net {
    /**
     * Czy telefon ma jakąkolwiek sieć z dostępem do internetu. Szybka kontrola przed zapytaniem do serwera tras:
     * bez niej liczenie trasy kręciło się ponad minutę (trzy rodzaje tras, ponowienia i długie limity czasu).
     * Gdy nie da się tego ustalić, zakładamy, że sieć jest (zapytanie samo zgłosi błąd).
     */
    fun isOnline(context: android.content.Context): Boolean = try {
        val cm = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        caps != null && caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (e: Exception) {
        true
    }

    val base: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .connectionPool(ConnectionPool(8, 5, TimeUnit.MINUTES))
        .build()
}
