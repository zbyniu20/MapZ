# Styl „Szkło” (trzeci styl graficzny): lista dla kontynuującego (wersja 3)

Kod ze szkiców w tej instrukcji nigdy nie był kompilowany. Zaczynasz od czystego stanu.

## Kontekst
MapZ (`com.MapZ.app`), Kotlin + Compose + MapLibre. Cel: nowy, **trzeci styl graficzny „Szkło”** (`uiStyle = "glass"`) obok „classic” (Cockpit) i „amber” (Bursztyn).
Wzorce: pliki `motocockpit_dark.json` i `motocockpit_light.json` w tym katalogu oraz grafika docelowa: https://claude.ai/artifact/Xu7EGLGn4mSVoQvDepWVow (potrzebny dostęp użytkownika; zrzuty wzorcowe ma użytkownik).
Ciemny i jasny wariant, telefon w poziomie i w pionie, Android Auto. Przeczytaj najpierw `CLAUDE.md`.

## Zasady
1. Mapa zachowuje się jak dotąd: zoom, kamera, pochylenie (`navTilt`), śledzenie (`SmoothFollower`, `CameraLogic`) bez zmian.
2. Zmieniamy interfejs, motywy oraz paletę i warstwy wyglądu mapy. **Bez reliefu** (żadnego `hillshade`, `raster-dem`, nowych źródeł kafelków).
3. „classic” i „amber” mają działać jak wcześniej. Każda zmiana za flagą nowego stylu.
4. Komentarze, KDoc i teksty UI po polsku. Nie włączaj R8. Po zmianach kodu `graphify update .`.
5. Po każdym segmencie: build, commit, zrzuty z urządzenia od użytkownika, dopiero potem następny.
6. Czcionki: **Inter** (tekst) i **Inter Tight** (duże liczby), wariant zmienny w `res/font`, licencja OFL. Cyfry tabelaryczne (`fontFeatureSettings = "tnum"`). Liczby w grubościach 700–800, nigdy Light. Rozmiary: prędkość 64 sp, odległość do manewru 30 sp, ulica 16–18 sp, etykiety 12–14 sp, drobne chipy nie mniej niż 11–12 sp.

## Segment 1: flaga stylu i ustawienia
- `MotoTheme.kt`, obiekt `CockpitMode`: dodaj `var glass by mutableStateOf(false)` oraz `fun applyStyle(id: String)` (`amber = id == "amber"`, `glass = id == "glass"`).
- Przepnij ustawianie stylu na `CockpitMode.applyStyle(...)`: `MainActivity.kt` (ok. linii 67), `MapScreen.kt` (LaunchedEffect na `settings.uiStyle`, ok. 1282), `CarMapRenderer.kt` (ok. 843 i 1703).
- `SettingsScreen.kt` (ok. 178–183): pigułka „Szkło” (`uiStyle = "glass"`); „Cockpit” = ani amber, ani glass.
- `Storage.kt`: `uiStyle` to zwykły String, wystarczy zaktualizować komentarz.
- `./gradlew testDebugUnitTest assembleDebug`.

## Segment 2: palety UI z JSON
- `MotoTheme.kt`: `GlassDarkPalette`, `GlassLightPalette` (klasa `CockpitPalette`), gałęzie w `pal` przed amber/classic, `glassScheme(...)` jak `amberScheme`, wybór w `MotoTheme()`, `NumberFont` dla szkła = Inter Tight, `TextFont` = Inter.
- Mapowanie JSON → `CockpitPalette`: `screen`→sunken (ciemny) / ground (jasny), `cardSurface`→panel, `cardElevated`→panelHigh, `pillBackground`→inset, `cardBorder`→line, `text.primary/secondary`→text/textDim, `maneuverPrimary`→accent, `maneuverAccentBar`→fill, `laneActive`→cool, `iconRecording`/`compassNorth`→danger.
- Palety trzymają kolory kryjące. Przezroczystość nakłada modyfikator z segmentu 3.
- Kontrast: biały na `#FF6B00` ok. 2,9:1, `#FF7A00` na bieli ok. 2,8:1. Do dużych napisów i ikon OK; drobny tekst w jasnym trybie (`etaText`) ciemniejszy, `#A84300`.
- Dodaj Glass do `ContrastTest.kt` z wyjątkami dla pomarańczu.

## Segment 3: tokeny, kształty i efekt szkła

### Tokeny i kształty
- `GlassTokens` na kolory spoza palety: `laneInactive`, `iconDefault`, `compassDial`, `speedLimitSign.*`, `maneuverGlow`, `glassTint`, `glassHighlight`, `glassEdge1/2/3`, `glassScrim`.
- Kształty w `CockpitShape`, `cockpitPanelShape`, `cockpitRoundShape`: zaokrąglone (karta 16 dp, kapsuły i chipy 10–14 dp, przyciski 14 dp, kompas koło), bez fazowania.

### Wartości krycia i kolorów

| Token | Ciemny | Jasny |
|---|---|---|
| tło karty (`card`) | `rgba(22,29,38,0.34)` | `rgba(232,242,252,0.30)` |
| tło kapsuły (`pill`) | `rgba(17,23,32,0.22)` | `rgba(232,242,252,0.20)` |
| obwódka bazowa 1 dp | `rgba(255,255,255,0.10)` | `rgba(255,255,255,0.35)` |
| krawędź, start (`e1`, lewy górny) | `rgba(255,255,255,0.62)` | `rgba(255,255,255,0.95)` |
| krawędź, środek 48% (`e2`) | `rgba(255,255,255,0.05)` | `rgba(255,255,255,0.20)` |
| krawędź, koniec (`e3`, prawy dolny) | `rgba(255,255,255,0.22)` | `rgba(120,140,165,0.45)` |
| połysk w rogu (`hi`) | `rgba(255,255,255,0.16)` | `rgba(255,255,255,0.30)` |
| zaciemnienie (`scrim`) | `rgba(11,16,23,0.75)` | `rgba(237,242,247,0.45)` |
| cień | `0 1 2 czerń 0,40` + `0 12 32 czerń 0,45` | `0 1 2 #0F172A 0,12` + `0 12 28 #0F172A 0,14` |
| podświetlenie górnej krawędzi 1 dp | biel 0,20 | biel 0,85 |

Jasne panele mają chłodny, niebieskawy odcień (`232,242,252`), a nie czystą biel, która dawała kremowy wygląd.

### Warstwy panelu (od spodu do góry)
1. Rozmycie tła (opcjonalne): 18 dp, nasycenie 1,6.
2. Kolor tła z alfą z tabeli.
3. Połysk: liniowy gradient 135° od `hi` do biel 0,02 w 55% oraz radialny od lewego górnego rogu (130% × 100%, `hi` → przezroczysty w 60%).
4. Ziarno: kafelek 128–140 px, ok. 9% krycia, powtarzany. Wygeneruj raz jako PNG w `res/drawable-nodpi`, nie licz w czasie rysowania.
5. Obwódka gradientowa 1 dp: liniowy 135° `e1` → `e2` (48%) → `e3`, plus bazowa obwódka z tabeli.
6. Cienie dwuwarstwowe i podświetlenie górnej krawędzi.

### Hierarchia krycia
- Karta manewru i ostrzeżenia (np. „Zmiana trasy” z pomarańczową obwódką): `card`.
- Chipy sekwencji zakrętów, banner „kręty odcinek”, pogoda, punkt widokowy, tabliczka z drogą, zwarty panel „Do celu”, przyciski i kapsuła zoomu: `pill`.
- Prędkość i znak limitu: bez tła, tylko cień tekstu.

### Poświata akcentu i zaciemnienie
- **Poświata w karcie manewru:** radialny gradient od lewej krawędzi, środek wysokości, w kolorze `maneuverGlow` (ciemny `rgba(255,107,0,0.6)` w telefonie, jasny `0.25`; w aucie ok. `0.3`), do przezroczystości w 70%. Szerokość ok. 150 dp (telefon) i 200 dp (auto). Nad nią pomarańczowy pasek 5–6 dp.
- **Zaciemnienie (scrim):** pionowy gradient od koloru ekranu do przezroczystego: u góry 330 dp, u dołu 170 dp (telefon); w aucie 300 dp i 200 dp przy krycie 0,70. Leży nad mapą, pod panelami. To najtańszy sposób na wrażenie szronionego szkła, więc zrób go nawet bez rozmycia.

### Szkic w Compose (nieskompilowany)
```kotlin
fun Modifier.glassPanel(shape: Shape, strong: Boolean = false) = composed {
    val tint = if (strong) GlassTokens.card else GlassTokens.pill
    this
        .shadow(12.dp, shape, ambientColor = GlassTokens.shadow, spotColor = GlassTokens.shadow)
        .clip(shape)
        .background(tint)
        .drawWithCache {
            val sheen = Brush.linearGradient(listOf(GlassTokens.highlight, Color.White.copy(0.02f)))
            val corner = Brush.radialGradient(
                listOf(GlassTokens.highlight, Color.Transparent),
                center = Offset.Zero, radius = size.maxDimension * 0.9f)
            onDrawWithContent {
                drawRect(sheen); drawRect(corner)
                drawNoise(alpha = 0.09f)   // kafelek bitmapy z res/drawable-nodpi
                drawContent()
            }
        }
        .border(1.dp, Brush.linearGradient(
            0f to GlassTokens.edge1, 0.48f to GlassTokens.edge2, 1f to GlassTokens.edge3), shape)
}
```

### Rozmycie tła: spike, nie obietnica
- `Modifier.blur` rozmywa sam element, a nie to, co za nim. `MapView` to `SurfaceView`/`TextureView`. Sprawdź kolejno: (a) `textureMode(true)` + Haze (`hazeSource` na kontenerze mapy, `hazeEffect` na panelach), API 31+; (b) zdjęcie mapy przez `snapshot(...)`, rozmyte w połowie rozdzielczości i odświeżane rzadko.
- Mierz klatki na słabszym telefonie. Promień ≤ 18 dp. Wyłącz w `liteMode`, poniżej API 31 i na ekranie Android Auto (tam półprzezroczystość, połysk, obwódka i zaciemnienie rysowane na `Canvas`).
- Jeśli rozmycie nie działa, wygląd i tak wynika z warstw 2–6 oraz zaciemnienia.

### Czytelność (obowiązkowo)
- Dolna granica krycia: ciemny ≥ 0,22 (`pill`) i ≥ 0,34 (`card`); jasny ≥ 0,20 i ≥ 0,30. Poniżej tego tekst na jasnej mapie traci kontrast.
- Delikatny cień tekstu na przezroczystych kapsułach. Zabezpieczenie adaptacyjne: jeśli jasność mapy pod panelem jest wysoka, podnieś krycie.
- Sprawdź na jasnej mapie w słońcu: to jedyny pewny test.
- Przejrzyj 46 użyć `CockpitMode.amber` (`grep -rn "CockpitMode.amber" app/src/main`) i zdecyduj, czy szkło zachowuje się jak „classic”.

## Segment 4: telefon w pionie (`GmNav.kt`)
- Karta manewru na całą szerokość u góry: pomarańczowy pasek 5 dp, strzałka z poświatą `maneuverGlow`, „Za 350 m” (30 sp, ExtraBold), „Skręć w lewo na:” przygaszone, nazwa ulicy pogrubiona, linia dzieląca, pasy ruchu (aktywny `laneActive`, reszta `laneInactive`).
- Pod kartą: pasek „Za 4 km: kręty odcinek, 6,2 km” z oceną krętości oraz rząd 4 chipów sekwencji zakrętów (L 90°, P 60° itd., ostry zakręt z czerwoną obwódką). Dane z `CornerAhead`, `CurveStrip`, `curvinessOf`.
- **Znak limitu mały:** 38 dp, czerwona obwódka 5 dp, cyfra 14 sp. Obok dużej prędkości (64 sp, „km/h” pod spodem).
- **Panel „do celu” zwarty:** kapsuła w prawym dolnym rogu, padding 7×12 dp, promień 14 dp, dwie kolumny „Do celu” i „Pozostało” (etykieta 10 sp, wartość 16 sp, pogrubiona), pionowy separator 26 dp.
- Tabliczka z nazwą drogi nad dolnym rzędem, wyśrodkowana.
- Kolumna przycisków przy prawej krawędzi: nagrywanie, paliwo, kompas, zoom + i − w jednej kapsule. Kompas natywny MapLibre (`MapScreen.kt` ok. 946–955) zostaw, dopasuj tylko wygląd.
- Nie zmieniaj logiki (`edgeTurn`, `tripProgress`, alerty). Układ obecny: karta u góry (linie ok. 399–419), przyciski (451–458), dolny blok (477–620), do rozbicia na prędkość z limitem, panel czasu i tabliczkę drogi.

## Segment 5: telefon w poziomie
- Lewa kolumna: karta manewru, pod nią zwarta kapsuła czasu i dystansu (etykieta 12 sp, wartość 22 sp, padding 9×18 dp).
- Lewy dół: duża prędkość i mały znak limitu (w aucie 56 dp, obwódka 7 dp, cyfra 21 sp). Prawa krawędź: przyciski. Dół środek: tabliczka z drogą.
- Pasek podpowiedzi i chipy zakrętów na górze środka.

## Segment 6: znaczniki i kolory trasy
- Strzałka pozycji z pierścieniem (`CockpitMarker.puck`): `navigationPuck.*` z JSON.
- `MapLayers.addAppLayers`, linie `route-*`: aktywny odcinek pomarańcz (`#FF6B00` → `#FF9E00`) z poświatą, nadchodzący cyjan (`#00B4FF` → `#00E5FF`). Gradient (`lineMetrics`) już jest, zmień tylko kolory. `MapLayers.brandHex()` = `#FF7A1A` dla szkła. Geometrii nie ruszaj.

## Segment 7: paleta i warstwy mapy (`MapStyleTweaks.kt`)
- Dodaj palety szkła (noc, auto, dzień) obok `DAY`, `NIGHT`, `NIGHT_CAR` (klasa `Palette`) i wybierz je w `apply(...)` przy `CockpitMode.glass`. Kolory z `map.*` w JSON.
- Cienkie drogi bez grubych obwódek (`casingColors`, `roadWidth`), wyciszone budynki. **Dla Holandii:** wyraźna woda i zieleń. Bez nowych źródeł i warstw reliefu.
- Nie zmieniaj filtrów ani zachowania (declutter, `setBuildings`, `navTilt`).

## Segment 8: Android Auto
- `CarHud.kt`: gałąź szkła w `CarPalette`, `carPanelBackground`, `carFont` (ten sam krój co w telefonie przez `Typeface`).
- Panele półprzezroczyste jak w segmencie 3, bez rozmycia: obwódka gradientowa, połysk, zaciemnienie rysowane na `Canvas`/`Drawable`.
- Układ jak w segmencie 5: `CarTopCard` i zwarty `CarTripPanel` w lewej kolumnie, duża prędkość (nowy wariant `SpeedGaugeView`: sama liczba + „km/h”), mały znak limitu, tabliczka z drogą, pasek podpowiedzi i chipy zakrętów u góry.
- Przyciski po prawej rysuje system (`mapActionStrip` w `MotoCarApp.kt`), ich wyglądu nie zmienisz. Testuj w Desktop Head Unit, uwzględnij strefę bezpieczną.

## Segment 9: weryfikacja stylu
- Zrzuty z urządzenia (ciemny i jasny × pion i poziom × auto), porównanie z grafiką docelową, dostrojenie.
- „Cockpit” i „Bursztyn” wyglądają jak wcześniej; przełączanie stylu w Ustawieniach działa bez restartu.
- `graphify update .`.

## Warstwa inteligentna (po stylu, osobne segmenty)
10. **Definicja „ciekawego odcinka”** z istniejących danych (krętość, profil wysokości, punkty widokowe). Najpierw logika i testy jednostkowe (wzór: `CornerAheadTest`), bez UI.
11. **Punkty widokowe i przełęcze** jako warstwa mapy wzdłuż trasy (dane OSM, cache w `RouteCalcCache`). W Holandii kandydaci: drogi wałowe.
12. **Baner „Za X km: kręty odcinek, Y km”** i rząd chipów sekwencji zakrętów w stylu szkła, w telefonie i aucie.
13. **HUD przy drodze:** znaczniki zdarzeń jako warstwy mapy (ikony i tekst zakotwiczone w scenie), prędkość z limitem zostaje stałym HUD-em. Do tego chip pogody i karta „Zmiana trasy” (zysk czasu z `altSavingMin`). Najpierw telefon, potem auto (rysowanie na `Canvas`).
14. **Pogoda w jeździe** (dziś tylko w planowaniu: `WeatherService` w `Extras.kt`), odświeżanie rzadkie, z `RouteCalcCache`.

## Uwagi końcowe
- Nic z tej listy nie było kompilowane ani uruchamiane na urządzeniu, więc po każdym segmencie wymagaj zrzutów od użytkownika.
- Zasada „mapa bez zmian” dotyczy zachowania i kamery. Wygląd (paleta, warstwy) zmienia się tylko w segmencie 7 i dla znaczników trasy w segmencie 6.
