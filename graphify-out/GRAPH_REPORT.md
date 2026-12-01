# Graph Report - MapZ  (2026-12-01)

## Corpus Check
- 158 files · ~212,790 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3343 nodes · 9190 edges · 496 communities (78 shown, 418 thin omitted)
- Extraction: 92% EXTRACTED · 8% INFERRED · 0% AMBIGUOUS · INFERRED: 741 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `1ae890a6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- .remember
- CameraGeometryTest
- Compose Map Screen
- RouteResult
- Review Focus
- SmoothFollower.kt
- NavSession
- point
- NavSessionInstrumentedTest
- NavigationEngine
- Android Auto App
- Place
- NavForegroundService
- Modifier
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- MapZ/app/CockpitFx.kt
- NavForegroundService
- CarMapRenderer
- ClassicNavigationOverlay
- GmNav (default nav skin)
- userErrorText
- .build
- MapZ/app/FeatureScreens.kt
- CockpitManeuverIcons
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- OfflineMapsController
- MapZ/app/Features.kt
- EtaTracker
- GeoTarget
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- .finishedNearDestination
- PressScaleNode
- MapScreen
- DrawerItem
- CameraLogicTest
- Lane
- Composable
- RouteGradient
- Screen
- CarLogicTest
- MapZ/app/Extras.kt
- CameraTile.kt
- Test
- .remember
- OfflineMaps.kt
- NetworkCallback
- .onCreate
- CarMapRenderer
- MapZ/app/NavText.kt
- PoiPanel
- GeoPoint
- Composable
- GmNavigationOverlay
- Style
- MapZ/app/RouteBubbles.kt
- MapZ/app/Cockpit.kt
- ManeuverIcons
- MotoCarSession
- SpeechQueue
- NavigationEngine
- remember
- MapScreen
- GeoPoint
- .search
- .build
- Composable
- SearchScreen
- motonav/app/ManeuverIcons.kt
- CockpitStartButton
- .update
- MotoCarSession
- SmoothFollower
- MainActivity
- Gpx
- RectF
- .parse
- motonav/app/Features.kt
- CameraPlacementTest
- CarHudExtras.kt
- OffRouteDetectorTest
- SpeedFilter
- FollowerMath
- .init
- MapZ/app/CarMapRenderer.kt
- CockpitManeuverIcons
- CarNavSync.kt
- RouteApiLogicTest
- FuelSearch
- MainActivity
- .onLoaded
- LatLngBounds
- .item
- OfflineRegionDeleteCallback
- RouteGradient
- .iconAngleDeg
- motonav/app/MapDialogs.kt
- CarHazardPill
- motonav/app/MapMath.kt
- GeoPoint
- OfflineRegionDeleteCallback
- Paint
- MapStyleTweaks
- Screen
- motonav/app/Cockpit.kt
- MapStyleTweaks
- motonav/app/OfflineMaps.kt
- BeaconPlacement
- RouteSlices
- Key
- Bitmap
- MapLayers
- FollowMode
- .abortJob
- SearchPurpose
- AppIcon
- AppIcon
- ListOfflineRegionsCallback
- MapZ/app/SmoothFollower.kt
- motonav/app/MapDrawer.kt
- .import
- SearchCallback
- .bearing
- SearchPurpose
- README.md
- FuelTile.kt
- CameraKind
- AppSettings

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 123 edges
2. `GeoPoint` - 101 edges
3. `CarMapRenderer` - 89 edges
4. `NavSession` - 71 edges
5. `GeoPoint` - 69 edges
6. `RouteResult` - 67 edges
7. `MapScreen()` - 59 edges
8. `NavigationEngine` - 57 edges
9. `RouteResult` - 53 edges
10. `MapScreen()` - 44 edges

## Surprising Connections (you probably didn't know these)
- `ClassicManeuverCard()` --calls--> `NavFitText()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/NavText.kt
- `ClassicNavigationOverlay()` --calls--> `NavFitText()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/NavText.kt
- `ClassicNavigationOverlay()` --calls--> `AltRouteCard()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/FeatureScreens.kt
- `ClassicNavigationOverlay()` --calls--> `LaneRow()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/FeatureScreens.kt
- `ClassicNavigationOverlay()` --calls--> `formatDuration()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/Screens.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (496 total, 418 thin omitted)

### Community 0 - "Place"
Cohesion: 0.18
Nodes (5): routeKey(), ActiveNav, AppStorage, SavedRoute, Waypoint

### Community 1 - ".remember"
Cohesion: 0.29
Nodes (4): Box, Cache, CameraSearch, Result

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "Compose Map Screen"
Cohesion: 0.06
Nodes (3): KeepScreenOn(), rememberHourNow(), rememberMinuteNow()

### Community 4 - "RouteResult"
Cohesion: 0.08
Nodes (15): RouteResult, Sign, SpeedInterval, AvoidOptions, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER (+7 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (5): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession, AppSettings

### Community 10 - "NavigationEngine"
Cohesion: 0.12
Nodes (4): Curve, NavigationEngine, routeOverlapShare(), NavigationEngineTest

### Community 12 - "Android Auto App"
Cohesion: 0.08
Nodes (7): carDistance(), distanceText(), durationDistanceText(), MotoCarAppService, plural(), carDistance(), distanceText()

### Community 13 - "Place"
Cohesion: 0.19
Nodes (4): PlaceSearch, placeKey(), Place, CombinedSearch

### Community 18 - "Modifier"
Cohesion: 0.43
Nodes (4): cockpitDepth(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing()

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.11
Nodes (6): RecentTiles(), Gpx, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.05
Nodes (20): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+12 more)

### Community 30 - "ClassicNavigationOverlay"
Cohesion: 0.05
Nodes (36): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), ClassicManeuverCard(), ClassicNavigationOverlay(), CurveSeries, CurveStrip(), RecSpeedBadge() (+28 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.10
Nodes (8): await(), Callback, Net, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.15
Nodes (12): CarConfirmStopScreen, CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen (+4 more)

### Community 38 - "MapZ/app/FeatureScreens.kt"
Cohesion: 0.19
Nodes (8): ClassicColors, CurveLayout, normalizeShape(), ShapeNorm, ClassicColors, normalizeShape(), ShapeNorm, SpeedGauge()

### Community 39 - "CockpitManeuverIcons"
Cohesion: 0.25
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "MapZ/app/Features.kt"
Cohesion: 0.11
Nodes (16): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast() (+8 more)

### Community 48 - "GeoTarget"
Cohesion: 0.22
Nodes (3): GeoTarget, GeoUri, PendingGeo

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.09
Nodes (12): CarCurveCard, CarIdlePanel, CarPalette, carPanel(), carPanelBackground(), CarTripPanel, ChamferDrawable, ShapeView (+4 more)

### Community 82 - "MapScreen"
Cohesion: 0.24
Nodes (9): CategoryChips(), BottomPanel(), BrowseTop(), ChipButton(), DirectionsSheet(), FuelStrip(), HScrollRow(), OptionRow() (+1 more)

### Community 83 - "DrawerItem"
Cohesion: 0.70
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 84 - "CameraLogicTest"
Cohesion: 0.12
Nodes (3): RouteCompare, ZoomFilter, CameraLogicTest

### Community 85 - "Lane"
Cohesion: 0.36
Nodes (4): Lane, laneHint(), laneJunctionZoom(), LaneHintTest

### Community 88 - "Composable"
Cohesion: 0.18
Nodes (11): CategoryChips(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HScrollRow(), ManeuverIcon() (+3 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.08
Nodes (13): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight (+5 more)

### Community 94 - "MapZ/app/Extras.kt"
Cohesion: 0.06
Nodes (17): curveSummaryShort(), geometryOnRoute(), WeatherPoint, WeatherService, CameraKind, FIXED, SECTION_END, SECTION_START (+9 more)

### Community 98 - "Test"
Cohesion: 0.16
Nodes (8): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), MapMathTest

### Community 99 - ".remember"
Cohesion: 0.11
Nodes (28): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), simplifyShape(), AltRouteCard(), BackButton() (+20 more)

### Community 102 - ".onCreate"
Cohesion: 0.15
Nodes (4): FileSourceCallback, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 196 - "PoiPanel"
Cohesion: 0.15
Nodes (19): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+11 more)

### Community 197 - "GeoPoint"
Cohesion: 0.11
Nodes (8): geometryOnRoute(), samplePointsAlong(), GeoPoint, RouteResult, SpeedInterval, AvoidOptions, RouteApi, RouteBubbles

### Community 198 - "Composable"
Cohesion: 0.25
Nodes (14): simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen(), RidesScreen() (+6 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (32): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+24 more)

### Community 204 - "MapZ/app/Cockpit.kt"
Cohesion: 0.26
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 206 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.08
Nodes (11): Cache, CurvePoint, CurveProfile, Cache, CurveProfile, ElevationService, Curve, Geo (+3 more)

### Community 209 - "remember"
Cohesion: 0.08
Nodes (13): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, CockpitShape, cockpitTypography(), MotoTheme() (+5 more)

### Community 213 - "MapScreen"
Cohesion: 0.26
Nodes (3): ManeuverCarpet, P, MapScreen()

### Community 214 - "GeoPoint"
Cohesion: 0.10
Nodes (15): FuelSearch, FuelStation, PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING (+7 more)

### Community 218 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 219 - "Composable"
Cohesion: 0.17
Nodes (22): MapScreen(), variantLineColor(), DirectionsTop(), rememberInBackground(), EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow() (+14 more)

### Community 220 - "SearchScreen"
Cohesion: 0.25
Nodes (21): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), itemsUnique(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+13 more)

### Community 222 - "CockpitStartButton"
Cohesion: 0.19
Nodes (21): ManeuverListDialog(), RoundTripDialog(), RouteOptionsDialog(), CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider() (+13 more)

### Community 227 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 233 - "RectF"
Cohesion: 0.21
Nodes (4): MapHelpers, routeWidth(), ZoomHysteresis, RequestStartupPermissions()

### Community 235 - "motonav/app/Features.kt"
Cohesion: 0.09
Nodes (23): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), LaneAssist, overpass(), overpassFast() (+15 more)

### Community 236 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 238 - "CarHudExtras.kt"
Cohesion: 0.20
Nodes (6): LaneView, laneHintOrAny(), drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 244 - "MapZ/app/CarMapRenderer.kt"
Cohesion: 0.14
Nodes (5): CarDims, carFont(), CarStationPrompt, CarTopCard, LimitSignView

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.21
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 251 - ".onLoaded"
Cohesion: 0.26
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 260 - "CarHazardPill"
Cohesion: 0.12
Nodes (8): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, EdgeGlowView

### Community 261 - "motonav/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 262 - "GeoPoint"
Cohesion: 0.12
Nodes (4): AltOffer, Prepared, Remapped, State

### Community 266 - "MapStyleTweaks"
Cohesion: 0.33
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 267 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 268 - "motonav/app/Cockpit.kt"
Cohesion: 0.23
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 272 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 273 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 280 - "Key"
Cohesion: 0.24
Nodes (4): Key, RouteCalcCache, Key, RouteCalcCache

### Community 283 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 287 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 293 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.14
Nodes (4): CameraReturn, PhoneZoom, navTilt(), roadClassZoom()

### Community 295 - "motonav/app/MapDrawer.kt"
Cohesion: 0.50
Nodes (3): DrawerItem(), MapDrawerContent(), MapZMark()

### Community 298 - ".bearing"
Cohesion: 0.18
Nodes (7): samplePointsAlong(), TrafficIncident, TrafficService, Geo, Match, Item, NdwHazards

### Community 299 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 460 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

## Knowledge Gaps
- **89 isolated node(s):** `DROPPED`, `INTERRUPT`, `QUEUED`, `CAFE`, `FOOD` (+84 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 695 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **418 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `CarHazardPill`, `GeoPoint`, `NavSessionInstrumentedTest`, `MapZ/app/NavForegroundService.kt`, `NavForegroundService`, `VoiceGuide`, `CarMapRenderer`, `ClassicNavigationOverlay`, `OfflineMapsController`, `EtaTracker`, `Style`, `CarHud.kt`, `remember`, `MapScreen`, `GeoPoint`, `.update`, `SpeedFilter`, `.init`, `CarNavSync.kt`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `NavSession` (e.g. with `EtaTracker` and `OffRouteDetector`) actually correct?**
  _`NavSession` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DROPPED`, `INTERRUPT`, `QUEUED` to the rest of the system?**
  _89 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.05547785547785548 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `CameraGeometryTest`, `RouteResult`, `SmoothFollower.kt`, `NavSessionInstrumentedTest`, `NavigationEngine`, `Place`, `BeaconPlacement`, `RouteSlices`, `MapLayers`, `CarMapRenderer`, `ClassicNavigationOverlay`, `userErrorText`, `MapZ/app/FeatureScreens.kt`, `.bearing`, `MapZ/app/Features.kt`, `GeoTarget`, `PoiPanel`, `Style`, `CarHud.kt`, `MapZ/app/RouteBubbles.kt`, `MapZ/app/Cockpit.kt`, `CameraLogicTest`, `MapScreen`, `SearchScreen`, `MapZ/app/Extras.kt`, `CameraTile.kt`, `.remember`, `Gpx`, `RectF`, `.parse`, `OffRouteDetectorTest`, `RouteApiLogicTest`, `.item`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Are the 21 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 21 INFERRED edges - model-reasoned connections that need verification._
- **Should `RouteResult` be split into smaller, more focused modules?**
  _Cohesion score 0.07890122735242548 - nodes in this community are weakly interconnected._