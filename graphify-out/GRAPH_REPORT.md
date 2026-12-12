# Graph Report - MapZ  (2026-12-12)

## Corpus Check
- 188 files · ~238,780 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3767 nodes · 10476 edges · 520 communities (81 shown, 439 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1010 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `34204e98`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- motonav/app/Features.kt
- MapZ/app/MotoCarApp.kt
- LaneHintTest
- MapZ/app/MapScreen.kt
- .parse
- Review Focus
- Instruction
- NavSession
- MapZ/app/NavForegroundService.kt
- NavSessionInstrumentedTest
- NavigationEngine
- MapZ/app/SmoothFollower.kt
- .nearRoute
- .build
- Composable
- MapZ/app/CarMapRenderer.kt
- VoiceGuide
- Architecture Overview (CLAUDE.md)
- AppStorage
- MapScreen
- CarHud.kt
- MapZ/app/Net.kt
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
- RouteResult
- .zone
- MapZ/app/NavText.kt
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
- PressScaleNode
- Screen
- CarLogicTest
- .createMap
- RouteGradient
- MapZ/app/MainActivity.kt
- .item
- DrawerItem
- SmoothFollower
- Test
- Box
- GeoPoint
- RouteApi
- AltitudeFilter
- CarMapRenderer
- NavExtras.kt
- CockpitGhostButton
- GeoPoint
- PoiCategory
- GmNavigationOverlay
- RoadPlaqueView
- Paint
- CarHazardPill
- motonav/app/Cockpit.kt
- MapZ/app/RouteBubbles.kt
- MapZ/app/CurveProfile.kt
- NavigationEngine
- Bitmap
- NavForegroundService
- .select
- .onCreate
- motonav/app/MapMath.kt
- cos
- CameraPlacementTest
- AppIcon
- .pick
- Composable
- CameraSearch
- MapZ/app/MotoTheme.kt
- .duplicatesOf
- MapScreen
- .parse
- MotoCarSession
- FailureKind
- MapZ/app/Features.kt
- TripProgress
- Bitmap
- Gpx
- Test
- FuelTile.kt
- Screen
- PhoneZoom
- MapZ/app/NavSession.kt
- OffRouteDetectorTest
- CockpitMarker
- .setOnline
- CockpitManeuverIcons
- .onLoaded
- CameraLogicTest
- BeaconPlacement
- SpeedFilter
- .search
- FuelSearch
- Test
- MapLayers
- MapZ/app/CockpitDialogs.kt
- .remapStops
- CarNavSync.kt
- OfflineMapsController
- MapStyleTweaks
- OfflineRegionObserver
- MapZ/app/Extras.kt
- SmoothFollower
- Gpx
- .search
- README.md
- ListOfflineRegionsCallback
- .update
- Typeface
- FollowMode
- MapZ/app/GmNav.kt
- .init
- SearchPurpose
- SearchPurpose
- CarMapRecoveryTest.kt
- Ride
- AppSettings
- .build
- MapStyleTweaks
- OfflineRegion
- RouteResult
- RouteGradient
- Lane
- NetworkCallback
- MapFonts
- .collection
- OfflineRegionStatus

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 138 edges
2. `GeoPoint` - 138 edges
3. `CarMapRenderer` - 117 edges
4. `MapScreen()` - 110 edges
5. `RouteResult` - 86 edges
6. `Box` - 80 edges
7. `NavSession` - 71 edges
8. `GeoPoint` - 69 edges
9. `NavigationEngine` - 66 edges
10. `MapScreen()` - 60 edges

## Surprising Connections (you probably didn't know these)
- `RideDetailScreen()` --calls--> `CockpitGhostButton()`  [INFERRED]
  com/motonav/app/FeatureScreens.kt → app/src/main/java/com/MapZ/app/CockpitDialogs.kt
- `RidesScreen()` --calls--> `CockpitProgressRow()`  [INFERRED]
  com/motonav/app/FeatureScreens.kt → app/src/main/java/com/MapZ/app/CockpitDialogs.kt
- `ClassicNavigationOverlay()` --calls--> `Box`  [INFERRED]
  com/motonav/app/ClassicNav.kt → app/src/main/java/com/MapZ/app/Extras.kt
- `CurveStrip()` --calls--> `Box`  [INFERRED]
  com/motonav/app/CurveStrip.kt → app/src/main/java/com/MapZ/app/Extras.kt
- `BackButton()` --calls--> `Box`  [INFERRED]
  com/motonav/app/FeatureScreens.kt → app/src/main/java/com/MapZ/app/Extras.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (520 total, 439 thin omitted)

### Community 0 - "motonav/app/Features.kt"
Cohesion: 0.07
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 1 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (7): carDistance(), durationDistanceText(), MotoCarAppService, carDistance(), MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 2 - "LaneHintTest"
Cohesion: 0.25
Nodes (3): laneHint(), laneHintOrAny(), LaneHintTest

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "Instruction"
Cohesion: 0.09
Nodes (14): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Curve, Instruction, NavProgress, OffRouteDecision, NONE (+6 more)

### Community 7 - "NavSession"
Cohesion: 0.09
Nodes (3): TrafficIncident, AnnouncementPlanner, NavSession

### Community 8 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.09
Nodes (3): CarAlert, CarHostAlerts, NavForegroundService

### Community 13 - ".nearRoute"
Cohesion: 0.30
Nodes (4): CarPoiResultsScreen, RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.13
Nodes (11): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, SearchCallback (+3 more)

### Community 16 - "Composable"
Cohesion: 0.17
Nodes (27): OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), formatKm(), itemsUnique(), placeKey(), PlaceRow() (+19 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.05
Nodes (11): SpeechQueue, Item, Offer, DROPPED, INTERRUPT, QUEUED, VoiceGuide, UtteranceProgressListener (+3 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.15
Nodes (6): RecentTiles(), AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "MapScreen"
Cohesion: 0.09
Nodes (33): CockpitCardRow(), CockpitStartButton(), simplifyShape(), BackButton(), CategoryChips(), dateText(), ElevationChart(), FeatureTopBar() (+25 more)

### Community 25 - "CarHud.kt"
Cohesion: 0.08
Nodes (17): argb(), CarCurveCard, ShapeView, CarDims, carFont(), CarPalette, carPanel(), carPanelBackground() (+9 more)

### Community 26 - "MapZ/app/Net.kt"
Cohesion: 0.16
Nodes (4): await(), Callback, Net, Net

### Community 28 - "CarMapRenderer"
Cohesion: 0.06
Nodes (3): CarMapRenderer, NightSignals, carPixelRatioFor()

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "userErrorText"
Cohesion: 0.19
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 36 - ".build"
Cohesion: 0.12
Nodes (16): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarLoopScreen, CarPoiCategoryScreen, CarRecentRoutesScreen (+8 more)

### Community 38 - "routeOverlapShare"
Cohesion: 0.17
Nodes (3): Geo, Match, routeOverlapShare()

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 43 - "Place"
Cohesion: 0.16
Nodes (5): ActiveNav, AppStorage, Place, SavedRoute, Waypoint

### Community 44 - "RouteResult"
Cohesion: 0.14
Nodes (14): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), TrafficIncident, ElevationService, RouteResult, AltOffer (+6 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 48 - "MapZ/app/Cockpit.kt"
Cohesion: 0.18
Nodes (4): curvyColor(), curvySegments(), rideCurveCount(), RideShare

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "CarHudExtras.kt"
Cohesion: 0.09
Nodes (10): CarIdlePanel, BadgeView, CarLaneRow, LaneView, EdgeGlowView, LimitSignView, drawLaneArrow(), Head (+2 more)

### Community 77 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.06
Nodes (15): CockpitManeuverIcon(), enterMotion(), MotionTokens, AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge() (+7 more)

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (35): CockpitSpeedGauge(), CockpitTurnRing(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), FuelStrip(), AltitudeChip() (+27 more)

### Community 85 - "FreeDriveInfo.kt"
Cohesion: 0.18
Nodes (7): PlaceCandidate, RoadCandidate, RoadPicker, readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel(), FreeDriveInfoTest

### Community 89 - "PressScaleNode"
Cohesion: 0.10
Nodes (10): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), cockpitTripLine(), pressScale() (+2 more)

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.06
Nodes (15): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE, CarManeuverMap, CarNight (+7 more)

### Community 94 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): GeoTarget, GeoUri, PendingGeo, MainActivity, GeoUriTest, MainActivity

### Community 96 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 97 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 98 - "Test"
Cohesion: 0.12
Nodes (9): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM(), zoomToShowAhead(), rampZoomCap(), roadClassZoom() (+1 more)

### Community 99 - "Box"
Cohesion: 0.18
Nodes (20): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), Box, simplifyShape(), AltRouteCard(), BackButton(), dateText() (+12 more)

### Community 101 - "RouteApi"
Cohesion: 0.09
Nodes (11): rideCurviness(), trailGpx(), GeoPoint, OffRouteDetector, AvoidOptions, RouteApi, RouteServerException, ServerErrorKind (+3 more)

### Community 102 - "AltitudeFilter"
Cohesion: 0.35
Nodes (3): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.24
Nodes (10): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+2 more)

### Community 196 - "CockpitGhostButton"
Cohesion: 0.19
Nodes (23): CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider() (+15 more)

### Community 197 - "GeoPoint"
Cohesion: 0.15
Nodes (3): SpeedInterval, AvoidOptions, RouteApi

### Community 198 - "PoiCategory"
Cohesion: 0.11
Nodes (14): PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING, MOTO_PARKING (+6 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.08
Nodes (33): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+25 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.12
Nodes (13): RoadPlaqueView, RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL, SpeedState (+5 more)

### Community 202 - "Paint"
Cohesion: 0.25
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 204 - "CarHazardPill"
Cohesion: 0.29
Nodes (5): CarHazardPill, BadgeKind, CAMERA, DOT, WARNING

### Community 205 - "motonav/app/Cockpit.kt"
Cohesion: 0.26
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 208 - "NavigationEngine"
Cohesion: 0.07
Nodes (11): FarRouteCtx, CurveProfile, Cache, Curve, Geo, GeoPoint, NavigationEngine, Match (+3 more)

### Community 211 - ".select"
Cohesion: 0.22
Nodes (7): RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, Osm, RoadHazardsTest

### Community 212 - ".onCreate"
Cohesion: 0.20
Nodes (3): FileSourceCallback, SplashIntro(), FileSourceCallback

### Community 213 - "motonav/app/MapMath.kt"
Cohesion: 0.10
Nodes (6): MapHelpers, routeWidth(), ZoomHysteresis, MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 219 - "Composable"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 220 - "CameraSearch"
Cohesion: 0.09
Nodes (12): CameraGeometry, Nearest, CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch (+4 more)

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.07
Nodes (14): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, CockpitShape, cockpitTypography(), MotoTheme() (+6 more)

### Community 223 - "MapScreen"
Cohesion: 0.12
Nodes (28): CockpitStartButton(), DirectionsSheet(), DirectionsTop(), CategoryChips(), SaveRouteDialog(), MapScreen(), KeepScreenOn(), rememberHourNow() (+20 more)

### Community 227 - "FailureKind"
Cohesion: 0.40
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 228 - "MapZ/app/Features.kt"
Cohesion: 0.19
Nodes (11): climbOf(), Curviness, curvinessDots(), curvinessOf(), overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+3 more)

### Community 236 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 247 - ".onLoaded"
Cohesion: 0.21
Nodes (5): Group, Info, OfflineArea, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 256 - "FuelSearch"
Cohesion: 0.25
Nodes (7): FuelSearch, FuelStation, WeatherPoint, WeatherService, RouteResult, AltOffer, State

### Community 259 - "Test"
Cohesion: 0.20
Nodes (3): EtaTracker, EtaTrackerTest, NavTuningArrivalTest

### Community 261 - "MapZ/app/CockpitDialogs.kt"
Cohesion: 0.12
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 273 - "OfflineMapsController"
Cohesion: 0.19
Nodes (4): OfflineMapsController, OfflineRegionDeleteCallback, CreateOfflineRegionCallback, OfflineRegionObserver

### Community 275 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 279 - "MapZ/app/Extras.kt"
Cohesion: 0.07
Nodes (18): curveSummaryShort(), curveSummaryText(), fuelErrorText(), TrafficService, WeatherPoint, WeatherService, CurveSummaryTextTest, CameraKind (+10 more)

### Community 280 - "SmoothFollower"
Cohesion: 0.20
Nodes (4): ZoomFilter, FollowFrame, FrameGate, SmoothFollower

### Community 333 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 341 - "MapZ/app/GmNav.kt"
Cohesion: 0.13
Nodes (9): CurveLayout, normalizeShape(), RecSpeedBadge(), ShapeNorm, SpeedGauge(), ClassicColors, normalizeShape(), ShapeNorm (+1 more)

### Community 446 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 465 - "Ride"
Cohesion: 0.38
Nodes (3): Ride, RidePoint, RideStore

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 493 - "RouteResult"
Cohesion: 0.24
Nodes (4): RouteCalcCache, Key, Key, RouteCalcCache

### Community 507 - "Lane"
Cohesion: 0.29
Nodes (5): distToSegment(), Lane, LaneAssist, laneJunctionZoom(), roundaboutZoomCap()

## Knowledge Gaps
- **115 isolated node(s):** `CAMERA`, `WARNING`, `DOT`, `MESSAGE`, `NO_GPS` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 713 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **439 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `Test`, `Instruction`, `MapZ/app/NavForegroundService.kt`, `NavSessionInstrumentedTest`, `NavigationEngine`, `VoiceGuide`, `CarHud.kt`, `CarMapRenderer`, `AnnouncementPlanner`, `Place`, `RouteResult`, `.init`, `.update`, `CarHudExtras.kt`, `CarHazardPill`, `Ride`, `GmNavigationOverlay`, `OfflineMapsController`, `AppSettings`, `.pick`, `CarLogicTest`, `.build`, `.createMap`, `RouteApi`, `AltitudeFilter`, `.handleLocation`, `.onFix`, `MapZ/app/NavSession.kt`, `.setOnline`, `SpeedFilter`?**
  _High betweenness centrality (0.121) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `CAMERA`, `WARNING`, `DOT` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `motonav/app/Features.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07493061979648474 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `NetworkCallback`, `MapZ/app/MapScreen.kt`, `MapLayers`, `Instruction`, `MapZ/app/SmoothFollower.kt`, `Composable`, `OfflineMapsController`, `SmoothFollower`, `userErrorText`, `PanelField`, `SunTimesTest`, `Place`, `.collection`, `.update`, `CockpitGhostButton`, `FollowMode`, `motonav/app/Cockpit.kt`, `Test`, `NavigationEngine`, `GmNavigationOverlay`, `.onCreate`, `FreeDriveInfo.kt`, `motonav/app/MapMath.kt`, `CameraPlacementTest`, `Composable`, `.createMap`, `CameraSearch`, `.duplicatesOf`, `MapZ/app/MainActivity.kt`, `.build`, `DrawerItem`, `Test`, `Box`, `GeoPoint`, `MapZ/app/Features.kt`, `RouteApi`, `FuelTile.kt`, `PhoneZoom`, `MapZ/app/NavSession.kt`, `NavExtras.kt`, `BeaconPlacement`, `Lane`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Are the 25 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 25 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0653061224489796 - nodes in this community are weakly interconnected._