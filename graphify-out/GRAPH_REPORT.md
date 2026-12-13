# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 190 files · ~240,104 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3818 nodes · 10140 edges · 553 communities (93 shown, 460 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 716 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ab5b3f09`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GeoPoint
- MapZ/app/MotoCarApp.kt
- CameraGeometryTest
- MapZ/app/SmoothFollower.kt
- Review Focus
- .updateUnsafe
- NavSession
- MapZ/app/NavForegroundService.kt
- NavSessionInstrumentedTest
- NavigationEngine
- MotoCarSession
- .nearRoute
- .build
- Composable
- MapZ/app/CarMapRenderer.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- LaneHintTest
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
- .reroute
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
- .remember
- PressScaleNode
- Screen
- CarLogicTest
- .backoffMs
- motonav/app/MapDrawer.kt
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
- PoiCategory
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
- RectF
- motonav/app/NavigationEngine.kt
- CameraPlacementTest
- FollowerMath
- .pick
- Composable
- Box
- MapZ/app/MotoTheme.kt
- MapZ/app/Features.kt
- PhoneZoom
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
- .onCreate
- .setOnline
- MapZ/app/RouteBubbles.kt
- Bitmap
- CockpitManeuverIcons
- .onLoaded
- Roundabout
- GeoPoint
- SpeedFilter
- FuelSearch
- Test
- .item
- MapScreen
- RouteGradient
- MainActivity
- NavSafety.kt
- MainActivity
- DrawerItem
- RouteApiLogicTest
- OfflineMapsController
- MapStyleTweaks
- .finishedNearDestination
- OfflineRegionObserver
- Theme.kt
- motonav/app/Features.kt
- SmoothFollower
- FollowMode
- .alongRoute
- Gpx
- curveSummaryText
- Typeface
- .search
- WeatherService
- CurveSeries
- README.md
- ListOfflineRegionsCallback
- .lanesFor
- CameraKind
- State
- Typeface
- CameraKind
- SearchCallback
- motonav/app/Net.kt
- .duplicatesOf
- MapZ/app/GmNav.kt
- SearchPurpose
- SearchPurpose
- CarMapRecoveryTest.kt
- Composable
- Context
- CarTestModeTest.kt
- .build
- MapStyleTweaks
- OfflineRegion
- RouteResult
- NetworkCallback
- CarHud.kt
- .collection
- OfflineRegionStatus

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 133 edges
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
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Features.kt
- `MapScreen()` --calls--> `motionResize()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Motion.kt
- `MapScreen()` --calls--> `PanelPrefs`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/PanelPrefs.kt
- `CarSearchScreen` --references--> `Job`  [EXTRACTED]
  com/motonav/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavForegroundService` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavForegroundService.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (553 total, 460 thin omitted)

### Community 0 - "GeoPoint"
Cohesion: 0.20
Nodes (4): geometryOnRoute(), GeoPoint, PlaceSearch, RouteBubbles

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (7): carDistance(), CarIcons, durationDistanceText(), MotoCarAppService, plural(), carDistance(), distanceText()

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.09
Nodes (5): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession, State

### Community 12 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 13 - ".nearRoute"
Cohesion: 0.33
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 16 - "Composable"
Cohesion: 0.11
Nodes (28): AppIcon, CockpitManeuverIcon(), OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), formatDuration(), formatKm() (+20 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.14
Nodes (6): RecentTiles(), AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "LaneHintTest"
Cohesion: 0.24
Nodes (4): Lane, laneHint(), laneHintOrAny(), LaneHintTest

### Community 25 - "CarPalette"
Cohesion: 0.08
Nodes (18): argb(), CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground() (+10 more)

### Community 26 - "MapZ/app/Net.kt"
Cohesion: 0.21
Nodes (3): await(), Callback, Net

### Community 28 - "CarMapRenderer"
Cohesion: 0.06
Nodes (4): CarMapRenderer, carPixelRatioFor(), NightSignals, FreeDriveInfo

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.19
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.14
Nodes (15): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+7 more)

### Community 38 - "routeOverlapShare"
Cohesion: 0.11
Nodes (9): AnnouncementPlanner, Curve, NavProgress, OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN, routeOverlapShare() (+1 more)

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "Place"
Cohesion: 0.09
Nodes (10): PlaceSearch, placeKey(), routeKey(), ActiveNav, AppSettings, AppStorage, Place, SavedRoute (+2 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 48 - "MapZ/app/Cockpit.kt"
Cohesion: 0.22
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape()

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHudExtras.kt"
Cohesion: 0.12
Nodes (8): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, EdgeGlowView

### Community 77 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.06
Nodes (26): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+18 more)

### Community 80 - "Test"
Cohesion: 0.11
Nodes (3): CameraReturn, ZoomFilter, CameraLogicTest

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.15
Nodes (22): CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit(), RecordButton() (+14 more)

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.15
Nodes (7): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveInfoTest

### Community 88 - ".remember"
Cohesion: 0.10
Nodes (26): Box, FreeDriveLimitSign(), FreeDrivePanel(), MapScreen(), KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions() (+18 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.07
Nodes (14): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight (+6 more)

### Community 95 - "motonav/app/MapDrawer.kt"
Cohesion: 0.07
Nodes (12): SpeedGauge(), enterMotion(), motionResize(), MotionTokens, rememberInBackground(), SplashIntro(), CockpitManeuverIcon(), DrawerItem() (+4 more)

### Community 96 - "MapZ/app/Extras.kt"
Cohesion: 0.13
Nodes (8): fuelErrorText(), samplePointsAlong(), TrafficService, curveSummaryShort(), fuelErrorText(), TrafficService, WeatherPoint, WeatherService

### Community 98 - "Test"
Cohesion: 0.08
Nodes (13): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom() (+5 more)

### Community 99 - ".remember"
Cohesion: 0.09
Nodes (24): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), AltRouteCard(), BackButton(), CategoryChips() (+16 more)

### Community 101 - "RouteApi"
Cohesion: 0.09
Nodes (12): AvoidOptions, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteApi, RouteServerException (+4 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 103 - "CarMapRenderer"
Cohesion: 0.06
Nodes (6): CarMapRenderer, googleStyleZoom(), RouteGradient, FollowFrame, FrameGate, SmoothFollower

### Community 109 - "NavExtras.kt"
Cohesion: 0.20
Nodes (11): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+3 more)

### Community 196 - "Composable"
Cohesion: 0.19
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 197 - "GeoPoint"
Cohesion: 0.16
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "PoiCategory"
Cohesion: 0.12
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (32): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+24 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.12
Nodes (13): RoadPlaqueView, RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL, SpeedState (+5 more)

### Community 202 - "Paint"
Cohesion: 0.27
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 205 - "RouteResult"
Cohesion: 0.38
Nodes (3): FuelSearch, FuelStation, geometryOnRoute()

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.12
Nodes (7): Cache, CurveProfile, ElevationService, Curve, Geo, Match, NavigationEngine

### Community 209 - "Test"
Cohesion: 0.18
Nodes (4): needsHideSchedule(), writeTextAtomically(), offlineDeleteMessage(), NavSafetyTest

### Community 210 - "NavForegroundService"
Cohesion: 0.16
Nodes (3): NavForegroundService, NotifContent, arrivalClock()

### Community 211 - ".select"
Cohesion: 0.20
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "RectF"
Cohesion: 0.09
Nodes (6): MapHelpers, routeWidth(), ZoomHysteresis, MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.16
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "Box"
Cohesion: 0.28
Nodes (3): Cache, CameraSearch, Result

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.11
Nodes (10): amberScheme(), Cockpit, CockpitMode, CockpitPalette, cockpitTypography(), MotoTheme(), ThemeState, variableFamily() (+2 more)

### Community 222 - "MapZ/app/Features.kt"
Cohesion: 0.18
Nodes (12): climbOf(), Curviness, curvinessDots(), curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel() (+4 more)

### Community 224 - "motonav/app/Cockpit.kt"
Cohesion: 0.14
Nodes (20): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare, CockpitCardRow(), simplifyShape(), BackButton() (+12 more)

### Community 225 - "PoiPanel"
Cohesion: 0.29
Nodes (15): CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider() (+7 more)

### Community 227 - "MapZ/app/NavText.kt"
Cohesion: 0.25
Nodes (3): altitudeLabel(), NavFitText(), numberWithUnit()

### Community 228 - "LaneView"
Cohesion: 0.24
Nodes (5): LaneView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 234 - "GeoPoint"
Cohesion: 0.16
Nodes (4): GeoTarget, GeoUri, PendingGeo, GeoUriTest

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "min"
Cohesion: 0.17
Nodes (4): Cache, CurvePoint, CurveProfile, FarRouteCtx

### Community 240 - ".onCreate"
Cohesion: 0.15
Nodes (4): FileSourceCallback, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.21
Nodes (5): Group, Info, OfflineArea, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 249 - "GeoPoint"
Cohesion: 0.19
Nodes (6): BeaconPlacement, rideCurviness(), Geo, GeoPoint, Match, OffRouteDetector

### Community 261 - "MapScreen"
Cohesion: 0.10
Nodes (20): CockpitStartButton(), CategoryChips(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), roadClassZoom(), variantLineColor(), BottomPanel() (+12 more)

### Community 264 - "RouteGradient"
Cohesion: 0.16
Nodes (3): RouteGradient, RouteNear, RouteNearTest

### Community 266 - "NavSafety.kt"
Cohesion: 0.25
Nodes (4): acceptsResultFor(), crashSafeScope(), shouldCancelRerouteWhenOffline(), withoutRouteExtras()

### Community 269 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 273 - "OfflineMapsController"
Cohesion: 0.19
Nodes (4): OfflineMapsController, OfflineRegionDeleteCallback, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 275 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (23): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), LaneAssist, overpass(), overpassFast() (+15 more)

### Community 280 - "SmoothFollower"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 282 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 286 - ".alongRoute"
Cohesion: 0.39
Nodes (3): CameraSearch, samplePointsAlong(), SpeedCamera

### Community 288 - "curveSummaryText"
Cohesion: 0.40
Nodes (3): curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest

### Community 307 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

### Community 316 - "State"
Cohesion: 0.17
Nodes (5): TrafficIncident, AltOffer, State, TripSummary, Utterance

### Community 322 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

### Community 341 - "MapZ/app/GmNav.kt"
Cohesion: 0.17
Nodes (3): CockpitStartButton(), AltitudeChip(), ClassicColors

### Community 446 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 464 - "Composable"
Cohesion: 0.33
Nodes (4): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog()

### Community 465 - "Context"
Cohesion: 0.38
Nodes (3): Ride, RidePoint, RideStore

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 493 - "RouteResult"
Cohesion: 0.16
Nodes (7): RouteResult, Item, NdwHazards, Key, RouteCalcCache, Key, RouteCalcCache

## Knowledge Gaps
- **115 isolated node(s):** `FIXED`, `SECTION_START`, `SECTION_END`, `FUEL`, `FOOD` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 782 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **460 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `Test`, `.updateUnsafe`, `MapZ/app/NavForegroundService.kt`, `NavSessionInstrumentedTest`, `NavSafety.kt`, `VoiceGuide`, `CarPalette`, `CarMapRenderer`, `.reroute`, `CarNavSync.kt`, `.update`, `State`, `Context`, `NavForegroundService`, `OfflineMapsController`, `.pick`, `CarLogicTest`, `.build`, `MapZ/app/MotoTheme.kt`, `AltitudeFilter`, `.onFix`, `.setOnline`, `GeoPoint`, `SpeedFilter`, `.start`?**
  _High betweenness centrality (0.133) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `FIXED`, `SECTION_START`, `SECTION_END` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07439024390243902 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `.remember` to `NetworkCallback`, `MapZ/app/MapScreen.kt`, `MapZ/app/SmoothFollower.kt`, `.updateUnsafe`, `Composable`, `FollowMode`, `CarMapRenderer`, `userErrorText`, `PanelField`, `.reroute`, `MapZ/app/Cockpit.kt`, `.collection`, `.duplicatesOf`, `SpeedCamera`, `Test`, `Composable`, `GmNavigationOverlay`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `CarLogicTest`, `.build`, `MapZ/app/Features.kt`, `PhoneZoom`, `motonav/app/MapDrawer.kt`, `Test`, `GeoPoint`, `GeoPoint`, `MapZ/app/CockpitMarker.kt`, `NavExtras.kt`, `min`, `.onCreate`, `GeoPoint`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.053821800090456805 - nodes in this community are weakly interconnected._