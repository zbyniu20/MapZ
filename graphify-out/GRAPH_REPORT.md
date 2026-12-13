# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 200 files · ~243,003 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3901 nodes · 10278 edges · 568 communities (102 shown, 466 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 722 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `93a7f8ff`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/MotoCarApp.kt
- MotoCarSession
- CameraGeometryTest
- MapZ/app/MapScreen.kt
- Composable
- Review Focus
- CarMapRenderer
- NavSession
- MapZ/app/MapDrawer.kt
- NavSessionInstrumentedTest
- NavigationEngine
- MapZ/app/SmoothFollower.kt
- .nearRoute
- .build
- AppStorage
- NavForegroundService
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- Composable
- CarPalette
- userErrorText
- MapZ/app/Features.kt
- AnnouncementPlanner
- GmNav (default nav skin)
- Intent
- .build
- assertequals
- RouteApiLogicTest
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- motonav/app/MotoTheme.kt
- PoiPanel
- .zone
- CameraLogicTest
- LaneHintTest
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- FreeDriveInfo.kt
- MapZ/app/GmNav.kt
- Place
- GmNavigationOverlay
- OfflineMapsController
- .finishedNearDestination
- NavSafetyTest
- CarNavSync.kt
- PressScaleNode
- Screen
- CarLogicTest
- MapZ/app/Screens.kt
- .createMap
- MapZ/app/Net.kt
- MapZ/app/Extras.kt
- Test
- Composable
- GeoPoint
- MapZ/app/Cockpit.kt
- AltitudeFilter
- CarMapRenderer
- NavExtras.kt
- MapScreen
- GeoPoint
- motonav/app/MapMath.kt
- GmNavigationOverlay
- RoadPlaqueView
- Paint
- PoiCategory
- FuelSearch
- NavForegroundService
- SpeechQueue
- NavigationEngine
- Instruction
- MapZ/app/Extras.kt
- .select
- MapZ/app/MapMath.kt
- motonav/app/ManeuverIcons.kt
- CameraPlacementTest
- .compact
- CarRoutePreviewScreen
- Composable
- Box
- MapZ/app/MotoTheme.kt
- MapZ/app/MainActivity.kt
- .build
- Composable
- Composable
- Key
- remember
- GeoPoint
- TripProgress
- carFont
- Gpx
- Test
- suggestFastestForRain
- SavedStateCodec.kt
- SettingsScreen
- min
- OffRouteDetectorTest
- MapZ/app/NavForegroundService.kt
- .start
- AppIcon
- RouteApi
- .remember
- SpeedCamera
- CockpitManeuverIcons
- .onLoaded
- Roundabout
- AppIcon
- CarHazardPill
- BeaconPlacement
- FastestRulesTest
- .duplicatesOf
- MapZ/app/RouteBubbles.kt
- Test
- MapStyleTweaks
- SpeedState
- RouteGradient
- .carNight
- GeoPoint
- .build
- MapScreen
- .setOnline
- CarTopCard
- FailureKind
- motonav/app/Features.kt
- OfflineRegionObserver
- FollowMode
- Bitmap
- Gpx
- MapZ/app/CockpitMarker.kt
- .search
- curveSummaryText
- Screen
- .onCreate
- README.md
- LaneView
- MapFonts
- NetworkCallback
- AnnouncementPlanner
- Typeface
- NavigationOverlay
- .toInfo
- ShapeView
- .onCreate
- .pick
- DirectionsTop
- .get
- cos
- motonav/app/OfflineMaps.kt
- CockpitManeuverIcon
- .handleLocationUnsafe
- SearchPurpose
- SearchPurpose
- GpxTest
- CarBanner
- MapZ/app/CockpitFx.kt
- ChamferDrawable
- CarTestModeTest.kt
- .build
- NavView
- MapStyleTweaks
- CarHudExtras.kt
- OfflineRegionDeleteCallback
- FuelTile.kt
- RouteResult
- OfflineMapsScreen
- .scheduleRetry
- CameraKind
- ListOfflineRegionsCallback
- .collection
- OfflineRegion

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 126 edges
2. `CarMapRenderer` - 117 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `MapScreen()` - 65 edges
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

## Communities (568 total, 466 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.08
Nodes (5): carDistance(), MotoCarAppService, plural(), carDistance(), distanceText()

### Community 1 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "MapZ/app/MapScreen.kt"
Cohesion: 0.05
Nodes (4): KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions()

### Community 4 - "Composable"
Cohesion: 0.20
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (4): AnnouncementPlanner, AltOffer, NavSession, AppSettings

### Community 8 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.09
Nodes (12): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), enterMotion(), MotionTokens, ManeuverIcon(), SplashIntro() (+4 more)

### Community 12 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.06
Nodes (10): FollowFrame, FrameGate, navTilt(), SmoothFollower, SpeedFilter, SpeedFilterTest, RouteGradient, FollowFrame (+2 more)

### Community 13 - ".nearRoute"
Cohesion: 0.33
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.15
Nodes (11): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, SearchCallback (+3 more)

### Community 16 - "AppStorage"
Cohesion: 0.14
Nodes (6): routeKey(), ActiveNav, AppSettings, AppStorage, SavedRoute, Waypoint

### Community 18 - "NavForegroundService"
Cohesion: 0.16
Nodes (4): NavForegroundService, NotifContent, Stat(), TripSummaryCard()

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.18
Nodes (4): AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "Composable"
Cohesion: 0.31
Nodes (18): CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow(), profileLabel(), RecentPlacesScreen() (+10 more)

### Community 25 - "CarPalette"
Cohesion: 0.17
Nodes (8): argb(), CarCurveCard, CarIdlePanel, CarPalette, carPanel(), CarTripPanel, rgb(), SpeedGaugeView

### Community 26 - "userErrorText"
Cohesion: 0.19
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 28 - "MapZ/app/Features.kt"
Cohesion: 0.09
Nodes (19): rideCurveCount(), RideShare, climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, LaneAssist (+11 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 36 - ".build"
Cohesion: 0.19
Nodes (12): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+4 more)

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 41 - "motonav/app/MotoTheme.kt"
Cohesion: 0.12
Nodes (4): Cockpit, MotoTheme(), ThemeState, MotoNavTheme()

### Community 44 - "PoiPanel"
Cohesion: 0.28
Nodes (14): CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider() (+6 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "CameraLogicTest"
Cohesion: 0.10
Nodes (4): Along, FollowerMath, ZoomFilter, CameraLogicTest

### Community 48 - "LaneHintTest"
Cohesion: 0.24
Nodes (4): Lane, laneHint(), laneHintOrAny(), LaneHintTest

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "FreeDriveInfo.kt"
Cohesion: 0.18
Nodes (7): PlaceCandidate, RoadCandidate, RoadPicker, readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel(), FreeDriveInfoTest

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.11
Nodes (11): CockpitStartButton(), CurveLayout, CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm, SpeedGauge(), ClassicColors (+3 more)

### Community 80 - "Place"
Cohesion: 0.22
Nodes (4): PlaceSearch, placeKey(), Place, CombinedSearch

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.17
Nodes (20): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+12 more)

### Community 85 - "NavSafetyTest"
Cohesion: 0.12
Nodes (8): acceptsResultFor(), crashSafeScope(), needsHideSchedule(), resumeStampStale(), shouldCancelRerouteWhenOffline(), withoutRouteExtras(), writeTextAtomically(), NavSafetyTest

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.10
Nodes (6): CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 95 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 96 - "MapZ/app/Extras.kt"
Cohesion: 0.09
Nodes (11): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText(), SpeedCamera (+3 more)

### Community 98 - "Test"
Cohesion: 0.12
Nodes (7): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.07
Nodes (27): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), AltRouteCard(), BackButton(), CategoryChips(), dateText() (+19 more)

### Community 101 - "MapZ/app/Cockpit.kt"
Cohesion: 0.12
Nodes (4): curvyColor(), curvyColor(), curvySegments(), MapLayers

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.24
Nodes (10): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+2 more)

### Community 196 - "MapScreen"
Cohesion: 0.16
Nodes (9): InstructionParts, parseInstruction(), splitInstruction(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), roadClassZoom(), variantLineColor() (+1 more)

### Community 197 - "GeoPoint"
Cohesion: 0.14
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "motonav/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.11
Nodes (29): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+21 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.17
Nodes (9): RoadPlaqueView, RoadPlaque(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL (+1 more)

### Community 202 - "Paint"
Cohesion: 0.22
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 204 - "PoiCategory"
Cohesion: 0.12
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.12
Nodes (7): Cache, CurveProfile, ElevationService, Curve, Geo, Match, NavigationEngine

### Community 209 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 210 - "MapZ/app/Extras.kt"
Cohesion: 0.18
Nodes (7): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), TrafficService, WeatherPoint, WeatherService

### Community 211 - ".select"
Cohesion: 0.14
Nodes (8): CurveSeries, Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "MapZ/app/MapMath.kt"
Cohesion: 0.19
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 218 - "CarRoutePreviewScreen"
Cohesion: 0.24
Nodes (3): CarRoutePreviewScreen, durationDistanceText(), NavCarScreen

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "Box"
Cohesion: 0.26
Nodes (3): Cache, CameraSearch, Result

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.14
Nodes (11): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography() (+3 more)

### Community 222 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): GeoTarget, GeoUri, PendingGeo, MainActivity, GeoUriTest, MainActivity

### Community 224 - "Composable"
Cohesion: 0.14
Nodes (22): rideCurveCount(), rideCurviness(), RideShare, CockpitCardRow(), simplifyShape(), BackButton(), dateText(), ElevationChart() (+14 more)

### Community 225 - "Composable"
Cohesion: 0.14
Nodes (13): CockpitStartButton(), CategoryChips(), SaveRouteDialog(), BottomPanel(), BrowseTop(), ChipButton(), DrawRouteBar(), FuelStrip() (+5 more)

### Community 227 - "remember"
Cohesion: 0.16
Nodes (6): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog(), NavFitText(), numberWithUnit()

### Community 228 - "GeoPoint"
Cohesion: 0.12
Nodes (14): rideCurviness(), Curve, Geo, GeoPoint, Match, NavigationEngine, NavProgress, OffRouteDecision (+6 more)

### Community 231 - "carFont"
Cohesion: 0.25
Nodes (3): carFont(), CarStationPrompt, CarAltOfferCard

### Community 235 - "SavedStateCodec.kt"
Cohesion: 0.24
Nodes (5): decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), SavedStateCodecTest

### Community 236 - "SettingsScreen"
Cohesion: 0.32
Nodes (6): groupOpen(), SettingsGroupHeader(), SettingsScreen(), SettingSwitch(), toggleGroup(), VoiceRow()

### Community 238 - "min"
Cohesion: 0.22
Nodes (3): Cache, CurvePoint, CurveProfile

### Community 240 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.09
Nodes (3): FreeDriveLimitSource, trailGpx(), Job

### Community 243 - "RouteApi"
Cohesion: 0.12
Nodes (7): AvoidOptions, RouteApi, RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

### Community 244 - ".remember"
Cohesion: 0.22
Nodes (16): Box, BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HScrollRow(), ManeuverListDialog() (+8 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.27
Nodes (3): Group, Info, OfflineArea

### Community 250 - "CarHazardPill"
Cohesion: 0.19
Nodes (7): carPanelBackground(), BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 259 - "Test"
Cohesion: 0.12
Nodes (5): EtaTracker, SunTimes, EtaTrackerTest, NavTuningArrivalTest, SunTimesTest

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 261 - "SpeedState"
Cohesion: 0.29
Nodes (5): SpeedState, FAR_OVER, NONE, OK, OVER

### Community 264 - "RouteGradient"
Cohesion: 0.13
Nodes (4): RouteGradient, FarRouteCtx, RouteNear, RouteNearTest

### Community 266 - "GeoPoint"
Cohesion: 0.12
Nodes (13): geometryOnRoute(), samplePointsAlong(), TrafficIncident, PoiCategory, CAFE, FOOD, FUEL, GARAGE (+5 more)

### Community 269 - "MapScreen"
Cohesion: 0.11
Nodes (9): PhoneZoom, FollowInputs, MapScreen(), MapUiState, rampZoomCap(), roundaboutZoomCap(), motionEnter(), motionExit() (+1 more)

### Community 273 - "CarTopCard"
Cohesion: 0.19
Nodes (4): CarDims, CarTopCard, FitTextView, TurnRingView

### Community 278 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.11
Nodes (16): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), LaneAssist, overpass(), overpassFast() (+8 more)

### Community 282 - "FollowMode"
Cohesion: 0.15
Nodes (5): CameraReturn, FollowMode, HEADING, NORTH_UP, OFF

### Community 295 - "curveSummaryText"
Cohesion: 0.40
Nodes (3): curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest

### Community 297 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 337 - ".pick"
Cohesion: 0.26
Nodes (4): CarAlert, CarAlertPicker, CarHostAlerts, CarAlertPickerTest

### Community 439 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.23
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 442 - ".handleLocationUnsafe"
Cohesion: 0.10
Nodes (5): Prepared, Remapped, State, TripSummary, Utterance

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
Nodes (18): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+10 more)

### Community 484 - "MapStyleTweaks"
Cohesion: 0.18
Nodes (4): logIgnored(), MapStyleTweaks, Palette, TrafficLayer

### Community 485 - "CarHudExtras.kt"
Cohesion: 0.21
Nodes (3): CarLaneRow, EdgeGlowView, LimitSignView

### Community 493 - "RouteResult"
Cohesion: 0.19
Nodes (7): curvySegments(), TrafficIncident, RouteResult, Item, NdwHazards, Key, RouteCalcCache

### Community 501 - "OfflineMapsScreen"
Cohesion: 0.50
Nodes (3): offlineDeleteMessage(), OfflineMapsScreen(), OfflineOption()

### Community 506 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

## Knowledge Gaps
- **115 isolated node(s):** `NO_GPS`, `NO_NET`, `REROUTING`, `EURO`, `MOTORWAY` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 805 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **466 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `Test`, `NavSessionInstrumentedTest`, `.build`, `MapZ/app/SmoothFollower.kt`, `.setOnline`, `AppStorage`, `NavForegroundService`, `VoiceGuide`, `.handleLocationUnsafe`, `.pick`, `NavSafetyTest`, `MapZ/app/MotoTheme.kt`, `MapZ/app/MainActivity.kt`, `NavView`, `MapStyleTweaks`, `CarHudExtras.kt`, `AltitudeFilter`, `carFont`, `GeoPoint`, `MapZ/app/NavForegroundService.kt`, `.start`, `CarHazardPill`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `NO_GPS`, `NO_NET`, `REROUTING` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08408408408408409 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `.collection`, `MapZ/app/MapScreen.kt`, `RouteGradient`, `MapZ/app/SmoothFollower.kt`, `NavForegroundService`, `FollowMode`, `userErrorText`, `PanelField`, `CameraLogicTest`, `NetworkCallback`, `.handleLocationUnsafe`, `FreeDriveInfo.kt`, `.onCreate`, `Instruction`, `DirectionsTop`, `CameraPlacementTest`, `CarLogicTest`, `.build`, `.createMap`, `MapZ/app/MainActivity.kt`, `Composable`, `Test`, `Composable`, `GeoPoint`, `MapStyleTweaks`, `remember`, `NavView`, `FuelTile.kt`, `NavExtras.kt`, `MapZ/app/NavForegroundService.kt`, `.remember`, `SpeedCamera`, `BeaconPlacement`, `.duplicatesOf`?**
  _High betweenness centrality (0.082) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.04890453834115806 - nodes in this community are weakly interconnected._