package com.MapZ.app

import android.content.Intent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Cel z intencji `geo:` (telefon: ACTION_VIEW, Android Auto: CarContext.ACTION_NAVIGATE).
 * [point] to współrzędne, gdy są znane; [label] to nazwa miejsca; [query] to tekst do wyszukania,
 * gdy intencja podaje sam adres (`geo:0,0?q=Rynek+Kraków`).
 */
data class GeoTarget(val point: GeoPoint?, val label: String?, val query: String?) {
    /** Miejsce gotowe do trasy, albo null, gdy znamy tylko tekst do wyszukania. */
    fun toPlace(): Place? {
        val p = point ?: return null
        val name = label?.takeIf { it.isNotBlank() } ?: "Punkt na mapie"
        return Place(name, "%.5f, %.5f".format(java.util.Locale.US, p.lat, p.lon), p)
    }
}

/**
 * Parser adresów `geo:` na samym tekście (bez android.net.Uri, więc działa w testach jednostkowych).
 * Obsługuje: `geo:lat,lon`, `geo:lat,lon?q=Nazwa`, `geo:0,0?q=tekst do wyszukania`, `geo:0,0?q=lat,lon(Nazwa)`
 * oraz parametry po średniku (`;u=35`). Współrzędne spoza zakresu są odrzucane.
 */
object GeoUri {
    /** Etykieta z cudzej intencji nie może być dowolnie długa (trafia do ostatnich miejsc i na ekran). */
    const val MAX_LABEL = 120

    private val COORDS = Regex("^\\s*(-?\\d+(?:\\.\\d+)?)\\s*,\\s*(-?\\d+(?:\\.\\d+)?)\\s*(?:\\((.*)\\))?\\s*$")

    fun parse(raw: String?): GeoTarget? {
        val s = raw?.trim() ?: return null
        if (!s.startsWith("geo:", ignoreCase = true)) return null
        val body = s.substring(4)
        val qIdx = body.indexOf('?')
        val path = (if (qIdx >= 0) body.substring(0, qIdx) else body).substringBefore(';')
        val queryString = if (qIdx >= 0) body.substring(qIdx + 1) else ""

        val pathPoint = coords(path)?.takeUnless { it.lat == 0.0 && it.lon == 0.0 }
        val qRaw = queryString.split('&').firstOrNull { it.startsWith("q=", ignoreCase = true) }?.substring(2)
        val q = qRaw?.let { decode(it) }?.trim()?.takeIf { it.isNotEmpty() }

        // q może zawierać współrzędne z nazwą: q=52.1,21.0(Nazwa)
        val qCoords = q?.let { COORDS.matchEntire(it) }
        if (qCoords != null) {
            val p = pointOf(qCoords.groupValues[1], qCoords.groupValues[2])
            if (p != null) return GeoTarget(pathPoint ?: p, qCoords.groupValues[3].trim().take(MAX_LABEL).ifEmpty { null }, null)
        }
        return when {
            pathPoint != null -> GeoTarget(pathPoint, q?.take(MAX_LABEL), null)
            q != null -> GeoTarget(null, null, q.take(MAX_LABEL))
            else -> null
        }
    }

    private fun coords(path: String): GeoPoint? {
        val parts = path.split(',')
        if (parts.size < 2) return null
        return pointOf(parts[0].trim(), parts[1].trim())
    }

    private fun pointOf(latS: String, lonS: String): GeoPoint? {
        val lat = latS.toDoubleOrNull() ?: return null
        val lon = lonS.toDoubleOrNull() ?: return null
        return if (lat in -90.0..90.0 && lon in -180.0..180.0) GeoPoint(lat, lon) else null
    }

    private fun decode(s: String): String = try {
        java.net.URLDecoder.decode(s, "UTF-8")
    } catch (e: Exception) {
        s
    }

    /** Cel z intencji (telefon albo auto), null gdy to nie `geo:`. */
    fun fromIntent(intent: Intent?): GeoTarget? = parse(intent?.data?.toString())
}

/**
 * Cel z intencji `geo:` odebranej przez telefon, czekający na ekran mapy. MainActivity go tu odkłada (i dopisuje
 * miejsce do ostatnich), a właściciel MapScreen może go odczytać i otworzyć podgląd trasy. Nie startujemy
 * nawigacji sami: zewnętrzna aplikacja nie powinna ruszać jazdy bez potwierdzenia.
 */
object PendingGeo {
    private val _target = MutableStateFlow<GeoTarget?>(null)
    val target: StateFlow<GeoTarget?> = _target

    fun set(t: GeoTarget?) { _target.value = t }

    /** Zwraca czekający cel i czyści go (każdy cel obsługujemy raz). */
    fun consume(): GeoTarget? = _target.value.also { _target.value = null }
}
