# Graph Report - MapZ  (2026-11-17)

## Corpus Check
- 69 files · ~92,305 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 39 file(s) not represented in the graph (top: .xml 22, .ttf 7, .properties 3)
- WARNING: 39 of 124 files seen (31%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1443 nodes · 4089 edges · 80 communities (31 shown, 49 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 410 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `fe192a1c`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- NavSession
- Composable
- Compose Map Screen
- MainActivity
- Classic Maneuver Overlay
- .remember
- App Storage & Settings
- CarMapRenderer
- OfflineMapsController
- NavigationEngine
- SmoothFollower.kt
- Android Auto App
- CockpitFx.kt
- NavText.kt
- MapMath.kt
- NavForegroundService.kt
- Extras.kt
- MapMathTest
- Voice Guidance
- Architecture Overview (CLAUDE.md)
- MapScreenEffects.kt
- GmNav.kt
- Traffic Service & Style Tweaks
- PoiPanel
- Car Screens
- .remember
- RouteApi
- CockpitManeuverIcons
- DrawerItem
- PoiCategory
- Composable
- Features.kt
- RouteGradient
- MotoTheme.kt
- Screen Navigation Enum
- TomTomSearch.kt
- Place
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- CockpitFx.kt
- Car Nav Screen & Icons
- Theme.kt
- Car Screen Lifecycle
- Car App Service
- Car Search Screen
- Unit Tests
- Build & Test Guidance
- Gpx
- FuelStation
- Ride
- .build
- .addAppLayers
- .onCreate
- Net.kt
- CockpitEmptyState
- NetworkCallback
- .parse

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 113 edges
2. `GeoPoint` - 79 edges
3. `NavSession` - 75 edges
4. `RouteResult` - 59 edges
5. `NavigationEngine` - 54 edges
6. `Box` - 48 edges
7. `Place` - 43 edges
8. `CarMapRenderer` - 43 edges
9. `AppStorage` - 42 edges
10. `NavigationEngineTest` - 34 edges

## Surprising Connections (you probably didn't know these)
- `Kamera i wysokość` --references--> `Box`  [INFERRED]
  docs/superpowers/specs/2026-11-16-licznik-tarcza-design.md → app/src/main/java/com/motonav/app/Extras.kt
- `Układ (pion)` --references--> `Box`  [INFERRED]
  docs/superpowers/specs/2026-11-16-licznik-tarcza-design.md → app/src/main/java/com/motonav/app/Extras.kt
- `Licznik „Tarcza” Implementation Plan` --references--> `Cockpit`  [INFERRED]
  docs/superpowers/plans/2026-11-16-licznik-tarcza.md → app/src/main/java/com/motonav/app/MotoTheme.kt
- `Licznik „Tarcza” Implementation Plan` --references--> `Box`  [INFERRED]
  docs/superpowers/plans/2026-11-16-licznik-tarcza.md → app/src/main/java/com/motonav/app/Extras.kt
- `Task 2: Tarcza i nowy układ panelu (pion)` --references--> `Box`  [INFERRED]
  docs/superpowers/plans/2026-11-16-licznik-tarcza.md → app/src/main/java/com/motonav/app/Extras.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (80 total, 49 thin omitted)

### Community 0 - "NavSession"
Cohesion: 0.06
Nodes (5): ExampleInstrumentedTest, NavSessionInstrumentedTest, TrafficIncident, AltOffer, NavSession

### Community 1 - "Composable"
Cohesion: 0.24
Nodes (16): Box, simplifyShape(), AltRouteCard(), BackButton(), dateText(), ElevationChart(), FeatureAccentButton(), FeatureTextButton() (+8 more)

### Community 5 - "Classic Maneuver Overlay"
Cohesion: 0.15
Nodes (26): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), Lane, AltitudeChip() (+18 more)

### Community 6 - ".remember"
Cohesion: 0.19
Nodes (21): CategoryChips(), LibraryScreen(), MapScreen(), durationDistanceText(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton() (+13 more)

### Community 7 - "App Storage & Settings"
Cohesion: 0.19
Nodes (4): AppSettings, AppStorage, SavedRoute, Waypoint

### Community 9 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 10 - "NavigationEngine"
Cohesion: 0.09
Nodes (8): Cache, CurveProfile, Curve, Geo, Match, NavigationEngine, Sign, NavigationEngineTest

### Community 11 - "SmoothFollower.kt"
Cohesion: 0.07
Nodes (6): AppIcon, ManeuverIcons, FollowFrame, FrameGate, navTilt(), SmoothFollower

### Community 13 - "CockpitFx.kt"
Cohesion: 0.15
Nodes (12): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing() (+4 more)

### Community 15 - "MapMath.kt"
Cohesion: 0.11
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 17 - "Extras.kt"
Cohesion: 0.10
Nodes (8): CameraKind, FIXED, SECTION_END, SECTION_START, curveSummaryShort(), fuelErrorText(), WeatherPoint, WeatherService

### Community 18 - "MapMathTest"
Cohesion: 0.08
Nodes (10): InstructionParts, parseInstruction(), rampKind(), splitInstruction(), googleStyleZoom(), visibleAheadTargetM(), zoomToShowAhead(), AnnouncementPlanner (+2 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "MapScreenEffects.kt"
Cohesion: 0.24
Nodes (4): KeepScreenOn(), rememberHourNow(), RequestStartupPermissions(), roadClassZoom()

### Community 22 - "GmNav.kt"
Cohesion: 0.09
Nodes (6): ClassicColors, CurveLayout, normalizeShape(), RecSpeedBadge(), ShapeNorm, SpeedGauge()

### Community 23 - "Traffic Service & Style Tweaks"
Cohesion: 0.24
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 24 - "PoiPanel"
Cohesion: 0.15
Nodes (20): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+12 more)

### Community 26 - "Car Screens"
Cohesion: 0.24
Nodes (8): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, distanceText(), listLimit(), SafeScreen

### Community 27 - ".remember"
Cohesion: 0.30
Nodes (4): Cache, CameraSearch, Result, SpeedCamera

### Community 28 - "RouteApi"
Cohesion: 0.18
Nodes (8): geometryOnRoute(), samplePointsAlong(), GeoPoint, Instruction, RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.05
Nodes (14): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare, CockpitManeuverIcon(), CockpitManeuverIcons, Parsed (+6 more)

### Community 31 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 32 - "PoiCategory"
Cohesion: 0.18
Nodes (7): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch

### Community 33 - "Composable"
Cohesion: 0.18
Nodes (26): CardRow(), EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen() (+18 more)

### Community 34 - "Features.kt"
Cohesion: 0.11
Nodes (14): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+6 more)

### Community 36 - "MotoTheme.kt"
Cohesion: 0.16
Nodes (6): Cockpit, CockpitMode, CockpitPalette, CockpitShape, MotoTheme(), ThemeState

### Community 37 - "Screen Navigation Enum"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 40 - "Licznik „Tarcza” (dolny panel nawigacji, pion)"
Cohesion: 0.20
Nodes (9): Cele, Kamera i wysokość, Licznik „Tarcza” (dolny panel nawigacji, pion), Moje decyzje (do sprawdzenia), Nie-cele i anty-cele, Po co, Podejścia, które rozważyłem, Test (+1 more)

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 61 - "Gpx"
Cohesion: 0.14
Nodes (8): Gpx, ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 63 - "Ride"
Cohesion: 0.42
Nodes (3): Ride, RidePoint, RideStore

## Knowledge Gaps
- **44 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+39 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 293 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **49 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `.remember` to `NavSession`, `Composable`, `Compose Map Screen`, `Classic Maneuver Overlay`, `App Storage & Settings`, `OfflineMapsController`, `NavigationEngine`, `SmoothFollower.kt`, `MapMath.kt`, `Extras.kt`, `MapMathTest`, `MapScreenEffects.kt`, `Traffic Service & Style Tweaks`, `PoiPanel`, `RouteApi`, `MapLayers.kt`, `CockpitManeuverIcons`, `DrawerItem`, `PoiCategory`, `Composable`, `Features.kt`, `RouteGradient`, `Place`, `Gpx`, `Ride`, `.build`, `.addAppLayers`, `.onCreate`, `NetworkCallback`?**
  _High betweenness centrality (0.239) - this node is a cross-community bridge._
- **Are the 59 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `curvyColor()`) actually correct?**
  _`MapScreen()` has 59 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _44 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `NavSession` be split into smaller, more focused modules?**
  _Cohesion score 0.05913978494623656 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `RouteApi` to `NavSession`, `Composable`, `Classic Maneuver Overlay`, `.remember`, `App Storage & Settings`, `CarMapRenderer`, `NavigationEngine`, `SmoothFollower.kt`, `MapMath.kt`, `GmNav.kt`, `PoiPanel`, `.remember`, `CockpitManeuverIcons`, `PoiCategory`, `Composable`, `Features.kt`, `TomTomSearch.kt`, `Place`, `Gpx`, `FuelStation`, `.build`, `.parse`?**
  _High betweenness centrality (0.108) - this node is a cross-community bridge._
- **Are the 7 inferred relationships involving `GeoPoint` (e.g. with `.addStop_recalculatesRouteViaServer()` and `.p()`) actually correct?**
  _`GeoPoint` has 7 INFERRED edges - model-reasoned connections that need verification._
- **Should `Overlays.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.055051421657592255 - nodes in this community are weakly interconnected._