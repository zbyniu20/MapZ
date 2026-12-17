# Szkło: stan prac i instrukcja dla następcy

Stan na 2026-12-17, gałąź `claude/nifty-goodall-4x8o83`, PR #18 do `main` (otwarty, niezmergowany). Wersja **1.5.29 (kod 65) uznana przez użytkownika za gotową do Play**; ten plik i podbicie do 1.5.30 (kod 66), potem 1.5.31 (kod 67) z poprawkami lintu (themes.xml targetApi, wcięcie w MapScreen) to osobny commit dokumentacyjny (bez zmian w kodzie aplikacji).

**Segmenty 1-9 stylu Szkło są zrobione.** Zostały: poprawki wymienione niżej i warstwa inteligentna (segmenty 10-14 z `INSTRUKCJA.md`), dopiero po zgodzie użytkownika. Najpierw przeczytaj ten plik, potem `INSTRUKCJA.md`. Specyfikacja kolorów: `motocockpit_dark.json` i `motocockpit_light.json` (ten sam folder).

## Co zrobiono w ostatniej sesji (v1.5.20 → 1.5.29)
- **6** trasa i znaczniki: cyjan (prosta) → biel → pomarańcz (kręta) → czerwień (bardzo kręta), strzałka i stożek niebieskie, dymek trasy i dywan manewru pomarańczowe (`RouteGradient.glassBridge`, `MapLayers.puckHex`). Wstęga zakrętów na telefonie (`CornerRibbonUi.kt`), karta serii `CurveStrip` w Szkle bez ramki tylko jako zapas.
- **7** paleta mapy: `GLASS_NIGHT`, `GLASS_DAY`, `GLASS_NIGHT_CAR` w `MapStyleTweaks.kt` (ciemna mapa jasna i niebieskawa: tło #243246, woda #1F5F86, zieleń #2F6048, jasne drogi; auto ok. 15% ciemniej). Cieńsze drogi (`roadWidth(id, glass)`). Zaciemnienie góra/dół w `MapScreen.kt` ograniczone do ułamka wysokości ekranu (w poziomie zasłaniało całą mapę).
- **8** Android Auto w Szkle: `CarPalette`, `CarHud.kt` (Inter Tight w `carFont`/`MapFonts`), `CarMapRenderer` ustawia pełny styl przez `CockpitMode.applyStyle`. Auto bez ramek jak telefon poziomo: `GlassCarPlate` (płyta wyłączona stałą `SHOW_PLATE = false`), `applyGlassTextShadow` (cień napisów), obwiednia ikon wstęgi w `CarCornerRibbon.kt`. Dolny panel `CarTripPanel.applyGlassLayout`: prędkość 140 sp z „KM/H” i znakiem limitu obok (limit znika z `CarTopCard`), po prawej DO CELU (z „Wys.”) i POZOSTAŁO (z „przyjazd”), jednostki o połowę mniejsze (`smallUnit`), panel na całą szerokość (`CarMapRenderer`). Pozostałe style zachowują stary panel.
- **9** zmiana stylu w Ustawieniach przeładowuje styl mapy bez restartu: telefon (`LaunchedEffect(map, effectiveStyle, settings.uiStyle)` w `MapScreen.kt`) i auto (`appliedUiStyle` w `CarMapRenderer`). Sprawdzone na telefonie (Cockpit, Bursztyn, Szkło); w aucie przy podłączonym DHU NIE sprawdzone.
- **Czytelność:** kapsuły i karty mocniej kryjące (`GlassTokens.pill` 0,62/0,58, `card` 0,52/0,50), `hideMinorPoi` chowa drobne POI w Szkle na telefonie, miękkie `glassHalo` i gładsza `glassPlate`, gradientowa krawędź szuflady (`MapDrawer.kt`), warstwa mokradeł `landcover_wetland` ukryta we WSZYSTKICH stylach (miała nieprzemalowywalną teksturę z trawą).
- **Widok 3D jak w aucie:** telefon startuje i po jeździe wraca w trybie `FollowMode.HEADING` z pochyleniem `navTilt` także w ruchu swobodnym (`MapScreen.kt`, `CameraLogic.kt`: przycisk „Moja pozycja” zaczyna od 3D).

## Co zostało
1. Warstwa inteligentna 10-14 (`INSTRUKCJA.md`). Segment 13 „HUD przy drodze” rozwinięty dla użytkownika: znaczniki zdarzeń jako warstwa mapy, chip pogody (potrzebuje pogody w jeździe, czyli segmentu 14; dziś jest tylko `rainNow`) i karta „Zmiana trasy” (istnieje: `AltRouteCard` w `GmNav.kt`, do oprawienia w Szkle). Czekają pytania do użytkownika: czy znaczniki mają zastąpić dzisiejsze karty ostrzeżeń czy je uzupełniać, i czy chip pogody ma czekać na segment 14.
2. Nieprzetestowane po ostatnich zmianach: telefon w poziomie (jasny i ciemny, krycie kapsuł, widok 3D), auto z podpisem „KM/H” po poprawce (`topMargin` 74 dp, widoczny w jasnym, w ciemnym zrzut był sprzed poprawki), zmiana stylu w locie przy podłączonym aucie, trasa w nowej ciemnej palecie w poziomie, Cockpit i Bursztyn w aucie po zmianach panelu.
3. Dymek „Potem” w aucie nadal z okienkiem (`beacon` bez `frameless`). Układ górnej karty auta (`CarTopCard`) nie był przebudowany jak na telefonie (poza większą odległością i przeniesionym znakiem limitu).
4. Znane z wcześniejszych sesji: jasny motyw, dymek „Kręta” ucina się przy prawej krawędzi; napisy mapy lekko prześwitują pod kartą manewru; poziom: podpis „w kierunku …” ucina się pod tabliczką drogi; suwak symulacji może nachodzić na kartę pasów na niskim ekranie; `tripFraction` nie jest rysowana w trybie bez okienek; biały znacznik pozycji na postoju jest celowym neutralnym znakiem bez kierunku.
5. Wersje 1.5.24-1.5.29 w historii; Play dostaje 1.5.29. Każdy kolejny commit: podbij `versionCode`/`versionName` i zapytaj użytkownika o gotowość do Play.

## Test w Desktop Head Unit (procedura, sprawdzona 2026-12-17)
1. Wyłącz Play: `adb shell pm disable-user --user 0 com.MapZ.app`; po teście WŁĄCZ: `adb shell pm enable com.MapZ.app`.
2. Telefon w pionie (współrzędne menu dla pionu): `adb shell am start -a com.google.android.projection.gearhead.SETTINGS`, stuknij trzy kropki (1280,296), „Włącz serwer radioodtwarzacza” (985,755), potem `adb forward tcp:5277 tcp:5277`. Jeśli menu pokazuje to samo po restarcie Gearhead, stukaj dokładnie raz; podwójne stuknięcie wyłącza serwer.
3. DHU startuj PO włączeniu serwera: `desktop-head-unit.exe -c config\mapz_10in.ini` z `%LOCALAPPDATA%\Android\Sdk\extras\google\auto` (PowerShell `Start-Process`), okno ustaw na 961,231 957x619. Ekran „Waiting for phone...” = serwer nie działa, zrestartuj DHU.
4. W DHU: dwa kliknięcia ikony siatki (37,575) i ikona MapZ (147,198); współrzędne ekranu = 961+x, 231+y; zrzut przez `PrintWindow` (flaga 2). Zatrzymuj tylko proces DHU, który sam uruchomiłeś.
5. Trasa testowa (telefon, pion, ciemny): `am start` MapZ, pole wyszukiwania (580,313), X (1221,476), wpisz „Wieringerwerf”, „Wybierz” (1006,803), „Trasa” (270,2747), „Start” (1080,2745), suwak TEST (250,2470) = 20 km/h. Po force-stop aplikacja pyta „Wznów nawigację?”: „Wznów” (960,1735) wraca do jazdy bez wyznaczania trasy, „Nie” (380,1735).
6. Zmiana motywu/stylu: szuflada (108,313) → Ustawienia (335,2645) → Wygląd (300,752); motyw Jasny (348,1090), Ciemny (587,1090); styl Cockpit/Bursztyn/Szkło w wierszu y=1503 (x=166/430/676).


## Zasady (użytkownik je powtarzał)
- Mapa zachowuje się jak dotąd (kamera, pochylenie, śledzenie). Zmieniają się tylko UI, motywy, paleta mapy i warstwy. Bez reliefu (hillshade, raster-dem) i bez nowych źródeł kafli.
- „classic” i „amber” mają działać jak przedtem: każda zmiana za flagą stylu (`CockpitMode.glass`, `uiStyle = "glass"`).
- Komentarze, KDoc i teksty UI po polsku. NIE włączaj R8. CI jest wyłączone, nie czekaj na checki.
- PR-y i merge zawsze do `main` (nie `master`).
- Po każdej zmianie kodu: `graphify update .`. Przed szukaniem w kodzie: `graphify query "<pytanie>"`.
- Commity po polsku, kończ linią `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`.
- Telefon zostaje w ciemnym motywie (wyjątki robi się w MapZ, nie w ustawieniach telefonu).

## Rytm pracy po każdym segmencie
1. `./gradlew testDebugUnitTest assembleDebug`
2. `./gradlew installDebug` (DEBUG, pakiet `com.MapZ.app.debug`, nie fast i nie Play)
3. Uruchom: `adb shell am start -n com.MapZ.app.debug/com.MapZ.app.MainActivity`
4. Commit
5. Napisz użytkownikowi, na co patrzeć na telefonie, i poczekaj na jego zrzuty. Nie przechodź do następnego segmentu bez jego zgody.

## Test na telefonie (Pixel, `66051FDDV004S9`, 1344x2992, USB)
- Autoblokada: przed testem `adb shell settings put system screen_off_timeout 2147483647`, po teście PRZYWRÓĆ `30000`. Obrót: `accelerometer_rotation 0` + `user_rotation 0` (pion) lub `1` (poziom), po teście `accelerometer_rotation 1`. Oryginały: timeout 30000, stay_on_while_plugged_in 0.
- Zrzuty: `adb exec-out screencap -p > <scratchpad>/x.png`. NIE zapisuj ich w repo. `app/graphify-out/` jest nieśledzony, nie commituj.
- Symulacja trasy testowej (Den Oever, NL): po starcie dotknij „Wznów” w dialogu: pion `adb shell input tap 960 1735`, poziom `adb shell input tap 1885 850`. Trasa nie ma serii zakrętów, a pasy ruchu pojawiają się tylko przy zjeździe z A7.
- Android Auto: Desktop Head Unit, plik `mapz_10in.ini`; okno DHU ustawiaj na x=961, y=231, 957x619. Na czas testu DHU wyłącz wersję Play i włącz ją po teście.
- Fotoradary testuj na profilu „Najszybsza”. Testy na krótkich odcinkach (start tuż przed celem testu).

## Co jest zrobione (segmenty 1–5 + dopracowanie)
- **1** flaga stylu i pigułka w Ustawieniach. **2** palety z JSON, Inter Tight (`res/font/inter_tight.ttf`), test kontrastu. **3** tokeny i efekt szkła: `GlassStyle.kt` (`GlassTokens`, `glassShadow`, `glassElevation`, `GlassTextShadowScope`, `glassHalo`, `glassFrameless`).
- **4** telefon w pionie, **5** telefon w poziomie: w `GmNav.kt` `GlassPortraitBottom(..., land)` zastępuje duży dolny panel: prędkość 84 sp (pion) / 96 sp (poziom), mały znak limitu 38 dp, kapsuła `GlassTripCapsule` „Do celu / Pozostało”, przycisk zakończenia chowa się sam po 5 s (wraca po stuknięciu prędkości lub kapsuły). W poziomie kapsuła jest w prawym dolnym rogu, pasek serii zakrętów u góry od 500 m.
- **Nawigacja bez okienek** (flaga `GlassTokens.NAV_FRAMELESS = true`): karta manewru, kapsuła, przyciski (miękka poświata zamiast tła), „Wyśrodkuj”, „Pomiń przystanek”, pasy ruchu (`LaneRow`), dymek „Potem…” (`ManeuverIcons.beacon(..., frameless)`, tylko telefon), ostrzeżenia. Podpisy jaśniejsze (`sheetSub` = tekst 88%). Ostrzeżenie o prędkości: biały napis na miękkim ciemnym pasie z czerwoną pulsującą krawędzią. Aby wrócić do okienek: ustaw `NAV_FRAMELESS = false`.
- **Zoom:** `navRoadZoom(...)` w `MapScreenEffects.kt` (wspólny dla telefonu i auta), `NavTuning.MANEUVER_ZOOM = false` wyłącza zoom przy manewrach.
- **Dymek „Potem”:** `BeaconPlacement.side(..., edgeLeft, edgeRight)` omija kolumnę przycisków (80 dp) i w poziomie lewą kolumnę kart.
- Usunięto ostrzeżenie „Słońce w oczy” (na życzenie użytkownika).
- **Jasny motyw (sprawdzony na telefonie 2026-12-16):** akcent `GlassLightPalette.accent` = `#A84300` (kontrast ok. 6:1; `accentSoft`, `fill`, `etaText` bez zmian). Zaciemnienie mapy w `MapScreen.kt` (płaskowyż 400/270 dp, alfa 0,90) oraz `glassHalo()` i `GlassTextShadowScope` mocniejsze. `Modifier.glassPlate()` (w `GlassStyle.kt`) to miękka plakietka pod „Wyśrodkuj” i „Pomiń przystanek”. Przycisk zakończenia w jasnym: biały z czerwoną obwódką. Baner ostrzeżenia o prędkości wyśrodkowany.
- **Beta test całej aplikacji (ciemny i jasny, pion):** menu, Ustawienia, wyszukiwanie, Zapisane, Moje trasy, Przejazdy, Ostatnie trasy/miejsca, Mapy offline, pętla 100 km, panel trasy (pogoda, krętość, Manewry), kategorie POI, REC działają. Naprawione: ikony Noclegi/Apteki/Bankomaty (`AppIcon.Bed/Pharmacy/Atm`), poświata pustych stanów (`CockpitStates.kt`), menu boczne kryjące w Szkle (`MapDrawer.kt`), suwak przezroczystości paneli ukryty w Szkle (`SettingsScreen.kt`), pinezka z przytrzymania nie chowa się pod chipami (`dropPin` w `MapScreen.kt`), duplikaty miejscowości w `PlaceSearch.search`.

## Gdzie czego szukać
`GmNav.kt` (cała nakładka nawigacji), `GlassStyle.kt` (tokeny), `MotoTheme.kt` (palety), `MapScreen.kt` (~2,2 tys. linii, dymek „Potem” ok. linii 1600), `BeaconPlacement.kt`, `ManeuverIcons.kt` (bitmapy dymka), `FeatureScreens.kt` (`LaneRow`), `NavExtras.kt` (`SkipStopChip`, kompas), `CarMapRenderer.kt` / `CarHud.kt` / `MotoCarApp.kt` (auto).
