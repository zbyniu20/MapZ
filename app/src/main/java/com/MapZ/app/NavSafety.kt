package com.MapZ.app

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import java.io.File
import java.io.IOException

/**
 * Zakres korutyn, w którym wyjątek jednego zadania (np. stacje paliw, fotoradary) trafia do [onError],
 * zamiast zamykać całą aplikację w trakcie jazdy. Pozostałe zadania działają dalej.
 */
fun crashSafeScope(dispatcher: CoroutineDispatcher, onError: (Throwable) -> Unit): CoroutineScope =
    CoroutineScope(SupervisorJob() + dispatcher + CoroutineExceptionHandler { _, e -> onError(e) })

/**
 * Dodatki zależne od konkretnej trasy. Start i koniec jazdy czyszczą je razem,
 * żeby nic (np. przejazdy kolejowe liczone w metrach od startu starej trasy) nie przeszło na następną trasę.
 */
fun NavSession.State.withoutRouteExtras(): NavSession.State = copy(
    cameras = emptyList(), fuel = emptyList(), incidents = emptyList(), ndwHazards = emptyList(),
    roadHazards = emptyList(), trafficDelaySec = 0, hazardText = null, hazardKind = null, sectionActive = false,
    lanes = null, altOffer = null, maneuverLine = emptyList(), maneuverHead = null, turnArrows = emptyList(),
    curveSeries = null, curveLine = emptyList(), curveProfile = emptyList(), corners = emptyList(), delayNote = null
)

/** Wynik liczony w tle pasuje do stanu tylko wtedy, gdy jazda trwa, a trasa jest dokładnie tą, dla której go liczono. */
fun NavSession.State.acceptsResultFor(route: RouteResult): Boolean = navigating && this.route === route

/**
 * Czy po utracie sieci przerwać trwające przeliczanie trasy. Zwykłe przeliczanie tak: inaczej wisi na limitach czasu
 * (do ok. 2 minut) i blokuje nową próbę po powrocie zasięgu. Przeliczania z dodanym przystankiem nie przerywamy,
 * bo zgubiłoby wybór użytkownika.
 */
fun shouldCancelRerouteWhenOffline(jobActive: Boolean, plainReroute: Boolean): Boolean = jobActive && plainReroute

/**
 * Zapis pliku w całości albo wcale: najpierw plik tymczasowy, potem zamiana nazwy.
 * Ubicie procesu w trakcie zapisu zostawia stary plik (albo żaden), nigdy obcięty.
 */
fun writeTextAtomically(target: File, text: String) {
    val tmp = File(target.parentFile, target.name + ".tmp")
    tmp.writeText(text)
    if (!tmp.renameTo(target)) {
        // Na niektórych systemach plików zmiana nazwy nie nadpisuje istniejącego pliku
        target.delete()
        if (!tmp.renameTo(target)) {
            tmp.delete()
            throw IOException("Nie udało się zapisać ${target.name}")
        }
    }
}

/**
 * Czy zaplanować schowanie przycisków hosta w aucie: w czasie jazdy, gdy są widoczne, a odliczanie nie trwa
 * (np. po starcie jazdy z ekranu auta albo po odtworzeniu mapy, które czyści zaplanowane zadania).
 */
fun needsHideSchedule(navigating: Boolean, controlsHidden: Boolean, hidePending: Boolean): Boolean =
    navigating && !controlsHidden && !hidePending

/** Czy zapis wznowienia jest na tyle stary, by odświeżyć jego znacznik czasu (oferta wygasa po 6 h od zapisu, nie od startu). */
fun resumeStampStale(nowMs: Long, lastSavedMs: Long, refreshMs: Long = 10 * 60_000L): Boolean = nowMs - lastSavedMs >= refreshMs
