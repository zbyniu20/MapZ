# Graph Report - MapZ  (2026-12-16)

## Corpus Check
- 208 files · ~254,685 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 41 file(s) not represented in the graph (top: .xml 22, .ttf 10, .properties 3)

## Summary
- 4047 nodes · 10781 edges · 569 communities (90 shown, 479 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 947 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `d79c413a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- MapZ/app/MotoCarApp.kt
- MapZ/app/NavigationEngine.kt
- CameraGeometryTest
- CockpitGhostButton
- Review Focus
- CarMapRenderer
- NavSession
- motonav/app/MapDrawer.kt
- NavSessionInstrumentedTest
- NavigationEngine
- MapZ/app/Extras.kt
- GmNavigationOverlay
- .build
- AppStorage
- SpeechQueue
- NavForegroundService
- AltitudeFilter
- Architecture Overview (CLAUDE.md)
- AppStorage
- SearchScreen
- CarHud.kt
- userErrorText
- MapMathTest
- GmNav (default nav skin)
- Intent
- .build
- Test
- NavExtras
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- .start
- Composable
- .zone
- PanelPrefsTest
- CarNavSync.kt
- Build & Test Guidance
- RouteResult
- ExampleInstrumentedTest.kt
- steps
- FreeDriveInfo.kt
- MapZ/app/GmNav.kt
- CameraPlacementTest
- MapZ/app/Features.kt
- FollowerMath
- .finishedNearDestination
- .select
- motonav/app/OfflineMaps.kt
- Screen
- CarLogicTest
- NavSession
- LaneHintTest
- .item
- point
- .remember
- AppIcon
- NavForegroundService
- MainActivity
- CameraLogicTest
- MotoCarSession
- .carNight
- CarMapRenderer
- OfflineMapsController
- MapZ/app/MotoTheme.kt
- GeoPoint
- SpeedFilter
- GmNavigationOverlay
- RoadPlaqueView
- .item
- MapZ/app/Features.kt
- OffRouteDetectorTest
- CarTopCard
- VoiceGuide
- GeoPoint
- Test
- CurveProfile
- MapDrawerContent
- PhoneZoom
- CockpitMarker
- .compact
- .search
- SmoothFollower
- GlassStyle.kt
- MapZ/app/MainActivity.kt
- Styl „Szkło” (trzeci styl graficzny): lista dla kontynuującego (wersja 3)
- CarHazardPill
- MapScreen
- Ride
- Roundabout
- TripProgress
- PressScaleNode
- Test
- suggestFastestForRain
- RouteGradient
- RouteApi
- Composable
- CockpitManeuverIcons
- MapZ/app/NavText.kt
- MapZ/app/MapMath.kt
- FastestRulesTest
- Paint
- ChamferDrawable
- .createMap
- RouteGradient
- MapZ/app/NavForegroundService.kt
- LaneView
- FuelStation
- MapStyleTweaks
- Composable
- CarBanner
- CurveStrip
- .update
- NavView
- motonav/app/Features.kt
- FollowMode
- Gpx
- MapZ/app/Cockpit.kt
- .collection
- Screen
- Test
- FailureKind
- README.md
- CarMapRecoveryTest.kt
- PressScaleNode
- ManeuverIcons
- GeoTarget
- MapZ/app/OfflineMaps.kt
- OfflineRegionObserver
- .onCreate
- AppIcon
- Key
- .parse
- RouteSlices
- MapLibreMap
- GeoPoint
- AppSettings
- MapStyleTweaks
- motonav/app/MapMath.kt
- GeoPoint
- SearchPurpose
- .setOnline
- .onLoaded
- SearchPurpose
- OfflineRegionDeleteCallback
- MapScreen
- SearchCallback
- motonav/app/MapDialogs.kt
- OfflineRegionDeleteCallback
- CockpitManeuverIcon

## God Nodes (most connected - your core abstractions)
1. `NavSession` - 133 edges
2. `CarMapRenderer` - 118 edges
3. `GeoPoint` - 108 edges
4. `NavSession` - 71 edges
5. `GeoPoint` - 69 edges
6. `RouteResult` - 69 edges
7. `MapScreen()` - 68 edges
8. `NavigationEngine` - 63 edges
9. `MapScreen()` - 61 edges
10. `RouteResult` - 53 edges

## Surprising Connections (you probably didn't know these)
- `Warstwa inteligentna (po stylu, osobne segmenty)` --references--> `CornerAheadTest`  [INFERRED]
  docs/styl-szklo/INSTRUKCJA.md → app/src/test/java/com/MapZ/app/CornerAheadTest.kt
- `Gdzie czego szukać` --references--> `SkipStopChip()`  [INFERRED]
  docs/styl-szklo/STAN_PRAC.md → app/src/main/java/com/MapZ/app/NavExtras.kt
- `Segment 8: Android Auto` --references--> `CarTopCard`  [INFERRED]
  docs/styl-szklo/INSTRUKCJA.md → app/src/main/java/com/MapZ/app/CarHud.kt
- `Segment 4: telefon w pionie (`GmNav.kt`)` --references--> `CornerAhead`  [INFERRED]
  docs/styl-szklo/INSTRUKCJA.md → app/src/main/java/com/MapZ/app/CornerAhead.kt
- `Tokeny i kształty` --references--> `cockpitRoundShape()`  [INFERRED]
  docs/styl-szklo/INSTRUKCJA.md → app/src/main/java/com/MapZ/app/MotoTheme.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (569 total, 479 thin omitted)

### Community 0 - "MapZ/app/MotoCarApp.kt"
Cohesion: 0.07
Nodes (7): carDistance(), CarIcons, MotoCarAppService, carDistance(), CarIcons, distanceText(), durationDistanceText()

### Community 2 - "CameraGeometryTest"
Cohesion: 0.27
Nodes (3): CameraGeometry, Nearest, CameraGeometryTest

### Community 4 - "CockpitGhostButton"
Cohesion: 0.15
Nodes (21): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+13 more)

### Community 5 - "Review Focus"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

### Community 7 - "NavSession"
Cohesion: 0.07
Nodes (6): CurveSeries, TrafficIncident, AnnouncementPlanner, AltOffer, NavSession, State

### Community 8 - "motonav/app/MapDrawer.kt"
Cohesion: 0.11
Nodes (6): enterMotion(), MotionTokens, CockpitManeuverIcon(), enterMotion(), rememberInBackground(), SplashIntro()

### Community 10 - "NavigationEngine"
Cohesion: 0.12
Nodes (4): Curve, NavigationEngine, routeOverlapShare(), NavigationEngineTest

### Community 12 - "MapZ/app/Extras.kt"
Cohesion: 0.06
Nodes (19): curveSummaryShort(), curveSummaryText(), geometryOnRoute(), WeatherPoint, WeatherService, CurveSummaryTextTest, CameraKind, FIXED (+11 more)

### Community 13 - "GmNavigationOverlay"
Cohesion: 0.16
Nodes (26): glassElevation(), GlassTextShadowScope(), panelColor(), AltitudeChip(), CockpitTurnCard(), GlassPortraitBottom(), GlassTripCapsule(), GmColors (+18 more)

### Community 14 - ".build"
Cohesion: 0.20
Nodes (9): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit(), NavCarScreen (+1 more)

### Community 16 - "AppStorage"
Cohesion: 0.07
Nodes (13): RoutePoi, RoutePoiSearch, decodePlace(), decodeWaypoint(), encodePlace(), encodeWaypoint(), routeKey(), AppStorage (+5 more)

### Community 17 - "SpeechQueue"
Cohesion: 0.14
Nodes (7): Item, Offer, DROPPED, INTERRUPT, QUEUED, SpeechQueue, SpeechQueueTest

### Community 19 - "AltitudeFilter"
Cohesion: 0.23
Nodes (3): AltitudeFilter, pressureAltitudeM(), AltitudeFilterTest

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "AppStorage"
Cohesion: 0.16
Nodes (5): AppSettings, AppStorage, Place, SavedRoute, Waypoint

### Community 22 - "SearchScreen"
Cohesion: 0.15
Nodes (27): durationDistanceText(), OfflineMapsScreen(), OfflineOption(), CardRow(), EmptyInfo(), formatDuration(), formatKm(), itemsUnique() (+19 more)

### Community 25 - "CarHud.kt"
Cohesion: 0.11
Nodes (17): argb(), CarCurveCard, CarDims, carFont(), CarIdlePanel, CarPalette, carPanel(), carPanelBackground() (+9 more)

### Community 26 - "userErrorText"
Cohesion: 0.05
Nodes (18): acceptsResultFor(), crashSafeScope(), needsHideSchedule(), resumeStampStale(), shouldCancelRerouteWhenOffline(), withoutRouteExtras(), writeTextAtomically(), await() (+10 more)

### Community 28 - "MapMathTest"
Cohesion: 0.05
Nodes (22): beaconDistanceRounded(), beaconDistanceText(), beaconStreetOf(), CarAlertPicker, InstructionParts, parseInstruction(), rampKind(), splitInstruction() (+14 more)

### Community 33 - "GmNav (default nav skin)"
Cohesion: 0.25
Nodes (7): ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 36 - ".build"
Cohesion: 0.13
Nodes (17): CarDestinationScreen, CarDiagnosticsScreen, CarFavoritesScreen, CarFuelScreen, CarLoopScreen, CarPoiCategoryScreen, CarPoiResultsScreen, CarRecentRoutesScreen (+9 more)

### Community 38 - "Test"
Cohesion: 0.10
Nodes (8): CarCornerRibbon, CornerSlot, Corner, CornerAhead, Run, SignedCurvePoint, CornerAheadTest, Segment 4: telefon w pionie (`GmNav.kt`)

### Community 39 - "NavExtras"
Cohesion: 0.16
Nodes (11): EdgeState, NO_GPS, NO_NET, REROUTING, EdgeStateGlyph(), NavExtras, NavStatusBanners(), NorthToggleButton() (+3 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 44 - "Composable"
Cohesion: 0.17
Nodes (11): CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+3 more)

### Community 45 - ".zone"
Cohesion: 0.18
Nodes (7): SpeedZone, NONE, OK, OVER, WARN, SpeedZones, SpeedZoneTest

### Community 47 - "PanelPrefsTest"
Cohesion: 0.12
Nodes (9): PanelField, BATTERY, CLOCK, GPS, TRIP, PanelInfo, PanelPrefs, PanelPrefsLogic (+1 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 56 - "RouteResult"
Cohesion: 0.13
Nodes (6): AltOffer, Prepared, Remapped, State, TripSummary, Utterance

### Community 60 - "steps"
Cohesion: 0.11
Nodes (18): runs-on, steps, jobs, build, name, on, pull_request, push (+10 more)

### Community 74 - "FreeDriveInfo.kt"
Cohesion: 0.14
Nodes (9): FreeDriveLimitSource, PlaceCandidate, RoadCandidate, RoadPicker, trailGpx(), readFreeDriveMap(), FreeDriveLimitSign(), FreeDrivePanel() (+1 more)

### Community 77 - "MapZ/app/GmNav.kt"
Cohesion: 0.14
Nodes (6): CurveLayout, ClassicColors, CockpitStartButton(), normalizeShape(), ShapeNorm, SpeedGauge()

### Community 80 - "CameraPlacementTest"
Cohesion: 0.21
Nodes (3): Box, CameraPlacement, CameraPlacementTest

### Community 82 - "MapZ/app/Features.kt"
Cohesion: 0.16
Nodes (13): climbOf(), Curviness, curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass(), overpassFast() (+5 more)

### Community 85 - ".select"
Cohesion: 0.22
Nodes (7): Osm, RoadHazard, RoadHazardKind, LEVEL_CROSSING, SCHOOL, RoadHazardSearch, RoadHazardsTest

### Community 88 - "motonav/app/OfflineMaps.kt"
Cohesion: 0.13
Nodes (6): OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 90 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 91 - "CarLogicTest"
Cohesion: 0.09
Nodes (7): CarManeuverMap, CarNight, CarStatusPicker, FrameMotionGate, MessageFader, TripUpdateGate, CarLogicTest

### Community 93 - "LaneHintTest"
Cohesion: 0.23
Nodes (4): Lane, laneHint(), laneHintOrAny(), LaneHintTest

### Community 94 - ".item"
Cohesion: 0.29
Nodes (17): EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen(), RoundIcon() (+9 more)

### Community 96 - ".remember"
Cohesion: 0.26
Nodes (3): Cache, CameraSearch, Result

### Community 101 - "MotoCarSession"
Cohesion: 0.15
Nodes (3): MotoCarAppService, MotoCarSession, DefaultLifecycleObserver

### Community 109 - "OfflineMapsController"
Cohesion: 0.19
Nodes (3): Group, Job, OfflineMapsController

### Community 196 - "MapZ/app/MotoTheme.kt"
Cohesion: 0.08
Nodes (18): amberScheme(), ChamferShape, Cockpit, CockpitPalette, cockpitPanelShape(), CockpitShape, cockpitTypography(), glassScheme() (+10 more)

### Community 197 - "GeoPoint"
Cohesion: 0.14
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 199 - "GmNavigationOverlay"
Cohesion: 0.10
Nodes (31): turnSide(), NavFitText(), numberWithUnit(), ClassicManeuverCard(), ClassicNavigationOverlay(), CurvePoint, CurveStrip(), RecSpeedBadge() (+23 more)

### Community 201 - "RoadPlaqueView"
Cohesion: 0.12
Nodes (14): RoadPlaqueView, RoadPlaque(), RoadRef, RoadRefInfo, RoadRefKind, EURO, MOTORWAY, NATIONAL (+6 more)

### Community 204 - "MapZ/app/Features.kt"
Cohesion: 0.13
Nodes (14): PinnedPoi, PoiCategory, ATM, CAFE, FOOD, FUEL, GARAGE, LODGING (+6 more)

### Community 207 - "VoiceGuide"
Cohesion: 0.06
Nodes (5): SpeechOut, VoiceGuide, UtteranceProgressListener, VoiceGuide, UtteranceProgressListener

### Community 208 - "GeoPoint"
Cohesion: 0.10
Nodes (9): curvySegments(), Cache, CurveProfile, FuelSearch, FuelStation, Curve, Geo, Match (+1 more)

### Community 209 - "Test"
Cohesion: 0.06
Nodes (8): EtaTracker, Gpx, SunTimes, ContrastTest, EtaTrackerTest, ExampleUnitTest, NavTuningArrivalTest, SunTimesTest

### Community 210 - "CurveProfile"
Cohesion: 0.29
Nodes (3): Cache, CurveProfile, SignedCache

### Community 211 - "MapDrawerContent"
Cohesion: 0.47
Nodes (3): DrawerItem(), MapDrawerContent(), MapZMark()

### Community 216 - "CockpitMarker"
Cohesion: 0.06
Nodes (10): CameraTile, CockpitMarker, CameraKind, FIXED, SECTION_END, SECTION_START, SpeedCamera, FuelTile (+2 more)

### Community 220 - "SmoothFollower"
Cohesion: 0.31
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 221 - "GlassStyle.kt"
Cohesion: 0.11
Nodes (15): glassHalo(), glassPlate(), glassShadow(), GlassTokens, PanelKind, Card, Pill, Sheet (+7 more)

### Community 223 - "Styl „Szkło” (trzeci styl graficzny): lista dla kontynuującego (wersja 3)"
Cohesion: 0.10
Nodes (19): CockpitMode, navTilt(), Czytelność (obowiązkowo), Hierarchia krycia, Kontekst, Poświata akcentu i zaciemnienie, Rozmycie tła: spike, nie obietnica, Segment 1: flaga stylu i ustawienia (+11 more)

### Community 224 - "CarHazardPill"
Cohesion: 0.21
Nodes (6): BadgeKind, CAMERA, DOT, WARNING, BadgeView, CarHazardPill

### Community 225 - "MapScreen"
Cohesion: 0.11
Nodes (34): CockpitCardRow(), Box, rememberInBackground(), simplifyShape(), BackButton(), CategoryChips(), dateText(), ElevationChart() (+26 more)

### Community 226 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

### Community 232 - "PressScaleNode"
Cohesion: 0.08
Nodes (21): AuroraShader, chamferPath(), cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine() (+13 more)

### Community 235 - "RouteGradient"
Cohesion: 0.08
Nodes (7): RouteGradient, FarRouteCtx, RouteNear, RouteNearTest, FollowFrame, FrameGate, SmoothFollower

### Community 243 - "RouteApi"
Cohesion: 0.10
Nodes (11): samplePointsAlong(), TrafficService, RouteResult, SpeedInterval, AvoidOptions, RouteApi, RouteServerException, ServerErrorKind (+3 more)

### Community 244 - "Composable"
Cohesion: 0.09
Nodes (21): DirectionsSheet(), DirectionsTop(), RecentTiles(), motionEnter(), motionExit(), arrivalClock(), BottomPanel(), BrowseTop() (+13 more)

### Community 246 - "CockpitManeuverIcons"
Cohesion: 0.28
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 252 - "MapZ/app/MapMath.kt"
Cohesion: 0.12
Nodes (5): MapLayers, MapHelpers, routeWidth(), ZoomHysteresis, Segment 6: znaczniki i kolory trasy

### Community 256 - "Paint"
Cohesion: 0.25
Nodes (3): CockpitManeuverIcons, Parsed, Shape

### Community 260 - ".createMap"
Cohesion: 0.13
Nodes (3): CarMapRecovery, carPixelRatioFor(), FreeDriveInfo

### Community 265 - "LaneView"
Cohesion: 0.13
Nodes (8): CarLaneRow, EdgeGlowView, LaneView, LimitSignView, drawLaneArrow(), Head, LaneArrowShape, Shape

### Community 267 - "MapStyleTweaks"
Cohesion: 0.31
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 268 - "Composable"
Cohesion: 0.11
Nodes (20): CockpitEmptyState(), CockpitSkeletonPanel(), CockpitSkeletonRows(), AltRouteCard(), BackButton(), CategoryChips(), dateText(), ElevationChart() (+12 more)

### Community 269 - "CarBanner"
Cohesion: 0.33
Nodes (6): CarStatusBanner, CarBanner, CarBannerKind, MESSAGE, NO_GPS, OFFLINE

### Community 272 - "CurveStrip"
Cohesion: 0.29
Nodes (4): CurveStrip(), normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 278 - "NavView"
Cohesion: 0.17
Nodes (8): CurvePoint, CurveSeries, TrafficIncident, NavProgress, NavView, Item, NdwHazards, RouteApiLogicTest

### Community 279 - "motonav/app/Features.kt"
Cohesion: 0.10
Nodes (17): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+9 more)

### Community 282 - "FollowMode"
Cohesion: 0.25
Nodes (4): FollowMode, HEADING, NORTH_UP, OFF

### Community 294 - "MapZ/app/Cockpit.kt"
Cohesion: 0.13
Nodes (9): curvyColor(), curvySegments(), rideCurveCount(), RideShare, simplifyShape(), curvyColor(), rideCurveCount(), rideCurviness() (+1 more)

### Community 297 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 298 - "Test"
Cohesion: 0.13
Nodes (3): CameraReturn, RouteCompare, ZoomFilter

### Community 299 - "FailureKind"
Cohesion: 0.29
Nodes (5): FailureKind, MONTHLY_CAP, NO_NETWORK, OTHER, SERVER_BUSY

### Community 341 - ".onCreate"
Cohesion: 0.20
Nodes (3): FileSourceCallback, SplashIntro(), FileSourceCallback

### Community 437 - "Key"
Cohesion: 0.24
Nodes (4): Key, RouteCalcCache, Key, RouteCalcCache

### Community 458 - "GeoPoint"
Cohesion: 0.16
Nodes (10): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch, GeoPoint (+2 more)

### Community 484 - "MapStyleTweaks"
Cohesion: 0.15
Nodes (4): logIgnored(), MapStyleTweaks, Palette, TrafficLayer

### Community 492 - "motonav/app/MapMath.kt"
Cohesion: 0.21
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 494 - "GeoPoint"
Cohesion: 0.10
Nodes (12): rideCurviness(), GeoUri, Geo, GeoPoint, Match, OffRouteDecision, NONE, REROUTE (+4 more)

### Community 501 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 526 - ".onLoaded"
Cohesion: 0.24
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 559 - "SearchPurpose"
Cohesion: 0.33
Nodes (6): SearchPurpose, ADD_STOP, DESTINATION, HOME, SET_POINT, WORK

### Community 570 - "MapScreen"
Cohesion: 0.09
Nodes (17): curvinessDots(), ManeuverCarpet, P, DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark(), FollowInputs (+9 more)

## Knowledge Gaps
- **118 isolated node(s):** `FUEL`, `FOOD`, `CAFE`, `MOTO_PARKING`, `GARAGE` (+113 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 842 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **479 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `NavSession` connect `NavSession` to `CarMapRenderer`, `MapZ/app/NavForegroundService.kt`, `LaneView`, `NavSessionInstrumentedTest`, `AppStorage`, `.update`, `NavForegroundService`, `AltitudeFilter`, `NavView`, `CarHud.kt`, `userErrorText`, `MapMathTest`, `Test`, `.start`, `CarNavSync.kt`, `RouteResult`, `MapScreen`, `MapZ/app/MotoTheme.kt`, `SpeedFilter`, `CarTopCard`, `VoiceGuide`, `Test`, `AppSettings`, `CarHazardPill`, `Ride`, `MapStyleTweaks`, `OfflineMapsController`, `GeoPoint`, `.setOnline`?**
  _High betweenness centrality (0.094) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `NavSession` (e.g. with `AltitudeFilter` and `EtaTracker`) actually correct?**
  _`NavSession` has 5 INFERRED edges - model-reasoned connections that need verification._
- **What connects `FUEL`, `FOOD`, `CAFE` to the rest of the system?**
  _118 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `MapZ/app/MotoCarApp.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.07200929152148665 - nodes in this community are weakly interconnected._
- **Why does `MapScreen()` connect `MapScreen` to `MapZ/app/MapScreen.kt`, `.createMap`, `CockpitGhostButton`, `GmNavigationOverlay`, `NavView`, `SearchScreen`, `FollowMode`, `userErrorText`, `MapMathTest`, `Test`, `MapZ/app/Cockpit.kt`, `NavExtras`, `.collection`, `Test`, `PanelPrefsTest`, `RouteSlices`, `GeoTarget`, `MapLibreMap`, `FreeDriveInfo.kt`, `CameraPlacementTest`, `Test`, `MapZ/app/Features.kt`, `FollowerMath`, `.onCreate`, `PhoneZoom`, `CockpitMarker`, `NavSession`, `Styl „Szkło” (trzeci styl graficzny): lista dla kontynuującego (wersja 3)`, `MapScreen`, `MapStyleTweaks`, `RouteGradient`, `Composable`, `.setOnline`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Are the 5 inferred relationships involving `CarMapRenderer` (e.g. with `BeaconPlacement` and `FrameMotionGate`) actually correct?**
  _`CarMapRenderer` has 5 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapZ/app/NavigationEngine.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.10756302521008404 - nodes in this community are weakly interconnected._