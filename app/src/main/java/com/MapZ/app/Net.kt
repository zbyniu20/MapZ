package com.MapZ.app

import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Zapytanie OkHttp jako funkcja zawieszalna: nie blokuje wątku, a anulowanie korutyny od razu przerywa zapytanie
 * (zamiast czekać na limit czasu). Odpowiedź zamyka wywołujący (`use { … }`).
 */
suspend fun Call.await(): Response = suspendCancellableCoroutine { cont ->
    cont.invokeOnCancellation { cancel() }
    enqueue(object : Callback {
        override fun onResponse(call: Call, response: Response) {
            if (cont.isActive) cont.resume(response) else response.close()
        }

        override fun onFailure(call: Call, e: IOException) {
            if (cont.isActive) cont.resumeWithException(e)
        }
    })
}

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
