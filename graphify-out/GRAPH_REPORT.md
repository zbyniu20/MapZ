# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 196 files · ~241,905 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3871 nodes · 10241 edges · 566 communities (104 shown, 462 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 729 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f08fc3ff`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/MotoCarApp.kt
- MotoCarSession
- CameraGeometryTest
- MapZ/app/MapScreen.kt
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
- MapZ/app/MapLayers.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- Composable
- CarPalette
- userErrorText
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- CarNavigationSync
- .build
- GeoPoint
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- MapZ/app/Features.kt
- .zone
- CameraLogicTest
- MapZ/app/Cockpit.kt
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- FreeDriveInfo.kt
- MapZ/app/CockpitDialogs.kt
- RouteResult
- GmNavigationOverlay
- OfflineMapsController
- .finishedNearDestination
- NavSafetyTest
- Composable
- PressScaleNode
- Screen
- CarLogicTest
- .createMap
- MapZ/app/Net.kt
- motonav/app/Extras.kt
- Test
- Composable
- GeoPoint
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
- Composable
- .select
- MapZ/app/MapMath.kt
- motonav/app/NavigationEngine.kt
- CameraPlacementTest
- MapZ/app/SmoothFollower.kt
- Composable
- Box
- MapZ/app/MotoTheme.kt
- MainActivity
- .build
- MapScreen
- PoiPanel
- DefaultLifecycleObserver
- remember
- MapZ/app/NavigationEngine.kt
- TripProgress
- Gpx
- Test
- .parse
- SavedStateCodec.kt
- Screen
- min
- OffRouteDetectorTest
- .onCreate
- MapScreen
- Composable
- CockpitManeuverIcons
- .onLoaded
- Roundabout
- FollowerMath
- SpeedFilter
- FastestRulesTest
- MapZ/app/SmoothFollower.kt
- Bitmap
- Test
- MapStyleTweaks
- Ride
- RouteGradient
- State
- Theme.kt
- .build
- DrawerItem
- routeOverlapShare
- CarTopCard
- RouteBubbles
- Key
- .item
- motonav/app/Features.kt
- OfflineRegionObserver
- FollowMode
- CurveSeries
- Gpx
- carFont
- .search
- SettingsScreen
- AppIcon
- Typeface
- README.md
- LaneView
- cockpitPanelShape
- MapZ/app/Cockpit.kt
- FailureKind
- Typeface
- .lanesFor
- .toInfo
- .setOnline
- MapZ/app/NavForegroundService.kt
- .search
- AppIcon
- motonav/app/OfflineMaps.kt
- .start
- SearchPurpose
- SearchPurpose
- GpxTest
- CarBanner
- CarMapRecoveryTest.kt
- MapZ/app/CockpitFx.kt
- CarTestModeTest.kt
- .build
- NavigationOverlay
- NavView
- MapStyleTweaks
- MapZ/app/CarMapRenderer.kt
- .bitmap
- OfflineRegionDeleteCallback
- OfflineMapsScreen
- RouteResult
- .get
- ListOfflineRegionsCallback
- .collection
- SearchCallback
- OfflineRegion

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 135 edges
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
- `MapScreen()` --calls--> `PanelPrefs`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/PanelPrefs.kt
- `CarSearchScreen` --references--> `Job`  [EXTRACTED]
  com/motonav/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavForegroundService` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavForegroundService.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavSession` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavSession.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  com/motonav/app/MapScreen.kt → com/motonav/app/Features.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (566 total, 462 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (5): carDistance(), durationDistanceText(), carDistance(), CarIcons, distanceText()

### Community 1 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "MapZ/app/MapScreen.kt"
Cohesion: 0.05
Nodes (3): KeepScreenOn(), rememberHourNow(), rememberMinuteNow()

### Community 4 - "MapZ/app/CockpitManeuverIcons.kt"
Cohesion: 0.19
Nodes (4): SpeedGauge(), enterMotion(), MotionTokens, enterMotion()

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - ".updateUnsafe"
Cohesion: 0.19
Nodes (3): NightSignals, rampZoomCap(), roundaboutZoomCap()

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (4): TrafficIncident, AnnouncementPlanner, NavSession, AppSettings

### Community 8 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.18
Nodes (4): SplashIntro(), DrawerItem(), MapDrawerContent(), MapZMark()

### Community 13 - ".nearRoute"
Cohesion: 0.33
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.20
Nodes (9): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit(), NavCarScreen (+1 more)

### Community 16 - "AppStorage"
Cohesion: 0.19
Nodes (5): routeKey(), ActiveNav, AppStorage, SavedRoute, Waypoint

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.15
Nodes (5): PlaceSearch, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "Composable"
Cohesion: 0.28
Nodes (19): CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow(), profileLabel(), ProfilePill() (+11 more)

### Community 25 - "CarPalette"
Cohesion: 0.16
Nodes (11): argb(), CarCurveCard, CarDims, CarPalette, carPanel(), carPanelBackground(), CarTripPanel, rgb() (+3 more)

### Community 26 - "userErrorText"
Cohesion: 0.14
Nodes (10): RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE, TomTomSearch, looksTechnical(), TomTomHttpException (+2 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "CarNavigationSync"
Cohesion: 0.15
Nodes (3): CarNavigationSync, MotoCarAppService, MotoCarSession

### Community 36 - ".build"
Cohesion: 0.13
Nodes (16): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+8 more)

### Community 38 - "GeoPoint"
Cohesion: 0.14
Nodes (10): BeaconPlacement, rideCurviness(), Geo, GeoPoint, Match, OffRouteDecision, NONE, REROUTE (+2 more)

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "MapZ/app/Features.kt"
Cohesion: 0.18
Nodes (11): climbOf(), Curviness, curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+3 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "CameraLogicTest"
Cohesion: 0.10
Nodes (3): RouteCompare, ZoomFilter, CameraLogicTest

### Community 48 - "MapZ/app/Cockpit.kt"
Cohesion: 0.24
Nodes (4): curvyColor(), curvySegments(), rideCurveCount(), RideShare

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "NavSession"
Cohesion: 0.08
Nodes (4): logIgnored(), variableFamily(), NavSession, Utterance

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "FreeDriveInfo.kt"
Cohesion: 0.14
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 77 - "MapZ/app/CockpitDialogs.kt"
Cohesion: 0.17
Nodes (4): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog()

### Community 80 - "RouteResult"
Cohesion: 0.20
Nodes (3): RouteOptionsDialog(), AvoidOptions, RouteApi

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.17
Nodes (16): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, LandscapeCockpit(), rememberStopConfirm() (+8 more)

### Community 85 - "NavSafetyTest"
Cohesion: 0.12
Nodes (8): acceptsResultFor(), crashSafeScope(), needsHideSchedule(), resumeStampStale(), shouldCancelRerouteWhenOffline(), withoutRouteExtras(), writeTextAtomically(), NavSafetyTest

### Community 88 - "Composable"
Cohesion: 0.15
Nodes (21): DirectionsSheet(), DirectionsTop(), Box, RequestStartupPermissions(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton() (+13 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.10
Nodes (6): CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 94 - ".createMap"
Cohesion: 0.11
Nodes (3): CarMapRecovery, carPixelRatioFor(), FreeDriveInfo

### Community 95 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 96 - "motonav/app/Extras.kt"
Cohesion: 0.13
Nodes (11): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText(), SpeedCamera (+3 more)

### Community 98 - "Test"
Cohesion: 0.12
Nodes (7): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.11
Nodes (21): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), AltRouteCard(), BackButton(), CategoryChips(), dateText(), ElevationChart() (+13 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.24
Nodes (10): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+2 more)

### Community 196 - "Place"
Cohesion: 0.22
Nodes (3): PlaceSearch, placeKey(), Place

### Community 197 - "GeoPoint"
Cohesion: 0.11
Nodes (8): geometryOnRoute(), samplePointsAlong(), GeoPoint, RouteResult, SpeedInterval, AvoidOptions, RouteApi, RouteBubbles

### Community 198 - "LaneHintTest"
Cohesion: 0.24
Nodes (4): Lane, laneHint(), laneHintOrAny(), LaneHintTest

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.11
Nodes (29): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveStrip(), RecSpeedBadge(), Lane, AltRouteCard() (+21 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.12
Nodes (14): RoadPlaqueView, RoadPlaque(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL (+6 more)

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
Cohesion: 0.09
Nodes (11): Cache, CurveProfile, CurveSeries, simplifyShape(), Curve, Geo, Instruction, Match (+3 more)

### Community 209 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 210 - "Composable"
Cohesion: 0.19
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 211 - ".select"
Cohesion: 0.20
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "MapZ/app/MapMath.kt"
Cohesion: 0.09
Nodes (6): MapHelpers, routeWidth(), ZoomHysteresis, MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 217 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.27
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 219 - "Composable"
Cohesion: 0.24
Nodes (20): durationDistanceText(), EmptyInfo(), formatDuration(), formatKm(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill() (+12 more)

### Community 220 - "Box"
Cohesion: 0.07
Nodes (19): CameraTile, Cache, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort() (+11 more)

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.12
Nodes (9): amberScheme(), Cockpit, CockpitMode, CockpitPalette, cockpitTypography(), MotoTheme(), ThemeState, Cockpit (+1 more)

### Community 222 - "MainActivity"
Cohesion: 0.11
Nodes (4): MainActivity, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 224 - "MapScreen"
Cohesion: 0.16
Nodes (9): FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), roadClassZoom(), variantLineColor(), DirectionsTop(), FuelStrip(), rememberInBackground() (+1 more)

### Community 225 - "PoiPanel"
Cohesion: 0.11
Nodes (31): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+23 more)

### Community 227 - "remember"
Cohesion: 0.15
Nodes (4): NavFitText(), numberWithUnit(), rememberInBackground(), ClassicColors

### Community 228 - "MapZ/app/NavigationEngine.kt"
Cohesion: 0.16
Nodes (6): AnnouncementPlanner, Curve, NavProgress, Sign, SpeedInterval, RouteApiLogicTest

### Community 234 - ".parse"
Cohesion: 0.08
Nodes (6): GeoTarget, GeoUri, PendingGeo, MainActivity, FileSourceCallback, GeoUriTest

### Community 235 - "SavedStateCodec.kt"
Cohesion: 0.25
Nodes (5): decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), SavedStateCodecTest

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "min"
Cohesion: 0.18
Nodes (4): Cache, CurvePoint, CurveProfile, FarRouteCtx

### Community 244 - "MapScreen"
Cohesion: 0.13
Nodes (8): PhoneZoom, FollowInputs, MapScreen(), NetworkCallback, MapUiState, motionEnter(), motionExit(), motionResize()

### Community 245 - "Composable"
Cohesion: 0.22
Nodes (14): rideCurviness(), CockpitCardRow(), Curviness, BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen() (+6 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.31
Nodes (3): Group, Info, OfflineArea

### Community 254 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.12
Nodes (5): CameraReturn, navTilt(), FollowFrame, FrameGate, SmoothFollower

### Community 259 - "Test"
Cohesion: 0.15
Nodes (4): EtaTracker, CurveSummaryTextTest, EtaTrackerTest, NavTuningArrivalTest

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 261 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 264 - "RouteGradient"
Cohesion: 0.15
Nodes (3): RouteGradient, RouteNear, RouteNearTest

### Community 265 - "State"
Cohesion: 0.33
Nodes (4): FuelSearch, FuelStation, AltOffer, State

### Community 269 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (17): climbOf(), curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast() (+9 more)

### Community 282 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 291 - "carFont"
Cohesion: 0.18
Nodes (5): carFont(), CarIdlePanel, CarStationPrompt, CarAltOfferCard, LimitSignView

### Community 295 - "SettingsScreen"
Cohesion: 0.32
Nodes (6): groupOpen(), SettingsGroupHeader(), SettingsScreen(), SettingSwitch(), toggleGroup(), VoiceRow()

### Community 302 - "LaneView"
Cohesion: 0.24
Nodes (5): LaneView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 303 - "cockpitPanelShape"
Cohesion: 0.33
Nodes (7): GmRoundButton(), RecordButton(), ChamferShape, cockpitPanelShape(), cockpitRoundShape(), CockpitShape, HintBox()

### Community 307 - "MapZ/app/Cockpit.kt"
Cohesion: 0.27
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape()

### Community 316 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 337 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.07
Nodes (7): CarAlert, CarAlertPicker, CarHostAlerts, NavForegroundService, NotifContent, arrivalClock(), CarAlertPickerTest

### Community 439 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 442 - ".start"
Cohesion: 0.15
Nodes (7): TrafficIncident, AltOffer, Prepared, Remapped, State, TripSummary, AppSettings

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
Cohesion: 0.07
Nodes (27): CockpitStartButton(), AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge() (+19 more)

### Community 483 - "NavView"
Cohesion: 0.14
Nodes (3): NavView, Stat(), TripSummaryCard()

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 485 - "MapZ/app/CarMapRenderer.kt"
Cohesion: 0.11
Nodes (8): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, EdgeGlowView

### Community 489 - "OfflineMapsScreen"
Cohesion: 0.50
Nodes (3): offlineDeleteMessage(), OfflineMapsScreen(), OfflineOption()

### Community 493 - "RouteResult"
Cohesion: 0.23
Nodes (5): RouteResult, Item, NdwHazards, Key, RouteCalcCache

## Knowledge Gaps
- **115 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 800 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **462 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `Test`, `.updateUnsafe`, `NavSessionInstrumentedTest`, `.build`, `AppStorage`, `VoiceGuide`, `CarMapRenderer`, `carFont`, `GeoPoint`, `.checkHazards`, `.start`, `.setOnline`, `MapZ/app/NavForegroundService.kt`, `Instruction`, `OfflineMapsController`, `NavSafetyTest`, `.build`, `.createMap`, `MapZ/app/CarMapRenderer.kt`, `AltitudeFilter`, `.onFix`, `MapZ/app/NavSession.kt`, `.update`, `SpeedFilter`?**
  _High betweenness centrality (0.109) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07293868921775898 - nodes in this community are weakly interconnected._
- **Why does `CarMapRenderer` connect `CarMapRenderer` to `MapZ/app/MotoCarApp.kt`, `.updateUnsafe`, `AppStorage`, `MapZ/app/MapLayers.kt`, `CarTopCard`, `CarPalette`, `CarNavigationSync`, `carFont`, `.build`, `GeoPoint`, `NavSession`, `.start`, `CarBanner`, `FreeDriveInfo.kt`, `MapLibreMap`, `Instruction`, `CarLogicTest`, `Box`, `.build`, `.createMap`, `GeoPoint`, `MapZ/app/CarMapRenderer.kt`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.049689440993788817 - nodes in this community are weakly interconnected._