package com.MapZ.app

import android.util.Log

/**
 * Zapis wyjątku, który świadomie pomijamy (np. gest na zniszczonej mapie), żeby nie znikał bez śladu.
 * Opakowane w runCatching, bo w testach jednostkowych android.util.Log nie jest dostępny.
 */
internal fun logIgnored(where: String, e: Throwable) {
    runCatching { Log.w("MapZ", "Pominięty wyjątek: $where", e) }
}
