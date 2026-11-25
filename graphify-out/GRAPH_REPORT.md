# Graph Report - MapZ  (2026-11-25)

## Corpus Check
- 83 files · ~109,873 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)
- WARNING: 41 of 140 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1816 nodes · 5042 edges · 235 communities (40 shown, 195 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 460 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8deeccb5`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- CarRoutePreviewScreen
- CameraGeometryTest
- RouteResult
- Review Focus
- SmoothFollower.kt
- MapStyleTweaks.kt
- NavSession
- GeoPoint
- Android Auto App
- MotoTheme.kt
- CockpitFx.kt
- GeoPoint
- Extras.kt
- GmNavigationOverlay
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- Cockpit.kt
- .remember
- CameraPlacementTest
- AnnouncementPlanner
- CarMapRenderer
- CockpitManeuverIcons
- GmNav (default nav skin)
- Net.kt
- SafeScreen
- NavSession.kt
- CurveStrip.kt
- NavSessionInstrumentedTest
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- OfflineMapsController
- Features.kt
- CarHudExtras.kt
- Modifier
- Build & Test Guidance
- CarHud.kt
- MapScreen
- steps
- ManeuverIcons
- NavTuning.kt
- .get
- RouteResult
- Instruction
- RouteGradient
- Screen
- DefaultLifecycleObserver
- MotoCarSession
- MapLayers.kt
- .onCreate
- MapScreenEffects.kt
- MapMathTest
- AppIcons.kt
- CarHazardPill
- MainActivity.kt
- ExampleUnitTest.kt
- NavForegroundService
- CurveStrip
- Lane
- Key
- NavText.kt
- DrawerItem
- .item
- LaneArrowShape
- carPanelBackground
- NavigationEngine.kt
- .build
- SearchCallback
- TomTomSearch.kt
- SpeedGauge
- NetworkCallback

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 118 edges
2. `GeoPoint` - 87 edges
3. `NavSession` - 85 edges
4. `RouteResult` - 65 edges
5. `CarMapRenderer` - 63 edges
6. `NavigationEngine` - 55 edges
7. `Place` - 45 edges
8. `AppStorage` - 41 edges
9. `NavigationEngineTest` - 34 edges
10. `RouteApi` - 29 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt
- `MapScreen()` --calls--> `AppStorage`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Storage.kt
- `CarRoutePreviewScreen` --calls--> `AppStorage`  [INFERRED]
  app/src/main/java/com/MapZ/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/Storage.kt
- `MapScreen()` --calls--> `Place`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Storage.kt
- `MapScreen()` --calls--> `SavedRoute`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Storage.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (235 total, 195 thin omitted)

### Community 0 - "Place"
Cohesion: 0.07
Nodes (32): RecentTiles(), OfflineMapsScreen(), OfflineOption(), PlaceSearch, CardRow(), EmptyInfo(), PlaceRow(), ProfilePill() (+24 more)

### Community 1 - "CarRoutePreviewScreen"
Cohesion: 0.24
Nodes (6): CarFuelScreen, CarLoopScreen, CarRoutePreviewScreen, distanceText(), listLimit(), profileLabel()

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "RouteResult"
Cohesion: 0.15
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.14
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 8 - "MapStyleTweaks.kt"
Cohesion: 0.15
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 9 - "NavSession"
Cohesion: 0.13
Nodes (4): RequestStartupPermissions(), AltOffer, NavSession, AppSettings

### Community 10 - "GeoPoint"
Cohesion: 0.10
Nodes (6): Cache, CurveProfile, Curve, Match, NavigationEngine, NavigationEngineTest

### Community 13 - "MotoTheme.kt"
Cohesion: 0.09
Nodes (12): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), cockpitRoundShape(), CockpitShape (+4 more)

### Community 16 - "GeoPoint"
Cohesion: 0.13
Nodes (10): rideCurviness(), CurveSeries, samplePointsAlong(), TrafficIncident, simplifyShape(), Geo, GeoPoint, State (+2 more)

### Community 17 - "Extras.kt"
Cohesion: 0.11
Nodes (5): curveSummaryShort(), fuelErrorText(), geometryOnRoute(), WeatherPoint, WeatherService

### Community 18 - "GmNavigationOverlay"
Cohesion: 0.21
Nodes (21): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay() (+13 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "Cockpit.kt"
Cohesion: 0.07
Nodes (11): CameraTile, curvySegments(), rideCurveCount(), RideShare, CameraKind, FIXED, SECTION_END, SECTION_START (+3 more)

### Community 22 - ".remember"
Cohesion: 0.05
Nodes (58): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+50 more)

### Community 25 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.20
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Net.kt"
Cohesion: 0.17
Nodes (3): await(), Callback, Net

### Community 36 - "SafeScreen"
Cohesion: 0.27
Nodes (8): CarAddStationScreen, CarDestinationScreen, CarFavoritesScreen, CarRecentRoutesScreen, CarSearchScreen, NavCarScreen, plural(), SafeScreen

### Community 38 - "CurveStrip.kt"
Cohesion: 0.13
Nodes (4): ClassicColors, CurveLayout, normalizeShape(), ShapeNorm

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 44 - "Features.kt"
Cohesion: 0.08
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), LaneAssist, overpass(), overpassFast() (+16 more)

### Community 47 - "CarHudExtras.kt"
Cohesion: 0.23
Nodes (3): CarLaneRow, LaneView, LimitSignView

### Community 48 - "Modifier"
Cohesion: 0.19
Nodes (9): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+1 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "CarHud.kt"
Cohesion: 0.14
Nodes (7): CarCurveCard, CarPalette, CarTopCard, CarTripPanel, ShapeView, SpeedGaugeView, TurnRingView

### Community 57 - "MapScreen"
Cohesion: 0.18
Nodes (5): DirectionsTop(), ElevationService, Gpx, MapScreen(), Waypoint

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 88 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 95 - "MapLayers.kt"
Cohesion: 0.14
Nodes (4): curvyColor(), CockpitMarker, MapLayers, routeWidth()

### Community 97 - "MapScreenEffects.kt"
Cohesion: 0.20
Nodes (3): KeepScreenOn(), rememberHourNow(), variantLineColor()

### Community 98 - "MapMathTest"
Cohesion: 0.15
Nodes (8): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), MapMathTest

### Community 101 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 197 - "Lane"
Cohesion: 0.36
Nodes (4): Lane, laneHint(), laneJunctionZoom(), LaneHintTest

### Community 205 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 208 - "LaneArrowShape"
Cohesion: 0.39
Nodes (5): drawLaneArrow(), LaneRow(), Head, LaneArrowShape, Shape

## Knowledge Gaps
- **47 isolated node(s):** `ADD_STOP`, `DESTINATION`, `HOME`, `SET_POINT`, `WORK` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 437 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **195 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `Place`, `CarRoutePreviewScreen`, `Compose Map Screen`, `RouteResult`, `SmoothFollower.kt`, `MapStyleTweaks.kt`, `NavSession`, `GeoPoint`, `Extras.kt`, `GmNavigationOverlay`, `Cockpit.kt`, `.remember`, `CameraPlacementTest`, `NavSession.kt`, `NavSessionInstrumentedTest`, `OfflineMapsController`, `Features.kt`, `Lane`, `Key`, `ManeuverIcons`, `DrawerItem`, `ManeuverCarpet.kt`, `RouteResult`, `.build`, `Style`, `Instruction`, `RouteGradient`, `MapLayers.kt`, `.onCreate`, `MapScreenEffects.kt`, `MapMathTest`, `NetworkCallback`?**
  _High betweenness centrality (0.162) - this node is a cross-community bridge._
- **Are the 61 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 61 INFERRED edges - model-reasoned connections that need verification._
- **What connects `ADD_STOP`, `DESTINATION`, `HOME` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.07074504442925496 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `Place`, `CameraGeometryTest`, `RouteResult`, `SmoothFollower.kt`, `NavSession`, `GeoPoint`, `Extras.kt`, `Cockpit.kt`, `.remember`, `CarMapRenderer`, `NavSession.kt`, `CurveStrip.kt`, `NavSessionInstrumentedTest`, `Features.kt`, `CarHud.kt`, `MapScreen`, `.item`, `RouteResult`, `NavigationEngine.kt`, `.build`, `.movementBearing`, `TomTomSearch.kt`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Are the 12 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 12 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.041666666666666664 - nodes in this community are weakly interconnected._