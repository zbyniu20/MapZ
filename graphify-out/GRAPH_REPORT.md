# Graph Report - MapZ  (2026-11-25)

## Corpus Check
- 83 files · ~109,773 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)
- WARNING: 41 of 140 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1816 nodes · 5042 edges · 234 communities (43 shown, 191 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 460 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `cf6afb23`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- CarRoutePreviewScreen
- CameraGeometryTest
- RouteResult
- Review Focus
- SmoothFollower.kt
- Screens.kt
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
- CameraSearch
- PoiPanel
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
- Composable
- NavTuning.kt
- .get
- RouteResult
- path
- DirectionsSheet
- RouteGradient
- Screen
- DefaultLifecycleObserver
- MotoCarSession
- MapLayers.kt
- .onCreate
- RouteBubbles.kt
- Instruction
- OfflineRegionObserver
- CarHazardPill
- MainActivity.kt
- ExampleUnitTest.kt
- NavForegroundService
- cockpitPanelShape
- Cockpit.kt
- Key
- .onLoaded
- DrawerItem
- UtteranceProgressListener
- LaneArrowShape
- ListOfflineRegionsCallback
- variableFamily
- .build
- SearchCallback
- CockpitManeuverIcon
- OfflineRegionDeleteCallback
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
- `CarTopCard` --calls--> `LimitSignView`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarHud.kt → app/src/main/java/com/MapZ/app/CarHudExtras.kt
- `CarMapRenderer` --calls--> `FrameGate`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarMapRenderer.kt → app/src/main/java/com/MapZ/app/SmoothFollower.kt
- `CarMapRenderer` --calls--> `SmoothFollower`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarMapRenderer.kt → app/src/main/java/com/MapZ/app/SmoothFollower.kt
- `ClassicNavigationOverlay()` --calls--> `CurveStrip()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → app/src/main/java/com/MapZ/app/CurveStrip.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (234 total, 191 thin omitted)

### Community 0 - "Place"
Cohesion: 0.07
Nodes (32): OfflineMapsScreen(), OfflineOption(), PlaceSearch, CardRow(), EmptyInfo(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+24 more)

### Community 1 - "CarRoutePreviewScreen"
Cohesion: 0.24
Nodes (6): CarFuelScreen, CarLoopScreen, CarRoutePreviewScreen, distanceText(), listLimit(), profileLabel()

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "RouteResult"
Cohesion: 0.17
Nodes (3): SpeedInterval, AvoidOptions, RouteApi

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.14
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 8 - "MapStyleTweaks.kt"
Cohesion: 0.27
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 10 - "GeoPoint"
Cohesion: 0.08
Nodes (7): Cache, CurveProfile, Curve, Match, NavigationEngine, Sign, NavigationEngineTest

### Community 13 - "MotoTheme.kt"
Cohesion: 0.13
Nodes (7): amberScheme(), Cockpit, CockpitMode, CockpitPalette, cockpitTypography(), MotoTheme(), ThemeState

### Community 16 - "GeoPoint"
Cohesion: 0.19
Nodes (5): rideCurviness(), CurveSeries, simplifyShape(), Geo, GeoPoint

### Community 17 - "Extras.kt"
Cohesion: 0.08
Nodes (9): curveSummaryShort(), fuelErrorText(), geometryOnRoute(), samplePointsAlong(), TrafficIncident, WeatherPoint, WeatherService, Item (+1 more)

### Community 18 - "GmNavigationOverlay"
Cohesion: 0.16
Nodes (24): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay() (+16 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "CameraSearch"
Cohesion: 0.13
Nodes (10): CameraTile, Box, Cache, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch (+2 more)

### Community 22 - "PoiPanel"
Cohesion: 0.14
Nodes (23): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+15 more)

### Community 25 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.26
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Net.kt"
Cohesion: 0.17
Nodes (3): await(), Callback, Net

### Community 36 - "SafeScreen"
Cohesion: 0.27
Nodes (8): CarAddStationScreen, CarDestinationScreen, CarFavoritesScreen, CarRecentRoutesScreen, CarSearchScreen, NavCarScreen, plural(), SafeScreen

### Community 37 - "NavSession.kt"
Cohesion: 0.12
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 38 - "CurveStrip.kt"
Cohesion: 0.11
Nodes (5): ClassicColors, CurveLayout, normalizeShape(), ShapeNorm, SpeedGauge()

### Community 39 - "NavSessionInstrumentedTest"
Cohesion: 0.06
Nodes (4): ExampleInstrumentedTest, NavSessionInstrumentedTest, AppIcon, NdwHazardsTest

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "Features.kt"
Cohesion: 0.06
Nodes (29): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, Lane, LaneAssist (+21 more)

### Community 47 - "CarHudExtras.kt"
Cohesion: 0.19
Nodes (3): CarLaneRow, LaneView, LimitSignView

### Community 48 - "Modifier"
Cohesion: 0.15
Nodes (10): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+2 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "CarHud.kt"
Cohesion: 0.12
Nodes (9): CarCurveCard, CarPalette, carPanelBackground(), CarTopCard, CarTripPanel, ChamferDrawable, ShapeView, SpeedGaugeView (+1 more)

### Community 57 - "MapScreen"
Cohesion: 0.14
Nodes (7): DirectionsTop(), Gpx, MapScreen(), KeepScreenOn(), rememberHourNow(), RequestStartupPermissions(), Waypoint

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "Composable"
Cohesion: 0.20
Nodes (18): AltRouteCard(), BackButton(), dateText(), drawLaneArrow(), ElevationChart(), FeatureAccentButton(), FeatureTextButton(), FeatureTopBar() (+10 more)

### Community 83 - "RouteResult"
Cohesion: 0.34
Nodes (5): FuelSearch, FuelStation, RouteResult, AltOffer, State

### Community 88 - "DirectionsSheet"
Cohesion: 0.16
Nodes (13): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), BottomPanel(), BrowseTop(), CockpitOutlineButton(), DrawRouteBar() (+5 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 95 - "MapLayers.kt"
Cohesion: 0.18
Nodes (3): curvyColor(), CockpitMarker, MapLayers

### Community 98 - "Instruction"
Cohesion: 0.07
Nodes (14): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), InstructionParts, parseInstruction(), rampKind(), splitInstruction(), ManeuverIcons (+6 more)

### Community 101 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 196 - "cockpitPanelShape"
Cohesion: 0.19
Nodes (6): CurveStrip(), RecSpeedBadge(), FuelStrip(), ChamferShape, cockpitPanelShape(), CockpitShape

### Community 197 - "Cockpit.kt"
Cohesion: 0.29
Nodes (3): curvySegments(), rideCurveCount(), RideShare

### Community 201 - ".onLoaded"
Cohesion: 0.31
Nodes (3): Group, Info, OfflineArea

### Community 205 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 208 - "LaneArrowShape"
Cohesion: 0.80
Nodes (3): Head, LaneArrowShape, Shape

## Knowledge Gaps
- **47 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 435 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **191 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `Place`, `CarRoutePreviewScreen`, `Compose Map Screen`, `RouteResult`, `SmoothFollower.kt`, `Screens.kt`, `MapStyleTweaks.kt`, `NavSession`, `GeoPoint`, `Extras.kt`, `GmNavigationOverlay`, `CameraSearch`, `PoiPanel`, `CameraPlacementTest`, `NavSession.kt`, `NavSessionInstrumentedTest`, `OfflineMapsController`, `Features.kt`, `cockpitPanelShape`, `Key`, `Composable`, `DrawerItem`, `path`, `.build`, `DirectionsSheet`, `RouteGradient`, `MapLayers.kt`, `.onCreate`, `RouteBubbles.kt`, `Instruction`, `NetworkCallback`?**
  _High betweenness centrality (0.201) - this node is a cross-community bridge._
- **Are the 61 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 61 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.06523655598001764 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `NavSession` to `Place`, `GeoPoint`, `GeoPoint`, `GmNavigationOverlay`, `VoiceGuide`, `AnnouncementPlanner`, `CarMapRenderer`, `SafeScreen`, `NavSession.kt`, `NavSessionInstrumentedTest`, `OfflineMapsController`, `CarHudExtras.kt`, `CarHud.kt`, `MapScreen`, `RouteResult`, `.onStart`, `.build`, `Style`, `DefaultLifecycleObserver`, `Instruction`, `CarHazardPill`, `NavForegroundService`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **Are the 12 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 12 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.04090909090909091 - nodes in this community are weakly interconnected._