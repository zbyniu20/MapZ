# Graph Report - MapZ  (2026-12-07)

## Corpus Check
- 170 files · ~222,551 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3500 nodes · 9772 edges · 474 communities (75 shown, 399 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 936 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `6961c6a6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/CockpitManeuverIcons.kt
- motonav/app/NavigationEngine.kt
- CameraGeometryTest
- Compose Map Screen
- RouteResult
- Review Focus
- SmoothFollower.kt
- NavSession
- MapZ/app/CarMapRenderer.kt
- NavSessionInstrumentedTest
- NavigationEngine
- Android Auto App
- .nearRoute
- MapZ/app/CockpitDialogs.kt
- MapZ/app/MapDrawer.kt
- MapZ/app/NavForegroundService.kt
- MapZ/app/Features.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- .init
- MapZ/app/CockpitFx.kt
- AppStorage
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- userErrorText
- .build
- Instruction
- CockpitManeuverIcons
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- OfflineMapsController
- MapZ/app/GmNav.kt
- min
- SearchScreen
- Build & Test Guidance
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- .finishedNearDestination
- MapZ/app/SmoothFollower.kt
- Box
- NetworkCallback
- CameraLogicTest
- FreeDriveInfo.kt
- MapScreen
- RouteGradient
- Screen
- CarLogicTest
- CarLogic.kt
- motonav/app/Extras.kt
- motonav/app/Features.kt
- Test
- .remember
- MapZ/app/OfflineMaps.kt
- MapZ/app/Extras.kt
- MapZ/app/MainActivity.kt
- CarMapRenderer
- .onCreate
- PoiPanel
- GeoPoint
- MapZ/app/NavSession.kt
- GmNavigationOverlay
- State
- RouteGradient
- CurveProfile
- ManeuverIcons
- .build
- drawLaneArrow
- .import
- MapZ/app/MotoTheme.kt
- MessageFader
- .select
- CameraPlacementTest
- .build
- MapScreen
- FollowMode
- MapScreen
- .update
- MotoCarSession
- .collection
- Gpx
- CarCurveCard
- Screen
- CarHazardPill
- OffRouteDetectorTest
- SpeedFilter
- .setOnline
- CockpitManeuverIcons
- CarNavSync.kt
- laneHint
- Gpx
- LatLngBounds
- MapZ/app/NavigationEngine.kt
- .item
- ListOfflineRegionsCallback
- .updateUnsafe
- OfflineRegionDeleteCallback
- NavSession
- MapZ/app/RouteBubbles.kt
- MapZ/app/Cockpit.kt
- MapStyleTweaks
- .select
- MapZ/app/MapMath.kt
- MapStyleTweaks
- motonav/app/OfflineMaps.kt
- BeaconPlacement
- PressScaleNode
- MapLayers
- .abortJob
- OfflineRegionDeleteCallback
- .onLoaded
- NavigationEngine
- GeoPoint
- README.md
- .duplicatesOf
- Key
- CockpitMarker
- AppIcon
- ChamferDrawable
- SearchPurpose
- CameraLogic.kt
- .handleLocation
- LaneView
- MapFonts

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 122 edges
2. `MapScreen()` - 100 edges
3. `CarMapRenderer` - 93 edges
4. `GeoPoint` - 84 edges
5. `Box` - 72 edges
6. `NavSession` - 71 edges
7. `NavigationEngine` - 62 edges
8. `MapScreen()` - 60 edges
9. `RouteResult` - 57 edges
10. `AppStorage` - 44 edges

## Surprising Connections (you probably didn't know these)
- `ClassicNavigationOverlay()` --calls--> `formatDistanceShort()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/NavigationEngine.kt
- `ClassicManeuverCard()` --calls--> `formatDistanceShort()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/NavigationEngine.kt
- `RideDetailScreen()` --calls--> `CockpitStartButton()`  [INFERRED]
  com/motonav/app/FeatureScreens.kt → app/src/main/java/com/MapZ/app/CockpitControls.kt
- `DirectionsSheet()` --calls--> `CockpitStartButton()`  [INFERRED]
  com/motonav/app/Overlays.kt → app/src/main/java/com/MapZ/app/CockpitControls.kt
- `DrawRouteBar()` --calls--> `CockpitStartButton()`  [INFERRED]
  com/motonav/app/Overlays.kt → app/src/main/java/com/MapZ/app/CockpitControls.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (474 total, 399 thin omitted)

### Community 0 - "MapZ/app/CockpitManeuverIcons.kt"
Cohesion: 0.26
Nodes (3): enterMotion(), MotionTokens, enterMotion()

### Community 1 - "motonav/app/NavigationEngine.kt"
Cohesion: 0.13
Nodes (6): RouteApiLogicTest, Geo, Instruction, Match, Sign, SpeedInterval

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "Compose Map Screen"
Cohesion: 0.06
Nodes (3): KeepScreenOn(), rememberHourNow(), rememberMinuteNow()

### Community 4 - "RouteResult"
Cohesion: 0.09
Nodes (12): AvoidOptions, RouteApi, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteServerException (+4 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.27
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 10 - "NavigationEngine"
Cohesion: 0.12
Nodes (3): NavigationEngineTest, Curve, NavigationEngine

### Community 12 - "Android Auto App"
Cohesion: 0.06
Nodes (8): carDistance(), MotoCarAppService, plural(), carDistance(), distanceText(), MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 13 - ".nearRoute"
Cohesion: 0.27
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - "MapZ/app/CockpitDialogs.kt"
Cohesion: 0.19
Nodes (11): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+3 more)

### Community 16 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.16
Nodes (7): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), DrawerItem(), MapDrawerContent(), MapZMark()

### Community 17 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.06
Nodes (7): CarAlert, CarAlertPicker, CarHostAlerts, NavForegroundService, NotifContent, CarAlertPickerTest, NavForegroundService

### Community 18 - "MapZ/app/Features.kt"
Cohesion: 0.06
Nodes (28): rideCurveCount(), RideShare, climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, LaneAssist (+20 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.05
Nodes (11): SpeechQueue, Item, Offer, DROPPED, INTERRUPT, QUEUED, VoiceGuide, UtteranceProgressListener (+3 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - ".init"
Cohesion: 0.16
Nodes (3): MapZApp, AppSettings, SpeechOut

### Community 22 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.09
Nodes (13): CurveLayout, CockpitStartButton(), AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine() (+5 more)

### Community 26 - "AppStorage"
Cohesion: 0.09
Nodes (9): PlaceSearch, routeKey(), ActiveNav, AppStorage, Place, SavedRoute, Waypoint, CombinedSearch (+1 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.08
Nodes (9): SearchCallback, await(), Callback, Net, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest (+1 more)

### Community 36 - ".build"
Cohesion: 0.12
Nodes (16): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen (+8 more)

### Community 38 - "Instruction"
Cohesion: 0.30
Nodes (4): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), BeaconTextTest

### Community 39 - "CockpitManeuverIcons"
Cohesion: 0.19
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 45 - "MapZ/app/GmNav.kt"
Cohesion: 0.12
Nodes (9): ClassicColors, SpeedGauge(), Stat(), TripSummaryCard(), ClassicColors, SpeedGauge(), NavFitText(), numberWithUnit() (+1 more)

### Community 47 - "min"
Cohesion: 0.22
Nodes (3): Cache, CurvePoint, CurveProfile

### Community 48 - "SearchScreen"
Cohesion: 0.08
Nodes (30): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), itemsUnique(), placeKey(), PlaceRow(), ProfilePill() (+22 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.13
Nodes (13): CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground(), CarStationPrompt, CarTopCard (+5 more)

### Community 80 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.12
Nodes (4): navTilt(), FollowFrame, FrameGate, SmoothFollower

### Community 82 - "Box"
Cohesion: 0.07
Nodes (39): ClassicManeuverCard(), ClassicNavigationOverlay(), CockpitSpeedGauge(), turnSide(), CurveSeries, CurveStrip(), normalizeShape(), RecSpeedBadge() (+31 more)

### Community 84 - "CameraLogicTest"
Cohesion: 0.11
Nodes (4): FollowerMath, Along, ZoomFilter, CameraLogicTest

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.16
Nodes (7): PlaceCandidate, RoadCandidate, RoadPicker, readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel(), FreeDriveInfoTest

### Community 88 - "MapScreen"
Cohesion: 0.12
Nodes (11): basePoiKind(), curvinessDots(), FuelStrip(), MapScreen(), motionEnter(), motionExit(), motionResize(), rememberInBackground() (+3 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.14
Nodes (4): CarManeuverMap, FrameMotionGate, TripUpdateGate, CarLogicTest

### Community 92 - "CarLogic.kt"
Cohesion: 0.20
Nodes (8): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarNight, CarStatusPicker

### Community 94 - "motonav/app/Extras.kt"
Cohesion: 0.09
Nodes (20): CurveSeries, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText() (+12 more)

### Community 95 - "motonav/app/Features.kt"
Cohesion: 0.05
Nodes (29): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+21 more)

### Community 98 - "Test"
Cohesion: 0.10
Nodes (10): EtaTracker, InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom() (+2 more)

### Community 99 - ".remember"
Cohesion: 0.09
Nodes (33): CockpitCardRow(), CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), AltRouteCard(), BackButton() (+25 more)

### Community 101 - "MapZ/app/Extras.kt"
Cohesion: 0.07
Nodes (18): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, Cache, Result (+10 more)

### Community 102 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): GeoTarget, GeoUri, PendingGeo, MainActivity, GeoUriTest, MainActivity

### Community 109 - ".onCreate"
Cohesion: 0.20
Nodes (3): FileSourceCallback, SplashIntro(), FileSourceCallback

### Community 196 - "PoiPanel"
Cohesion: 0.15
Nodes (26): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+18 more)

### Community 197 - "GeoPoint"
Cohesion: 0.13
Nodes (4): GeoPoint, AvoidOptions, RouteApi, RouteBubbles

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.12
Nodes (29): NavFitText(), numberWithUnit(), ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveStrip(), RecSpeedBadge() (+21 more)

### Community 201 - "State"
Cohesion: 0.25
Nodes (3): TrafficIncident, State, TripSummary

### Community 207 - "drawLaneArrow"
Cohesion: 0.52
Nodes (4): drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 209 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.07
Nodes (14): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, CockpitShape, cockpitTypography(), MotoTheme() (+6 more)

### Community 211 - ".select"
Cohesion: 0.19
Nodes (7): RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, Osm, RoadHazardsTest

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 218 - ".build"
Cohesion: 0.15
Nodes (11): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, SearchCallback (+3 more)

### Community 219 - "MapScreen"
Cohesion: 0.11
Nodes (33): CategoryChips(), MapScreen(), BottomPanel(), BrowseTop(), ChipButton(), DirectionsSheet(), DirectionsTop(), DrawRouteBar() (+25 more)

### Community 221 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 222 - "MapScreen"
Cohesion: 0.16
Nodes (16): rideCurveCount(), rideCurviness(), RideShare, simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar() (+8 more)

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "CarHazardPill"
Cohesion: 0.22
Nodes (6): CarHazardPill, BadgeKind, CAMERA, DOT, WARNING, BadgeView

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.21
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 252 - "MapZ/app/NavigationEngine.kt"
Cohesion: 0.13
Nodes (13): curvySegments(), AnnouncementPlanner, Curve, formatDistanceShort(), Instruction, NavProgress, OffRouteDecision, NONE (+5 more)

### Community 262 - "NavSession"
Cohesion: 0.14
Nodes (3): NavSession, Prepared, Remapped

### Community 265 - "MapZ/app/Cockpit.kt"
Cohesion: 0.09
Nodes (5): curvyColor(), FuelTile, curvyColor(), curvySegments(), CockpitMarker

### Community 266 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 269 - "MapZ/app/MapMath.kt"
Cohesion: 0.09
Nodes (7): MapHelpers, routeWidth(), ZoomHysteresis, RequestStartupPermissions(), MapHelpers, routeWidth(), ZoomHysteresis

### Community 272 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 273 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 279 - "PressScaleNode"
Cohesion: 0.09
Nodes (11): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), cockpitTripLine(), CockpitTurnRing() (+3 more)

### Community 292 - ".onLoaded"
Cohesion: 0.26
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 298 - "NavigationEngine"
Cohesion: 0.21
Nodes (6): rideCurviness(), Geo, GeoPoint, Match, NavigationEngine, routeOverlapShare()

### Community 305 - "Key"
Cohesion: 0.24
Nodes (4): RouteCalcCache, Key, Key, RouteCalcCache

### Community 473 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 484 - "CameraLogic.kt"
Cohesion: 0.24
Nodes (4): CameraReturn, PhoneZoom, Roundabout, roadClassZoom()

### Community 489 - "LaneView"
Cohesion: 0.21
Nodes (3): CarLaneRow, LaneView, EdgeGlowView

## Knowledge Gaps
- **93 isolated node(s):** `OFF`, `NORTH_UP`, `HEADING`, `CAMERA`, `WARNING` (+88 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 687 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **399 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `Compose Map Screen`, `SmoothFollower.kt`, `MapZ/app/CarMapRenderer.kt`, `MapZ/app/Cockpit.kt`, `MapZ/app/MapMath.kt`, `MapZ/app/MapDrawer.kt`, `motonav/app/OfflineMaps.kt`, `BeaconPlacement`, `MapZ/app/Features.kt`, `AppStorage`, `userErrorText`, `.build`, `Instruction`, `SunTimesTest`, `GeoPoint`, `MapZ/app/GmNav.kt`, `.duplicatesOf`, `SearchScreen`, `PoiPanel`, `GeoPoint`, `MapZ/app/NavSession.kt`, `.build`, `MapZ/app/SmoothFollower.kt`, `Box`, `NetworkCallback`, `CameraLogicTest`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `MapScreen`, `FollowMode`, `Test`, `.remember`, `CameraLogic.kt`, `MapZ/app/Extras.kt`, `MapZ/app/MainActivity.kt`, `.handleLocation`, `.collection`, `.onCreate`, `.updateUnsafe`?**
  _High betweenness centrality (0.157) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `NavSession` (e.g. with `EtaTracker` and `OffRouteDetector`) actually correct?**
  _`NavSession` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OFF`, `NORTH_UP`, `HEADING` to the rest of the system?**
  _93 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `motonav/app/NavigationEngine.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1286549707602339 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `NavSession` to `NavSessionInstrumentedTest`, `MapZ/app/NavForegroundService.kt`, `MapZ/app/Features.kt`, `VoiceGuide`, `.init`, `AppStorage`, `AnnouncementPlanner`, `OfflineMapsController`, `MapZ/app/GmNav.kt`, `.updateGps`, `MapZ/app/NavSession.kt`, `State`, `CarHud.kt`, `FreeDriveInfo.kt`, `CarLogicTest`, `.update`, `Test`, `.handleLocation`, `CarCurveCard`, `LaneView`, `CarHazardPill`, `SpeedFilter`, `.setOnline`, `CarNavSync.kt`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Are the 75 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `basePoiKind()`) actually correct?**
  _`MapScreen()` has 75 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.055178652193577565 - nodes in this community are weakly interconnected._