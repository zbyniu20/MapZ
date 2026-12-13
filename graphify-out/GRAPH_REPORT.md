# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 191 files · ~240,483 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3825 nodes · 10155 edges · 560 communities (94 shown, 466 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 715 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `82130179`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/MotoCarApp.kt
- MapZ/app/MotoCarApp.kt
- CameraGeometryTest
- MapZ/app/SmoothFollower.kt
- Review Focus
- NavSession
- MapZ/app/NavForegroundService.kt
- NavSessionInstrumentedTest
- NavigationEngine
- RouteGradient
- .nearRoute
- .build
- AppStorage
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
- MapZ/app/Features.kt
- GeoPoint
- .zone
- VoiceGuide
- MapZ/app/Cockpit.kt
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHudExtras.kt
- MapZ/app/GmNav.kt
- CameraLogicTest
- GmNavigationOverlay
- OfflineMapsController
- .finishedNearDestination
- FreeDriveInfo.kt
- Composable
- PressScaleNode
- Screen
- CarLogicTest
- remember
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
- LaneHintTest
- GmNavigationOverlay
- RoadPlaqueView
- Paint
- PoiSearch
- RouteResult
- SpeedCamera
- SpeechQueue
- NavigationEngine
- Test
- PoiCategory
- .select
- MapZ/app/MapMath.kt
- CameraPlacementTest
- SmoothFollower
- GeoPoint
- Composable
- Box
- MapZ/app/MotoTheme.kt
- .build
- motonav/app/Cockpit.kt
- PoiPanel
- MotoCarSession
- MapZ/app/GmNav.kt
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
- motonav/app/Cockpit.kt
- .setOnline
- Instruction
- Bitmap
- CockpitManeuverIcons
- .onLoaded
- Roundabout
- MapZ/app/VoiceGuide.kt
- SpeedFilter
- GeoTarget
- SmoothFollower
- FuelSearch
- Test
- .item
- Ride
- RouteGradient
- MainActivity
- MapZ/app/MapDialogs.kt
- MainActivity
- cockpitPanelShape
- MapZ/app/NavigationEngine.kt
- OfflineRegionDeleteCallback
- MapStyleTweaks
- MapZ/app/Motion.kt
- MapZ/app/OfflineMaps.kt
- FailureKind
- motonav/app/Features.kt
- OfflineRegionObserver
- CameraLogic.kt
- AppIcon
- Gpx
- Lane
- LatLngBounds
- .search
- UtteranceProgressListener
- CurveStrip
- README.md
- .parse
- ServerErrorKind
- State
- Typeface
- Theme.kt
- CockpitMarker
- WeatherService
- MapZ/app/Screens.kt
- motonav/app/OfflineMaps.kt
- .update
- .alongRoute
- SearchPurpose
- CarMapRecoveryTest.kt
- Dp
- CarTestModeTest.kt
- MapStyleTweaks
- RouteResult
- ListOfflineRegionsCallback
- MapScreen
- NetworkCallback
- CameraKind
- CameraKind
- SearchCallback
- .parse
- CarBanner
- OfflineRegionDeleteCallback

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

## Communities (560 total, 466 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.09
Nodes (6): carDistance(), CarIcons, durationDistanceText(), MotoCarAppService, DefaultLifecycleObserver, plural()

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (4): carDistance(), MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 8 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.05
Nodes (8): CarAlert, CarAlertPicker, CarHostAlerts, NavForegroundService, NotifContent, arrivalClock(), CarAlertPickerTest, NavForegroundService

### Community 13 - ".nearRoute"
Cohesion: 0.19
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 16 - "AppStorage"
Cohesion: 0.05
Nodes (43): AppIcon, CockpitManeuverIcon(), OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), formatDuration(), formatKm() (+35 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.16
Nodes (5): AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 25 - "CarPalette"
Cohesion: 0.07
Nodes (19): argb(), CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground() (+11 more)

### Community 26 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 28 - "CarMapRenderer"
Cohesion: 0.05
Nodes (4): CarMapRenderer, carPixelRatioFor(), NightSignals, FreeDriveInfo

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.23
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.14
Nodes (15): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+7 more)

### Community 38 - "routeOverlapShare"
Cohesion: 0.13
Nodes (7): BeaconPlacement, rideCurviness(), Geo, GeoPoint, Match, OffRouteDetector, routeOverlapShare()

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "MapZ/app/Features.kt"
Cohesion: 0.17
Nodes (12): climbOf(), Curviness, curvinessDots(), curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel() (+4 more)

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
Cohesion: 0.10
Nodes (9): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, EdgeGlowView (+1 more)

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.09
Nodes (17): CockpitStartButton(), pressScale(), PressScaleElement, CurveLayout, normalizeShape(), ShapeNorm, AuroraShader, cockpitAurora() (+9 more)

### Community 80 - "CameraLogicTest"
Cohesion: 0.09
Nodes (4): CameraReturn, RouteCompare, ZoomFilter, CameraLogicTest

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.21
Nodes (16): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+8 more)

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.13
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 88 - "Composable"
Cohesion: 0.14
Nodes (22): DirectionsSheet(), DirectionsTop(), Box, RecentTiles(), RecordButton(), BottomPanel(), BrowseTop(), ChipButton() (+14 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.07
Nodes (12): CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight, CarStatusPicker, FrameMotionGate (+4 more)

### Community 94 - "motonav/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 95 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.15
Nodes (4): SplashIntro(), DrawerItem(), MapDrawerContent(), MapZMark()

### Community 96 - "MapZ/app/Extras.kt"
Cohesion: 0.11
Nodes (8): curveSummaryShort(), fuelErrorText(), TrafficService, curveSummaryShort(), fuelErrorText(), TrafficService, WeatherPoint, WeatherService

### Community 98 - "Test"
Cohesion: 0.12
Nodes (7): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), roadClassZoom(), MapMathTest

### Community 99 - ".remember"
Cohesion: 0.11
Nodes (21): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), AltRouteCard(), BackButton(), CategoryChips(), dateText(), drawLaneArrow() (+13 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.24
Nodes (10): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+2 more)

### Community 196 - "Composable"
Cohesion: 0.19
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 197 - "GeoPoint"
Cohesion: 0.16
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "LaneHintTest"
Cohesion: 0.25
Nodes (3): laneHint(), laneHintOrAny(), LaneHintTest

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.09
Nodes (35): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+27 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.12
Nodes (14): RoadPlaque(), SpeedSign(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL (+6 more)

### Community 202 - "Paint"
Cohesion: 0.27
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 205 - "RouteResult"
Cohesion: 0.32
Nodes (4): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong()

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.14
Nodes (6): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine

### Community 209 - "Test"
Cohesion: 0.10
Nodes (8): acceptsResultFor(), crashSafeScope(), needsHideSchedule(), shouldCancelRerouteWhenOffline(), withoutRouteExtras(), writeTextAtomically(), offlineDeleteMessage(), NavSafetyTest

### Community 210 - "PoiCategory"
Cohesion: 0.13
Nodes (12): PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING, MOTO_PARKING (+4 more)

### Community 211 - ".select"
Cohesion: 0.18
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "MapZ/app/MapMath.kt"
Cohesion: 0.17
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 217 - "SmoothFollower"
Cohesion: 0.14
Nodes (5): Along, FollowerMath, FollowFrame, FrameGate, SmoothFollower

### Community 218 - "GeoPoint"
Cohesion: 0.22
Nodes (5): geometryOnRoute(), samplePointsAlong(), TrafficIncident, GeoPoint, RouteBubbles

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "Box"
Cohesion: 0.29
Nodes (3): Cache, CameraSearch, Result

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.10
Nodes (11): amberScheme(), Cockpit, CockpitMode, CockpitPalette, CockpitShape, cockpitTypography(), MotoTheme(), ThemeState (+3 more)

### Community 223 - ".build"
Cohesion: 0.15
Nodes (3): ManeuverCarpet, P, MapLayers

### Community 224 - "motonav/app/Cockpit.kt"
Cohesion: 0.12
Nodes (24): simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RecentTiles(), RideDetailScreen() (+16 more)

### Community 225 - "PoiPanel"
Cohesion: 0.11
Nodes (28): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+20 more)

### Community 227 - "MapZ/app/GmNav.kt"
Cohesion: 0.10
Nodes (6): SpeedGauge(), NavFitText(), numberWithUnit(), Stat(), TripSummaryCard(), ClassicColors

### Community 228 - "LaneView"
Cohesion: 0.25
Nodes (4): LaneView, Head, LaneArrowShape, Shape

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "min"
Cohesion: 0.17
Nodes (4): Cache, CurvePoint, CurveProfile, FarRouteCtx

### Community 240 - ".onCreate"
Cohesion: 0.15
Nodes (4): FileSourceCallback, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 241 - "motonav/app/Cockpit.kt"
Cohesion: 0.21
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 244 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.26
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 254 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 259 - "Test"
Cohesion: 0.12
Nodes (6): EtaTracker, curveSummaryText(), CurveSummaryTextTest, EtaTrackerTest, FastestRulesTest, NavTuningArrivalTest

### Community 261 - "Ride"
Cohesion: 0.38
Nodes (3): Ride, RidePoint, RideStore

### Community 264 - "RouteGradient"
Cohesion: 0.15
Nodes (3): RouteGradient, RouteNear, RouteNearTest

### Community 266 - "MapZ/app/MapDialogs.kt"
Cohesion: 0.39
Nodes (4): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog()

### Community 269 - "cockpitPanelShape"
Cohesion: 0.27
Nodes (7): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), ChamferShape, cockpitPanelShape(), cockpitRoundShape()

### Community 272 - "MapZ/app/NavigationEngine.kt"
Cohesion: 0.12
Nodes (10): AnnouncementPlanner, Curve, NavProgress, OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN, Sign (+2 more)

### Community 275 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 276 - "MapZ/app/Motion.kt"
Cohesion: 0.32
Nodes (5): enterMotion(), motionEnter(), motionExit(), motionResize(), MotionTokens

### Community 278 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 282 - "CameraLogic.kt"
Cohesion: 0.18
Nodes (5): FollowMode, HEADING, NORTH_UP, OFF, PhoneZoom

### Community 288 - "Lane"
Cohesion: 0.48
Nodes (3): distToSegment(), Lane, LaneAssist

### Community 299 - "CurveStrip"
Cohesion: 0.16
Nodes (4): CurveSeries, CurveStrip(), RecSpeedBadge(), NavigationOverlay()

### Community 303 - "ServerErrorKind"
Cohesion: 0.40
Nodes (5): RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

### Community 439 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 442 - ".update"
Cohesion: 0.11
Nodes (3): TrafficIncident, AltOffer, Utterance

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 464 - "Dp"
Cohesion: 0.18
Nodes (9): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+1 more)

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 493 - "RouteResult"
Cohesion: 0.16
Nodes (7): RouteResult, Item, NdwHazards, Key, RouteCalcCache, Key, RouteCalcCache

### Community 512 - "MapScreen"
Cohesion: 0.11
Nodes (8): MapScreen(), KeepScreenOn(), rampZoomCap(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions(), roundaboutZoomCap(), WaypointMarkers

### Community 535 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

### Community 536 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

## Knowledge Gaps
- **115 isolated node(s):** `RATE_LIMIT`, `MONTHLY_CAP`, `UNAVAILABLE`, `NO_NETWORK`, `SERVER_BUSY` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 786 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **466 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `Test`, `Ride`, `MapZ/app/NavForegroundService.kt`, `NavSessionInstrumentedTest`, `CarPalette`, `routeOverlapShare`, `GeoPoint`, `.update`, `State`, `Test`, `OfflineMapsController`, `CarLogicTest`, `MapZ/app/MotoTheme.kt`, `MotoCarSession`, `AltitudeFilter`, `MapZ/app/NavSession.kt`, `.setOnline`, `MapZ/app/VoiceGuide.kt`, `SpeedFilter`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `RATE_LIMIT`, `MONTHLY_CAP`, `UNAVAILABLE` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0873015873015873 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `NetworkCallback`, `MapZ/app/MapScreen.kt`, `MapZ/app/SmoothFollower.kt`, `MapZ/app/MapDialogs.kt`, `AppStorage`, `MapZ/app/Motion.kt`, `CameraLogic.kt`, `CarMapRenderer`, `userErrorText`, `routeOverlapShare`, `PanelField`, `SunTimesTest`, `MapZ/app/Features.kt`, `GeoPoint`, `MapZ/app/Cockpit.kt`, `SpeedCamera`, `CameraLogicTest`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `Composable`, `.build`, `Test`, `MapZ/app/GmNav.kt`, `GeoPoint`, `MapZ/app/CockpitMarker.kt`, `NavExtras.kt`, `min`, `.onCreate`, `Instruction`, `GeoTarget`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06852497096399536 - nodes in this community are weakly interconnected._