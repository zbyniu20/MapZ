package com.MapZ.app

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.snapshots.SnapshotStateList

/**
 * Kodowanie wybranego miejsca i punktów planowanej trasy do prostych list (Bundle), żeby adres i plan trasy
 * przeżyły ubicie procesu przez system (rememberSaveable w MapScreen). Czyste funkcje, bez Androida: testowane jednostkowo.
 */
internal fun encodePlace(p: Place?): List<Any> =
    if (p == null) emptyList() else listOf(p.name, p.detail, p.point.lat, p.point.lon, p.city)

internal fun decodePlace(l: List<*>): Place? {
    if (l.size < 5) return null
    return Place(
        name = l[0] as? String ?: return null,
        detail = l[1] as? String ?: return null,
        point = GeoPoint(l[2] as? Double ?: return null, l[3] as? Double ?: return null),
        city = l[4] as? String ?: return null
    )
}

internal fun encodeWaypoint(w: Waypoint): List<Any> = listOf(w.point.lat, w.point.lon, w.label)

internal fun decodeWaypoint(l: List<*>): Waypoint? {
    if (l.size < 3) return null
    return Waypoint(GeoPoint(l[0] as? Double ?: return null, l[1] as? Double ?: return null), l[2] as? String ?: return null)
}

internal val SelectedPlaceSaver: Saver<androidx.compose.runtime.MutableState<Place?>, Any> = Saver(
    save = { encodePlace(it.value) },
    restore = { mutableStateOf((it as? List<*>)?.let(::decodePlace)) }
)

internal val WaypointListSaver: Saver<SnapshotStateList<Waypoint>, Any> = Saver(
    save = { list -> list.map(::encodeWaypoint) },
    restore = { saved ->
        mutableStateListOf<Waypoint>().apply {
            (saved as? List<*>)?.forEach { (it as? List<*>)?.let(::decodeWaypoint)?.let(::add) }
        }
    }
)
