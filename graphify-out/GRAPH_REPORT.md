# Graph Report - MapZ  (2026-11-30)

## Corpus Check
- 93 files · ~118,910 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)
- WARNING: 41 of 150 files seen (27%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1964 nodes · 5439 edges · 259 communities (49 shown, 210 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 507 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b35ffb67`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- .remember
- CameraGeometryTest
- RouteResult
- Review Focus
- SmoothFollower.kt
- NavSession
- NavigationEngine
- Android Auto App
- MotoTheme.kt
- PoiCategory
- GmNavigationOverlay
- NavSessionInstrumentedTest
- CockpitManeuverIcons
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- SearchScreen
- CockpitFx.kt
- NavForegroundService.kt
- RouteApi.kt
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- userErrorText
- .build
- GmNav.kt
- Cockpit.kt
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- OfflineMapsController
- Features.kt
- EtaTracker
- CarHud.kt
- Build & Test Guidance
- carFont
- ExampleInstrumentedTest.kt
- steps
- CarPalette
- .finishedNearDestination
- PressScaleNode
- FuelStation
- DrawerItem
- NavigationEngine.kt
- MapScreenEffects.kt
- Composable
- RouteGradient
- Screen
- Extras.kt
- MapLayers.kt
- ChamferDrawable
- Test
- Composable
- OfflineMaps.kt
- CarHazardPill
- MainActivity.kt
- drawLaneArrow
- PoiPanel
- MapStyleTweaks
- GeoPoint
- Waypoint
- NetworkCallback
- ClassicNavigationOverlay
- ManeuverIcons
- .build
- SearchPurpose
- NavText.kt
- .build
- .updateBeacon
- CarSearchScreen
- Key
- AppIcons.kt
- .onCreate
- MotoCarSession
- .onLoaded
- .item
- DefaultLifecycleObserver
- Gpx
- laneHint
- LaneView
- .init
- CurveStrip
- Ride
- ListOfflineRegionsCallback
- FuelStrip
- OfflineRegionDeleteCallback

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 128 edges
2. `NavSession` - 92 edges
3. `GeoPoint` - 92 edges
4. `CarMapRenderer` - 71 edges
5. `RouteResult` - 67 edges
6. `NavigationEngine` - 55 edges
7. `Place` - 46 edges
8. `AppStorage` - 44 edges
9. `NavigationEngineTest` - 34 edges
10. `RouteApi` - 29 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt
- `DirectionsTop()` --calls--> `Box`  [INFERRED]
  app/src/main/java/com/MapZ/app/DirectionsSheet.kt → app/src/main/java/com/MapZ/app/Extras.kt
- `MapScreen()` --calls--> `Box`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Extras.kt
- `RoundIcon()` --calls--> `Box`  [INFERRED]
  app/src/main/java/com/MapZ/app/Screens.kt → app/src/main/java/com/MapZ/app/Extras.kt
- `SavedPlacesScreen()` --calls--> `Box`  [INFERRED]
  app/src/main/java/com/MapZ/app/Screens.kt → app/src/main/java/com/MapZ/app/Extras.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (259 total, 210 thin omitted)

### Community 0 - "Place"
Cohesion: 0.11
Nodes (9): placeKey(), routeKey(), ActiveNav, AppSettings, AppStorage, Place, SavedRoute, Waypoint (+1 more)

### Community 1 - ".remember"
Cohesion: 0.28
Nodes (4): Box, Cache, CameraSearch, Result

### Community 2 - "CameraGeometryTest"
Cohesion: 0.12
Nodes (6): CameraGeometry, Nearest, Box, CameraPlacement, CameraGeometryTest, CameraPlacementTest

### Community 4 - "RouteResult"
Cohesion: 0.18
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.17
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 9 - "NavSession"
Cohesion: 0.13
Nodes (3): TrafficIncident, AltOffer, NavSession

### Community 10 - "NavigationEngine"
Cohesion: 0.11
Nodes (6): Cache, CurveProfile, Curve, Match, NavigationEngine, NavigationEngineTest

### Community 13 - "MotoTheme.kt"
Cohesion: 0.09
Nodes (11): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography() (+3 more)

### Community 14 - "PoiCategory"
Cohesion: 0.19
Nodes (7): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch

### Community 16 - "GmNavigationOverlay"
Cohesion: 0.24
Nodes (18): turnSide(), AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton() (+10 more)

### Community 18 - "CockpitManeuverIcons"
Cohesion: 0.19
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 19 - "VoiceGuide"
Cohesion: 0.11
Nodes (3): SpeechOut, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "SearchScreen"
Cohesion: 0.25
Nodes (21): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), itemsUnique(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+13 more)

### Community 22 - "CockpitFx.kt"
Cohesion: 0.08
Nodes (13): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+5 more)

### Community 26 - "RouteApi.kt"
Cohesion: 0.11
Nodes (4): Item, NdwHazards, PlaceSearch, TomTomSearch

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.11
Nodes (7): await(), Callback, Net, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.21
Nodes (9): CarDestinationScreen, CarFavoritesScreen, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, distanceText(), listLimit(), plural() (+1 more)

### Community 38 - "GmNav.kt"
Cohesion: 0.12
Nodes (4): ClassicColors, CurveLayout, normalizeShape(), ShapeNorm

### Community 39 - "Cockpit.kt"
Cohesion: 0.06
Nodes (13): CameraTile, MapFonts, curvySegments(), rideCurveCount(), RideShare, CameraKind, FIXED, SECTION_END (+5 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "Features.kt"
Cohesion: 0.11
Nodes (14): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+6 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "carFont"
Cohesion: 0.31
Nodes (4): carFont(), CarStationPrompt, CarTopCard, LimitSignView

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarPalette"
Cohesion: 0.16
Nodes (7): CarCurveCard, CarIdlePanel, CarPalette, CarTripPanel, ShapeView, SpeedGaugeView, TurnRingView

### Community 83 - "DrawerItem"
Cohesion: 0.70
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 85 - "MapScreenEffects.kt"
Cohesion: 0.08
Nodes (7): MapHelpers, ZoomHysteresis, KeepScreenOn(), laneJunctionZoom(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions()

### Community 88 - "Composable"
Cohesion: 0.12
Nodes (14): CategoryChips(), SaveRouteDialog(), MapScreen(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar() (+6 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 94 - "Extras.kt"
Cohesion: 0.13
Nodes (6): curveSummaryShort(), fuelErrorText(), geometryOnRoute(), samplePointsAlong(), WeatherPoint, WeatherService

### Community 95 - "MapLayers.kt"
Cohesion: 0.20
Nodes (4): curvyColor(), CockpitMarker, MapLayers, routeWidth()

### Community 97 - "ChamferDrawable"
Cohesion: 0.29
Nodes (3): carPanel(), carPanelBackground(), ChamferDrawable

### Community 98 - "Test"
Cohesion: 0.15
Nodes (8): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.13
Nodes (25): CockpitCardRow(), CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), simplifyShape(), AltRouteCard() (+17 more)

### Community 101 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 109 - "drawLaneArrow"
Cohesion: 0.52
Nodes (4): drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 196 - "PoiPanel"
Cohesion: 0.15
Nodes (20): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+12 more)

### Community 198 - "MapStyleTweaks"
Cohesion: 0.24
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 199 - "GeoPoint"
Cohesion: 0.19
Nodes (4): BeaconPlacement, rideCurviness(), Geo, GeoPoint

### Community 204 - "ClassicNavigationOverlay"
Cohesion: 0.27
Nodes (10): ClassicManeuverCard(), ClassicNavigationOverlay(), CurvePoint, CurveSeries, Lane, laneHintOrAny(), LaneRow(), NavProgress (+2 more)

### Community 206 - ".build"
Cohesion: 0.29
Nodes (3): CarFuelScreen, CarIcons, NavCarScreen

### Community 208 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 214 - ".updateBeacon"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 222 - ".onLoaded"
Cohesion: 0.31
Nodes (3): Group, Info, OfflineArea

### Community 238 - "LaneView"
Cohesion: 0.23
Nodes (3): CarLaneRow, EdgeGlowView, LaneView

### Community 250 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

## Knowledge Gaps
- **47 isolated node(s):** `FIXED`, `SECTION_START`, `SECTION_END`, `FUEL`, `FOOD` (+42 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 477 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **210 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `Composable` to `Place`, `.remember`, `CameraGeometryTest`, `Compose Map Screen`, `RouteResult`, `SmoothFollower.kt`, `CarMapRenderer.kt`, `NavSession`, `PoiCategory`, `GmNavigationOverlay`, `NavSessionInstrumentedTest`, `SearchScreen`, `CarMapRenderer`, `userErrorText`, `Cockpit.kt`, `SunTimesTest`, `OfflineMapsController`, `Features.kt`, `PoiPanel`, `MapStyleTweaks`, `GeoPoint`, `Waypoint`, `NetworkCallback`, `ClassicNavigationOverlay`, `ManeuverIcons`, `DrawerItem`, `.build`, `.updateBeacon`, `MapScreenEffects.kt`, `RouteGradient`, `Key`, `.onCreate`, `Extras.kt`, `MapLayers.kt`, `Test`, `Composable`, `Gpx`, `.updateGps`, `Ride`, `FuelStrip`?**
  _High betweenness centrality (0.153) - this node is a cross-community bridge._
- **Are the 66 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `BeaconPlacement`) actually correct?**
  _`MapScreen()` has 66 INFERRED edges - model-reasoned connections that need verification._
- **What connects `FIXED`, `SECTION_START`, `SECTION_END` to the rest of the system?**
  _47 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.11183673469387755 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `Place`, `CameraGeometryTest`, `RouteResult`, `SmoothFollower.kt`, `NavSession`, `NavigationEngine`, `PoiCategory`, `NavSessionInstrumentedTest`, `SearchScreen`, `RouteApi.kt`, `CarMapRenderer`, `GmNav.kt`, `Cockpit.kt`, `Features.kt`, `PoiPanel`, `Waypoint`, `CarPalette`, `ClassicNavigationOverlay`, `FuelStation`, `NavigationEngine.kt`, `.build`, `MapScreenEffects.kt`, `Composable`, `Extras.kt`, `.item`, `Composable`, `Gpx`, `.handleLocation`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `NavSession` (e.g. with `EtaTracker` and `AnnouncementPlanner`) actually correct?**
  _`NavSession` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Should `CameraGeometryTest` be split into smaller, more focused modules?**
  _Cohesion score 0.11711711711711711 - nodes in this community are weakly interconnected._