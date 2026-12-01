# Graph Report - MapZ  (2026-11-16)

## Corpus Check
- 62 files · ~83,616 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 39 file(s) not represented in the graph (top: .xml 22, .ttf 7, .properties 3)
- WARNING: 39 of 117 files seen (33%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1283 nodes · 3596 edges · 72 communities (26 shown, 46 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 324 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ae7c415a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GeoPoint
- CockpitStates.kt
- Screens.kt
- MainActivity
- Classic Maneuver Overlay
- Overlays.kt
- App Storage & Settings
- CarMapRenderer
- OfflineMapsController
- GeoPoint
- Route Gradient Rendering
- Android Auto App
- CockpitFx.kt
- FeatureScreens.kt
- MapMath.kt
- NavForegroundService
- Extras.kt
- CurveStrip.kt
- Voice Guidance
- Architecture Overview (CLAUDE.md)
- MapScreenEffects.kt
- CockpitDialogs.kt
- Traffic Service & Style Tweaks
- Key
- .addAppLayers
- Car Screens
- RouteApi
- Map Layers
- CockpitManeuverIcons
- MapDrawer.kt
- RouteApi.kt
- Features.kt
- RouteGradient
- NavigationEngine.kt
- Screen Navigation Enum
- Theme.kt
- FuelStation
- AppIcon
- CockpitManeuverIcons.kt
- Car Nav Screen & Icons
- Instrumented Tests
- Car Screen Lifecycle
- Car App Service
- Car Search Screen
- Unit Tests
- Build & Test Guidance
- Gpx

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 107 edges
2. `GeoPoint` - 72 edges
3. `NavSession` - 71 edges
4. `RouteResult` - 55 edges
5. `Place` - 43 edges
6. `CarMapRenderer` - 43 edges
7. `Box` - 42 edges
8. `AppStorage` - 42 edges
9. `NavigationEngine` - 32 edges
10. `RouteApi` - 29 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `roadClassZoom()`  [INFERRED]
  app/src/main/java/com/motonav/app/MapScreen.kt → app/src/main/java/com/motonav/app/MapScreenEffects.kt
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/motonav/app/MapScreen.kt → app/src/main/java/com/motonav/app/Features.kt
- `CockpitTurnCard()` --calls--> `CockpitTurnRing()`  [INFERRED]
  app/src/main/java/com/motonav/app/GmNav.kt → app/src/main/java/com/motonav/app/CockpitFx.kt
- `GmNavigationOverlay()` --calls--> `CockpitSpeedGauge()`  [INFERRED]
  app/src/main/java/com/motonav/app/GmNav.kt → app/src/main/java/com/motonav/app/CockpitFx.kt
- `LandscapeCockpit()` --calls--> `CockpitSpeedGauge()`  [INFERRED]
  app/src/main/java/com/motonav/app/GmNav.kt → app/src/main/java/com/motonav/app/CockpitFx.kt

## Import Cycles
- None detected.

## Hyperedges (group relationships)
- **NavSession shared state consumed by phone UI and Android Auto** — claude_navsession, claude_mapscreen, claude_motocarapp, claude_navforegroundservice [EXTRACTED 0.95]
- **Routing pipeline from server to guidance** — claude_routeapi, claude_routeresult, claude_navigationengine, claude_announcementplanner, claude_curveanalysis [EXTRACTED 0.95]

## Communities (72 total, 46 thin omitted)

### Community 0 - "GeoPoint"
Cohesion: 0.09
Nodes (4): googleStyleZoom(), AnnouncementPlanner, AltOffer, NavSession

### Community 2 - "Screens.kt"
Cohesion: 0.09
Nodes (26): CardRow(), EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen() (+18 more)

### Community 5 - "Classic Maneuver Overlay"
Cohesion: 0.09
Nodes (32): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), Lane, LaneRow() (+24 more)

### Community 6 - "Overlays.kt"
Cohesion: 0.06
Nodes (60): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+52 more)

### Community 7 - "App Storage & Settings"
Cohesion: 0.12
Nodes (7): AppSettings, AppStorage, Place, SavedRoute, Waypoint, CombinedSearch, TomTomSearch

### Community 9 - "OfflineMapsController"
Cohesion: 0.07
Nodes (10): Group, Info, Job, OfflineArea, OfflineMapsController, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback (+2 more)

### Community 10 - "GeoPoint"
Cohesion: 0.16
Nodes (6): ElevationService, Curve, Geo, GeoPoint, Match, NavigationEngine

### Community 11 - "Route Gradient Rendering"
Cohesion: 0.15
Nodes (3): FollowFrame, FrameGate, SmoothFollower

### Community 13 - "CockpitFx.kt"
Cohesion: 0.12
Nodes (8): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing(), pressScale()

### Community 14 - "FeatureScreens.kt"
Cohesion: 0.10
Nodes (3): ClassicColors, StatRow(), RecordingStat()

### Community 15 - "MapMath.kt"
Cohesion: 0.15
Nodes (4): MapHelpers, routeWidth(), ZoomHysteresis, RequestStartupPermissions()

### Community 17 - "Extras.kt"
Cohesion: 0.09
Nodes (12): CameraKind, FIXED, SECTION_END, SECTION_START, curveSummaryShort(), fuelErrorText(), geometryOnRoute(), samplePointsAlong() (+4 more)

### Community 18 - "CurveStrip.kt"
Cohesion: 0.13
Nodes (4): CurveLayout, normalizeShape(), RecSpeedBadge(), ShapeNorm

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "MapScreenEffects.kt"
Cohesion: 0.15
Nodes (4): KeepScreenOn(), rememberHourNow(), roadClassZoom(), rememberInBackground()

### Community 23 - "Traffic Service & Style Tweaks"
Cohesion: 0.18
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 26 - "Car Screens"
Cohesion: 0.24
Nodes (8): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, distanceText(), listLimit(), SafeScreen

### Community 28 - "RouteApi"
Cohesion: 0.18
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.06
Nodes (12): curvyColor(), curvySegments(), rideCurveCount(), rideCurviness(), RideShare, CockpitManeuverIcons, Parsed, Shape (+4 more)

### Community 31 - "MapDrawer.kt"
Cohesion: 0.12
Nodes (3): DrawerItem(), MapDrawerContent(), MapZMark()

### Community 34 - "Features.kt"
Cohesion: 0.08
Nodes (23): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), LaneAssist, overpass(), overpassFast() (+15 more)

### Community 36 - "NavigationEngine.kt"
Cohesion: 0.14
Nodes (3): Cache, CurveProfile, Sign

### Community 37 - "Screen Navigation Enum"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 39 - "Theme.kt"
Cohesion: 0.09
Nodes (7): Cockpit, CockpitMode, CockpitPalette, CockpitShape, MotoTheme(), ThemeState, MotoNavTheme()

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 61 - "Gpx"
Cohesion: 0.14
Nodes (8): Gpx, ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

## Knowledge Gaps
- **44 isolated node(s):** `FIXED`, `SECTION_END`, `SECTION_START`, `CAFE`, `FOOD` (+39 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 283 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **46 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `Overlays.kt` to `GeoPoint`, `Screens.kt`, `Compose Map Screen`, `Classic Maneuver Overlay`, `App Storage & Settings`, `OfflineMapsController`, `GeoPoint`, `Route Gradient Rendering`, `MapMath.kt`, `Extras.kt`, `MapScreenEffects.kt`, `Traffic Service & Style Tweaks`, `Key`, `.addAppLayers`, `RouteApi`, `Map Layers`, `CockpitManeuverIcons`, `MapDrawer.kt`, `Features.kt`, `RouteGradient`, `Gpx`?**
  _High betweenness centrality (0.287) - this node is a cross-community bridge._
- **Are the 59 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `curvyColor()`) actually correct?**
  _`MapScreen()` has 59 INFERRED edges - model-reasoned connections that need verification._
- **What connects `FIXED`, `SECTION_END`, `SECTION_START` to the rest of the system?**
  _44 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GeoPoint` be split into smaller, more focused modules?**
  _Cohesion score 0.08942139099941554 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `GeoPoint`, `RouteApi.kt`, `Features.kt`, `Screens.kt`, `NavigationEngine.kt`, `Classic Maneuver Overlay`, `Overlays.kt`, `App Storage & Settings`, `CarMapRenderer`, `FuelStation`, `Route Gradient Rendering`, `MapMath.kt`, `Extras.kt`, `CurveStrip.kt`, `Gpx`, `RouteApi`, `Map Layers`, `CockpitManeuverIcons`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `Screens.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.0942684766214178 - nodes in this community are weakly interconnected._
- **Why does `OfflineMapsController` connect `OfflineMapsController` to `Screens.kt`, `Overlays.kt`?**
  _High betweenness centrality (0.059) - this node is a cross-community bridge._