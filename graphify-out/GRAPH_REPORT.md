# Graph Report - MapZ  (2026-11-18)

## Corpus Check
- 77 files · ~104,960 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 7, .properties 3)
- WARNING: 40 of 133 files seen (30%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1724 nodes · 4504 edges · 213 communities (40 shown, 173 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 432 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ee8bbebd`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- CarRoutePreviewScreen
- MapMathTest
- RouteResult
- Review Focus
- NavigationEngine.kt
- MapLayers.kt
- NavSession
- GeoPoint
- Android Auto App
- CockpitFx.kt
- SplashIntro.kt
- GeoPoint
- Extras.kt
- GmNav.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- CameraGeometryTest
- PoiPanel
- State
- AnnouncementPlanner
- CarMapRenderer
- CockpitManeuverIcons
- GmNav (default nav skin)
- Net.kt
- CarSearchScreen
- drawLaneArrow
- CurveStrip.kt
- NavSessionInstrumentedTest
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- Cockpit.kt
- OfflineMapsController
- Features.kt
- MotoCarSession
- CarHud.kt
- Build & Test Guidance
- CarHazardPill
- TomTomSearch.kt
- MotoTheme.kt
- .remember
- NavTuning.kt
- MapScreenEffects.kt
- CameraSearch
- CarHudExtras.kt
- RouteGradient
- Screen
- NavText.kt
- .addAppLayers
- Lane
- CameraTile.kt
- RouteBubbles.kt
- .alongRoute
- MainActivity.kt
- ExampleUnitTest.kt
- .build
- .onCreate
- .build
- DefaultLifecycleObserver
- MapScreen
- DrawerItem
- NetworkCallback

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 118 edges
2. `GeoPoint` - 86 edges
3. `NavSession` - 85 edges
4. `RouteResult` - 63 edges
5. `CarMapRenderer` - 62 edges
6. `NavigationEngine` - 55 edges
7. `Place` - 45 edges
8. `AppStorage` - 41 edges
9. `Box` - 37 edges
10. `NavigationEngineTest` - 34 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt
- `CarTopCard` --calls--> `LimitSignView`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarHud.kt → app/src/main/java/com/MapZ/app/CarHudExtras.kt
- `CarMapRenderer` --calls--> `FrameGate`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarMapRenderer.kt → app/src/main/java/com/MapZ/app/SmoothFollower.kt
- `CarMapRenderer` --calls--> `SmoothFollower`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarMapRenderer.kt → app/src/main/java/com/MapZ/app/SmoothFollower.kt
- `CockpitTurnCard()` --calls--> `CockpitManeuverIcon()`  [INFERRED]
  app/src/main/java/com/MapZ/app/GmNav.kt → app/src/main/java/com/MapZ/app/CockpitManeuverIcons.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (213 total, 173 thin omitted)

### Community 0 - "Place"
Cohesion: 0.07
Nodes (33): PlaceSearch, CardRow(), EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+25 more)

### Community 1 - "CarRoutePreviewScreen"
Cohesion: 0.21
Nodes (9): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, distanceText(), listLimit(), plural() (+1 more)

### Community 2 - "MapMathTest"
Cohesion: 0.05
Nodes (16): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Box, CameraPlacement, InstructionParts, parseInstruction(), rampKind() (+8 more)

### Community 4 - "RouteResult"
Cohesion: 0.17
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "NavigationEngine.kt"
Cohesion: 0.05
Nodes (7): AppIcon, ManeuverIcons, Sign, FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 8 - "MapLayers.kt"
Cohesion: 0.13
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 10 - "GeoPoint"
Cohesion: 0.11
Nodes (6): Cache, CurveProfile, Curve, Match, NavigationEngine, NavigationEngineTest

### Community 13 - "CockpitFx.kt"
Cohesion: 0.11
Nodes (9): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing() (+1 more)

### Community 16 - "GeoPoint"
Cohesion: 0.19
Nodes (4): rideCurviness(), geometryOnRoute(), Geo, GeoPoint

### Community 17 - "Extras.kt"
Cohesion: 0.12
Nodes (5): curveSummaryShort(), fuelErrorText(), samplePointsAlong(), TrafficIncident, NdwHazards

### Community 18 - "GmNav.kt"
Cohesion: 0.18
Nodes (24): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), Box, AltitudeChip() (+16 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 22 - "PoiPanel"
Cohesion: 0.15
Nodes (19): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+11 more)

### Community 25 - "State"
Cohesion: 0.33
Nodes (4): FuelSearch, FuelStation, AltOffer, State

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.27
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Net.kt"
Cohesion: 0.17
Nodes (3): await(), Callback, Net

### Community 37 - "drawLaneArrow"
Cohesion: 0.52
Nodes (4): drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 38 - "CurveStrip.kt"
Cohesion: 0.11
Nodes (4): CurveLayout, normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 41 - "Cockpit.kt"
Cohesion: 0.10
Nodes (7): curvyColor(), curvySegments(), rideCurveCount(), RideShare, Gpx, Key, RouteCalcCache

### Community 43 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 44 - "Features.kt"
Cohesion: 0.07
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 48 - "CarHud.kt"
Cohesion: 0.18
Nodes (7): CarCurveCard, CarPalette, CarTopCard, CarTripPanel, ShapeView, SpeedGaugeView, TurnRingView

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 60 - "MotoTheme.kt"
Cohesion: 0.13
Nodes (6): Cockpit, CockpitMode, CockpitPalette, CockpitShape, MotoTheme(), ThemeState

### Community 74 - ".remember"
Cohesion: 0.16
Nodes (26): CategoryChips(), LibraryScreen(), SaveRouteDialog(), MapScreen(), KeepScreenOn(), rememberHourNow(), RequestStartupPermissions(), durationDistanceText() (+18 more)

### Community 82 - "MapScreenEffects.kt"
Cohesion: 0.06
Nodes (3): MapHelpers, ZoomHysteresis, NavForegroundService

### Community 84 - "CameraSearch"
Cohesion: 0.13
Nodes (9): CameraTile, Cache, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, Result (+1 more)

### Community 85 - "CarHudExtras.kt"
Cohesion: 0.18
Nodes (3): CarLaneRow, LaneView, LimitSignView

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 94 - "NavText.kt"
Cohesion: 0.13
Nodes (4): ClassicColors, SpeedGauge(), NavFitText(), numberWithUnit()

### Community 95 - ".addAppLayers"
Cohesion: 0.18
Nodes (3): CockpitMarker, MapLayers, routeWidth()

### Community 96 - "Lane"
Cohesion: 0.53
Nodes (4): Lane, laneHint(), LaneRow(), laneJunctionZoom()

### Community 220 - ".build"
Cohesion: 0.29
Nodes (3): CarIcons, CarLoopScreen, NavCarScreen

### Community 223 - "MapScreen"
Cohesion: 0.16
Nodes (16): CockpitEmptyState(), CockpitSkeletonRows(), simplifyShape(), AltRouteCard(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton() (+8 more)

### Community 225 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

## Knowledge Gaps
- **47 isolated node(s):** `CAMERA`, `WARNING`, `DOT`, `FIXED`, `SECTION_START` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 445 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **173 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `.remember` to `Place`, `MapMathTest`, `Compose Map Screen`, `RouteResult`, `NavigationEngine.kt`, `.updateUnsafe`, `MapLayers.kt`, `NavSession`, `GeoPoint`, `Extras.kt`, `GmNav.kt`, `PoiPanel`, `NavSessionInstrumentedTest`, `Cockpit.kt`, `OfflineMapsController`, `Features.kt`, `MapScreenEffects.kt`, `CameraSearch`, `.build`, `RouteGradient`, `.onCreate`, `MapScreen`, `Lane`, `DrawerItem`, `CameraTile.kt`, `.addAppLayers`, `.alongRoute`, `NetworkCallback`, `RouteBubbles.kt`?**
  _High betweenness centrality (0.175) - this node is a cross-community bridge._
- **Are the 62 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 62 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CAMERA`, `WARNING`, `DOT` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.0723790976955534 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `Place`, `RouteResult`, `NavigationEngine.kt`, `NavSession`, `GeoPoint`, `Extras.kt`, `GmNav.kt`, `CameraGeometryTest`, `PoiPanel`, `State`, `CarMapRenderer`, `CurveStrip.kt`, `NavSessionInstrumentedTest`, `Cockpit.kt`, `Features.kt`, `CarHud.kt`, `TomTomSearch.kt`, `.remember`, `MapScreenEffects.kt`, `CameraSearch`, `.build`, `MapScreen`, `RouteBubbles.kt`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Are the 11 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 11 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapMathTest` be split into smaller, more focused modules?**
  _Cohesion score 0.05368382080710848 - nodes in this community are weakly interconnected._