# Graph Report - MapZ  (2026-12-10)

## Corpus Check
- 184 files · ~234,033 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3714 nodes · 9916 edges · 543 communities (92 shown, 451 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 703 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `540b64c8`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- motonav/app/Features.kt
- MapZ/app/MotoCarApp.kt
- CameraGeometryTest
- Compose Map Screen
- motonav/app/Extras.kt
- Review Focus
- GeoPoint
- NavSession
- point
- NavSessionInstrumentedTest
- NavigationEngine
- MotoCarSession
- .nearRoute
- .build
- MapZ/app/NavForegroundService.kt
- CameraTile.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- PoiPanel
- CarPalette
- .distance
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- userErrorText
- .build
- RouteResult
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- Place
- CarNavSync.kt
- MapZ/app/Motion.kt
- MapZ/app/GmNav.kt
- MapZ/app/Cockpit.kt
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- MapZ/app/CockpitFx.kt
- CameraLogicTest
- GmNavigationOverlay
- OfflineMapsController
- .finishedNearDestination
- FreeDriveInfo.kt
- Composable
- RouteGradient
- Screen
- CarLogicTest
- .zone
- MapZ/app/MainActivity.kt
- Roundabout
- Test
- .remember
- MapZ/app/SmoothFollower.kt
- RouteApi
- AltitudeFilter
- CarMapRenderer
- Composable
- GeoPoint
- Place
- GmNavigationOverlay
- LaneHintTest
- Modifier
- PressScaleNode
- SmoothFollower
- beaconStreetOf
- SpeechQueue
- NavigationEngine
- MapZ/app/MotoTheme.kt
- PhoneZoom
- .select
- JSONObject
- Bitmap
- CameraPlacementTest
- .alongRoute
- SmoothFollower
- Composable
- RouteResult
- State
- .reroute
- RouteGradient
- AppIcon
- motonav/app/MapMath.kt
- MotoCarSession
- CurveStrip
- MapZ/app/Features.kt
- TripProgress
- .collection
- Gpx
- Test
- GeoPoint
- curveSummaryText
- Screen
- CarHazardPill
- OffRouteDetectorTest
- motonav/app/Cockpit.kt
- .setOnline
- Lane
- CockpitManeuverIcons
- .onLoaded
- CockpitManeuverIcon
- motonav/app/Net.kt
- BeaconPlacement
- SpeedFilter
- .updateUnsafe
- FuelSearch
- NetworkCallback
- Key
- min
- Paint
- FailureKind
- OfflineMapsController
- OfflineRegionObserver
- ServerErrorKind
- LatLngBounds
- Gpx
- .import
- .search
- routeOverlapShare
- README.md
- ListOfflineRegionsCallback
- .render
- NavExtras
- Typeface
- SearchCallback
- MapStyleTweaks
- FollowMode
- MapZ/app/GmNav.kt
- MapZ/app/OfflineMaps.kt
- .update
- SearchPurpose
- .remapStops
- TripSummaryCard
- motonav/app/MapDialogs.kt
- OfflineRegionDeleteCallback
- MapZ/app/MapDrawer.kt
- MapLayers
- MapStyleTweaks
- OfflineRegionDeleteCallback
- Composable
- WeatherService
- Key

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 122 edges
2. `CarMapRenderer` - 108 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `MapScreen()` - 66 edges
6. `GeoPoint` - 60 edges
7. `MapScreen()` - 59 edges
8. `RouteResult` - 53 edges
9. `NavigationEngine` - 51 edges
10. `AppStorage` - 43 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `motionResize()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Motion.kt
- `MapScreen()` --calls--> `PanelPrefs`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/PanelPrefs.kt
- `CarSearchScreen` --references--> `Job`  [EXTRACTED]
  com/motonav/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavForegroundService` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavForegroundService.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavSession` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavSession.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (543 total, 451 thin omitted)

### Community 0 - "motonav/app/Features.kt"
Cohesion: 0.11
Nodes (17): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+9 more)

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.08
Nodes (6): carDistance(), CarIcons, durationDistanceText(), plural(), carDistance(), distanceText()

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "Compose Map Screen"
Cohesion: 0.05
Nodes (6): KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions(), roadClassZoom(), variantLineColor()

### Community 4 - "motonav/app/Extras.kt"
Cohesion: 0.11
Nodes (5): curveSummaryShort(), fuelErrorText(), TrafficService, WeatherPoint, WeatherService

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "GeoPoint"
Cohesion: 0.13
Nodes (7): geometryOnRoute(), samplePointsAlong(), TrafficIncident, PoiSearch, GeoPoint, PlaceSearch, RouteBubbles

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (3): AnnouncementPlanner, AltOffer, NavSession

### Community 12 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 13 - ".nearRoute"
Cohesion: 0.27
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 17 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.06
Nodes (7): CarAlert, CarAlertPicker, CarHostAlerts, NavForegroundService, NotifContent, CarAlertPickerTest, NavForegroundService

### Community 18 - "CameraTile.kt"
Cohesion: 0.24
Nodes (6): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.15
Nodes (6): RecentTiles(), AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "PoiPanel"
Cohesion: 0.29
Nodes (15): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+7 more)

### Community 25 - "CarPalette"
Cohesion: 0.12
Nodes (9): argb(), CarPalette, carPanel(), carPanelBackground(), CarTripPanel, ChamferDrawable, rgb(), SpeedGaugeView (+1 more)

### Community 26 - ".distance"
Cohesion: 0.15
Nodes (8): rideCurviness(), Geo, Match, OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN, OffRouteDetector

### Community 28 - "CarMapRenderer"
Cohesion: 0.06
Nodes (4): CarMapRenderer, carPixelRatioFor(), NightSignals, FreeDriveInfo

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.10
Nodes (8): await(), Callback, Net, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.14
Nodes (15): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+7 more)

### Community 38 - "RouteResult"
Cohesion: 0.16
Nodes (7): AnnouncementPlanner, Curve, Instruction, NavProgress, Sign, SpeedInterval, RouteApiLogicTest

### Community 39 - "PanelField"
Cohesion: 0.11
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "Place"
Cohesion: 0.05
Nodes (43): AppIcon, OfflineMapsScreen(), OfflineOption(), PlaceSearch, CardRow(), EmptyInfo(), formatDuration(), formatKm() (+35 more)

### Community 45 - "MapZ/app/Motion.kt"
Cohesion: 0.47
Nodes (3): enterMotion(), motionResize(), MotionTokens

### Community 47 - "MapZ/app/GmNav.kt"
Cohesion: 0.17
Nodes (3): NavFitText(), numberWithUnit(), rememberInBackground()

### Community 48 - "MapZ/app/Cockpit.kt"
Cohesion: 0.22
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape()

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.09
Nodes (12): CarCurveCard, CarDims, carFont(), CarIdlePanel, CarStationPrompt, CarTopCard, ShapeView, TurnRingView (+4 more)

### Community 77 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.09
Nodes (14): AuroraShader, cockpitAurora(), cockpitEdgeLight(), pressScale(), PressScaleElement, AuroraShader, cockpitAurora(), cockpitDepth() (+6 more)

### Community 80 - "CameraLogicTest"
Cohesion: 0.06
Nodes (7): Along, CameraReturn, FollowerMath, RouteCompare, RouteSlices, ZoomFilter, CameraLogicTest

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.19
Nodes (19): turnSide(), AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton() (+11 more)

### Community 84 - ".finishedNearDestination"
Cohesion: 0.20
Nodes (3): NavTuning, NavTuningArrivalTest, NavTuningSpeedTest

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.11
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 88 - "Composable"
Cohesion: 0.16
Nodes (20): Box, MapScreen(), motionEnter(), motionExit(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton() (+12 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.07
Nodes (14): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight (+6 more)

### Community 92 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 94 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 98 - "Test"
Cohesion: 0.09
Nodes (11): EtaTracker, InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom() (+3 more)

### Community 99 - ".remember"
Cohesion: 0.07
Nodes (28): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), AltRouteCard(), BackButton(), CategoryChips(), dateText() (+20 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "Composable"
Cohesion: 0.30
Nodes (10): simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), RideDetailScreen(), RidesScreen(), RouteExtras() (+2 more)

### Community 197 - "GeoPoint"
Cohesion: 0.15
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "Place"
Cohesion: 0.12
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (32): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+24 more)

### Community 201 - "LaneHintTest"
Cohesion: 0.26
Nodes (3): laneHint(), laneHintOrAny(), LaneHintTest

### Community 202 - "Modifier"
Cohesion: 0.29
Nodes (7): chamferPath(), cockpitDepth(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing(), motionSpring()

### Community 205 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 206 - "beaconStreetOf"
Cohesion: 0.29
Nodes (4): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), BeaconTextTest

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.12
Nodes (7): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine, Sign

### Community 209 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.06
Nodes (28): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+20 more)

### Community 211 - ".select"
Cohesion: 0.20
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "JSONObject"
Cohesion: 0.23
Nodes (3): Cache, CameraSearch, Result

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 217 - ".alongRoute"
Cohesion: 0.29
Nodes (6): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, SpeedCamera

### Community 218 - "SmoothFollower"
Cohesion: 0.27
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 219 - "Composable"
Cohesion: 0.25
Nodes (19): durationDistanceText(), EmptyInfo(), formatKm(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+11 more)

### Community 220 - "RouteResult"
Cohesion: 0.27
Nodes (5): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), TrafficService

### Community 221 - "State"
Cohesion: 0.18
Nodes (3): AltOffer, State, TripSummary

### Community 225 - "motonav/app/MapMath.kt"
Cohesion: 0.10
Nodes (6): MapHelpers, routeWidth(), ZoomHysteresis, MapHelpers, routeWidth(), ZoomHysteresis

### Community 226 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 227 - "CurveStrip"
Cohesion: 0.16
Nodes (4): CurveSeries, CurveStrip(), RecSpeedBadge(), NavigationOverlay()

### Community 228 - "MapZ/app/Features.kt"
Cohesion: 0.19
Nodes (11): climbOf(), Curviness, curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+3 more)

### Community 234 - "GeoPoint"
Cohesion: 0.17
Nodes (5): GeoTarget, GeoUri, PendingGeo, GeoPoint, GeoUriTest

### Community 235 - "curveSummaryText"
Cohesion: 0.40
Nodes (3): curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 241 - "motonav/app/Cockpit.kt"
Cohesion: 0.20
Nodes (6): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare, googleStyleZoom()

### Community 244 - "Lane"
Cohesion: 0.36
Nodes (4): distToSegment(), Lane, LaneAssist, laneJunctionZoom()

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.26
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 264 - "min"
Cohesion: 0.17
Nodes (4): Cache, CurvePoint, CurveProfile, FarRouteCtx

### Community 265 - "Paint"
Cohesion: 0.06
Nodes (8): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape, CockpitMarker, FuelTile, RouteBubbles, CockpitMarker

### Community 269 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 273 - "OfflineMapsController"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 278 - "ServerErrorKind"
Cohesion: 0.40
Nodes (5): RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

### Community 303 - ".render"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 316 - "NavExtras"
Cohesion: 0.28
Nodes (10): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+2 more)

### Community 331 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 333 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 341 - "MapZ/app/GmNav.kt"
Cohesion: 0.11
Nodes (13): CockpitStartButton(), CurveLayout, normalizeShape(), ShapeNorm, SpeedGauge(), FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat() (+5 more)

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 469 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.14
Nodes (8): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), SplashIntro(), DrawerItem(), MapDrawerContent(), MapZMark()

### Community 484 - "MapStyleTweaks"
Cohesion: 0.28
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 493 - "Composable"
Cohesion: 0.12
Nodes (26): CockpitStartButton(), PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, CategoryChips() (+18 more)

### Community 505 - "Key"
Cohesion: 0.26
Nodes (6): TrafficIncident, RouteResult, Item, NdwHazards, Key, RouteCalcCache

## Knowledge Gaps
- **108 isolated node(s):** `FIXED`, `SECTION_START`, `SECTION_END`, `MAP`, `SEARCH` (+103 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 770 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **451 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `NavSessionInstrumentedTest`, `MapZ/app/NavSession.kt`, `MapZ/app/NavForegroundService.kt`, `VoiceGuide`, `CarPalette`, `.distance`, `CarNavSync.kt`, `.update`, `Typeface`, `CarHud.kt`, `MapZ/app/MotoTheme.kt`, `OfflineMapsController`, `CarLogicTest`, `RouteResult`, `State`, `.reroute`, `Test`, `.remember`, `AltitudeFilter`, `CarHazardPill`, `.setOnline`, `SpeedFilter`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `FIXED`, `SECTION_START`, `SECTION_END` to the rest of the system?**
  _108 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `motonav/app/Features.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11088709677419355 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `Composable` to `Compose Map Screen`, `NetworkCallback`, `min`, `Paint`, `CameraTile.kt`, `CarMapRenderer`, `userErrorText`, `PanelField`, `MapZ/app/Motion.kt`, `NavExtras`, `TripSummaryCard`, `FollowMode`, `beaconStreetOf`, `CameraLogicTest`, `PhoneZoom`, `GmNavigationOverlay`, `FreeDriveInfo.kt`, `MapZ/app/GmNav.kt`, `CameraPlacementTest`, `CarLogicTest`, `MapZ/app/MainActivity.kt`, `Test`, `CurveStrip`, `MapZ/app/SmoothFollower.kt`, `.collection`, `GeoPoint`, `Composable`, `Lane`, `BeaconPlacement`, `.updateUnsafe`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07505285412262157 - nodes in this community are weakly interconnected._