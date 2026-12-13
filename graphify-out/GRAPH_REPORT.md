# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 198 files · ~242,265 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3886 nodes · 10250 edges · 570 communities (101 shown, 469 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 723 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `534c1be0`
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
- motonav/app/MapDrawer.kt
- NavSessionInstrumentedTest
- NavigationEngine
- RouteGradient
- .nearRoute
- .build
- AppStorage
- MapZ/app/MapLayers.kt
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
- GeoPoint
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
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
- RouteApi
- GmNavigationOverlay
- OfflineMapsController
- .finishedNearDestination
- NavSafetyTest
- PressScaleNode
- Screen
- CarLogicTest
- .createMap
- MapZ/app/Net.kt
- MapZ/app/Extras.kt
- Test
- Composable
- GeoPoint
- motonav/app/Cockpit.kt
- AltitudeFilter
- CarMapRenderer
- NavExtras.kt
- VoiceGuide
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
- MapZ/app/SmoothFollower.kt
- MapZ/app/SmoothFollower.kt
- Composable
- Box
- MapZ/app/MotoTheme.kt
- MapZ/app/MainActivity.kt
- .build
- Composable
- Composable
- RouteResult
- remember
- GeoPoint
- TripProgress
- Gpx
- Test
- .parse
- SavedStateCodec.kt
- GeoTarget
- min
- OffRouteDetectorTest
- MapZ/app/NavForegroundService.kt
- .start
- .onCreate
- RouteApi
- .remember
- SpeedCamera
- CockpitManeuverIcons
- .onLoaded
- Roundabout
- FollowerMath
- CarHazardPill
- SpeedFilter
- FastestRulesTest
- MapZ/app/SmoothFollower.kt
- MapZ/app/RouteBubbles.kt
- Test
- MapStyleTweaks
- ServerErrorKind
- RouteGradient
- TripSummaryCard
- GeoPoint
- .build
- MapScreen
- .setOnline
- CarTopCard
- .item
- motonav/app/Features.kt
- OfflineRegionObserver
- FollowMode
- Bitmap
- Gpx
- MapZ/app/CockpitMarker.kt
- .search
- MapZ/app/VoiceGuide.kt
- Screen
- Ride
- README.md
- LaneView
- MapZ/app/MapDialogs.kt
- MapZ/app/Cockpit.kt
- Typeface
- State
- .toInfo
- Ride
- .pick
- UtteranceProgressListener
- motonav/app/OfflineMaps.kt
- SearchPurpose
- SearchPurpose
- GpxTest
- CarBanner
- CarMapRecoveryTest.kt
- MapZ/app/CockpitFx.kt
- ChamferDrawable
- CarTestModeTest.kt
- .build
- CurveStrip
- NavView
- MapStyleTweaks
- MapZ/app/CarMapRenderer.kt
- DrawerItem
- OfflineRegionDeleteCallback
- FuelTile.kt
- RouteResult
- .updateUnsafe
- CurveSeries
- WeatherService
- OfflineMapsScreen
- CurveStrip
- .scheduleRetry
- CameraKind
- SearchCallback
- ListOfflineRegionsCallback
- .collection
- OfflineRegion
- .parse

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 136 edges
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

## Communities (570 total, 469 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.06
Nodes (8): carDistance(), CarIcons, durationDistanceText(), MotoCarAppService, plural(), carDistance(), CarIcons, distanceText()

### Community 1 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "MapZ/app/MapScreen.kt"
Cohesion: 0.05
Nodes (3): KeepScreenOn(), rememberHourNow(), rememberMinuteNow()

### Community 4 - "Composable"
Cohesion: 0.19
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.10
Nodes (7): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession, State, AppSettings, Waypoint

### Community 8 - "motonav/app/MapDrawer.kt"
Cohesion: 0.13
Nodes (6): SplashIntro(), normalizeShape(), ShapeNorm, DrawerItem(), MapDrawerContent(), MapZMark()

### Community 13 - ".nearRoute"
Cohesion: 0.28
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (11): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, durationDistanceText(), listLimit() (+3 more)

### Community 16 - "AppStorage"
Cohesion: 0.10
Nodes (10): PlaceSearch, placeKey(), routeKey(), ActiveNav, AppSettings, AppStorage, Place, SavedRoute (+2 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.17
Nodes (3): AppStorage, Place, SavedRoute

### Community 22 - "Composable"
Cohesion: 0.13
Nodes (25): AppIcon, CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow(), profileLabel() (+17 more)

### Community 25 - "CarHud.kt"
Cohesion: 0.11
Nodes (15): argb(), CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground() (+7 more)

### Community 26 - "userErrorText"
Cohesion: 0.20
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

### Community 38 - "GeoPoint"
Cohesion: 0.12
Nodes (10): AnnouncementPlanner, Curve, NavProgress, OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN, Sign (+2 more)

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "PoiPanel"
Cohesion: 0.29
Nodes (15): CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider() (+7 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "CameraLogicTest"
Cohesion: 0.09
Nodes (3): RouteCompare, ZoomFilter, CameraLogicTest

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
Cohesion: 0.14
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.14
Nodes (5): CockpitStartButton(), CurveLayout, SpeedGauge(), ClassicColors, SpeedGauge()

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.19
Nodes (19): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+11 more)

### Community 85 - "NavSafetyTest"
Cohesion: 0.12
Nodes (7): acceptsResultFor(), crashSafeScope(), needsHideSchedule(), resumeStampStale(), withoutRouteExtras(), writeTextAtomically(), NavSafetyTest

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.11
Nodes (6): CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 95 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 96 - "MapZ/app/Extras.kt"
Cohesion: 0.10
Nodes (9): CameraKind, FIXED, SECTION_END, SECTION_START, curveSummaryShort(), fuelErrorText(), TrafficService, WeatherPoint (+1 more)

### Community 98 - "Test"
Cohesion: 0.13
Nodes (7): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.11
Nodes (21): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), AltRouteCard(), BackButton(), CategoryChips(), dateText(), ElevationChart() (+13 more)

### Community 101 - "motonav/app/Cockpit.kt"
Cohesion: 0.26
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 102 - "AltitudeFilter"
Cohesion: 0.12
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.16
Nodes (11): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+3 more)

### Community 197 - "GeoPoint"
Cohesion: 0.13
Nodes (3): SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "motonav/app/MapMath.kt"
Cohesion: 0.17
Nodes (4): googleStyleZoom(), MapHelpers, routeWidth(), ZoomHysteresis

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.13
Nodes (28): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, Lane, AltRouteCard(), LaneRow(), AltitudeChip() (+20 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.11
Nodes (14): RoadPlaqueView, RoadPlaque(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL (+6 more)

### Community 202 - "Paint"
Cohesion: 0.27
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 204 - "PoiCategory"
Cohesion: 0.12
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.12
Nodes (7): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine, Sign

### Community 209 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 210 - "MapZ/app/Extras.kt"
Cohesion: 0.27
Nodes (5): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), TrafficService

### Community 211 - ".select"
Cohesion: 0.20
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "MapZ/app/MapMath.kt"
Cohesion: 0.17
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 217 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "Box"
Cohesion: 0.26
Nodes (3): Cache, CameraSearch, Result

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.08
Nodes (12): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography() (+4 more)

### Community 222 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 224 - "Composable"
Cohesion: 0.24
Nodes (14): CockpitCardRow(), simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RecentTiles() (+6 more)

### Community 225 - "Composable"
Cohesion: 0.10
Nodes (20): CockpitStartButton(), CategoryChips(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), roadClassZoom(), variantLineColor(), BottomPanel() (+12 more)

### Community 226 - "RouteResult"
Cohesion: 0.24
Nodes (6): CameraSearch, samplePointsAlong(), SpeedCamera, RouteResult, Key, RouteCalcCache

### Community 227 - "remember"
Cohesion: 0.13
Nodes (6): NavFitText(), numberWithUnit(), rememberInBackground(), Cockpit, ThemeState, rememberInBackground()

### Community 228 - "GeoPoint"
Cohesion: 0.13
Nodes (7): BeaconPlacement, rideCurviness(), Geo, GeoPoint, Match, OffRouteDetector, routeOverlapShare()

### Community 235 - "SavedStateCodec.kt"
Cohesion: 0.24
Nodes (5): decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), SavedStateCodecTest

### Community 236 - "GeoTarget"
Cohesion: 0.22
Nodes (3): GeoTarget, GeoUri, PendingGeo

### Community 238 - "min"
Cohesion: 0.17
Nodes (4): Cache, CurvePoint, CurveProfile, FarRouteCtx

### Community 243 - "RouteApi"
Cohesion: 0.13
Nodes (6): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteApi

### Community 244 - ".remember"
Cohesion: 0.14
Nodes (20): CockpitManeuverIcon(), DirectionsSheet(), DirectionsTop(), Box, RequestStartupPermissions(), BottomPanel(), BrowseTop(), ChipButton() (+12 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.21
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.31
Nodes (3): Group, Info, OfflineArea

### Community 250 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 254 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 259 - "Test"
Cohesion: 0.11
Nodes (8): EtaTracker, curveSummaryShort(), curveSummaryText(), suggestFastestForRain(), CurveSummaryTextTest, EtaTrackerTest, NavTuningArrivalTest, RainHintTest

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 261 - "ServerErrorKind"
Cohesion: 0.40
Nodes (5): RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

### Community 264 - "RouteGradient"
Cohesion: 0.15
Nodes (3): RouteGradient, RouteNear, RouteNearTest

### Community 266 - "GeoPoint"
Cohesion: 0.22
Nodes (4): CurveSeries, geometryOnRoute(), GeoPoint, RouteBubbles

### Community 269 - "MapScreen"
Cohesion: 0.10
Nodes (10): PhoneZoom, FollowInputs, MapScreen(), NetworkCallback, MapUiState, rampZoomCap(), roundaboutZoomCap(), motionEnter() (+2 more)

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.10
Nodes (21): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+13 more)

### Community 282 - "FollowMode"
Cohesion: 0.20
Nodes (5): CameraReturn, FollowMode, HEADING, NORTH_UP, OFF

### Community 297 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 299 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 302 - "LaneView"
Cohesion: 0.24
Nodes (5): LaneView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 303 - "MapZ/app/MapDialogs.kt"
Cohesion: 0.33
Nodes (4): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog()

### Community 307 - "MapZ/app/Cockpit.kt"
Cohesion: 0.17
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape()

### Community 324 - "State"
Cohesion: 0.17
Nodes (5): Prepared, Remapped, State, TripSummary, Utterance

### Community 333 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 439 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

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
Nodes (23): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+15 more)

### Community 481 - "CurveStrip"
Cohesion: 0.33
Nodes (4): CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 485 - "MapZ/app/CarMapRenderer.kt"
Cohesion: 0.10
Nodes (3): CarLaneRow, EdgeGlowView, LimitSignView

### Community 487 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 493 - "RouteResult"
Cohesion: 0.22
Nodes (6): TrafficIncident, RouteResult, Item, NdwHazards, Key, RouteCalcCache

### Community 501 - "OfflineMapsScreen"
Cohesion: 0.50
Nodes (3): offlineDeleteMessage(), OfflineMapsScreen(), OfflineOption()

### Community 506 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

## Knowledge Gaps
- **115 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 804 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **469 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `MapZ/app/MapScreen.kt`, `Test`, `CarMapRenderer`, `NavSessionInstrumentedTest`, `.build`, `.setOnline`, `AppStorage`, `CarHud.kt`, `MapZ/app/VoiceGuide.kt`, `.handleLocationUnsafe`, `State`, `.pick`, `OfflineMapsController`, `NavSafetyTest`, `.build`, `MapZ/app/MotoTheme.kt`, `.createMap`, `NavView`, `GeoPoint`, `MapZ/app/CarMapRenderer.kt`, `AltitudeFilter`, `.onFix`, `GeoTarget`, `.updateUnsafe`, `MapZ/app/NavForegroundService.kt`, `.start`, `CarHazardPill`, `SpeedFilter`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05723905723905724 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `.collection`, `MapZ/app/MapScreen.kt`, `TripSummaryCard`, `FollowMode`, `userErrorText`, `PanelField`, `SunTimesTest`, `CameraLogicTest`, `MapZ/app/MapDialogs.kt`, `NavSession`, `.handleLocationUnsafe`, `FreeDriveInfo.kt`, `Instruction`, `CameraPlacementTest`, `MapZ/app/SmoothFollower.kt`, `.build`, `.createMap`, `MapZ/app/MainActivity.kt`, `Test`, `NavView`, `GeoPoint`, `GeoPoint`, `FuelTile.kt`, `GeoTarget`, `NavExtras.kt`, `min`, `.remember`, `SpeedCamera`?**
  _High betweenness centrality (0.078) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.04750512645249488 - nodes in this community are weakly interconnected._