# Graph Report - MapZ  (2026-12-01)

## Corpus Check
- 158 files · ~212,005 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)

## Summary
- 3322 nodes · 9251 edges · 494 communities (78 shown, 416 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 821 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4d72d0d7`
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
- NavSessionInstrumentedTest
- NavigationEngine
- Android Auto App
- Theme.kt
- GmNavigationOverlay
- NavForegroundService
- MapScreenEffects.kt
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
- GeoTarget
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- .finishedNearDestination
- PressScaleNode
- GeoPoint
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
- .onCreate
- CarMapRenderer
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
- .update
- MotoCarSession
- SmoothFollower
- Gpx
- NavForegroundService
- .parse
- motonav/app/Features.kt
- CameraPlacementTest
- CarHudExtras.kt
- OffRouteDetectorTest
- SpeedFilter
- MapZ/app/Cockpit.kt
- .init
- CockpitManeuverIcons
- CarNavSync.kt
- routeOverlapShare
- MainActivity
- Instruction
- OfflineRegionStatus
- ListOfflineRegionsCallback
- .item
- OfflineRegionDeleteCallback
- RouteGradient
- CameraTile.kt
- MapZ/app/RouteBubbles.kt
- CarHazardPill
- motonav/app/MapMath.kt
- .reroute
- MainActivity
- carPanelBackground
- MapStyleTweaks
- Screen
- motonav/app/Cockpit.kt
- FuelSearch
- motonav/app/ManeuverIcons.kt
- MapStyleTweaks
- OfflineMapsController
- BeaconPlacement
- FollowerMath
- AppIcon
- RouteSlices
- AppIcon
- Gpx
- Key
- Ride
- CurveProfile
- FollowMode
- FuelTile.kt
- .abortJob
- SearchPurpose
- MapZ/app/NavigationEngine.kt
- MapDrawerContent
- cockpitPanelShape
- ListOfflineRegionsCallback
- CameraLogic.kt
- .duplicatesOf
- CurveStrip
- FailureKind
- SearchCallback
- .select
- SearchPurpose
- ServerErrorKind
- README.md
- CockpitMarker
- samplePointsAlong
- .profile

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 121 edges
2. `GeoPoint` - 98 edges
3. `MapScreen()` - 90 edges
4. `CarMapRenderer` - 83 edges
5. `NavSession` - 71 edges
6. `GeoPoint` - 69 edges
7. `RouteResult` - 64 edges
8. `MapScreen()` - 59 edges
9. `NavigationEngine` - 57 edges
10. `RouteResult` - 53 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `AppStorage`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → com/motonav/app/Storage.kt
- `MapScreen()` --calls--> `Place`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → com/motonav/app/Storage.kt
- `MapScreen()` --calls--> `SavedRoute`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → com/motonav/app/Storage.kt
- `MapScreen()` --calls--> `Waypoint`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → com/motonav/app/Storage.kt
- `MapScreen()` --calls--> `OfflineMapsController`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → com/motonav/app/OfflineMaps.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (494 total, 416 thin omitted)

### Community 0 - "Place"
Cohesion: 0.10
Nodes (10): RecentTiles(), PlaceSearch, placeKey(), routeKey(), ActiveNav, AppStorage, Place, SavedRoute (+2 more)

### Community 1 - ".remember"
Cohesion: 0.27
Nodes (4): Box, Cache, CameraSearch, Result

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "RouteResult"
Cohesion: 0.11
Nodes (6): samplePointsAlong(), RouteResult, SpeedInterval, AvoidOptions, RouteApi, RouteServerException

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.16
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 7 - "NavSession"
Cohesion: 0.10
Nodes (6): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession, State, Waypoint

### Community 12 - "Android Auto App"
Cohesion: 0.06
Nodes (7): carDistance(), MotoCarAppService, carDistance(), distanceText(), MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 16 - "GmNavigationOverlay"
Cohesion: 0.09
Nodes (29): ClassicManeuverCard(), ClassicNavigationOverlay(), AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette (+21 more)

### Community 18 - "MapScreenEffects.kt"
Cohesion: 0.14
Nodes (6): MapHelpers, ZoomHysteresis, KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions()

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.15
Nodes (5): RecentTiles(), AppSettings, AppStorage, Place, SavedRoute

### Community 22 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.07
Nodes (20): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+12 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.10
Nodes (8): await(), Callback, Net, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.14
Nodes (13): CarConfirmStopScreen, CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen (+5 more)

### Community 38 - "MapZ/app/FeatureScreens.kt"
Cohesion: 0.16
Nodes (6): ClassicColors, CurveLayout, SplashIntro(), ClassicColors, normalizeShape(), ShapeNorm

### Community 39 - "CockpitManeuverIcons"
Cohesion: 0.19
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "MapZ/app/Features.kt"
Cohesion: 0.17
Nodes (12): climbOf(), Curviness, curvinessOf(), distToSegment(), LaneAssist, overpass(), overpassFast(), overpassHostLabel() (+4 more)

### Community 48 - "GeoTarget"
Cohesion: 0.22
Nodes (3): GeoTarget, GeoUri, PendingGeo

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.10
Nodes (14): CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground(), CarStationPrompt (+6 more)

### Community 82 - "GeoPoint"
Cohesion: 0.15
Nodes (9): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch, GeoPoint (+1 more)

### Community 83 - "DrawerItem"
Cohesion: 0.70
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 84 - "CameraLogicTest"
Cohesion: 0.13
Nodes (3): PhoneZoom, ZoomFilter, CameraLogicTest

### Community 85 - "Lane"
Cohesion: 0.30
Nodes (6): Lane, laneHint(), laneHintOrAny(), LaneRow(), laneJunctionZoom(), LaneHintTest

### Community 88 - "Composable"
Cohesion: 0.18
Nodes (11): CategoryChips(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HScrollRow(), ManeuverIcon() (+3 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.08
Nodes (13): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight (+5 more)

### Community 94 - "MapZ/app/Extras.kt"
Cohesion: 0.08
Nodes (16): curveSummaryShort(), geometryOnRoute(), TrafficService, WeatherPoint, WeatherService, CameraKind, FIXED, SECTION_END (+8 more)

### Community 98 - "Test"
Cohesion: 0.16
Nodes (8): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.14
Nodes (21): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsTop(), simplifyShape(), AltRouteCard(), BackButton(), dateText() (+13 more)

### Community 102 - ".onCreate"
Cohesion: 0.15
Nodes (4): FileSourceCallback, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 196 - "PoiPanel"
Cohesion: 0.15
Nodes (19): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+11 more)

### Community 197 - "GeoPoint"
Cohesion: 0.15
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "MapScreen"
Cohesion: 0.09
Nodes (32): MapScreen(), durationDistanceText(), curvyColor(), Curviness, curvinessDots(), curvinessOf(), simplifyShape(), BackButton() (+24 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.11
Nodes (29): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveStrip(), RecSpeedBadge(), Lane, AltRouteCard() (+21 more)

### Community 204 - "GeoPoint"
Cohesion: 0.12
Nodes (13): rideCurviness(), CurveSeries, FuelSearch, FuelStation, PoiCategory, CAFE, FOOD, FUEL (+5 more)

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.11
Nodes (7): Cache, CurveProfile, CurveSeries, Curve, Geo, Match, NavigationEngine

### Community 209 - "remember"
Cohesion: 0.08
Nodes (12): amberScheme(), Cockpit, CockpitMode, CockpitPalette, cockpitTypography(), MotoTheme(), ThemeState, NavFitText() (+4 more)

### Community 218 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "SearchScreen"
Cohesion: 0.25
Nodes (21): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), itemsUnique(), PlaceRow(), ProfilePill(), RecentPlacesScreen() (+13 more)

### Community 222 - "CockpitStartButton"
Cohesion: 0.13
Nodes (31): DirectionsSheet(), ManeuverListDialog(), RoundTripDialog(), RouteOptionsDialog(), CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog() (+23 more)

### Community 227 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 235 - "motonav/app/Features.kt"
Cohesion: 0.11
Nodes (14): climbOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+6 more)

### Community 236 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 238 - "CarHudExtras.kt"
Cohesion: 0.11
Nodes (9): BadgeView, CarLaneRow, EdgeGlowView, LaneView, LimitSignView, drawLaneArrow(), Head, LaneArrowShape (+1 more)

### Community 241 - "MapZ/app/Cockpit.kt"
Cohesion: 0.22
Nodes (4): curvyColor(), curvySegments(), rideCurveCount(), RideShare

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.21
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 250 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 252 - "ListOfflineRegionsCallback"
Cohesion: 0.21
Nodes (5): Group, Info, OfflineArea, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 256 - "CameraTile.kt"
Cohesion: 0.24
Nodes (6): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera

### Community 260 - "CarHazardPill"
Cohesion: 0.27
Nodes (5): BadgeKind, CAMERA, DOT, WARNING, CarHazardPill

### Community 261 - "motonav/app/MapMath.kt"
Cohesion: 0.19
Nodes (3): googleStyleZoom(), MapHelpers, ZoomHysteresis

### Community 262 - ".reroute"
Cohesion: 0.11
Nodes (4): AltOffer, Prepared, Remapped, State

### Community 266 - "MapStyleTweaks"
Cohesion: 0.33
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 267 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 268 - "motonav/app/Cockpit.kt"
Cohesion: 0.22
Nodes (4): curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 272 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 273 - "OfflineMapsController"
Cohesion: 0.19
Nodes (4): OfflineMapsController, OfflineRegionDeleteCallback, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 280 - "Key"
Cohesion: 0.24
Nodes (4): Key, RouteCalcCache, Key, RouteCalcCache

### Community 281 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 283 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 287 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 288 - "MapZ/app/NavigationEngine.kt"
Cohesion: 0.13
Nodes (9): Curve, NavProgress, OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN, OffRouteDetector, Sign (+1 more)

### Community 289 - "MapDrawerContent"
Cohesion: 0.47
Nodes (3): DrawerItem(), MapDrawerContent(), MapZMark()

### Community 291 - "cockpitPanelShape"
Cohesion: 0.32
Nodes (4): FuelStrip(), ChamferShape, cockpitPanelShape(), CockpitShape

### Community 293 - "CameraLogic.kt"
Cohesion: 0.18
Nodes (3): CameraReturn, Roundabout, CurvePoint

### Community 295 - "CurveStrip"
Cohesion: 0.33
Nodes (4): CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 296 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 298 - ".select"
Cohesion: 0.60
Nodes (3): TrafficIncident, Item, NdwHazards

### Community 299 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 300 - "ServerErrorKind"
Cohesion: 0.50
Nodes (4): ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

## Knowledge Gaps
- **89 isolated node(s):** `MESSAGE`, `NO_GPS`, `OFFLINE`, `CAFE`, `FOOD` (+84 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 681 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **416 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `CameraTile.kt`, `Compose Map Screen`, `motonav/app/MapMath.kt`, `.reroute`, `SmoothFollower.kt`, `NavSession`, `GmNavigationOverlay`, `OfflineMapsController`, `BeaconPlacement`, `MapScreenEffects.kt`, `RouteSlices`, `AppStorage`, `FollowMode`, `FuelTile.kt`, `MapDrawerContent`, `userErrorText`, `.duplicatesOf`, `GeoTarget`, `PoiPanel`, `Style`, `GeoPoint`, `CameraLogicTest`, `.build`, `Lane`, `Composable`, `CarLogicTest`, `Composable`, `CockpitStartButton`, `.addAppLayers`, `Test`, `NetworkCallback`, `.onCreate`, `CameraPlacementTest`, `Instruction`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Are the 3 inferred relationships involving `NavSession` (e.g. with `EtaTracker` and `OffRouteDetector`) actually correct?**
  _`NavSession` has 3 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MESSAGE`, `NO_GPS`, `OFFLINE` to the rest of the system?**
  _89 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.09898989898989899 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `NavSession` to `Place`, `CarHazardPill`, `.reroute`, `NavSessionInstrumentedTest`, `NavForegroundService`, `VoiceGuide`, `CarMapRenderer`, `MapZ/app/NavigationEngine.kt`, `OfflineMapsController`, `EtaTracker`, `MapZ/app/NavSession.kt`, `Style`, `CarHud.kt`, `.build`, `.update`, `CarHudExtras.kt`, `SpeedFilter`, `.init`, `CarNavSync.kt`, `Instruction`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Are the 21 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 21 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.061495457721872815 - nodes in this community are weakly interconnected._