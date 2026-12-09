# Graph Report - MapZ  (2026-12-09)

## Corpus Check
- 175 files · ~228,786 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3597 nodes · 10049 edges · 459 communities (79 shown, 380 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 971 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `57d33eb3`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- motonav/app/NavigationEngine.kt
- MapZ/app/MotoCarApp.kt
- CameraGeometryTest
- Compose Map Screen
- MapZ/app/Extras.kt
- Review Focus
- FollowerMath
- NavSession
- MapZ/app/MapLayers.kt
- NavSessionInstrumentedTest
- NavigationEngine
- MotoCarSession
- .build
- motonav/app/MapDrawer.kt
- CarNavSync.kt
- SmoothFollower
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- PressScaleNode
- MapZ/app/CockpitFx.kt
- AppStorage
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- MapScreen
- .build
- Instruction
- SearchScreen
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- OfflineMapsController
- PoiCategory
- motonav/app/GmNav.kt
- EtaTracker
- LaneHintTest
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- .updateOverlay
- .render
- GmNavigationOverlay
- NetworkCallback
- Roundabout
- FreeDriveInfo.kt
- .remember
- AltitudeFilter
- Screen
- CarLogicTest
- MapZ/app/Net.kt
- userErrorText
- motonav/app/Features.kt
- Test
- .remember
- MapZ/app/OfflineMaps.kt
- RouteApi
- CarMapRenderer
- RouteResult
- PoiPanel
- GeoPoint
- MapZ/app/NavForegroundService.kt
- GmNavigationOverlay
- MapZ/app/Features.kt
- NavForegroundService
- .onCreate
- min
- .pick
- CameraLogicTest
- .finishedNearDestination
- MapZ/app/MotoTheme.kt
- CameraLogic.kt
- .select
- Key
- Gpx
- CameraPlacementTest
- .alongRoute
- .lanesFor
- Composable
- SpeedCamera
- .reroute
- RouteApiLogicTest
- MotoCarSession
- LatLngBounds
- remember
- ZoomFilter
- CarBannerKind
- .collection
- Gpx
- Test
- MapZ/app/MainActivity.kt
- MapZ/app/Cockpit.kt
- Screen
- OffRouteDetectorTest
- SpeedFilter
- FuelSearch
- .setOnline
- RouteGradient
- CockpitManeuverIcons
- CockpitManeuverIcons
- CarHudExtras.kt
- WeatherService
- .item
- .remember
- DrawerItem
- ListOfflineRegionsCallback
- .onCreate
- CameraTile.kt
- MapStyleTweaks
- MapZ/app/MapMath.kt
- MapStyleTweaks
- motonav/app/OfflineMaps.kt
- SmoothFollower
- Key
- .build
- .abortJob
- GeoPoint
- .onLoaded
- .search
- OfflineRegionDeleteCallback
- GeoPoint
- README.md
- GeoPoint
- FollowMode
- Typeface
- SearchCallback
- NavForegroundService
- OfflineRegionDeleteCallback
- State
- AnnouncementPlanner
- MapZ/app/CockpitDialogs.kt
- Test

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 138 edges
2. `CarMapRenderer` - 107 edges
3. `MapScreen()` - 106 edges
4. `GeoPoint` - 84 edges
5. `Box` - 79 edges
6. `NavSession` - 71 edges
7. `NavigationEngine` - 61 edges
8. `MapScreen()` - 60 edges
9. `RouteResult` - 57 edges
10. `AppStorage` - 45 edges

## Surprising Connections (you probably didn't know these)
- `RideDetailScreen()` --calls--> `CockpitGhostButton()`  [INFERRED]
  com/motonav/app/FeatureScreens.kt → app/src/main/java/com/MapZ/app/CockpitDialogs.kt
- `RidesScreen()` --calls--> `CockpitProgressRow()`  [INFERRED]
  com/motonav/app/FeatureScreens.kt → app/src/main/java/com/MapZ/app/CockpitDialogs.kt
- `CockpitTurnCard()` --calls--> `CockpitManeuverIcon()`  [INFERRED]
  com/motonav/app/GmNav.kt → app/src/main/java/com/MapZ/app/CockpitManeuverIcons.kt
- `CurveStrip()` --calls--> `formatDistanceShort()`  [INFERRED]
  app/src/main/java/com/MapZ/app/CurveStrip.kt → com/motonav/app/NavigationEngine.kt
- `ClassicNavigationOverlay()` --calls--> `Box`  [INFERRED]
  com/motonav/app/ClassicNav.kt → app/src/main/java/com/MapZ/app/Extras.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (459 total, 380 thin omitted)

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.08
Nodes (5): carDistance(), CarIcons, MotoCarAppService, carDistance(), distanceText()

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "MapZ/app/Extras.kt"
Cohesion: 0.14
Nodes (7): curveSummaryShort(), fuelErrorText(), TrafficService, curveSummaryShort(), fuelErrorText(), WeatherPoint, WeatherService

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (3): TrafficIncident, NavSession, AppSettings

### Community 10 - "NavigationEngine"
Cohesion: 0.07
Nodes (8): RouteGradient, NavigationEngineTest, CurveProfile, Cache, Curve, Geo, NavigationEngine, Match

### Community 12 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 16 - "motonav/app/MapDrawer.kt"
Cohesion: 0.13
Nodes (4): AppIcon, DrawerItem(), MapDrawerContent(), MapZMark()

### Community 18 - "SmoothFollower"
Cohesion: 0.25
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 19 - "VoiceGuide"
Cohesion: 0.05
Nodes (11): SpeechQueue, Item, Offer, DROPPED, INTERRUPT, QUEUED, VoiceGuide, UtteranceProgressListener (+3 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.18
Nodes (4): AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "PressScaleNode"
Cohesion: 0.09
Nodes (12): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+4 more)

### Community 25 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.07
Nodes (13): enterMotion(), MotionTokens, AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine() (+5 more)

### Community 26 - "AppStorage"
Cohesion: 0.07
Nodes (11): PlaceSearch, RoutePoi, RoutePoiSearch, ActiveNav, AppStorage, Place, SavedRoute, Waypoint (+3 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "MapScreen"
Cohesion: 0.09
Nodes (34): CockpitCardRow(), CockpitStartButton(), Curviness, curvinessOf(), simplifyShape(), BackButton(), CategoryChips(), dateText() (+26 more)

### Community 36 - ".build"
Cohesion: 0.13
Nodes (15): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+7 more)

### Community 38 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 39 - "SearchScreen"
Cohesion: 0.06
Nodes (42): OfflineMapsScreen(), OfflineOption(), PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo (+34 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "PoiCategory"
Cohesion: 0.11
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 45 - "motonav/app/GmNav.kt"
Cohesion: 0.13
Nodes (10): CurveLayout, RecSpeedBadge(), ShapeNorm, SpeedGauge(), Stat(), TripSummaryCard(), ClassicColors, normalizeShape() (+2 more)

### Community 48 - "LaneHintTest"
Cohesion: 0.25
Nodes (4): Lane, laneHint(), laneHintOrAny(), LaneHintTest

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "NavSession"
Cohesion: 0.10
Nodes (3): NavSession, AppSettings, SpeechOut

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.07
Nodes (18): CarCurveCard, ShapeView, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground() (+10 more)

### Community 80 - ".render"
Cohesion: 0.21
Nodes (6): rideCurveCount(), RideShare, Ride, RidePoint, RideStore, simplifyShape()

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.07
Nodes (33): turnSide(), CockpitManeuverIcon(), CurveSeries, CurveStrip(), normalizeShape(), AltitudeChip(), CockpitTurnCard(), GmColors (+25 more)

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.13
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 88 - ".remember"
Cohesion: 0.08
Nodes (26): DirectionsSheet(), DirectionsTop(), CategoryChips(), RecentTiles(), FuelStrip(), MapScreen(), KeepScreenOn(), rememberHourNow() (+18 more)

### Community 89 - "AltitudeFilter"
Cohesion: 0.23
Nodes (3): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.11
Nodes (7): CarManeuverMap, CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 92 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 94 - "userErrorText"
Cohesion: 0.22
Nodes (4): looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 95 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (22): climbOf(), curvinessDots(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast(), overpassHostLabel() (+14 more)

### Community 98 - "Test"
Cohesion: 0.12
Nodes (10): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), laneJunctionZoom(), roadClassZoom() (+2 more)

### Community 99 - ".remember"
Cohesion: 0.14
Nodes (21): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), Box, AltRouteCard(), BackButton(), dateText(), ElevationChart() (+13 more)

### Community 101 - "RouteApi"
Cohesion: 0.09
Nodes (12): AvoidOptions, RouteApi, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteServerException (+4 more)

### Community 109 - "RouteResult"
Cohesion: 0.33
Nodes (4): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong()

### Community 196 - "PoiPanel"
Cohesion: 0.12
Nodes (30): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+22 more)

### Community 197 - "GeoPoint"
Cohesion: 0.16
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (30): NavFitText(), ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge() (+22 more)

### Community 201 - "MapZ/app/Features.kt"
Cohesion: 0.15
Nodes (11): climbOf(), Curviness, curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+3 more)

### Community 204 - ".onCreate"
Cohesion: 0.20
Nodes (3): FileSourceCallback, SplashIntro(), FileSourceCallback

### Community 205 - "min"
Cohesion: 0.22
Nodes (3): Cache, CurvePoint, CurveProfile

### Community 209 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.07
Nodes (14): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, CockpitShape, cockpitTypography(), MotoTheme() (+6 more)

### Community 211 - ".select"
Cohesion: 0.19
Nodes (7): RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, Osm, RoadHazardsTest

### Community 216 - "CameraPlacementTest"
Cohesion: 0.16
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 217 - ".alongRoute"
Cohesion: 0.29
Nodes (6): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, SpeedCamera

### Community 219 - "Composable"
Cohesion: 0.19
Nodes (23): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+15 more)

### Community 221 - "SpeedCamera"
Cohesion: 0.24
Nodes (6): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera

### Community 228 - "remember"
Cohesion: 0.18
Nodes (3): NavFitText(), numberWithUnit(), rememberInBackground()

### Community 230 - "CarBannerKind"
Cohesion: 0.50
Nodes (4): CarBannerKind, MESSAGE, NO_GPS, OFFLINE

### Community 234 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): GeoTarget, GeoUri, PendingGeo, MainActivity, GeoUriTest, MainActivity

### Community 235 - "MapZ/app/Cockpit.kt"
Cohesion: 0.09
Nodes (9): curvyColor(), curvySegments(), curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare, routeWidth() (+1 more)

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 241 - "FuelSearch"
Cohesion: 0.33
Nodes (4): FuelSearch, FuelStation, AltOffer, State

### Community 245 - "CockpitManeuverIcons"
Cohesion: 0.25
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 248 - "CarHudExtras.kt"
Cohesion: 0.09
Nodes (13): CarHazardPill, BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarLaneRow, LaneView (+5 more)

### Community 253 - ".item"
Cohesion: 0.32
Nodes (3): Item, NdwHazards, NdwHazardsTest

### Community 254 - ".remember"
Cohesion: 0.26
Nodes (3): CameraSearch, Cache, Result

### Community 256 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 265 - "CameraTile.kt"
Cohesion: 0.07
Nodes (4): CockpitMarker, FuelTile, RouteBubbles, CockpitMarker

### Community 266 - "MapStyleTweaks"
Cohesion: 0.29
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 269 - "MapZ/app/MapMath.kt"
Cohesion: 0.15
Nodes (4): BeaconPlacement, MapHelpers, routeWidth(), ZoomHysteresis

### Community 272 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 273 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 278 - "SmoothFollower"
Cohesion: 0.13
Nodes (4): navTilt(), FollowFrame, FrameGate, SmoothFollower

### Community 288 - "GeoPoint"
Cohesion: 0.14
Nodes (6): geometryOnRoute(), samplePointsAlong(), TrafficService, GeoPoint, PlaceSearch, RouteBubbles

### Community 292 - ".onLoaded"
Cohesion: 0.26
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 298 - "GeoPoint"
Cohesion: 0.11
Nodes (17): rideCurviness(), Curve, formatDistanceShort(), Geo, GeoPoint, Match, NavigationEngine, NavProgress (+9 more)

### Community 303 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 485 - "State"
Cohesion: 0.19
Nodes (5): TrafficIncident, AltOffer, State, TripSummary, Utterance

### Community 493 - "MapZ/app/CockpitDialogs.kt"
Cohesion: 0.18
Nodes (11): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+3 more)

## Knowledge Gaps
- **101 isolated node(s):** `OFF`, `NORTH_UP`, `HEADING`, `CAMERA`, `WARNING` (+96 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 681 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **380 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `.remember` to `DrawerItem`, `Compose Map Screen`, `Test`, `FollowerMath`, `MapZ/app/MapLayers.kt`, `CameraTile.kt`, `MapZ/app/MapMath.kt`, `motonav/app/OfflineMaps.kt`, `SmoothFollower`, `SmoothFollower`, `.build`, `AppStorage`, `GeoPoint`, `MapScreen`, `Instruction`, `SearchScreen`, `SunTimesTest`, `motonav/app/GmNav.kt`, `GeoPoint`, `FollowMode`, `PoiPanel`, `.onCreate`, `.updateOverlay`, `CameraLogic.kt`, `GmNavigationOverlay`, `NetworkCallback`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `Composable`, `SpeedCamera`, `.reroute`, `userErrorText`, `motonav/app/Features.kt`, `Test`, `.remember`, `.collection`, `MapZ/app/MainActivity.kt`, `MapZ/app/Cockpit.kt`?**
  _High betweenness centrality (0.119) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OFF`, `NORTH_UP`, `HEADING` to the rest of the system?**
  _101 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0796221322537112 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `NavSession` to `NavSessionInstrumentedTest`, `CarNavSync.kt`, `VoiceGuide`, `.build`, `AppStorage`, `CarMapRenderer`, `AnnouncementPlanner`, `GeoPoint`, `OfflineMapsController`, `motonav/app/GmNav.kt`, `EtaTracker`, `MapZ/app/NavForegroundService.kt`, `CarHud.kt`, `NavForegroundService`, `.updateOverlay`, `.pick`, `.onFix`, `AltitudeFilter`, `CarLogicTest`, `.reroute`, `motonav/app/Features.kt`, `.update`, `Test`, `State`, `.handleLocation`, `SpeedFilter`, `.setOnline`, `CarHudExtras.kt`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 7 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.05093167701863354 - nodes in this community are weakly interconnected._