# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 195 files · ~241,357 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3861 nodes · 10215 edges · 569 communities (98 shown, 471 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 728 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `cebf30ee`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/MotoCarApp.kt
- MotoCarSession
- CameraGeometryTest
- Color
- Review Focus
- NavSession
- MapZ/app/NavForegroundService.kt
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
- CarNavSync.kt
- .build
- GeoPoint
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- MapZ/app/Features.kt
- GeoPoint
- .zone
- CameraLogicTest
- MapZ/app/Cockpit.kt
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHazardPill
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
- MapZ/app/Screens.kt
- motonav/app/MapMath.kt
- MapZ/app/Net.kt
- motonav/app/Extras.kt
- Test
- Composable
- GeoPoint
- RouteApi
- AltitudeFilter
- CarMapRenderer
- NavExtras.kt
- Place
- GeoPoint
- LaneHintTest
- GmNavigationOverlay
- RoadPlaqueView
- PoiSearch
- CockpitManeuverIcons
- NavForegroundService
- SpeechQueue
- NavigationEngine
- Instruction
- PoiCategory
- .select
- MapZ/app/MapMath.kt
- motonav/app/NavigationEngine.kt
- CameraPlacementTest
- MapZ/app/SmoothFollower.kt
- MapZ/app/NavigationEngine.kt
- Composable
- Box
- MapZ/app/MotoTheme.kt
- MapZ/app/MainActivity.kt
- .build
- motonav/app/Cockpit.kt
- PoiPanel
- Intent
- remember
- TripProgress
- MapZ/app/RouteApi.kt
- Gpx
- Test
- .parse
- SavedStateCodec.kt
- Screen
- min
- OffRouteDetectorTest
- .pick
- .update
- .onCreate
- MapScreen
- .onCreate
- CockpitManeuverIcons
- .onLoaded
- Roundabout
- .import
- SpeedFilter
- FastestRulesTest
- SmoothFollower
- Bitmap
- Test
- MapStyleTweaks
- Ride
- RouteGradient
- .duplicatesOf
- motonav/app/MotoTheme.kt
- .finishedNearDestination
- DrawerItem
- routeOverlapShare
- FitTextView
- RouteBubbles
- Key
- .item
- motonav/app/Features.kt
- OfflineRegionObserver
- FollowMode
- CurveSeries
- Gpx
- .remapStops
- SpeedState
- .search
- SettingsScreen
- AppIcon
- ChamferDrawable
- README.md
- LaneView
- drawLaneArrow
- MapZ/app/Cockpit.kt
- FailureKind
- Typeface
- .lanesFor
- .setOnline
- NavForegroundService
- .search
- Typeface
- motonav/app/OfflineMaps.kt
- .start
- SearchPurpose
- SearchPurpose
- GpxTest
- CarMapRecoveryTest.kt
- CarHostAlerts
- MapZ/app/CockpitFx.kt
- CarTestModeTest.kt
- .build
- CurveStrip
- TripSummaryCard
- MapStyleTweaks
- MapZ/app/CarMapRenderer.kt
- .bitmap
- OfflineMapsScreen
- RouteResult
- ServerErrorKind
- CockpitMarker
- OfflineRegion
- .collection
- SearchCallback
- OfflineRegionDeleteCallback

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 135 edges
2. `CarMapRenderer` - 117 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `MapScreen()` - 59 edges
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

## Communities (569 total, 471 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (7): carDistance(), CarIcons, durationDistanceText(), MotoCarAppService, plural(), carDistance(), distanceText()

### Community 1 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "Color"
Cohesion: 0.15
Nodes (3): AltitudeChip(), SpeedGauge(), enterMotion()

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.07
Nodes (5): AnnouncementPlanner, AltOffer, NavSession, State, AppSettings

### Community 13 - ".nearRoute"
Cohesion: 0.28
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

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
Cohesion: 0.10
Nodes (15): argb(), CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), CarStationPrompt (+7 more)

### Community 26 - "userErrorText"
Cohesion: 0.22
Nodes (4): looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 28 - "CarMapRenderer"
Cohesion: 0.07
Nodes (3): CarMapRenderer, NightSignals, FreeDriveInfo

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 36 - ".build"
Cohesion: 0.13
Nodes (15): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+7 more)

### Community 38 - "GeoPoint"
Cohesion: 0.19
Nodes (6): BeaconPlacement, rideCurviness(), Geo, GeoPoint, Match, OffRouteDetector

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "MapZ/app/Features.kt"
Cohesion: 0.16
Nodes (12): climbOf(), Curviness, curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+4 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "CameraLogicTest"
Cohesion: 0.10
Nodes (4): Along, FollowerMath, ZoomFilter, CameraLogicTest

### Community 48 - "MapZ/app/Cockpit.kt"
Cohesion: 0.29
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHazardPill"
Cohesion: 0.23
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 77 - "MapZ/app/CockpitDialogs.kt"
Cohesion: 0.14
Nodes (9): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog(), SplashIntro(), ClassicColors, DrawerItem(), MapDrawerContent() (+1 more)

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.19
Nodes (15): CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit(), rememberStopConfirm() (+7 more)

### Community 83 - "OfflineMapsController"
Cohesion: 0.20
Nodes (3): Group, Job, OfflineMapsController

### Community 85 - "NavSafetyTest"
Cohesion: 0.07
Nodes (17): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+9 more)

### Community 88 - "Composable"
Cohesion: 0.11
Nodes (25): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), Box, LibraryScreen(), BottomPanel() (+17 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.07
Nodes (14): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight (+6 more)

### Community 94 - "motonav/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 95 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 96 - "motonav/app/Extras.kt"
Cohesion: 0.10
Nodes (14): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText(), geometryOnRoute() (+6 more)

### Community 98 - "Test"
Cohesion: 0.12
Nodes (7): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.14
Nodes (17): AltRouteCard(), BackButton(), CategoryChips(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton(), FeatureTopBar() (+9 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.16
Nodes (11): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+3 more)

### Community 196 - "Place"
Cohesion: 0.22
Nodes (3): PlaceSearch, placeKey(), Place

### Community 197 - "GeoPoint"
Cohesion: 0.11
Nodes (5): GeoPoint, SpeedInterval, AvoidOptions, RouteApi, RouteBubbles

### Community 198 - "LaneHintTest"
Cohesion: 0.25
Nodes (3): laneHint(), laneHintOrAny(), LaneHintTest

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (31): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+23 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.16
Nodes (9): RoadPlaqueView, RoadPlaque(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL (+1 more)

### Community 205 - "CockpitManeuverIcons"
Cohesion: 0.23
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.12
Nodes (9): Cache, CurveProfile, FuelSearch, FuelStation, Curve, Geo, Match, NavigationEngine (+1 more)

### Community 209 - "Instruction"
Cohesion: 0.19
Nodes (6): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), AnnouncementPlanner, Instruction, BeaconTextTest

### Community 210 - "PoiCategory"
Cohesion: 0.13
Nodes (12): PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING, MOTO_PARKING (+4 more)

### Community 211 - ".select"
Cohesion: 0.20
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "MapZ/app/MapMath.kt"
Cohesion: 0.16
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.16
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 217 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.15
Nodes (4): FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 218 - "MapZ/app/NavigationEngine.kt"
Cohesion: 0.12
Nodes (7): CameraReturn, OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN, Sign, Sign

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "Box"
Cohesion: 0.06
Nodes (32): CameraTile, CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+24 more)

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.14
Nodes (12): RecordButton(), amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), cockpitRoundShape() (+4 more)

### Community 222 - "MapZ/app/MainActivity.kt"
Cohesion: 0.08
Nodes (3): MainActivity, FileSourceCallback, MainActivity

### Community 224 - "motonav/app/Cockpit.kt"
Cohesion: 0.09
Nodes (34): simplifyShape(), BackButton(), CategoryChips(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RecentTiles() (+26 more)

### Community 225 - "PoiPanel"
Cohesion: 0.21
Nodes (17): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+9 more)

### Community 234 - ".parse"
Cohesion: 0.15
Nodes (4): GeoTarget, GeoUri, PendingGeo, GeoUriTest

### Community 235 - "SavedStateCodec.kt"
Cohesion: 0.23
Nodes (5): decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), SavedStateCodecTest

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "min"
Cohesion: 0.31
Nodes (3): Cache, CurvePoint, CurveProfile

### Community 244 - "MapScreen"
Cohesion: 0.10
Nodes (14): PhoneZoom, MapScreen(), NetworkCallback, KeepScreenOn(), rampZoomCap(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions() (+6 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.23
Nodes (4): Info, OfflineArea, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 254 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 259 - "Test"
Cohesion: 0.18
Nodes (4): EtaTracker, curveSummaryText(), CurveSummaryTextTest, EtaTrackerTest

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 261 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 266 - "motonav/app/MotoTheme.kt"
Cohesion: 0.10
Nodes (5): cockpitTypography(), Cockpit, MotoTheme(), ThemeState, MotoNavTheme()

### Community 269 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 272 - "routeOverlapShare"
Cohesion: 0.21
Nodes (3): Curve, NavProgress, routeOverlapShare()

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.07
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 282 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 291 - "SpeedState"
Cohesion: 0.25
Nodes (6): SpeedSign(), SpeedState, FAR_OVER, NONE, OK, OVER

### Community 295 - "SettingsScreen"
Cohesion: 0.32
Nodes (6): groupOpen(), SettingsGroupHeader(), SettingsScreen(), SettingSwitch(), toggleGroup(), VoiceRow()

### Community 299 - "ChamferDrawable"
Cohesion: 0.24
Nodes (3): carPanelBackground(), ChamferDrawable, CarAltOfferCard

### Community 303 - "drawLaneArrow"
Cohesion: 0.52
Nodes (4): drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 307 - "MapZ/app/Cockpit.kt"
Cohesion: 0.24
Nodes (4): curvyColor(), curvySegments(), rideCurveCount(), RideShare

### Community 316 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 324 - ".lanesFor"
Cohesion: 0.48
Nodes (3): distToSegment(), Lane, LaneAssist

### Community 337 - "NavForegroundService"
Cohesion: 0.17
Nodes (3): NavForegroundService, NotifContent, arrivalClock()

### Community 439 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.18
Nodes (4): OfflineMapsController, OfflineRegionDeleteCallback, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 442 - ".start"
Cohesion: 0.13
Nodes (5): TrafficIncident, AltOffer, State, TripSummary, Utterance

### Community 446 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 464 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.07
Nodes (26): CockpitStartButton(), AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge() (+18 more)

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 485 - "MapZ/app/CarMapRenderer.kt"
Cohesion: 0.10
Nodes (3): CarLaneRow, EdgeGlowView, carPixelRatioFor()

### Community 489 - "OfflineMapsScreen"
Cohesion: 0.50
Nodes (3): offlineDeleteMessage(), OfflineMapsScreen(), OfflineOption()

### Community 493 - "RouteResult"
Cohesion: 0.13
Nodes (8): RouteResult, SpeedInterval, Item, NdwHazards, Key, RouteCalcCache, FarRouteCtx, RouteApiLogicTest

### Community 506 - "ServerErrorKind"
Cohesion: 0.50
Nodes (4): ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

### Community 509 - "OfflineRegion"
Cohesion: 0.21
Nodes (3): OfflineArea, ListOfflineRegionsCallback, OfflineRegionStatusCallback

## Knowledge Gaps
- **115 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 796 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **471 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `Test`, `.updateUnsafe`, `NavSessionInstrumentedTest`, `AppStorage`, `VoiceGuide`, `CarMapRenderer`, `GeoPoint`, `ChamferDrawable`, `GeoPoint`, `.start`, `CarHazardPill`, `.setOnline`, `CarHostAlerts`, `NavForegroundService`, `OfflineMapsController`, `NavSafetyTest`, `CarLogicTest`, `.build`, `MapZ/app/MotoTheme.kt`, `MapZ/app/CarMapRenderer.kt`, `AltitudeFilter`, `MapZ/app/NavSession.kt`, `.pick`, `.update`, `SpeedFilter`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07439024390243902 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `.collection`, `MapZ/app/MapScreen.kt`, `.duplicatesOf`, `Composable`, `FollowMode`, `userErrorText`, `CarMapRenderer`, `GeoPoint`, `PanelField`, `SunTimesTest`, `CameraLogicTest`, `NavSession`, `MapZ/app/CockpitDialogs.kt`, `Instruction`, `NavSafetyTest`, `CameraPlacementTest`, `Composable`, `MapZ/app/SmoothFollower.kt`, `.build`, `Box`, `MapZ/app/MainActivity.kt`, `Test`, `TripSummaryCard`, `GeoPoint`, `.bitmap`, `.parse`, `NavExtras.kt`, `RouteResult`?**
  _High betweenness centrality (0.064) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05413469735720375 - nodes in this community are weakly interconnected._