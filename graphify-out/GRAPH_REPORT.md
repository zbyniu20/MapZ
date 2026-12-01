# Graph Report - MapZ  (2026-12-01)

## Corpus Check
- 158 files · ~212,794 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 23, .ttf 9, .properties 3)

## Summary
- 3338 nodes · 9195 edges · 490 communities (87 shown, 403 thin omitted)
- Extraction: 92% EXTRACTED · 8% INFERRED · 0% AMBIGUOUS · INFERRED: 746 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9016c506`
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
- point
- NavSessionInstrumentedTest
- NavigationEngine
- Android Auto App
- Theme.kt
- MapZ/app/Screens.kt
- formatDistanceShort
- MapZ/app/NavForegroundService.kt
- motonav/app/CockpitFx.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- MapZ/app/CockpitFx.kt
- timeunit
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
- MapScreen
- DrawerItem
- CameraLogicTest
- Lane
- Composable
- RouteGradient
- Screen
- CarLogicTest
- MapZ/app/Extras.kt
- ClassicNavigationOverlay
- Test
- Composable
- NetworkCallback
- MapZ/app/MainActivity.kt
- CarMapRenderer
- MapZ/app/NavText.kt
- PoiPanel
- GeoPoint
- Composable
- GmNavigationOverlay
- Style
- .distance
- cos
- MotoCarSession
- SpeechQueue
- GeoPoint
- remember
- MapScreen
- PoiCategory
- .search
- .build
- Composable
- SearchScreen
- MapZ/app/Net.kt
- CockpitStartButton
- .update
- MotoCarSession
- SmoothFollower
- .updateOverlay
- Gpx
- .alongRoute
- .parse
- motonav/app/Features.kt
- CameraPlacementTest
- CarHudExtras.kt
- OffRouteDetectorTest
- SpeedFilter
- CockpitEmptyState
- .init
- CockpitManeuverIcons
- CarNavSync.kt
- RouteApiLogicTest
- CurveStrip
- Instruction
- .toInfo
- ListOfflineRegionsCallback
- .item
- OfflineRegionDeleteCallback
- RouteGradient
- .iconAngleDeg
- motonav/app/MapDialogs.kt
- CarHazardPill
- MapZ/app/NavSession.kt
- State
- OfflineRegionDeleteCallback
- CameraTile.kt
- MapStyleTweaks
- Screen
- motonav/app/Cockpit.kt
- MapStyleTweaks
- motonav/app/OfflineMaps.kt
- BeaconPlacement
- RouteSlices
- Gpx
- Key
- Ride
- CurveProfile
- FollowMode
- .abortJob
- SearchPurpose
- MapZ/app/NavigationEngine.kt
- cockpitPanelShape
- ListOfflineRegionsCallback
- MapZ/app/SmoothFollower.kt
- CurveStrip
- FailureKind
- SearchCallback
- .select
- SearchPurpose
- README.md

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 124 edges
2. `GeoPoint` - 116 edges
3. `CarMapRenderer` - 89 edges
4. `RouteResult` - 78 edges
5. `NavSession` - 71 edges
6. `GeoPoint` - 69 edges
7. `NavigationEngine` - 62 edges
8. `MapScreen()` - 59 edges
9. `RouteResult` - 53 edges
10. `MapScreen()` - 44 edges

## Surprising Connections (you probably didn't know these)
- `ClassicManeuverCard()` --calls--> `NavFitText()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/NavText.kt
- `ClassicNavigationOverlay()` --calls--> `CurveStrip()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/CurveStrip.kt
- `ClassicNavigationOverlay()` --calls--> `AltRouteCard()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/FeatureScreens.kt
- `ClassicNavigationOverlay()` --calls--> `LaneRow()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/FeatureScreens.kt
- `ClassicNavigationOverlay()` --calls--> `NavFitText()`  [INFERRED]
  app/src/main/java/com/MapZ/app/ClassicNav.kt → com/motonav/app/NavText.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (490 total, 403 thin omitted)

### Community 0 - "Place"
Cohesion: 0.10
Nodes (10): PlaceSearch, placeKey(), routeKey(), ActiveNav, AppSettings, AppStorage, Place, SavedRoute (+2 more)

### Community 1 - ".remember"
Cohesion: 0.26
Nodes (3): Cache, CameraSearch, Result

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "RouteResult"
Cohesion: 0.10
Nodes (9): RouteResult, SpeedInterval, AvoidOptions, RouteApi, RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT (+1 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "SmoothFollower.kt"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 7 - "NavSession"
Cohesion: 0.09
Nodes (4): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession

### Community 10 - "NavigationEngine"
Cohesion: 0.12
Nodes (4): Curve, NavigationEngine, routeOverlapShare(), NavigationEngineTest

### Community 12 - "Android Auto App"
Cohesion: 0.08
Nodes (7): carDistance(), distanceText(), durationDistanceText(), MotoCarAppService, plural(), carDistance(), distanceText()

### Community 16 - "formatDistanceShort"
Cohesion: 0.19
Nodes (18): ClassicManeuverCard(), AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmPalette, GmRoundButton(), LandscapeCockpit() (+10 more)

### Community 17 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.07
Nodes (3): NavForegroundService, NotifContent, NavForegroundService

### Community 18 - "motonav/app/CockpitFx.kt"
Cohesion: 0.13
Nodes (10): pressScale(), PressScaleElement, AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine() (+2 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.12
Nodes (7): RecentTiles(), PlaceSearch, AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.09
Nodes (16): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+8 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.20
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.15
Nodes (12): CarConfirmStopScreen, CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarLoopScreen, CarRecentRoutesScreen, CarRoutePreviewScreen (+4 more)

### Community 38 - "MapZ/app/FeatureScreens.kt"
Cohesion: 0.15
Nodes (8): ClassicColors, CurveLayout, normalizeShape(), ShapeNorm, ClassicColors, normalizeShape(), ShapeNorm, SpeedGauge()

### Community 39 - "CockpitManeuverIcons"
Cohesion: 0.25
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "MapZ/app/Features.kt"
Cohesion: 0.13
Nodes (13): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast() (+5 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.09
Nodes (15): CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground(), CarStationPrompt (+7 more)

### Community 82 - "MapScreen"
Cohesion: 0.13
Nodes (16): CategoryChips(), MapScreen(), variantLineColor(), BottomPanel(), BrowseTop(), ChipButton(), DirectionsSheet(), DirectionsTop() (+8 more)

### Community 83 - "DrawerItem"
Cohesion: 0.70
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 84 - "CameraLogicTest"
Cohesion: 0.10
Nodes (5): Along, FollowerMath, RouteCompare, ZoomFilter, CameraLogicTest

### Community 85 - "Lane"
Cohesion: 0.27
Nodes (5): Lane, laneHint(), laneHintOrAny(), laneJunctionZoom(), LaneHintTest

### Community 88 - "Composable"
Cohesion: 0.13
Nodes (18): DirectionsSheet(), DirectionsTop(), CategoryChips(), LibraryScreen(), arrivalClock(), BottomPanel(), BrowseTop(), ChipButton() (+10 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.11
Nodes (6): CarManeuverMap, CarNight, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 94 - "MapZ/app/Extras.kt"
Cohesion: 0.08
Nodes (13): CameraKind, FIXED, SECTION_END, SECTION_START, curveSummaryShort(), TrafficService, WeatherPoint, WeatherService (+5 more)

### Community 95 - "ClassicNavigationOverlay"
Cohesion: 0.16
Nodes (8): ClassicNavigationOverlay(), GmOutlinedCircle(), NavExtras, NavStatusBanners(), NorthToggleButton(), SkipStopChip(), StatusPill(), NavigationOverlay()

### Community 98 - "Test"
Cohesion: 0.16
Nodes (7): InstructionParts, parseInstruction(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.15
Nodes (17): rideCurveCount(), RideShare, simplifyShape(), AltRouteCard(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton() (+9 more)

### Community 102 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 109 - "MapZ/app/NavText.kt"
Cohesion: 0.26
Nodes (4): NavFitText(), numberWithUnit(), NavFitText(), numberWithUnit()

### Community 196 - "PoiPanel"
Cohesion: 0.12
Nodes (20): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+12 more)

### Community 197 - "GeoPoint"
Cohesion: 0.13
Nodes (3): SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "Composable"
Cohesion: 0.27
Nodes (12): simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen(), RidesScreen() (+4 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.12
Nodes (31): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, Lane, AltRouteCard(), LaneRow() (+23 more)

### Community 204 - ".distance"
Cohesion: 0.20
Nodes (5): rideCurviness(), FuelSearch, FuelStation, Geo, Match

### Community 205 - "cos"
Cohesion: 0.06
Nodes (5): AppIcon, MapFonts, ManeuverIcons, AppIcon, ManeuverIcons

### Community 206 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "GeoPoint"
Cohesion: 0.13
Nodes (11): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), Curve, Geo, GeoPoint, Match (+3 more)

### Community 209 - "remember"
Cohesion: 0.11
Nodes (10): amberScheme(), Cockpit, CockpitMode, CockpitPalette, cockpitTypography(), MotoTheme(), ThemeState, variableFamily() (+2 more)

### Community 213 - "MapScreen"
Cohesion: 0.12
Nodes (8): ManeuverCarpet, P, MapLayers, MapScreen(), KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions()

### Community 214 - "PoiCategory"
Cohesion: 0.19
Nodes (7): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch

### Community 218 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "SearchScreen"
Cohesion: 0.24
Nodes (22): Box, OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), itemsUnique(), PlaceRow(), ProfilePill() (+14 more)

### Community 221 - "MapZ/app/Net.kt"
Cohesion: 0.21
Nodes (3): await(), Callback, Net

### Community 222 - "CockpitStartButton"
Cohesion: 0.17
Nodes (22): ManeuverListDialog(), RoundTripDialog(), RouteOptionsDialog(), CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider() (+14 more)

### Community 227 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 229 - ".updateOverlay"
Cohesion: 0.22
Nodes (7): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarStatusPicker

### Community 233 - ".alongRoute"
Cohesion: 0.29
Nodes (6): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, SpeedCamera

### Community 234 - ".parse"
Cohesion: 0.19
Nodes (4): geometryOnRoute(), GeoUri, GeoPoint, GeoUriTest

### Community 235 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 236 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 238 - "CarHudExtras.kt"
Cohesion: 0.14
Nodes (8): CarLaneRow, EdgeGlowView, LaneView, LimitSignView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 241 - "CockpitEmptyState"
Cohesion: 0.47
Nodes (3): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows()

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 250 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 252 - "ListOfflineRegionsCallback"
Cohesion: 0.31
Nodes (3): Group, Info, OfflineArea

### Community 260 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 261 - "MapZ/app/NavSession.kt"
Cohesion: 0.07
Nodes (6): MapHelpers, routeWidth(), ZoomHysteresis, MapHelpers, routeWidth(), ZoomHysteresis

### Community 262 - "State"
Cohesion: 0.21
Nodes (4): AltOffer, Prepared, Remapped, State

### Community 265 - "CameraTile.kt"
Cohesion: 0.07
Nodes (7): CameraTile, CockpitMarker, SpeedCamera, FuelTile, variantLineColor(), RouteBubbles, CockpitMarker

### Community 266 - "MapStyleTweaks"
Cohesion: 0.33
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 267 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 268 - "motonav/app/Cockpit.kt"
Cohesion: 0.14
Nodes (7): curvyColor(), curvySegments(), curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 272 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 273 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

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
Cohesion: 0.12
Nodes (9): Cache, CurvePoint, CurveProfile, OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN, OffRouteDetector (+1 more)

### Community 291 - "cockpitPanelShape"
Cohesion: 0.53
Nodes (4): ChamferShape, cockpitPanelShape(), cockpitRoundShape(), CockpitShape

### Community 293 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.14
Nodes (4): CameraReturn, PhoneZoom, navTilt(), roadClassZoom()

### Community 295 - "CurveStrip"
Cohesion: 0.29
Nodes (3): CurveSeries, CurveStrip(), RecSpeedBadge()

### Community 296 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 298 - ".select"
Cohesion: 0.48
Nodes (4): samplePointsAlong(), TrafficIncident, Item, NdwHazards

### Community 299 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

## Knowledge Gaps
- **89 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+84 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 695 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **403 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `CarHazardPill`, `MapZ/app/NavSession.kt`, `RouteResult`, `State`, `NavSessionInstrumentedTest`, `NavigationEngine`, `formatDistanceShort`, `MapZ/app/NavForegroundService.kt`, `VoiceGuide`, `CarMapRenderer`, `AnnouncementPlanner`, `MapZ/app/NavigationEngine.kt`, `OfflineMapsController`, `EtaTracker`, `CarHud.kt`, `remember`, `MapScreen`, `.update`, `.updateOverlay`, `.parse`, `CarHudExtras.kt`, `SpeedFilter`, `.init`, `MapZ/app/CarMapRenderer.kt`, `CarNavSync.kt`?**
  _High betweenness centrality (0.110) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `NavSession` (e.g. with `EtaTracker` and `AnnouncementPlanner`) actually correct?**
  _`NavSession` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _89 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Place` be split into smaller, more focused modules?**
  _Cohesion score 0.09740259740259741 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `.parse` to `Place`, `CameraGeometryTest`, `RouteResult`, `MapZ/app/NavSession.kt`, `State`, `SmoothFollower.kt`, `NavSessionInstrumentedTest`, `CameraTile.kt`, `NavigationEngine`, `BeaconPlacement`, `RouteSlices`, `CarMapRenderer`, `MapZ/app/NavigationEngine.kt`, `userErrorText`, `MapZ/app/FeatureScreens.kt`, `CurveStrip`, `.select`, `MapZ/app/Features.kt`, `GeoTarget`, `NavSession`, `PoiPanel`, `Style`, `CarHud.kt`, `.distance`, `CameraLogicTest`, `MapScreen`, `PoiCategory`, `SearchScreen`, `.update`, `Composable`, `Gpx`, `OffRouteDetectorTest`, `RouteApiLogicTest`, `.item`?**
  _High betweenness centrality (0.109) - this node is a cross-community bridge._
- **Are the 21 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 21 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.05837173579109063 - nodes in this community are weakly interconnected._