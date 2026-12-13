# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 193 files · ~241,065 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3845 nodes · 10201 edges · 566 communities (88 shown, 478 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 739 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `7126dbc1`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/MotoCarApp.kt
- MotoCarSession
- CameraGeometryTest
- MapZ/app/NavSession.kt
- Review Focus
- .updateUnsafe
- NavSession
- MapZ/app/NavForegroundService.kt
- NavSessionInstrumentedTest
- NavigationEngine
- RouteGradient
- .nearRoute
- .build
- AppStorage
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- readFreeDriveMap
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
- FollowerMath
- MapZ/app/Cockpit.kt
- Build & Test Guidance
- NavSession
- ExampleInstrumentedTest.kt
- steps
- CarHazardPill
- MapZ/app/GmNav.kt
- Test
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
- MapZ/app/Extras.kt
- Test
- .remember
- GeoPoint
- RouteApi
- AltitudeFilter
- CarMapRenderer
- NavExtras.kt
- Composable
- GeoPoint
- LaneHintTest
- GmNavigationOverlay
- RoadPlaqueView
- Paint
- PoiSearch
- GeoPoint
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
- MapZ/app/SmoothFollower.kt
- Composable
- Box
- MapZ/app/MotoTheme.kt
- MainActivity
- .build
- motonav/app/Cockpit.kt
- PoiPanel
- Intent
- remember
- TripProgress
- PanelField
- Gpx
- Test
- .parse
- CameraLogicTest
- Screen
- min
- OffRouteDetectorTest
- .pick
- BeaconPlacement
- .onCreate
- MapScreenEffects.kt
- .onCreate
- CockpitManeuverIcons
- .onLoaded
- Roundabout
- .import
- SpeedFilter
- FastestRulesTest
- SmoothFollower
- FuelSearch
- Test
- MapStyleTweaks
- Ride
- RouteGradient
- .duplicatesOf
- Theme.kt
- .finishedNearDestination
- MapZ/app/MapDrawer.kt
- AnnouncementPlanner
- FitTextView
- curveSummaryText
- Key
- MapZ/app/OfflineMaps.kt
- carFont
- motonav/app/Features.kt
- OfflineRegionObserver
- FollowMode
- CurveSeries
- Gpx
- .createMap
- NavigationOverlay
- .search
- .addAppLayers
- ChamferDrawable
- README.md
- CarBanner
- .build
- .render
- State
- GeoTarget
- Typeface
- .lanesFor
- .setOnline
- NavForegroundService
- motonav/app/OfflineMaps.kt
- .update
- LatLngBounds
- SearchPurpose
- GpxTest
- CarMapRecoveryTest.kt
- MainActivity
- MapZ/app/CockpitFx.kt
- CarTestModeTest.kt
- .build
- TripSummaryCard
- MapStyleTweaks
- MapZ/app/CarMapRenderer.kt
- OfflineRegionDeleteCallback
- CockpitManeuverIcon
- RouteResult
- ListOfflineRegionsCallback
- .collection
- NetworkCallback
- SearchCallback
- OfflineRegionDeleteCallback

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 135 edges
2. `CarMapRenderer` - 117 edges
3. `MapScreen()` - 77 edges
4. `NavSession` - 71 edges
5. `GeoPoint` - 69 edges
6. `MapScreen()` - 59 edges
7. `RouteResult` - 53 edges
8. `NavigationEngine` - 52 edges
9. `GeoPoint` - 47 edges
10. `CarMapRenderer` - 42 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `variantLineColor()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/MapScreenEffects.kt
- `MapScreen()` --calls--> `motionResize()`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/Motion.kt
- `MapScreen()` --calls--> `PanelPrefs`  [INFERRED]
  app/src/main/java/com/MapZ/app/MapScreen.kt → app/src/main/java/com/MapZ/app/PanelPrefs.kt
- `CarSearchScreen` --references--> `Job`  [EXTRACTED]
  com/motonav/app/MotoCarApp.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt
- `NavSession` --references--> `Job`  [EXTRACTED]
  com/motonav/app/NavSession.kt → app/src/main/java/com/MapZ/app/OfflineMaps.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (566 total, 478 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.08
Nodes (6): carDistance(), CarIcons, durationDistanceText(), plural(), carDistance(), distanceText()

### Community 1 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.10
Nodes (7): TrafficIncident, AnnouncementPlanner, AltOffer, NavSession, State, AppSettings, Waypoint

### Community 8 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.15
Nodes (3): CarAlert, CarAlertPicker, CarHostAlerts

### Community 13 - ".nearRoute"
Cohesion: 0.28
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.18
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit() (+2 more)

### Community 16 - "AppStorage"
Cohesion: 0.05
Nodes (43): AppIcon, offlineDeleteMessage(), OfflineMapsScreen(), OfflineOption(), PlaceSearch, CardRow(), EmptyInfo(), formatDuration() (+35 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.13
Nodes (5): RecentTiles(), PlaceSearch, AppStorage, Place, SavedRoute

### Community 22 - "readFreeDriveMap"
Cohesion: 0.18
Nodes (7): PlaceCandidate, RoadCandidate, RoadPicker, readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel(), FreeDriveInfoTest

### Community 25 - "CarPalette"
Cohesion: 0.14
Nodes (12): argb(), CarCurveCard, CarDims, CarIdlePanel, CarPalette, carPanel(), carPanelBackground(), CarTripPanel (+4 more)

### Community 26 - "userErrorText"
Cohesion: 0.20
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 36 - ".build"
Cohesion: 0.13
Nodes (15): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+7 more)

### Community 38 - "GeoPoint"
Cohesion: 0.11
Nodes (13): rideCurviness(), Curve, Geo, GeoPoint, Match, NavProgress, OffRouteDecision, NONE (+5 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "MapZ/app/Features.kt"
Cohesion: 0.18
Nodes (11): climbOf(), Curviness, curvinessOf(), ElevationService, overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+3 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 48 - "MapZ/app/Cockpit.kt"
Cohesion: 0.15
Nodes (6): curvyColor(), curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.11
Nodes (12): CockpitStartButton(), CurveLayout, CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm, FuelStopConfirmDialog(), RecordingDoneDialog() (+4 more)

### Community 80 - "Test"
Cohesion: 0.14
Nodes (3): CameraReturn, PhoneZoom, ZoomFilter

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.16
Nodes (19): CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit(), RecordButton() (+11 more)

### Community 85 - "NavSafetyTest"
Cohesion: 0.12
Nodes (7): acceptsResultFor(), crashSafeScope(), needsHideSchedule(), resumeStampStale(), withoutRouteExtras(), writeTextAtomically(), NavSafetyTest

### Community 88 - "Composable"
Cohesion: 0.14
Nodes (20): DirectionsSheet(), DirectionsTop(), MapScreen(), motionEnter(), motionExit(), arrivalClock(), BottomPanel(), BrowseTop() (+12 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.10
Nodes (6): CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 94 - "motonav/app/MapMath.kt"
Cohesion: 0.19
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 95 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 96 - "MapZ/app/Extras.kt"
Cohesion: 0.06
Nodes (20): CameraKind, FIXED, SECTION_END, SECTION_START, TrafficService, WeatherPoint, WeatherService, CameraKind (+12 more)

### Community 98 - "Test"
Cohesion: 0.13
Nodes (7): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), roadClassZoom(), MapMathTest

### Community 99 - ".remember"
Cohesion: 0.08
Nodes (26): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), AltRouteCard(), BackButton(), CategoryChips(), dateText(), drawLaneArrow() (+18 more)

### Community 101 - "RouteApi"
Cohesion: 0.09
Nodes (12): AvoidOptions, FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY, RouteApi, RouteServerException (+4 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.24
Nodes (10): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+2 more)

### Community 196 - "Composable"
Cohesion: 0.19
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 197 - "GeoPoint"
Cohesion: 0.14
Nodes (5): RouteResult, Sign, SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "LaneHintTest"
Cohesion: 0.25
Nodes (3): laneHint(), laneHintOrAny(), LaneHintTest

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.11
Nodes (30): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveStrip(), RecSpeedBadge(), Lane, AltRouteCard() (+22 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.11
Nodes (15): RoadPlaqueView, RoadPlaque(), SpeedSign(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY (+7 more)

### Community 202 - "Paint"
Cohesion: 0.06
Nodes (8): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape, CockpitMarker, FuelTile, RouteBubbles, CockpitMarker

### Community 205 - "GeoPoint"
Cohesion: 0.17
Nodes (3): CurveSeries, GeoPoint, RouteBubbles

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.13
Nodes (6): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine

### Community 209 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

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
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 217 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "Box"
Cohesion: 0.11
Nodes (10): CameraTile, Box, Cache, CameraSearch, FuelSearch, FuelStation, geometryOnRoute(), Result (+2 more)

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.10
Nodes (13): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography() (+5 more)

### Community 224 - "motonav/app/Cockpit.kt"
Cohesion: 0.13
Nodes (22): simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen(), RidesScreen() (+14 more)

### Community 225 - "PoiPanel"
Cohesion: 0.12
Nodes (29): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+21 more)

### Community 231 - "PanelField"
Cohesion: 0.19
Nodes (7): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 238 - "min"
Cohesion: 0.17
Nodes (4): Cache, CurvePoint, CurveProfile, FarRouteCtx

### Community 244 - "MapScreenEffects.kt"
Cohesion: 0.29
Nodes (7): KeepScreenOn(), rampZoomCap(), rememberHourNow(), rememberMinuteNow(), RequestStartupPermissions(), roundaboutZoomCap(), variantLineColor()

### Community 245 - ".onCreate"
Cohesion: 0.20
Nodes (3): FileSourceCallback, MotoTheme(), SplashIntro()

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.26
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 254 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 261 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 264 - "RouteGradient"
Cohesion: 0.15
Nodes (3): RouteGradient, RouteNear, RouteNearTest

### Community 269 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.12
Nodes (12): AltitudeChip(), DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), ManeuverIcon(), SplashIntro(), normalizeShape() (+4 more)

### Community 275 - "curveSummaryText"
Cohesion: 0.40
Nodes (3): curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest

### Community 278 - "carFont"
Cohesion: 0.29
Nodes (3): carFont(), CarStationPrompt, CarAltOfferCard

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.08
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 282 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 302 - "CarBanner"
Cohesion: 0.33
Nodes (6): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE

### Community 307 - ".render"
Cohesion: 0.38
Nodes (3): rideCurveCount(), RideShare, simplifyShape()

### Community 316 - "State"
Cohesion: 0.17
Nodes (6): TrafficIncident, State, TripSummary, Utterance, Item, NdwHazards

### Community 317 - "GeoTarget"
Cohesion: 0.24
Nodes (3): GeoTarget, GeoUri, PendingGeo

### Community 324 - ".lanesFor"
Cohesion: 0.48
Nodes (3): distToSegment(), Lane, LaneAssist

### Community 439 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.19
Nodes (4): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 442 - ".update"
Cohesion: 0.19
Nodes (3): fuelErrorText(), AltOffer, AppSettings

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 464 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.06
Nodes (23): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+15 more)

### Community 484 - "MapStyleTweaks"
Cohesion: 0.19
Nodes (4): logIgnored(), MapStyleTweaks, Palette, TrafficLayer

### Community 485 - "MapZ/app/CarMapRenderer.kt"
Cohesion: 0.13
Nodes (4): CarLaneRow, EdgeGlowView, LaneView, LimitSignView

### Community 493 - "RouteResult"
Cohesion: 0.16
Nodes (6): curvySegments(), RouteResult, SpeedInterval, Key, RouteCalcCache, RouteApiLogicTest

## Knowledge Gaps
- **115 isolated node(s):** `CAMERA`, `WARNING`, `DOT`, `FIXED`, `SECTION_START` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 793 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **478 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `Test`, `MapZ/app/NavSession.kt`, `.updateUnsafe`, `MapZ/app/NavForegroundService.kt`, `NavSessionInstrumentedTest`, `AppStorage`, `VoiceGuide`, `CarPalette`, `CarMapRenderer`, `CarNavSync.kt`, `GeoPoint`, `GeoPoint`, `.build`, `.update`, `State`, `CarHazardPill`, `.setOnline`, `Instruction`, `NavForegroundService`, `OfflineMapsController`, `NavSafetyTest`, `.build`, `MapZ/app/MotoTheme.kt`, `MapZ/app/CarMapRenderer.kt`, `AltitudeFilter`, `.onFix`, `.pick`, `SpeedFilter`?**
  _High betweenness centrality (0.105) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CAMERA`, `WARNING`, `DOT` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08258258258258258 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `Composable` to `.collection`, `NetworkCallback`, `MapZ/app/MapScreen.kt`, `MapZ/app/NavSession.kt`, `.duplicatesOf`, `AppStorage`, `readFreeDriveMap`, `FollowMode`, `userErrorText`, `.createMap`, `NavigationOverlay`, `PanelField`, `SunTimesTest`, `GeoPoint`, `FollowerMath`, `GeoTarget`, `Paint`, `MapZ/app/GmNav.kt`, `Test`, `Instruction`, `MapZ/app/CockpitFx.kt`, `GmNavigationOverlay`, `CameraPlacementTest`, `MapZ/app/SmoothFollower.kt`, `Box`, `.build`, `MainActivity`, `PoiPanel`, `Test`, `TripSummaryCard`, `GeoPoint`, `MapStyleTweaks`, `PanelField`, `NavExtras.kt`, `min`, `BeaconPlacement`, `MapScreenEffects.kt`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05628415300546448 - nodes in this community are weakly interconnected._