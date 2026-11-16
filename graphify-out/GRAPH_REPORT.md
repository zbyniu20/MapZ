# Graph Report - MapZ  (2026-11-16)

## Corpus Check
- 63 files · ~85,755 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 39 file(s) not represented in the graph (top: .xml 22, .ttf 7, .properties 3)
- WARNING: 39 of 118 files seen (33%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 1296 nodes · 3642 edges · 77 communities (33 shown, 44 thin omitted)
- Extraction: 91% EXTRACTED · 9% INFERRED · 0% AMBIGUOUS · INFERRED: 323 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `ae7c415a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GeoPoint
- Composable
- Screens.kt
- MainActivity
- Classic Maneuver Overlay
- MapScreen
- App Storage & Settings
- CarMapRenderer
- OfflineMapsController
- GeoPoint
- SmoothFollower
- Android Auto App
- CockpitFx.kt
- GmNav.kt
- MapMath.kt
- NavForegroundService
- Extras.kt
- CurveStrip.kt
- Voice Guidance
- Architecture Overview (CLAUDE.md)
- MapScreenEffects.kt
- Traffic Service & Style Tweaks
- PoiPanel
- GeoPoint
- Car Screens
- .remember
- RouteApi
- MapLayers.kt
- CockpitManeuverIcons
- DrawerItem
- PoiCategory
- .onLoaded
- Features.kt
- RouteGradient
- Screen Navigation Enum
- Theme.kt
- FuelStation
- OfflineMaps.kt
- SplashIntro.kt
- Car Nav Screen & Icons
- Instrumented Tests
- Car Screen Lifecycle
- Car App Service
- Car Search Screen
- Unit Tests
- Build & Test Guidance
- Gpx
- VoiceGuide
- Ride
- .build
- .abortJob
- .onCreate
- .removeRegion
- CameraKind

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 111 edges
2. `GeoPoint` - 73 edges
3. `NavSession` - 71 edges
4. `RouteResult` - 55 edges
5. `Place` - 44 edges
6. `CarMapRenderer` - 43 edges
7. `Box` - 42 edges
8. `AppStorage` - 42 edges
9. `NavigationEngine` - 32 edges
10. `RouteApi` - 29 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  app/src/main/java/com/motonav/app/MapScreen.kt → app/src/main/java/com/motonav/app/Features.kt
- `MapScreen()` --calls--> `roadClassZoom()`  [INFERRED]
  app/src/main/java/com/motonav/app/MapScreen.kt → app/src/main/java/com/motonav/app/MapScreenEffects.kt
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

## Communities (77 total, 44 thin omitted)

### Community 0 - "GeoPoint"
Cohesion: 0.07
Nodes (7): fuelErrorText(), TrafficIncident, googleStyleZoom(), AnnouncementPlanner, AltOffer, NavSession, AppSettings

### Community 1 - "Composable"
Cohesion: 0.15
Nodes (20): CockpitCardRow(), CockpitEmptyState(), CockpitSkeletonRows(), simplifyShape(), AltRouteCard(), BackButton(), dateText(), ElevationChart() (+12 more)

### Community 2 - "Screens.kt"
Cohesion: 0.07
Nodes (26): CardRow(), EmptyInfo(), OfflineMapsScreen(), OfflineOption(), PlaceRow(), ProfilePill(), RecentPlacesScreen(), RecentRoutesScreen() (+18 more)

### Community 5 - "Classic Maneuver Overlay"
Cohesion: 0.09
Nodes (34): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+26 more)

### Community 6 - "MapScreen"
Cohesion: 0.10
Nodes (17): CategoryChips(), MapScreen(), BottomPanel(), BrowseTop(), ChipButton(), CockpitOutlineButton(), DirectionsSheet(), DirectionsTop() (+9 more)

### Community 7 - "App Storage & Settings"
Cohesion: 0.12
Nodes (7): PlaceSearch, AppStorage, Place, SavedRoute, Waypoint, CombinedSearch, TomTomSearch

### Community 9 - "OfflineMapsController"
Cohesion: 0.25
Nodes (3): Group, Job, OfflineMapsController

### Community 10 - "GeoPoint"
Cohesion: 0.14
Nodes (6): Cache, CurveProfile, ElevationService, Curve, Match, NavigationEngine

### Community 11 - "SmoothFollower"
Cohesion: 0.08
Nodes (5): AppIcon, ManeuverIcons, FollowFrame, FrameGate, SmoothFollower

### Community 13 - "CockpitFx.kt"
Cohesion: 0.13
Nodes (9): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), cockpitShadow(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing() (+1 more)

### Community 15 - "MapMath.kt"
Cohesion: 0.15
Nodes (4): MapHelpers, routeWidth(), ZoomHysteresis, RequestStartupPermissions()

### Community 17 - "Extras.kt"
Cohesion: 0.10
Nodes (5): curveSummaryShort(), geometryOnRoute(), WeatherPoint, WeatherService, Net

### Community 18 - "CurveStrip.kt"
Cohesion: 0.11
Nodes (3): CurveLayout, normalizeShape(), ShapeNorm

### Community 20 - "Architecture Overview (CLAUDE.md)"
Cohesion: 0.09
Nodes (23): Android Auto support, AnnouncementPlanner, CarBridge (dead stub), CarMapRenderer, CurveProfile / CurveStrip / RouteGradient, MainActivity, ManeuverIcons.kt / NavText.kt (parseInstruction), MapLayers (+15 more)

### Community 21 - "MapScreenEffects.kt"
Cohesion: 0.16
Nodes (3): KeepScreenOn(), rememberHourNow(), roadClassZoom()

### Community 23 - "Traffic Service & Style Tweaks"
Cohesion: 0.15
Nodes (4): TrafficService, MapStyleTweaks, Palette, TrafficLayer

### Community 24 - "PoiPanel"
Cohesion: 0.16
Nodes (19): CockpitStartButton(), CockpitBadge(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow(), CockpitSectionLabel() (+11 more)

### Community 25 - "GeoPoint"
Cohesion: 0.20
Nodes (5): rideCurviness(), distToSegment(), LaneAssist, Geo, GeoPoint

### Community 26 - "Car Screens"
Cohesion: 0.25
Nodes (9): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, distanceText(), listLimit() (+1 more)

### Community 27 - ".remember"
Cohesion: 0.30
Nodes (6): Box, Cache, CameraSearch, Result, SpeedCamera, FeatureAccentButton()

### Community 28 - "RouteApi"
Cohesion: 0.15
Nodes (3): SpeedInterval, AvoidOptions, RouteApi

### Community 30 - "CockpitManeuverIcons"
Cohesion: 0.05
Nodes (13): curvyColor(), curvySegments(), rideCurveCount(), RideShare, CockpitManeuverIcons, Parsed, Shape, CockpitMarker (+5 more)

### Community 31 - "DrawerItem"
Cohesion: 0.47
Nodes (3): DrawerItem(), MapDrawerContent(), MapZMark()

### Community 32 - "PoiCategory"
Cohesion: 0.18
Nodes (7): PoiCategory, CAFE, FOOD, FUEL, GARAGE, MOTO_PARKING, PoiSearch

### Community 33 - ".onLoaded"
Cohesion: 0.22
Nodes (3): Info, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 34 - "Features.kt"
Cohesion: 0.14
Nodes (11): climbOf(), Curviness, curvinessDots(), curvinessOf(), overpass(), overpassFast(), overpassHostLabel(), overpassOne() (+3 more)

### Community 37 - "Screen Navigation Enum"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

### Community 39 - "Theme.kt"
Cohesion: 0.11
Nodes (7): Cockpit, CockpitMode, CockpitPalette, CockpitShape, MotoTheme(), ThemeState, MotoNavTheme()

### Community 40 - "FuelStation"
Cohesion: 0.36
Nodes (4): FuelSearch, FuelStation, samplePointsAlong(), RouteResult

### Community 54 - "Build & Test Guidance"
Cohesion: 0.67
Nodes (3): Gradle build and test commands, CLAUDE.md (MapZ guidance), MapZ / MotoNav app

### Community 61 - "Gpx"
Cohesion: 0.14
Nodes (8): Gpx, ClassicNav, Cockpit*.kt HUD files, Extras.kt (TomTom traffic), Features.kt (POI, elevation, lane assist, RideStore), GmNav (default nav skin), Storage.kt (AppStorage, AppSettings), TomTomSearch.kt / PlaceSearch.kt

### Community 63 - "Ride"
Cohesion: 0.40
Nodes (3): Ride, RidePoint, RideStore

### Community 70 - "CameraKind"
Cohesion: 0.50
Nodes (4): CameraKind, FIXED, SECTION_END, SECTION_START

## Knowledge Gaps
- **44 isolated node(s):** `MAP`, `SEARCH`, `SAVED`, `RECENT_ROUTES`, `RECENT_PLACES` (+39 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 275 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **44 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `MapScreen` to `GeoPoint`, `Composable`, `Screens.kt`, `Compose Map Screen`, `Classic Maneuver Overlay`, `App Storage & Settings`, `CarMapRenderer`, `OfflineMapsController`, `GeoPoint`, `SmoothFollower`, `GmNav.kt`, `MapMath.kt`, `Extras.kt`, `MapScreenEffects.kt`, `Traffic Service & Style Tweaks`, `PoiPanel`, `GeoPoint`, `.remember`, `RouteApi`, `MapLayers.kt`, `CockpitManeuverIcons`, `DrawerItem`, `PoiCategory`, `Features.kt`, `RouteGradient`, `ManeuverCarpet.kt`, `FuelStation`, `Gpx`, `Ride`, `.build`, `.onCreate`?**
  _High betweenness centrality (0.213) - this node is a cross-community bridge._
- **Are the 57 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `curvyColor()`) actually correct?**
  _`MapScreen()` has 57 INFERRED edges - model-reasoned connections that need verification._
- **What connects `MAP`, `SEARCH`, `SAVED` to the rest of the system?**
  _44 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `GeoPoint` be split into smaller, more focused modules?**
  _Cohesion score 0.07093253968253968 - nodes in this community are weakly interconnected._
- **Why does `GeoPoint` connect `GeoPoint` to `GeoPoint`, `Composable`, `Screens.kt`, `Classic Maneuver Overlay`, `MapScreen`, `App Storage & Settings`, `CarMapRenderer`, `GeoPoint`, `SmoothFollower`, `MapMath.kt`, `Extras.kt`, `CurveStrip.kt`, `PoiPanel`, `.remember`, `RouteApi`, `CockpitManeuverIcons`, `PoiCategory`, `FuelStation`, `Gpx`, `.build`?**
  _High betweenness centrality (0.084) - this node is a cross-community bridge._
- **Should `Composable` be split into smaller, more focused modules?**
  _Cohesion score 0.1476923076923077 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `GeoPoint` to `MainActivity`, `Classic Maneuver Overlay`, `App Storage & Settings`, `CarMapRenderer`, `FuelStation`, `GeoPoint`, `OfflineMapsController`, `Car Screen Lifecycle`, `NavForegroundService`, `GeoPoint`, `VoiceGuide`, `Ride`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._