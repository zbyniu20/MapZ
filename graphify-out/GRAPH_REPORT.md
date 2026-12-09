# Graph Report - MapZ  (2026-12-09)

## Corpus Check
- 175 files · ~229,180 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3602 nodes · 9953 edges · 438 communities (82 shown, 356 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 862 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `cf95b490`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/NavigationEngine.kt
- MapZ/app/MotoCarApp.kt
- CameraGeometryTest
- motonav/app/Extras.kt
- Review Focus
- FollowerMath
- NavSession
- MapZ/app/MapLayers.kt
- NavSessionInstrumentedTest
- NavigationEngine
- MotoCarSession
- .build
- MapZ/app/MapDrawer.kt
- CarNavSync.kt
- SmoothFollower
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- PressScaleNode
- MapZ/app/CockpitFx.kt
- AppStorage
- CarMapRenderer
- AnnouncementPlanner
- GmNav (default nav skin)
- MapScreen
- .build
- Instruction
- SearchScreen
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SunTimesTest
- OfflineMapsController
- PoiCategory
- motonav/app/GmNav.kt
- CarHazardPill
- LaneHintTest
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHud.kt
- .updateOverlay
- .render
- GmNavigationOverlay
- GeoTarget
- Roundabout
- FreeDriveInfo.kt
- Composable
- AltitudeFilter
- Screen
- CarLogicTest
- MapZ/app/Net.kt
- MapZ/app/RouteBubbles.kt
- motonav/app/Features.kt
- Test
- .remember
- MapZ/app/OfflineMaps.kt
- RouteApi
- CarMapRenderer
- RouteResult
- PoiPanel
- GeoPoint
- GmNavigationOverlay
- MapZ/app/Features.kt
- NavExtras
- MainActivity
- MainActivity
- RouteResult
- CameraLogicTest
- .finishedNearDestination
- MapZ/app/MotoTheme.kt
- CameraLogic.kt
- .select
- Key
- Gpx
- CameraPlacementTest
- Bitmap
- MapLayers
- Composable
- SpeedCamera
- .handleLocation
- AppIcon
- .update
- .import
- MotoCarSession
- Theme.kt
- remember
- ZoomFilter
- CarBannerKind
- .collection
- Gpx
- Test
- GeoPoint
- MapZ/app/Cockpit.kt
- Screen
- OffRouteDetectorTest
- SpeedFilter
- CarTestModeTest.kt
- .setOnline
- RouteGradient
- CockpitManeuverIcons
- CockpitManeuverIcons
- CarHudExtras.kt
- MapZ/app/Extras.kt
- .item
- .remember
- DrawerItem
- ListOfflineRegionsCallback
- .init
- MapZ/app/CockpitMarker.kt
- MapStyleTweaks
- MapZ/app/MapMath.kt
- MapStyleTweaks
- motonav/app/OfflineMaps.kt
- SmoothFollower
- MapScreen
- .abortJob
- .onLoaded
- .search
- OfflineRegionDeleteCallback
- GeoPoint
- README.md
- GeoPoint
- FollowMode
- Typeface
- SearchCallback
- MapZ/app/NavForegroundService.kt
- Composable
- motonav/app/MapMath.kt
- State
- AnnouncementPlanner
- MapZ/app/CockpitDialogs.kt
- Test

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 137 edges
2. `CarMapRenderer` - 105 edges
3. `GeoPoint` - 79 edges
4. `Box` - 70 edges
5. `NavSession` - 67 edges
6. `NavigationEngine` - 61 edges
7. `MapScreen()` - 60 edges
8. `MapScreen()` - 60 edges
9. `RouteResult` - 55 edges
10. `AppStorage` - 42 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `routeWidth()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → com/motonav/app/MapMath.kt
- `RoadHazardsTest` --calls--> `RouteResult`  [INFERRED]
  app/src/test/java/com/MapZ/app/RoadHazardsTest.kt → com/motonav/app/NavigationEngine.kt
- `RouteApiLogicTest` --calls--> `RouteResult`  [INFERRED]
  app/src/test/java/com/MapZ/app/RouteApiLogicTest.kt → com/motonav/app/NavigationEngine.kt
- `RouteApiLogicTest` --calls--> `SpeedInterval`  [INFERRED]
  app/src/test/java/com/MapZ/app/RouteApiLogicTest.kt → com/motonav/app/NavigationEngine.kt
- `RouteApiLogicTest` --calls--> `Instruction`  [INFERRED]
  app/src/test/java/com/MapZ/app/RouteApiLogicTest.kt → com/motonav/app/NavigationEngine.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (438 total, 356 thin omitted)

### Community 0 - "MapZ/app/NavigationEngine.kt"
Cohesion: 0.13
Nodes (6): OffRouteDecision, NONE, REROUTE, REROUTE_CERTAIN, Sign, Sign

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (6): carDistance(), CarIcons, carDistance(), distanceText(), MotoCarAppService, MotoCarSession

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "motonav/app/Extras.kt"
Cohesion: 0.09
Nodes (15): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText(), FuelSearch (+7 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.08
Nodes (5): TrafficIncident, NavSession, AltOffer, State, Waypoint

### Community 10 - "NavigationEngine"
Cohesion: 0.07
Nodes (8): RouteGradient, NavigationEngineTest, CurveProfile, Cache, Curve, Geo, NavigationEngine, Match

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 16 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.15
Nodes (4): DrawerItem(), MapDrawerContent(), MapZMark(), SplashIntro()

### Community 18 - "SmoothFollower"
Cohesion: 0.27
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 19 - "VoiceGuide"
Cohesion: 0.05
Nodes (11): SpeechQueue, Item, Offer, DROPPED, INTERRUPT, QUEUED, VoiceGuide, UtteranceProgressListener (+3 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.13
Nodes (6): RecentTiles(), PlaceSearch, AppSettings, AppStorage, Place, SavedRoute

### Community 22 - "PressScaleNode"
Cohesion: 0.09
Nodes (12): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+4 more)

### Community 25 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.08
Nodes (13): enterMotion(), MotionTokens, AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine() (+5 more)

### Community 26 - "AppStorage"
Cohesion: 0.07
Nodes (13): RecentTiles(), PlaceSearch, RoutePoi, RoutePoiSearch, ActiveNav, AppSettings, AppStorage, Place (+5 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "MapScreen"
Cohesion: 0.09
Nodes (24): rememberInBackground(), CockpitStartButton(), CategoryChips(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), roadClassZoom(), variantLineColor() (+16 more)

### Community 36 - ".build"
Cohesion: 0.13
Nodes (16): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+8 more)

### Community 38 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 39 - "SearchScreen"
Cohesion: 0.07
Nodes (41): OfflineMapsScreen(), OfflineOption(), PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo (+33 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "OfflineMapsController"
Cohesion: 0.20
Nodes (3): Group, Job, OfflineMapsController

### Community 44 - "PoiCategory"
Cohesion: 0.11
Nodes (15): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+7 more)

### Community 45 - "motonav/app/GmNav.kt"
Cohesion: 0.15
Nodes (8): CurveLayout, SpeedGauge(), Stat(), TripSummaryCard(), ClassicColors, normalizeShape(), ShapeNorm, SpeedGauge()

### Community 47 - "CarHazardPill"
Cohesion: 0.13
Nodes (5): CarHazardPill, BadgeKind, CAMERA, DOT, WARNING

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
Cohesion: 0.08
Nodes (17): CarCurveCard, ShapeView, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground() (+9 more)

### Community 77 - ".updateOverlay"
Cohesion: 0.13
Nodes (4): carPixelRatioFor(), FreeDriveInfo, FreeDriveLimitSource, trailGpx()

### Community 80 - ".render"
Cohesion: 0.21
Nodes (6): rideCurveCount(), RideShare, Ride, RidePoint, RideStore, simplifyShape()

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.19
Nodes (16): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+8 more)

### Community 83 - "GeoTarget"
Cohesion: 0.22
Nodes (3): GeoTarget, GeoUri, PendingGeo

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.15
Nodes (7): PlaceCandidate, RoadCandidate, RoadPicker, readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel(), FreeDriveInfoTest

### Community 88 - "Composable"
Cohesion: 0.16
Nodes (15): CategoryChips(), motionEnter(), motionExit(), BottomPanel(), BrowseTop(), CockpitOutlineButton(), DrawRouteBar(), HintBox() (+7 more)

### Community 89 - "AltitudeFilter"
Cohesion: 0.23
Nodes (3): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.11
Nodes (7): CarManeuverMap, CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 92 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 95 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 98 - "Test"
Cohesion: 0.10
Nodes (10): EtaTracker, InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), roadClassZoom() (+2 more)

### Community 99 - ".remember"
Cohesion: 0.12
Nodes (25): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), DirectionsSheet(), DirectionsTop(), Box, AltRouteCard(), BackButton() (+17 more)

### Community 101 - "RouteApi"
Cohesion: 0.06
Nodes (17): AvoidOptions, RouteApi, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteServerException (+9 more)

### Community 196 - "PoiPanel"
Cohesion: 0.12
Nodes (30): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+22 more)

### Community 197 - "GeoPoint"
Cohesion: 0.15
Nodes (3): RouteResult, AvoidOptions, RouteApi

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.09
Nodes (32): CockpitManeuverIcon(), NavFitText(), numberWithUnit(), ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries (+24 more)

### Community 201 - "MapZ/app/Features.kt"
Cohesion: 0.15
Nodes (12): climbOf(), Curviness, curvinessOf(), distToSegment(), LaneAssist, overpass(), overpassFast(), overpassHostLabel() (+4 more)

### Community 202 - "NavExtras"
Cohesion: 0.22
Nodes (6): NavExtras, NavStatusBanners(), NorthToggleButton(), SkipStopChip(), StatusPill(), NavigationOverlay()

### Community 204 - "MainActivity"
Cohesion: 0.14
Nodes (3): MainActivity, FileSourceCallback, MotoTheme()

### Community 206 - "RouteResult"
Cohesion: 0.27
Nodes (7): curvySegments(), TrafficIncident, ElevationService, RouteResult, SpeedInterval, Item, NdwHazards

### Community 209 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.10
Nodes (13): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography() (+5 more)

### Community 211 - ".select"
Cohesion: 0.10
Nodes (12): CurveSeries, CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm, RoadHazard, RoadHazardKind, LEVEL_CROSSING (+4 more)

### Community 213 - "Key"
Cohesion: 0.24
Nodes (4): RouteCalcCache, Key, Key, RouteCalcCache

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 219 - "Composable"
Cohesion: 0.19
Nodes (22): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RoundIcon(), SavedPlacesScreen() (+14 more)

### Community 226 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 230 - "CarBannerKind"
Cohesion: 0.33
Nodes (6): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE

### Community 234 - "GeoPoint"
Cohesion: 0.19
Nodes (4): GeoUriTest, RouteApiLogicTest, GeoPoint, RouteBubbles

### Community 235 - "MapZ/app/Cockpit.kt"
Cohesion: 0.17
Nodes (6): curvyColor(), curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 245 - "CockpitManeuverIcons"
Cohesion: 0.25
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 248 - "CarHudExtras.kt"
Cohesion: 0.10
Nodes (8): BadgeView, CarLaneRow, LaneView, EdgeGlowView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 249 - "MapZ/app/Extras.kt"
Cohesion: 0.12
Nodes (10): CameraKind, FIXED, SECTION_END, SECTION_START, curveSummaryShort(), geometryOnRoute(), samplePointsAlong(), TrafficService (+2 more)

### Community 254 - ".remember"
Cohesion: 0.26
Nodes (3): CameraSearch, Cache, Result

### Community 256 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 266 - "MapStyleTweaks"
Cohesion: 0.29
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 269 - "MapZ/app/MapMath.kt"
Cohesion: 0.12
Nodes (4): BeaconPlacement, MapHelpers, routeWidth(), ZoomHysteresis

### Community 272 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 273 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 278 - "SmoothFollower"
Cohesion: 0.15
Nodes (4): navTilt(), FollowFrame, FrameGate, SmoothFollower

### Community 282 - "MapScreen"
Cohesion: 0.12
Nodes (9): ManeuverCarpet, P, MapScreen(), NetworkCallback, KeepScreenOn(), laneJunctionZoom(), rememberHourNow(), rememberMinuteNow() (+1 more)

### Community 292 - ".onLoaded"
Cohesion: 0.29
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 298 - "GeoPoint"
Cohesion: 0.11
Nodes (10): rideCurviness(), Cache, CurvePoint, CurveProfile, Curve, Geo, Match, NavigationEngine (+2 more)

### Community 303 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 321 - "Typeface"
Cohesion: 0.08
Nodes (4): MapFonts, ManeuverIcons, AppIcon, ManeuverIcons

### Community 330 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.06
Nodes (7): CarAlert, CarAlertPicker, CarHostAlerts, NavForegroundService, NotifContent, CarAlertPickerTest, NavForegroundService

### Community 345 - "Composable"
Cohesion: 0.19
Nodes (13): CockpitCardRow(), simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen() (+5 more)

### Community 385 - "motonav/app/MapMath.kt"
Cohesion: 0.18
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 485 - "State"
Cohesion: 0.14
Nodes (4): Prepared, Remapped, State, TripSummary

### Community 493 - "MapZ/app/CockpitDialogs.kt"
Cohesion: 0.19
Nodes (11): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+3 more)

## Knowledge Gaps
- **101 isolated node(s):** `MESSAGE`, `NO_GPS`, `OFFLINE`, `MAP`, `SEARCH` (+96 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 673 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **356 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `.init`, `NavSessionInstrumentedTest`, `CarNavSync.kt`, `VoiceGuide`, `MapScreen`, `CarMapRenderer`, `Instruction`, `OfflineMapsController`, `motonav/app/GmNav.kt`, `CarHazardPill`, `MapZ/app/NavForegroundService.kt`, `CarHud.kt`, `.updateOverlay`, `.onFix`, `AltitudeFilter`, `CarLogicTest`, `.handleLocation`, `.update`, `Test`, `State`, `OffRouteDetectorTest`, `SpeedFilter`, `.setOnline`, `CarHudExtras.kt`?**
  _High betweenness centrality (0.102) - this node is a cross-community bridge._
- **Are the 4 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 4 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MESSAGE`, `NO_GPS`, `OFFLINE` to the rest of the system?**
  _101 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/NavigationEngine.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.1282051282051282 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `motonav/app/MapMath.kt`, `Compose Map Screen`, `FollowerMath`, `Test`, `MapZ/app/CockpitMarker.kt`, `MapZ/app/MapMath.kt`, `SmoothFollower`, `Instruction`, `SearchScreen`, `SunTimesTest`, `motonav/app/GmNav.kt`, `GeoPoint`, `FollowMode`, `PoiPanel`, `NavExtras`, `MainActivity`, `.updateOverlay`, `CameraLogicTest`, `CameraLogic.kt`, `GeoTarget`, `GmNavigationOverlay`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `Composable`, `SpeedCamera`, `.handleLocation`, `Test`, `RouteApi`, `.collection`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07171717171717172 - nodes in this community are weakly interconnected._