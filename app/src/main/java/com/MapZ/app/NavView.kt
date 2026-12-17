package com.MapZ.app

import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue

/**
 * Widok stanu nawigacji dla MapScreen: każde pole to osobny derivedStateOf nad [NavSession.State].
 * Composable czytający np. `nav.navigating` odświeża się tylko wtedy, gdy zmieni się ta wartość, a nie przy każdym
 * odczycie GPS (cały stan kopiuje się kilka razy na sekundę). Pola szybko zmienne (location, progress, speedKmh…)
 * czytaj tylko tam, gdzie to konieczne: w osobnych composable, w snapshotFlow albo w obsłudze zdarzeń przez
 * `NavSession.state.value`.
 */
internal class NavView(private val src: State<NavSession.State>) {
    val navigating: Boolean by derivedStateOf { src.value.navigating }
    val arrived: Boolean by derivedStateOf { src.value.arrived }
    val progress: NavProgress? by derivedStateOf { src.value.progress }
    val route: RouteResult? by derivedStateOf { src.value.route }
    val waypoints: List<Waypoint> by derivedStateOf { src.value.waypoints }
    val stopsAhead: List<GeoPoint> by derivedStateOf { src.value.stopsAhead }
    val location: GeoPoint? by derivedStateOf { src.value.location }
    val bearing: Double by derivedStateOf { src.value.bearing }
    val speedKmh: Int? by derivedStateOf { src.value.speedKmh }
    val accuracyM: Float? by derivedStateOf { src.value.accuracyM }
    val bearingKnown: Boolean by derivedStateOf { src.value.bearingKnown }
    val gpsStale: Boolean by derivedStateOf { src.value.gpsStale }
    val online: Boolean by derivedStateOf { src.value.online }
    val rerouting: Boolean by derivedStateOf { src.value.rerouting }
    val message: String? by derivedStateOf { src.value.message }
    val voiceOn: Boolean by derivedStateOf { src.value.voiceOn }
    val simulate: Boolean by derivedStateOf { src.value.simulate }
    val simSpeedKmh: Int by derivedStateOf { src.value.simSpeedKmh }
    val hazardText: String? by derivedStateOf { src.value.hazardText }
    val hazardKind: String? by derivedStateOf { src.value.hazardKind }
    val hazardDistanceM: Double by derivedStateOf { src.value.hazardDistanceM }
    val cameras: List<SpeedCamera> by derivedStateOf { src.value.cameras }
    val fuel: List<FuelStation> by derivedStateOf { src.value.fuel }
    val fuelLoading: Boolean by derivedStateOf { src.value.fuelLoading }
    val fuelError: String? by derivedStateOf { src.value.fuelError }
    val incidents: List<TrafficIncident> by derivedStateOf { src.value.incidents }
    val ndwHazards: List<TrafficIncident> by derivedStateOf { src.value.ndwHazards }
    val delayNote: String? by derivedStateOf { src.value.delayNote }
    val curveLine: List<GeoPoint> by derivedStateOf { src.value.curveLine }
    val curveColor: String by derivedStateOf { src.value.curveColor }
    val curveProfile: List<CurvePoint> by derivedStateOf { src.value.curveProfile }
    val turnArrows: List<Pair<GeoPoint, Double>> by derivedStateOf { src.value.turnArrows }
    val maneuverLine: List<GeoPoint> by derivedStateOf { src.value.maneuverLine }
    val recording: Boolean by derivedStateOf { src.value.recording }
    val recordedM: Double by derivedStateOf { src.value.recordedM }
    val recordedCount: Int by derivedStateOf { src.value.recordedCount }
    val finishedRecording: List<Pair<GeoPoint, Long>>? by derivedStateOf { src.value.finishedRecording }
    val curveSeries: CurveSeries? by derivedStateOf { src.value.curveSeries }
    val corners: List<Corner> by derivedStateOf { src.value.corners }
    val altitudeM: Double? by derivedStateOf { src.value.altitudeM }
    val lanes: List<Lane>? by derivedStateOf { src.value.lanes }
    val altOffer: NavSession.AltOffer? by derivedStateOf { src.value.altOffer }
    val tripSummary: NavSession.TripSummary? by derivedStateOf { src.value.tripSummary }
    val etaMs: Long by derivedStateOf { src.value.etaMs }
    val trafficHindrance: Boolean by derivedStateOf { src.value.trafficHindrance }
}
