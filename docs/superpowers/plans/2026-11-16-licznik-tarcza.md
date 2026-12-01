# Licznik „Tarcza” Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Dolny panel nawigacji (pion) dostaje duży okrągły tachometr wystający 44 dp ponad panel.

**Architecture:** Zewnętrzny `Box` mierzy wysokość razem z wystającą tarczą (kamera sama odsuwa pojazd wyżej). Panel (`Surface`) ma górny odstęp, tarcza (`SpeedDial`) jest narysowana na wierzchu, wyśrodkowana. ✕ trafia do pasa nad panelem. Wersja pozioma bez zmian.

**Tech Stack:** Kotlin, Jetpack Compose (Material3), istniejące tokeny `Cockpit` i `GmPalette`.

**Spec:** `docs/superpowers/specs/2026-11-16-licznik-tarcza-design.md`

## Global Constraints

- NIGDY nie zastępuj ani nie nadpisuj `ServerConfig.kt`; buduj tylko `installDebug` (żadnych buildów release).
- Teksty interfejsu i komentarze po polsku; zachować istniejące tokeny (`c.sheet`, `c.outline`, `Cockpit.*`), bez nowych palet.
- Rozmiary startowe: tarcza 140 dp, wystaje 44 dp, łuk 12 dp, prędkość ok. 60 sp, znak limitu 34 dp.
- ✕: okrągły przycisk min. 48 dp w lewym górnym rogu pasa nad panelem, obrys `Cockpit.Danger` 60%, `contentDescription = "Zakończ nawigację"`.
- Wersja pozioma (`LandscapeCockpit`) i domyślne wartości `CockpitSpeedGauge` (użycie poziome) nie mogą się zmienić.
- Po zmianach w kodzie: `graphify update .`. Po każdym pliku: opis commita po polsku (użytkownik commituje sam).

## Review Focus

- Limit trzycyfrowy (100+) i prędkość >150 (skala łuku 160→220): liczba i znak mieszczą się w tarczy.
- Brak limitu (`limit == null`): pod liczbą widać „km/h”, bez pustej dziury.
- Długi czas podróży („12 h 50 min”) i „u celu”/„—” w bocznych kolumnach nie nachodzą na tarczę.
- Pojawienie się „Wyśrodkuj”/karty szybszej trasy nad panelem nie zasłania ✕ ani nie zaburza kamery.
- Duża czcionka systemowa: teksty w kolumnach się skalują (`NavFitText`), a tarcza ma stały rozmiar w dp.

---

### Task 1: Parametry tachometru

**Files:**
- Modify: `app/src/main/java/com/motonav/app/CockpitFx.kt` (funkcja `CockpitSpeedGauge`, ok. linii 233-307)

**Interfaces:**
- Produces: `fun CockpitSpeedGauge(speedKmh: Int?, limit: Int?, modifier: Modifier = Modifier, strokeDp: Float = 10f, centerFrac: Float = 0.58f)`; domyślne wartości dają dzisiejszy wygląd.

- [ ] **Step 1: Dodać parametry `strokeDp` i `centerFrac`** do sygnatury; w `Canvas` użyć `strokeDp.dp.toPx()` zamiast `10.dp.toPx()` i `size.height * centerFrac` zamiast `size.height * 0.58f` dla `cy`.
- [ ] **Step 2: Build** — `gradlew.bat installDebug` kończy się `BUILD SUCCESSFUL`.
- [ ] **Step 3: Sprawdzić na telefonie**, że układ poziomy i pionowy wyglądają jak przed zmianą (łuk bez różnic).

### Task 2: Tarcza i nowy układ panelu (pion)

**Files:**
- Modify: `app/src/main/java/com/motonav/app/GmNav.kt` (gałąź `else Column` w dolnym panelu `GmNavigationOverlay`, ok. linii 388-473; nowa funkcja prywatna obok `SpeedLimitSign`)

**Interfaces:**
- Consumes: `CockpitSpeedGauge(..., strokeDp, centerFrac)` z Taska 1; `SpeedLimitSign(limit: Int, size: Int)` (istnieje).
- Produces: `@Composable private fun SpeedDial(speedKmh: Int?, limit: Int?, c: GmPalette, modifier: Modifier = Modifier)` — okrągła tarcza 140 dp (`CircleShape`, `c.sheet`, obrys `c.outline`, cień `cockpitShadow`), w środku `CockpitSpeedGauge(strokeDp = 12f, centerFrac = 0.5f)`, liczba prędkości (`NavFitText`, ok. 60 sp, kolor `Cockpit.Danger` gdy `over`) i pod nią `SpeedLimitSign(limit, 34)` albo „km/h”. Stałe `private val DialSize = 140.dp`, `private val DialOverhang = 44.dp`.

- [ ] **Step 1: Napisać `SpeedDial`** zgodnie z interfejsem; `over` jak dotąd (`speedKmh > limit + 3`).
- [ ] **Step 2: Przebudować panel pionowy:** zewnętrzny `Box(Modifier.fillMaxWidth().onSizeChanged { onPanelHeight(it.height) })` (gałąź pozioma nadal zgłasza 0); w środku `Surface` z `Modifier.padding(top = DialOverhang)` i dotychczasowymi `delayNote`/`errorText`; rząd: kolumna „Przyjazd” (`weight(1f)`), `Spacer(DialSize)` pod tarczą, kolumna „Do celu” (`weight(1f)`, `horizontalAlignment = End`); `Row` ma `heightIn(min = 100.dp)`. `SpeedDial` wyrównana `TopCenter`, ✕ wyrównany `TopStart` (48 dp).
- [ ] **Step 3: Przenieść `onSizeChanged`** z `Surface` na `Box` tylko dla gałęzi pionowej, tak aby kamera uwzględniła wystającą tarczę.
- [ ] **Step 4: Build** — `gradlew.bat installDebug` kończy się `BUILD SUCCESSFUL`.
- [ ] **Step 5: Telefon, pion** — symulacja jazdy: tarcza wystaje, znacznik pojazdu jest nad nią, ✕ działa (kończy nawigację).

### Task 3: Stroić i przejść stany na telefonie

**Files:**
- Modify: `app/src/main/java/com/motonav/app/GmNav.kt` (stałe `DialSize`, `DialOverhang`, rozmiary tekstów)

- [ ] **Step 1: Sprawdzić stany** (Review Focus): limit 100+ i prędkość >150 (suwak testowy), brak limitu, długi czas, „u celu”, pojawienie się „Wyśrodkuj”, układ poziomy bez zmian.
- [ ] **Step 2: Dostroić wartości stałych** (np. 130-150 dp, 40-48 dp), jeśli coś nachodzi lub zasłania pojazd; po każdej zmianie build i zrzut ekranu.
- [ ] **Step 3: `graphify update .`** i opis commita (osobno dla `CockpitFx.kt` i `GmNav.kt`), po polsku.
