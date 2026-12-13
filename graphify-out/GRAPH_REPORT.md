# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 203 files · ~246,883 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3958 nodes · 10458 edges · 572 communities (100 shown, 472 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 736 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `5275e0ed`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/MotoCarApp.kt
- MotoCarSession
- CameraGeometryTest
- Composable
- Review Focus
- CarMapRenderer
- NavSession
- MapZ/app/MapDrawer.kt
- NavSessionInstrumentedTest
- NavigationEngine
- SmoothFollower
- .nearRoute
- .build
- AppStorage
- NavForegroundService
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- Composable
- CarHud.kt
- userErrorText
- MapZ/app/Features.kt
- AnnouncementPlanner
- GmNav (default nav skin)
- Intent
- .build
- Test
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- MapZ/app/MotoTheme.kt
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
- remember
- GmNavigationOverlay
- OfflineMapsController
- .finishedNearDestination
- NavSafetyTest
- motonav/app/MapMath.kt
- PressScaleNode
- Screen
- CarLogicTest
- FollowerMath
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
- CarCornerRibbon.kt
- GeoPoint
- SpeedFilter
- GmNavigationOverlay
- RoadPlaqueView
- Paint
- PoiCategory
- FuelSearch
- MapZ/app/NavForegroundService.kt
- SpeechQueue
- NavigationEngine
- EtaTracker
- CameraSearch
- .select
- RectF
- motonav/app/ManeuverIcons.kt
- CameraPlacementTest
- .compact
- CarRoutePreviewScreen
- Composable
- Instruction
- DirectionsSheet
- .parse
- motonav/app/Cockpit.kt
- RouteResult
- Composable
- Key
- remember
- GeoPoint
- TripProgress
- CarNavSync.kt
- Gpx
- Test
- suggestFastestForRain
- SavedStateCodec.kt
- SettingsScreen
- CurveProfile
- OffRouteDetectorTest
- GeoTarget
- RouteApi
- .remember
- VoiceGuide
- CockpitManeuverIcons
- .onLoaded
- NavForegroundService
- AppIcon
- CarHudExtras.kt
- Ride
- FastestRulesTest
- UtteranceProgressListener
- SunTimesTest
- MapStyleTweaks
- RouteGradient
- RouteGradient
- CarHazardPill
- Modifier
- .build
- MapScreen
- MapLayers
- CarTopCard
- .finishedNearDestination
- .item
- motonav/app/Features.kt
- OfflineRegionObserver
- FollowMode
- UtteranceProgressListener
- Corner
- Gpx
- CurveSeries
- AppIcon
- .setOnline
- Screen
- .carNight
- .lanesFor
- README.md
- LaneView
- Theme.kt
- CarMapRecoveryTest.kt
- SearchCallback
- Typeface
- FitTextView
- .toInfo
- MapZ/app/MainActivity.kt
- .pick
- curveSummaryText
- CarPalette
- SmoothFollower
- motonav/app/OfflineMaps.kt
- SpeechOut
- RouteResult
- SearchPurpose
- SearchPurpose
- GpxTest
- CarBanner
- MapZ/app/GmNav.kt
- ChamferDrawable
- CarTestModeTest.kt
- .build
- NavView
- MapStyleTweaks
- OfflineRegionDeleteCallback
- OfflineMapsScreen
- .scheduleRetry
- NetworkCallback
- ListOfflineRegionsCallback
- .collection
- TripSummaryCard
- OfflineRegion
- parseInstruction
- motonav/app/MapDialogs.kt

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 127 edges
2. `CarMapRenderer` - 118 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `GeoPoint` - 67 edges
6. `MapScreen()` - 65 edges
7. `NavigationEngine` - 61 edges
8. `MapScreen()` - 59 edges
9. `RouteResult` - 53 edges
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

## Communities (572 total, 472 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.08
Nodes (6): carDistance(), CarIcons, durationDistanceText(), MotoCarAppService, plural(), carDistance()

### Community 1 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "Composable"
Cohesion: 0.19
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.09
Nodes (5): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession, State

### Community 8 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.12
Nodes (8): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), SplashIntro(), DrawerItem(), MapDrawerContent(), MapZMark()

### Community 10 - "NavigationEngine"
Cohesion: 0.14
Nodes (3): NavigationEngine, routeOverlapShare(), NavigationEngineTest

### Community 12 - "SmoothFollower"
Cohesion: 0.23
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 13 - ".nearRoute"
Cohesion: 0.28
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.16
Nodes (11): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, distanceText() (+3 more)

### Community 16 - "AppStorage"
Cohesion: 0.09
Nodes (10): PlaceSearch, placeKey(), routeKey(), ActiveNav, AppSettings, AppStorage, Place, SavedRoute (+2 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.13
Nodes (7): RecentTiles(), PlaceSearch, AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "Composable"
Cohesion: 0.24
Nodes (20): CockpitManeuverIcon(), CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow(), profileLabel() (+12 more)

### Community 25 - "CarHud.kt"
Cohesion: 0.20
Nodes (6): argb(), CarCurveCard, CarDims, ShapeView, SpeedGaugeView, TurnRingView

### Community 26 - "userErrorText"
Cohesion: 0.19
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 28 - "MapZ/app/Features.kt"
Cohesion: 0.18
Nodes (11): climbOf(), Curviness, curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+3 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 36 - ".build"
Cohesion: 0.18
Nodes (13): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+5 more)

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 41 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.10
Nodes (13): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography() (+5 more)

### Community 44 - "PoiPanel"
Cohesion: 0.21
Nodes (17): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+9 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "CameraLogicTest"
Cohesion: 0.09
Nodes (5): CameraReturn, Roundabout, RouteCompare, ZoomFilter, CameraLogicTest

### Community 48 - "LaneHintTest"
Cohesion: 0.25
Nodes (3): laneHint(), laneHintOrAny(), LaneHintTest

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "NavSession"
Cohesion: 0.06
Nodes (3): logIgnored(), NavSession, Utterance

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "FreeDriveInfo.kt"
Cohesion: 0.14
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.16
Nodes (6): CockpitStartButton(), FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog(), ClassicColors

### Community 80 - "remember"
Cohesion: 0.14
Nodes (6): enterMotion(), MotionTokens, rememberInBackground(), CockpitManeuverIcon(), enterMotion(), rememberInBackground()

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.15
Nodes (21): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+13 more)

### Community 85 - "NavSafetyTest"
Cohesion: 0.11
Nodes (7): acceptsResultFor(), crashSafeScope(), needsHideSchedule(), resumeStampStale(), withoutRouteExtras(), writeTextAtomically(), NavSafetyTest

### Community 88 - "motonav/app/MapMath.kt"
Cohesion: 0.12
Nodes (4): MapLayers, MapHelpers, routeWidth(), ZoomHysteresis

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
Cohesion: 0.07
Nodes (14): TrafficService, WeatherPoint, WeatherService, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch (+6 more)

### Community 98 - "Test"
Cohesion: 0.12
Nodes (7): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.15
Nodes (17): AltRouteCard(), BackButton(), dateText(), drawLaneArrow(), ElevationChart(), FeatureAccentButton(), FeatureTextButton(), FeatureTopBar() (+9 more)

### Community 101 - "MapZ/app/Cockpit.kt"
Cohesion: 0.22
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape()

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.16
Nodes (11): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+3 more)

### Community 197 - "GeoPoint"
Cohesion: 0.11
Nodes (9): curveSummaryShort(), geometryOnRoute(), GeoPoint, RouteResult, Sign, SpeedInterval, AvoidOptions, RouteApi (+1 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.11
Nodes (29): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+21 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.12
Nodes (14): RoadPlaqueView, RoadPlaque(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL (+6 more)

### Community 202 - "Paint"
Cohesion: 0.05
Nodes (13): CameraTile, CockpitManeuverIcons, Parsed, Shape, CockpitMarker, CameraKind, FIXED, SECTION_END (+5 more)

### Community 204 - "PoiCategory"
Cohesion: 0.12
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.10
Nodes (7): FarRouteCtx, Cache, CurveProfile, Curve, Geo, Match, NavigationEngine

### Community 210 - "CameraSearch"
Cohesion: 0.26
Nodes (3): Cache, CameraSearch, Result

### Community 211 - ".select"
Cohesion: 0.20
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "RectF"
Cohesion: 0.10
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 218 - "CarRoutePreviewScreen"
Cohesion: 0.21
Nodes (3): CarRoutePreviewScreen, CarSearchScreen, SearchCallback

### Community 219 - "Composable"
Cohesion: 0.30
Nodes (16): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RoundIcon(), SavedPlacesScreen() (+8 more)

### Community 220 - "Instruction"
Cohesion: 0.19
Nodes (6): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), AnnouncementPlanner, Instruction, BeaconTextTest

### Community 221 - "DirectionsSheet"
Cohesion: 0.15
Nodes (7): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), CategoryChips(), PoiPanel()

### Community 223 - "motonav/app/Cockpit.kt"
Cohesion: 0.15
Nodes (15): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare, simplifyShape(), BackButton(), dateText() (+7 more)

### Community 224 - "RouteResult"
Cohesion: 0.32
Nodes (4): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong()

### Community 225 - "Composable"
Cohesion: 0.13
Nodes (22): CategoryChips(), LibraryScreen(), MapScreen(), roadClassZoom(), variantLineColor(), durationDistanceText(), BottomPanel(), BrowseTop() (+14 more)

### Community 226 - "Key"
Cohesion: 0.24
Nodes (4): Key, RouteCalcCache, Key, RouteCalcCache

### Community 228 - "GeoPoint"
Cohesion: 0.10
Nodes (14): rideCurviness(), Curve, Geo, GeoPoint, Match, NavProgress, OffRouteDecision, NONE (+6 more)

### Community 235 - "SavedStateCodec.kt"
Cohesion: 0.24
Nodes (5): decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), SavedStateCodecTest

### Community 236 - "SettingsScreen"
Cohesion: 0.32
Nodes (6): groupOpen(), SettingsGroupHeader(), SettingsScreen(), SettingSwitch(), toggleGroup(), VoiceRow()

### Community 238 - "CurveProfile"
Cohesion: 0.27
Nodes (4): Cache, CurvePoint, CurveProfile, SignedCache

### Community 243 - "RouteApi"
Cohesion: 0.10
Nodes (12): AvoidOptions, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteApi, RouteServerException (+4 more)

### Community 244 - ".remember"
Cohesion: 0.26
Nodes (16): Box, BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HScrollRow(), ManeuverIcon() (+8 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.31
Nodes (3): Group, Info, OfflineArea

### Community 252 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 264 - "RouteGradient"
Cohesion: 0.14
Nodes (3): RouteGradient, RouteNear, RouteNearTest

### Community 265 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 266 - "Modifier"
Cohesion: 0.23
Nodes (7): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing()

### Community 269 - "MapScreen"
Cohesion: 0.11
Nodes (13): PhoneZoom, FollowInputs, MapScreen(), MapUiState, KeepScreenOn(), rampZoomCap(), rememberHourNow(), rememberMinuteNow() (+5 more)

### Community 273 - "CarTopCard"
Cohesion: 0.18
Nodes (5): carFont(), CarIdlePanel, CarStationPrompt, CarTopCard, LimitSignView

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 282 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 286 - "Corner"
Cohesion: 0.27
Nodes (3): Corner, CornerAhead, Run

### Community 295 - ".setOnline"
Cohesion: 0.24
Nodes (3): MapZApp, shouldCancelRerouteWhenOffline(), NetworkCallback

### Community 297 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 299 - ".lanesFor"
Cohesion: 0.48
Nodes (3): distToSegment(), Lane, LaneAssist

### Community 302 - "LaneView"
Cohesion: 0.26
Nodes (4): LaneView, Head, LaneArrowShape, Shape

### Community 335 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 341 - "curveSummaryText"
Cohesion: 0.40
Nodes (3): curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest

### Community 345 - "CarPalette"
Cohesion: 0.29
Nodes (4): CarPalette, carPanel(), CarTripPanel, rgb()

### Community 437 - "SmoothFollower"
Cohesion: 0.19
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 439 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 442 - "RouteResult"
Cohesion: 0.12
Nodes (10): BeaconPlacement, TrafficIncident, RouteResult, AltOffer, Prepared, Remapped, State, TripSummary (+2 more)

### Community 446 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 457 - "CarBanner"
Cohesion: 0.33
Nodes (6): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE

### Community 464 - "MapZ/app/GmNav.kt"
Cohesion: 0.08
Nodes (18): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+10 more)

### Community 465 - "ChamferDrawable"
Cohesion: 0.20
Nodes (4): carPanelBackground(), AnimatorListenerAdapter, ChamferDrawable, CarAltOfferCard

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 501 - "OfflineMapsScreen"
Cohesion: 0.50
Nodes (3): offlineDeleteMessage(), OfflineMapsScreen(), OfflineOption()

### Community 553 - "parseInstruction"
Cohesion: 0.40
Nodes (3): InstructionParts, parseInstruction(), splitInstruction()

## Knowledge Gaps
- **115 isolated node(s):** `NO_GPS`, `NO_NET`, `REROUTING`, `EURO`, `MOTORWAY` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 809 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **472 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `.onFix`, `CarHazardPill`, `NavigationEngine`, `.build`, `NavSessionInstrumentedTest`, `AppStorage`, `.setOnline`, `MapZ/app/MotoTheme.kt`, `SpeechOut`, `RouteResult`, `SpeedFilter`, `MapZ/app/NavForegroundService.kt`, `.pick`, `ChamferDrawable`, `EtaTracker`, `OfflineMapsController`, `NavSafetyTest`, `RectF`, `Instruction`, `NavView`, `GeoPoint`, `AltitudeFilter`, `GeoTarget`?**
  _High betweenness centrality (0.093) - this node is a cross-community bridge._
- **Are the 6 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 6 INFERRED edges - model-reasoned connections that need verification._
- **What connects `NO_GPS`, `NO_NET`, `REROUTING` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0796221322537112 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `.collection`, `MapZ/app/MapScreen.kt`, `SmoothFollower`, `FollowMode`, `TripSummaryCard`, `userErrorText`, `PanelField`, `CameraLogicTest`, `NavSession`, `RouteResult`, `Paint`, `FreeDriveInfo.kt`, `MapZ/app/GmNav.kt`, `MapZ/app/MainActivity.kt`, `NavigationEngine`, `CameraPlacementTest`, `CarLogicTest`, `FollowerMath`, `.build`, `Instruction`, `DirectionsSheet`, `.createMap`, `Test`, `NavView`, `GeoPoint`, `NavExtras.kt`, `GeoTarget`, `.remember`, `NetworkCallback`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.053075396825396824 - nodes in this community are weakly interconnected._