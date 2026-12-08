# Graph Report - MapZ  (2026-12-08)

## Corpus Check
- 175 files · ~228,257 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3613 nodes · 9729 edges · 542 communities (83 shown, 459 thin omitted)
- Extraction: 92% EXTRACTED · 8% INFERRED · 0% AMBIGUOUS · INFERRED: 733 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `78533e39`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/NavigationEngine.kt
- MapZ/app/MotoCarApp.kt
- CameraGeometryTest
- MapZ/app/Extras.kt
- Review Focus
- CameraLogicTest
- NavSession
- NavSessionInstrumentedTest
- NavigationEngine
- MotoCarSession
- .nearRoute
- .build
- motonav/app/MapDrawer.kt
- CarNavSync.kt
- SmoothFollower
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- MapZ/app/CockpitFx.kt
- MapZ/app/CockpitManeuverIcons.kt
- AppStorage
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- Composable
- .build
- Instruction
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- OfflineMapsController
- PoiCategory
- motonav/app/GmNav.kt
- EtaTracker
- LaneHintTest
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- .createMap
- MapZ/app/Cockpit.kt
- GmNavigationOverlay
- NetworkCallback
- Roundabout
- FreeDriveInfo.kt
- .remember
- RouteGradient
- Screen
- CarLogicTest
- motonav/app/MotoTheme.kt
- userErrorText
- motonav/app/Features.kt
- Test
- .remember
- MapZ/app/OfflineMaps.kt
- RouteApi
- PressScaleNode
- CarMapRenderer
- RouteResult
- PoiPanel
- GeoPoint
- MapZ/app/NavForegroundService.kt
- GmNavigationOverlay
- MapZ/app/Features.kt
- .onCreate
- CurveProfile
- MapLayers
- SpeechQueue
- NavigationEngine
- MapZ/app/MotoTheme.kt
- .select
- Gpx
- CameraPlacementTest
- .alongRoute
- .import
- Composable
- SpeedCamera
- .reroute
- .update
- Modifier
- MotoCarSession
- LatLngBounds
- MapZ/app/NavText.kt
- BeaconPlacement
- .collection
- Gpx
- Test
- GeoPoint
- motonav/app/Cockpit.kt
- Screen
- CarHazardPill
- OffRouteDetectorTest
- SpeedFilter
- FuelSearch
- NetworkCallback
- RouteGradient
- CockpitManeuverIcons
- CockpitManeuverIcons
- Context
- Canvas
- WeatherService
- DirectionsSheet
- ShapeView
- .item
- .remember
- cockpitPanelShape
- ListOfflineRegionsCallback
- CarPalette
- .onCreate
- path
- MapStyleTweaks
- motonav/app/MapMath.kt
- MapStyleTweaks
- motonav/app/OfflineMaps.kt
- Bitmap
- SmoothFollower
- RouteResult
- .build
- .abortJob
- MainActivity
- GeoPoint
- .onLoaded
- .search
- OfflineRegionDeleteCallback
- GeoPoint
- README.md
- GeoPoint
- FollowMode
- .addAppLayers
- Typeface
- SearchCallback
- MainActivity
- Bitmap
- OfflineRegionDeleteCallback
- ChamferDrawable
- FailureKind
- SearchPurpose
- ServerErrorKind
- MapScreen
- TripSummaryCard
- State
- AnnouncementPlanner
- Composable

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 123 edges
2. `CarMapRenderer` - 104 edges
3. `MapScreen()` - 78 edges
4. `NavSession` - 71 edges
5. `GeoPoint` - 69 edges
6. `GeoPoint` - 61 edges
7. `MapScreen()` - 59 edges
8. `RouteResult` - 53 edges
9. `NavigationEngine` - 51 edges
10. `Place` - 47 edges

## Surprising Connections (you probably didn't know these)
- `NavForegroundService` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavForegroundService.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `CarSearchScreen` --references--> `Job`  [EXTRACTED]
  com/motonav/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `MapScreen()` --calls--> `PanelPrefs`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/PanelPrefs.kt
- `NavSession` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavSession.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  com/motonav/app/MapScreen.kt → com/motonav/app/Features.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (542 total, 459 thin omitted)

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (7): carDistance(), CarIcons, durationDistanceText(), MotoCarAppService, carDistance(), MotoCarAppService, MotoCarSession

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "MapZ/app/Extras.kt"
Cohesion: 0.12
Nodes (5): curveSummaryShort(), fuelErrorText(), TrafficService, WeatherPoint, WeatherService

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "CameraLogicTest"
Cohesion: 0.08
Nodes (5): Along, CameraReturn, FollowerMath, PhoneZoom, CameraLogicTest

### Community 7 - "NavSession"
Cohesion: 0.09
Nodes (3): AnnouncementPlanner, AltOffer, NavSession

### Community 13 - ".nearRoute"
Cohesion: 0.27
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 16 - "motonav/app/MapDrawer.kt"
Cohesion: 0.14
Nodes (4): SplashIntro(), DrawerItem(), MapDrawerContent(), MapZMark()

### Community 18 - "SmoothFollower"
Cohesion: 0.19
Nodes (4): ZoomFilter, FollowFrame, FrameGate, SmoothFollower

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
Cohesion: 0.11
Nodes (11): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+3 more)

### Community 25 - "MapZ/app/CockpitManeuverIcons.kt"
Cohesion: 0.10
Nodes (5): CockpitManeuverIcon(), enterMotion(), MotionTokens, rememberInBackground(), enterMotion()

### Community 26 - "AppStorage"
Cohesion: 0.06
Nodes (39): AppIcon, OfflineMapsScreen(), OfflineOption(), PlaceSearch, CardRow(), EmptyInfo(), formatDuration(), formatKm() (+31 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Composable"
Cohesion: 0.24
Nodes (15): CockpitCardRow(), simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen() (+7 more)

### Community 36 - ".build"
Cohesion: 0.13
Nodes (16): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+8 more)

### Community 38 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 39 - "PanelField"
Cohesion: 0.14
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "PoiCategory"
Cohesion: 0.12
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 45 - "motonav/app/GmNav.kt"
Cohesion: 0.19
Nodes (9): CurveLayout, CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm, ClassicColors, normalizeShape(), ShapeNorm (+1 more)

### Community 48 - "LaneHintTest"
Cohesion: 0.22
Nodes (5): Lane, laneHint(), laneHintOrAny(), laneJunctionZoom(), LaneHintTest

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.12
Nodes (9): CarDims, carFont(), CarIdlePanel, CarStationPrompt, CarTopCard, TurnRingView, CarLaneRow, EdgeGlowView (+1 more)

### Community 80 - "MapZ/app/Cockpit.kt"
Cohesion: 0.22
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape()

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.15
Nodes (23): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+15 more)

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.12
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 88 - ".remember"
Cohesion: 0.11
Nodes (24): DirectionsSheet(), DirectionsTop(), CategoryChips(), RecentTiles(), MapScreen(), KeepScreenOn(), rememberHourNow(), rememberMinuteNow() (+16 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.05
Nodes (17): AltitudeFilter, pressureAltitudeM(), CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE (+9 more)

### Community 94 - "userErrorText"
Cohesion: 0.09
Nodes (9): await(), Callback, Net, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest (+1 more)

### Community 95 - "motonav/app/Features.kt"
Cohesion: 0.12
Nodes (17): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+9 more)

### Community 98 - "Test"
Cohesion: 0.10
Nodes (11): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), NavTuning (+3 more)

### Community 99 - ".remember"
Cohesion: 0.17
Nodes (15): CockpitCardRow(), AltRouteCard(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton(), FeatureTopBar() (+7 more)

### Community 109 - "RouteResult"
Cohesion: 0.25
Nodes (6): curveSummaryShort(), FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), TrafficService

### Community 196 - "PoiPanel"
Cohesion: 0.14
Nodes (21): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+13 more)

### Community 197 - "GeoPoint"
Cohesion: 0.14
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.06
Nodes (7): CarAlert, CarAlertPicker, CarHostAlerts, NavForegroundService, NotifContent, CarAlertPickerTest, NavForegroundService

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.11
Nodes (30): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+22 more)

### Community 201 - "MapZ/app/Features.kt"
Cohesion: 0.10
Nodes (16): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast() (+8 more)

### Community 204 - ".onCreate"
Cohesion: 0.15
Nodes (4): FileSourceCallback, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 205 - "CurveProfile"
Cohesion: 0.43
Nodes (3): Cache, CurvePoint, CurveProfile

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.12
Nodes (6): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine

### Community 209 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.11
Nodes (10): amberScheme(), Cockpit, CockpitMode, CockpitPalette, cockpitTypography(), MotoTheme(), ThemeState, variableFamily() (+2 more)

### Community 211 - ".select"
Cohesion: 0.14
Nodes (8): CurveSeries, Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 217 - ".alongRoute"
Cohesion: 0.29
Nodes (6): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, SpeedCamera

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 221 - "SpeedCamera"
Cohesion: 0.24
Nodes (6): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera

### Community 225 - "Modifier"
Cohesion: 0.23
Nodes (7): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing()

### Community 228 - "MapZ/app/NavText.kt"
Cohesion: 0.16
Nodes (3): SpeedGauge(), NavFitText(), numberWithUnit()

### Community 234 - "GeoPoint"
Cohesion: 0.15
Nodes (4): GeoTarget, GeoUri, PendingGeo, GeoUriTest

### Community 235 - "motonav/app/Cockpit.kt"
Cohesion: 0.29
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 245 - "CockpitManeuverIcons"
Cohesion: 0.29
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.21
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 248 - "Canvas"
Cohesion: 0.24
Nodes (5): LaneView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 251 - "DirectionsSheet"
Cohesion: 0.47
Nodes (3): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows()

### Community 254 - ".remember"
Cohesion: 0.28
Nodes (4): Box, Cache, CameraSearch, Result

### Community 256 - "cockpitPanelShape"
Cohesion: 0.18
Nodes (8): FuelStrip(), DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), ChamferShape, cockpitPanelShape(), CockpitShape

### Community 260 - "CarPalette"
Cohesion: 0.18
Nodes (8): CarCurveCard, CarPalette, carPanel(), carPanelBackground(), CarTripPanel, SpeedGaugeView, CarAltOfferCard, altitudeLabel()

### Community 266 - "MapStyleTweaks"
Cohesion: 0.29
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 269 - "motonav/app/MapMath.kt"
Cohesion: 0.11
Nodes (6): MapHelpers, routeWidth(), ZoomHysteresis, MapHelpers, routeWidth(), ZoomHysteresis

### Community 272 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 273 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 278 - "SmoothFollower"
Cohesion: 0.15
Nodes (4): navTilt(), FollowFrame, FrameGate, SmoothFollower

### Community 280 - "RouteResult"
Cohesion: 0.17
Nodes (8): TrafficIncident, RouteResult, Item, NdwHazards, Key, RouteCalcCache, Key, RouteCalcCache

### Community 288 - "GeoPoint"
Cohesion: 0.12
Nodes (13): geometryOnRoute(), samplePointsAlong(), TrafficIncident, PoiCategory, CAFE, FOOD, FUEL, GARAGE (+5 more)

### Community 292 - ".onLoaded"
Cohesion: 0.26
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 298 - "GeoPoint"
Cohesion: 0.09
Nodes (15): rideCurviness(), Curve, Geo, GeoPoint, Match, NavProgress, OffRouteDecision, NONE (+7 more)

### Community 303 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 457 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 473 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 477 - "ServerErrorKind"
Cohesion: 0.40
Nodes (5): RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

### Community 481 - "MapScreen"
Cohesion: 0.11
Nodes (12): InstructionParts, parseInstruction(), splitInstruction(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), roadClassZoom(), variantLineColor() (+4 more)

### Community 485 - "State"
Cohesion: 0.19
Nodes (4): AltOffer, State, TripSummary, NavigationOverlay()

### Community 493 - "Composable"
Cohesion: 0.12
Nodes (27): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+19 more)

## Knowledge Gaps
- **101 isolated node(s):** `DROPPED`, `INTERRUPT`, `QUEUED`, `LEVEL_CROSSING`, `SCHOOL` (+96 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 758 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **459 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `CarPalette`, `NavSessionInstrumentedTest`, `CarNavSync.kt`, `VoiceGuide`, `AppStorage`, `GeoPoint`, `OfflineMapsController`, `EtaTracker`, `MapZ/app/NavForegroundService.kt`, `CarHud.kt`, `.onFix`, `MapZ/app/MotoTheme.kt`, `MapZ/app/NavSession.kt`, `CarLogicTest`, `.reroute`, `.update`, `TripSummaryCard`, `State`, `CarHazardPill`, `SpeedFilter`, `NetworkCallback`?**
  _High betweenness centrality (0.097) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DROPPED`, `INTERRUPT`, `QUEUED` to the rest of the system?**
  _101 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06859903381642513 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `.remember` to `cockpitPanelShape`, `Compose Map Screen`, `CameraLogicTest`, `path`, `NavSessionInstrumentedTest`, `SmoothFollower`, `.build`, `AppStorage`, `Instruction`, `PanelField`, `GeoPoint`, `FollowMode`, `LaneHintTest`, `NavSession`, `PoiPanel`, `.onCreate`, `.createMap`, `MapLayers`, `GmNavigationOverlay`, `NetworkCallback`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `CarLogicTest`, `SpeedCamera`, `userErrorText`, `Test`, `.remember`, `TripSummaryCard`, `BeaconPlacement`, `State`, `.collection`, `GeoPoint`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `Compose Map Screen` be split into smaller, more focused modules?**
  _Cohesion score 0.05443371378402107 - nodes in this community are weakly interconnected._