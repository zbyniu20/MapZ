# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

MapZ (Gradle root project name `MotoNav`, package `com.MapZ.app`) is a motorcycle-oriented navigation app for Android with Android Auto support. Single module `:app`, Kotlin + Jetpack Compose + MapLibre. UI strings, comments and KDoc are in Polish; keep that convention when editing nearby code.

## Commands

Run from the repo root (`gradlew.bat` on Windows PowerShell, `./gradlew` in Bash):

- Build debug APK: `./gradlew assembleDebug`
- Build the "fast" variant (debug-signed, non-debuggable, no R8; installs over the normal build and shares its data): `./gradlew assembleFast`
- Unit tests: `./gradlew testDebugUnitTest` (single test: `./gradlew testDebugUnitTest --tests "com.MapZ.app.ExampleUnitTest"`). Unit tests cover the pure logic: `NavigationEngineTest`, `AnnouncementPlannerTest`, `BeaconTextTest`, `MapMathTest` (zoom, instruction parsing), `CameraGeometryTest` (speed-camera lane/carriageway filter) and `CameraPlacementTest` (plaque modes, hysteresis, visibility window).
- Instrumented tests: `./gradlew connectedDebugAndroidTest` (requires a device; also only a template test).

Config notes: AGP 9.5, Kotlin 2.2.10, compileSdk/targetSdk 37, minSdk 26, Java 11, configuration cache enabled. Release has R8 optimization deliberately **disabled** because it broke Android Auto and some libraries — don't re-enable it. Most dependencies in `app/build.gradle.kts` are declared inline rather than in the version catalog (`gradle/libs.versions.toml`).

## Architecture

All source is flat in `app/src/main/java/com/MapZ/app/` (no sub-packages; the theme is `MotoTheme.kt`). Big UI files are split by feature: `Screens.kt` (search/saved/recent), `SettingsScreen.kt`, `OfflineMapsScreen.kt`, `Overlays.kt` (map controls, dialogs), `DirectionsSheet.kt` (route planning), `FuelUi.kt`. `MapScreen.kt` is still one large composable sharing a lot of state. CI (`.github/workflows/ci.yml`) runs `testDebugUnitTest assembleDebug`; `app/release/` and `graphify-out/cache/` are git-ignored. Shared constants live in `NavTuning.kt`; pure, testable logic is split out in `CameraGeometry.kt`, `CameraPlacement.kt` and `LaneArrowShape.kt` (lane arrows drawn by both the phone and the car).

**`NavSession` is the core (singleton `object`).** It owns GPS, route planning/rerouting, guidance, voice, and simulation, exposed as a `StateFlow<State>`. The phone UI (`MainActivity` → `MapScreen`) and Android Auto (`MotoCarApp.kt`, a `CarAppService`) are both thin readers of that state that issue commands back to it. This is why navigation keeps working with the phone screen off or when launched from the car. `NavForegroundService` keeps the process alive with a location foreground service.
**Routing pipeline:** `RouteApi` calls a self-hosted routing server (URL hardcoded in `ServerConfig.kt` as `SERVER_URL`, endpoints `/route` and `/match`; HTTPS via nginx + Let's Encrypt at `141-144-192-22.sslip.io`, cleartext is disabled in the manifest, the server rate-limits requests and cuts off at a monthly egress cap). Network calls in `RouteApi`/`FuelSearch`/`PoiSearch` are `suspend` and use `Call.await()` from `Net.kt`, so cancelling the coroutine cancels the request. Profiles are strings: `"auto"` (fastest), `"kreta"` (winding), `"bardzo"` (very winding). `RouteResult` is fed into `NavigationEngine` (progress along route, off-route detection, `AnnouncementPlanner` for voice prompts), with `CurveProfile`/`CurveStrip`/`RouteGradient` handling curviness analysis and route coloring. `RouteCalcCache` caches calculations. `Net.kt` holds the single shared OkHttp client — derive from `Net.base` rather than creating new clients.

**Map rendering:** MapLibre `MapView` is created in `MainActivity` and hosted in Compose by `MapScreen.kt` (largest file, ~2.2k lines). Style URLs come from `MapLayers`; `MapStyleTweaks` post-processes loaded styles, and app overlay layers are re-added via `addAppLayers` every time the style is set. The car screen has its own renderer, `CarMapRenderer`, drawing onto the car surface. `OfflineMaps` wraps MapLibre's offline regions; ambient tile cache is raised to 300 MB in `MainActivity`.

**Two graphic styles (`AppSettings.uiStyle`):** `"classic"` (graphite + lime, default) and `"amber"` (Bursztyn: night amber / day aluminium, chamfered `CockpitShape.Card`, Big Shoulders Display + Schibsted Grotesk from `res/font`, OFL). `CockpitMode.amber` and `CockpitMode.light` together pick one of four palettes in `MotoTheme.kt`; `Cockpit.AccentFill` is for fills (buttons, switch tracks), `Cockpit.Accent` for text/icons. Stage 1-2 cover theme tokens, fonts, shapes (`cockpitPanelShape`, chamfered `CockpitShape.Pill/Sheet/Card`) and the tick-style speed gauge; map markers, route bubbles and curviness colour follow the style via `MapLayers.brandHex()` (lime or amber); the Android Auto HUD (`CarPalette`, `carPanelBackground` in CarHud.kt) follows the style too.

**Navigation UI:** `GmNav.kt` is the only navigation overlay (the former Google-Maps-like `ClassicNav` skin and the `navStyle` setting were removed; only the Cockpit/"classic" graphite+lime and Amber graphic styles remain). `Cockpit*.kt` files hold the ride/cockpit HUD pieces (maneuver icons, controls, dialogs, FX); `ManeuverIcons.kt`/`NavText.kt` handle instruction parsing and display (instruction text is parsed by `parseInstruction`, so text formats from the server matter — see the non-breaking-space note on `RouteApi.ENTRY_LEAD`).

**Persistence and extras:** `Storage.kt` (`AppStorage`, `AppSettings`, saved routes/places), `Features.kt` (POI search, elevation, lane assist, ride recording/`RideStore`), `Extras.kt` (traffic via TomTom flow tiles and incident API), `TomTomSearch.kt`/`PlaceSearch.kt` (geocoding), `Gpx.kt` (import/export). TomTom features require the user-supplied API key stored in `AppSettings.tomtomKey` (entered in Settings), not a build-time key.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

Rules:
- When graphify-out/graph.json exists, run `graphify query "<question>"` before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. Read raw files only for lines the graph or an earlier read already located. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
