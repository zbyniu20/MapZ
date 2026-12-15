# Szkło: stan prac i instrukcja dla następcy

Stan na 2026-12-15, gałąź `claude/nifty-goodall-4x8o83`, ostatni commit `07d8786`. Specyfikacja: `INSTRUKCJA.md` (ten sam folder), kolory: `motocockpit_dark.json` i `motocockpit_light.json`.
**Zacznij od: segment 6 (znaczniki i kolory trasy), po potwierdzeniu użytkownika.** Najpierw przeczytaj ten plik, potem sekcje „Segment 6–9” w `INSTRUKCJA.md`.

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

## Co zostało
1. **Segment 6**: `CockpitMarker.puck` (`navigationPuck.*` z JSON), `MapLayers.addAppLayers` linie `route-*` (aktywny pomarańcz `#FF6B00`→`#FF9E00` z poświatą, nadchodzący cyjan `#00B4FF`→`#00E5FF`), `MapLayers.brandHex()` = `#FF7A1A` dla szkła. Geometrii nie ruszaj.
2. **Segment 7**: `MapStyleTweaks.kt` palety szkła (noc/auto/dzień), cienkie drogi, wyciszone budynki, wyraźna woda i zieleń (Holandia).
3. **Segment 8**: Android Auto (`CarHud.kt`, `CarPalette`, `carPanelBackground`, układ jak w segmencie 5). Dymek „Potem” w aucie nie jest jeszcze bez okienka (`CarMapRenderer` woła `beacon` bez `frameless`).
4. **Segment 9**: zrzuty ciemny/jasny × pion/poziom × auto, porównanie z grafiką, `graphify update .`.
5. **Warstwa inteligentna 10–14** (patrz `INSTRUKCJA.md`), dopiero po stylu.

## Niezweryfikowane i znane problemy
- Nie sprawdzono w jasnym motywie: nic z „bez okienek” (ani ostrzeżenia, ani karty, ani przycisków). Przetestuj jasny motyw przed segmentem 6.
- Nie sprawdzono na ekranie: karta pasów w Szkle, „Wyśrodkuj”, „Pomiń przystanek”, pasek serii zakrętów w poziomie, kolizje dymka „Potem” w poziomie, baner zagrożenia w trybie bez okienek.
- Poziom: podpis „w kierunku …” na karcie manewru ucina się pod tabliczką drogi (karta ma stałe 96 dp).
- Poziom z pasami ruchu i suwakiem symulacji na niskim ekranie: suwak może nachodzić na kartę pasów.
- Małe pomarańczowe podpisy na jasnym tle mają niski kontrast (~2,8:1). Propozycja: ciemniejszy `#983B00` w jasnym motywie. Użytkownik nie odpowiedział.
- Linia postępu trasy (`tripFraction`) nie jest rysowana w trybie bez okienek.
- Wersja: `versionCode = 52`. Pamięć projektu mówi, by przy commicie podbijać kod wersji i zgłaszać gotowość do Play. Dla commitów Szkła nie robiono tego i użytkownik nie odpowiedział, więc zapytaj go przed publikacją.
- Pułapka narzędzi: hook GateGuard może odrzucić pierwszy Edit/Write pliku w sesji, dopóki nie wskażesz plików importujących, funkcji i dosłownej instrukcji użytkownika. Nie wyłączaj go zmienną środowiskową. Równoległe edycje mogą zastosować się częściowo, sprawdź po nich.

## Gdzie czego szukać
`GmNav.kt` (cała nakładka nawigacji), `GlassStyle.kt` (tokeny), `MotoTheme.kt` (palety), `MapScreen.kt` (~2,2 tys. linii, dymek „Potem” ok. linii 1600), `BeaconPlacement.kt`, `ManeuverIcons.kt` (bitmapy dymka), `FeatureScreens.kt` (`LaneRow`), `NavExtras.kt` (`SkipStopChip`, kompas), `CarMapRenderer.kt` / `CarHud.kt` / `MotoCarApp.kt` (auto).
