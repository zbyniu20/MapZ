# Graph Report - MapZ  (2026-11-17)

## Corpus Check
- 72 files · ~96,620 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 7, .properties 3)
- WARNING: 40 of 128 files seen (31%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1616 nodes · 4252 edges · 204 communities (30 shown, 174 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 430 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0c60e200`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- MainActivity.kt
- Review Focus
- MapScreenEffects.kt
- NavSession
- NavigationEngine
- Android Auto App
- CockpitFx.kt
- MapMathTest
- CurveStrip.kt
- Extras.kt
- GmNavigationOverlay
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- SmoothFollower.kt
- GmNav.kt
- CarRoutePreviewScreen
- CarMapRenderer
- Cockpit.kt
- GmNav (default nav skin)
- Features.kt
- Theme.kt
- MapScreen
- PoiPanel
- RouteApi
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- NavSessionInstrumentedTest
- OfflineMapsController
- .get
- .addAppLayers
- MotoCarSession
- CarHud.kt
- Build & Test Guidance
- Box
- TomTomSearch.kt
- AnnouncementPlanner
- CameraSearch
- GeoPoint
- ManeuverIcons
- SplashIntro.kt
- MotoTheme.kt
- RouteResult
- NavForegroundService
- RouteGradient
- Screen
- MapStyleTweaks
- Gpx
- .build
- DrawerItem
- .snapToVisibleRoad
- DefaultLifecycleObserver
- .onCreate
- Net.kt
- NetworkCallback
- SearchCallback
- ExampleUnitTest.kt

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 115 edges
2. `NavSession` - 82 edges
3. `GeoPoint` - 80 edges
4. `RouteResult` - 60 edges
5. `CarMapRenderer` - 58 edges
6. `NavigationEngine` - 54 edges
7. `Box` - 46 edges
8. `Place` - 44 edges
9. `AppStorage` - 41 edges
10. `NavigationEngineTest` - 34 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt
- `CarMapRenderer` --calls--> `FrameGate`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarMapRenderer.kt → app/src/main/java/com/MapZ/app/SmoothFollower.kt
- `CarMapRenderer` --calls--> `SmoothFollower`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarMapRenderer.kt → app/src/main/java/com/MapZ/app/SmoothFollower.kt
- `MapScreen()` --calls--> `beaconDistanceRounded()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/BeaconText.kt
- `MapScreen()` --calls--> `beaconDistanceText()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/BeaconText.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (204 total, 174 thin omitted)

### Community 0 - "Place"
Cohesion: 0.07
Nodes (31): PlaceSearch, CardRow(), EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+23 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "MapScreenEffects.kt"
Cohesion: 0.11
Nodes (3): routeWidth(), ZoomHysteresis, roadClassZoom()

### Community 10 - "NavigationEngine"
Cohesion: 0.08
Nodes (7): Cache, CurveProfile, Curve, Match, NavigationEngine, Sign, NavigationEngineTest

### Community 13 - "CockpitFx.kt"
Cohesion: 0.10
Nodes (9): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing() (+1 more)

### Community 14 - "MapMathTest"
Cohesion: 0.09
Nodes (13): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), InstructionParts, parseInstruction(), rampKind(), splitInstruction(), googleStyleZoom() (+5 more)

### Community 16 - "CurveStrip.kt"
Cohesion: 0.17
Nodes (4): CurveLayout, normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 17 - "Extras.kt"
Cohesion: 0.09
Nodes (9): CameraKind, FIXED, SECTION_END, SECTION_START, curveSummaryShort(), fuelErrorText(), geometryOnRoute(), WeatherPoint (+1 more)

### Community 18 - "GmNavigationOverlay"
Cohesion: 0.14
Nodes (25): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), Lane, AltitudeChip() (+17 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "SmoothFollower.kt"
Cohesion: 0.13
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 26 - "CarRoutePreviewScreen"
Cohesion: 0.19
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, distanceText(), listLimit() (+2 more)

### Community 30 - "Cockpit.kt"
Cohesion: 0.05
Nodes (13): curvyColor(), curvySegments(), rideCurveCount(), RideShare, CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape (+5 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Features.kt"
Cohesion: 0.07
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 37 - "MapScreen"
Cohesion: 0.14
Nodes (22): CategoryChips(), RecentTiles(), MapScreen(), KeepScreenOn(), rememberHourNow(), RequestStartupPermissions(), BottomPanel(), BrowseTop() (+14 more)

### Community 38 - "PoiPanel"
Cohesion: 0.15
Nodes (20): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+12 more)

### Community 39 - "RouteApi"
Cohesion: 0.17
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 41 - "NavSessionInstrumentedTest"
Cohesion: 0.08
Nodes (3): ExampleInstrumentedTest, NavSessionInstrumentedTest, AppIcon

### Community 43 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 48 - "CarHud.kt"
Cohesion: 0.14
Nodes (7): CarCurveCard, CarPalette, CarTopCard, CarTripPanel, ShapeView, SpeedGaugeView, TurnRingView

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "Box"
Cohesion: 0.17
Nodes (21): CockpitEmptyState(), CockpitSkeletonRows(), Box, simplifyShape(), AltRouteCard(), BackButton(), dateText(), ElevationChart() (+13 more)

### Community 74 - "CameraSearch"
Cohesion: 0.30
Nodes (4): Cache, CameraSearch, Result, SpeedCamera

### Community 80 - "GeoPoint"
Cohesion: 0.16
Nodes (9): rideCurviness(), samplePointsAlong(), TrafficIncident, TrafficService, Geo, GeoPoint, AltOffer, State (+1 more)

### Community 84 - "MotoTheme.kt"
Cohesion: 0.18
Nodes (6): Cockpit, CockpitMode, CockpitPalette, CockpitShape, MotoTheme(), ThemeState

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 95 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

## Knowledge Gaps
- **44 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+39 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 418 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **174 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `Place`, `Compose Map Screen`, `MapScreenEffects.kt`, `NavSession`, `MapMathTest`, `Extras.kt`, `GmNavigationOverlay`, `SmoothFollower.kt`, `CarMapRenderer`, `Cockpit.kt`, `Features.kt`, `PoiPanel`, `RouteApi`, `NavSessionInstrumentedTest`, `OfflineMapsController`, `.addAppLayers`, `Box`, `GeoPoint`, `ManeuverIcons`, `RouteGradient`, `MapStyleTweaks`, `Gpx`, `.build`, `DrawerItem`, `.snapToVisibleRoad`, `.onCreate`, `NetworkCallback`?**
  _High betweenness centrality (0.201) - this node is a cross-community bridge._
- **Are the 61 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 61 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _44 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.07279562542720437 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `NavSession` to `Place`, `MainActivity.kt`, `MapScreenEffects.kt`, `NavigationEngine`, `MapMathTest`, `VoiceGuide`, `CarRoutePreviewScreen`, `CarMapRenderer`, `MapScreen`, `RouteApi`, `NavSessionInstrumentedTest`, `OfflineMapsController`, `CarHud.kt`, `AnnouncementPlanner`, `GeoPoint`, `NavForegroundService`, `.build`, `.onFix`, `DefaultLifecycleObserver`?**
  _High betweenness centrality (0.089) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 7 INFERRED edges - model-reasoned connections that need verification._
- **Should `Overlays.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05222734254992319 - nodes in this community are weakly interconnected._