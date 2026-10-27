package com.motonav.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.json.JSONObject
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.offline.OfflineManager
import org.maplibre.android.offline.OfflineRegion
import org.maplibre.android.offline.OfflineRegionError
import org.maplibre.android.offline.OfflineRegionStatus
import org.maplibre.android.offline.OfflineTilePyramidRegionDefinition

/** Pobrany obszar mapy. */
data class OfflineArea(
    val id: Long,
    val name: String,
    val sizeBytes: Long,
    val percent: Int,
    val complete: Boolean
)

/**
 * Mapy offline: pobieranie wybranych obszarów do pamięci telefonu.
 * Pobrana mapa wyświetla się bez internetu. Trasę trzeba jednak wyznaczyć, mając zasięg,
 * a samo prowadzenie po wyznaczonej trasie działa już bez internetu.
 */
class OfflineMapsController(private val context: Context) {

    private val manager = OfflineManager.getInstance(context)
    private val regions = mutableMapOf<Long, OfflineRegion>()

    val areas = mutableStateListOf<OfflineArea>()
    var downloadingName by mutableStateOf<String?>(null)
        private set
    var downloadPercent by mutableStateOf(0)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    init {
        // Domyślny limit kafelków jest mały; podnosimy go, żeby zmieściła się cała Holandia
        manager.setOfflineMapboxTileCountLimit(250_000)
        refresh()
    }

    fun refresh() {
        manager.listOfflineRegions(object : OfflineManager.ListOfflineRegionsCallback {
            override fun onList(offlineRegions: Array<OfflineRegion>?) {
                regions.clear()
                areas.clear()
                offlineRegions?.forEach { region ->
                    regions[region.id] = region
                    region.getStatus(object : OfflineRegion.OfflineRegionStatusCallback {
                        override fun onStatus(status: OfflineRegionStatus?) {
                            if (status == null) return
                            areas.removeAll { it.id == region.id }
                            areas.add(toArea(region, status))
                            areas.sortBy { it.name }
                        }

                        override fun onError(error: String?) {}
                    })
                }
            }

            override fun onError(error: String) {
                message = "Nie udało się wczytać listy map: $error"
            }
        })
    }

    /**
     * Pobiera obszar. Dla stylu "auto" pobiera dwie wersje: dzienną i nocną.
     */
    fun download(name: String, bounds: LatLngBounds, maxZoom: Double, mapStyle: String) {
        if (downloadingName != null) {
            message = "Poczekaj, aż skończy się bieżące pobieranie"
            return
        }
        val styles = if (mapStyle == "auto") listOf("liberty", "dark") else listOf(mapStyle)
        message = null
        downloadNext(name, bounds, maxZoom, styles, 0)
    }

    private fun downloadNext(name: String, bounds: LatLngBounds, maxZoom: Double, styles: List<String>, index: Int) {
        if (index >= styles.size) {
            downloadingName = null
            message = "Pobrano: $name"
            refresh()
            return
        }
        val style = styles[index]
        val label = if (styles.size > 1) "$name (${if (style == "dark") "noc" else "dzień"})" else name
        val definition = OfflineTilePyramidRegionDefinition(
            "https://tiles.openfreemap.org/styles/$style",
            bounds,
            5.0,
            maxZoom,
            context.resources.displayMetrics.density
        )
        val metadata = JSONObject().put("name", label).toString().toByteArray(Charsets.UTF_8)

        downloadingName = label
        downloadPercent = 0
        manager.createOfflineRegion(definition, metadata, object : OfflineManager.CreateOfflineRegionCallback {
            override fun onCreate(offlineRegion: OfflineRegion) {
                regions[offlineRegion.id] = offlineRegion
                offlineRegion.setObserver(object : OfflineRegion.OfflineRegionObserver {
                    override fun onStatusChanged(status: OfflineRegionStatus) {
                        downloadPercent = percentOf(status)
                        if (status.isComplete) {
                            offlineRegion.setObserver(null)
                            offlineRegion.setDownloadState(OfflineRegion.STATE_INACTIVE)
                            downloadNext(name, bounds, maxZoom, styles, index + 1)
                        }
                    }

                    override fun onError(error: OfflineRegionError) {
                        message = "Problem z pobieraniem: ${error.message}"
                    }

                    override fun mapboxTileCountLimitExceeded(limit: Long) {
                        offlineRegion.setDownloadState(OfflineRegion.STATE_INACTIVE)
                        downloadingName = null
                        message = "Obszar jest za duży. Przybliż mapę i pobierz mniejszy fragment."
                        refresh()
                    }
                })
                offlineRegion.setDownloadState(OfflineRegion.STATE_ACTIVE)
            }

            override fun onError(error: String) {
                downloadingName = null
                message = "Nie udało się rozpocząć pobierania: $error"
            }
        })
    }

    fun delete(id: Long) {
        val region = regions[id] ?: return
        region.setDownloadState(OfflineRegion.STATE_INACTIVE)
        region.delete(object : OfflineRegion.OfflineRegionDeleteCallback {
            override fun onDelete() {
                regions.remove(id)
                areas.removeAll { it.id == id }
            }

            override fun onError(error: String) {
                message = "Nie udało się usunąć: $error"
            }
        })
    }

    private fun toArea(region: OfflineRegion, status: OfflineRegionStatus): OfflineArea {
        val name = try {
            JSONObject(String(region.metadata, Charsets.UTF_8)).optString("name", "Obszar")
        } catch (e: Exception) {
            "Obszar"
        }
        return OfflineArea(region.id, name, status.completedResourceSize, percentOf(status), status.isComplete)
    }

    private fun percentOf(status: OfflineRegionStatus): Int =
        if (status.requiredResourceCount > 0)
            (100.0 * status.completedResourceCount / status.requiredResourceCount).toInt().coerceIn(0, 100)
        else 0
}
