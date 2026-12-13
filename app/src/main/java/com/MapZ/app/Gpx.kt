package com.MapZ.app

import kotlin.math.max

/**
 * Eksport i import tras w formacie GPX (tak jak w Calimoto, Kurvigerze, Garminie).
 */
object Gpx {

    private const val MAX_IMPORT_POINTS = 25

    /** Tworzy plik GPX: punkty trasy (<rte>) i dokładny przebieg (<trk>). */
    fun export(name: String, waypoints: List<Waypoint>, route: RouteResult?): String {
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        sb.append("<gpx version=\"1.1\" creator=\"MapZ\" xmlns=\"http://www.topografix.com/GPX/1/1\">\n")
        sb.append("  <metadata><name>").append(esc(name)).append("</name></metadata>\n")

        sb.append("  <rte>\n    <name>").append(esc(name)).append("</name>\n")
        waypoints.forEach { w ->
            sb.append("    <rtept lat=\"").append(w.point.lat).append("\" lon=\"").append(w.point.lon).append("\">")
            sb.append("<name>").append(esc(w.label)).append("</name></rtept>\n")
        }
        sb.append("  </rte>\n")

        if (route != null && route.points.size >= 2) {
            sb.append("  <trk>\n    <name>").append(esc(name)).append("</name>\n    <trkseg>\n")
            route.points.forEach { p ->
                sb.append("      <trkpt lat=\"").append(p.lat).append("\" lon=\"").append(p.lon).append("\"/>\n")
            }
            sb.append("    </trkseg>\n  </trk>\n")
        }
        sb.append("</gpx>\n")
        return sb.toString()
    }

    /**
     * Wczytuje GPX i zamienia go na punkty trasy.
     * Kolejność: punkty trasy (rtept) → punkty (wpt) → ślad (trkpt, próbkowany).
     */
    /** Nagrany przejazd jako ślad GPX (punkty z czasem). */
    fun exportTrack(name: String, points: List<Pair<GeoPoint, Long>>): String {
        val sb = StringBuilder()
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
        sb.append("<gpx version=\"1.1\" creator=\"MapZ\" xmlns=\"http://www.topografix.com/GPX/1/1\">\n")
        sb.append("<trk><name>").append(esc(name)).append("</name><trkseg>\n")
        for ((p, t) in points) {
            sb.append("<trkpt lat=\"").append(p.lat).append("\" lon=\"").append(p.lon).append("\">")
            sb.append("<time>").append(java.time.Instant.ofEpochMilli(t).toString()).append("</time></trkpt>\n")
        }
        sb.append("</trkseg></trk>\n</gpx>\n")
        return sb.toString()
    }

    fun import(text: String): List<Waypoint> {
        val rte = readPoints(text, "rtept")
        val wpt = readPoints(text, "wpt")
        val trk = readPoints(text, "trkpt")

        val chosen = when {
            rte.size >= 2 -> rte
            wpt.size >= 2 -> wpt
            trk.size >= 2 -> trk
            else -> return emptyList()
        }
        val sampled = sample(chosen, MAX_IMPORT_POINTS)
        return sampled.mapIndexed { i, (p, name) ->
            val label = name ?: when (i) {
                0 -> "Start (GPX)"
                sampled.lastIndex -> "Cel (GPX)"
                else -> "Punkt ${i}"
            }
            Waypoint(p, label)
        }
    }

    /** Czy plik zawiera ślad (trkpt) — wtedy można go dokładnie odwzorować na serwerze. */
    fun hasTrack(text: String): Boolean = readPoints(text, "trkpt").size >= 10

    /** Prosty GPX z samym śladem (dla serwera), najwyżej [max] punktów. */
    fun trackOnly(text: String, max: Int = 1500): String {
        val trk = sample(readPoints(text, "trkpt"), max)
        val sb = StringBuilder("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<gpx version=\"1.1\" creator=\"MapZ\" xmlns=\"http://www.topografix.com/GPX/1/1\"><trk><trkseg>\n")
        trk.forEach { (p, _) -> sb.append("<trkpt lat=\"").append(p.lat).append("\" lon=\"").append(p.lon).append("\"/>\n") }
        sb.append("</trkseg></trk></gpx>")
        return sb.toString()
    }

    private val latRegex = Regex("\\blat\\s*=\\s*[\"']([-0-9.]+)[\"']")
    private val lonRegex = Regex("\\blon\\s*=\\s*[\"']([-0-9.]+)[\"']")
    private val nameRegex = Regex("<name>(.*?)</name>", setOf(RegexOption.DOT_MATCHES_ALL))

    /**
     * Liniowy skaner punktów (wcześniej jeden regex z leniwym `.*?`, który przy niezamkniętych tagach
     * przeszukiwał resztę pliku dla każdego punktu, czyli kwadratowo). Zamknięcie `</tag>` szukamy raz;
     * gdy go brak, nie szukamy go ponownie dla dalszych punktów.
     */
    private fun readPoints(text: String, tag: String): List<Pair<GeoPoint, String?>> {
        val open = "<$tag"
        val close = "</$tag>"
        val out = ArrayList<Pair<GeoPoint, String?>>()
        var pos = 0
        var noMoreClose = false
        while (true) {
            val i = text.indexOf(open, pos)
            if (i < 0) break
            val afterName = i + open.length
            // \b: po nazwie tagu nie może być litery/cyfry (np. <wptx>)
            if (afterName < text.length && (text[afterName].isLetterOrDigit() || text[afterName] == '_')) { pos = afterName; continue }
            val gt = text.indexOf('>', afterName)
            if (gt < 0) break
            val selfClosing = text[gt - 1] == '/'
            val attrs = text.substring(afterName, if (selfClosing) gt - 1 else gt)
            var body: String? = null
            pos = gt + 1
            if (!selfClosing && !noMoreClose) {
                val c = text.indexOf(close, pos)
                if (c < 0) noMoreClose = true else { body = text.substring(pos, c); pos = c + close.length }
            }
            val lat = latRegex.find(attrs)?.groupValues?.get(1)?.toDoubleOrNull() ?: continue
            val lon = lonRegex.find(attrs)?.groupValues?.get(1)?.toDoubleOrNull() ?: continue
            // Współrzędne spoza zakresu wywracałyby mapę (LatLng rzuca wyjątek)
            if (lat !in -90.0..90.0 || lon !in -180.0..180.0) continue
            val name = body?.let { nameRegex.find(it)?.groupValues?.get(1) }?.let { unesc(it).trim() }
                ?.takeIf { it.isNotBlank() }
            out.add(GeoPoint(lat, lon) to name)
        }
        return out
    }

    /** Zostawia najwyżej [max] punktów, równomiernie rozłożonych (zawsze pierwszy i ostatni). */
    private fun <T> sample(list: List<T>, max: Int): List<T> {
        if (list.size <= max) return list
        val step = (list.size - 1).toDouble() / (max - 1)
        return (0 until max).map { i -> list[max(0, (i * step).toInt()).coerceAtMost(list.lastIndex)] }
    }

    private fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
    private fun unesc(s: String) = s.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"").replace("&amp;", "&")
}