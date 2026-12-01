# Licznik „Tarcza” (dolny panel nawigacji, pion)

Rozmiar: średni. Pliki: `GmNav.kt` (układ), `CockpitFx.kt` (parametry tachometru). Wersja pozioma bez zmian.

## Po co
Dolny licznik ma wyglądać premium i być czytelny w ruchu, w rękawicach i w słońcu. Dziś tachometr jest jednym z trzech równorzędnych elementów w niskim rzędzie. Cel: zrobić z niego bohatera panelu, jak zegar na desce rozdzielczej.

## Cele
- Duży, okrągły tachometr wystaje ponad górną krawędź panelu („zegar wpuszczony w panel”).
- Prędkość jest największą liczbą na ekranie, a limit to znak drogowy w otworze łuku (zostaje z poprzedniej zmiany).
- Przyjazd i „Do celu” po bokach, w prostych kolumnach.
- Wygląd i kolory z istniejących tokenów Cockpit (bez nowych palet).

## Nie-cele i anty-cele
- Nie zmieniam wersji poziomej, logiki nawigacji ani danych.
- Nie zasłaniam drogi przed pojazdem: kamera ma uwzględnić nową wysokość.
- Brak nowej animacji ciągłej (tylko istniejąca sprężyna łuku).
- Porażka: panel zasłania znacznik pojazdu albo ✕ da się stuknąć przypadkiem.

## Układ (pion)
```
 (✕)         ╭────────╮
            ╭╯   60    ╰╮
 ┌──────────┤   (30)    ├──────────┐
 │ Przyjazd ╰──────────╯  Do celu  │
 │ 20:21                 84,8 km   │
 │ 1 h 50 min             ▲ 5 m    │
 └─────────────────────────────────┘
```
- Całość to `Box`: panel (`Surface`) z górnym odstępem na wystającą część oraz tarcza narysowana na wierzchu, wyśrodkowana.
- Tarcza: średnica ok. 140 dp, wystaje ok. 44 dp ponad panel, wypełnienie i krawędź jak panel (`c.sheet`, `c.outline`), cień.
- Tachometr w tarczy: grubszy łuk (12 dp), środek łuku w środku tarczy, prędkość ok. 60 sp, pod nią znak limitu (34 dp).
- Lewa i prawa kolumna: te same teksty co dziś („Przyjazd”, czas podróży, „Do celu”, wysokość).
- ✕ (zakończ nawigację): przenoszony z rzędu do małego okrągłego przycisku w lewym górnym rogu, w pasie nad panelem. Rozmiar min. 48 dp, obrys jak dziś.

## Kamera i wysokość
Wysokość mierzy się teraz na zewnętrznym `Box`, więc zawiera wystającą część, a kamera (bottomPadding = wysokość + 40 dp) sama odsunie pojazd wyżej. Do sprawdzenia na telefonie.

## Podejścia, które rozważyłem
- A „Tarcza” (wybrane przez użytkownika): największy efekt, kosztem ok. 44 dp wysokości.
- B „Pasek”: niższy, ale traci charakter zegara.
- C „Szkło i znak na łuku”: najmniejsze ryzyko, mniejszy efekt.
Wybór: A, decyzja użytkownika.

## Moje decyzje (do sprawdzenia)
- Rozmiary 140 / 44 / 12 dp, to punkt wyjścia do strojenia na telefonie.
- ✕ w pasie nad panelem (inaczej nie mieści się w bocznej kolumnie).
- Wersja pozioma zostaje bez zmian.

## Test
Telefon: pion i poziom, prędkość poniżej i powyżej limitu, brak limitu, długi czas podróży (np. „12 h 50 min”), liczby 3-cyfrowe (limit 100+), wysoka prędkość (>150), pojawianie się „Wyśrodkuj” nad panelem.
