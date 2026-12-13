package com.MapZ.app

/**
 * Adaptacyjna karta manewru w aucie: daleki manewr = cienka karta (strzałka, odległość, droga, limit), bliski = pełna.
 * Między progami zostaje dotychczasowy tryb (histereza), więc karta nie migocze, gdy odległość waha się na granicy.
 */
object TopCardMode {
    /** Od tej odległości do manewru (m) karta jest cienka. */
    const val COMPACT_FROM_M = 1000.0
    /** Poniżej tej odległości (m) karta jest pełna. */
    const val FULL_BELOW_M = 500.0

    /** Czy karta ma być cienka, gdy do manewru zostało [distM], a dotąd była [wasCompact]. */
    fun compact(wasCompact: Boolean, distM: Double): Boolean = when {
        distM >= COMPACT_FROM_M -> true
        distM < FULL_BELOW_M -> false
        else -> wasCompact
    }
}
