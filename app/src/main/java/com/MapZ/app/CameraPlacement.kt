package com.MapZ.app

/*
 * Reguły rozmieszczania plakietek fotoradarów na mapie, wspólne dla telefonu i Android Auto.
 * Same liczby (piksele i metry), bez Androida, więc dają się testować jednostkowo.
 */
object CameraPlacement {
    const val MODE_HIDDEN = 0
    const val MODE_FULL = 1      // pełna plakietka („Fotoradar 70”)
    const val MODE_BADGE = 2     // wąska odznaka (aparat + limit)

    /** Radary dalej niż tyle metrów przed nami są za daleko, by pojawić się w kadrze (nie liczymy ich w każdej klatce). */
    const val WINDOW_AHEAD_M = 3000.0

    /** Radary, które minęliśmy dawniej niż tyle metrów temu, pomijamy. */
    const val WINDOW_BEHIND_M = 300.0

    /** Prostokąt w pikselach widoku (jak android.graphics.Rect, ale bez zależności od Androida). */
    class Box(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        fun intersects(o: Box) = left < o.right && o.left < right && top < o.bottom && o.top < bottom
        fun grown(by: Int) = Box(left - by, top - by, right + by, bottom + by)
    }

    /** Czy radar na pozycji [cameraAlongM] wzdłuż trasy jest w oknie wokół pojazdu ([vehicleAlongM]; null = bez okna). */
    fun inWindow(cameraAlongM: Double, vehicleAlongM: Double?): Boolean {
        if (vehicleAlongM == null) return true
        val d = cameraAlongM - vehicleAlongM
        return d <= WINDOW_AHEAD_M && d >= -WINDOW_BEHIND_M
    }

    /**
     * Tryb plakietki stojącej w punkcie ekranu ([px], [py]; kotwica na dole plakietki, wyśrodkowana poziomo).
     * Wejście w dany tryb wymaga zapasu [margin] px od krawędzi widoku i kart, pozostanie w nim już nie (histereza),
     * więc plakietka nie migocze, gdy jej krawędź przechodzi dokładnie po brzegu karty albo ekranu.
     * @param fullW,fullH rozmiar pełnej plakietki; @param badgeW,badgeH rozmiar odznaki
     */
    fun chooseMode(
        px: Float, py: Float,
        fullW: Int, fullH: Int, badgeW: Int, badgeH: Int,
        prevMode: Int, viewW: Int, viewH: Int, cards: List<Box>, margin: Int
    ): Int {
        fun fits(w: Int, h: Int, slack: Int): Boolean {
            val r = Box((px - w / 2f).toInt(), (py - h).toInt(), (px + w / 2f).toInt(), py.toInt())
            val inside = r.left >= slack && r.top >= slack && r.right <= viewW - slack && r.bottom <= viewH
            return inside && cards.none { it.grown(slack).intersects(r) }
        }
        return when {
            fits(fullW, fullH, if (prevMode == MODE_FULL) 0 else margin) -> MODE_FULL
            fits(badgeW, badgeH, if (prevMode == MODE_BADGE || prevMode == MODE_FULL) 0 else margin) -> MODE_BADGE
            else -> MODE_HIDDEN
        }
    }

    /**
     * Telefon: plakietka, której górna krawędź ([tileTop]) wchodziłaby pod górny stos kart (do [limitY]), jest ukryta.
     * Schowana wraca dopiero z zapasem [hysteresisPx], żeby nie migotała na granicy.
     */
    fun hiddenUnderStack(tileTop: Float, limitY: Float, wasHidden: Boolean, hysteresisPx: Float): Boolean =
        tileTop < limitY + (if (wasHidden) hysteresisPx else 0f)
}
