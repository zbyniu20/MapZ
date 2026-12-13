# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 196 files · ~241,947 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3871 nodes · 10240 edges · 580 communities (95 shown, 485 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 727 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `3190e929`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/MotoCarApp.kt
- MotoCarSession
- CameraGeometryTest
- MapZ/app/CockpitManeuverIcons.kt
- Review Focus
- .updateUnsafe
- NavSession
- MapZ/app/MapDrawer.kt
- NavSessionInstrumentedTest
- NavigationEngine
- RouteGradient
- .nearRoute
- .build
- AppStorage
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- Composable
- CarHud.kt
- userErrorText
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- Intent
- .build
- GeoPoint
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- MapZ/app/Features.kt
- State
- .zone
- CameraLogicTest
- MapZ/app/Cockpit.kt
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- FreeDriveInfo.kt
- MapZ/app/GmNav.kt
- RouteApi
- GmNavigationOverlay
- OfflineMapsController
- .finishedNearDestination
- NavSafetyTest
- CockpitManeuverIcon
- PressScaleNode
- Screen
- CarLogicTest
- .createMap
- MapZ/app/Net.kt
- MapZ/app/Extras.kt
- Test
- Composable
- GeoPoint
- motonav/app/MapMath.kt
- AltitudeFilter
- CarMapRenderer
- NavExtras.kt
- Place
- GeoPoint
- LaneHintTest
- GmNavigationOverlay
- RoadPlaqueView
- Canvas
- PoiSearch
- CockpitManeuverIcons
- NavForegroundService
- SpeechQueue
- NavigationEngine
- Instruction
- RouteResult
- .select
- MapZ/app/MapMath.kt
- motonav/app/ManeuverIcons.kt
- CameraPlacementTest
- MapZ/app/SmoothFollower.kt
- Composable
- Box
- MapZ/app/MotoTheme.kt
- MapZ/app/MainActivity.kt
- .build
- MapScreen
- PoiPanel
- CarNavSync.kt
- remember
- RouteApiLogicTest
- TripProgress
- .handleLocationUnsafe
- Gpx
- Test
- .parse
- SavedStateCodec.kt
- Screen
- min
- OffRouteDetectorTest
- .update
- .onCreate
- CarPalette
- MapScreen
- SpeedCamera
- CockpitManeuverIcons
- .onLoaded
- Roundabout
- FollowerMath
- CarHazardPill
- SpeedFilter
- FastestRulesTest
- MapZ/app/SmoothFollower.kt
- Bitmap
- Test
- MapStyleTweaks
- Ride
- RouteGradient
- PanelField
- Theme.kt
- .build
- .loadStyle
- VoiceGuide
- CarTopCard
- RouteBubbles
- NavSafety.kt
- .item
- motonav/app/Features.kt
- OfflineRegionObserver
- CameraLogic.kt
- CurveSeries
- Gpx
- .utteranceEnded
- carFont
- .search
- SettingsScreen
- AppIcon
- Typeface
- README.md
- LaneView
- MapZ/app/MapDialogs.kt
- MapZ/app/Cockpit.kt
- .onCreate
- Typeface
- .lanesFor
- .toInfo
- .setOnline
- .pick
- .finishedNearDestination
- UtteranceProgressListener
- motonav/app/OfflineMaps.kt
- .reroute
- SearchPurpose
- SearchPurpose
- GpxTest
- CarBanner
- CarMapRecoveryTest.kt
- MapZ/app/CockpitFx.kt
- CarTestModeTest.kt
- .build
- curveSummaryShort
- NavView
- MapStyleTweaks
- CarHudExtras.kt
- .bitmap
- OfflineRegionDeleteCallback
- OfflineMapsScreen
- RouteResult
- SpeechOut
- MotoCarAppService
- AnnouncementPlanner
- ListOfflineRegionsCallback
- .collection
- SearchCallback
- OfflineRegionDeleteCallback
- .scheduleRetry
- CameraKind
- motonav/app/Net.kt

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 134 edges
2. `CarMapRenderer` - 117 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `MapScreen()` - 62 edges
6. `MapScreen()` - 59 edges
7. `RouteResult` - 53 edges
8. `NavigationEngine` - 52 edges
9. `GeoPoint` - 47 edges
10. `CarMapRenderer` - 42 edges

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

## Communities (580 total, 485 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.08
Nodes (6): carDistance(), CarIcons, durationDistanceText(), plural(), carDistance(), distanceText()

### Community 1 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (4): TrafficIncident, AnnouncementPlanner, NavSession, AppSettings

### Community 8 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.10
Nodes (9): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), ManeuverIcon(), SplashIntro(), DrawerItem(), MapDrawerContent() (+1 more)

### Community 13 - ".nearRoute"
Cohesion: 0.33
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 16 - "AppStorage"
Cohesion: 0.15
Nodes (5): routeKey(), ActiveNav, AppStorage, SavedRoute, Waypoint

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.14
Nodes (6): RecentTiles(), PlaceSearch, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "Composable"
Cohesion: 0.31
Nodes (18): CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow(), profileLabel(), RecentPlacesScreen() (+10 more)

### Community 25 - "CarHud.kt"
Cohesion: 0.20
Nodes (6): argb(), CarCurveCard, CarDims, ShapeView, SpeedGaugeView, TurnRingView

### Community 26 - "userErrorText"
Cohesion: 0.20
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 36 - ".build"
Cohesion: 0.15
Nodes (14): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+6 more)

### Community 38 - "GeoPoint"
Cohesion: 0.09
Nodes (14): BeaconPlacement, rideCurviness(), Curve, Geo, GeoPoint, Match, NavProgress, OffRouteDecision (+6 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "MapZ/app/Features.kt"
Cohesion: 0.16
Nodes (11): climbOf(), Curviness, curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+3 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "CameraLogicTest"
Cohesion: 0.13
Nodes (3): CameraReturn, ZoomFilter, CameraLogicTest

### Community 48 - "MapZ/app/Cockpit.kt"
Cohesion: 0.29
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "FreeDriveInfo.kt"
Cohesion: 0.14
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.12
Nodes (11): CockpitStartButton(), CurveLayout, CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm, SpeedGauge(), ClassicColors (+3 more)

### Community 80 - "RouteApi"
Cohesion: 0.10
Nodes (12): AvoidOptions, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteApi, RouteServerException (+4 more)

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.21
Nodes (18): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+10 more)

### Community 85 - "NavSafetyTest"
Cohesion: 0.16
Nodes (5): needsHideSchedule(), resumeStampStale(), writeTextAtomically(), offlineDeleteMessage(), NavSafetyTest

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.11
Nodes (6): CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 95 - "MapZ/app/Net.kt"
Cohesion: 0.21
Nodes (3): await(), Callback, Net

### Community 96 - "MapZ/app/Extras.kt"
Cohesion: 0.07
Nodes (16): fuelErrorText(), WeatherPoint, WeatherService, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch (+8 more)

### Community 98 - "Test"
Cohesion: 0.12
Nodes (7): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.07
Nodes (40): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), AltRouteCard(), BackButton(), CategoryChips() (+32 more)

### Community 101 - "motonav/app/MapMath.kt"
Cohesion: 0.12
Nodes (4): MapLayers, MapHelpers, routeWidth(), ZoomHysteresis

### Community 102 - "AltitudeFilter"
Cohesion: 0.12
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.16
Nodes (11): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+3 more)

### Community 196 - "Place"
Cohesion: 0.21
Nodes (4): PlaceSearch, placeKey(), Place, CombinedSearch

### Community 197 - "GeoPoint"
Cohesion: 0.12
Nodes (5): GeoPoint, SpeedInterval, AvoidOptions, RouteApi, RouteBubbles

### Community 198 - "LaneHintTest"
Cohesion: 0.24
Nodes (4): Lane, laneHint(), laneHintOrAny(), LaneHintTest

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (31): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveStrip(), RecSpeedBadge(), Lane, AltRouteCard() (+23 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.11
Nodes (15): RoadPlaqueView, RoadPlaque(), SpeedSign(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY (+7 more)

### Community 204 - "PoiSearch"
Cohesion: 0.12
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 205 - "CockpitManeuverIcons"
Cohesion: 0.22
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.11
Nodes (10): CurveSeries, FuelSearch, FuelStation, Curve, Geo, Match, NavigationEngine, RouteResult (+2 more)

### Community 209 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 210 - "RouteResult"
Cohesion: 0.11
Nodes (19): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+11 more)

### Community 211 - ".select"
Cohesion: 0.18
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "MapZ/app/MapMath.kt"
Cohesion: 0.19
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.16
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 217 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.23
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "Box"
Cohesion: 0.29
Nodes (4): Box, Cache, CameraSearch, Result

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.10
Nodes (13): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography() (+5 more)

### Community 222 - "MapZ/app/MainActivity.kt"
Cohesion: 0.07
Nodes (3): MainActivity, FileSourceCallback, MainActivity

### Community 224 - "MapScreen"
Cohesion: 0.12
Nodes (24): CockpitCardRow(), simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen() (+16 more)

### Community 225 - "PoiPanel"
Cohesion: 0.11
Nodes (27): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+19 more)

### Community 227 - "remember"
Cohesion: 0.18
Nodes (3): NavFitText(), numberWithUnit(), rememberInBackground()

### Community 234 - ".parse"
Cohesion: 0.07
Nodes (9): GeoTarget, GeoUri, PendingGeo, NetworkCallback, NavForegroundService, NotifContent, Stat(), TripSummaryCard() (+1 more)

### Community 235 - "SavedStateCodec.kt"
Cohesion: 0.23
Nodes (5): decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), SavedStateCodecTest

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "min"
Cohesion: 0.13
Nodes (6): Cache, CurvePoint, CurveProfile, FarRouteCtx, Cache, CurveProfile

### Community 243 - "CarPalette"
Cohesion: 0.27
Nodes (5): CarPalette, carPanel(), carPanelBackground(), CarTripPanel, rgb()

### Community 244 - "MapScreen"
Cohesion: 0.11
Nodes (13): PhoneZoom, FollowInputs, MapScreen(), MapUiState, KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions() (+5 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.27
Nodes (3): Group, Info, OfflineArea

### Community 250 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 254 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.19
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 261 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 264 - "RouteGradient"
Cohesion: 0.15
Nodes (3): RouteGradient, RouteNear, RouteNearTest

### Community 265 - "PanelField"
Cohesion: 0.21
Nodes (7): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs

### Community 276 - "NavSafety.kt"
Cohesion: 0.22
Nodes (4): acceptsResultFor(), crashSafeScope(), shouldCancelRerouteWhenOffline(), withoutRouteExtras()

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 282 - "CameraLogic.kt"
Cohesion: 0.13
Nodes (5): FollowMode, HEADING, NORTH_UP, OFF, RouteCompare

### Community 291 - "carFont"
Cohesion: 0.25
Nodes (4): carFont(), CarIdlePanel, CarStationPrompt, CarAltOfferCard

### Community 295 - "SettingsScreen"
Cohesion: 0.32
Nodes (6): groupOpen(), SettingsGroupHeader(), SettingsScreen(), SettingSwitch(), toggleGroup(), VoiceRow()

### Community 302 - "LaneView"
Cohesion: 0.24
Nodes (5): LaneView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 303 - "MapZ/app/MapDialogs.kt"
Cohesion: 0.39
Nodes (4): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog()

### Community 307 - "MapZ/app/Cockpit.kt"
Cohesion: 0.22
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape()

### Community 316 - ".onCreate"
Cohesion: 0.25
Nodes (3): FileSourceCallback, MotoTheme(), SplashIntro()

### Community 337 - ".pick"
Cohesion: 0.26
Nodes (4): CarAlert, CarAlertPicker, CarHostAlerts, CarAlertPickerTest

### Community 439 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.22
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 442 - ".reroute"
Cohesion: 0.14
Nodes (3): TrafficIncident, Prepared, Remapped

### Community 446 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 457 - "CarBanner"
Cohesion: 0.33
Nodes (6): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE

### Community 464 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.09
Nodes (19): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+11 more)

### Community 481 - "curveSummaryShort"
Cohesion: 0.40
Nodes (3): curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest

### Community 484 - "MapStyleTweaks"
Cohesion: 0.23
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 485 - "CarHudExtras.kt"
Cohesion: 0.19
Nodes (3): CarLaneRow, EdgeGlowView, LimitSignView

### Community 493 - "RouteResult"
Cohesion: 0.16
Nodes (7): RouteResult, Item, NdwHazards, Key, RouteCalcCache, Key, RouteCalcCache

### Community 569 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

## Knowledge Gaps
- **115 isolated node(s):** `NO_GPS`, `NO_NET`, `REROUTING`, `EURO`, `MOTORWAY` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 797 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **485 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `CarMapRenderer` connect `CarMapRenderer` to `.updateUnsafe`, `.loadStyle`, `AppStorage`, `MapZ/app/MapLayers.kt`, `CarTopCard`, `CarHud.kt`, `Intent`, `carFont`, `.build`, `.search`, `GeoPoint`, `.scheduleRetry`, `NavSession`, `CarBanner`, `FreeDriveInfo.kt`, `MapLibreMap`, `Instruction`, `RouteResult`, `CarLogicTest`, `.build`, `.createMap`, `CarNavSync.kt`, `GeoPoint`, `CarHudExtras.kt`, `.update`, `CarPalette`, `SpeedCamera`, `CarHazardPill`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `NO_GPS`, `NO_NET`, `REROUTING` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08258258258258258 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `NavSession` to `Test`, `.updateUnsafe`, `NavSessionInstrumentedTest`, `.build`, `AppStorage`, `NavSafety.kt`, `CarMapRenderer`, `GeoPoint`, `State`, `.reroute`, `.setOnline`, `.pick`, `Instruction`, `OfflineMapsController`, `.build`, `MapZ/app/MotoTheme.kt`, `.createMap`, `CarNavSync.kt`, `CarHudExtras.kt`, `AltitudeFilter`, `.handleLocationUnsafe`, `MapZ/app/NavForegroundService.kt`, `.update`, `SpeechOut`, `CarPalette`, `CarHazardPill`, `SpeedFilter`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.051577152600170505 - nodes in this community are weakly interconnected._