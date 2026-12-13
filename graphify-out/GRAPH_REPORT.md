# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 203 files · ~246,908 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3958 nodes · 10464 edges · 568 communities (98 shown, 470 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 742 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `2dab7125`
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
- SmoothFollower
- .nearRoute
- .build
- AppStorage
- MapZ/app/MapLayers.kt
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
- Place
- GmNavigationOverlay
- OfflineMapsController
- .finishedNearDestination
- NavSafetyTest
- PressScaleNode
- Screen
- CarLogicTest
- FollowerMath
- .updateUnsafe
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
- MapZ/app/Extras.kt
- .select
- RectF
- motonav/app/ManeuverIcons.kt
- CameraPlacementTest
- .compact
- CarRoutePreviewScreen
- Composable
- PanelField
- cockpitPanelShape
- .parse
- motonav/app/Cockpit.kt
- Composable
- Composable
- Key
- remember
- GeoPoint
- TripProgress
- Gpx
- Test
- suggestFastestForRain
- SavedStateCodec.kt
- SettingsScreen
- min
- OffRouteDetectorTest
- MapZ/app/NavForegroundService.kt
- MapZ/app/VoiceGuide.kt
- RouteApi
- .remember
- VoiceGuide
- CockpitManeuverIcons
- LatLngBounds
- Roundabout
- AppIcon
- CarHudExtras.kt
- Ride
- FastestRulesTest
- UtteranceProgressListener
- SunTimesTest
- MapStyleTweaks
- CurveStrip
- RouteGradient
- Composable
- motonav/app/PlaceSearch.kt
- .build
- MapScreen
- .onCreate
- CarTopCard
- .finishedNearDestination
- MapZ/app/OfflineMaps.kt
- FailureKind
- motonav/app/Features.kt
- OfflineRegionObserver
- CameraLogic.kt
- UtteranceProgressListener
- Corner
- Gpx
- CurveSeries
- MotoCarAppService
- .setOnline
- Screen
- ServerErrorKind
- MainActivity
- README.md
- LaneView
- CarMapRecoveryTest.kt
- SearchCallback
- Typeface
- .onLoaded
- MapZ/app/MainActivity.kt
- .pick
- cos
- motonav/app/OfflineMaps.kt
- State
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
- OfflineRegionDeleteCallback
- OfflineMapsScreen
- .destroyMap
- ListOfflineRegionsCallback
- .collection
- OfflineRegionDeleteCallback

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 142 edges
2. `CarMapRenderer` - 118 edges
3. `GeoPoint` - 71 edges
4. `NavSession` - 71 edges
5. `GeoPoint` - 69 edges
6. `MapScreen()` - 65 edges
7. `NavigationEngine` - 61 edges
8. `MapScreen()` - 59 edges
9. `RouteResult` - 53 edges
10. `RouteResult` - 45 edges

## Surprising Connections (you probably didn't know these)
- `CarSearchScreen` --references--> `Job`  [EXTRACTED]
  com/motonav/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavForegroundService` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavForegroundService.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavSession` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavSession.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `MapScreen()` --calls--> `PanelPrefs`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/PanelPrefs.kt
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  com/motonav/app/MapScreen.kt → com/motonav/app/Features.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (568 total, 470 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (6): CarNavigationSync, carDistance(), durationDistanceText(), plural(), carDistance(), MotoCarAppService

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "MapZ/app/MapScreen.kt"
Cohesion: 0.05
Nodes (4): KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions()

### Community 4 - "Composable"
Cohesion: 0.16
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (3): AnnouncementPlanner, AltOffer, NavSession

### Community 8 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.12
Nodes (11): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), ManeuverIcon(), SplashIntro(), normalizeShape(), ShapeNorm (+3 more)

### Community 10 - "NavigationEngine"
Cohesion: 0.12
Nodes (4): Curve, NavigationEngine, routeOverlapShare(), NavigationEngineTest

### Community 12 - "SmoothFollower"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 13 - ".nearRoute"
Cohesion: 0.33
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.16
Nodes (11): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, distanceText() (+3 more)

### Community 16 - "AppStorage"
Cohesion: 0.16
Nodes (6): routeKey(), ActiveNav, AppSettings, AppStorage, SavedRoute, Waypoint

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.15
Nodes (6): RecentTiles(), AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "Composable"
Cohesion: 0.31
Nodes (18): CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow(), profileLabel(), RecentPlacesScreen() (+10 more)

### Community 25 - "CarPalette"
Cohesion: 0.13
Nodes (12): argb(), CarCurveCard, CarDims, CarPalette, carPanel(), carPanelBackground(), CarStationPrompt, CarTripPanel (+4 more)

### Community 26 - "userErrorText"
Cohesion: 0.19
Nodes (6): RouteServerException, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 28 - "MapZ/app/Features.kt"
Cohesion: 0.12
Nodes (14): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, Lane, LaneAssist, overpass() (+6 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 36 - ".build"
Cohesion: 0.15
Nodes (14): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen (+6 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 41 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.08
Nodes (12): amberScheme(), Cockpit, CockpitMode, CockpitPalette, cockpitTypography(), MotoTheme(), ThemeState, variableFamily() (+4 more)

### Community 44 - "PoiPanel"
Cohesion: 0.29
Nodes (15): CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider() (+7 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "CameraLogicTest"
Cohesion: 0.12
Nodes (3): CameraReturn, ZoomFilter, CameraLogicTest

### Community 48 - "LaneHintTest"
Cohesion: 0.25
Nodes (3): laneHint(), laneHintOrAny(), LaneHintTest

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "NavSession"
Cohesion: 0.07
Nodes (8): logIgnored(), RouteResult, AltOffer, NavSession, Prepared, Remapped, TripSummary, Utterance

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "FreeDriveInfo.kt"
Cohesion: 0.16
Nodes (7): PlaceCandidate, RoadCandidate, RoadPicker, readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel(), FreeDriveInfoTest

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.12
Nodes (7): CockpitStartButton(), CurveLayout, SpeedGauge(), Stat(), TripSummaryCard(), ClassicColors, SpeedGauge()

### Community 80 - "Place"
Cohesion: 0.19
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

### Community 94 - ".updateUnsafe"
Cohesion: 0.18
Nodes (3): carPixelRatioFor(), NightSignals, rampZoomCap()

### Community 95 - "MapZ/app/Net.kt"
Cohesion: 0.13
Nodes (4): await(), Callback, Net, Net

### Community 96 - "MapZ/app/Extras.kt"
Cohesion: 0.12
Nodes (14): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText(), geometryOnRoute() (+6 more)

### Community 98 - "Test"
Cohesion: 0.09
Nodes (11): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom() (+3 more)

### Community 99 - "Composable"
Cohesion: 0.08
Nodes (24): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), AltRouteCard(), BackButton(), CategoryChips(), dateText() (+16 more)

### Community 101 - "MapZ/app/Cockpit.kt"
Cohesion: 0.22
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape()

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 103 - "CarMapRenderer"
Cohesion: 0.06
Nodes (6): CarMapRenderer, googleStyleZoom(), RouteGradient, FollowFrame, FrameGate, SmoothFollower

### Community 109 - "NavExtras.kt"
Cohesion: 0.16
Nodes (11): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+3 more)

### Community 197 - "GeoPoint"
Cohesion: 0.13
Nodes (6): GeoPoint, RouteResult, SpeedInterval, AvoidOptions, RouteApi, RouteBubbles

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.11
Nodes (29): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+21 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.11
Nodes (15): RoadPlaqueView, RoadPlaque(), SpeedSign(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY (+7 more)

### Community 202 - "Paint"
Cohesion: 0.06
Nodes (8): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape, CockpitMarker, FuelTile, RouteBubbles, CockpitMarker

### Community 204 - "PoiCategory"
Cohesion: 0.12
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 206 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.10
Nodes (3): CarAlert, CarHostAlerts, NavForegroundService

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.13
Nodes (6): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine

### Community 210 - "MapZ/app/Extras.kt"
Cohesion: 0.06
Nodes (22): CameraTile, Cache, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort() (+14 more)

### Community 211 - ".select"
Cohesion: 0.20
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "RectF"
Cohesion: 0.09
Nodes (6): MapHelpers, routeWidth(), ZoomHysteresis, MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 218 - "CarRoutePreviewScreen"
Cohesion: 0.21
Nodes (3): CarRoutePreviewScreen, CarSearchScreen, SearchCallback

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "PanelField"
Cohesion: 0.21
Nodes (7): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs

### Community 221 - "cockpitPanelShape"
Cohesion: 0.32
Nodes (4): DirectionsTop(), ChamferShape, cockpitPanelShape(), CockpitShape

### Community 222 - ".parse"
Cohesion: 0.16
Nodes (4): GeoTarget, GeoUri, PendingGeo, GeoUriTest

### Community 223 - "motonav/app/Cockpit.kt"
Cohesion: 0.29
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 224 - "Composable"
Cohesion: 0.24
Nodes (15): CockpitCardRow(), simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen() (+7 more)

### Community 225 - "Composable"
Cohesion: 0.08
Nodes (24): CockpitStartButton(), CategoryChips(), InstructionParts, parseInstruction(), splitInstruction(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen() (+16 more)

### Community 226 - "Key"
Cohesion: 0.24
Nodes (4): Key, RouteCalcCache, Key, RouteCalcCache

### Community 227 - "remember"
Cohesion: 0.18
Nodes (3): NavFitText(), numberWithUnit(), rememberInBackground()

### Community 228 - "GeoPoint"
Cohesion: 0.11
Nodes (8): BeaconPlacement, rideCurviness(), Geo, GeoPoint, Match, OffRouteDetector, SpeedInterval, RouteApiLogicTest

### Community 235 - "SavedStateCodec.kt"
Cohesion: 0.24
Nodes (5): decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), SavedStateCodecTest

### Community 236 - "SettingsScreen"
Cohesion: 0.32
Nodes (6): groupOpen(), SettingsGroupHeader(), SettingsScreen(), SettingSwitch(), toggleGroup(), VoiceRow()

### Community 238 - "min"
Cohesion: 0.12
Nodes (10): Cache, CurvePoint, CurveProfile, SignedCache, formatDistanceShort(), OffRouteDecision, NONE, REROUTE (+2 more)

### Community 244 - ".remember"
Cohesion: 0.28
Nodes (14): Box, BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HScrollRow(), NavPlaceCard() (+6 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 250 - "CarHudExtras.kt"
Cohesion: 0.10
Nodes (8): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, EdgeGlowView

### Community 252 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 261 - "CurveStrip"
Cohesion: 0.33
Nodes (4): CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 264 - "RouteGradient"
Cohesion: 0.11
Nodes (4): RouteGradient, FarRouteCtx, RouteNear, RouteNearTest

### Community 265 - "Composable"
Cohesion: 0.33
Nodes (4): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog()

### Community 269 - "MapScreen"
Cohesion: 0.11
Nodes (9): PhoneZoom, FollowInputs, MapScreen(), NetworkCallback, MapUiState, roundaboutZoomCap(), motionEnter(), motionExit() (+1 more)

### Community 273 - "CarTopCard"
Cohesion: 0.15
Nodes (6): carFont(), CarIdlePanel, CarTopCard, FitTextView, CarAltOfferCard, LimitSignView

### Community 278 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.07
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 282 - "CameraLogic.kt"
Cohesion: 0.13
Nodes (5): FollowMode, HEADING, NORTH_UP, OFF, RouteCompare

### Community 286 - "Corner"
Cohesion: 0.47
Nodes (3): Corner, CornerAhead, Run

### Community 297 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 298 - "ServerErrorKind"
Cohesion: 0.50
Nodes (4): ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

### Community 299 - "MainActivity"
Cohesion: 0.12
Nodes (3): MainActivity, FileSourceCallback, SplashIntro()

### Community 302 - "LaneView"
Cohesion: 0.24
Nodes (5): LaneView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 331 - ".onLoaded"
Cohesion: 0.26
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 439 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 442 - "State"
Cohesion: 0.18
Nodes (3): AnnouncementPlanner, NavProgress, State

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
Nodes (21): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+13 more)

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 501 - "OfflineMapsScreen"
Cohesion: 0.50
Nodes (3): offlineDeleteMessage(), OfflineMapsScreen(), OfflineOption()

## Knowledge Gaps
- **115 isolated node(s):** `NONE`, `REROUTE`, `REROUTE_CERTAIN`, `NO_GPS`, `NO_NET` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 813 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **470 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `.collection`, `.onFix`, `CarMapRenderer`, `NavSessionInstrumentedTest`, `NavigationEngine`, `.build`, `AppStorage`, `CarTopCard`, `CarPalette`, `.setOnline`, `MapZ/app/MotoTheme.kt`, `State`, `CarCornerRibbon.kt`, `SpeedFilter`, `MapZ/app/NavForegroundService.kt`, `.pick`, `EtaTracker`, `OfflineMapsController`, `NavSafetyTest`, `.build`, `.updateUnsafe`, `.parse`, `Test`, `NavView`, `GeoPoint`, `AltitudeFilter`, `.update`, `MapZ/app/NavForegroundService.kt`, `MapZ/app/VoiceGuide.kt`, `CarHudExtras.kt`?**
  _High betweenness centrality (0.106) - this node is a cross-community bridge._
- **Are the 6 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 6 INFERRED edges - model-reasoned connections that need verification._
- **What connects `NONE`, `REROUTE`, `REROUTE_CERTAIN` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06666666666666667 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `.collection`, `MapZ/app/MapScreen.kt`, `Composable`, `SunTimesTest`, `RouteGradient`, `Composable`, `CameraLogic.kt`, `userErrorText`, `PanelField`, `CameraLogicTest`, `cos`, `NavSession`, `FreeDriveInfo.kt`, `Paint`, `MapZ/app/GmNav.kt`, `MapZ/app/MainActivity.kt`, `MapZ/app/Extras.kt`, `CameraPlacementTest`, `FollowerMath`, `cockpitPanelShape`, `.parse`, `.build`, `.updateUnsafe`, `PanelField`, `Test`, `Composable`, `GeoPoint`, `GeoPoint`, `NavView`, `NavExtras.kt`, `MapZ/app/NavForegroundService.kt`, `.remember`, `.destroyMap`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.048130322102924845 - nodes in this community are weakly interconnected._