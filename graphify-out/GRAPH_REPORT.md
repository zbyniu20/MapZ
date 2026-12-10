# Graph Report - MapZ  (2026-12-10)

## Corpus Check
- 176 files · ~229,419 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3631 nodes · 9735 edges · 529 communities (90 shown, 439 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 701 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `2ee550c8`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/Cockpit.kt
- MapZ/app/MotoCarApp.kt
- CameraGeometryTest
- Compose Map Screen
- MapZ/app/Extras.kt
- Review Focus
- MapZ/app/MapDrawer.kt
- NavSession
- MapZ/app/MapLayers.kt
- NavSessionInstrumentedTest
- NavigationEngine
- MotoCarSession
- .nearRoute
- .build
- MapZ/app/CockpitDialogs.kt
- CarNavSync.kt
- CarLogic.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- MapZ/app/CockpitFx.kt
- AltitudeFilter
- SavedRoute
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- MapScreen
- .build
- Instruction
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- SearchScreen
- PoiCategory
- motonav/app/GmNav.kt
- EtaTracker
- LaneHintTest
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- PressScaleNode
- .render
- GmNavigationOverlay
- Place
- CameraLogicTest
- FreeDriveInfo.kt
- .remember
- RouteGradient
- Screen
- CarLogicTest
- carPanelBackground
- userErrorText
- motonav/app/Features.kt
- Test
- .remember
- PoiPanel
- RouteApi
- .pick
- CarMapRenderer
- RouteResult
- PoiPanel
- GeoPoint
- NavForegroundService
- GmNavigationOverlay
- MapZ/app/Features.kt
- MapZ/app/MainActivity.kt
- CurveProfile
- MapLayers
- SpeechQueue
- NavigationEngine
- MapZ/app/MotoTheme.kt
- MapZ/app/NavForegroundService.kt
- .select
- PoiSearch
- CameraPlacementTest
- .updateBeacon
- .import
- Composable
- .updateUnsafe
- SpeedCamera
- .reroute
- PhoneZoom
- .update
- Lane
- MotoCarSession
- motonav/app/Cockpit.kt
- MapZ/app/NavText.kt
- MapZ/app/MapMath.kt
- .collection
- Gpx
- Test
- GeoPoint
- AppIcon
- Screen
- CarHazardPill
- OffRouteDetectorTest
- NavForegroundService
- Theme.kt
- .setOnline
- MapZ/app/SmoothFollower.kt
- CockpitManeuverIcons
- CockpitManeuverIcons
- Context
- Canvas
- .finishedNearDestination
- NavExtras
- SearchPurpose
- .item
- .remember
- DrawerItem
- ContrastTest
- CarPalette
- drawLaneArrow
- Waypoint
- path
- MapStyleTweaks
- motonav/app/MapMath.kt
- OfflineMapsController
- Bitmap
- RouteResult
- .build
- Gpx
- cockpitRoundShape
- .search
- routeOverlapShare
- README.md
- .parse
- FollowMode
- Typeface
- SearchCallback
- MapStyleTweaks
- motonav/app/ManeuverIcons.kt
- .onCreate
- FailureKind
- Key
- SearchPurpose
- motonav/app/MapDialogs.kt
- .handleLocation
- .search
- .remember
- NavigationOverlay
- ServerErrorKind
- DirectionsSheet
- SettingsScreen
- GeoPoint

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 133 edges
2. `CarMapRenderer` - 104 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `MapScreen()` - 64 edges
6. `GeoPoint` - 61 edges
7. `MapScreen()` - 59 edges
8. `RouteResult` - 53 edges
9. `NavigationEngine` - 51 edges
10. `AppStorage` - 43 edges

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

## Communities (529 total, 439 thin omitted)

### Community 0 - "MapZ/app/Cockpit.kt"
Cohesion: 0.13
Nodes (11): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare, simplifyShape(), OffRouteDecision, NONE (+3 more)

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (7): carDistance(), CarIcons, durationDistanceText(), MotoCarAppService, carDistance(), distanceText(), MotoCarAppService

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "Compose Map Screen"
Cohesion: 0.05
Nodes (4): KeepScreenOn(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions()

### Community 4 - "MapZ/app/Extras.kt"
Cohesion: 0.11
Nodes (17): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText(), FuelSearch (+9 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.13
Nodes (5): ManeuverIcon(), SplashIntro(), DrawerItem(), MapDrawerContent(), MapZMark()

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (3): AnnouncementPlanner, AltOffer, NavSession

### Community 13 - ".nearRoute"
Cohesion: 0.27
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 16 - "MapZ/app/CockpitDialogs.kt"
Cohesion: 0.10
Nodes (5): CockpitManeuverIcon(), enterMotion(), MotionTokens, rememberInBackground(), enterMotion()

### Community 18 - "CarLogic.kt"
Cohesion: 0.16
Nodes (9): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarNight, CarStatusPicker (+1 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.13
Nodes (7): RecentTiles(), PlaceSearch, AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.09
Nodes (18): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+10 more)

### Community 25 - "AltitudeFilter"
Cohesion: 0.22
Nodes (3): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "MapScreen"
Cohesion: 0.12
Nodes (20): CockpitStartButton(), MapScreen(), roadClassZoom(), variantLineColor(), durationDistanceText(), BottomPanel(), BrowseTop(), DirectionsSheet() (+12 more)

### Community 36 - ".build"
Cohesion: 0.12
Nodes (16): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+8 more)

### Community 38 - "Instruction"
Cohesion: 0.14
Nodes (6): AnnouncementPlanner, Curve, NavProgress, Sign, SpeedInterval, RouteApiLogicTest

### Community 39 - "PanelField"
Cohesion: 0.14
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "SearchScreen"
Cohesion: 0.26
Nodes (20): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique(), PlaceRow() (+12 more)

### Community 44 - "PoiCategory"
Cohesion: 0.12
Nodes (12): PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING, MOTO_PARKING (+4 more)

### Community 45 - "motonav/app/GmNav.kt"
Cohesion: 0.15
Nodes (10): CurveLayout, CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm, SpeedGauge(), ClassicColors, normalizeShape() (+2 more)

### Community 48 - "LaneHintTest"
Cohesion: 0.25
Nodes (4): Lane, laneHint(), laneHintOrAny(), LaneHintTest

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHud.kt"
Cohesion: 0.13
Nodes (11): argb(), CarCurveCard, CarDims, carFont(), CarIdlePanel, CarStationPrompt, CarTopCard, ShapeView (+3 more)

### Community 80 - ".render"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.19
Nodes (14): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, LandscapeCockpit(), rememberStopConfirm() (+6 more)

### Community 83 - "Place"
Cohesion: 0.26
Nodes (3): placeKey(), AppStorage, Place

### Community 84 - "CameraLogicTest"
Cohesion: 0.07
Nodes (6): Along, CameraReturn, FollowerMath, Roundabout, ZoomFilter, CameraLogicTest

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.11
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 88 - ".remember"
Cohesion: 0.11
Nodes (21): CategoryChips(), MapScreen(), laneJunctionZoom(), motionEnter(), motionExit(), motionResize(), BottomPanel(), BrowseTop() (+13 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.12
Nodes (4): CarManeuverMap, FrameMotionGate, TripUpdateGate, CarLogicTest

### Community 92 - "carPanelBackground"
Cohesion: 0.18
Nodes (3): carPanelBackground(), ChamferDrawable, CarAltOfferCard

### Community 94 - "userErrorText"
Cohesion: 0.09
Nodes (9): await(), Callback, Net, TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest (+1 more)

### Community 95 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 98 - "Test"
Cohesion: 0.13
Nodes (9): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom(), CarTestModeTest (+1 more)

### Community 99 - ".remember"
Cohesion: 0.17
Nodes (15): AltRouteCard(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton(), FeatureTopBar(), LaneRow() (+7 more)

### Community 100 - "PoiPanel"
Cohesion: 0.29
Nodes (15): CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider() (+7 more)

### Community 109 - "RouteResult"
Cohesion: 0.16
Nodes (8): curveSummaryShort(), FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), TrafficService, WeatherPoint, WeatherService

### Community 196 - "PoiPanel"
Cohesion: 0.13
Nodes (21): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+13 more)

### Community 197 - "GeoPoint"
Cohesion: 0.12
Nodes (5): GeoPoint, SpeedInterval, AvoidOptions, RouteApi, RouteBubbles

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (33): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+25 more)

### Community 201 - "MapZ/app/Features.kt"
Cohesion: 0.18
Nodes (10): climbOf(), Curviness, curvinessOf(), overpass(), overpassFast(), overpassHostLabel(), overpassOne(), overpassShortError() (+2 more)

### Community 202 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 205 - "CurveProfile"
Cohesion: 0.43
Nodes (3): Cache, CurvePoint, CurveProfile

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.13
Nodes (6): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine

### Community 209 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.11
Nodes (11): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography() (+3 more)

### Community 211 - ".select"
Cohesion: 0.14
Nodes (8): CurveSeries, Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 217 - ".updateBeacon"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 219 - "Composable"
Cohesion: 0.30
Nodes (16): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RoundIcon(), SavedPlacesScreen() (+8 more)

### Community 221 - "SpeedCamera"
Cohesion: 0.24
Nodes (6): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera

### Community 222 - ".reroute"
Cohesion: 0.12
Nodes (4): Prepared, Remapped, State, TripSummary

### Community 227 - "motonav/app/Cockpit.kt"
Cohesion: 0.18
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 228 - "MapZ/app/NavText.kt"
Cohesion: 0.17
Nodes (3): NavFitText(), Cockpit, ThemeState

### Community 229 - "MapZ/app/MapMath.kt"
Cohesion: 0.17
Nodes (4): BeaconPlacement, MapHelpers, routeWidth(), ZoomHysteresis

### Community 234 - "GeoPoint"
Cohesion: 0.17
Nodes (5): GeoTarget, GeoUri, PendingGeo, GeoPoint, GeoUriTest

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 244 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.06
Nodes (10): FollowFrame, FrameGate, navTilt(), SmoothFollower, SpeedFilter, SpeedFilterTest, RouteGradient, FollowFrame (+2 more)

### Community 245 - "CockpitManeuverIcons"
Cohesion: 0.31
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 250 - "NavExtras"
Cohesion: 0.36
Nodes (4): NavExtras, NavStatusBanners(), SkipStopChip(), StatusPill()

### Community 251 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 254 - ".remember"
Cohesion: 0.25
Nodes (4): Box, Cache, CameraSearch, Result

### Community 256 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 260 - "CarPalette"
Cohesion: 0.27
Nodes (5): CarPalette, carPanel(), CarTripPanel, rgb(), SpeedGaugeView

### Community 261 - "drawLaneArrow"
Cohesion: 0.52
Nodes (4): drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 264 - "Waypoint"
Cohesion: 0.21
Nodes (4): DirectionsTop(), ActiveNav, AppSettings, Waypoint

### Community 266 - "MapStyleTweaks"
Cohesion: 0.29
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 269 - "motonav/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 273 - "OfflineMapsController"
Cohesion: 0.05
Nodes (17): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+9 more)

### Community 280 - "RouteResult"
Cohesion: 0.24
Nodes (7): TrafficIncident, ElevationService, RouteResult, Item, NdwHazards, Key, RouteCalcCache

### Community 288 - "cockpitRoundShape"
Cohesion: 0.53
Nodes (6): GmRoundButton(), RecordButton(), cockpitRoundShape(), NorthToggleButton(), HintBox(), MapRoundButton()

### Community 298 - "routeOverlapShare"
Cohesion: 0.17
Nodes (3): Geo, Match, routeOverlapShare()

### Community 303 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 331 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 457 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 473 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 493 - ".remember"
Cohesion: 0.16
Nodes (16): CockpitCardRow(), CockpitManeuverIcon(), simplifyShape(), BackButton(), CategoryChips(), dateText(), ElevationChart(), FeatureTopBar() (+8 more)

### Community 504 - "ServerErrorKind"
Cohesion: 0.40
Nodes (5): RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

### Community 506 - "DirectionsSheet"
Cohesion: 0.19
Nodes (6): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), arrivalClock(), ManeuverListDialog()

### Community 513 - "SettingsScreen"
Cohesion: 0.32
Nodes (6): groupOpen(), SettingsGroupHeader(), SettingsScreen(), SettingSwitch(), toggleGroup(), VoiceRow()

## Knowledge Gaps
- **101 isolated node(s):** `OFF`, `NORTH_UP`, `HEADING`, `NONE`, `REROUTE` (+96 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 755 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **439 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `MapZ/app/Cockpit.kt`, `NavSessionInstrumentedTest`, `CarNavSync.kt`, `OfflineMapsController`, `VoiceGuide`, `AltitudeFilter`, `CarMapRenderer`, `EtaTracker`, `NavForegroundService`, `CarHud.kt`, `.updateUnsafe`, `.onFix`, `MapZ/app/MotoTheme.kt`, `MapZ/app/NavForegroundService.kt`, `.remember`, `carPanelBackground`, `.reroute`, `.update`, `.handleLocation`, `.pick`, `CarHazardPill`, `.setOnline`, `MapZ/app/SmoothFollower.kt`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OFF`, `NORTH_UP`, `HEADING` to the rest of the system?**
  _101 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/Cockpit.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.12987012987012986 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `.remember` to `SettingsScreen`, `Compose Map Screen`, `path`, `GeoPoint`, `.build`, `cockpitRoundShape`, `PanelField`, `FollowMode`, `PoiPanel`, `MapZ/app/MainActivity.kt`, `CameraLogicTest`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `.updateBeacon`, `CarLogicTest`, `.updateUnsafe`, `SpeedCamera`, `.reroute`, `PhoneZoom`, `userErrorText`, `Test`, `MapZ/app/MapMath.kt`, `.collection`, `GeoPoint`, `.remember`, `NavigationOverlay`, `MapZ/app/SmoothFollower.kt`, `NavExtras`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.06976744186046512 - nodes in this community are weakly interconnected._