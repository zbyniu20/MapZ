# Graph Report - MapZ  (2026-12-01)

## Corpus Check
- 156 files · ~211,222 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)

## Summary
- 3291 nodes · 9231 edges · 465 communities (82 shown, 383 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 835 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `5fec1e24`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Place
- .remember
- CameraGeometryTest
- Compose Map Screen
- RouteResult
- Review Focus
- SmoothFollower.kt
- NavSession
- point
- NavSessionInstrumentedTest
- NavigationEngine
- Android Auto App
- MotoTheme.kt
- GmNavigationOverlay
- MapZ/app/NavForegroundService.kt
- MapMath.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- MapZ/app/CockpitFx.kt
- MapZ/app/RouteApi.kt
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- userErrorText
- .build
- MapZ/app/FeatureScreens.kt
- CockpitManeuverIcons
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- OfflineMapsController
- MapZ/app/Features.kt
- EtaTracker
- .parse
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- .finishedNearDestination
- PressScaleNode
- FuelStation
- DrawerItem
- CameraLogicTest
- Lane
- Composable
- RouteGradient
- Screen
- CarLogicTest
- MapZ/app/Extras.kt
- MapLayers.kt
- .addAppLayers
- Test
- Composable
- NetworkCallback
- MapZ/app/MainActivity.kt
- CarMapRenderer
- drawLaneArrow
- PoiPanel
- GeoPoint
- MapScreen
- GmNavigationOverlay
- Style
- GeoPoint
- RectF
- SpeechQueue
- NavigationEngine
- remember
- .build
- MapZ/app/NavigationEngine.kt
- .search
- .build
- Composable
- SearchScreen
- CockpitStartButton
- MotoCarSession
- MapZ/app/SmoothFollower.kt
- Gpx
- MapScreen
- ClassicNavigationOverlay
- motonav/app/Features.kt
- CameraPlacementTest
- CarHudExtras.kt
- OffRouteDetectorTest
- Composable
- MapZ/app/Cockpit.kt
- .init
- CockpitManeuverIcons
- CarNavSync.kt
- Instruction
- OfflineRegionStatus
- ListOfflineRegionsCallback
- MotoCarSession
- OfflineRegionDeleteCallback
- RouteGradient
- CameraTile.kt
- MapZ/app/RouteBubbles.kt
- CarHazardPill
- motonav/app/MapMath.kt
- State
- Modifier
- carPanelBackground
- Paint
- MapStyleTweaks
- motonav/app/Cockpit.kt
- FuelSearch
- Ride
- motonav/app/ManeuverIcons.kt
- MapStyleTweaks
- OfflineMapsController
- BeaconPlacement
- LaneView
- AppIcon
- RouteSlices
- AppIcon
- CurveStrip
- Key
- Canvas
- .search
- FollowMode
- FuelTile.kt
- .abortJob
- SearchPurpose
- RouteApiLogicTest
- MapDrawerContent
- WeatherPoint
- ListOfflineRegionsCallback
- .iconAngleDeg
- CameraKind
- OffRouteDecision
- .parse
- SearchCallback
- OfflineRegionDeleteCallback
- parseInstruction
- SpeedGauge
- README.md

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 121 edges
2. `GeoPoint` - 118 edges
3. `MapScreen()` - 90 edges
4. `CarMapRenderer` - 85 edges
5. `RouteResult` - 78 edges
6. `NavSession` - 71 edges
7. `GeoPoint` - 69 edges
8. `NavigationEngine` - 62 edges
9. `MapScreen()` - 59 edges
10. `RouteResult` - 53 edges

## Surprising Connections (you probably didn't know these)
- `ClassicNavigationOverlay()` --calls--> `CurveStrip()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/CurveStrip.kt
- `ClassicNavigationOverlay()` --calls--> `AltRouteCard()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/FeatureScreens.kt
- `ClassicNavigationOverlay()` --calls--> `LaneRow()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/FeatureScreens.kt
- `ClassicNavigationOverlay()` --calls--> `NavFitText()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/NavText.kt
- `ClassicNavigationOverlay()` --calls--> `formatDuration()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/Screens.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (465 total, 383 thin omitted)

### Community 0 - "Place"
Cohesion: 0.14
Nodes (8): placeKey(), routeKey(), ActiveNav, AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 1 - ".remember"
Cohesion: 0.21
Nodes (7): Box, Cache, CameraSearch, Result, KeepScreenOn(), rememberHourNow(), rememberMinuteNow()

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "Compose Map Screen"
Cohesion: 0.05
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 4 - "RouteResult"
Cohesion: 0.06
Nodes (22): samplePointsAlong(), TrafficIncident, TrafficService, RouteResult, SpeedInterval, Item, NdwHazards, AvoidOptions (+14 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (5): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession, AppSettings

### Community 10 - "NavigationEngine"
Cohesion: 0.09
Nodes (9): Cache, CurvePoint, CurveProfile, Curve, Geo, Match, NavigationEngine, routeOverlapShare() (+1 more)

### Community 12 - "Android Auto App"
Cohesion: 0.08
Nodes (6): carDistance(), distanceText(), MotoCarAppService, plural(), carDistance(), distanceText()

### Community 13 - "MotoTheme.kt"
Cohesion: 0.08
Nodes (11): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, CockpitShape, cockpitTypography(), MotoTheme() (+3 more)

### Community 16 - "GmNavigationOverlay"
Cohesion: 0.17
Nodes (19): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+11 more)

### Community 17 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.05
Nodes (3): NavForegroundService, NotifContent, NavForegroundService

### Community 18 - "MapMath.kt"
Cohesion: 0.24
Nodes (4): MapHelpers, routeWidth(), ZoomHysteresis, RequestStartupPermissions()

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.08
Nodes (13): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch, RecentTiles() (+5 more)

### Community 22 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.08
Nodes (14): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+6 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.09
Nodes (8): await(), Callback, Net, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest, Net

### Community 36 - ".build"
Cohesion: 0.16
Nodes (12): CarConfirmStopScreen, CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen (+4 more)

### Community 38 - "MapZ/app/FeatureScreens.kt"
Cohesion: 0.16
Nodes (9): ClassicColors, CurveLayout, CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm, ClassicColors, normalizeShape() (+1 more)

### Community 39 - "CockpitManeuverIcons"
Cohesion: 0.19
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "OfflineMapsController"
Cohesion: 0.21
Nodes (3): Group, Job, OfflineMapsController

### Community 44 - "MapZ/app/Features.kt"
Cohesion: 0.12
Nodes (16): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast() (+8 more)

### Community 48 - ".parse"
Cohesion: 0.15
Nodes (4): GeoTarget, GeoUri, PendingGeo, GeoUriTest

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "NavSession"
Cohesion: 0.10
Nodes (4): NavSession, Prepared, Remapped, Utterance

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.17
Nodes (11): CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), CarStationPrompt, CarTopCard (+3 more)

### Community 83 - "DrawerItem"
Cohesion: 0.70
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 84 - "CameraLogicTest"
Cohesion: 0.08
Nodes (7): Along, CameraReturn, FollowerMath, PhoneZoom, RouteCompare, ZoomFilter, CameraLogicTest

### Community 85 - "Lane"
Cohesion: 0.36
Nodes (4): Lane, laneHint(), laneJunctionZoom(), LaneHintTest

### Community 88 - "Composable"
Cohesion: 0.11
Nodes (23): CockpitCardRow(), CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), CategoryChips(), LibraryScreen() (+15 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.08
Nodes (13): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight (+5 more)

### Community 94 - "MapZ/app/Extras.kt"
Cohesion: 0.09
Nodes (15): curveSummaryShort(), geometryOnRoute(), CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort() (+7 more)

### Community 98 - "Test"
Cohesion: 0.15
Nodes (8): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.17
Nodes (15): AltRouteCard(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton(), FeatureTopBar(), LaneRow() (+7 more)

### Community 102 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 109 - "drawLaneArrow"
Cohesion: 0.52
Nodes (4): drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 196 - "PoiPanel"
Cohesion: 0.15
Nodes (18): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+10 more)

### Community 197 - "GeoPoint"
Cohesion: 0.14
Nodes (6): GeoPoint, RouteResult, SpeedInterval, AvoidOptions, RouteApi, RouteBubbles

### Community 198 - "MapScreen"
Cohesion: 0.15
Nodes (9): MapScreen(), Curviness, curvinessDots(), curvinessOf(), FuelStopConfirmDialog(), RecordingDoneDialog(), roadClassZoom(), variantLineColor() (+1 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.16
Nodes (25): ClassicManeuverCard(), ClassicNavigationOverlay(), CurvePoint, Lane, AltRouteCard(), LaneRow(), AltitudeChip(), CockpitTurnCard() (+17 more)

### Community 204 - "GeoPoint"
Cohesion: 0.12
Nodes (10): CurveSeries, PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch (+2 more)

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.12
Nodes (6): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine

### Community 209 - "remember"
Cohesion: 0.14
Nodes (5): NavFitText(), numberWithUnit(), rememberInBackground(), Cockpit, ThemeState

### Community 218 - ".build"
Cohesion: 0.20
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 219 - "Composable"
Cohesion: 0.19
Nodes (22): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RoundIcon(), SavedPlacesScreen() (+14 more)

### Community 220 - "SearchScreen"
Cohesion: 0.25
Nodes (21): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), itemsUnique(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+13 more)

### Community 222 - "CockpitStartButton"
Cohesion: 0.21
Nodes (19): RoundTripDialog(), RouteOptionsDialog(), CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow() (+11 more)

### Community 227 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.14
Nodes (4): navTilt(), FollowFrame, FrameGate, SmoothFollower

### Community 233 - "MapScreen"
Cohesion: 0.20
Nodes (17): durationDistanceText(), MapScreen(), durationDistanceText(), BottomPanel(), BrowseTop(), DirectionsSheet(), DirectionsTop(), FuelStrip() (+9 more)

### Community 234 - "ClassicNavigationOverlay"
Cohesion: 0.16
Nodes (9): ClassicManeuverCard(), ClassicNavigationOverlay(), NavExtras, NavStatusBanners(), NorthToggleButton(), SkipStopChip(), StatusPill(), NavProgress (+1 more)

### Community 235 - "motonav/app/Features.kt"
Cohesion: 0.16
Nodes (11): climbOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+3 more)

### Community 236 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 238 - "CarHudExtras.kt"
Cohesion: 0.13
Nodes (3): CarLaneRow, EdgeGlowView, LimitSignView

### Community 240 - "Composable"
Cohesion: 0.21
Nodes (14): CockpitCardRow(), simplifyShape(), BackButton(), CategoryChips(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen() (+6 more)

### Community 241 - "MapZ/app/Cockpit.kt"
Cohesion: 0.19
Nodes (6): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare, simplifyShape()

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.21
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 250 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 252 - "ListOfflineRegionsCallback"
Cohesion: 0.23
Nodes (4): Info, OfflineArea, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 253 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 260 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 261 - "motonav/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 263 - "Modifier"
Cohesion: 0.23
Nodes (7): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing()

### Community 264 - "carPanelBackground"
Cohesion: 0.20
Nodes (3): carPanelBackground(), ChamferDrawable, CarAltOfferCard

### Community 266 - "MapStyleTweaks"
Cohesion: 0.33
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 268 - "motonav/app/Cockpit.kt"
Cohesion: 0.29
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 270 - "Ride"
Cohesion: 0.38
Nodes (3): Ride, RidePoint, RideStore

### Community 272 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 273 - "OfflineMapsController"
Cohesion: 0.27
Nodes (3): OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 279 - "CurveStrip"
Cohesion: 0.29
Nodes (3): CurveSeries, CurveStrip(), RecSpeedBadge()

### Community 283 - "FollowMode"
Cohesion: 0.33
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 287 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 289 - "MapDrawerContent"
Cohesion: 0.47
Nodes (3): DrawerItem(), MapDrawerContent(), MapZMark()

### Community 294 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

### Community 295 - "OffRouteDecision"
Cohesion: 0.50
Nodes (4): OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN

### Community 299 - "parseInstruction"
Cohesion: 0.67
Nodes (3): InstructionParts, parseInstruction(), splitInstruction()

## Knowledge Gaps
- **89 isolated node(s):** `OFF`, `NORTH_UP`, `HEADING`, `CAMERA`, `WARNING` (+84 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 661 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **383 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `GeoPoint` connect `GeoPoint` to `CameraTile.kt`, `Place`, `CameraGeometryTest`, `MapZ/app/RouteBubbles.kt`, `RouteResult`, `State`, `SmoothFollower.kt`, `NavSessionInstrumentedTest`, `NavigationEngine`, `BeaconPlacement`, `MapMath.kt`, `RouteSlices`, `Canvas`, `.search`, `CarMapRenderer`, `.onFix`, `RouteApiLogicTest`, `MapZ/app/FeatureScreens.kt`, `.parse`, `MapZ/app/Features.kt`, `.parse`, `NavSession`, `PoiPanel`, `MapScreen`, `Style`, `FuelStation`, `CameraLogicTest`, `.build`, `MapZ/app/NavigationEngine.kt`, `SearchScreen`, `MapZ/app/Extras.kt`, `.update`, `Composable`, `Gpx`, `OffRouteDetectorTest`, `MapZ/app/Cockpit.kt`?**
  _High betweenness centrality (0.114) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `NavSession` (e.g. with `EtaTracker` and `AnnouncementPlanner`) actually correct?**
  _`NavSession` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OFF`, `NORTH_UP`, `HEADING` to the rest of the system?**
  _89 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.13510520487264674 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `CameraTile.kt`, `.remember`, `Compose Map Screen`, `motonav/app/MapMath.kt`, `SmoothFollower.kt`, `motonav/app/Cockpit.kt`, `GmNavigationOverlay`, `OfflineMapsController`, `BeaconPlacement`, `MapMath.kt`, `RouteSlices`, `AppStorage`, `FuelTile.kt`, `MapDrawerContent`, `userErrorText`, `SunTimesTest`, `.parse`, `NavSession`, `PoiPanel`, `Style`, `GeoPoint`, `CameraLogicTest`, `.build`, `Lane`, `Composable`, `Composable`, `CockpitStartButton`, `.addAppLayers`, `Test`, `MapZ/app/SmoothFollower.kt`, `NetworkCallback`, `MapZ/app/MainActivity.kt`, `MapScreen`, `ClassicNavigationOverlay`, `CameraPlacementTest`, `Composable`, `Instruction`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Are the 21 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 21 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.04528158295281583 - nodes in this community are weakly interconnected._