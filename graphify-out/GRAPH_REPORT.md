# Graph Report - MapZ  (2026-11-18)

## Corpus Check
- 83 files · ~107,374 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)
- WARNING: 41 of 140 files seen (29%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1791 nodes · 4964 edges · 221 communities (42 shown, 179 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 441 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `1587bc26`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- AppStorage
- CarRoutePreviewScreen
- MapMathTest
- RouteResult
- Review Focus
- SmoothFollower.kt
- MapStyleTweaks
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
- Cockpit.kt
- OfflineMapsController
- Features.kt
- CameraSearch
- CarHud.kt
- Build & Test Guidance
- CarHudExtras.kt
- TomTomSearch.kt
- steps
- MapScreen
- NavTuning.kt
- CameraPlacementTest
- RouteResult
- SpeedCamera
- CarMapRenderer.kt
- .remember
- RouteGradient
- Screen
- NavForegroundService
- .addAppLayers
- .onCreate
- CockpitDialogs.kt
- CameraTile.kt
- RouteBubbles.kt
- Place
- MainActivity.kt
- ExampleUnitTest.kt
- DirectionsSheet
- SearchPurpose
- CameraKind
- DrawerItem
- amberScheme
- UtteranceProgressListener
- FuelStrip
- variableFamily
- .build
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
- `DirectionsSheet()` --calls--> `CockpitStartButton()`  [INFERRED]
  app/src/main/java/com/MapZ/app/DirectionsSheet.kt → app/src/main/java/com/MapZ/app/CockpitControls.kt
- `RideDetailScreen()` --calls--> `CockpitStartButton()`  [INFERRED]
  app/src/main/java/com/MapZ/app/FeatureScreens.kt → app/src/main/java/com/MapZ/app/CockpitControls.kt
- `SaveRouteDialog()` --calls--> `CockpitStartButton()`  [INFERRED]
  app/src/main/java/com/MapZ/app/FeatureScreens.kt → app/src/main/java/com/MapZ/app/CockpitControls.kt
- `FuelStopConfirmDialog()` --calls--> `CockpitStartButton()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapDialogs.kt → app/src/main/java/com/MapZ/app/CockpitControls.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (221 total, 179 thin omitted)

### Community 0 - "AppStorage"
Cohesion: 0.20
Nodes (3): AppStorage, SavedRoute, Waypoint

### Community 1 - "CarRoutePreviewScreen"
Cohesion: 0.21
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 2 - "MapMathTest"
Cohesion: 0.07
Nodes (14): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), InstructionParts, parseInstruction(), rampKind(), splitInstruction(), ManeuverIcons (+6 more)

### Community 4 - "RouteResult"
Cohesion: 0.12
Nodes (3): SpeedInterval, AvoidOptions, RouteApi

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.15
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 8 - "MapStyleTweaks"
Cohesion: 0.36
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 10 - "GeoPoint"
Cohesion: 0.09
Nodes (7): Cache, CurveProfile, Curve, Match, NavigationEngine, Sign, NavigationEngineTest

### Community 12 - "Android Auto App"
Cohesion: 0.05
Nodes (6): carDistance(), CarIcons, distanceText(), MotoCarAppService, MotoCarSession, plural()

### Community 13 - "MotoTheme.kt"
Cohesion: 0.12
Nodes (5): ChamferShape, CockpitMode, CockpitShape, cockpitTypography(), ThemeState

### Community 16 - "GeoPoint"
Cohesion: 0.23
Nodes (3): rideCurviness(), Geo, GeoPoint

### Community 17 - "Extras.kt"
Cohesion: 0.11
Nodes (8): curveSummaryShort(), fuelErrorText(), geometryOnRoute(), samplePointsAlong(), TrafficIncident, TrafficService, Item, NdwHazards

### Community 18 - "GmNavigationOverlay"
Cohesion: 0.06
Nodes (42): ClassicManeuverCard(), ClassicNavigationOverlay(), AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge() (+34 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 22 - "PoiPanel"
Cohesion: 0.18
Nodes (19): CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider() (+11 more)

### Community 25 - "SearchScreen"
Cohesion: 0.22
Nodes (20): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen() (+12 more)

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.20
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Net.kt"
Cohesion: 0.17
Nodes (3): await(), Callback, Net

### Community 38 - "CurveStrip.kt"
Cohesion: 0.09
Nodes (4): ClassicColors, CurveLayout, normalizeShape(), ShapeNorm

### Community 39 - "NavSessionInstrumentedTest.kt"
Cohesion: 0.05
Nodes (6): ExampleInstrumentedTest, NavSessionInstrumentedTest, AppIcon, laneHint(), LaneHintTest, NdwHazardsTest

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 41 - "Cockpit.kt"
Cohesion: 0.11
Nodes (6): curvySegments(), rideCurveCount(), RideShare, Gpx, Key, RouteCalcCache

### Community 43 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 44 - "Features.kt"
Cohesion: 0.06
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 47 - "CameraSearch"
Cohesion: 0.27
Nodes (4): Box, Cache, CameraSearch, Result

### Community 48 - "CarHud.kt"
Cohesion: 0.19
Nodes (7): CarCurveCard, CarPalette, CarTopCard, CarTripPanel, ShapeView, SpeedGaugeView, TurnRingView

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "CarHudExtras.kt"
Cohesion: 0.10
Nodes (9): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, LaneView (+1 more)

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "MapScreen"
Cohesion: 0.15
Nodes (25): CockpitCardRow(), DirectionsTop(), simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton() (+17 more)

### Community 80 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 83 - "RouteResult"
Cohesion: 0.34
Nodes (5): FuelSearch, FuelStation, RouteResult, AltOffer, State

### Community 88 - ".remember"
Cohesion: 0.15
Nodes (12): CockpitStartButton(), CategoryChips(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HScrollRow() (+4 more)

### Community 90 - "Screen"
Cohesion: 0.12
Nodes (12): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+4 more)

### Community 100 - "Place"
Cohesion: 0.22
Nodes (3): PlaceSearch, Place, CombinedSearch

### Community 196 - "DirectionsSheet"
Cohesion: 0.21
Nodes (6): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), WeatherPoint, WeatherService

### Community 198 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 199 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

### Community 205 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 206 - "amberScheme"
Cohesion: 0.29
Nodes (4): amberScheme(), Cockpit, CockpitPalette, MotoTheme()

## Knowledge Gaps
- **47 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 433 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **179 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `AppStorage`, `MapMathTest`, `Compose Map Screen`, `RouteResult`, `SmoothFollower.kt`, `MapStyleTweaks`, `NavSession`, `GeoPoint`, `Extras.kt`, `GmNavigationOverlay`, `PoiPanel`, `SearchScreen`, `CarMapRenderer`, `NavSession.kt`, `NavSessionInstrumentedTest.kt`, `Cockpit.kt`, `OfflineMapsController`, `Features.kt`, `DirectionsSheet`, `DrawerItem`, `CameraPlacementTest`, `FuelStrip`, `SpeedCamera`, `.build`, `CarMapRenderer.kt`, `.remember`, `RouteGradient`, `.addAppLayers`, `.onCreate`, `CameraTile.kt`, `RouteBubbles.kt`, `Place`, `NetworkCallback`?**
  _High betweenness centrality (0.185) - this node is a cross-community bridge._
- **Are the 61 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 61 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapMathTest` be split into smaller, more focused modules?**
  _Cohesion score 0.06721311475409836 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `AppStorage`, `RouteResult`, `SmoothFollower.kt`, `NavSession`, `GeoPoint`, `Extras.kt`, `GmNavigationOverlay`, `CameraGeometryTest`, `PoiPanel`, `SearchScreen`, `CarMapRenderer`, `NavSession.kt`, `CurveStrip.kt`, `NavSessionInstrumentedTest.kt`, `Cockpit.kt`, `Features.kt`, `CarHud.kt`, `TomTomSearch.kt`, `MapScreen`, `RouteResult`, `SpeedCamera`, `.build`, `RouteBubbles.kt`, `Place`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Are the 12 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 12 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.0384180790960452 - nodes in this community are weakly interconnected._