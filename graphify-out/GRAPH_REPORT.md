# Graph Report - MapZ  (2026-12-07)

## Corpus Check
- 170 files · ~222,551 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3494 nodes · 9521 edges · 519 communities (87 shown, 432 thin omitted)
- Extraction: 92% EXTRACTED · 8% INFERRED · 0% AMBIGUOUS · INFERRED: 729 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `2f8f5d95`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SavedRoute
- RouteApiLogicTest
- CameraGeometryTest
- Compose Map Screen
- RouteResult
- Review Focus
- SmoothFollower.kt
- NavSession
- MapZ/app/CarMapRenderer.kt
- NavSessionInstrumentedTest
- NavigationEngine
- Android Auto App
- .nearRoute
- MapScreen
- MapZ/app/MapDrawer.kt
- NavForegroundService
- MapZ/app/Features.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- MapZ/app/CockpitFx.kt
- AppStorage
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- userErrorText
- .build
- Instruction
- CockpitManeuverIcons
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- OfflineMapsController
- PoiCategory
- MapZ/app/GmNav.kt
- EtaTracker
- SearchScreen
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- .finishedNearDestination
- MapZ/app/SmoothFollower.kt
- GmNavigationOverlay
- NetworkCallback
- CameraLogicTest
- FreeDriveInfo.kt
- Composable
- RouteGradient
- Screen
- CarLogicTest
- motonav/app/Extras.kt
- motonav/app/Features.kt
- MapZ/app/Screens.kt
- Test
- .remember
- RouteResult
- MapZ/app/MainActivity.kt
- CarMapRenderer
- motonav/app/Cockpit.kt
- PoiPanel
- GeoPoint
- MapZ/app/NavForegroundService.kt
- GmNavigationOverlay
- CameraTile.kt
- RouteGradient
- timeunit
- cos
- .build
- SpeechQueue
- NavigationEngine
- MapZ/app/MotoTheme.kt
- .remember
- .select
- FailureKind
- CameraPlacementTest
- FollowerMath
- .build
- Composable
- Ride
- FollowMode
- MapScreen
- .update
- MotoCarSession
- SmoothFollower
- MapZ/app/NavText.kt
- ClassicNavigationOverlay
- .collection
- Gpx
- CarPalette
- GeoPoint
- NavForegroundService
- Screen
- CarHazardPill
- OffRouteDetectorTest
- SpeedFilter
- CameraKind
- .init
- MotoCarSession
- CockpitManeuverIcons
- MapZ/app/CarMapRenderer.kt
- LaneView
- Gpx
- Theme.kt
- MapZ/app/Cockpit.kt
- .item
- ListOfflineRegionsCallback
- .createMap
- .pick
- OfflineRegion
- GeoPoint
- MapZ/app/RouteBubbles.kt
- MapZ/app/CockpitMarker.kt
- MapStyleTweaks
- .select
- MapZ/app/MapMath.kt
- CurveSeries
- MapStyleTweaks
- motonav/app/OfflineMaps.kt
- BeaconPlacement
- PressScaleNode
- Key
- MapLayers
- cockpitPanelShape
- .abortJob
- OfflineRegionDeleteCallback
- ListOfflineRegionsCallback
- .onLoaded
- NavigationEngine
- README.md
- Key
- CockpitMarker
- AppIcon
- CurveStrip
- .search
- CockpitEmptyState
- ChamferDrawable
- SearchPurpose
- SearchPurpose
- NavigationOverlay
- .iconAngleDeg
- .start
- ShapeView
- .search
- motonav/app/MapDialogs.kt
- CockpitManeuverIcon

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 121 edges
2. `CarMapRenderer` - 101 edges
3. `GeoPoint` - 74 edges
4. `NavSession` - 71 edges
5. `GeoPoint` - 69 edges
6. `MapScreen()` - 63 edges
7. `MapScreen()` - 59 edges
8. `RouteResult` - 53 edges
9. `NavigationEngine` - 50 edges
10. `AppStorage` - 43 edges

## Surprising Connections (you probably didn't know these)
- `NavForegroundService` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavForegroundService.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `CarSearchScreen` --references--> `Job`  [EXTRACTED]
  com/motonav/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavSession` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavSession.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  com/motonav/app/MapScreen.kt → com/motonav/app/Features.kt
- `CarMapRenderer` --calls--> `BeaconPlacement`  [INFERRED]
  app/src/main/java/com/MapZ/app/CarMapRenderer.kt → app/src/main/java/com/MapZ/app/BeaconPlacement.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (519 total, 432 thin omitted)

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "Compose Map Screen"
Cohesion: 0.05
Nodes (4): KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions()

### Community 4 - "RouteResult"
Cohesion: 0.11
Nodes (9): RouteResult, SpeedInterval, AvoidOptions, RouteApi, RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT (+1 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (5): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession, State

### Community 12 - "Android Auto App"
Cohesion: 0.06
Nodes (8): CarNavigationSync, CarTripBuilder, carDistance(), CarIcons, durationDistanceText(), plural(), carDistance(), distanceText()

### Community 13 - ".nearRoute"
Cohesion: 0.27
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - "MapScreen"
Cohesion: 0.11
Nodes (29): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+21 more)

### Community 16 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.09
Nodes (12): CockpitManeuverIcon(), DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), enterMotion(), MotionTokens, SplashIntro() (+4 more)

### Community 18 - "MapZ/app/Features.kt"
Cohesion: 0.14
Nodes (13): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast() (+5 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.15
Nodes (6): RecentTiles(), AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.09
Nodes (19): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+11 more)

### Community 26 - "AppStorage"
Cohesion: 0.17
Nodes (4): RecentTiles(), placeKey(), AppStorage, Place

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.10
Nodes (8): await(), Callback, Net, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.14
Nodes (14): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+6 more)

### Community 38 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 39 - "CockpitManeuverIcons"
Cohesion: 0.27
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "PoiCategory"
Cohesion: 0.15
Nodes (9): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, SHOP, TOILET (+1 more)

### Community 45 - "MapZ/app/GmNav.kt"
Cohesion: 0.19
Nodes (5): ClassicColors, CurveLayout, ClassicColors, normalizeShape(), ShapeNorm

### Community 48 - "SearchScreen"
Cohesion: 0.25
Nodes (21): Box, OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), itemsUnique(), PlaceRow(), RecentPlacesScreen() (+13 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.10
Nodes (11): CarDims, carFont(), CarIdlePanel, CarStationPrompt, CarTopCard, TurnRingView, CarStatusBanner, CarLaneRow (+3 more)

### Community 80 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.14
Nodes (3): CameraReturn, PhoneZoom, navTilt()

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.16
Nodes (17): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+9 more)

### Community 84 - "CameraLogicTest"
Cohesion: 0.10
Nodes (4): RouteCompare, RouteSlices, ZoomFilter, CameraLogicTest

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.14
Nodes (7): PlaceCandidate, RoadCandidate, RoadPicker, readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel(), FreeDriveInfoTest

### Community 88 - "Composable"
Cohesion: 0.08
Nodes (23): basePoiKind(), DirectionsSheet(), CategoryChips(), MapScreen(), motionEnter(), motionExit(), motionResize(), BottomPanel() (+15 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.08
Nodes (11): CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight, CarStatusPicker, FrameMotionGate (+3 more)

### Community 94 - "motonav/app/Extras.kt"
Cohesion: 0.11
Nodes (13): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText(), geometryOnRoute() (+5 more)

### Community 95 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 98 - "Test"
Cohesion: 0.13
Nodes (9): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), ExampleUnitTest (+1 more)

### Community 99 - ".remember"
Cohesion: 0.22
Nodes (17): simplifyShape(), AltRouteCard(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton(), FeatureTopBar() (+9 more)

### Community 101 - "RouteResult"
Cohesion: 0.16
Nodes (8): curveSummaryShort(), FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), TrafficService, WeatherPoint, WeatherService

### Community 102 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 109 - "motonav/app/Cockpit.kt"
Cohesion: 0.23
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 196 - "PoiPanel"
Cohesion: 0.12
Nodes (21): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+13 more)

### Community 197 - "GeoPoint"
Cohesion: 0.15
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.08
Nodes (5): CarAlert, CarHostAlerts, FreeDriveLimitSource, trailGpx(), Job

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (32): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+24 more)

### Community 204 - "timeunit"
Cohesion: 0.15
Nodes (3): PlaceSearch, Net, PlaceSearch

### Community 205 - "cos"
Cohesion: 0.05
Nodes (9): Cache, CurvePoint, CurveProfile, ManeuverIcons, AppIcon, Cache, CurveProfile, ManeuverIcons (+1 more)

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.12
Nodes (8): FuelSearch, FuelStation, Curve, Geo, GeoPoint, Match, NavigationEngine, RouteBubbles

### Community 209 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.11
Nodes (10): amberScheme(), Cockpit, CockpitMode, CockpitPalette, cockpitTypography(), MotoTheme(), ThemeState, variableFamily() (+2 more)

### Community 210 - ".remember"
Cohesion: 0.26
Nodes (3): Cache, CameraSearch, Result

### Community 211 - ".select"
Cohesion: 0.20
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 214 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 218 - ".build"
Cohesion: 0.15
Nodes (11): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, SearchCallback (+3 more)

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 221 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 222 - "MapScreen"
Cohesion: 0.17
Nodes (20): simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen(), RidesScreen() (+12 more)

### Community 224 - ".update"
Cohesion: 0.13
Nodes (3): ActiveNav, AppSettings, Waypoint

### Community 226 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 227 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 229 - "ClassicNavigationOverlay"
Cohesion: 0.21
Nodes (7): ClassicManeuverCard(), ClassicNavigationOverlay(), NavExtras, NavStatusBanners(), NorthToggleButton(), SkipStopChip(), StatusPill()

### Community 233 - "CarPalette"
Cohesion: 0.20
Nodes (7): CarCurveCard, CarPalette, carPanel(), carPanelBackground(), CarTripPanel, SpeedGaugeView, CarAltOfferCard

### Community 234 - "GeoPoint"
Cohesion: 0.15
Nodes (5): GeoTarget, GeoUri, PendingGeo, GeoPoint, GeoUriTest

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "CarHazardPill"
Cohesion: 0.23
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 241 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

### Community 244 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 248 - "LaneView"
Cohesion: 0.13
Nodes (11): LaneView, Lane, laneHint(), laneHintOrAny(), drawLaneArrow(), LaneRow(), Head, LaneArrowShape (+3 more)

### Community 252 - "MapZ/app/Cockpit.kt"
Cohesion: 0.29
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 262 - "GeoPoint"
Cohesion: 0.13
Nodes (3): AltOffer, State, TripSummary

### Community 266 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 267 - ".select"
Cohesion: 0.80
Nodes (3): TrafficIncident, Item, NdwHazards

### Community 269 - "MapZ/app/MapMath.kt"
Cohesion: 0.11
Nodes (5): MapHelpers, ZoomHysteresis, MapHelpers, routeWidth(), ZoomHysteresis

### Community 272 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 273 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.23
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 283 - "cockpitPanelShape"
Cohesion: 0.31
Nodes (5): DirectionsTop(), ChamferShape, cockpitPanelShape(), cockpitRoundShape(), CockpitShape

### Community 293 - ".onLoaded"
Cohesion: 0.36
Nodes (3): Group, Info, OfflineArea

### Community 298 - "NavigationEngine"
Cohesion: 0.09
Nodes (11): Curve, Geo, Match, NavProgress, OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN (+3 more)

### Community 316 - "CurveStrip"
Cohesion: 0.33
Nodes (4): CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 331 - "CockpitEmptyState"
Cohesion: 0.47
Nodes (3): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows()

### Community 473 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 476 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 485 - ".start"
Cohesion: 0.20
Nodes (3): Prepared, Remapped, Utterance

## Knowledge Gaps
- **93 isolated node(s):** `NONE`, `REROUTE`, `REROUTE_CERTAIN`, `DROPPED`, `INTERRUPT` (+88 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 724 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **432 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `.pick`, `GeoPoint`, `NavSessionInstrumentedTest`, `Android Auto App`, `NavForegroundService`, `VoiceGuide`, `AppStorage`, `NavigationEngine`, `EtaTracker`, `MapZ/app/NavForegroundService.kt`, `CarHud.kt`, `MapZ/app/MotoTheme.kt`, `.onFix`, `FreeDriveInfo.kt`, `Composable`, `.update`, `.start`, `CarPalette`, `CarHazardPill`, `SpeedFilter`, `.init`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `NavSession` (e.g. with `EtaTracker` and `OffRouteDetector`) actually correct?**
  _`NavSession` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `NONE`, `REROUTE`, `REROUTE_CERTAIN` to the rest of the system?**
  _93 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.05487269534679543 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `Composable` to `SavedRoute`, `Compose Map Screen`, `MapZ/app/CockpitMarker.kt`, `MapScreen`, `BeaconPlacement`, `AppStorage`, `userErrorText`, `Instruction`, `SunTimesTest`, `SearchScreen`, `PoiPanel`, `MapZ/app/NavForegroundService.kt`, `CameraTile.kt`, `.build`, `MapZ/app/SmoothFollower.kt`, `GmNavigationOverlay`, `NetworkCallback`, `CameraLogicTest`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `FollowerMath`, `FollowMode`, `NavigationOverlay`, `.update`, `Test`, `ClassicNavigationOverlay`, `MapZ/app/MainActivity.kt`, `.collection`, `GeoPoint`, `LaneView`, `.createMap`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `RouteResult` be split into smaller, more focused modules?**
  _Cohesion score 0.10823311748381129 - nodes in this community are weakly interconnected._