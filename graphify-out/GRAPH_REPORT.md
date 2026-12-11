# Graph Report - MapZ  (2026-12-11)

## Corpus Check
- 188 files · ~238,780 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3787 nodes · 10044 edges · 544 communities (91 shown, 453 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 686 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f86a9b1c`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- motonav/app/Features.kt
- MapZ/app/MotoCarApp.kt
- CameraGeometryTest
- MapZ/app/MapScreen.kt
- .parse
- Review Focus
- Instruction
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
- MapScreen
- CarPalette
- MapZ/app/Screens.kt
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
- State
- .zone
- getvalue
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
- SettingsScreen
- PressScaleNode
- Screen
- CarLogicTest
- .createMap
- MapZ/app/MainActivity.kt
- remember
- MapZ/app/MapDrawer.kt
- Test
- .remember
- GeoPoint
- RouteApi
- AltitudeFilter
- CarMapRenderer
- NavExtras.kt
- Composable
- GeoPoint
- Place
- GmNavigationOverlay
- RoadPlaqueView
- Paint
- NavForegroundService
- motonav/app/Cockpit.kt
- MapZ/app/RouteBubbles.kt
- SpeechQueue
- NavigationEngine
- Bitmap
- NavForegroundService
- .select
- motonav/app/MapMath.kt
- cos
- CameraPlacementTest
- .loadStyle
- .pick
- Composable
- MapZ/app/Extras.kt
- MapZ/app/MotoTheme.kt
- SpeedState
- cockpitPanelShape
- Composable
- MapZ/app/MapMath.kt
- MotoCarSession
- MapZ/app/Features.kt
- TripProgress
- Bitmap
- Gpx
- Test
- GeoPoint
- FuelTile.kt
- Screen
- FreeDriveLimitSource
- OffRouteDetectorTest
- .setOnline
- CurveStrip
- CockpitManeuverIcons
- .onLoaded
- Roundabout
- BeaconPlacement
- SpeedFilter
- Place
- FuelSearch
- Test
- MapLayers
- PoiPanel
- min
- MapZ/app/CockpitMarker.kt
- OfflineMapsController
- MapStyleTweaks
- OfflineRegionObserver
- motonav/app/Extras.kt
- SmoothFollower
- Gpx
- .search
- README.md
- ListOfflineRegionsCallback
- .start
- Typeface
- SearchCallback
- CameraLogic.kt
- MapZ/app/GmNav.kt
- SearchPurpose
- SearchPurpose
- CarBanner
- CarMapRecoveryTest.kt
- .build
- TripSummaryCard
- Composable
- Context
- CarTestModeTest.kt
- .build
- MapStyleTweaks
- OfflineRegion
- RouteResult
- RouteGradient
- .updateUnsafe
- AppIcon
- MapScreen
- ChamferDrawable
- CarHud.kt
- .collection
- OfflineRegionStatus

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 120 edges
2. `CarMapRenderer` - 115 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `MapScreen()` - 61 edges
6. `GeoPoint` - 59 edges
7. `MapScreen()` - 59 edges
8. `RouteResult` - 53 edges
9. `NavigationEngine` - 52 edges
10. `AppStorage` - 43 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `motionResize()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Motion.kt
- `MapScreen()` --calls--> `PanelPrefs`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/PanelPrefs.kt
- `CarSearchScreen` --references--> `Job`  [EXTRACTED]
  com/motonav/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavForegroundService` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavForegroundService.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavSession` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavSession.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (544 total, 453 thin omitted)

### Community 0 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (25): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+17 more)

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.06
Nodes (7): carDistance(), durationDistanceText(), plural(), carDistance(), distanceText(), MotoCarAppService, MotoCarSession

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "MapZ/app/MapScreen.kt"
Cohesion: 0.05
Nodes (4): KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions()

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "Instruction"
Cohesion: 0.09
Nodes (15): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), AnnouncementPlanner, Curve, Instruction, NavProgress, OffRouteDecision (+7 more)

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (4): fuelErrorText(), TrafficIncident, AnnouncementPlanner, NavSession

### Community 13 - ".nearRoute"
Cohesion: 0.33
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 16 - "Composable"
Cohesion: 0.26
Nodes (20): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow() (+12 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.15
Nodes (5): RecentTiles(), AppSettings, AppStorage, Place, SavedRoute

### Community 22 - "MapScreen"
Cohesion: 0.09
Nodes (22): CockpitStartButton(), InstructionParts, parseInstruction(), splitInstruction(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), roadClassZoom() (+14 more)

### Community 25 - "CarPalette"
Cohesion: 0.14
Nodes (11): argb(), CarCurveCard, CarDims, CarPalette, carPanel(), carPanelBackground(), CarTripPanel, rgb() (+3 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.09
Nodes (9): await(), Callback, Net, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest (+1 more)

### Community 36 - ".build"
Cohesion: 0.12
Nodes (16): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen (+8 more)

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "Place"
Cohesion: 0.16
Nodes (6): routeKey(), ActiveNav, AppSettings, AppStorage, SavedRoute, Waypoint

### Community 44 - "State"
Cohesion: 0.17
Nodes (5): AltOffer, Prepared, Remapped, State, TripSummary

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "getvalue"
Cohesion: 0.17
Nodes (3): NavFitText(), numberWithUnit(), rememberInBackground()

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
Cohesion: 0.08
Nodes (9): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill, CarLaneRow, EdgeGlowView (+1 more)

### Community 77 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.09
Nodes (19): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+11 more)

### Community 80 - "Test"
Cohesion: 0.09
Nodes (4): Along, FollowerMath, ZoomFilter, CameraLogicTest

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.17
Nodes (18): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+10 more)

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.16
Nodes (7): PlaceCandidate, RoadCandidate, RoadPicker, readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel(), FreeDriveInfoTest

### Community 88 - "SettingsScreen"
Cohesion: 0.22
Nodes (9): ChipButton(), RoundTripDialog(), ProfilePill(), groupOpen(), SettingsGroupHeader(), SettingsScreen(), SettingSwitch(), toggleGroup() (+1 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.10
Nodes (6): CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 92 - ".createMap"
Cohesion: 0.12
Nodes (3): CarMapRecovery, carPixelRatioFor(), FreeDriveInfo

### Community 94 - "MapZ/app/MainActivity.kt"
Cohesion: 0.05
Nodes (8): GeoTarget, PendingGeo, MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 95 - "remember"
Cohesion: 0.16
Nodes (4): enterMotion(), motionResize(), MotionTokens, enterMotion()

### Community 96 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.11
Nodes (10): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), SplashIntro(), normalizeShape(), ShapeNorm, DrawerItem() (+2 more)

### Community 98 - "Test"
Cohesion: 0.13
Nodes (8): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), rampZoomCap(), roadClassZoom(), MapMathTest

### Community 99 - ".remember"
Cohesion: 0.07
Nodes (28): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), AltRouteCard(), BackButton(), CategoryChips(), dateText() (+20 more)

### Community 101 - "RouteApi"
Cohesion: 0.09
Nodes (12): AvoidOptions, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteApi, RouteServerException (+4 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 103 - "CarMapRenderer"
Cohesion: 0.05
Nodes (6): CarMapRenderer, googleStyleZoom(), RouteGradient, FollowFrame, FrameGate, SmoothFollower

### Community 109 - "NavExtras.kt"
Cohesion: 0.16
Nodes (12): RerouteLine(), EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners() (+4 more)

### Community 196 - "Composable"
Cohesion: 0.19
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 197 - "GeoPoint"
Cohesion: 0.12
Nodes (3): SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "Place"
Cohesion: 0.07
Nodes (21): distToSegment(), Lane, LaneAssist, laneHint(), laneHintOrAny(), PinnedPoi, PoiCategory, ATM (+13 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.12
Nodes (28): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+20 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.15
Nodes (9): RoadPlaqueView, RoadPlaque(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL (+1 more)

### Community 202 - "Paint"
Cohesion: 0.22
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 205 - "motonav/app/Cockpit.kt"
Cohesion: 0.21
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.10
Nodes (9): Cache, CurveProfile, Curve, Geo, GeoPoint, Match, NavigationEngine, Sign (+1 more)

### Community 210 - "NavForegroundService"
Cohesion: 0.16
Nodes (3): NavForegroundService, NotifContent, arrivalClock()

### Community 211 - ".select"
Cohesion: 0.14
Nodes (8): CurveSeries, Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "motonav/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "MapZ/app/Extras.kt"
Cohesion: 0.06
Nodes (27): CameraTile, Box, Cache, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch (+19 more)

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.09
Nodes (11): amberScheme(), Cockpit, CockpitMode, CockpitPalette, cockpitTypography(), MotoTheme(), ThemeState, variableFamily() (+3 more)

### Community 222 - "SpeedState"
Cohesion: 0.22
Nodes (7): CarIdlePanel, LimitSignView, SpeedState, FAR_OVER, NONE, OK, OVER

### Community 223 - "cockpitPanelShape"
Cohesion: 0.24
Nodes (7): DirectionsTop(), ChamferShape, cockpitPanelShape(), cockpitRoundShape(), CockpitShape, ManeuverIcon(), MapRoundButton()

### Community 224 - "Composable"
Cohesion: 0.25
Nodes (14): simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen(), RidesScreen() (+6 more)

### Community 225 - "MapZ/app/MapMath.kt"
Cohesion: 0.19
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 226 - "MotoCarSession"
Cohesion: 0.11
Nodes (4): CarNavigationSync, MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 228 - "MapZ/app/Features.kt"
Cohesion: 0.13
Nodes (11): climbOf(), Curviness, curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+3 more)

### Community 234 - "GeoPoint"
Cohesion: 0.15
Nodes (7): rideCurviness(), GeoUri, Geo, GeoPoint, Match, OffRouteDetector, GeoUriTest

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 244 - "CurveStrip"
Cohesion: 0.33
Nodes (4): CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.21
Nodes (5): Group, Info, OfflineArea, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 254 - "Place"
Cohesion: 0.17
Nodes (4): PlaceSearch, placeKey(), Place, CombinedSearch

### Community 256 - "FuelSearch"
Cohesion: 0.37
Nodes (5): FuelSearch, FuelStation, RouteResult, AltOffer, State

### Community 259 - "Test"
Cohesion: 0.13
Nodes (6): EtaTracker, curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest, EtaTrackerTest, NavTuningArrivalTest

### Community 261 - "PoiPanel"
Cohesion: 0.20
Nodes (18): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+10 more)

### Community 264 - "min"
Cohesion: 0.11
Nodes (6): Cache, CurvePoint, CurveProfile, FarRouteCtx, RouteNear, RouteNearTest

### Community 273 - "OfflineMapsController"
Cohesion: 0.19
Nodes (4): OfflineMapsController, OfflineRegionDeleteCallback, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 275 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 279 - "motonav/app/Extras.kt"
Cohesion: 0.12
Nodes (12): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), geometryOnRoute(), samplePointsAlong() (+4 more)

### Community 280 - "SmoothFollower"
Cohesion: 0.23
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 333 - "CameraLogic.kt"
Cohesion: 0.12
Nodes (6): CameraReturn, FollowMode, HEADING, NORTH_UP, OFF, RouteCompare

### Community 341 - "MapZ/app/GmNav.kt"
Cohesion: 0.15
Nodes (4): CockpitStartButton(), CurveLayout, ClassicColors, SpeedGauge()

### Community 446 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 457 - "CarBanner"
Cohesion: 0.33
Nodes (6): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE

### Community 464 - "Composable"
Cohesion: 0.33
Nodes (4): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog()

### Community 465 - "Context"
Cohesion: 0.19
Nodes (6): carFont(), CarStationPrompt, CarAltOfferCard, Ride, RidePoint, RideStore

### Community 484 - "MapStyleTweaks"
Cohesion: 0.23
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 493 - "RouteResult"
Cohesion: 0.18
Nodes (8): TrafficIncident, RouteResult, Item, NdwHazards, Key, RouteCalcCache, Key, RouteCalcCache

### Community 512 - "MapScreen"
Cohesion: 0.18
Nodes (5): PhoneZoom, MapScreen(), NetworkCallback, variantLineColor(), PanelEnter()

## Knowledge Gaps
- **115 isolated node(s):** `CAMERA`, `WARNING`, `DOT`, `MAP`, `SEARCH` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 780 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **453 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `Test`, `MapZ/app/NavForegroundService.kt`, `NavSessionInstrumentedTest`, `VoiceGuide`, `CarPalette`, `State`, `.update`, `.start`, `.build`, `Context`, `NavForegroundService`, `OfflineMapsController`, `.pick`, `MapZ/app/MotoTheme.kt`, `MotoCarSession`, `GeoPoint`, `RouteApi`, `AltitudeFilter`, `GeoPoint`, `.onFix`, `.setOnline`, `SpeedFilter`?**
  _High betweenness centrality (0.111) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CAMERA`, `WARNING`, `DOT` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `motonav/app/Features.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07729468599033816 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `MapZ/app/MapScreen.kt`, `PoiPanel`, `Instruction`, `min`, `SmoothFollower`, `userErrorText`, `PanelField`, `SunTimesTest`, `.collection`, `CameraLogic.kt`, `TripSummaryCard`, `Test`, `Composable`, `GmNavigationOverlay`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `.createMap`, `.build`, `MapZ/app/Extras.kt`, `MapZ/app/MainActivity.kt`, `remember`, `Test`, `GeoPoint`, `FuelTile.kt`, `NavExtras.kt`, `FreeDriveLimitSource`, `BeaconPlacement`, `.updateUnsafe`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06259426847662142 - nodes in this community are weakly interconnected._