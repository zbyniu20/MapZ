# Graph Report - MapZ  (2026-12-13)

## Corpus Check
- 196 files · ~242,044 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 40 file(s) not represented in the graph (top: .xml 22, .ttf 9, .properties 3)

## Summary
- 3879 nodes · 10239 edges · 561 communities (92 shown, 469 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 723 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a4a3b5bf`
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
- MapZ/app/MapDrawer.kt
- NavSessionInstrumentedTest
- NavigationEngine
- RouteGradient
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
- MapScreen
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
- motonav/app/Extras.kt
- Test
- Composable
- GeoPoint
- motonav/app/Cockpit.kt
- AltitudeFilter
- CarMapRenderer
- NavExtras.kt
- CameraLogicTest
- GeoPoint
- GmNavigationOverlay
- RoadPlaqueView
- Paint
- MapZ/app/Features.kt
- FuelSearch
- NavForegroundService
- SpeechQueue
- NavigationEngine
- Instruction
- MapZ/app/Extras.kt
- .select
- motonav/app/MapMath.kt
- motonav/app/ManeuverIcons.kt
- CameraPlacementTest
- MapZ/app/SmoothFollower.kt
- Composable
- Box
- MapZ/app/MotoTheme.kt
- MapZ/app/MainActivity.kt
- .build
- Composable
- Composable
- Key
- remember
- BeaconPlacement
- TripProgress
- Gpx
- Test
- .parse
- SavedStateCodec.kt
- .duplicatesOf
- CurveProfile
- OffRouteDetectorTest
- MapZ/app/NavForegroundService.kt
- .start
- .onCreate
- FailureKind
- .remember
- SpeedCamera
- CockpitManeuverIcons
- LatLngBounds
- Roundabout
- FollowerMath
- CarHazardPill
- SpeedFilter
- FastestRulesTest
- MapZ/app/SmoothFollower.kt
- NavigationOverlay
- Test
- MapStyleTweaks
- ServerErrorKind
- RouteGradient
- TripSummaryCard
- Theme.kt
- .build
- FollowInputs
- CarTopCard
- MapZ/app/OfflineMaps.kt
- .item
- motonav/app/Features.kt
- OfflineRegionObserver
- FollowMode
- Gpx
- carFont
- .search
- Typeface
- README.md
- LaneView
- MapZ/app/MapDialogs.kt
- MapZ/app/Cockpit.kt
- Typeface
- .onLoaded
- .setOnline
- .pick
- motonav/app/OfflineMaps.kt
- GeoPoint
- SearchPurpose
- SearchPurpose
- GpxTest
- CarBanner
- CarMapRecoveryTest.kt
- MapZ/app/CockpitFx.kt
- CarTestModeTest.kt
- .build
- NavView
- MapStyleTweaks
- CarHudExtras.kt
- OfflineRegionDeleteCallback
- RouteResult
- ListOfflineRegionsCallback
- .collection
- OfflineRegionDeleteCallback
- MapZ/app/RouteApi.kt

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 136 edges
2. `CarMapRenderer` - 117 edges
3. `NavSession` - 71 edges
4. `GeoPoint` - 69 edges
5. `MapScreen()` - 62 edges
6. `MapScreen()` - 59 edges
7. `RouteResult` - 53 edges
8. `NavigationEngine` - 52 edges
9. `GeoPoint` - 47 edges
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

## Communities (561 total, 469 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.06
Nodes (8): carDistance(), CarIcons, durationDistanceText(), MotoCarAppService, carDistance(), distanceText(), MotoCarAppService, MotoCarSession

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "Composable"
Cohesion: 0.19
Nodes (14): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+6 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 6 - "CarMapRenderer"
Cohesion: 0.10
Nodes (4): CarMapRenderer, NightSignals, rampZoomCap(), roundaboutZoomCap()

### Community 7 - "NavSession"
Cohesion: 0.09
Nodes (4): AnnouncementPlanner, NavProgress, AltOffer, NavSession

### Community 8 - "MapZ/app/MapDrawer.kt"
Cohesion: 0.09
Nodes (10): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), SplashIntro(), CockpitManeuverIcon(), DrawerItem(), MapDrawerContent() (+2 more)

### Community 13 - ".nearRoute"
Cohesion: 0.33
Nodes (3): RoutePoi, RoutePoiSearch, RoutePoiSearchTest

### Community 14 - ".build"
Cohesion: 0.15
Nodes (11): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarIcons, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, SearchCallback (+3 more)

### Community 16 - "AppStorage"
Cohesion: 0.10
Nodes (10): PlaceSearch, placeKey(), routeKey(), ActiveNav, AppSettings, AppStorage, Place, SavedRoute (+2 more)

### Community 19 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.13
Nodes (7): RecentTiles(), PlaceSearch, AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "Composable"
Cohesion: 0.10
Nodes (29): AppIcon, CockpitManeuverIcon(), OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), formatDuration(), formatKm() (+21 more)

### Community 25 - "CarHud.kt"
Cohesion: 0.14
Nodes (11): argb(), CarCurveCard, CarDims, CarIdlePanel, CarPalette, carPanel(), CarTripPanel, rgb() (+3 more)

### Community 26 - "userErrorText"
Cohesion: 0.20
Nodes (5): TomTomSearch, looksTechnical(), TomTomHttpException, userErrorText(), UserErrorsTest

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 34 - "Intent"
Cohesion: 0.14
Nodes (3): CarNavigationSync, MotoCarSession, DefaultLifecycleObserver

### Community 36 - ".build"
Cohesion: 0.13
Nodes (16): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+8 more)

### Community 38 - "GeoPoint"
Cohesion: 0.08
Nodes (16): rideCurviness(), AnnouncementPlanner, Curve, Geo, GeoPoint, Match, NavProgress, OffRouteDecision (+8 more)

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
Cohesion: 0.13
Nodes (3): CameraReturn, PhoneZoom, ZoomFilter

### Community 48 - "MapScreen"
Cohesion: 0.15
Nodes (11): InstructionParts, parseInstruction(), splitInstruction(), FuelStopConfirmDialog(), RecordingDoneDialog(), MapScreen(), roadClassZoom(), variantLineColor() (+3 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "NavSession"
Cohesion: 0.08
Nodes (4): logIgnored(), NavSession, TripSummary, Utterance

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "FreeDriveInfo.kt"
Cohesion: 0.18
Nodes (7): PlaceCandidate, RoadCandidate, RoadPicker, readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel(), FreeDriveInfoTest

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.13
Nodes (10): CockpitStartButton(), CurveLayout, CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm, SpeedGauge(), ClassicColors (+2 more)

### Community 82 - "GmNavigationOverlay"
Cohesion: 0.17
Nodes (18): AltitudeChip(), CockpitTurnCard(), GmColors, GmNavigationOverlay(), GmOutlinedCircle(), GmPalette, GmRoundButton(), LandscapeCockpit() (+10 more)

### Community 85 - "NavSafetyTest"
Cohesion: 0.11
Nodes (9): acceptsResultFor(), crashSafeScope(), needsHideSchedule(), resumeStampStale(), shouldCancelRerouteWhenOffline(), withoutRouteExtras(), writeTextAtomically(), offlineDeleteMessage() (+1 more)

### Community 90 - "Screen"
Cohesion: 0.09
Nodes (22): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+14 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.11
Nodes (6): CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 94 - ".createMap"
Cohesion: 0.11
Nodes (3): CarMapRecovery, carPixelRatioFor(), FreeDriveInfo

### Community 95 - "MapZ/app/Net.kt"
Cohesion: 0.21
Nodes (3): await(), Callback, Net

### Community 96 - "motonav/app/Extras.kt"
Cohesion: 0.10
Nodes (14): CurveSeries, CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText() (+6 more)

### Community 98 - "Test"
Cohesion: 0.12
Nodes (7): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), laneJunctionZoom(), roadClassZoom(), MapMathTest

### Community 99 - "Composable"
Cohesion: 0.09
Nodes (25): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), AltRouteCard(), BackButton(), CategoryChips(), dateText(), drawLaneArrow() (+17 more)

### Community 101 - "motonav/app/Cockpit.kt"
Cohesion: 0.14
Nodes (3): curvyColor(), curvySegments(), MapLayers

### Community 102 - "AltitudeFilter"
Cohesion: 0.13
Nodes (4): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest, ContrastTest

### Community 109 - "NavExtras.kt"
Cohesion: 0.24
Nodes (10): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+2 more)

### Community 197 - "GeoPoint"
Cohesion: 0.10
Nodes (10): geometryOnRoute(), samplePointsAlong(), GeoPoint, Instruction, RouteResult, Sign, SpeedInterval, AvoidOptions (+2 more)

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.12
Nodes (26): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveStrip(), RecSpeedBadge(), Lane, AltRouteCard() (+18 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.12
Nodes (14): RoadPlaque(), SpeedSign(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL (+6 more)

### Community 202 - "Paint"
Cohesion: 0.06
Nodes (7): CockpitManeuverIcons, Parsed, Shape, CockpitMarker, FuelTile, RouteBubbles, CockpitMarker

### Community 204 - "MapZ/app/Features.kt"
Cohesion: 0.05
Nodes (34): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, Lane, LaneAssist, laneHint() (+26 more)

### Community 207 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 208 - "NavigationEngine"
Cohesion: 0.13
Nodes (6): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine

### Community 209 - "Instruction"
Cohesion: 0.26
Nodes (5): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), Instruction, BeaconTextTest

### Community 210 - "MapZ/app/Extras.kt"
Cohesion: 0.15
Nodes (7): FuelSearch, FuelStation, geometryOnRoute(), samplePointsAlong(), TrafficService, WeatherPoint, WeatherService

### Community 211 - ".select"
Cohesion: 0.14
Nodes (8): CurveSeries, Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 213 - "motonav/app/MapMath.kt"
Cohesion: 0.09
Nodes (6): MapHelpers, routeWidth(), ZoomHysteresis, MapHelpers, routeWidth(), ZoomHysteresis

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
Cohesion: 0.28
Nodes (3): Cache, CameraSearch, Result

### Community 221 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.10
Nodes (14): amberScheme(), ChamferShape, Cockpit, CockpitMode, CockpitPalette, cockpitPanelShape(), cockpitRoundShape(), CockpitShape (+6 more)

### Community 222 - "MapZ/app/MainActivity.kt"
Cohesion: 0.06
Nodes (6): MainActivity, FileSourceCallback, MainActivity, FileSourceCallback, MotoTheme(), SplashIntro()

### Community 224 - "Composable"
Cohesion: 0.16
Nodes (18): rideCurveCount(), rideCurviness(), RideShare, CockpitCardRow(), Curviness, BackButton(), dateText(), ElevationChart() (+10 more)

### Community 225 - "Composable"
Cohesion: 0.12
Nodes (18): CockpitStartButton(), PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, CategoryChips() (+10 more)

### Community 227 - "remember"
Cohesion: 0.16
Nodes (4): NavFitText(), numberWithUnit(), rememberInBackground(), rememberInBackground()

### Community 234 - ".parse"
Cohesion: 0.16
Nodes (4): GeoTarget, GeoUri, PendingGeo, GeoUriTest

### Community 235 - "SavedStateCodec.kt"
Cohesion: 0.24
Nodes (5): decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), SavedStateCodecTest

### Community 238 - "CurveProfile"
Cohesion: 0.36
Nodes (3): Cache, CurvePoint, CurveProfile

### Community 240 - "MapZ/app/NavForegroundService.kt"
Cohesion: 0.08
Nodes (4): CarAlert, CarHostAlerts, FreeDriveLimitSource, trailGpx()

### Community 241 - ".start"
Cohesion: 0.16
Nodes (3): AltOffer, Prepared, Remapped

### Community 243 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 244 - ".remember"
Cohesion: 0.11
Nodes (30): DirectionsSheet(), DirectionsTop(), Box, MapScreen(), MapUiState, KeepScreenOn(), rememberHourNow(), rememberMinuteNow() (+22 more)

### Community 245 - "SpeedCamera"
Cohesion: 0.24
Nodes (6): CameraTile, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 250 - "CarHazardPill"
Cohesion: 0.13
Nodes (8): carPanelBackground(), ChamferDrawable, BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 254 - "MapZ/app/SmoothFollower.kt"
Cohesion: 0.15
Nodes (4): navTilt(), FollowFrame, FrameGate, SmoothFollower

### Community 259 - "Test"
Cohesion: 0.13
Nodes (6): EtaTracker, curveSummaryShort(), curveSummaryText(), CurveSummaryTextTest, EtaTrackerTest, NavTuningArrivalTest

### Community 260 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 261 - "ServerErrorKind"
Cohesion: 0.40
Nodes (5): RouteServerException, ServerErrorKind, MONTHLY_CAP, RATE_LIMIT, UNAVAILABLE

### Community 264 - "RouteGradient"
Cohesion: 0.13
Nodes (4): RouteGradient, FarRouteCtx, RouteNear, RouteNearTest

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.09
Nodes (18): climbOf(), curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast() (+10 more)

### Community 282 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 291 - "carFont"
Cohesion: 0.25
Nodes (3): carFont(), CarStationPrompt, CarAltOfferCard

### Community 303 - "MapZ/app/MapDialogs.kt"
Cohesion: 0.46
Nodes (4): FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), ResumeNavigationDialog()

### Community 307 - "MapZ/app/Cockpit.kt"
Cohesion: 0.20
Nodes (5): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape()

### Community 331 - ".onLoaded"
Cohesion: 0.26
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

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
Cohesion: 0.09
Nodes (19): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+11 more)

### Community 484 - "MapStyleTweaks"
Cohesion: 0.22
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 485 - "CarHudExtras.kt"
Cohesion: 0.17
Nodes (4): CarLaneRow, EdgeGlowView, LimitSignView, RoadPlaqueView

### Community 493 - "RouteResult"
Cohesion: 0.22
Nodes (6): TrafficIncident, RouteResult, Item, NdwHazards, Key, RouteCalcCache

## Knowledge Gaps
- **115 isolated node(s):** `NO_GPS`, `NO_NET`, `REROUTING`, `EURO`, `MOTORWAY` (+110 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 809 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **469 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `Test`, `CarMapRenderer`, `NavSessionInstrumentedTest`, `.build`, `AppStorage`, `VoiceGuide`, `CarMapRenderer`, `carFont`, `GeoPoint`, `GeoPoint`, `.update`, `.setOnline`, `.pick`, `Instruction`, `OfflineMapsController`, `NavSafetyTest`, `.build`, `MapZ/app/MotoTheme.kt`, `NavView`, `CarHudExtras.kt`, `AltitudeFilter`, `.onFix`, `.parse`, `MapZ/app/NavForegroundService.kt`, `.start`, `CarHazardPill`, `SpeedFilter`?**
  _High betweenness centrality (0.101) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `NO_GPS`, `NO_NET`, `REROUTING` to the rest of the system?**
  _115 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05565638233514821 - nodes in this community are weakly interconnected._
- **Why does `CarMapRenderer` connect `CarMapRenderer` to `MapZ/app/MotoCarApp.kt`, `AppStorage`, `MapZ/app/MapLayers.kt`, `CarTopCard`, `CarHud.kt`, `CarMapRenderer`, `Intent`, `carFont`, `.build`, `NavSession`, `CarBanner`, `MapLibreMap`, `Instruction`, `MapZ/app/Extras.kt`, `CarLogicTest`, `.build`, `.createMap`, `BeaconPlacement`, `CarHudExtras.kt`, `GeoPoint`, `MapZ/app/NavForegroundService.kt`, `SpeedCamera`, `CarHazardPill`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05200341005967604 - nodes in this community are weakly interconnected._