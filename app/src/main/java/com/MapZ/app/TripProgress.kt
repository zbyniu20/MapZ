package com.MapZ.app

/**
 * Postęp całej podróży (0..1) na pasku nawigacji. Po każdym przeliczeniu trasy (zjazd z trasy, szybsza trasa) przejechany
 * dystans na nowej trasie zaczyna się od zera, więc zwykłe `along / (along + remaining)` spadałoby (np. z 55% do 5%).
 * Tutaj liczymy dystans od początku podróży (przejechane na poprzednich trasach + na obecnej), a wynik nigdy nie maleje.
 * Zmianę trasy rozpoznajemy po numerze trasy ([NavSession.currentRouteGen]); [reset] przy końcu nawigacji.
 */
class TripProgress {
    private var gen = Int.MIN_VALUE
    private var base = 0.0          // dystans przejechany na poprzednich trasach (metry)
    private var lastAlong = 0.0     // ostatni dystans na bieżącej trasie
    private var best = 0f

    /** Zeruje stan (koniec albo początek nawigacji). */
    fun reset() {
        gen = Int.MIN_VALUE; base = 0.0; lastAlong = 0.0; best = 0f
    }

    /** [routeGen] = numer trasy, [alongM] i [remainingM] = z bieżącego postępu na tej trasie. Zwraca postęp 0..1, nie mniejszy niż poprzednio. */
    fun update(routeGen: Int, alongM: Double, remainingM: Double): Float {
        if (gen == Int.MIN_VALUE) {
            gen = routeGen
        } else if (routeGen != gen) {
            // Nowa trasa: dystans przejechany dotąd musi się zachować (jeśli nowa trasa zaczyna od zera, wchodzi w całości do bazy,
            // jeśli kontynuuje liczenie od starego miejsca, nie liczymy go drugi raz)
            val driven = base + lastAlong
            base = (driven - alongM).coerceAtLeast(0.0)
            gen = routeGen
        }
        lastAlong = alongM
        val driven = base + alongM
        val total = driven + remainingM
        val f = if (total > 0.0) (driven / total).toFloat().coerceIn(0f, 1f) else 0f
        if (f > best) best = f
        return best
    }
}
