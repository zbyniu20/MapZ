# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 188 files · ~238,780 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3787 nodes · 10043 edges · 556 communities (90 shown, 466 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 685 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `34204e98`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GeoPoint
- MapZ/app/MotoCarApp.kt
- CameraGeometryTest
- MapZ/app/SmoothFollower.kt
- Review Focus
- Instruction
- NavSession
- NavSessionInstrumentedTest
- NavigationEngine
- MotoCarSession
- .nearRoute
- .build
- Composable
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- MapScreen
- CarPalette
- MapZ/app/Net.kt
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- userErrorText
- .build
- routeOverlapShare
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- Place
- State
- .zone
- CarNavSync.kt
- MapZ/app/Cockpit.kt
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHudExtras.kt
- MapZ/app/CockpitFx.kt
- Test
- GmNavigationOverlay
- OfflineMapsController
- .finishedNearDestination
- FreeDriveInfo.kt
- Composable
- PressScaleNode
- Screen
- CarLogicTest
- .backoffMs
- MapZ/app/MainActivity.kt
- Canvas
- MapZ/app/MapDrawer.kt
- Test
- .remember
- GeoPoint
- RouteApi
- AltitudeFilter
- CarMapRenderer
- NavExtras.kt
- Composable
- GeoPoint
- Place
- GmNavigationOverlay
- RoadPlaqueView
- Bitmap
- NavForegroundService
- RouteResult
- SpeedCamera
- SpeechQueue
- NavigationEngine
- RouteGradient
- NavForegroundService
- .select
- motonav/app/MapMath.kt
- AppIcon
- CameraPlacementTest
- FollowerMath
- .pick
- Composable
- Box
- MapZ/app/MotoTheme.kt
- PanelField
- PhoneZoom
- motonav/app/Cockpit.kt
- MapZ/app/MapMath.kt
- MotoCarSession
- Ride
- TripProgress
- motonav/app/NavigationEngine.kt
- Gpx
- Test
- GeoPoint
- FuelTile.kt
- Screen
- CurveProfile
- OffRouteDetectorTest
- .setOnline
- MapZ/app/Motion.kt
- CockpitManeuverIcons
- .onLoaded
- Roundabout
- GeoPoint
- SpeedFilter
- .search
- FuelSearch
- Test
- MapLayers
- PoiPanel
- RouteGradient
- CockpitMarker
- .import
- DrawerItem
- RouteApiLogicTest
- motonav/app/OfflineMaps.kt
- MapStyleTweaks
- .finishedNearDestination
- OfflineRegionObserver
- Theme.kt
- motonav/app/Features.kt
- SmoothFollower
- Gpx
- curveSummaryText
- .search
- CurveSeries
- README.md
- ListOfflineRegionsCallback
- AppSettings
- .parse
- .start
- Typeface
- OfflineRegionDeleteCallback
- SearchCallback
- .duplicatesOf
- MapZ/app/GmNav.kt
- SearchPurpose
- SearchPurpose
- CockpitManeuverIcon
- CarMapRecoveryTest.kt
- MapZ/app/CockpitDialogs.kt
- Context
- CarTestModeTest.kt
- .build
- MapStyleTweaks
- OfflineRegion
- RouteResult
- AppIcon
- MapScreen
- CarHud.kt
- .collection
- .toInfo

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 120 edges
2. `CarMapRenderer` - 115 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `MapScreen()` - 61 edges
6. `GeoPoint` - 59 edges
7. `MapScreen()` - 59 edges
8. `RouteResult` - 53 edges
9. `NavigationEngine` - 52 edges
10. `AppStorage` - 43 edges

## Surprising Connections (you probably didn't know these)
- `CarSearchScreen` --references--> `Job`  [EXTRACTED]
  com/motonav/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavForegroundService` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavForegroundService.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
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

## Communities (556 total, 466 thin omitted)

### Community 0 - "GeoPoint"
Cohesion: 0.12
Nodes (10): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch, GeoPoint (+2 more)

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (7): carDistance(), CarIcons, durationDistanceText(), MotoCarAppService, plural(), carDistance(), distanceText()

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.14
Nodes (4): navTilt(), FollowFrame, FrameGate, SmoothFollower

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "Instruction"
Cohesion: 0.23
Nodes (6): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), rampKind(), Instruction, BeaconTextTest

### Community 7 - "NavSession"
Cohesion: 0.09
Nodes (4): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession

### Community 12 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 13 - ".nearRoute"
Cohesion: 0.25
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 16 - "Composable"
Cohesion: 0.17
Nodes (26): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow() (+18 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.16
Nodes (5): AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "MapScreen"
Cohesion: 0.14
Nodes (10): InstructionParts, parseInstruction(), splitInstruction(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), roadClassZoom(), variantLineColor() (+2 more)

### Community 25 - "CarPalette"
Cohesion: 0.09
Nodes (16): argb(), CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground() (+8 more)

### Community 26 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 28 - "CarMapRenderer"
Cohesion: 0.06
Nodes (4): CarMapRenderer, carPixelRatioFor(), NightSignals, FreeDriveInfo

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.20
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.14
Nodes (15): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+7 more)

### Community 38 - "routeOverlapShare"
Cohesion: 0.16
Nodes (4): AnnouncementPlanner, Curve, NavProgress, routeOverlapShare()

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "Place"
Cohesion: 0.15
Nodes (7): placeKey(), routeKey(), ActiveNav, AppStorage, Place, SavedRoute, Waypoint

### Community 44 - "State"
Cohesion: 0.17
Nodes (5): AltOffer, Prepared, Remapped, State, TripSummary

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 48 - "MapZ/app/Cockpit.kt"
Cohesion: 0.27
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape()

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHudExtras.kt"
Cohesion: 0.09
Nodes (10): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, EdgeGlowView (+2 more)

### Community 77 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.09
Nodes (19): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+11 more)

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.16
Nodes (20): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+12 more)

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.13
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 88 - "Composable"
Cohesion: 0.16
Nodes (16): BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HintBox(), HScrollRow(), ManeuverIcon() (+8 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.07
Nodes (14): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight (+6 more)

### Community 94 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (5): MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, SplashIntro()

### Community 95 - "Canvas"
Cohesion: 0.13
Nodes (3): SpeedGauge(), rememberInBackground(), enterMotion()

### Community 96 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.14
Nodes (4): SplashIntro(), DrawerItem(), MapDrawerContent(), MapZMark()

### Community 98 - "Test"
Cohesion: 0.13
Nodes (6): InstructionParts, parseInstruction(), splitInstruction(), rampZoomCap(), roadClassZoom(), MapMathTest

### Community 99 - ".remember"
Cohesion: 0.07
Nodes (28): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), AltRouteCard(), BackButton(), CategoryChips() (+20 more)

### Community 101 - "RouteApi"
Cohesion: 0.08
Nodes (12): AvoidOptions, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteApi, RouteServerException (+4 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.16
Nodes (12): RerouteLine(), EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners() (+4 more)

### Community 196 - "Composable"
Cohesion: 0.19
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 197 - "GeoPoint"
Cohesion: 0.14
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "Place"
Cohesion: 0.05
Nodes (31): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, Lane, LaneAssist, laneHint() (+23 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.11
Nodes (29): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+21 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.11
Nodes (15): RoadPlaqueView, RoadPlaque(), SpeedSign(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY (+7 more)

### Community 202 - "Bitmap"
Cohesion: 0.09
Nodes (6): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape, CockpitMarker, RouteBubbles

### Community 205 - "RouteResult"
Cohesion: 0.29
Nodes (4): FuelSearch, FuelStation, samplePointsAlong(), TrafficService

### Community 206 - "SpeedCamera"
Cohesion: 0.24
Nodes (6): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.11
Nodes (8): curvySegments(), Cache, CurveProfile, ElevationService, Curve, Geo, Match, NavigationEngine

### Community 210 - "NavForegroundService"
Cohesion: 0.16
Nodes (3): NavForegroundService, NotifContent, arrivalClock()

### Community 211 - ".select"
Cohesion: 0.20
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "motonav/app/MapMath.kt"
Cohesion: 0.11
Nodes (4): MapLayers, MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 218 - ".pick"
Cohesion: 0.26
Nodes (4): CarAlert, CarAlertPicker, CarHostAlerts, CarAlertPickerTest

### Community 219 - "Composable"
Cohesion: 0.30
Nodes (16): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RoundIcon(), SavedPlacesScreen() (+8 more)

### Community 220 - "Box"
Cohesion: 0.28
Nodes (4): Box, Cache, CameraSearch, Result

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.10
Nodes (11): amberScheme(), Cockpit, CockpitMode, CockpitPalette, cockpitTypography(), MotoTheme(), ThemeState, variableFamily() (+3 more)

### Community 222 - "PanelField"
Cohesion: 0.21
Nodes (7): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs

### Community 224 - "motonav/app/Cockpit.kt"
Cohesion: 0.12
Nodes (23): curvyColor(), rideCurveCount(), rideCurviness(), RideShare, simplifyShape(), BackButton(), dateText(), ElevationChart() (+15 more)

### Community 225 - "MapZ/app/MapMath.kt"
Cohesion: 0.17
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 227 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 231 - "motonav/app/NavigationEngine.kt"
Cohesion: 0.08
Nodes (7): CameraReturn, FollowMode, HEADING, NORTH_UP, OFF, ManeuverIcons, Sign

### Community 234 - "GeoPoint"
Cohesion: 0.16
Nodes (4): GeoTarget, GeoUri, PendingGeo, GeoUriTest

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "CurveProfile"
Cohesion: 0.36
Nodes (3): Cache, CurvePoint, CurveProfile

### Community 244 - "MapZ/app/Motion.kt"
Cohesion: 0.32
Nodes (5): enterMotion(), motionEnter(), motionExit(), motionResize(), MotionTokens

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.31
Nodes (3): Group, Info, OfflineArea

### Community 249 - "GeoPoint"
Cohesion: 0.13
Nodes (11): BeaconPlacement, rideCurviness(), Geo, GeoPoint, Match, OffRouteDecision, NONE, REROUTE (+3 more)

### Community 261 - "PoiPanel"
Cohesion: 0.13
Nodes (27): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+19 more)

### Community 264 - "RouteGradient"
Cohesion: 0.13
Nodes (4): RouteGradient, FarRouteCtx, RouteNear, RouteNearTest

### Community 269 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 273 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 275 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.05
Nodes (29): geometryOnRoute(), WeatherPoint, WeatherService, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch (+21 more)

### Community 280 - "SmoothFollower"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 288 - "curveSummaryText"
Cohesion: 0.40
Nodes (3): curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest

### Community 341 - "MapZ/app/GmNav.kt"
Cohesion: 0.10
Nodes (12): CockpitStartButton(), CurveLayout, CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm, NavFitText(), numberWithUnit() (+4 more)

### Community 446 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 464 - "MapZ/app/CockpitDialogs.kt"
Cohesion: 0.14
Nodes (6): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog(), Stat(), TripSummaryCard()

### Community 465 - "Context"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 493 - "RouteResult"
Cohesion: 0.15
Nodes (8): TrafficIncident, RouteResult, Item, NdwHazards, Key, RouteCalcCache, Key, RouteCalcCache

### Community 512 - "MapScreen"
Cohesion: 0.16
Nodes (9): MapScreen(), NetworkCallback, KeepScreenOn(), laneJunctionZoom(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions(), roundaboutZoomCap() (+1 more)

## Knowledge Gaps
- **115 isolated node(s):** `OFF`, `NORTH_UP`, `HEADING`, `CAMERA`, `WARNING` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 783 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **466 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `Test`, `NavSessionInstrumentedTest`, `VoiceGuide`, `CarPalette`, `State`, `CarNavSync.kt`, `.update`, `.start`, `Context`, `NavForegroundService`, `OfflineMapsController`, `.pick`, `CarLogicTest`, `MapZ/app/MotoTheme.kt`, `MapZ/app/NavSession.kt`, `GeoPoint`, `AltitudeFilter`, `RouteApi`, `.onFix`, `.setOnline`, `GeoPoint`, `SpeedFilter`?**
  _High betweenness centrality (0.095) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OFF`, `NORTH_UP`, `HEADING` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GeoPoint` be split into smaller, more focused modules?**
  _Cohesion score 0.11904761904761904 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `MapZ/app/MapScreen.kt`, `MapZ/app/SmoothFollower.kt`, `PoiPanel`, `Instruction`, `RouteGradient`, `CarMapRenderer`, `userErrorText`, `PanelField`, `.collection`, `.duplicatesOf`, `SpeedCamera`, `Test`, `MapZ/app/CockpitDialogs.kt`, `GmNavigationOverlay`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `FollowerMath`, `Composable`, `CarLogicTest`, `.build`, `MapZ/app/MainActivity.kt`, `PhoneZoom`, `PanelField`, `Test`, `GeoPoint`, `motonav/app/NavigationEngine.kt`, `GeoPoint`, `FuelTile.kt`, `NavExtras.kt`, `MapZ/app/Motion.kt`, `GeoPoint`?**
  _High betweenness centrality (0.088) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07317073170731707 - nodes in this community are weakly interconnected._