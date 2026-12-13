# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 203 files · ~246,952 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3958 nodes · 10455 edges · 587 communities (104 shown, 483 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 733 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e062fbaa`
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
- DrawerItem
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
- MapZ/app/CockpitMarker.kt
- PoiCategory
- FuelSearch
- SpeechQueue
- NavigationEngine
- EtaTracker
- CameraSearch
- .select
- MapZ/app/MapMath.kt
- motonav/app/ManeuverIcons.kt
- CameraPlacementTest
- .compact
- .search
- Composable
- MapZ/app/NavigationEngine.kt
- DirectionsSheet
- .parse
- Composable
- RouteResult
- Composable
- Key
- remember
- GeoPoint
- TripProgress
- Place
- Gpx
- Test
- suggestFastestForRain
- SavedStateCodec.kt
- SettingsScreen
- CurveProfile
- OffRouteDetectorTest
- abs
- RouteApi
- .remember
- VoiceGuide
- CockpitManeuverIcons
- .onLoaded
- NavForegroundService
- AppIcon
- CameraTile.kt
- Ride
- FastestRulesTest
- UtteranceProgressListener
- Paint
- SunTimesTest
- MapStyleTweaks
- RouteGradient
- RouteGradient
- CarHudExtras.kt
- GeoPoint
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
- Roundabout
- README.md
- LaneView
- motonav/app/MotoTheme.kt
- CarMapRecoveryTest.kt
- SearchCallback
- Typeface
- FitTextView
- motonav/app/Cockpit.kt
- .toInfo
- MapZ/app/MainActivity.kt
- .pick
- curveSummaryText
- PoiCategory
- SmoothFollower
- motonav/app/OfflineMaps.kt
- SpeechOut
- RouteResult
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
- .updateUnsafe
- OfflineMapsScreen
- Bitmap
- MapZ/app/RouteBubbles.kt
- ListOfflineRegionsCallback
- cos
- TripSummaryCard
- OfflineRegionDeleteCallback
- .duplicatesOf
- CurveStrip
- Composable
- .onCreate
- MapDrawerContent
- NavigationOverlay
- .onCreate
- MotoCarAppService
- .get

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 127 edges
2. `CarMapRenderer` - 118 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `GeoPoint` - 66 edges
6. `MapScreen()` - 65 edges
7. `NavigationEngine` - 60 edges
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

## Communities (587 total, 483 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (5): carDistance(), durationDistanceText(), plural(), carDistance(), distanceText()

### Community 1 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "Composable"
Cohesion: 0.20
Nodes (13): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+5 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.09
Nodes (4): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession

### Community 8 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 10 - "NavigationEngine"
Cohesion: 0.13
Nodes (3): NavigationEngine, routeOverlapShare(), NavigationEngineTest

### Community 12 - "SmoothFollower"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 13 - ".nearRoute"
Cohesion: 0.33
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.17
Nodes (12): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, durationDistanceText() (+4 more)

### Community 16 - "AppStorage"
Cohesion: 0.16
Nodes (6): routeKey(), ActiveNav, AppSettings, AppStorage, SavedRoute, Waypoint

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.15
Nodes (5): AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "Composable"
Cohesion: 0.28
Nodes (19): CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow(), profileLabel(), ProfilePill() (+11 more)

### Community 25 - "CarHud.kt"
Cohesion: 0.13
Nodes (10): argb(), CarCurveCard, CarDims, CarPalette, carPanel(), CarTripPanel, rgb(), ShapeView (+2 more)

### Community 26 - "userErrorText"
Cohesion: 0.19
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 28 - "MapZ/app/Features.kt"
Cohesion: 0.12
Nodes (13): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast() (+5 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Intent"
Cohesion: 0.14
Nodes (3): CarNavigationSync, MotoCarSession, DefaultLifecycleObserver

### Community 36 - ".build"
Cohesion: 0.13
Nodes (15): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+7 more)

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 41 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.14
Nodes (12): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), cockpitRoundShape(), CockpitShape (+4 more)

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
Cohesion: 0.24
Nodes (4): Lane, laneHint(), laneHintOrAny(), LaneHintTest

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "NavSession"
Cohesion: 0.06
Nodes (4): logIgnored(), AltOffer, NavSession, Utterance

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "FreeDriveInfo.kt"
Cohesion: 0.14
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.12
Nodes (8): CockpitStartButton(), CurveLayout, SpeedGauge(), SplashIntro(), ClassicColors, normalizeShape(), ShapeNorm, SpeedGauge()

### Community 80 - "remember"
Cohesion: 0.12
Nodes (6): enterMotion(), MotionTokens, rememberInBackground(), CockpitManeuverIcon(), enterMotion(), rememberInBackground()

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.19
Nodes (16): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+8 more)

### Community 85 - "NavSafetyTest"
Cohesion: 0.12
Nodes (8): acceptsResultFor(), crashSafeScope(), needsHideSchedule(), resumeStampStale(), shouldCancelRerouteWhenOffline(), withoutRouteExtras(), writeTextAtomically(), NavSafetyTest

### Community 88 - "motonav/app/MapMath.kt"
Cohesion: 0.12
Nodes (4): MapLayers, MapHelpers, routeWidth(), ZoomHysteresis

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.11
Nodes (5): CarNight, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 95 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 96 - "MapZ/app/Extras.kt"
Cohesion: 0.08
Nodes (14): TrafficService, WeatherPoint, WeatherService, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch (+6 more)

### Community 98 - "Test"
Cohesion: 0.12
Nodes (7): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.13
Nodes (18): AltRouteCard(), BackButton(), CategoryChips(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton(), FeatureTopBar() (+10 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.20
Nodes (12): RerouteLine(), EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners() (+4 more)

### Community 197 - "GeoPoint"
Cohesion: 0.15
Nodes (5): samplePointsAlong(), RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (32): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+24 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.11
Nodes (15): RoadPlaqueView, RoadPlaque(), SpeedSign(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY (+7 more)

### Community 204 - "PoiCategory"
Cohesion: 0.12
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.12
Nodes (7): Cache, CurveProfile, ElevationService, Curve, Geo, Match, NavigationEngine

### Community 210 - "CameraSearch"
Cohesion: 0.28
Nodes (3): Cache, CameraSearch, Result

### Community 211 - ".select"
Cohesion: 0.20
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "MapZ/app/MapMath.kt"
Cohesion: 0.19
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "MapZ/app/NavigationEngine.kt"
Cohesion: 0.09
Nodes (16): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), AnnouncementPlanner, Curve, formatDistanceShort(), Instruction, NavProgress (+8 more)

### Community 221 - "DirectionsSheet"
Cohesion: 0.19
Nodes (5): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop()

### Community 222 - ".parse"
Cohesion: 0.16
Nodes (4): GeoTarget, GeoUri, PendingGeo, GeoUriTest

### Community 223 - "Composable"
Cohesion: 0.21
Nodes (15): CockpitCardRow(), Curviness, curvinessOf(), simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar() (+7 more)

### Community 224 - "RouteResult"
Cohesion: 0.32
Nodes (4): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong()

### Community 225 - "Composable"
Cohesion: 0.10
Nodes (21): CockpitStartButton(), CategoryChips(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), roadClassZoom(), variantLineColor(), BottomPanel() (+13 more)

### Community 228 - "GeoPoint"
Cohesion: 0.10
Nodes (7): BeaconPlacement, rideCurviness(), Geo, GeoPoint, Match, OffRouteDetector, WaypointMarkers

### Community 231 - "Place"
Cohesion: 0.18
Nodes (4): PlaceSearch, placeKey(), Place, CombinedSearch

### Community 235 - "SavedStateCodec.kt"
Cohesion: 0.24
Nodes (5): decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), SavedStateCodecTest

### Community 236 - "SettingsScreen"
Cohesion: 0.32
Nodes (6): groupOpen(), SettingsGroupHeader(), SettingsScreen(), SettingSwitch(), toggleGroup(), VoiceRow()

### Community 238 - "CurveProfile"
Cohesion: 0.16
Nodes (5): Cache, CurvePoint, CurveProfile, SignedCache, FarRouteCtx

### Community 243 - "RouteApi"
Cohesion: 0.09
Nodes (12): AvoidOptions, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteApi, RouteServerException (+4 more)

### Community 244 - ".remember"
Cohesion: 0.23
Nodes (17): Box, RequestStartupPermissions(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DrawRouteBar(), HScrollRow() (+9 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.27
Nodes (3): Group, Info, OfflineArea

### Community 250 - "CameraTile.kt"
Cohesion: 0.24
Nodes (6): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera

### Community 252 - "Ride"
Cohesion: 0.21
Nodes (6): rideCurveCount(), RideShare, Ride, RidePoint, RideStore, simplifyShape()

### Community 256 - "Paint"
Cohesion: 0.22
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 264 - "RouteGradient"
Cohesion: 0.13
Nodes (3): RouteGradient, RouteNear, RouteNearTest

### Community 265 - "CarHudExtras.kt"
Cohesion: 0.11
Nodes (8): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, EdgeGlowView

### Community 266 - "GeoPoint"
Cohesion: 0.20
Nodes (4): geometryOnRoute(), GeoPoint, PlaceSearch, RouteBubbles

### Community 269 - "MapScreen"
Cohesion: 0.10
Nodes (12): FollowInputs, MapScreen(), NetworkCallback, MapUiState, KeepScreenOn(), rampZoomCap(), rememberHourNow(), rememberMinuteNow() (+4 more)

### Community 273 - "CarTopCard"
Cohesion: 0.18
Nodes (5): carFont(), CarIdlePanel, CarStationPrompt, CarTopCard, LimitSignView

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.12
Nodes (14): climbOf(), curvinessDots(), distToSegment(), LaneAssist, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+6 more)

### Community 282 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 286 - "Corner"
Cohesion: 0.47
Nodes (3): Corner, CornerAhead, Run

### Community 297 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 302 - "LaneView"
Cohesion: 0.24
Nodes (5): LaneView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 303 - "motonav/app/MotoTheme.kt"
Cohesion: 0.12
Nodes (4): Cockpit, MotoTheme(), ThemeState, MotoNavTheme()

### Community 324 - "motonav/app/Cockpit.kt"
Cohesion: 0.23
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 335 - "MapZ/app/MainActivity.kt"
Cohesion: 0.07
Nodes (3): MainActivity, FileSourceCallback, MainActivity

### Community 337 - ".pick"
Cohesion: 0.26
Nodes (4): CarAlert, CarAlertPicker, CarHostAlerts, CarAlertPickerTest

### Community 341 - "curveSummaryText"
Cohesion: 0.40
Nodes (3): curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest

### Community 345 - "PoiCategory"
Cohesion: 0.21
Nodes (7): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch

### Community 437 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 439 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.22
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 442 - "RouteResult"
Cohesion: 0.12
Nodes (10): TrafficIncident, RouteResult, Prepared, Remapped, State, TripSummary, Item, NdwHazards (+2 more)

### Community 446 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 457 - "CarBanner"
Cohesion: 0.21
Nodes (7): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarStatusPicker

### Community 464 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.08
Nodes (19): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+11 more)

### Community 465 - "ChamferDrawable"
Cohesion: 0.20
Nodes (4): carPanelBackground(), AnimatorListenerAdapter, ChamferDrawable, CarAltOfferCard

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 501 - "OfflineMapsScreen"
Cohesion: 0.50
Nodes (3): offlineDeleteMessage(), OfflineMapsScreen(), OfflineOption()

### Community 550 - "CurveStrip"
Cohesion: 0.33
Nodes (4): CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 553 - "Composable"
Cohesion: 0.33
Nodes (4): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog()

### Community 563 - "MapDrawerContent"
Cohesion: 0.47
Nodes (3): DrawerItem(), MapDrawerContent(), MapZMark()

## Knowledge Gaps
- **115 isolated node(s):** `NO_GPS`, `NO_NET`, `REROUTING`, `EURO`, `MOTORWAY` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 814 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **483 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `CarHudExtras.kt`, `NavigationEngine`, `.build`, `NavSessionInstrumentedTest`, `AppStorage`, `.setOnline`, `MapZ/app/MotoTheme.kt`, `SpeechOut`, `RouteResult`, `SpeedFilter`, `MapZ/app/NavForegroundService.kt`, `.pick`, `ChamferDrawable`, `EtaTracker`, `OfflineMapsController`, `NavSafetyTest`, `MapZ/app/NavigationEngine.kt`, `.parse`, `NavView`, `GeoPoint`, `AltitudeFilter`?**
  _High betweenness centrality (0.090) - this node is a cross-community bridge._
- **Are the 6 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 6 INFERRED edges - model-reasoned connections that need verification._
- **What connects `NO_GPS`, `NO_NET`, `REROUTING` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07171717171717172 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `MapZ/app/MapScreen.kt`, `SunTimesTest`, `FollowMode`, `TripSummaryCard`, `userErrorText`, `.duplicatesOf`, `PanelField`, `Composable`, `CameraLogicTest`, `NavSession`, `FreeDriveInfo.kt`, `MapZ/app/CockpitMarker.kt`, `MapZ/app/MainActivity.kt`, `CameraPlacementTest`, `MapZ/app/NavigationEngine.kt`, `DirectionsSheet`, `.parse`, `.createMap`, `.build`, `Test`, `NavView`, `GeoPoint`, `GeoPoint`, `NavExtras.kt`, `CurveProfile`, `abs`, `.remember`, `CameraTile.kt`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05223880597014925 - nodes in this community are weakly interconnected._