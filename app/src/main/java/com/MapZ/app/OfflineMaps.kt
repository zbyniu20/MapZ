package com.MapZ.app

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import okhttp3.Request
import org.json.JSONObject
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionError
import org.maplibre.android.offline.OfflineRegionStatus
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition
import java.util.Locale
import kotlin.concurrent.thread

/** Pobrany obszar mapy (dzień i noc tego samego obszaru to jeden wpis). */
data class OfflineArea(
    val ids: List<Long>,
    val name: String,
    val sizeBytes: Long,
    val percent: Int,
    val complete: Boolean,
    /** Data wersji danych map, np. „2026-11-01” (null, gdy nieznana). */
    val dataDate: String?
)

/**
 * Mapy offline: pobieranie wybranych obszarów do pamięci telefonu.
 * Pobrana mapa wyświetla się bez internetu. Trasę trzeba jednak wyznaczyć, mając zasięg,
 * a samo prowadzenie po wyznaczonej trasie działa już bez internetu.
 *
 * Jedna mapa na obszar: ponowne pobranie tego samego miejsca zastępuje starą mapę (dopiero po udanym
 * pobraniu nowej), a obszar leżący w całości w już pobranej mapie nie jest pobierany drugi raz.
 * Automatyczna aktualizacja: gdy OpenFreeMap opublikuje nowszą wersję danych, mapy pobierane są od nowa
 * w tle, tylko przez sieć bez limitu (Wi-Fi) i gdy aplikacja jest otwarta.
 */
class OfflineMapsController(activityContext: Context) {
    // Kontekst aplikacji: obserwator pobierania żyje w singletonie OfflineManager i nie może trzymać Activity
    private val context: Context = activityContext.applicationContext

    private val manager = OfflineManager.getInstance(context)
    private val regions = mutableMapOf<Long, OfflineRegion>()
    private val prefs = context.getSharedPreferences("offline_maps", Context.MODE_PRIVATE)
    private val main = Handler(Looper.getMainLooper())

    val areas = mutableStateListOf<OfflineArea>()
    var downloadingName by mutableStateOf<String?>(null)
        private set
    var downloadingUpdate by mutableStateOf(false)
        private set
    var downloadPercent by mutableStateOf(0)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var autoUpdate by mutableStateOf(prefs.getBoolean(KEY_AUTO, true))
        private set

    private var groups: List<Group> = emptyList()
    private var loaded = false
    private var latestVersion: String? = prefs.getString(KEY_VERSION, null)
    private val queue = ArrayDeque<Job>()
    private val busyIds = mutableSetOf<Long>()
    private val deletingIds = mutableSetOf<Long>()

    init {
        // Domyślny limit kafelków jest mały; podnosimy go, żeby zmieściła się cała Holandia
        manager.setOfflineMapboxTileCountLimit(250_000)
        refresh()
        checkVersion(force = false)
    }

    // =================================================================
    // Lista pobranych map
    // =================================================================

    /**
     * Czy prostokąt [b] leży w całości w jednym w pełni pobranym obszarze offline. Zanim lista się wczyta,
     * zwraca true (nie ostrzegamy na podstawie niepełnych danych).
     */
    fun covers(b: LatLngBounds): Boolean = !loaded || groups.any { it.complete && it.contains(b) }

    fun refresh() {
        manager.listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
            override fun onList(offlineRegions: Array<OfflineRegion>?) {
                val list = offlineRegions?.filter { it.id !in deletingIds }.orEmpty()
                regions.clear()
                list.forEach { regions[it.id] = it }
                if (list.isEmpty()) {
                    onLoaded(emptyList())
                    return
                }
                val collected = mutableListOf<Info>()
                var left = list.size
                list.forEach { region ->
                    region.getStatus(object : OfflineRegion.OfflineRegionStatusCallback {
                        override fun onStatus(status: OfflineRegionStatus?) {
                            if (status != null) toInfo(region, status)?.let { collected.add(it) }
                            left--
                            if (left == 0) onLoaded(collected)
                        }

                        override fun onError(error: String?) {
                            left--
                            if (left == 0) onLoaded(collected)
                        }
                    })
                }
            }

            override fun onError(error: String) {
                message = "Nie udało się wczytać listy map: $error"
            }
        })
    }

    private fun onLoaded(all: List<Info>) {
        var list = all
        // Dokładne duplikaty (ten sam obszar, styl i przybliżenie): zostaje najnowszy kompletny.
        // Nie czyścimy w trakcie pobierania, żeby nie skasować świeżo tworzonej mapy.
        if (downloadingName == null) {
            val dupes = mutableListOf<Info>()
            all.groupBy { it.dupKey() }.values.forEach { same ->
                if (same.size > 1) {
                    val ordered = same.sortedWith(compareByDescending<Info> { it.complete }.thenByDescending { it.region.id })
                    dupes.addAll(ordered.drop(1))
                }
            }
            if (dupes.isNotEmpty()) {
                dupes.forEach { removeRegion(it.region) }
                list = all - dupes.toSet()
                message = "Usunięto powtórzone mapy: ${dupes.size}"
            }
        }
        groups = list.groupBy { it.geoKey() }.values.map { Group(it) }.sortedBy { it.name }
        areas.clear()
        areas.addAll(groups.map { it.toArea() })
        loaded = true
        scheduleUpdates()
    }

    // =================================================================
    // Pobieranie
    // =================================================================

    private class Job(
        val name: String,
        val bounds: LatLngBounds,
        val maxZoom: Double,
        val styles: List<String>,
        /** Stare regiony zastępowane przez to pobranie (kasowane dopiero po sukcesie). */
        val replaceIds: List<Long>,
        val update: Boolean
    ) {
        val created = mutableListOf<OfflineRegion>()
    }

    /** Pobiera obszar. Dla stylu "auto" pobiera dwie wersje: dzienną i nocną. */
    fun download(name: String, bounds: LatLngBounds, maxZoom: Double, mapStyle: String) {
        if (downloadingName != null) {
            message = "Poczekaj, aż skończy się bieżące pobieranie"
            return
        }
        val styles = if (mapStyle == "auto") listOf("liberty", "dark") else listOf(mapStyle)
        val wanted = styles.map { styleUrl(it) }
        val covered = groups.firstOrNull { g ->
            g.complete && g.maxZoom >= maxZoom && g.contains(bounds) && g.styles.containsAll(wanted)
        }
        if (covered != null) {
            message = "Ten obszar jest już pobrany: ${covered.name}"
            return
        }
        val replace = groups.filter { it.maxZoom == maxZoom && it.overlap(bounds) >= SAME_AREA_OVERLAP }
            .flatMap { it.ids }
        queue.clear()
        startJob(Job(name, bounds, maxZoom, styles, replace, update = false))
    }

    private fun startJob(job: Job) {
        message = null
        downloadingUpdate = job.update
        downloadNext(job, 0)
    }

    private fun nextQueued() {
        queue.removeFirstOrNull()?.let { startJob(it) }
    }

    private fun downloadNext(job: Job, index: Int) {
        if (index >= job.styles.size) {
            finishJob(job)
            return
        }
        val style = job.styles[index]
        val label = if (job.styles.size > 1) "${job.name} (${if (style == "dark") "noc" else "dzień"})" else job.name
        val definition = OfflineTilePyramidRegionDefinition(
            styleUrl(style),
            job.bounds,
            5.0,
            job.maxZoom,
            context.resources.displayMetrics.density
        )
        val meta = JSONObject().put("name", label).put("base", job.name).put("style", style)
        latestVersion?.let { meta.put("ver", it) }

        downloadingName = label
        downloadPercent = 0
        manager.createOfflineRegion(definition, meta.toString().toByteArray(Charsets.UTF_8),
            object : OfflineManager.CreateOfflineRegionCallback {
                override fun onCreate(offlineRegion: OfflineRegion) {
                    regions[offlineRegion.id] = offlineRegion
                    job.created.add(offlineRegion)
                    busyIds.add(offlineRegion.id)
                    offlineRegion.setObserver(object : OfflineRegion.OfflineRegionObserver {
                        override fun onStatusChanged(status: OfflineRegionStatus) {
                            downloadPercent = percentOf(status)
                            if (status.isComplete) {
                                offlineRegion.setObserver(null)
                                offlineRegion.setDownloadState(OfflineRegion.STATE_INACTIVE)
                                downloadNext(job, index + 1)
                            }
                        }

                        override fun onError(error: OfflineRegionError) {
                            message = "Problem z pobieraniem: ${error.message}"
                        }

                        override fun mapboxTileCountLimitExceeded(limit: Long) {
                            abortJob(
                                job,
                                if (job.update) "Aktualizacja „${job.name}” nie powiodła się: obszar jest za duży."
                                else "Obszar jest za duży. Przybliż mapę i pobierz mniejszy fragment."
                            )
                        }
                    })
                    offlineRegion.setDownloadState(OfflineRegion.STATE_ACTIVE)
                }

                override fun onError(error: String) {
                    abortJob(job, "Nie udało się rozpocząć pobierania: $error")
                }
            })
    }

    private fun finishJob(job: Job) {
        // Nowa mapa gotowa: dopiero teraz kasujemy starą wersję tego obszaru
        job.replaceIds.forEach { id -> regions[id]?.let { removeRegion(it) } }
        busyIds.clear()
        downloadingName = null
        downloadingUpdate = false
        message = (if (job.update) "Zaktualizowano: " else "Pobrano: ") + job.name
        refresh()
        nextQueued()
    }

    /** Przerwanie pobierania: niedokończone regiony kasujemy, stare mapy zostają. */
    private fun abortJob(job: Job, text: String) {
        job.created.forEach { removeRegion(it) }
        busyIds.clear()
        queue.clear()
        downloadingName = null
        downloadingUpdate = false
        message = text
        refresh()
    }

    // =================================================================
    // Usuwanie
    // =================================================================

    fun delete(ids: List<Long>) {
        ids.forEach { id -> regions[id]?.let { removeRegion(it) } }
        areas.removeAll { a -> a.ids.any { it in ids } }
        groups = groups.filter { g -> g.ids.none { it in ids } }
    }

    private fun removeRegion(region: OfflineRegion) {
        val id = region.id
        deletingIds.add(id)
        region.setDownloadState(OfflineRegion.STATE_INACTIVE)
        region.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
            override fun onDelete() {
                deletingIds.remove(id)
                regions.remove(id)
            }

            override fun onError(error: String) {
                deletingIds.remove(id)
                message = "Nie udało się usunąć: $error"
            }
        })
    }

    // =================================================================
    // Automatyczna aktualizacja
    // =================================================================

    fun changeAutoUpdate(on: Boolean) {
        autoUpdate = on
        prefs.edit().putBoolean(KEY_AUTO, on).apply()
        if (on) checkVersion(force = true)
    }

    /** Sprawdza wersję danych OpenFreeMap (raz na 12 godzin) i ewentualnie zleca aktualizację. */
    private fun checkVersion(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - prefs.getLong(KEY_LAST_CHECK, 0L) < CHECK_INTERVAL_MS) {
            scheduleUpdates()
            return
        }
        fetchVersion { v ->
            if (v == null) return@fetchVersion
            latestVersion = v
            prefs.edit().putString(KEY_VERSION, v).putLong(KEY_LAST_CHECK, now).apply()
            scheduleUpdates()
        }
    }

    /** Wersja danych jest w adresie kafelków, np. .../planet/20261101_080013_pt/{z}/{x}/{y}.pbf */
    private fun fetchVersion(onDone: (String?) -> Unit) {
        thread(name = "offline-version") {
            val version = try {
                Net.base.newCall(Request.Builder().url(TILEJSON_URL).build()).execute().use { r ->
                    if (!r.isSuccessful) null
                    else {
                        val tile = JSONObject(r.body?.string() ?: "{}").optJSONArray("tiles")?.optString(0)
                        tile?.let { VERSION_REGEX.find(it)?.groupValues?.get(1) }
                    }
                }
            } catch (e: Exception) {
                null
            }
            main.post { onDone(version) }
        }
    }

    private fun scheduleUpdates() {
        val latest = latestVersion ?: return
        if (!loaded || !autoUpdate || downloadingName != null || queue.isNotEmpty()) return
        // Mapy bez zapisanej wersji (pobrane przed tą funkcją) traktujemy jak nieaktualne
        val stale = groups.filter { g ->
            val v = g.version
            g.complete && (v == null || v < latest)
        }
        if (stale.isEmpty() || !onUnmeteredNetwork()) return
        stale.forEach { g ->
            queue.add(Job(g.name, g.bounds(), g.maxZoom, g.styleNames(), g.ids, update = true))
        }
        nextQueued()
    }

    private fun onUnmeteredNetwork(): Boolean = try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    } catch (e: Exception) {
        false
    }

    // =================================================================
    // Pomocnicze
    // =================================================================

    private class Info(
        val region: OfflineRegion,
        val style: String,
        val north: Double,
        val south: Double,
        val east: Double,
        val west: Double,
        val maxZoom: Double,
        val base: String,
        val version: String?,
        val size: Long,
        val percent: Int,
        val complete: Boolean
    ) {
        fun geoKey(): String =
            String.format(Locale.US, "%.3f,%.3f,%.3f,%.3f,%.1f", north, south, east, west, maxZoom)

        fun dupKey(): String = "$style|${geoKey()}"
    }

    /** Wszystkie style (dzień/noc) jednego obszaru. */
    private class Group(val infos: List<Info>) {
        private val first = infos.first()
        val ids: List<Long> = infos.map { it.region.id }
        val name: String = first.base
        val maxZoom: Double = first.maxZoom
        val styles: Set<String> = infos.map { it.style }.toSet()
        val complete: Boolean = infos.all { it.complete }
        val version: String? = infos.map { it.version }.let { all -> if (all.any { it == null }) null else all.filterNotNull().minOrNull() }

        fun bounds(): LatLngBounds = LatLngBounds.from(first.north, first.east, first.south, first.west)

        fun styleNames(): List<String> = styles.map { it.substringAfterLast('/') }

        fun contains(b: LatLngBounds): Boolean =
            first.north >= b.latitudeNorth - EPS && first.south <= b.latitudeSouth + EPS &&
                    first.east >= b.longitudeEast - EPS && first.west <= b.longitudeWest + EPS

        /** Część wspólna / suma pól prostokątów (0 = rozłączne, 1 = takie same). */
        fun overlap(b: LatLngBounds): Double {
            val w = minOf(first.east, b.longitudeEast) - maxOf(first.west, b.longitudeWest)
            val h = minOf(first.north, b.latitudeNorth) - maxOf(first.south, b.latitudeSouth)
            if (w <= 0 || h <= 0) return 0.0
            val inter = w * h
            val a1 = (first.east - first.west) * (first.north - first.south)
            val a2 = (b.longitudeEast - b.longitudeWest) * (b.latitudeNorth - b.latitudeSouth)
            return inter / (a1 + a2 - inter)
        }

        fun toArea(): OfflineArea = OfflineArea(
            ids = ids,
            name = name,
            sizeBytes = infos.sumOf { it.size },
            percent = infos.minOf { it.percent },
            complete = complete,
            dataDate = version?.take(8)?.takeIf { DATE_REGEX.matches(it) }?.let { formatDataDate(it) }
        )
    }

    private fun toInfo(region: OfflineRegion, status: OfflineRegionStatus): Info? {
        val def = region.definition as? OfflineTilePyramidRegionDefinition ?: return null
        val meta = try {
            JSONObject(String(region.metadata, Charsets.UTF_8))
        } catch (e: Exception) {
            JSONObject()
        }
        val label = meta.optString("name", "Obszar")
        val base = meta.optString("base", "").ifBlank { label.replace(DAY_NIGHT_SUFFIX, "") }
        val b = def.bounds ?: return null
        val styleUrl = def.styleURL ?: return null
        return Info(
            region = region,
            style = styleUrl,
            north = b.latitudeNorth, south = b.latitudeSouth, east = b.longitudeEast, west = b.longitudeWest,
            maxZoom = def.maxZoom,
            base = base,
            version = meta.optString("ver", "").ifBlank { null },
            size = status.completedResourceSize,
            percent = percentOf(status),
            complete = status.isComplete
        )
    }

    private fun styleUrl(style: String) = "https://tiles.openfreemap.org/styles/$style"

    private fun percentOf(status: OfflineRegionStatus): Int =
        if (status.requiredResourceCount > 0)
            (100.0 * status.completedResourceCount / status.requiredResourceCount).toInt().coerceIn(0, 100)
        else 0

    private companion object {
        const val KEY_AUTO = "auto_update"
        const val KEY_VERSION = "latest_version"
        const val KEY_LAST_CHECK = "last_check"
        const val CHECK_INTERVAL_MS = 12 * 60 * 60 * 1000L
        const val TILEJSON_URL = "https://tiles.openfreemap.org/planet"
        const val SAME_AREA_OVERLAP = 0.85
        const val EPS = 0.001
        val VERSION_REGEX = Regex("/planet/([^/]+)/\\{z\\}")
        val DATE_REGEX = Regex("\\d{8}")
        val DAY_NIGHT_SUFFIX = Regex(" \\((dzień|noc)\\)$")

        /** „20261101” -> „1 lis 2026” (polska nazwa miesiąca, jak w nazwach pobranych obszarów). */
        fun formatDataDate(yyyymmdd: String): String? = try {
            val date = java.text.SimpleDateFormat("yyyyMMdd", Locale.US).parse(yyyymmdd)
            date?.let { java.text.SimpleDateFormat("d MMM yyyy", Locale.forLanguageTag("pl-PL")).format(it) }
        } catch (e: Exception) {
            null
        }
    }
}
