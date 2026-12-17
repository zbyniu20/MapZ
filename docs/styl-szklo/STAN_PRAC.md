# Szkło: stan prac i instrukcja dla następcy

Stan na 2026-12-17, gałąź `claude/nifty-goodall-4x8o83`, PR #18 do `main` (otwarty, niezmergowany), wersja 1.5.29 (kod 65); auto w Szkle jak telefon poziomo: bez płyt pod tekstem (cień napisów, obwiednia ikon wstęgi), prędkość 140 sp ze znakiem limitu obok, DO CELU (z „Wys.”) i POZOSTAŁO (z „przyjazd”) po prawej z mniejszymi jednostkami, panel na całą szerokość; dolny panel auta w Szkle ma układ telefonu: prędkość z „KM/H” · DO CELU · POZOSTAŁO (czas) z „przyjazd” (`CarTripPanel.applyGlassLayout`); poprawki po przeglądzie: kapsuły/karty mocniej kryjące (pill 0,62/0,58, card 0,52/0,50), drobne POI ukryte w Szkle na telefonie (`hideMinorPoi`), miękkie plamy za przyciskami i wygładzona płyta pod wstęgą zakrętów, gradientowa krawędź szuflady; auto w Szkle bez ramek (`GlassCarPlate` + cień tekstu `applyGlassTextShadow`, duża liczba prędkości z „km/h” bez łuku), jak telefon poziomo; telefon startuje i wraca po jeździe w widoku 3D (tryb HEADING, pochylenie `navTilt` także w ruchu swobodnym), jak auto; warstwa mokradeł `landcover_wetland` ukryta we wszystkich stylach (tekstura z trawą); ciemna mapa Szkła rozjaśniona i ujednolicona z jasną (tło #243246, woda #1F5F86, jasne drogi, zieleń #2F6048), także w aucie; do zrobienia: beżowa plama mokradła (wetland) z rysunkiem trawy ze stylu bazowego nie zmienia koloru; segment 9: zmiana stylu w Ustawieniach przeładowuje styl mapy na telefonie (efekt zależny od `settings.uiStyle`) i na ekranie auta (`appliedUiStyle` w `CarMapRenderer`), sprawdzone Cockpit/Bursztyn/Szkło bez restartu na telefonie; zmiany stylu przy podłączonym aucie nie sprawdzano w DHU; segment 8 (Android Auto) zrobiony i sprawdzony w DHU 10 cali (ciemny i jasny): `CarPalette` z gałęzią Szkło (pomarańcz, półprzezroczyste panele), `GlassCarDrawable` (gradientowa obwódka, bez cienia), Inter Tight w `carFont`/`MapFonts`, paleta mapy auta `GLASS_NIGHT_CAR`, wstęga zakrętów bez czerwonych ramek; `CarMapRenderer` ustawia teraz pełny styl (`applyStyle`). Znane do segmentu 9: zmiana stylu w trakcie działania nie przebudowuje palety mapy ani obrazów (strzałka) do restartu; układ auta (CarTopCard/CarTripPanel) nie był przebudowywany jak na telefonie; ciemna paleta mapy Szkło podbita (osobny kolor zabudowy `landuse`, żywsza woda i zieleń, jaśniejsze drogi, tło #1A2633); segment 7 zrobiony w kodzie i sprawdzony na telefonie (paleta mapy Szkło noc/dzień w `MapStyleTweaks` — `GLASS_NIGHT`/`GLASS_DAY`, cieńsze drogi i obwódki, wyraźna woda i zieleń; ekran auta zostaje na starej palecie do segmentu 8; poziom: zaciemnienie góra/dół ograniczone do ułamka wysokości ekranu, bo w jasnym zasłaniało całą mapę); poprzednio: segment 6 zrobiony i sprawdzony na telefonie (ciemny pion/poziom, jasny pion): trasa cyjan (prosta) → biel → pomarańcz (kręta), czerwień (bardzo kręta); strzałka i stożek niebieskie; dymek wybranej trasy i dywan manewru pomarańczowe (`RouteGradient.glassBridge`, `puckHex`). Nowe: wstęga zakrętów na telefonie (`CornerRibbonUi.kt`, jak w aucie; w poziomie kolumna po prawej; ukrywa się przy ostrzeżeniu o prędkości/pasach), a karta serii (`CurveStrip`) w Szkle bez ramki jest tylko zapasowa. Czeka na zrzuty użytkownika. Specyfikacja: `INSTRUKCJA.md` (ten sam folder), kolory: `motocockpit_dark.json` i `motocockpit_light.json`.
**Zacznij od: potwierdzenie segmentów 6-8 przez użytkownika, potem segment 9 (weryfikacja, przełączanie stylu bez restartu) po jego zgodzie i po zmergowaniu PR #18.** Znane: zmiana stylu w trakcie działania nie przebudowuje obrazów mapy (strzałka zostaje ze starego stylu do restartu); nieprzetestowane: jasny poziom, Bursztyn, fallback `CurveStrip`. Najpierw przeczytaj ten plik, potem sekcje „Segment 6–9” w `INSTRUKCJA.md`.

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

## Co zostało
1. **Segment 6**: `CockpitMarker.puck` (`navigationPuck.*` z JSON), `MapLayers.addAppLayers` linie `route-*` (aktywny pomarańcz `#FF6B00`→`#FF9E00` z poświatą, nadchodzący cyjan `#00B4FF`→`#00E5FF`), `MapLayers.brandHex()` = `#FF7A1A` dla szkła. Geometrii nie ruszaj.
2. **Segment 7**: `MapStyleTweaks.kt` palety szkła (noc/auto/dzień), cienkie drogi, wyciszone budynki, wyraźna woda i zieleń (Holandia).
3. **Segment 8**: Android Auto (`CarHud.kt`, `CarPalette`, `carPanelBackground`, układ jak w segmencie 5). Dymek „Potem” w aucie nie jest jeszcze bez okienka (`CarMapRenderer` woła `beacon` bez `frameless`).
4. **Segment 9**: zrzuty ciemny/jasny × pion/poziom × auto, porównanie z grafiką, `graphify update .`.
5. **Warstwa inteligentna 10–14** (patrz `INSTRUKCJA.md`), dopiero po stylu.

## Niezweryfikowane i znane problemy
- Jasny motyw sprawdzony w pionie (nawigacja, mapa, menu, pętla, plan trasy, wyszukiwanie, Przejazdy). Nie sprawdzono jasnego w poziomie ani styli Cockpit i Bursztyn po tych zmianach.
- Nie sprawdzono na ekranie: „Wyśrodkuj” z plakietką (`glassPlate`), dedupe wyszukiwania i przesuwanie kamery pinezki na urządzeniu, import GPX, szczegóły przejazdu, Android Auto.
- Jasny motyw: dymek „Kręta” przy trasie ucina się przy prawej krawędzi; ramka przycisku „Anuluj” w dialogu jest bardzo słaba; znacznik pozycji jest nadal limonkowy (to segment 6); napisy mapy wciąż lekko prześwitują pod tekstem nawigacji, a piny pod kartą manewru mogą się nakładać (to warstwa mapy).
- Ekrany startowe/POI: po stuknięciu POI na mapie na karcie miejsca prześwitują napisy mapy.
- Poziom: podpis „w kierunku …” na karcie manewru ucina się pod tabliczką drogi (karta ma stałe 96 dp).
- Poziom z pasami ruchu i suwakiem symulacji na niskim ekranie: suwak może nachodzić na kartę pasów.
- Linia postępu trasy (`tripFraction`) nie jest rysowana w trybie bez okienek.
- Wersja: `versionCode = 53` (1.5.17) już podbita. Przy kolejnym commicie podbij kod i zapytaj użytkownika o gotowość do Play.
- Telefon testowy ma w ustawieniach MapZ włączony „Tryb testowy (symulacja)”; test REC dodał wpis do „Przejazdy” (16 gru 08:59, 0,0 km).
- Pułapka narzędzi: hook GateGuard może odrzucić pierwszy Edit/Write pliku w sesji, dopóki nie wskażesz plików importujących, funkcji i dosłownej instrukcji użytkownika. Nie wyłączaj go zmienną środowiskową. Równoległe edycje mogą zastosować się częściowo, sprawdź po nich.

## Gdzie czego szukać
`GmNav.kt` (cała nakładka nawigacji), `GlassStyle.kt` (tokeny), `MotoTheme.kt` (palety), `MapScreen.kt` (~2,2 tys. linii, dymek „Potem” ok. linii 1600), `BeaconPlacement.kt`, `ManeuverIcons.kt` (bitmapy dymka), `FeatureScreens.kt` (`LaneRow`), `NavExtras.kt` (`SkipStopChip`, kompas), `CarMapRenderer.kt` / `CarHud.kt` / `MotoCarApp.kt` (auto).
