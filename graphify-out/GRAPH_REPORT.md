# Graph Report - MapZ  (2026-11-18)

## Corpus Check
- 83 files · ~109,141 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)
- WARNING: 41 of 140 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1814 nodes · 5034 edges · 215 communities (44 shown, 171 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 461 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `94179530`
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
- CameraGeometryTest
- PoiPanel
- SearchScreen
- AnnouncementPlanner
- CarMapRenderer
- CockpitManeuverIcons
- GmNav (default nav skin)
- Net.kt
- CarSearchScreen
- NavSession.kt
- CurveStrip.kt
- NavSessionInstrumentedTest.kt
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- NavigationEngine.kt
- OfflineMapsController
- Features.kt
- CameraSearch
- CarHud.kt
- Build & Test Guidance
- CarHudExtras.kt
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
- LaneArrowShape
- Instruction
- MainActivity.kt
- ExampleUnitTest.kt
- DirectionsSheet
- SearchPurpose
- MapScreen
- amberScheme
- variableFamily
- .build
- NetworkCallback

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 119 edges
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
- `ClassicNavigationOverlay()` --calls--> `AltRouteCard()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → app/src/main/java/com/MapZ/app/FeatureScreens.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (215 total, 171 thin omitted)

### Community 0 - "Place"
Cohesion: 0.09
Nodes (8): Gpx, PlaceSearch, AppSettings, AppStorage, Place, SavedRoute, Waypoint, CombinedSearch

### Community 1 - "CarRoutePreviewScreen"
Cohesion: 0.21
Nodes (9): CarDestinationScreen, CarFavoritesScreen, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, distanceText(), listLimit(), plural() (+1 more)

### Community 2 - "MapMathTest"
Cohesion: 0.16
Nodes (8): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), MapMathTest

### Community 4 - "RouteResult"
Cohesion: 0.15
Nodes (3): SpeedInterval, AvoidOptions, RouteApi

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.14
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 8 - "MapStyleTweaks.kt"
Cohesion: 0.16
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 9 - "NavSession"
Cohesion: 0.08
Nodes (3): NavSessionInstrumentedTest, AltOffer, NavSession

### Community 10 - "GeoPoint"
Cohesion: 0.16
Nodes (4): Curve, Match, NavigationEngine, NavigationEngineTest

### Community 13 - "MotoTheme.kt"
Cohesion: 0.12
Nodes (5): ChamferShape, CockpitMode, CockpitShape, cockpitTypography(), ThemeState

### Community 16 - "GeoPoint"
Cohesion: 0.18
Nodes (3): rideCurviness(), Geo, GeoPoint

### Community 17 - "Extras.kt"
Cohesion: 0.09
Nodes (8): curveSummaryShort(), fuelErrorText(), geometryOnRoute(), samplePointsAlong(), TrafficIncident, Item, NdwHazards, TomTomSearch

### Community 18 - "GmNavigationOverlay"
Cohesion: 0.06
Nodes (40): ClassicManeuverCard(), ClassicNavigationOverlay(), AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow() (+32 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 22 - "PoiPanel"
Cohesion: 0.14
Nodes (21): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+13 more)

### Community 25 - "SearchScreen"
Cohesion: 0.21
Nodes (21): cockpitPanelShape(), OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+13 more)

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.18
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Net.kt"
Cohesion: 0.17
Nodes (3): await(), Callback, Net

### Community 38 - "CurveStrip.kt"
Cohesion: 0.11
Nodes (4): ClassicColors, CurveLayout, normalizeShape(), ShapeNorm

### Community 39 - "NavSessionInstrumentedTest.kt"
Cohesion: 0.06
Nodes (7): ExampleInstrumentedTest, Box, CameraPlacement, laneHint(), CameraPlacementTest, LaneHintTest, NdwHazardsTest

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 41 - "NavigationEngine.kt"
Cohesion: 0.18
Nodes (3): Cache, CurveProfile, Sign

### Community 43 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 44 - "Features.kt"
Cohesion: 0.07
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 47 - "CameraSearch"
Cohesion: 0.27
Nodes (4): Box, Cache, CameraSearch, Result

### Community 48 - "CarHud.kt"
Cohesion: 0.14
Nodes (9): CarCurveCard, CarPalette, carPanelBackground(), CarTopCard, CarTripPanel, ChamferDrawable, ShapeView, SpeedGaugeView (+1 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "CarHudExtras.kt"
Cohesion: 0.09
Nodes (9): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, LaneView (+1 more)

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "Composable"
Cohesion: 0.22
Nodes (15): CockpitCardRow(), simplifyShape(), AltRouteCard(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton() (+7 more)

### Community 80 - ".build"
Cohesion: 0.29
Nodes (3): CarFuelScreen, CarIcons, NavCarScreen

### Community 83 - "RouteResult"
Cohesion: 0.24
Nodes (5): FuelSearch, FuelStation, RouteResult, Key, RouteCalcCache

### Community 84 - "Cockpit.kt"
Cohesion: 0.07
Nodes (12): CameraTile, curvySegments(), rideCurveCount(), RideShare, CameraKind, FIXED, SECTION_END, SECTION_START (+4 more)

### Community 88 - ".remember"
Cohesion: 0.26
Nodes (9): CategoryChips(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HScrollRow(), OptionRow() (+1 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 95 - "MapLayers.kt"
Cohesion: 0.13
Nodes (4): curvyColor(), CockpitMarker, MapLayers, routeWidth()

### Community 97 - "LaneArrowShape"
Cohesion: 0.60
Nodes (3): Head, LaneArrowShape, Shape

### Community 98 - "Instruction"
Cohesion: 0.07
Nodes (7): AppIcon, beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), ManeuverIcons, Instruction, BeaconTextTest

### Community 196 - "DirectionsSheet"
Cohesion: 0.16
Nodes (12): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), WeatherPoint, WeatherService, LibraryScreen() (+4 more)

### Community 198 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 205 - "MapScreen"
Cohesion: 0.16
Nodes (12): FuelStrip(), DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), MapScreen(), KeepScreenOn(), rememberHourNow() (+4 more)

### Community 206 - "amberScheme"
Cohesion: 0.29
Nodes (4): amberScheme(), Cockpit, CockpitPalette, MotoTheme()

## Knowledge Gaps
- **47 isolated node(s):** `CAMERA`, `WARNING`, `DOT`, `MAP`, `SEARCH` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 432 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **171 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `Place`, `MapMathTest`, `Compose Map Screen`, `RouteResult`, `SmoothFollower.kt`, `MapStyleTweaks.kt`, `NavSession`, `GeoPoint`, `Extras.kt`, `GmNavigationOverlay`, `PoiPanel`, `SearchScreen`, `CarMapRenderer`, `NavSession.kt`, `NavSessionInstrumentedTest.kt`, `OfflineMapsController`, `Features.kt`, `MapScreenEffects.kt`, `DirectionsSheet`, `Composable`, `RouteResult`, `Cockpit.kt`, `.build`, `.remember`, `RouteGradient`, `MapLayers.kt`, `.onCreate`, `Instruction`, `NetworkCallback`?**
  _High betweenness centrality (0.159) - this node is a cross-community bridge._
- **Are the 62 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 62 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CAMERA`, `WARNING`, `DOT` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.08700564971751412 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `Place`, `RouteResult`, `SmoothFollower.kt`, `NavSession`, `GeoPoint`, `Extras.kt`, `GmNavigationOverlay`, `CameraGeometryTest`, `PoiPanel`, `SearchScreen`, `CarMapRenderer`, `NavSession.kt`, `CurveStrip.kt`, `NavSessionInstrumentedTest.kt`, `NavigationEngine.kt`, `Features.kt`, `CarHud.kt`, `Composable`, `MapScreen`, `RouteResult`, `Cockpit.kt`, `.build`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Are the 12 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 12 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.04081632653061224 - nodes in this community are weakly interconnected._