# Graph Report - MapZ  (2026-11-17)

## Corpus Check
- 72 files · ~96,475 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 39 file(s) not represented in the graph (top: .xml 22, .ttf 7, .properties 3)
- WARNING: 39 of 127 files seen (31%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1487 nodes · 4253 edges · 83 communities (29 shown, 54 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 433 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ddc5b2f0`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- NavSession
- NavForegroundService.kt
- Overlays.kt
- MainActivity
- MapScreen
- MapScreenEffects.kt
- CarMapRenderer
- OfflineMapsController
- NavigationEngine
- MapMathTest
- Android Auto App
- CockpitFx.kt
- GeoPoint
- ManeuverIcons
- CurveStrip.kt
- RouteApi.kt
- NavText.kt
- Voice Guidance
- Architecture Overview (CLAUDE.md)
- SmoothFollower.kt
- ClassicNav.kt
- MapStyleTweaks.kt
- PoiCategory
- CockpitDialogs.kt
- CarRoutePreviewScreen
- .remember
- MapLayers.kt
- Cockpit.kt
- MapDrawer.kt
- AnnouncementPlanner
- Place
- Features.kt
- RouteGradient
- MotoTheme.kt
- Screen Navigation Enum
- SafeScreen
- GeoPoint
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- Screens.kt
- .get
- Key
- Car App Service
- SearchCallback
- AppIcon
- Unit Tests
- Build & Test Guidance
- setvalue
- Extras.kt
- .build
- DefaultLifecycleObserver
- Instruction
- NetworkCallback
- FuelStation

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 115 edges
2. `NavSession` - 82 edges
3. `GeoPoint` - 80 edges
4. `RouteResult` - 60 edges
5. `CarMapRenderer` - 58 edges
6. `NavigationEngine` - 54 edges
7. `Box` - 48 edges
8. `Place` - 44 edges
9. `AppStorage` - 41 edges
10. `NavigationEngineTest` - 34 edges

## Surprising Connections (you probably didn't know these)
- `Kamera i wysokość` --references--> `Box`  [INFERRED]
  docs/superpowers/specs/2026-11-16-licznik-tarcza-design.md → app/src/main/java/com/motonav/app/Extras.kt
- `Układ (pion)` --references--> `Box`  [INFERRED]
  docs/superpowers/specs/2026-11-16-licznik-tarcza-design.md → app/src/main/java/com/motonav/app/Extras.kt
- `Task 1: Parametry tachometru` --references--> `CockpitSpeedGauge()`  [INFERRED]
  docs/superpowers/plans/2026-11-16-licznik-tarcza.md → app/src/main/java/com/motonav/app/CockpitFx.kt
- `Licznik „Tarcza” Implementation Plan` --references--> `Cockpit`  [INFERRED]
  docs/superpowers/plans/2026-11-16-licznik-tarcza.md → app/src/main/java/com/motonav/app/MotoTheme.kt
- `Task 2: Tarcza i nowy układ panelu (pion)` --references--> `cockpitShadow()`  [INFERRED]
  docs/superpowers/plans/2026-11-16-licznik-tarcza.md → app/src/main/java/com/motonav/app/CockpitFx.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (83 total, 54 thin omitted)

### Community 0 - "NavSession"
Cohesion: 0.06
Nodes (3): ExampleInstrumentedTest, NavSessionInstrumentedTest, NavSession

### Community 5 - "MapScreen"
Cohesion: 0.06
Nodes (84): ClassicManeuverCard(), ClassicNavigationOverlay(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow() (+76 more)

### Community 6 - "MapScreenEffects.kt"
Cohesion: 0.11
Nodes (7): MapHelpers, routeWidth(), ZoomHysteresis, KeepScreenOn(), rememberHourNow(), RequestStartupPermissions(), roadClassZoom()

### Community 9 - "OfflineMapsController"
Cohesion: 0.08
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 10 - "NavigationEngine"
Cohesion: 0.09
Nodes (7): Cache, CurveProfile, Curve, Match, NavigationEngine, Sign, NavigationEngineTest

### Community 11 - "MapMathTest"
Cohesion: 0.15
Nodes (7): InstructionParts, parseInstruction(), splitInstruction(), googleStyleZoom(), visibleAheadTargetM(), zoomToShowAhead(), MapMathTest

### Community 13 - "CockpitFx.kt"
Cohesion: 0.11
Nodes (9): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing() (+1 more)

### Community 14 - "GeoPoint"
Cohesion: 0.27
Nodes (5): rideCurviness(), distToSegment(), LaneAssist, Geo, GeoPoint

### Community 16 - "CurveStrip.kt"
Cohesion: 0.12
Nodes (4): CurveLayout, normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "SmoothFollower.kt"
Cohesion: 0.15
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 22 - "ClassicNav.kt"
Cohesion: 0.10
Nodes (6): ClassicColors, CockpitStartButton(), CockpitEmptyState(), CockpitSkeletonRows(), RecordingDoneDialog(), RecordingStat()

### Community 23 - "MapStyleTweaks.kt"
Cohesion: 0.12
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 24 - "PoiCategory"
Cohesion: 0.18
Nodes (7): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch

### Community 26 - "CarRoutePreviewScreen"
Cohesion: 0.28
Nodes (5): CarRoutePreviewScreen, distanceText(), durationDistanceText(), listLimit(), profileLabel()

### Community 27 - ".remember"
Cohesion: 0.30
Nodes (4): Cache, CameraSearch, Result, SpeedCamera

### Community 30 - "Cockpit.kt"
Cohesion: 0.05
Nodes (17): CarCurveCard, CarPalette, CarTopCard, CarTripPanel, ShapeView, SpeedGaugeView, TurnRingView, curvyColor() (+9 more)

### Community 31 - "MapDrawer.kt"
Cohesion: 0.18
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 33 - "Place"
Cohesion: 0.07
Nodes (15): Gpx, AppSettings, AppStorage, Place, SavedRoute, Waypoint, CombinedSearch, TomTomSearch (+7 more)

### Community 34 - "Features.kt"
Cohesion: 0.10
Nodes (15): climbOf(), Curviness, curvinessDots(), curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel() (+7 more)

### Community 36 - "MotoTheme.kt"
Cohesion: 0.09
Nodes (7): Cockpit, CockpitMode, CockpitPalette, CockpitShape, MotoTheme(), ThemeState, MotoNavTheme()

### Community 37 - "Screen Navigation Enum"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 38 - "SafeScreen"
Cohesion: 0.26
Nodes (8): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarRecentRoutesScreen, CarSearchScreen, NavCarScreen, SafeScreen

### Community 39 - "GeoPoint"
Cohesion: 0.18
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 42 - "Screens.kt"
Cohesion: 0.13
Nodes (27): CardRow(), EmptyInfo(), formatKm(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+19 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 62 - "Extras.kt"
Cohesion: 0.09
Nodes (14): CameraKind, FIXED, SECTION_END, SECTION_START, curveSummaryShort(), fuelErrorText(), geometryOnRoute(), samplePointsAlong() (+6 more)

### Community 71 - "Instruction"
Cohesion: 0.27
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

## Knowledge Gaps
- **44 isolated node(s):** `ADD_STOP`, `DESTINATION`, `HOME`, `SET_POINT`, `WORK` (+39 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 293 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **54 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `NavSession`, `Compose Map Screen`, `MapScreenEffects.kt`, `CarMapRenderer`, `OfflineMapsController`, `GeoPoint`, `ManeuverIcons`, `SmoothFollower.kt`, `ClassicNav.kt`, `MapStyleTweaks.kt`, `PoiCategory`, `CarRoutePreviewScreen`, `MapLayers.kt`, `Cockpit.kt`, `MapDrawer.kt`, `Place`, `Features.kt`, `RouteGradient`, `GeoPoint`, `Screens.kt`, `Key`, `Style`, `setvalue`, `Extras.kt`, `.build`, `Instruction`, `NetworkCallback`?**
  _High betweenness centrality (0.253) - this node is a cross-community bridge._
- **Are the 61 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 61 INFERRED edges - model-reasoned connections that need verification._
- **What connects `ADD_STOP`, `DESTINATION`, `HOME` to the rest of the system?**
  _44 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `NavSession` be split into smaller, more focused modules?**
  _Cohesion score 0.06205311542390194 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `NavSession` to `.build`, `NavForegroundService.kt`, `AnnouncementPlanner`, `Place`, `MapScreen`, `SafeScreen`, `Instruction`, `CarMapRenderer`, `GeoPoint`, `NavigationEngine`, `DefaultLifecycleObserver`, `OfflineMapsController`, `NavSession.kt`, `GeoPoint`, `Voice Guidance`, `Extras.kt`, `Style`, `Cockpit.kt`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 7 INFERRED edges - model-reasoned connections that need verification._
- **Should `NavForegroundService.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12307692307692308 - nodes in this community are weakly interconnected._