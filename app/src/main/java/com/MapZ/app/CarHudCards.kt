package com.MapZ.app

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Karta „Szybsza trasa −N min” z dużymi przyciskami Zmień / Odrzuć, rysowana na mapie auta (jak [CarStationPrompt]).
 * Dane z [NavSession.State.altOffer]; polecenia (acceptAlternative / dismissAlternative) wydaje renderer po stuknięciu.
 * Propozycja wygasa sama w NavSession po 15 s w aucie ([NavTuning.ALT_OFFER_CAR_MS]), wtedy karta znika razem ze stanem.
 */
internal class CarAltOfferCard(ctx: Context, private val density: Float) {
    val view = LinearLayout(ctx)
    private val title = TextView(ctx).apply {
        textSize = 24f; typeface = carFont(ctx, true, 800); includeFontPadding = false
        maxLines = 1; ellipsize = android.text.TextUtils.TruncateAt.END
    }
    private val sub = TextView(ctx).apply { textSize = 15f; typeface = carFont(ctx, false, 700); includeFontPadding = false }
    private val accept = TextView(ctx)
    private val decline = TextView(ctx)
    private var light: Boolean? = null
    private var shownMin = Int.MIN_VALUE

    init {
        val d = density
        view.orientation = LinearLayout.VERTICAL
        view.setPadding((16 * d).toInt(), (12 * d).toInt(), (16 * d).toInt(), (12 * d).toInt())
        view.visibility = View.GONE
        fun button(t: TextView, label: String) = t.apply {
            // Duże pola do trafienia w jeździe (zalecane min. 48 dp, tu 68 dp)
            text = label; textSize = 22f; typeface = carFont(ctx, true, 800)
            gravity = Gravity.CENTER; includeFontPadding = false
            minWidth = (140 * d).toInt(); minHeight = (68 * d).toInt()
        }
        button(accept, "ZMIEŃ"); button(decline, "ODRZUĆ")
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(accept, LinearLayout.LayoutParams(0, -2, 1f))
            addView(decline, LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = (10 * d).toInt() })
        }
        sub.text = "Na obecnej trasie jest korek · zniknie po 15 s"
        view.addView(title)
        view.addView(sub, LinearLayout.LayoutParams(-2, -2).apply { topMargin = (2 * d).toInt() })
        view.addView(row, LinearLayout.LayoutParams(-1, -2).apply { topMargin = (10 * d).toInt() })
        view.minimumWidth = (300 * d).toInt()
    }

    fun update(state: NavSession.State, isLight: Boolean) {
        val offer = state.altOffer
        val show = state.navigating && !state.arrived && offer != null
        view.visibility = if (show) View.VISIBLE else View.GONE
        if (!show || offer == null) return
        val p = CarPalette(isLight)
        if (light != isLight) {
            light = isLight
            view.carPanel(density, CarDims.PANEL_RADIUS_DP, p.card, p.accent, (CarDims.ACCENT_STROKE_DP * density).toInt())
            title.setTextColor(p.text); sub.setTextColor(p.sub)
            accept.setTextColor(if (isLight) Color.WHITE else Color.rgb(20, 24, 6))
            accept.background = carPanelBackground(density, 14f, p.accent, p.accent, 0)
            decline.setTextColor(p.text)
            decline.background = carPanelBackground(density, 14f, Color.TRANSPARENT, p.outline, (1.5f * density).toInt())
        }
        if (shownMin != offer.savingMin) {
            shownMin = offer.savingMin
            title.text = "Szybsza trasa −${offer.savingMin} min"
        }
    }

    /** Trafienie stuknięcia: 1 = Zmień, 2 = Ignoruj, 0 = reszta karty, -1 = poza kartą albo karta ukryta. */
    fun hit(x: Float, y: Float): Int {
        if (view.visibility != View.VISIBLE) return -1
        fun inside(v: View): Boolean {
            val loc = IntArray(2)
            v.getLocationInWindow(loc)
            return x >= loc[0] && x <= loc[0] + v.width && y >= loc[1] && y <= loc[1] + v.height
        }
        return when {
            inside(accept) -> 1
            inside(decline) -> 2
            inside(view) -> 0
            else -> -1
        }
    }
}

/**
 * Wąski pasek stanu na mapie auta: komunikat sesji (z wygaszaniem), „Brak GPS” i „Brak sieci”.
 * Który tekst pokazać, rozstrzyga [CarStatusPicker]; tu tylko wygląd.
 */
internal class CarStatusBanner(ctx: Context, private val density: Float) {
    val view = TextView(ctx)
    private var shown: CarBanner? = null
    private var light: Boolean? = null

    init {
        view.textSize = 18f
        view.typeface = carFont(ctx, false, 700)
        view.maxLines = 2
        view.ellipsize = android.text.TextUtils.TruncateAt.END
        view.gravity = Gravity.CENTER_VERTICAL
        view.includeFontPadding = false
        view.setPadding((18 * density).toInt(), (10 * density).toInt(), (18 * density).toInt(), (10 * density).toInt())
        view.visibility = View.GONE
    }

    fun update(banner: CarBanner?, isLight: Boolean, maxWidthPx: Int) {
        if (banner == null) {
            if (view.visibility != View.GONE) view.visibility = View.GONE
            shown = null
            return
        }
        if (banner == shown && light == isLight && view.visibility == View.VISIBLE) return
        shown = banner
        light = isLight
        val p = CarPalette(isLight)
        view.maxWidth = maxWidthPx
        view.text = banner.text
        when (banner.kind) {
            CarBannerKind.MESSAGE -> {
                view.setTextColor(p.text)
                view.carPanel(density, 18f, p.card, p.accent, (CarDims.ACCENT_STROKE_DP * density).toInt())
            }
            CarBannerKind.NO_GPS, CarBannerKind.OFFLINE -> {
                view.setTextColor(Color.WHITE)
                val fill = if (banner.kind == CarBannerKind.NO_GPS) p.danger else Color.rgb(214, 108, 20)
                view.carPanel(density, 18f, fill, fill, 0)
            }
        }
        view.visibility = View.VISIBLE
    }
}
