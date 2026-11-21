# Graph Report - MapZ  (2026-11-21)

## Corpus Check
- 83 files · ~109,183 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)
- WARNING: 41 of 140 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1814 nodes · 5033 edges · 220 communities (41 shown, 179 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 459 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f67ed7b7`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- CarRoutePreviewScreen
- MapMathTest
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
- CameraSearch
- PoiPanel
- CameraPlacementTest
- AnnouncementPlanner
- CarMapRenderer
- CockpitManeuverIcons
- GmNav (default nav skin)
- Net.kt
- CarSearchScreen
- NavSession.kt
- CurveStrip.kt
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- NavigationEngine.kt
- OfflineMapsController
- Features.kt
- Overlays.kt
- AppIcons.kt
- Modifier
- Build & Test Guidance
- CarHud.kt
- MapScreenEffects.kt
- steps
- Composable
- NavTuning.kt
- .build
- NavForegroundService.kt
- RouteResult
- Cockpit.kt
- .remember
- RouteGradient
- Screen
- DefaultLifecycleObserver
- MotoCarSession
- MapLayers.kt
- .onCreate
- NavText.kt
- Instruction
- .item
- MainActivity.kt
- ExampleUnitTest.kt
- DirectionsSheet
- laneHint
- Key
- ExampleInstrumentedTest.kt
- DrawerItem
- amberScheme
- TrafficIncident
- variableFamily
- .build
- NetworkCallback

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 118 edges
2. `GeoPoint` - 87 edges
3. `NavSession` - 85 edges
4. `RouteResult` - 65 edges
5. `CarMapRenderer` - 63 edges
6. `NavigationEngine` - 55 edges
7. `Place` - 46 edges
8. `AppStorage` - 41 edges
9. `NavigationEngineTest` - 34 edges
10. `RouteApi` - 29 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt
- `MapScreen()` --calls--> `beaconDistanceRounded()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/BeaconText.kt
- `MapScreen()` --calls--> `beaconDistanceText()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/BeaconText.kt
- `MapScreen()` --calls--> `curvyColor()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Cockpit.kt
- `MapScreen()` --calls--> `curvinessOf()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (220 total, 179 thin omitted)

### Community 0 - "Place"
Cohesion: 0.06
Nodes (39): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch, OfflineMapsScreen() (+31 more)

### Community 1 - "CarRoutePreviewScreen"
Cohesion: 0.21
Nodes (9): CarDestinationScreen, CarFavoritesScreen, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, distanceText(), listLimit(), plural() (+1 more)

### Community 2 - "MapMathTest"
Cohesion: 0.14
Nodes (8): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), MapMathTest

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

### Community 9 - "NavSession"
Cohesion: 0.08
Nodes (3): NavSessionInstrumentedTest, AltOffer, NavSession

### Community 13 - "MotoTheme.kt"
Cohesion: 0.11
Nodes (5): ChamferShape, CockpitMode, CockpitShape, cockpitTypography(), ThemeState

### Community 16 - "GeoPoint"
Cohesion: 0.13
Nodes (5): rideCurviness(), Curve, Geo, GeoPoint, Match

### Community 17 - "Extras.kt"
Cohesion: 0.09
Nodes (5): curveSummaryShort(), fuelErrorText(), geometryOnRoute(), PlaceSearch, TomTomSearch

### Community 18 - "GmNavigationOverlay"
Cohesion: 0.14
Nodes (29): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+21 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "CameraSearch"
Cohesion: 0.13
Nodes (7): CameraGeometry, Nearest, Box, Cache, CameraSearch, Result, CameraGeometryTest

### Community 22 - "PoiPanel"
Cohesion: 0.15
Nodes (20): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+12 more)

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

### Community 37 - "NavSession.kt"
Cohesion: 0.12
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 38 - "CurveStrip.kt"
Cohesion: 0.14
Nodes (5): ClassicColors, CurveLayout, normalizeShape(), ShapeNorm, SpeedGauge()

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 41 - "NavigationEngine.kt"
Cohesion: 0.14
Nodes (3): Cache, CurveProfile, Sign

### Community 43 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 44 - "Features.kt"
Cohesion: 0.08
Nodes (17): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), LaneAssist, overpass(), overpassFast() (+9 more)

### Community 48 - "Modifier"
Cohesion: 0.19
Nodes (9): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+1 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "CarHud.kt"
Cohesion: 0.05
Nodes (22): CarCurveCard, CarPalette, carPanelBackground(), CarTopCard, CarTripPanel, ChamferDrawable, ShapeView, SpeedGaugeView (+14 more)

### Community 57 - "MapScreenEffects.kt"
Cohesion: 0.19
Nodes (4): KeepScreenOn(), laneJunctionZoom(), rememberHourNow(), RequestStartupPermissions()

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "Composable"
Cohesion: 0.14
Nodes (21): CockpitCardRow(), CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), simplifyShape(), AltRouteCard(), BackButton(), dateText() (+13 more)

### Community 80 - ".build"
Cohesion: 0.29
Nodes (3): CarFuelScreen, CarIcons, NavCarScreen

### Community 83 - "RouteResult"
Cohesion: 0.29
Nodes (5): FuelSearch, FuelStation, samplePointsAlong(), ElevationService, RouteResult

### Community 84 - "Cockpit.kt"
Cohesion: 0.07
Nodes (13): CameraTile, curvyColor(), curvySegments(), rideCurveCount(), RideShare, CameraKind, FIXED, SECTION_END (+5 more)

### Community 88 - ".remember"
Cohesion: 0.26
Nodes (9): CategoryChips(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HScrollRow(), OptionRow() (+1 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 98 - "Instruction"
Cohesion: 0.11
Nodes (6): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), ManeuverIcons, Instruction, BeaconTextTest

### Community 196 - "DirectionsSheet"
Cohesion: 0.16
Nodes (11): DirectionsSheet(), DirectionsTop(), WeatherPoint, WeatherService, FuelStrip(), MapScreen(), durationDistanceText(), rememberInBackground() (+3 more)

### Community 205 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 206 - "amberScheme"
Cohesion: 0.29
Nodes (4): amberScheme(), Cockpit, CockpitPalette, MotoTheme()

### Community 207 - "TrafficIncident"
Cohesion: 0.60
Nodes (3): TrafficIncident, Item, NdwHazards

## Knowledge Gaps
- **47 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 433 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **179 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `DirectionsSheet` to `Place`, `MapMathTest`, `Compose Map Screen`, `RouteResult`, `SmoothFollower.kt`, `MapStyleTweaks.kt`, `NavSession`, `GeoPoint`, `GmNavigationOverlay`, `PoiPanel`, `CameraPlacementTest`, `CarMapRenderer`, `NavSession.kt`, `OfflineMapsController`, `Features.kt`, `MapScreenEffects.kt`, `Key`, `Composable`, `DrawerItem`, `TrafficIncident`, `RouteResult`, `Cockpit.kt`, `.build`, `.remember`, `RouteGradient`, `MapLayers.kt`, `.onCreate`, `Instruction`, `NetworkCallback`?**
  _High betweenness centrality (0.158) - this node is a cross-community bridge._
- **Are the 60 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 60 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.0565088080530771 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `Place`, `RouteResult`, `SmoothFollower.kt`, `NavSession`, `GeoPoint`, `Extras.kt`, `GmNavigationOverlay`, `CameraSearch`, `PoiPanel`, `CarMapRenderer`, `NavSession.kt`, `CurveStrip.kt`, `NavigationEngine.kt`, `Features.kt`, `CarHud.kt`, `DirectionsSheet`, `Composable`, `TrafficIncident`, `RouteResult`, `Cockpit.kt`, `.build`, `.item`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Are the 12 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 12 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapMathTest` be split into smaller, more focused modules?**
  _Cohesion score 0.14408602150537633 - nodes in this community are weakly interconnected._