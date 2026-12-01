package com.MapZ.app

import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/**
 * Błąd z kodem HTTP serwera TomTom. Osobna klasa, żeby wyszukiwarka mogła odróżnić zły klucz (401/403)
 * i wyczerpany limit (429) od zwykłej awarii.
 */
class TomTomHttpException(val code: Int) : IOException("TomTom: kod $code")

/**
 * Komunikat dla użytkownika zamiast surowego tekstu wyjątku („TomTom: kod 403”, „Unable to resolve host…”).
 * Wiadomości, które aplikacja sama napisała po polsku (np. z RouteApi), zostają bez zmian.
 */
fun userErrorText(e: Throwable, fallback: String): String = when {
    e is UnknownHostException || e is ConnectException -> "Brak połączenia z internetem. Sprawdź zasięg i spróbuj ponownie."
    e is SocketTimeoutException -> "Serwer zbyt długo nie odpowiada. Spróbuj ponownie za chwilę."
    e is TomTomHttpException -> "Wyszukiwarka TomTom jest chwilowo niedostępna."
    e is IOException && looksTechnical(e.message) -> "Problem z połączeniem. Spróbuj ponownie."
    else -> e.message?.takeIf { it.isNotBlank() && !looksTechnical(it) } ?: fallback
}

/** Angielski lub techniczny tekst biblioteki sieciowej, którego nie pokazujemy użytkownikowi. */
private fun looksTechnical(m: String?): Boolean {
    if (m.isNullOrBlank()) return true
    val l = m.lowercase()
    return listOf("unable to resolve", "failed to connect", "timeout", "timed out", "connection", "socket", "ssl", "unexpected",
        "okhttp", "java.", "canceled", "stream").any { it in l }
}
