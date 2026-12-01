# Graph Report - MapZ  (2026-12-01)

## Corpus Check
- 93 files · ~119,058 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)
- WARNING: 41 of 150 files seen (27%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1964 nodes · 5439 edges · 250 communities (38 shown, 212 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 505 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a4bad333`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- .remember
- CameraGeometryTest
- RouteResult
- Review Focus
- SmoothFollower.kt
- MapLayers.kt
- GeoPoint
- NavigationEngine
- Android Auto App
- MotoTheme.kt
- CockpitDialogs.kt
- GmNavigationOverlay
- NavForegroundService
- MapMath.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- RouteResult
- CockpitFx.kt
- RouteApi.kt
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- userErrorText
- .build
- GmNav.kt
- Cockpit.kt
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- OfflineMapsController
- Features.kt
- EtaTracker
- Build & Test Guidance
- MainActivity
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- .finishedNearDestination
- PressScaleNode
- FuelStation
- DrawerItem
- MapScreenEffects.kt
- Composable
- RouteGradient
- Screen
- variableFamily
- Extras.kt
- MapLayers.kt
- Test
- Composable
- OfflineMaps.kt
- drawLaneArrow
- PoiPanel
- Style
- NetworkCallback
- ManeuverIcons
- .get
- GmNav.kt
- .build
- CarSearchScreen
- Key
- .onCreate
- MotoCarSession
- LatLngBounds
- .item
- DefaultLifecycleObserver
- Gpx
- CarHudExtras.kt
- cockpitPanelShape
- OfflineRegionObserver
- ListOfflineRegionsCallback
- OfflineRegionDeleteCallback

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 127 edges
2. `NavSession` - 92 edges
3. `GeoPoint` - 92 edges
4. `CarMapRenderer` - 71 edges
5. `RouteResult` - 67 edges
6. `NavigationEngine` - 55 edges
7. `Place` - 47 edges
8. `AppStorage` - 44 edges
9. `NavigationEngineTest` - 34 edges
10. `RouteApi` - 29 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt
- `MapScreen()` --calls--> `BeaconPlacement`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/BeaconPlacement.kt
- `MapScreen()` --calls--> `beaconDistanceRounded()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/BeaconText.kt
- `MapScreen()` --calls--> `beaconDistanceText()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/BeaconText.kt
- `MapScreen()` --calls--> `curvyColor()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Cockpit.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (250 total, 212 thin omitted)

### Community 0 - "Place"
Cohesion: 0.07
Nodes (37): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), formatKm(), itemsUnique(), placeKey(), PlaceRow() (+29 more)

### Community 1 - ".remember"
Cohesion: 0.27
Nodes (4): Box, Cache, CameraSearch, Result

### Community 2 - "CameraGeometryTest"
Cohesion: 0.12
Nodes (6): CameraGeometry, Nearest, Box, CameraPlacement, CameraGeometryTest, CameraPlacementTest

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.15
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 8 - "MapLayers.kt"
Cohesion: 0.09
Nodes (4): MapLayers, MapStyleTweaks, Palette, TrafficLayer

### Community 9 - "GeoPoint"
Cohesion: 0.05
Nodes (8): NavSessionInstrumentedTest, BeaconPlacement, rideCurviness(), simplifyShape(), MapZApp, GeoPoint, AltOffer, NavSession

### Community 10 - "NavigationEngine"
Cohesion: 0.10
Nodes (8): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine, Sign, NavigationEngineTest

### Community 12 - "Android Auto App"
Cohesion: 0.06
Nodes (3): carDistance(), distanceText(), durationDistanceText()

### Community 13 - "MotoTheme.kt"
Cohesion: 0.12
Nodes (8): amberScheme(), Cockpit, CockpitMode, CockpitPalette, CockpitShape, cockpitTypography(), MotoTheme(), ThemeState

### Community 16 - "GmNavigationOverlay"
Cohesion: 0.11
Nodes (30): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, Lane, laneHintOrAny(), LaneRow() (+22 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.11
Nodes (3): SpeechOut, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "RouteResult"
Cohesion: 0.41
Nodes (3): RouteResult, SpeedInterval, AvoidOptions

### Community 22 - "CockpitFx.kt"
Cohesion: 0.09
Nodes (11): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+3 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.10
Nodes (8): await(), Callback, Net, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.22
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, listLimit(), plural() (+2 more)

### Community 38 - "GmNav.kt"
Cohesion: 0.10
Nodes (3): CurveLayout, normalizeShape(), ShapeNorm

### Community 39 - "Cockpit.kt"
Cohesion: 0.06
Nodes (13): CameraTile, CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape, CameraKind, FIXED, SECTION_END (+5 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "Features.kt"
Cohesion: 0.05
Nodes (28): curvyColor(), curvySegments(), rideCurveCount(), RideShare, climbOf(), Curviness, curvinessDots(), curvinessOf() (+20 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.10
Nodes (15): CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground(), CarStationPrompt (+7 more)

### Community 83 - "DrawerItem"
Cohesion: 0.70
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 85 - "MapScreenEffects.kt"
Cohesion: 0.19
Nodes (5): KeepScreenOn(), laneJunctionZoom(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions()

### Community 88 - "Composable"
Cohesion: 0.11
Nodes (17): DirectionsSheet(), WeatherPoint, WeatherService, CategoryChips(), MapScreen(), BottomPanel(), BrowseTop(), ChipButton() (+9 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 94 - "Extras.kt"
Cohesion: 0.14
Nodes (8): curveSummaryShort(), fuelErrorText(), geometryOnRoute(), samplePointsAlong(), TrafficIncident, TrafficService, Item, NdwHazards

### Community 98 - "Test"
Cohesion: 0.15
Nodes (8): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.16
Nodes (20): CockpitCardRow(), CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsTop(), AltRouteCard(), BackButton(), dateText() (+12 more)

### Community 109 - "drawLaneArrow"
Cohesion: 0.52
Nodes (4): drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 196 - "PoiPanel"
Cohesion: 0.16
Nodes (20): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+12 more)

### Community 205 - "ManeuverIcons"
Cohesion: 0.06
Nodes (8): AppIcon, beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), laneHint(), ManeuverIcons, BeaconTextTest, LaneHintTest

### Community 238 - "CarHudExtras.kt"
Cohesion: 0.10
Nodes (10): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, EdgeGlowView (+2 more)

### Community 246 - "cockpitPanelShape"
Cohesion: 0.21
Nodes (6): CurveStrip(), RecSpeedBadge(), FuelStrip(), ChamferShape, cockpitPanelShape(), cockpitRoundShape()

### Community 252 - "ListOfflineRegionsCallback"
Cohesion: 0.33
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

## Knowledge Gaps
- **47 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 482 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **212 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `Composable` to `Place`, `CameraGeometryTest`, `Compose Map Screen`, `RouteResult`, `SmoothFollower.kt`, `MapLayers.kt`, `GeoPoint`, `NavigationEngine`, `GmNavigationOverlay`, `MapMath.kt`, `RouteResult`, `CarMapRenderer`, `userErrorText`, `.build`, `Cockpit.kt`, `SunTimesTest`, `OfflineMapsController`, `Features.kt`, `PoiPanel`, `Style`, `NetworkCallback`, `ManeuverIcons`, `DrawerItem`, `.build`, `MapScreenEffects.kt`, `RouteGradient`, `Key`, `.onCreate`, `Extras.kt`, `MapLayers.kt`, `Test`, `Composable`, `Gpx`, `cockpitPanelShape`?**
  _High betweenness centrality (0.190) - this node is a cross-community bridge._
- **Are the 64 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `BeaconPlacement`) actually correct?**
  _`MapScreen()` has 64 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.0689551339957844 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `Place`, `CameraGeometryTest`, `RouteResult`, `SmoothFollower.kt`, `NavigationEngine`, `GmNavigationOverlay`, `MapMath.kt`, `RouteResult`, `RouteApi.kt`, `CarMapRenderer`, `userErrorText`, `GmNav.kt`, `Cockpit.kt`, `Features.kt`, `PoiPanel`, `Style`, `CarHud.kt`, `FuelStation`, `.build`, `Composable`, `Extras.kt`, `.item`, `Composable`, `Gpx`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `NavSession` (e.g. with `EtaTracker` and `AnnouncementPlanner`) actually correct?**
  _`NavSession` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Should `CameraGeometryTest` be split into smaller, more focused modules?**
  _Cohesion score 0.11711711711711711 - nodes in this community are weakly interconnected._