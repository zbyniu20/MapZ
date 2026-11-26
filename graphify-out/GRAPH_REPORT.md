# Graph Report - MapZ  (2026-11-26)

## Corpus Check
- 89 files · ~112,346 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)
- WARNING: 41 of 146 files seen (28%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1866 nodes · 5173 edges · 244 communities (46 shown, 198 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 489 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `bbc91755`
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
- Extras.kt
- CarMapRenderer
- CockpitManeuverIcons
- GmNav (default nav skin)
- userErrorText
- .build
- MapMath.kt
- CurveStrip.kt
- GeoPoint
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SplashIntro.kt
- OfflineMapsController
- Features.kt
- Canvas
- Modifier
- Build & Test Guidance
- CarPalette
- MapScreen
- steps
- CarHud.kt
- NavTuning.kt
- .build
- SearchScreen
- CockpitFx.kt
- NavigationEngine.kt
- PoiPanel
- RouteGradient
- Screen
- GmNav.kt
- MotoCarSession
- MapLayers.kt
- .onCreate
- NavText.kt
- Test
- DirectionsSheet
- CameraSearch
- CarHazardPill
- MainActivity.kt
- ExampleUnitTest.kt
- NavForegroundService.kt
- DefaultLifecycleObserver
- FuelStation
- Key
- .build
- RouteBubbles.kt
- SearchPurpose
- LaneArrowShape
- .build
- SearchCallback
- NetworkCallback
- ClassicNavigationOverlay
- ExampleInstrumentedTest.kt
- CurveStrip

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 121 edges
2. `GeoPoint` - 87 edges
3. `NavSession` - 86 edges
4. `RouteResult` - 65 edges
5. `CarMapRenderer` - 63 edges
6. `NavigationEngine` - 55 edges
7. `Place` - 45 edges
8. `AppStorage` - 42 edges
9. `NavigationEngineTest` - 34 edges
10. `RouteApi` - 29 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt
- `ClassicNavigationOverlay()` --calls--> `CurveStrip()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → app/src/main/java/com/MapZ/app/CurveStrip.kt
- `ClassicNavigationOverlay()` --calls--> `AltitudeChip()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → app/src/main/java/com/MapZ/app/GmNav.kt
- `ClassicNavigationOverlay()` --calls--> `GmOutlinedCircle()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → app/src/main/java/com/MapZ/app/GmNav.kt
- `ClassicNavigationOverlay()` --calls--> `GmRoundButton()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → app/src/main/java/com/MapZ/app/GmNav.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (244 total, 198 thin omitted)

### Community 0 - "Place"
Cohesion: 0.09
Nodes (7): Gpx, PlaceSearch, AppStorage, Place, SavedRoute, Waypoint, CombinedSearch

### Community 1 - "CarRoutePreviewScreen"
Cohesion: 0.25
Nodes (8): CarAddStationScreen, CarDestinationScreen, CarFavoritesScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, listLimit(), plural(), SafeScreen

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "RouteResult"
Cohesion: 0.17
Nodes (5): overpass(), RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.15
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 8 - "MapStyleTweaks.kt"
Cohesion: 0.27
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 9 - "NavSession"
Cohesion: 0.06
Nodes (4): NavSessionInstrumentedTest, AltOffer, NavSession, AppSettings

### Community 10 - "GeoPoint"
Cohesion: 0.13
Nodes (4): Curve, Match, NavigationEngine, NavigationEngineTest

### Community 13 - "MotoTheme.kt"
Cohesion: 0.10
Nodes (10): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, MotoTheme() (+2 more)

### Community 14 - "PoiCategory"
Cohesion: 0.19
Nodes (11): CockpitStartButton(), CategoryChips(), SaveRouteDialog(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar() (+3 more)

### Community 17 - "Cockpit.kt"
Cohesion: 0.29
Nodes (3): curvySegments(), rideCurveCount(), RideShare

### Community 18 - "GmNavigationOverlay"
Cohesion: 0.24
Nodes (18): turnSide(), AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton() (+10 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 22 - "Composable"
Cohesion: 0.27
Nodes (12): simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton(), FeatureTopBar(), RideDetailScreen() (+4 more)

### Community 25 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 26 - "Extras.kt"
Cohesion: 0.08
Nodes (9): curveSummaryShort(), fuelErrorText(), geometryOnRoute(), samplePointsAlong(), TrafficIncident, WeatherPoint, WeatherService, Item (+1 more)

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.18
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.10
Nodes (8): await(), Callback, Net, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.29
Nodes (3): CarIcons, CarLoopScreen, NavCarScreen

### Community 37 - "MapMath.kt"
Cohesion: 0.19
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 38 - "CurveStrip.kt"
Cohesion: 0.09
Nodes (3): CurveLayout, normalizeShape(), ShapeNorm

### Community 39 - "GeoPoint"
Cohesion: 0.13
Nodes (10): rideCurviness(), PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch (+2 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 44 - "Features.kt"
Cohesion: 0.10
Nodes (16): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpassFast() (+8 more)

### Community 48 - "Modifier"
Cohesion: 0.19
Nodes (9): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+1 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "CarPalette"
Cohesion: 0.14
Nodes (7): CarCurveCard, CarPalette, carPanelBackground(), CarTripPanel, ChamferDrawable, ShapeView, SpeedGaugeView

### Community 57 - "MapScreen"
Cohesion: 0.15
Nodes (13): RecentTiles(), FuelStrip(), DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), MapScreen(), KeepScreenOn() (+5 more)

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.21
Nodes (4): CarTopCard, TurnRingView, CarLaneRow, LimitSignView

### Community 82 - "SearchScreen"
Cohesion: 0.22
Nodes (20): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen() (+12 more)

### Community 84 - "NavigationEngine.kt"
Cohesion: 0.06
Nodes (7): AppIcon, laneHint(), Sign, SunTimes, LaneHintTest, NdwHazardsTest, SunTimesTest

### Community 88 - "PoiPanel"
Cohesion: 0.18
Nodes (19): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+11 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 95 - "MapLayers.kt"
Cohesion: 0.18
Nodes (3): curvyColor(), CockpitMarker, MapLayers

### Community 97 - "NavText.kt"
Cohesion: 0.23
Nodes (3): cockpitTypography(), NavFitText(), numberWithUnit()

### Community 98 - "Test"
Cohesion: 0.05
Nodes (16): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), EtaTracker, InstructionParts, parseInstruction(), rampKind(), splitInstruction() (+8 more)

### Community 99 - "DirectionsSheet"
Cohesion: 0.24
Nodes (10): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), LibraryScreen(), durationDistanceText(), formatDuration() (+2 more)

### Community 100 - "CameraSearch"
Cohesion: 0.13
Nodes (10): CameraTile, Box, Cache, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch (+2 more)

### Community 101 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 203 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 208 - "LaneArrowShape"
Cohesion: 0.52
Nodes (4): drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 245 - "ClassicNavigationOverlay"
Cohesion: 0.23
Nodes (11): ClassicManeuverCard(), ClassicNavigationOverlay(), CurvePoint, CurveSeries, Lane, laneHintOrAny(), AltRouteCard(), LaneRow() (+3 more)

## Knowledge Gaps
- **47 isolated node(s):** `CAMERA`, `WARNING`, `DOT`, `FUEL`, `FOOD` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 454 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **198 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `Place`, `Compose Map Screen`, `RouteResult`, `SmoothFollower.kt`, `MapStyleTweaks.kt`, `NavSession`, `PoiCategory`, `GmNavigationOverlay`, `FuelTile.kt`, `Composable`, `CameraPlacementTest`, `Extras.kt`, `CarMapRenderer`, `userErrorText`, `MapMath.kt`, `GeoPoint`, `OfflineMapsController`, `Features.kt`, `Key`, `RouteBubbles.kt`, `SearchScreen`, `NavigationEngine.kt`, `.build`, `CarMapRenderer.kt`, `PoiPanel`, `RouteGradient`, `MapLayers.kt`, `.onCreate`, `Test`, `DirectionsSheet`, `CameraSearch`, `NetworkCallback`, `ClassicNavigationOverlay`?**
  _High betweenness centrality (0.181) - this node is a cross-community bridge._
- **Are the 63 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `beaconDistanceRounded()`) actually correct?**
  _`MapScreen()` has 63 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CAMERA`, `WARNING`, `DOT` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.0853302162478083 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `NavSession` to `Place`, `Test`, `.build`, `CarHazardPill`, `RouteResult`, `GeoPoint`, `MainActivity.kt`, `CarHud.kt`, `GeoPoint`, `OfflineMapsController`, `NavForegroundService.kt`, `AnnouncementPlanner`, `VoiceGuide`, `.build`, `ClassicNavigationOverlay`, `CarPalette`, `CarMapRenderer`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Are the 12 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 12 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.040726817042606514 - nodes in this community are weakly interconnected._