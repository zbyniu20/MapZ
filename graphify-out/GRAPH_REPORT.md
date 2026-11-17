# Graph Report - MapZ  (2026-11-17)

## Corpus Check
- 65 files · ~89,589 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 39 file(s) not represented in the graph (top: .xml 22, .ttf 7, .properties 3)
- WARNING: 39 of 120 files seen (32%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1334 nodes · 3709 edges · 79 communities (31 shown, 48 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 339 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `82595a74`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- .update
- Composable
- Compose Map Screen
- MainActivity
- Classic Maneuver Overlay
- .remember
- App Storage & Settings
- CarMapRenderer
- OfflineMapsController
- NavigationEngine
- SmoothFollower
- Android Auto App
- CockpitFx.kt
- NavText.kt
- MapMath.kt
- NavForegroundService
- Extras.kt
- NavigationEngine.kt
- Voice Guidance
- Architecture Overview (CLAUDE.md)
- MapScreenEffects.kt
- GmNav.kt
- Traffic Service & Style Tweaks
- PoiPanel
- NavSession
- Car Screens
- .remember
- RouteApi
- MapLayers.kt
- CockpitManeuverIcons
- DrawerItem
- PoiCategory
- Composable
- Features.kt
- RouteGradient
- .build
- Screen Navigation Enum
- TomTomSearch.kt
- Licznik „Tarcza” (dolny panel nawigacji, pion)
- SmoothFollower.kt
- CockpitFx.kt
- Car Nav Screen & Icons
- Instrumented Tests
- Car Screen Lifecycle
- Car App Service
- Car Search Screen
- Unit Tests
- Build & Test Guidance
- Gpx
- AppIcon
- Ride
- .build
- .addAppLayers
- Licznik „Tarcza” Implementation Plan
- Net.kt
- CurveStrip
- NetworkCallback
- ManeuverIcons
- CockpitManeuverIcon

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 114 edges
2. `NavSession` - 75 edges
3. `GeoPoint` - 73 edges
4. `RouteResult` - 55 edges
5. `Box` - 48 edges
6. `Place` - 43 edges
7. `CarMapRenderer` - 43 edges
8. `AppStorage` - 42 edges
9. `NavigationEngine` - 32 edges
10. `RouteApi` - 29 edges

## Surprising Connections (you probably didn't know these)
- `Task 1: Parametry tachometru` --references--> `CockpitSpeedGauge()`  [INFERRED]
  docs/superpowers/plans/2026-11-16-licznik-tarcza.md → app/src/main/java/com/motonav/app/CockpitFx.kt
- `Global Constraints` --references--> `LandscapeCockpit()`  [INFERRED]
  docs/superpowers/plans/2026-11-16-licznik-tarcza.md → app/src/main/java/com/motonav/app/GmNav.kt
- `Układ (pion)` --references--> `Box`  [INFERRED]
  docs/superpowers/specs/2026-11-16-licznik-tarcza-design.md → app/src/main/java/com/motonav/app/Extras.kt
- `Kamera i wysokość` --references--> `Box`  [INFERRED]
  docs/superpowers/specs/2026-11-16-licznik-tarcza-design.md → app/src/main/java/com/motonav/app/Extras.kt
- `Task 2: Tarcza i nowy układ panelu (pion)` --references--> `cockpitShadow()`  [INFERRED]
  docs/superpowers/plans/2026-11-16-licznik-tarcza.md → app/src/main/java/com/motonav/app/CockpitFx.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (79 total, 48 thin omitted)

### Community 0 - ".update"
Cohesion: 0.15
Nodes (3): TrafficIncident, AnnouncementPlanner, AltOffer

### Community 1 - "Composable"
Cohesion: 0.19
Nodes (17): CockpitCardRow(), simplifyShape(), AltRouteCard(), BackButton(), CategoryChips(), dateText(), ElevationChart(), FeatureAccentButton() (+9 more)

### Community 5 - "Classic Maneuver Overlay"
Cohesion: 0.12
Nodes (31): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, Lane, LaneRow(), AltitudeChip() (+23 more)

### Community 6 - ".remember"
Cohesion: 0.14
Nodes (22): CockpitStartButton(), CockpitDialog(), CockpitGhostButton(), SaveRouteDialog(), FuelStopConfirmDialog(), RecordingDoneDialog(), RecordingStat(), BottomPanel() (+14 more)

### Community 7 - "App Storage & Settings"
Cohesion: 0.13
Nodes (6): AppSettings, AppStorage, Place, SavedRoute, Waypoint, CombinedSearch

### Community 9 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 10 - "NavigationEngine"
Cohesion: 0.14
Nodes (6): FuelSearch, FuelStation, Curve, Geo, Match, NavigationEngine

### Community 11 - "SmoothFollower"
Cohesion: 0.28
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 13 - "CockpitFx.kt"
Cohesion: 0.20
Nodes (8): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing()

### Community 15 - "MapMath.kt"
Cohesion: 0.11
Nodes (6): googleStyleZoom(), MapHelpers, routeWidth(), ZoomHysteresis, MapScreen(), RequestStartupPermissions()

### Community 16 - "NavForegroundService"
Cohesion: 0.05
Nodes (8): Cockpit, CockpitMode, CockpitPalette, CockpitShape, MotoTheme(), ThemeState, NavForegroundService, MotoNavTheme()

### Community 17 - "Extras.kt"
Cohesion: 0.08
Nodes (11): CameraKind, FIXED, SECTION_END, SECTION_START, curveSummaryShort(), fuelErrorText(), geometryOnRoute(), samplePointsAlong() (+3 more)

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "MapScreenEffects.kt"
Cohesion: 0.12
Nodes (3): KeepScreenOn(), rememberHourNow(), roadClassZoom()

### Community 22 - "GmNav.kt"
Cohesion: 0.15
Nodes (4): ClassicColors, CurveLayout, normalizeShape(), ShapeNorm

### Community 23 - "Traffic Service & Style Tweaks"
Cohesion: 0.21
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 24 - "PoiPanel"
Cohesion: 0.27
Nodes (11): CockpitBadge(), CockpitDivider(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel(), CockpitSlider(), CockpitSwitchRow(), CockpitTextField() (+3 more)

### Community 26 - "Car Screens"
Cohesion: 0.24
Nodes (10): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, distanceText(), listLimit() (+2 more)

### Community 27 - ".remember"
Cohesion: 0.25
Nodes (6): Box, Cache, CameraSearch, Result, SpeedCamera, SplashIntro()

### Community 28 - "RouteApi"
Cohesion: 0.17
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.06
Nodes (13): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare, CockpitManeuverIcons, Parsed, Shape (+5 more)

### Community 31 - "DrawerItem"
Cohesion: 0.43
Nodes (4): DrawerItem(), DrawerSection(), MapDrawerContent(), MapZMark()

### Community 32 - "PoiCategory"
Cohesion: 0.17
Nodes (8): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch, GeoPoint

### Community 33 - "Composable"
Cohesion: 0.14
Nodes (29): CockpitEmptyState(), CockpitSkeletonRows(), CardRow(), EmptyInfo(), formatKm(), OfflineMapsScreen(), OfflineOption(), PlaceRow() (+21 more)

### Community 34 - "Features.kt"
Cohesion: 0.13
Nodes (14): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+6 more)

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

### Community 68 - "Licznik „Tarcza” Implementation Plan"
Cohesion: 0.29
Nodes (6): Global Constraints, Licznik „Tarcza” Implementation Plan, Review Focus, Task 1: Parametry tachometru, Task 2: Tarcza i nowy układ panelu (pion), Task 3: Stroić i przejść stany na telefonie

## Knowledge Gaps
- **44 isolated node(s):** `FUEL`, `FOOD`, `CAFE`, `MOTO_PARKING`, `GARAGE` (+39 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 292 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **48 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapMath.kt` to `.update`, `Composable`, `Compose Map Screen`, `MainActivity`, `Classic Maneuver Overlay`, `.remember`, `App Storage & Settings`, `OfflineMapsController`, `NavigationEngine`, `SmoothFollower`, `Extras.kt`, `MapScreenEffects.kt`, `Traffic Service & Style Tweaks`, `PoiPanel`, `NavSession`, `Car Screens`, `.remember`, `RouteApi`, `MapLayers.kt`, `CockpitManeuverIcons`, `DrawerItem`, `PoiCategory`, `Composable`, `Features.kt`, `RouteGradient`, `.updateGps`, `SmoothFollower.kt`, `Gpx`, `Ride`, `.build`, `.addAppLayers`, `NetworkCallback`, `ManeuverIcons`?**
  _High betweenness centrality (0.251) - this node is a cross-community bridge._
- **Are the 60 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `curvyColor()`) actually correct?**
  _`MapScreen()` has 60 INFERRED edges - model-reasoned connections that need verification._
- **What connects `FUEL`, `FOOD`, `CAFE` to the rest of the system?**
  _44 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `.update` be split into smaller, more focused modules?**
  _Cohesion score 0.1452991452991453 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `PoiCategory` to `.update`, `Composable`, `Classic Maneuver Overlay`, `.remember`, `App Storage & Settings`, `CarMapRenderer`, `NavigationEngine`, `SmoothFollower`, `MapMath.kt`, `Extras.kt`, `NavigationEngine.kt`, `GmNav.kt`, `PoiPanel`, `NavSession`, `.remember`, `RouteApi`, `CockpitManeuverIcons`, `Composable`, `Features.kt`, `TomTomSearch.kt`, `Gpx`, `.build`?**
  _High betweenness centrality (0.093) - this node is a cross-community bridge._
- **Are the 41 inferred relationships involving `Box` (e.g. with `ClassicNavigationOverlay()` and `CockpitBadge()`) actually correct?**
  _`Box` has 41 INFERRED edges - model-reasoned connections that need verification._
- **Should `Overlays.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.042843232716650435 - nodes in this community are weakly interconnected._