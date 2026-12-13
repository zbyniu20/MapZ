# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 203 files · ~246,970 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3939 nodes · 10920 edges · 532 communities (96 shown, 436 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1093 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f4dbf971`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/MotoCarApp.kt
- MotoCarSession
- CameraGeometryTest
- MapZ/app/MapScreen.kt
- CockpitGhostButton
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
- MapZ/app/MapLayers.kt
- NavForegroundService
- motonav/app/CockpitFx.kt
- Architecture Overview (CLAUDE.md)
- AppStorage
- SearchScreen
- CarHud.kt
- userErrorText
- MapZ/app/Features.kt
- GmNav (default nav skin)
- Intent
- .build
- Test
- PanelField
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- MapZ/app/MotoTheme.kt
- PoiPanel
- .zone
- Test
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
- NavSafety.kt
- .remapStops
- MapZ/app/Net.kt
- MapZ/app/Extras.kt
- FailureKind
- MapMathTest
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
- SpeedCamera
- PoiCategory
- FuelSearch
- VoiceGuide
- NavigationEngine
- EtaTracker
- CameraSearch
- .select
- motonav/app/Net.kt
- MapZ/app/MapMath.kt
- CameraPlacementTest
- .compact
- .search
- TrafficIncident
- .parse
- Composable
- RouteResult
- Composable
- Key
- MapZ/app/NavText.kt
- GeoPoint
- TripProgress
- Place
- Gpx
- Test
- suggestFastestForRain
- SavedStateCodec.kt
- OffRouteDetectorTest
- abs
- RouteApi
- MapScreen
- CockpitManeuverIcons
- NavForegroundService
- Ride
- FastestRulesTest
- Paint
- SunTimesTest
- MapStyleTweaks
- RouteGradient
- RouteGradient
- CarHudExtras.kt
- motonav/app/Extras.kt
- CarNavSync.kt
- NetworkCallback
- MapLayers
- .item
- motonav/app/Features.kt
- FollowMode
- Gpx
- .init
- Screen
- Roundabout
- README.md
- CarMapRecoveryTest.kt
- SearchCallback
- ManeuverIcons
- motonav/app/Cockpit.kt
- MainActivity
- .pick
- SmoothFollower
- SearchPurpose
- SearchPurpose
- CarBanner
- MapZ/app/CockpitFx.kt
- CarTestModeTest.kt
- .build
- MapStyleTweaks
- .collection
- CurveStrip
- .onCreate
- MapDrawerContent

## God Nodes (most connected - your core abstractions)
1. `GeoPoint` - 150 edges
2. `NavSession` - 144 edges
3. `CarMapRenderer` - 119 edges
4. `MapScreen()` - 114 edges
5. `RouteResult` - 91 edges
6. `Box` - 80 edges
7. `NavSession` - 71 edges
8. `NavigationEngine` - 70 edges
9. `GeoPoint` - 69 edges
10. `MapScreen()` - 61 edges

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

## Communities (532 total, 436 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (6): carDistance(), CarIcons, carDistance(), CarIcons, distanceText(), MotoCarAppService

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 3 - "MapZ/app/MapScreen.kt"
Cohesion: 0.04
Nodes (3): roadClassZoom(), variantLineColor(), rememberInBackground()

### Community 4 - "CockpitGhostButton"
Cohesion: 0.19
Nodes (23): CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider() (+15 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "CarMapRenderer"
Cohesion: 0.05
Nodes (5): CarMapRecovery, CarMapRenderer, NightSignals, carPixelRatioFor(), roundaboutZoomCap()

### Community 7 - "NavSession"
Cohesion: 0.09
Nodes (4): AnnouncementPlanner, NavSession, AltOffer, State

### Community 8 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 10 - "NavigationEngine"
Cohesion: 0.06
Nodes (15): CurveProfile, Cache, SignedCache, Curve, Geo, NavigationEngine, Match, OffRouteDecision (+7 more)

### Community 12 - "SmoothFollower"
Cohesion: 0.20
Nodes (4): ZoomFilter, FollowFrame, FrameGate, SmoothFollower

### Community 13 - ".nearRoute"
Cohesion: 0.30
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.19
Nodes (9): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit(), NavCarScreen (+1 more)

### Community 16 - "AppStorage"
Cohesion: 0.18
Nodes (4): ActiveNav, AppStorage, SavedRoute, Waypoint

### Community 19 - "motonav/app/CockpitFx.kt"
Cohesion: 0.19
Nodes (8): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing(), pressScale()

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.15
Nodes (6): RecentTiles(), AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "SearchScreen"
Cohesion: 0.15
Nodes (29): durationDistanceText(), OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique() (+21 more)

### Community 25 - "CarHud.kt"
Cohesion: 0.07
Nodes (20): argb(), CarCurveCard, ShapeView, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel() (+12 more)

### Community 26 - "userErrorText"
Cohesion: 0.19
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 28 - "MapZ/app/Features.kt"
Cohesion: 0.12
Nodes (14): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+6 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Intent"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 36 - ".build"
Cohesion: 0.14
Nodes (16): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+8 more)

### Community 38 - "Test"
Cohesion: 0.17
Nodes (5): Corner, CornerAhead, Run, SignedCurvePoint, CornerAheadTest

### Community 39 - "PanelField"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 41 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.07
Nodes (15): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography() (+7 more)

### Community 44 - "PoiPanel"
Cohesion: 0.19
Nodes (11): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+3 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "Test"
Cohesion: 0.13
Nodes (3): CameraReturn, PhoneZoom, RouteCompare

### Community 48 - "LaneHintTest"
Cohesion: 0.21
Nodes (5): Lane, laneHint(), laneHintOrAny(), LaneRow(), LaneHintTest

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "NavSession"
Cohesion: 0.06
Nodes (8): NavSession, AltOffer, Prepared, Remapped, State, TripSummary, Utterance, AppSettings

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "FreeDriveInfo.kt"
Cohesion: 0.12
Nodes (10): FreeDriveInfo, FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign() (+2 more)

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.10
Nodes (9): CurveLayout, normalizeShape(), ShapeNorm, SpeedGauge(), ClassicColors, normalizeShape(), RecSpeedBadge(), ShapeNorm (+1 more)

### Community 80 - "remember"
Cohesion: 0.17
Nodes (3): enterMotion(), MotionTokens, enterMotion()

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.18
Nodes (24): CockpitSpeedGauge(), turnSide(), CurvePoint, AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle() (+16 more)

### Community 83 - "OfflineMapsController"
Cohesion: 0.05
Nodes (16): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+8 more)

### Community 85 - "NavSafetyTest"
Cohesion: 0.20
Nodes (4): needsHideSchedule(), writeTextAtomically(), offlineDeleteMessage(), NavSafetyTest

### Community 88 - "motonav/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 89 - "PressScaleNode"
Cohesion: 0.21
Nodes (3): pressScale(), PressScaleElement, PressScaleNode

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.10
Nodes (7): CarManeuverMap, CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 93 - "NavSafety.kt"
Cohesion: 0.20
Nodes (4): acceptsResultFor(), crashSafeScope(), resumeStampStale(), withoutRouteExtras()

### Community 95 - "MapZ/app/Net.kt"
Cohesion: 0.21
Nodes (3): await(), Callback, Net

### Community 96 - "MapZ/app/Extras.kt"
Cohesion: 0.08
Nodes (8): curveSummaryShort(), curveSummaryText(), fuelErrorText(), TrafficService, WeatherPoint, WeatherService, CurveSummaryTextTest, PlaceSearch

### Community 97 - "FailureKind"
Cohesion: 0.40
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 98 - "MapMathTest"
Cohesion: 0.06
Nodes (17): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), InstructionParts, parseInstruction(), rampKind(), splitInstruction(), visibleAheadTargetM() (+9 more)

### Community 99 - "Composable"
Cohesion: 0.18
Nodes (19): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), Box, simplifyShape(), AltRouteCard(), BackButton(), dateText() (+11 more)

### Community 101 - "MapZ/app/Cockpit.kt"
Cohesion: 0.19
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare

### Community 102 - "AltitudeFilter"
Cohesion: 0.17
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.24
Nodes (10): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+2 more)

### Community 197 - "GeoPoint"
Cohesion: 0.12
Nodes (8): GeoPoint, Instruction, RouteResult, Sign, SpeedInterval, AvoidOptions, RouteApi, RouteBubbles

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.09
Nodes (31): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CockpitManeuverIcon(), CurvePoint, CurveSeries, CurveStrip(), Lane (+23 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.11
Nodes (15): RoadPlaqueView, RoadPlaque(), SpeedSign(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY (+7 more)

### Community 202 - "SpeedCamera"
Cohesion: 0.06
Nodes (10): CameraTile, CockpitMarker, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera, FuelTile (+2 more)

### Community 204 - "PoiCategory"
Cohesion: 0.11
Nodes (14): PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING, MOTO_PARKING (+6 more)

### Community 207 - "VoiceGuide"
Cohesion: 0.05
Nodes (11): SpeechQueue, Item, Offer, DROPPED, INTERRUPT, QUEUED, VoiceGuide, UtteranceProgressListener (+3 more)

### Community 208 - "NavigationEngine"
Cohesion: 0.12
Nodes (7): CurveProfile, Cache, ElevationService, Curve, Geo, NavigationEngine, Match

### Community 209 - "EtaTracker"
Cohesion: 0.20
Nodes (3): EtaTracker, EtaTrackerTest, NavTuningArrivalTest

### Community 210 - "CameraSearch"
Cohesion: 0.26
Nodes (3): CameraSearch, Cache, Result

### Community 211 - ".select"
Cohesion: 0.22
Nodes (7): RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, Osm, RoadHazardsTest

### Community 213 - "MapZ/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 216 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 220 - "TrafficIncident"
Cohesion: 0.31
Nodes (4): TrafficIncident, Item, NdwHazards, RouteApiLogicTest

### Community 222 - ".parse"
Cohesion: 0.09
Nodes (5): GeoTarget, GeoUri, PendingGeo, MainActivity, GeoUriTest

### Community 223 - "Composable"
Cohesion: 0.19
Nodes (13): CockpitCardRow(), simplifyShape(), BackButton(), dateText(), ElevationChart(), FeatureTopBar(), LibraryScreen(), RideDetailScreen() (+5 more)

### Community 225 - "Composable"
Cohesion: 0.10
Nodes (38): CockpitStartButton(), CategoryChips(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), durationDistanceText(), BottomPanel(), BrowseTop() (+30 more)

### Community 226 - "Key"
Cohesion: 0.24
Nodes (4): RouteCalcCache, Key, Key, RouteCalcCache

### Community 228 - "GeoPoint"
Cohesion: 0.11
Nodes (5): BeaconPlacement, GeoPoint, OffRouteDetector, PlaceSearch, GpxTest

### Community 235 - "SavedStateCodec.kt"
Cohesion: 0.26
Nodes (5): decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), SavedStateCodecTest

### Community 243 - "RouteApi"
Cohesion: 0.10
Nodes (11): geometryOnRoute(), samplePointsAlong(), RouteResult, SpeedInterval, AvoidOptions, RouteApi, RouteServerException, ServerErrorKind (+3 more)

### Community 244 - "MapScreen"
Cohesion: 0.08
Nodes (36): CockpitStartButton(), DirectionsSheet(), DirectionsTop(), CategoryChips(), SaveRouteDialog(), FuelStrip(), GmRoundButton(), FollowInputs (+28 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 252 - "Ride"
Cohesion: 0.38
Nodes (3): Ride, RidePoint, RideStore

### Community 256 - "Paint"
Cohesion: 0.19
Nodes (4): CockpitManeuverIcon(), CockpitManeuverIcons, Parsed, Shape

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 265 - "CarHudExtras.kt"
Cohesion: 0.08
Nodes (13): CarHazardPill, BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarLaneRow, LaneView (+5 more)

### Community 266 - "motonav/app/Extras.kt"
Cohesion: 0.13
Nodes (14): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText(), geometryOnRoute() (+6 more)

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.09
Nodes (23): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), LaneAssist, overpass(), overpassFast() (+15 more)

### Community 282 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 295 - ".init"
Cohesion: 0.12
Nodes (4): MapZApp, shouldCancelRerouteWhenOffline(), NetworkCallback, SpeechOut

### Community 297 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 321 - "ManeuverIcons"
Cohesion: 0.06
Nodes (5): AppIcon, MapFonts, ManeuverIcons, AppIcon, ManeuverIcons

### Community 324 - "motonav/app/Cockpit.kt"
Cohesion: 0.20
Nodes (6): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare, googleStyleZoom()

### Community 337 - ".pick"
Cohesion: 0.26
Nodes (4): CarAlert, CarAlertPicker, CarHostAlerts, CarAlertPickerTest

### Community 437 - "SmoothFollower"
Cohesion: 0.29
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 446 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 447 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 457 - "CarBanner"
Cohesion: 0.25
Nodes (6): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE

### Community 464 - "MapZ/app/CockpitFx.kt"
Cohesion: 0.14
Nodes (8): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), cockpitTripLine(), CockpitTurnRing()

### Community 484 - "MapStyleTweaks"
Cohesion: 0.17
Nodes (4): logIgnored(), MapStyleTweaks, Palette, TrafficLayer

### Community 550 - "CurveStrip"
Cohesion: 0.32
Nodes (3): CurveSeries, CurveStrip(), RecSpeedBadge()

### Community 555 - ".onCreate"
Cohesion: 0.20
Nodes (3): FileSourceCallback, SplashIntro(), FileSourceCallback

### Community 563 - "MapDrawerContent"
Cohesion: 0.47
Nodes (3): DrawerItem(), MapDrawerContent(), MapZMark()

## Knowledge Gaps
- **115 isolated node(s):** `OFF`, `NORTH_UP`, `HEADING`, `CAMERA`, `WARNING` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 742 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **436 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `CarMapRenderer`, `CarHudExtras.kt`, `NavigationEngine`, `CarNavSync.kt`, `NavSessionInstrumentedTest`, `AppStorage`, `NavForegroundService`, `CarHud.kt`, `MapZ/app/NavSession.kt`, `.init`, `CarCornerRibbon.kt`, `SpeedFilter`, `CarBanner`, `FreeDriveInfo.kt`, `VoiceGuide`, `.pick`, `EtaTracker`, `OfflineMapsController`, `GmNavigationOverlay`, `.build`, `NavSafety.kt`, `MapMathTest`, `MapStyleTweaks`, `GeoPoint`, `AltitudeFilter`, `.collection`, `RouteApi`, `MapScreen`, `Ride`?**
  _High betweenness centrality (0.105) - this node is a cross-community bridge._
- **Are the 33 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 33 INFERRED edges - model-reasoned connections that need verification._
- **What connects `OFF`, `NORTH_UP`, `HEADING` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07188160676532769 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `MapZ/app/MapScreen.kt`, `CockpitGhostButton`, `SunTimesTest`, `CarMapRenderer`, `DrawerItem`, `NavigationEngine`, `SmoothFollower`, `NetworkCallback`, `MapLayers`, `AppStorage`, `SearchScreen`, `FollowMode`, `userErrorText`, `MapZ/app/Features.kt`, `.build`, `PanelField`, `.onCreate`, `Test`, `NavSession`, `CarCornerRibbon.kt`, `motonav/app/Cockpit.kt`, `SpeedCamera`, `FreeDriveInfo.kt`, `GmNavigationOverlay`, `OfflineMapsController`, `MapZ/app/MapMath.kt`, `CameraPlacementTest`, `.build`, `FollowerMath`, `.parse`, `MapMathTest`, `Composable`, `GeoPoint`, `GeoPoint`, `MapStyleTweaks`, `Place`, `NavExtras.kt`, `.collection`, `abs`?**
  _High betweenness centrality (0.100) - this node is a cross-community bridge._
- **Are the 6 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 6 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.04144736842105263 - nodes in this community are weakly interconnected._