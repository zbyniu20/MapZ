package com.motonav.app

import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Jeden wspólny klient sieciowy dla całej aplikacji: wspólna pula połączeń i wątków.
 * Kolejne zapytania do tego samego serwera korzystają z już otwartego połączenia, więc są szybsze.
 */
object Net {
    val base: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .connectionPool(ConnectionPool(8, 5, TimeUnit.MINUTES))
        .build()
}
