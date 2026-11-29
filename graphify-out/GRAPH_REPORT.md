# Graph Report - MapZ  (2026-11-29)

## Corpus Check
- 92 files · ~117,033 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)
- WARNING: 41 of 149 files seen (28%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1917 nodes · 5320 edges · 240 communities (48 shown, 192 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 497 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `78f88e0a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- CockpitFx.kt
- CameraGeometryTest
- RouteResult
- Review Focus
- SmoothFollower.kt
- Screens.kt
- NavSession
- NavigationEngine
- Android Auto App
- MotoTheme.kt
- Lane
- GmNavigationOverlay
- AnnouncementPlanner
- CockpitManeuverIcons
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- SearchScreen
- Modifier
- CameraPlacementTest
- Extras.kt
- CarMapRenderer
- Cockpit.kt
- GmNav (default nav skin)
- userErrorText
- .build
- CurveStrip.kt
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- OfflineMapsController
- Features.kt
- EtaTracker
- NavText.kt
- Build & Test Guidance
- CarPalette
- NavSessionInstrumentedTest
- steps
- CarPalette
- .finishedNearDestination
- .item
- GeoPoint
- DrawerItem
- Dp
- .search
- Composable
- RouteGradient
- Screen
- CockpitEmptyState
- MapLayers.kt
- ChamferDrawable
- Test
- Composable
- CameraSearch
- CarHazardPill
- MainActivity.kt
- ExampleUnitTest.kt
- NavForegroundService.kt
- PoiPanel
- MapStyleTweaks
- BeaconPlacement
- Waypoint
- NetworkCallback
- drawLaneArrow
- .build
- Instruction
- CarSearchScreen
- CurveStrip
- SearchPurpose
- MapScreen
- LaneView

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 123 edges
2. `GeoPoint` - 92 edges
3. `NavSession` - 88 edges
4. `CarMapRenderer` - 71 edges
5. `RouteResult` - 67 edges
6. `NavigationEngine` - 55 edges
7. `Place` - 45 edges
8. `AppStorage` - 42 edges
9. `NavigationEngineTest` - 34 edges
10. `RouteApi` - 29 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt
- `CarMapRenderer` --calls--> `BeaconPlacement`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarMapRenderer.kt → app/src/main/java/com/MapZ/app/BeaconPlacement.kt
- `CarMapRenderer` --calls--> `FrameGate`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarMapRenderer.kt → app/src/main/java/com/MapZ/app/SmoothFollower.kt
- `CarMapRenderer` --calls--> `SmoothFollower`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarMapRenderer.kt → app/src/main/java/com/MapZ/app/SmoothFollower.kt
- `MapScreen()` --calls--> `BeaconPlacement`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/BeaconPlacement.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (240 total, 192 thin omitted)

### Community 0 - "Place"
Cohesion: 0.16
Nodes (4): AppSettings, AppStorage, Place, SavedRoute

### Community 1 - "CockpitFx.kt"
Cohesion: 0.08
Nodes (4): pressScale(), CurveLayout, normalizeShape(), ShapeNorm

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "RouteResult"
Cohesion: 0.11
Nodes (5): overpassOne(), RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.15
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 9 - "NavSession"
Cohesion: 0.10
Nodes (5): CurveSeries, AltOffer, NavSession, State, Waypoint

### Community 10 - "NavigationEngine"
Cohesion: 0.06
Nodes (8): AppIcon, Cache, CurveProfile, Curve, Match, NavigationEngine, Sign, NavigationEngineTest

### Community 12 - "Android Auto App"
Cohesion: 0.06
Nodes (4): carDistance(), CarIcons, MotoCarAppService, MotoCarSession

### Community 13 - "MotoTheme.kt"
Cohesion: 0.10
Nodes (11): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), cockpitRoundShape(), CockpitShape (+3 more)

### Community 16 - "GmNavigationOverlay"
Cohesion: 0.20
Nodes (23): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay() (+15 more)

### Community 18 - "CockpitManeuverIcons"
Cohesion: 0.19
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "SearchScreen"
Cohesion: 0.22
Nodes (20): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen() (+12 more)

### Community 22 - "Modifier"
Cohesion: 0.19
Nodes (9): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+1 more)

### Community 25 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 26 - "Extras.kt"
Cohesion: 0.11
Nodes (9): curveSummaryShort(), fuelErrorText(), geometryOnRoute(), samplePointsAlong(), TrafficIncident, WeatherPoint, WeatherService, Item (+1 more)

### Community 30 - "Cockpit.kt"
Cohesion: 0.07
Nodes (12): CameraTile, curvySegments(), rideCurveCount(), RideShare, CameraKind, FIXED, SECTION_END, SECTION_START (+4 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.10
Nodes (8): await(), Callback, Net, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.17
Nodes (12): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, durationDistanceText(), listLimit() (+4 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 44 - "Features.kt"
Cohesion: 0.07
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 48 - "NavText.kt"
Cohesion: 0.23
Nodes (3): cockpitTypography(), NavFitText(), numberWithUnit()

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "CarPalette"
Cohesion: 0.18
Nodes (8): CarCurveCard, CarDims, carFont(), CarIdlePanel, CarStationPrompt, CarTopCard, ShapeView, TurnRingView

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarPalette"
Cohesion: 0.33
Nodes (5): CarPalette, carPanel(), carPanelBackground(), CarTripPanel, SpeedGaugeView

### Community 82 - "GeoPoint"
Cohesion: 0.19
Nodes (6): rideCurviness(), FuelSearch, FuelStation, Geo, GeoPoint, PlaceSearch

### Community 83 - "DrawerItem"
Cohesion: 0.70
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 88 - "Composable"
Cohesion: 0.13
Nodes (23): CockpitStartButton(), CockpitDialog(), CockpitGhostButton(), DirectionsSheet(), DirectionsTop(), CategoryChips(), RecentTiles(), SaveRouteDialog() (+15 more)

### Community 90 - "Screen"
Cohesion: 0.12
Nodes (12): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+4 more)

### Community 94 - "CockpitEmptyState"
Cohesion: 0.47
Nodes (3): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows()

### Community 95 - "MapLayers.kt"
Cohesion: 0.18
Nodes (4): curvyColor(), CockpitMarker, MapLayers, routeWidth()

### Community 98 - "Test"
Cohesion: 0.16
Nodes (8): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.25
Nodes (15): AltRouteCard(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton(), FeatureTopBar(), LibraryScreen() (+7 more)

### Community 100 - "CameraSearch"
Cohesion: 0.27
Nodes (4): Box, Cache, CameraSearch, Result

### Community 101 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 102 - "MainActivity.kt"
Cohesion: 0.09
Nodes (3): MainActivity, FileSourceCallback, SplashIntro()

### Community 109 - "NavForegroundService.kt"
Cohesion: 0.05
Nodes (7): MapHelpers, ZoomHysteresis, KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions(), NavForegroundService

### Community 196 - "PoiPanel"
Cohesion: 0.19
Nodes (13): CockpitBadge(), CockpitCardRow(), CockpitDivider(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider(), CockpitSwitchRow() (+5 more)

### Community 198 - "MapStyleTweaks"
Cohesion: 0.27
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 208 - "drawLaneArrow"
Cohesion: 0.24
Nodes (8): Lane, laneHintOrAny(), drawLaneArrow(), LaneRow(), Head, LaneArrowShape, Shape, laneJunctionZoom()

### Community 214 - "Instruction"
Cohesion: 0.10
Nodes (7): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), MapFonts, ManeuverIcons, Instruction, BeaconTextTest

### Community 222 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 232 - "MapScreen"
Cohesion: 0.16
Nodes (4): Gpx, MapScreen(), Key, RouteCalcCache

### Community 238 - "LaneView"
Cohesion: 0.18
Nodes (4): CarLaneRow, EdgeGlowView, LaneView, LimitSignView

## Knowledge Gaps
- **47 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 457 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **192 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `Place`, `Compose Map Screen`, `RouteResult`, `SmoothFollower.kt`, `Screens.kt`, `CarMapRenderer.kt`, `NavSession`, `GmNavigationOverlay`, `SearchScreen`, `CameraPlacementTest`, `Extras.kt`, `CarMapRenderer`, `Cockpit.kt`, `userErrorText`, `.build`, `SunTimesTest`, `OfflineMapsController`, `Features.kt`, `NavSessionInstrumentedTest`, `PoiPanel`, `MapStyleTweaks`, `BeaconPlacement`, `Waypoint`, `NetworkCallback`, `drawLaneArrow`, `GeoPoint`, `DrawerItem`, `.build`, `Instruction`, `Composable`, `RouteGradient`, `MapLayers.kt`, `Test`, `Composable`, `MainActivity.kt`, `NavForegroundService.kt`?**
  _High betweenness centrality (0.205) - this node is a cross-community bridge._
- **Are the 64 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `BeaconPlacement`) actually correct?**
  _`MapScreen()` has 64 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `CockpitFx.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07682926829268293 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `Place`, `CockpitFx.kt`, `CameraGeometryTest`, `RouteResult`, `SmoothFollower.kt`, `NavSession`, `NavigationEngine`, `SearchScreen`, `Extras.kt`, `CarMapRenderer`, `Cockpit.kt`, `userErrorText`, `Features.kt`, `CarPalette`, `NavSessionInstrumentedTest`, `PoiPanel`, `BeaconPlacement`, `Waypoint`, `.item`, `.build`, `.search`, `Composable`, `Composable`, `MapScreen`, `NavForegroundService.kt`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Are the 12 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 12 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.043478260869565216 - nodes in this community are weakly interconnected._