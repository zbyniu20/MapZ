# Graph Report - MapZ  (2026-11-26)

## Corpus Check
- 85 files · ~110,979 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)
- WARNING: 41 of 142 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1829 nodes · 5071 edges · 238 communities (41 shown, 197 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 469 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `75cbcb9e`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- CarRoutePreviewScreen
- CameraGeometryTest
- Compose Map Screen
- RouteResult
- Review Focus
- SmoothFollower.kt
- MapStyleTweaks.kt
- NavSession
- GeoPoint
- Android Auto App
- MotoTheme.kt
- PoiCategory
- AnnouncementPlanner
- Cockpit.kt
- GmNavigationOverlay
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- FuelTile.kt
- Composable
- CameraPlacementTest
- ChamferDrawable
- CarMapRenderer
- CockpitManeuverIcons
- GmNav (default nav skin)
- Net.kt
- .build
- MapMath.kt
- CurveStrip.kt
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- CockpitFx.kt
- OfflineMapsController
- Features.kt
- Canvas
- Modifier
- Build & Test Guidance
- CarHud.kt
- MapScreen
- steps
- ManeuverIcons
- NavTuning.kt
- .build
- .item
- PoiPanel
- RouteGradient
- Screen
- FuelStrip
- MotoCarSession
- MapLayers.kt
- .onCreate
- Test
- DirectionsSheet
- SpeedCamera
- CarHazardPill
- MainActivity.kt
- ExampleUnitTest.kt
- NavForegroundService.kt
- DefaultLifecycleObserver
- RouteBubbles.kt
- DrawerItem
- LaneArrowShape
- .build
- SearchCallback
- NetworkCallback
- ClassicNavigationOverlay
- laneHint
- AppIcon
- ExampleInstrumentedTest.kt
- CurveStrip

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 118 edges
2. `GeoPoint` - 87 edges
3. `NavSession` - 86 edges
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
- `NavSession` --calls--> `EtaTracker`  [INFERRED]
  app/src/main/java/com/MapZ/app/NavSession.kt → app/src/main/java/com/MapZ/app/EtaTracker.kt
- `NavSession` --calls--> `AnnouncementPlanner`  [INFERRED]
  app/src/main/java/com/MapZ/app/NavSession.kt → app/src/main/java/com/MapZ/app/NavigationEngine.kt
- `MapScreen()` --calls--> `AppStorage`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Storage.kt
- `CarRoutePreviewScreen` --calls--> `AppStorage`  [INFERRED]
  app/src/main/java/com/MapZ/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/Storage.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (238 total, 197 thin omitted)

### Community 0 - "Place"
Cohesion: 0.07
Nodes (32): OfflineMapsScreen(), OfflineOption(), PlaceSearch, CardRow(), EmptyInfo(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+24 more)

### Community 1 - "CarRoutePreviewScreen"
Cohesion: 0.21
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, durationDistanceText(), listLimit(), plural() (+2 more)

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "RouteResult"
Cohesion: 0.05
Nodes (16): Box, Cache, CameraSearch, curveSummaryShort(), fuelErrorText(), FuelSearch, FuelStation, geometryOnRoute() (+8 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.15
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 8 - "MapStyleTweaks.kt"
Cohesion: 0.16
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 9 - "NavSession"
Cohesion: 0.06
Nodes (12): NavSessionInstrumentedTest, rideCurviness(), samplePointsAlong(), TrafficIncident, Geo, GeoPoint, AltOffer, NavSession (+4 more)

### Community 10 - "GeoPoint"
Cohesion: 0.10
Nodes (6): Cache, CurveProfile, Match, NavigationEngine, Sign, NavigationEngineTest

### Community 13 - "MotoTheme.kt"
Cohesion: 0.09
Nodes (12): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), cockpitRoundShape(), CockpitShape (+4 more)

### Community 14 - "PoiCategory"
Cohesion: 0.16
Nodes (13): CockpitStartButton(), CategoryChips(), SaveRouteDialog(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar() (+5 more)

### Community 17 - "Cockpit.kt"
Cohesion: 0.29
Nodes (3): curvySegments(), rideCurveCount(), RideShare

### Community 18 - "GmNavigationOverlay"
Cohesion: 0.16
Nodes (18): turnSide(), AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton() (+10 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 22 - "Composable"
Cohesion: 0.24
Nodes (17): CockpitCardRow(), simplifyShape(), AltRouteCard(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton() (+9 more)

### Community 25 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.18
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Net.kt"
Cohesion: 0.17
Nodes (3): await(), Callback, Net

### Community 36 - ".build"
Cohesion: 0.29
Nodes (3): CarAddStationScreen, CarIcons, NavCarScreen

### Community 37 - "MapMath.kt"
Cohesion: 0.23
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 38 - "CurveStrip.kt"
Cohesion: 0.11
Nodes (4): ClassicColors, CurveLayout, normalizeShape(), ShapeNorm

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 44 - "Features.kt"
Cohesion: 0.06
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 48 - "Modifier"
Cohesion: 0.19
Nodes (9): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+1 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "CarHud.kt"
Cohesion: 0.16
Nodes (10): CarCurveCard, CarPalette, carPanelBackground(), CarTopCard, CarTripPanel, ShapeView, SpeedGaugeView, TurnRingView (+2 more)

### Community 57 - "MapScreen"
Cohesion: 0.16
Nodes (6): Gpx, MapScreen(), KeepScreenOn(), rememberHourNow(), RequestStartupPermissions(), rememberInBackground()

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 88 - "PoiPanel"
Cohesion: 0.18
Nodes (18): CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider() (+10 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 95 - "MapLayers.kt"
Cohesion: 0.18
Nodes (3): curvyColor(), CockpitMarker, MapLayers

### Community 98 - "Test"
Cohesion: 0.08
Nodes (14): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), EtaTracker, InstructionParts, parseInstruction(), rampKind(), splitInstruction() (+6 more)

### Community 99 - "DirectionsSheet"
Cohesion: 0.18
Nodes (8): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), WeatherPoint, WeatherService, profileLabel()

### Community 100 - "SpeedCamera"
Cohesion: 0.24
Nodes (6): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera

### Community 101 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 205 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 208 - "LaneArrowShape"
Cohesion: 0.52
Nodes (4): drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 245 - "ClassicNavigationOverlay"
Cohesion: 0.24
Nodes (10): ClassicManeuverCard(), ClassicNavigationOverlay(), CurvePoint, Lane, LaneRow(), Curve, formatDistanceShort(), Instruction (+2 more)

### Community 254 - "CurveStrip"
Cohesion: 0.29
Nodes (3): CurveSeries, CurveStrip(), RecSpeedBadge()

## Knowledge Gaps
- **47 isolated node(s):** `FIXED`, `SECTION_END`, `SECTION_START`, `CAMERA`, `DOT` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 448 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **197 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `Place`, `Compose Map Screen`, `RouteResult`, `SmoothFollower.kt`, `MapStyleTweaks.kt`, `NavSession`, `PoiCategory`, `GmNavigationOverlay`, `FuelTile.kt`, `Composable`, `CameraPlacementTest`, `CarMapRenderer`, `MapMath.kt`, `MapLayers.kt`, `OfflineMapsController`, `Features.kt`, `ManeuverIcons`, `RouteBubbles.kt`, `DrawerItem`, `.build`, `PoiPanel`, `RouteGradient`, `FuelStrip`, `MapLayers.kt`, `.onCreate`, `Test`, `DirectionsSheet`, `SpeedCamera`, `NetworkCallback`, `ClassicNavigationOverlay`?**
  _High betweenness centrality (0.194) - this node is a cross-community bridge._
- **Are the 61 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 61 INFERRED edges - model-reasoned connections that need verification._
- **What connects `FIXED`, `SECTION_END`, `SECTION_START` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.07092907092907093 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `NavSession` to `Place`, `CameraGeometryTest`, `RouteResult`, `SmoothFollower.kt`, `GeoPoint`, `Composable`, `CarMapRenderer`, `MapMath.kt`, `CurveStrip.kt`, `Features.kt`, `CarHud.kt`, `MapScreen`, `RouteBubbles.kt`, `.item`, `.build`, `PoiPanel`, `SpeedCamera`, `ClassicNavigationOverlay`, `CurveStrip`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Are the 12 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 12 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.035379369138959935 - nodes in this community are weakly interconnected._