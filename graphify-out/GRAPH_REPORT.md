# Graph Report - MapZ  (2026-11-18)

## Corpus Check
- 83 files · ~106,546 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 39 file(s) not represented in the graph (top: .xml 23, .ttf 7, .properties 3)
- WARNING: 39 of 138 files seen (28%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1778 nodes · 4945 edges · 216 communities (43 shown, 173 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 449 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `6a365c5b`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppStorage
- CarRoutePreviewScreen
- MapMathTest
- RouteResult
- Review Focus
- NavigationEngine.kt
- MapLayers.kt
- NavSession
- GeoPoint
- Android Auto App
- Modifier
- SplashIntro.kt
- GeoPoint
- RouteResult
- GmNavigationOverlay
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- CameraGeometryTest
- PoiPanel
- SearchScreen
- AnnouncementPlanner
- CarMapRenderer
- CockpitManeuverIcons
- GmNav (default nav skin)
- Net.kt
- CarSearchScreen
- drawLaneArrow
- CurveStrip.kt
- NavSessionInstrumentedTest.kt
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- Gpx
- OfflineMapsController
- Features.kt
- Overlays.kt
- MotoCarSession
- CarHud.kt
- Build & Test Guidance
- CarHazardPill
- TomTomSearch.kt
- steps
- MapScreen
- NavTuning.kt
- MapScreenEffects.kt
- SpeedCamera
- CarMapRenderer.kt
- .remember
- RouteGradient
- Screen
- GmNav.kt
- .addAppLayers
- Cockpit.kt
- CameraTile.kt
- RouteBubbles.kt
- Place
- MotoTheme.kt
- ExampleUnitTest.kt
- CockpitEmptyState
- SearchPurpose
- CameraKind
- .build
- .build
- DefaultLifecycleObserver
- MapScreen
- NetworkCallback

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 117 edges
2. `GeoPoint` - 87 edges
3. `NavSession` - 85 edges
4. `RouteResult` - 65 edges
5. `CarMapRenderer` - 62 edges
6. `NavigationEngine` - 55 edges
7. `Place` - 45 edges
8. `AppStorage` - 41 edges
9. `NavigationEngineTest` - 34 edges
10. `RouteApi` - 29 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt
- `CockpitEmptyState()` --calls--> `CockpitOutlineButton()`  [INFERRED]
  app/src/main/java/com/MapZ/app/CockpitStates.kt → app/src/main/java/com/MapZ/app/Overlays.kt
- `DirectionsSheet()` --calls--> `CockpitEmptyState()`  [INFERRED]
  app/src/main/java/com/MapZ/app/DirectionsSheet.kt → app/src/main/java/com/MapZ/app/CockpitStates.kt
- `LibraryScreen()` --calls--> `CockpitEmptyState()`  [INFERRED]
  app/src/main/java/com/MapZ/app/FeatureScreens.kt → app/src/main/java/com/MapZ/app/CockpitStates.kt
- `PoiPanel()` --calls--> `CockpitEmptyState()`  [INFERRED]
  app/src/main/java/com/MapZ/app/FeatureScreens.kt → app/src/main/java/com/MapZ/app/CockpitStates.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (216 total, 173 thin omitted)

### Community 0 - "AppStorage"
Cohesion: 0.12
Nodes (4): Key, RouteCalcCache, AppStorage, SavedRoute

### Community 1 - "CarRoutePreviewScreen"
Cohesion: 0.21
Nodes (9): CarDestinationScreen, CarFavoritesScreen, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, distanceText(), listLimit(), plural() (+1 more)

### Community 2 - "MapMathTest"
Cohesion: 0.10
Nodes (13): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM() (+5 more)

### Community 4 - "RouteResult"
Cohesion: 0.13
Nodes (3): SpeedInterval, AvoidOptions, RouteApi

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "NavigationEngine.kt"
Cohesion: 0.06
Nodes (6): AppIcon, ManeuverIcons, FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 8 - "MapLayers.kt"
Cohesion: 0.16
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 9 - "NavSession"
Cohesion: 0.06
Nodes (7): NavSessionInstrumentedTest, TrafficIncident, AltOffer, NavSession, State, AppSettings, Waypoint

### Community 13 - "Modifier"
Cohesion: 0.20
Nodes (8): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing()

### Community 16 - "GeoPoint"
Cohesion: 0.12
Nodes (5): Curve, Geo, GeoPoint, Match, Sign

### Community 17 - "RouteResult"
Cohesion: 0.12
Nodes (10): curveSummaryShort(), fuelErrorText(), FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), WeatherPoint, WeatherService (+2 more)

### Community 18 - "GmNavigationOverlay"
Cohesion: 0.07
Nodes (36): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Box (+28 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 22 - "PoiPanel"
Cohesion: 0.19
Nodes (13): CockpitBadge(), CockpitCardRow(), CockpitDivider(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider(), CockpitSwitchRow() (+5 more)

### Community 25 - "SearchScreen"
Cohesion: 0.22
Nodes (20): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen() (+12 more)

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.18
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Net.kt"
Cohesion: 0.17
Nodes (3): await(), Callback, Net

### Community 37 - "drawLaneArrow"
Cohesion: 0.26
Nodes (5): LaneView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 38 - "CurveStrip.kt"
Cohesion: 0.12
Nodes (3): CurveLayout, normalizeShape(), ShapeNorm

### Community 39 - "NavSessionInstrumentedTest.kt"
Cohesion: 0.06
Nodes (7): ExampleInstrumentedTest, Box, CameraPlacement, laneHint(), CameraPlacementTest, LaneHintTest, NdwHazardsTest

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 44 - "Features.kt"
Cohesion: 0.06
Nodes (25): Cache, CurveProfile, climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), LaneAssist (+17 more)

### Community 48 - "CarHud.kt"
Cohesion: 0.19
Nodes (7): CarCurveCard, CarPalette, CarTopCard, CarTripPanel, ShapeView, SpeedGaugeView, TurnRingView

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 57 - "TomTomSearch.kt"
Cohesion: 0.14
Nodes (4): Item, NdwHazards, PlaceSearch, TomTomSearch

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "MapScreen"
Cohesion: 0.21
Nodes (15): DirectionsSheet(), DirectionsTop(), LibraryScreen(), MapScreen(), KeepScreenOn(), rememberHourNow(), RequestStartupPermissions(), durationDistanceText() (+7 more)

### Community 82 - "MapScreenEffects.kt"
Cohesion: 0.07
Nodes (4): MapHelpers, ZoomHysteresis, variantLineColor(), NavForegroundService

### Community 88 - ".remember"
Cohesion: 0.16
Nodes (16): CockpitStartButton(), CockpitDialog(), CockpitGhostButton(), SaveRouteDialog(), FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), BrowseTop() (+8 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 95 - ".addAppLayers"
Cohesion: 0.13
Nodes (4): curvyColor(), CockpitMarker, MapLayers, routeWidth()

### Community 96 - "Cockpit.kt"
Cohesion: 0.24
Nodes (4): curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 100 - "Place"
Cohesion: 0.54
Nodes (3): RecentTiles(), Place, CombinedSearch

### Community 102 - "MotoTheme.kt"
Cohesion: 0.05
Nodes (9): MainActivity, FileSourceCallback, Cockpit, CockpitMode, CockpitPalette, CockpitShape, MotoTheme(), ThemeState (+1 more)

### Community 196 - "CockpitEmptyState"
Cohesion: 0.47
Nodes (3): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows()

### Community 198 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 199 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

### Community 220 - ".build"
Cohesion: 0.29
Nodes (3): CarFuelScreen, CarIcons, NavCarScreen

### Community 223 - "MapScreen"
Cohesion: 0.23
Nodes (14): simplifyShape(), AltRouteCard(), BackButton(), CategoryChips(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton() (+6 more)

## Knowledge Gaps
- **47 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 433 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **173 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `AppStorage`, `MapMathTest`, `Compose Map Screen`, `RouteResult`, `NavigationEngine.kt`, `MapLayers.kt`, `NavSession`, `GeoPoint`, `RouteResult`, `GmNavigationOverlay`, `PoiPanel`, `SearchScreen`, `CarMapRenderer`, `NavSessionInstrumentedTest.kt`, `Gpx`, `OfflineMapsController`, `Features.kt`, `MapScreenEffects.kt`, `SpeedCamera`, `.build`, `.remember`, `RouteGradient`, `MapScreen`, `.addAppLayers`, `CameraTile.kt`, `RouteBubbles.kt`, `Place`, `NetworkCallback`, `MotoTheme.kt`?**
  _High betweenness centrality (0.203) - this node is a cross-community bridge._
- **Are the 61 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 61 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `AppStorage` be split into smaller, more focused modules?**
  _Cohesion score 0.11738648947951273 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `AppStorage`, `RouteResult`, `NavigationEngine.kt`, `NavSession`, `GeoPoint`, `RouteResult`, `GmNavigationOverlay`, `CameraGeometryTest`, `PoiPanel`, `SearchScreen`, `CarMapRenderer`, `CurveStrip.kt`, `NavSessionInstrumentedTest.kt`, `Gpx`, `Features.kt`, `CarHud.kt`, `TomTomSearch.kt`, `MapScreen`, `MapScreenEffects.kt`, `SpeedCamera`, `.build`, `.remember`, `MapScreen`, `Cockpit.kt`, `RouteBubbles.kt`, `Place`?**
  _High betweenness centrality (0.112) - this node is a cross-community bridge._
- **Are the 12 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 12 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapMathTest` be split into smaller, more focused modules?**
  _Cohesion score 0.09595959595959595 - nodes in this community are weakly interconnected._