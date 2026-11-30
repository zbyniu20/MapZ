# Graph Report - MapZ  (2026-11-30)

## Corpus Check
- 50 files · ~70,792 words
- Verdict: corpus is large enough that graph structure adds value.

## Summary
- 1118 nodes · 3109 edges · 42 communities (21 shown, 21 thin omitted)
- Extraction: 93% EXTRACTED · 7% INFERRED · 0% AMBIGUOUS · INFERRED: 210 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `97da3de8`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Screens.kt
- MapScreen.kt
- GmNavigationOverlay
- Cockpit.kt
- NavSession
- Features.kt
- MotoTheme.kt
- MotoCarApp.kt
- CarMapRenderer
- AppStorage
- FeatureScreens.kt
- Extras.kt
- OfflineMaps.kt
- RouteResult
- Overlays.kt
- RouteGradient
- MapDrawer.kt
- CockpitFx.kt
- NavigationEngine
- .build
- VoiceGuide
- CockpitManeuverIcons.kt
- MapLayers.kt
- .addAppLayers
- GeoPoint
- MapStyleTweaks.kt
- MapMath.kt
- .distance
- CurveStrip.kt
- NavForegroundService
- Gpx
- Screen
- NavCarScreen
- MapDialogs.kt
- RouteCalcCache.kt
- SearchCallback
- README.md

## God Nodes (most connected - your core abstractions)
1. `MapScreen()` - 100 edges
2. `NavSession` - 71 edges
3. `GeoPoint` - 69 edges
4. `RouteResult` - 53 edges
5. `CarMapRenderer` - 44 edges
6. `AppStorage` - 41 edges
7. `Place` - 37 edges
8. `NavigationEngine` - 31 edges
9. `RouteApi` - 28 edges
10. `GmNavigationOverlay()` - 23 edges

## Surprising Connections (you probably didn't know these)
- `MapScreen()` --calls--> `curvinessDots()`  [INFERRED]
  com/motonav/app/MapScreen.kt → com/motonav/app/Features.kt
- `CarMapRenderer` --calls--> `FrameGate`  [INFERRED]
  com/motonav/app/CarMapRenderer.kt → com/motonav/app/SmoothFollower.kt
- `CarMapRenderer` --calls--> `SmoothFollower`  [INFERRED]
  com/motonav/app/CarMapRenderer.kt → com/motonav/app/SmoothFollower.kt
- `ClassicNavigationOverlay()` --calls--> `formatDuration()`  [INFERRED]
  com/motonav/app/ClassicNav.kt → com/motonav/app/Screens.kt
- `ClassicManeuverCard()` --calls--> `ManeuverIcon()`  [INFERRED]
  com/motonav/app/ClassicNav.kt → com/motonav/app/Overlays.kt

## Import Cycles
- None detected.

## Communities (42 total, 21 thin omitted)

### Community 0 - "Screens.kt"
Cohesion: 0.05
Nodes (68): CockpitStartButton(), CockpitBadge(), CockpitCardRow(), CockpitDialog(), CockpitDivider(), CockpitGhostButton(), CockpitProgressRow(), CockpitRow() (+60 more)

### Community 2 - "GmNavigationOverlay"
Cohesion: 0.08
Nodes (32): ClassicManeuverCard(), ClassicNavigationOverlay(), turnSide(), CurvePoint, CurveSeries, CurveStrip(), RecSpeedBadge(), Lane (+24 more)

### Community 3 - "Cockpit.kt"
Cohesion: 0.06
Nodes (10): curvyColor(), rideCurveCount(), RideShare, CockpitManeuverIcons, Parsed, Shape, CockpitMarker, RouteBubbles (+2 more)

### Community 4 - "NavSession"
Cohesion: 0.10
Nodes (4): googleStyleZoom(), AnnouncementPlanner, NavSession, AppSettings

### Community 5 - "Features.kt"
Cohesion: 0.07
Nodes (24): climbOf(), Curviness, curvinessDots(), curvinessOf(), distToSegment(), ElevationService, LaneAssist, overpass() (+16 more)

### Community 6 - "MotoTheme.kt"
Cohesion: 0.05
Nodes (6): MainActivity, FileSourceCallback, Cockpit, MotoTheme(), ThemeState, MotoNavTheme()

### Community 7 - "MotoCarApp.kt"
Cohesion: 0.06
Nodes (5): carDistance(), CarIcons, distanceText(), MotoCarAppService, MotoCarSession

### Community 9 - "AppStorage"
Cohesion: 0.16
Nodes (4): PlaceSearch, AppStorage, Place, SavedRoute

### Community 11 - "Extras.kt"
Cohesion: 0.08
Nodes (11): CameraKind, FIXED, SECTION_END, SECTION_START, CameraSearch, curveSummaryShort(), fuelErrorText(), SpeedCamera (+3 more)

### Community 12 - "OfflineMaps.kt"
Cohesion: 0.09
Nodes (7): OfflineArea, OfflineMapsController, OfflineRegionDeleteCallback, CreateOfflineRegionCallback, OfflineRegionObserver, ListOfflineRegionsCallback, OfflineRegionStatusCallback

### Community 13 - "RouteResult"
Cohesion: 0.17
Nodes (4): RouteResult, SpeedInterval, AvoidOptions, RouteApi

### Community 15 - "RouteGradient"
Cohesion: 0.12
Nodes (4): RouteGradient, FollowFrame, FrameGate, SmoothFollower

### Community 16 - "MapDrawer.kt"
Cohesion: 0.12
Nodes (4): DrawerItem(), MapDrawerContent(), MapZMark(), SplashIntro()

### Community 17 - "CockpitFx.kt"
Cohesion: 0.12
Nodes (8): AuroraShader, cockpitAurora(), cockpitDepth(), cockpitEdgeLight(), CockpitSpeedGauge(), cockpitTripLine(), CockpitTurnRing(), pressScale()

### Community 18 - "NavigationEngine"
Cohesion: 0.14
Nodes (5): curvySegments(), CurveProfile, Cache, Curve, NavigationEngine

### Community 19 - ".build"
Cohesion: 0.18
Nodes (8): CarDestinationScreen, CarFavoritesScreen, CarFuelScreen, CarRecentRoutesScreen, CarRoutePreviewScreen, CarSearchScreen, listLimit(), SafeScreen

### Community 24 - "GeoPoint"
Cohesion: 0.16
Nodes (10): geometryOnRoute(), samplePointsAlong(), TrafficIncident, TrafficService, Geo, GeoPoint, Match, AltOffer (+2 more)

### Community 25 - "MapStyleTweaks.kt"
Cohesion: 0.19
Nodes (3): MapStyleTweaks, Palette, TrafficLayer

### Community 26 - "MapMath.kt"
Cohesion: 0.16
Nodes (3): MapHelpers, routeWidth(), ZoomHysteresis

### Community 27 - ".distance"
Cohesion: 0.29
Nodes (3): rideCurviness(), FuelSearch, FuelStation

### Community 34 - "Screen"
Cohesion: 0.18
Nodes (11): Screen, LIBRARY, MAP, OFFLINE, RECENT_PLACES, RECENT_ROUTES, RIDE_DETAIL, RIDES (+3 more)

## Knowledge Gaps
- **23 isolated node(s):** `FIXED`, `SECTION_START`, `SECTION_END`, `FUEL`, `FOOD` (+18 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 236 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **21 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `MapScreen()` connect `Screens.kt` to `MapScreen.kt`, `GmNavigationOverlay`, `Cockpit.kt`, `NavSession`, `Features.kt`, `MotoTheme.kt`, `AppStorage`, `Extras.kt`, `OfflineMaps.kt`, `RouteResult`, `Overlays.kt`, `RouteGradient`, `MapDrawer.kt`, `NavigationEngine`, `VoiceGuide`, `MapLayers.kt`, `.addAppLayers`, `GeoPoint`, `MapStyleTweaks.kt`, `MapMath.kt`, `.distance`, `Gpx`, `MapDialogs.kt`, `RouteCalcCache.kt`?**
  _High betweenness centrality (0.264) - this node is a cross-community bridge._
- **Are the 52 inferred relationships involving `MapScreen()` (e.g. with `.onCreate()` and `curvyColor()`) actually correct?**
  _`MapScreen()` has 52 INFERRED edges - model-reasoned connections that need verification._
- **What connects `FIXED`, `SECTION_START`, `SECTION_END` to the rest of the system?**
  _23 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `Screens.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.05078416728902166 - nodes in this community are weakly interconnected._
- **Why does `NavSession` connect `NavSession` to `NavForegroundService`, `NavCarScreen`, `MotoTheme.kt`, `CarMapRenderer`, `AppStorage`, `RouteResult`, `NavigationEngine`, `VoiceGuide`, `GeoPoint`, `.distance`, `NavSession.kt`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Are the 2 inferred relationships involving `CarMapRenderer` (e.g. with `FrameGate` and `SmoothFollower`) actually correct?**
  _`CarMapRenderer` has 2 INFERRED edges - model-reasoned connections that need verification._
- **Should `MapScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.03508771929824561 - nodes in this community are weakly interconnected._