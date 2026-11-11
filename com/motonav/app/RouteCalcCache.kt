package com.motonav.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Pamięć wyników liczonych dla trasy (krętość, gradient, profil wysokości, pogoda).
 * Każdy wynik liczy się raz na trasę: po przełączeniu wariantu tam i z powrotem
 * nie liczymy ani nie pobieramy wszystkiego od nowa.
 *
 * Trasy rozpoznajemy po tożsamości obiektu (nie porównujemy tysięcy punktów).
 * Pamiętamy najwyżej [MAX] ostatnich wyników, żeby nie zajmować pamięci.
 */
object RouteCalcCache {

    private const val MAX = 32

    private class Key(val kind: String, val route: RouteResult) {
        override fun equals(other: Any?) = other is Key && other.kind == kind && other.route === route
        override fun hashCode() = kind.hashCode() * 31 + System.identityHashCode(route)
    }

    // accessOrder = true: najdawniej używane wyniki wypadają pierwsze
    private val map = LinkedHashMap<Key, Any?>(48, 0.75f, true)

    /** Wynik z pamięci albo null, jeśli jeszcze nie był liczony. */
    @Suppress("UNCHECKED_CAST")
    fun <T> peek(kind: String, route: RouteResult): T? = synchronized(map) { map[Key(kind, route)] as T? }

    /** Wynik z pamięci albo policzony teraz (zwykłe obliczenia, np. krętość). */
    @Suppress("UNCHECKED_CAST")
    fun <T> get(kind: String, route: RouteResult, compute: () -> T): T {
        val key = Key(kind, route)
        synchronized(map) { if (map.containsKey(key)) return map[key] as T }
        val value = compute()
        put(key, value)
        return value
    }

    /** To samo dla obliczeń w tle i pobierania z sieci. Błąd nie jest zapamiętywany (następnym razem spróbuje znowu). */
    @Suppress("UNCHECKED_CAST")
    suspend fun <T> getAsync(kind: String, route: RouteResult, compute: suspend () -> T): T {
        val key = Key(kind, route)
        synchronized(map) { if (map.containsKey(key)) return map[key] as T }
        val value = compute()
        put(key, value)
        return value
    }

    private fun put(key: Key, value: Any?) = synchronized(map) {
        map[key] = value
        while (map.size > MAX) map.remove(map.keys.first())
    }
}

/**
 * Liczy wartość w tle (poza wątkiem ekranu) i zwraca ją, gdy będzie gotowa.
 * Do czasu nowego wyniku zostaje poprzedni — dzięki temu panel nie „skacze”.
 */
@Composable
fun <K, R> rememberInBackground(key: K, compute: (K) -> R): R? {
    var result by remember { mutableStateOf<R?>(null) }
    LaunchedEffect(key) {
        result = withContext(Dispatchers.Default) { compute(key) }
    }
    return result
}