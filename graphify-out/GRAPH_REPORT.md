# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 190 files · ~240,121 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3818 nodes · 10140 edges · 550 communities (91 shown, 459 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 716 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a3f5ba48`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SavedRoute
- MapZ/app/MotoCarApp.kt
- CameraGeometryTest
- MapZ/app/MapScreen.kt
- MapZ/app/SmoothFollower.kt
- Review Focus
- NavSession
- MapZ/app/NavForegroundService.kt
- NavSessionInstrumentedTest
- NavigationEngine
- RouteGradient
- .nearRoute
- .build
- Composable
- MapZ/app/CarMapRenderer.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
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
- AppStorage
- .zone
- Modifier
- MapZ/app/Cockpit.kt
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHudExtras.kt
- MapZ/app/GmNav.kt
- Test
- GmNavigationOverlay
- OfflineMapsController
- .finishedNearDestination
- FreeDriveInfo.kt
- Composable
- PressScaleNode
- Screen
- CarLogicTest
- .createMap
- motonav/app/MapMath.kt
- MapZ/app/MapDrawer.kt
- MapZ/app/Extras.kt
- Test
- .remember
- GeoPoint
- RouteApi
- AltitudeFilter
- CarMapRenderer
- NavExtras.kt
- Composable
- GeoPoint
- MapZ/app/Features.kt
- GmNavigationOverlay
- RoadPlaqueView
- Paint
- NavForegroundService
- RouteResult
- SpeedCamera
- SpeechQueue
- NavigationEngine
- Test
- NavForegroundService
- .select
- MapZ/app/MapMath.kt
- motonav/app/NavigationEngine.kt
- CameraPlacementTest
- FollowerMath
- .pick
- Composable
- Box
- MapZ/app/MotoTheme.kt
- CameraLogicTest
- MapLayers
- motonav/app/Cockpit.kt
- PoiPanel
- MotoCarSession
- MapZ/app/NavText.kt
- LaneView
- TripProgress
- motonav/app/ManeuverIcons.kt
- Gpx
- Test
- GeoPoint
- MapZ/app/CockpitMarker.kt
- Screen
- min
- OffRouteDetectorTest
- MainActivity
- motonav/app/Cockpit.kt
- .setOnline
- MapZ/app/RouteBubbles.kt
- Bitmap
- CockpitManeuverIcons
- Waypoint
- Roundabout
- .remapStops
- SpeedFilter
- SmoothFollower
- FuelSearch
- Test
- .item
- motonav/app/MapDialogs.kt
- RouteGradient
- Key
- ChamferDrawable
- SettingsScreen
- .remember
- MapZ/app/NavigationEngine.kt
- OfflineRegionDeleteCallback
- MapStyleTweaks
- .finishedNearDestination
- AppIcon
- FailureKind
- motonav/app/Features.kt
- SmoothFollower
- FollowMode
- .search
- Gpx
- curveSummaryText
- MapDrawerContent
- .search
- ZoomFilter
- CurveSeries
- README.md
- .parse
- ServerErrorKind
- State
- Typeface
- OfflineMapsScreen
- CockpitMarker
- .duplicatesOf
- MapZ/app/OfflineMaps.kt
- .update
- SearchPurpose
- SearchPurpose
- CarMapRecoveryTest.kt
- Dp
- CarTestModeTest.kt
- .build
- MapStyleTweaks
- RouteResult
- MapScreen
- point

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 123 edges
2. `CarMapRenderer` - 117 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `MapScreen()` - 65 edges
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

## Communities (550 total, 459 thin omitted)

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.05
Nodes (7): carDistance(), durationDistanceText(), MotoCarAppService, carDistance(), MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (4): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession

### Community 8 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.08
Nodes (4): CarAlert, CarHostAlerts, FreeDriveLimitSource, trailGpx()

### Community 13 - ".nearRoute"
Cohesion: 0.28
Nodes (4): CarPoiResultsScreen, RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.15
Nodes (11): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, SearchCallback (+3 more)

### Community 16 - "Composable"
Cohesion: 0.26
Nodes (19): CockpitManeuverIcon(), CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow(), profileLabel() (+11 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.15
Nodes (6): RecentTiles(), AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 25 - "CarPalette"
Cohesion: 0.08
Nodes (18): argb(), CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground() (+10 more)

### Community 26 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 28 - "CarMapRenderer"
Cohesion: 0.08
Nodes (3): CarMapRenderer, NightSignals, roundaboutZoomCap()

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.19
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.12
Nodes (16): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarLoopScreen, CarPoiCategoryScreen, CarRecentRoutesScreen (+8 more)

### Community 38 - "routeOverlapShare"
Cohesion: 0.10
Nodes (9): rideCurviness(), Geo, Match, OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN, OffRouteDetector (+1 more)

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "AppStorage"
Cohesion: 0.27
Nodes (3): placeKey(), AppStorage, Place

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "Modifier"
Cohesion: 0.23
Nodes (7): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing()

### Community 48 - "MapZ/app/Cockpit.kt"
Cohesion: 0.19
Nodes (4): curvyColor(), rideCurveCount(), RideShare, simplifyShape()

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHudExtras.kt"
Cohesion: 0.12
Nodes (8): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, EdgeGlowView

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.09
Nodes (13): CockpitStartButton(), pressScale(), PressScaleElement, CurveLayout, CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm (+5 more)

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.18
Nodes (24): Box, AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton() (+16 more)

### Community 83 - "OfflineMapsController"
Cohesion: 0.11
Nodes (8): Group, Info, Job, OfflineArea, OfflineMapsController, ListOfflineRegionsCallback, OfflineRegionStatusCallback, OfflineRegionDeleteCallback

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.14
Nodes (7): PlaceCandidate, RoadCandidate, RoadPicker, readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel(), FreeDriveInfoTest

### Community 88 - "Composable"
Cohesion: 0.13
Nodes (16): DirectionsSheet(), DirectionsTop(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HScrollRow() (+8 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.07
Nodes (14): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight (+6 more)

### Community 92 - ".createMap"
Cohesion: 0.12
Nodes (3): CarMapRecovery, carPixelRatioFor(), FreeDriveInfo

### Community 94 - "motonav/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 96 - "MapZ/app/Extras.kt"
Cohesion: 0.07
Nodes (16): fuelErrorText(), WeatherPoint, WeatherService, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch (+8 more)

### Community 98 - "Test"
Cohesion: 0.08
Nodes (13): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom() (+5 more)

### Community 99 - ".remember"
Cohesion: 0.11
Nodes (21): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), AltRouteCard(), BackButton(), CategoryChips(), dateText(), ElevationChart() (+13 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.17
Nodes (10): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), SkipStopChip() (+2 more)

### Community 196 - "Composable"
Cohesion: 0.19
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 197 - "GeoPoint"
Cohesion: 0.14
Nodes (5): RouteResult, Sign, SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "MapZ/app/Features.kt"
Cohesion: 0.05
Nodes (34): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, Lane, LaneAssist, laneHint() (+26 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (33): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+25 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.12
Nodes (13): RoadPlaqueView, RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL, SpeedState (+5 more)

### Community 202 - "Paint"
Cohesion: 0.29
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 205 - "RouteResult"
Cohesion: 0.27
Nodes (5): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), TrafficService

### Community 206 - "SpeedCamera"
Cohesion: 0.24
Nodes (6): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.10
Nodes (9): Cache, CurveProfile, Curve, Geo, GeoPoint, Match, NavigationEngine, PlaceSearch (+1 more)

### Community 209 - "Test"
Cohesion: 0.10
Nodes (8): acceptsResultFor(), crashSafeScope(), needsHideSchedule(), shouldCancelRerouteWhenOffline(), withoutRouteExtras(), writeTextAtomically(), offlineDeleteMessage(), NavSafetyTest

### Community 210 - "NavForegroundService"
Cohesion: 0.18
Nodes (3): NavForegroundService, NotifContent, arrivalClock()

### Community 211 - ".select"
Cohesion: 0.18
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "MapZ/app/MapMath.kt"
Cohesion: 0.19
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.16
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "Box"
Cohesion: 0.25
Nodes (3): Cache, CameraSearch, Result

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.08
Nodes (15): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography() (+7 more)

### Community 224 - "motonav/app/Cockpit.kt"
Cohesion: 0.16
Nodes (20): CockpitCardRow(), simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen() (+12 more)

### Community 225 - "PoiPanel"
Cohesion: 0.14
Nodes (25): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+17 more)

### Community 226 - "MotoCarSession"
Cohesion: 0.14
Nodes (3): CarNavigationSync, MotoCarSession, DefaultLifecycleObserver

### Community 227 - "MapZ/app/NavText.kt"
Cohesion: 0.20
Nodes (3): NavFitText(), numberWithUnit(), NavFitText()

### Community 228 - "LaneView"
Cohesion: 0.24
Nodes (5): LaneView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 234 - "GeoPoint"
Cohesion: 0.17
Nodes (5): GeoTarget, GeoUri, PendingGeo, GeoPoint, GeoUriTest

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "min"
Cohesion: 0.18
Nodes (4): Cache, CurvePoint, CurveProfile, FarRouteCtx

### Community 240 - "MainActivity"
Cohesion: 0.07
Nodes (5): MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, SplashIntro()

### Community 241 - "motonav/app/Cockpit.kt"
Cohesion: 0.29
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.21
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 247 - "Waypoint"
Cohesion: 0.24
Nodes (3): ActiveNav, AppSettings, Waypoint

### Community 254 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 267 - "SettingsScreen"
Cohesion: 0.32
Nodes (6): groupOpen(), SettingsGroupHeader(), SettingsScreen(), SettingSwitch(), toggleGroup(), VoiceRow()

### Community 269 - ".remember"
Cohesion: 0.18
Nodes (8): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), FuelStrip(), ManeuverIcon(), MapRoundButton(), rememberInBackground()

### Community 272 - "MapZ/app/NavigationEngine.kt"
Cohesion: 0.17
Nodes (6): AnnouncementPlanner, Curve, NavProgress, Sign, SpeedInterval, RouteApiLogicTest

### Community 275 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 278 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 280 - "SmoothFollower"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 282 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 288 - "curveSummaryText"
Cohesion: 0.40
Nodes (3): curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest

### Community 291 - "MapDrawerContent"
Cohesion: 0.47
Nodes (3): DrawerItem(), MapDrawerContent(), MapZMark()

### Community 303 - "ServerErrorKind"
Cohesion: 0.40
Nodes (5): RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

### Community 439 - "MapZ/app/OfflineMaps.kt"
Cohesion: 0.08
Nodes (8): CreateOfflineRegionCallback, OfflineRegionObserver, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 442 - ".update"
Cohesion: 0.12
Nodes (5): TrafficIncident, AltOffer, Prepared, Remapped, Utterance

### Community 446 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 464 - "Dp"
Cohesion: 0.13
Nodes (13): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+5 more)

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 493 - "RouteResult"
Cohesion: 0.15
Nodes (7): BeaconPlacement, curvySegments(), RouteResult, Item, NdwHazards, Key, RouteCalcCache

### Community 512 - "MapScreen"
Cohesion: 0.09
Nodes (15): curvinessDots(), MapScreen(), NetworkCallback, KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions(), enterMotion() (+7 more)

## Knowledge Gaps
- **115 isolated node(s):** `MONTHLY_CAP`, `NO_NETWORK`, `OTHER`, `SERVER_BUSY`, `MONTHLY_CAP` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 783 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **459 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `MapZ/app/MapScreen.kt`, `MapZ/app/SmoothFollower.kt`, `MapZ/app/NavForegroundService.kt`, `.remember`, `FollowMode`, `CarMapRenderer`, `userErrorText`, `PanelField`, `.reroute`, `MapZ/app/Cockpit.kt`, `point`, `OfflineMapsScreen`, `MapZ/app/Features.kt`, `.duplicatesOf`, `SpeedCamera`, `Test`, `Dp`, `GmNavigationOverlay`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `FollowerMath`, `Composable`, `CarLogicTest`, `.createMap`, `.build`, `Test`, `GeoPoint`, `GeoPoint`, `MapZ/app/CockpitMarker.kt`, `RouteResult`, `NavExtras.kt`, `min`, `MainActivity`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MONTHLY_CAP`, `NO_NETWORK`, `OTHER` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05480225988700565 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `NavSession` to `Test`, `MapZ/app/NavForegroundService.kt`, `NavSessionInstrumentedTest`, `VoiceGuide`, `CarPalette`, `routeOverlapShare`, `.reroute`, `.update`, `State`, `MapZ/app/Features.kt`, `Test`, `NavForegroundService`, `OfflineMapsController`, `.pick`, `CarLogicTest`, `MapZ/app/MotoTheme.kt`, `MotoCarSession`, `AltitudeFilter`, `.onFix`, `.setOnline`, `SpeedFilter`?**
  _High betweenness centrality (0.055) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.04847963281698221 - nodes in this community are weakly interconnected._