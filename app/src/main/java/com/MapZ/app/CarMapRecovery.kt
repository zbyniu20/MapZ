package com.MapZ.app

/**
 * Zasady samoleczenia mapy w aucie (czarny ekran po zimnym starcie radia): ile razy i jak szybko odtwarzać mapę.
 * Czysta logika, żeby dała się przetestować bez Android Auto.
 */
internal object CarMapRecovery {
    /** Tyle czeka watchdog na pierwszą klatkę po utworzeniu mapy. */
    const val WATCHDOG_MS = 5_000L

    /** Najwyżej tyle ponowień (poza pierwszą próbą). */
    const val MAX_RETRIES = 3

    private val BACKOFF_MS = longArrayOf(1_000L, 3_000L, 8_000L)

    /** Odstęp przed ponowieniem numer [retry] (1..[MAX_RETRIES]) albo null, gdy limit wyczerpany. */
    fun backoffMs(retry: Int): Long? = if (retry in 1..MAX_RETRIES) BACKOFF_MS[retry - 1] else null

    /** Komunikat w pasku stanu auta po wyczerpaniu prób. */
    const val GIVE_UP_MESSAGE = "Mapa nie odpowiada. Odłącz i podłącz telefon albo uruchom ponownie radio"
}
