package com.MapZ.app

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.SweepGradient
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader

/**
 * Obrazy znacznika pojazdu w wyglądzie Cockpit (rysowane raz przy starcie stylu mapy):
 *  - [puck]: strzałka z fasetami (lewa ciemniejsza, prawa jaśniejsza), ciemnym konturem (bez białej obwódki), poświatą i cieniem,
 *  - [beam]: stożek światła przed pojazdem (kierunek jazdy), półprzezroczysty, gaśnie z odległością.
 * Oba obrazy są skierowane „w górę” (północ = 0°); obraca je warstwa mapy na podstawie kierunku jazdy.
 */
object CockpitMarker {

    private val LIME: Int get() = when {
        CockpitMode.amber -> 0xFFF6B53C.toInt()
        CockpitMode.glass -> 0xFFFF7A1A.toInt()
        else -> 0xFFA8DD24.toInt()
    }
    /** Kolor akcentu z przezroczystością [alpha] (0-255) */
    private fun lime(alpha: Int): Int = (alpha shl 24) or (LIME and 0xFFFFFF)

    /**
     * Flaga mety w punkcie końcowym: maszt z falującą szachownicą i białą obwódką (czytelna na jasnej i ciemnej mapie).
     * Siatka 100 × 120, maszt stoi na środku dolnej krawędzi (kotwica „bottom” warstwy), skalowana do [sizePx] szerokości.
     */
    fun flag(sizePx: Int): Bitmap {
        val w = sizePx
        val h = (sizePx * 1.2f).toInt()
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(w / 100f, h / 120f)
        val px = 50f
        // Cień przy podstawie masztu
        c.drawOval(RectF(px - 16f, 111f, px + 16f, 120f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xA0000000.toInt(); maskFilter = BlurMaskFilter(4f, BlurMaskFilter.Blur.NORMAL)
        })
        val cols = 4; val rows = 3; val cw = 11f; val ch = 11f
        val x0 = px + 3f; val y0 = 10f
        fun wave(col: Float) = 3.2f * Math.sin((col * 1.1f).toDouble()).toFloat()
        // Biała obwódka: maszt i cała flaga nieco powiększone
        val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 5f; strokeJoin = Paint.Join.ROUND }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
        val flagPath = Path().apply {
            moveTo(x0, y0)
            var col = 0f
            while (col <= cols) { lineTo(x0 + col * cw, y0 + wave(col)); col += 0.5f }
            lineTo(x0 + cols * cw, y0 + rows * ch + wave(cols.toFloat()))
            col = cols.toFloat()
            while (col >= 0f) { lineTo(x0 + col * cw, y0 + rows * ch + wave(col)); col -= 0.5f }
            close()
        }
        val pole = RectF(px - 3f, 6f, px + 3f, 114f)
        c.drawRoundRect(pole, 3f, 3f, outline)
        c.drawPath(flagPath, outline)
        c.drawRoundRect(pole, 3f, 3f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1C1F24.toInt() })
        c.drawCircle(px, 8f, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = LIME })
        // Szachownica: każda komórka jako czworokąt z falą, żeby flaga wyglądała jak na wietrze
        val dark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF141A06.toInt() }
        c.drawPath(flagPath, fill)
        for (i in 0 until cols) for (j in 0 until rows) {
            if ((i + j) % 2 != 0) continue
            val xa = x0 + i * cw; val xb = x0 + (i + 1) * cw
            val q = Path().apply {
                moveTo(xa, y0 + j * ch + wave(i.toFloat())); lineTo(xb, y0 + j * ch + wave(i + 1f))
                lineTo(xb, y0 + (j + 1) * ch + wave(i + 1f)); lineTo(xa, y0 + (j + 1) * ch + wave(i.toFloat())); close()
            }
            c.drawPath(q, dark)
        }
        return bmp
    }

    /**
     * Pinezka punktu pośredniego: grafitowa kropla z akcentowym pierścieniem i w środku numerem [number] albo,
     * gdy [fuel], dystrybutorem (dodana stacja paliw). Ten sam kształt co [pin], szerokość [sizePx].
     */
    fun viaPin(sizePx: Int, number: Int, fuel: Boolean): Bitmap {
        val h = (sizePx * 1.32f).toInt()
        val bmp = Bitmap.createBitmap(sizePx, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 100f, sizePx / 100f)
        val cx = 50f; val cy = 46f; val r = 34f; val tipY = 122f
        fun drop(radius: Float, tip: Float): Path {
            val d = tip - cy
            val a = Math.acos((radius / d).toDouble())
            val sx = (radius * Math.sin(a)).toFloat()
            val sy = (radius * Math.cos(a)).toFloat()
            return Path().apply {
                moveTo(cx - sx, cy + sy); lineTo(cx, tip); lineTo(cx + sx, cy + sy); close()
                addCircle(cx, cy, radius, Path.Direction.CW)
            }
        }
        c.drawOval(RectF(cx - 17f, tipY - 4f, cx + 17f, tipY + 6f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xA0000000.toInt(); maskFilter = BlurMaskFilter(4f, BlurMaskFilter.Blur.NORMAL)
        })
        c.drawPath(drop(r + 5f, tipY + 4f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        c.drawPath(drop(r, tipY), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1C1F24.toInt() })
        c.drawCircle(cx, cy, r - 6f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = LIME; style = Paint.Style.STROKE; strokeWidth = 4f })
        if (fuel) {
            // Dystrybutor: korpus z oknem, wąż i dysza
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() }
            c.drawRoundRect(RectF(cx - 12f, cy - 15f, cx + 5f, cy + 15f), 3f, 3f, p)
            c.drawRect(RectF(cx - 8.5f, cy - 11f, cx + 1.5f, cy - 3f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1C1F24.toInt() })
            c.drawRect(RectF(cx - 14f, cy + 13f, cx + 7f, cy + 17f), p)
            val hose = Path().apply {
                moveTo(cx + 5f, cy - 8f); lineTo(cx + 12f, cy - 8f); lineTo(cx + 12f, cy + 6f)
            }
            c.drawPath(hose, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 3.2f; strokeJoin = Paint.Join.ROUND })
            c.drawCircle(cx + 12f, cy + 8f, 3.2f, p)
        } else {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt(); textAlign = Paint.Align.CENTER; textSize = 36f
                typeface = MapFonts.numbers(800) ?: android.graphics.Typeface.DEFAULT_BOLD
            }
            c.drawText(number.toString(), cx, cy - (tp.fontMetrics.ascent + tp.fontMetrics.descent) / 2f, tp)
        }
        return bmp
    }

    /**
     * Strzałka pojazdu (premium): ostry grot z fasetami (lewa strona ciemniejsza, prawa jaśniejsza), srebrną obwódką,
     * linią grzbietu z odblaskiem, miękką poświatą w kolorze akcentu i cieniem. Siatka 128 × 128, skalowana do [sizePx].
     */
    /**
     * Znacznik pojazdu wybrany w Ustawieniach: "arrow" = [puck], "bike" = motocykl, "car" = auto (widok z góry, skierowane w górę).
     * Sylwetki mają cień, poświatę w kolorze akcentu i ciemny kontur, jak strzałka.
     */
    fun vehicle(kind: String, sizePx: Int): Bitmap {
        if (kind == "bike") return bike(sizePx)
        if (kind != "car") return puck(sizePx)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 128f, sizePx / 128f)
        val dark = 0xFF0F1216.toInt()
        val body = Path()
        val under = ArrayList<Pair<RectF, Float>>()   // koła i kierownica: pod korpusem
        val over = ArrayList<Pair<RectF, Float>>()    // szyby: nad korpusem
        if (kind == "car") {
            body.addRoundRect(RectF(40f, 12f, 88f, 116f), 18f, 22f, Path.Direction.CW)
            for (y in floatArrayOf(26f, 86f)) {
                under.add(RectF(34f, y, 42f, y + 24f) to 3f)
                under.add(RectF(86f, y, 94f, y + 24f) to 3f)
            }
            over.add(RectF(47f, 34f, 81f, 52f) to 6f)    // przednia szyba
            over.add(RectF(47f, 82f, 81f, 94f) to 5f)    // tylna szyba
        }
        c.save(); c.translate(0f, 5f)
        c.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xC0000000.toInt(); maskFilter = BlurMaskFilter(7f, BlurMaskFilter.Blur.NORMAL) })
        c.restore()
        c.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = lime(0x77); style = Paint.Style.STROKE; strokeWidth = 12f; maskFilter = BlurMaskFilter(8f, BlurMaskFilter.Blur.NORMAL)
        })
        val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dark }
        // Jasny obrys pod ciemnym konturem, jak w strzałce: sylwetka czytelna na każdej drodze
        c.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xF2FFFFFF.toInt(); style = Paint.Style.STROKE; strokeWidth = 11f; strokeJoin = Paint.Join.ROUND })
        for ((r, rad) in under) c.drawRoundRect(r, rad, rad, darkPaint)
        c.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dark; style = Paint.Style.STROKE; strokeWidth = 7f; strokeJoin = Paint.Join.ROUND })
        // Jasne wypełnienie (biel z chłodnym cieniem): na ciemnej mapie odcina się od tła, na jasnej trzyma go ciemny kontur.
        // Kolor marki zostaje w akcentach (kask, pasek na baku), więc znacznik ma dwa wyraźne kolory zamiast jednego.
        c.drawPath(body, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(40f, 12f, 88f, 116f, 0xFFFFFFFF.toInt(), 0xFFC9D3DE.toInt(), Shader.TileMode.CLAMP)
        })
        for ((r, rad) in over) c.drawRoundRect(r, rad, rad, darkPaint)
        c.drawRoundRect(RectF(60f, 24f, 68f, 104f), 3f, 3f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (CockpitMode.amber) 0xFFFFB000.toInt() else LIME; alpha = 200
        })   // pas w kolorze marki wzdłuż auta
        return bmp
    }

    /**
     * Motocykl z góry (dziobem do góry), w proporcjach prawdziwej maszyny: wąskie koła, błotnik, widelec, owiewka z reflektorem,
     * kierownica z lusterkami, zbiornik w kolorze marki, kanapa, boki silnika i podnóżki. Sam motocykl, bez kierowcy.
     * Każda część dostaje jasny obrys i ciemny kontur całej sylwetki, jak strzałka: czytelnie na ciemnej i jasnej mapie.
     */
    private fun bike(sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 128f, sizePx / 128f)
        val dark = 0xFF12161B.toInt()
        val silver = 0xFFE3E8EE.toInt()
        val steel = 0xFF8B95A1.toInt()
        val accent = if (CockpitMode.amber) 0xFFFFB000.toInt() else LIME

        class Part(val path: Path, val color: Int, val stroke: Float = 0f)
        val parts = ArrayList<Part>()
        fun rr(l: Float, t: Float, r: Float, b: Float, rad: Float, col: Int) {
            parts.add(Part(Path().apply { addRoundRect(RectF(l, t, r, b), rad, rad, Path.Direction.CW) }, col))
        }
        fun oval(cx: Float, cy: Float, rx: Float, ry: Float, col: Int) {
            parts.add(Part(Path().apply { addOval(RectF(cx - rx, cy - ry, cx + rx, cy + ry), Path.Direction.CW) }, col))
        }
        fun line(w: Float, col: Int, vararg xy: Float) {
            parts.add(Part(Path().apply { moveTo(xy[0], xy[1]); var i = 2; while (i < xy.size) { lineTo(xy[i], xy[i + 1]); i += 2 } }, col, w))
        }
        // Wielokąt z zaokrąglonymi rogami: dwa kroki cięcia narożników (Chaikin)
        fun poly(col: Int, vararg xy: Float) {
            var pts = List(xy.size / 2) { xy[it * 2] to xy[it * 2 + 1] }
            repeat(2) {
                val out = ArrayList<Pair<Float, Float>>()
                for (i in pts.indices) {
                    val p = pts[i]; val q = pts[(i + 1) % pts.size]
                    out.add((0.75f * p.first + 0.25f * q.first) to (0.75f * p.second + 0.25f * q.second))
                    out.add((0.25f * p.first + 0.75f * q.first) to (0.25f * p.second + 0.75f * q.second))
                }
                pts = out
            }
            parts.add(Part(Path().apply { moveTo(pts[0].first, pts[0].second); for (i in 1 until pts.size) lineTo(pts[i].first, pts[i].second); close() }, col))
        }

        // Tył: wydech, tylna opona, tył z kanapą, światło
        line(3.4f, steel, 76.5f, 92f, 77.5f, 113f)
        rr(58.5f, 95f, 69.5f, 125f, 5.5f, dark)
        poly(silver, 55f, 84f, 73f, 84f, 71f, 100f, 67.5f, 112f, 60.5f, 112f, 57f, 100f)
        rr(60.5f, 108f, 67.5f, 111.5f, 1.7f, 0xFFFF3B30.toInt())
        // Przód: opona, błotnik, widelec, owiewka z reflektorem
        rr(60.5f, 3f, 67.5f, 36f, 3.5f, dark)
        rr(58.2f, 8.5f, 69.8f, 25f, 5.2f, silver)
        line(2.4f, steel, 61.4f, 26f, 61.4f, 44f)
        line(2.4f, steel, 66.6f, 26f, 66.6f, 44f)
        poly(silver, 64f, 27f, 69.5f, 33f, 72.5f, 42f, 71f, 50f, 57f, 50f, 55.5f, 42f, 58.5f, 33f)
        oval(64f, 36.5f, 3.4f, 2.6f, 0xFFFFF1A8.toInt())
        // Kierownica z lusterkami i manetkami (lewa i lustrzana prawa strona)
        line(2.4f, dark, 44f, 46.2f, 53f, 42.5f, 64f, 42f)
        line(2.4f, dark, 84f, 46.2f, 75f, 42.5f, 64f, 42f)
        line(1.3f, dark, 48.5f, 43.2f, 46.5f, 36.5f)
        line(1.3f, dark, 79.5f, 43.2f, 81.5f, 36.5f)
        oval(46f, 33.6f, 3.5f, 2.2f, dark)
        oval(82f, 33.6f, 3.5f, 2.2f, dark)
        // Boki silnika i podnóżki
        oval(51.2f, 78f, 3.2f, 6f, steel)
        oval(76.8f, 78f, 3.2f, 6f, steel)
        oval(50f, 91f, 3.6f, 1.8f, dark)
        oval(78f, 91f, 3.6f, 1.8f, dark)
        // Zbiornik w kolorze marki z korkiem, potem kanapa i manetki
        poly(accent, 64f, 44f, 72.5f, 47.5f, 76f, 56f, 74.5f, 66f, 71f, 75f, 57f, 75f, 53.5f, 66f, 52f, 56f, 55.5f, 47.5f)
        oval(64f, 51.5f, 3.1f, 2.3f, dark)
        poly(0xFF2A323C.toInt(), 58f, 73f, 70f, 73f, 72.5f, 83f, 70.5f, 95f, 57.5f, 95f, 55.5f, 83f)
        oval(43.5f, 46.2f, 2.6f, 2.1f, dark)
        oval(84.5f, 46.2f, 2.6f, 2.1f, dark)

        // Pędzel części: wypełnienie albo kreska; extra poszerza o obrys (FILL_AND_STROKE ze zaokrągleniem = obrys całej sylwetki)
        fun paint(part: Part, extra: Float, color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeJoin = Paint.Join.ROUND; strokeCap = Paint.Cap.ROUND
            if (part.stroke > 0f) { style = Paint.Style.STROKE; strokeWidth = part.stroke + extra }
            else { style = if (extra > 0f) Paint.Style.FILL_AND_STROKE else Paint.Style.FILL; strokeWidth = extra }
        }
        // Cień, potem poświata w kolorze marki
        val blurShadow = BlurMaskFilter(7f, BlurMaskFilter.Blur.NORMAL)
        c.save(); c.translate(0f, 5f)
        for (pt in parts) c.drawPath(pt.path, paint(pt, 4f, 0xC0000000.toInt()).apply { maskFilter = blurShadow })
        c.restore()
        val glow = BlurMaskFilter(8f, BlurMaskFilter.Blur.NORMAL)
        for (pt in parts) c.drawPath(pt.path, paint(pt, 10f, lime(0x66)).apply { maskFilter = glow })
        // Jasny obrys, ciemny kontur, na końcu kolory części
        for (pt in parts) c.drawPath(pt.path, paint(pt, 10f, 0xF2FFFFFF.toInt()))
        for (pt in parts) c.drawPath(pt.path, paint(pt, 4.8f, dark))
        for (pt in parts) c.drawPath(pt.path, paint(pt, 0f, pt.color))
        return bmp
    }

    /** Skala znacznika na mapie względem strzałki: sylwetki są smuklejsze od grotu, więc rysujemy je większe (jak w Mapach Google). */
    fun vehicleScale(kind: String): Float = when (kind) {
        "bike" -> 1.45f
        "car" -> 1.35f
        else -> 1f
    }

    /**
     * Strzałka pozycji w stylu Szkło (`map.navigationPuck` z motocockpit_*.json): niebieskie fasety (lewa ciemniejsza),
     * biała obwódka i niebieska poświata; kształt i rozmiar jak w zwykłej strzałce.
     */
    private fun glassPuck(sizePx: Int): Bitmap {
        val light = CockpitMode.light
        val leftC = if (light) 0xFF1D63ED.toInt() else 0xFF1E6BFF.toInt()
        val rightC = if (light) 0xFF38BDF8.toInt() else 0xFF4DB8FF.toInt()
        val haloC = if (light) 0xFF0EA5E9.toInt() else 0xFF38BDF8.toInt()
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 128f, sizePx / 128f)
        val tipX = 64f; val tipY = 14f
        val wlX = 28f; val wrX = 100f; val wingY = 110f
        val notchY = 88f
        val arrow = Path().apply {
            moveTo(tipX, tipY); lineTo(wrX, wingY); lineTo(tipX, notchY); lineTo(wlX, wingY); close()
        }
        val round = android.graphics.CornerPathEffect(5f)
        c.save()
        c.translate(0f, 5f)
        c.drawPath(arrow, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xB0000000.toInt(); pathEffect = round
            maskFilter = BlurMaskFilter(7f, BlurMaskFilter.Blur.NORMAL)
        })
        c.restore()
        c.drawPath(arrow, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = (0x99 shl 24) or (haloC and 0xFFFFFF); pathEffect = round
            style = Paint.Style.STROKE; strokeWidth = 13f; strokeJoin = Paint.Join.ROUND
            maskFilter = BlurMaskFilter(8f, BlurMaskFilter.Blur.NORMAL)
        })
        c.drawPath(arrow, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFFFFFFF.toInt(); pathEffect = round
            style = Paint.Style.STROKE; strokeWidth = 10f; strokeJoin = Paint.Join.ROUND
        })
        val left = Path().apply { moveTo(tipX, tipY); lineTo(tipX, notchY); lineTo(wlX, wingY); close() }
        val right = Path().apply { moveTo(tipX, tipY); lineTo(wrX, wingY); lineTo(tipX, notchY); close() }
        c.drawPath(left, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = leftC; pathEffect = round })
        c.drawPath(right, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = rightC; pathEffect = round })
        c.drawLine(tipX, tipY + 6f, tipX, notchY - 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x80FFFFFF.toInt(); strokeWidth = 1.6f; strokeCap = Paint.Cap.ROUND
        })
        return bmp
    }

    fun puck(sizePx: Int): Bitmap {
        if (CockpitMode.glass) return glassPuck(sizePx)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 128f, sizePx / 128f)

        val amber = CockpitMode.amber
        val tipX = 64f; val tipY = 14f
        val wlX = 28f; val wrX = 100f; val wingY = 110f
        val notchY = 88f
        val arrow = Path().apply {
            moveTo(tipX, tipY); lineTo(wrX, wingY); lineTo(tipX, notchY); lineTo(wlX, wingY); close()
        }
        val round = android.graphics.CornerPathEffect(5f)

        // Cień pod grotem (przesunięty w dół, rozmyty)
        c.save()
        c.translate(0f, 5f)
        c.drawPath(arrow, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xC0000000.toInt(); pathEffect = round
            maskFilter = BlurMaskFilter(7f, BlurMaskFilter.Blur.NORMAL)
        })
        c.restore()
        // Poświata w kolorze akcentu wokół grotu
        c.drawPath(arrow, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (amber) 0x88FFB000.toInt() else lime(0x77); pathEffect = round
            style = Paint.Style.STROKE; strokeWidth = 12f; strokeJoin = Paint.Join.ROUND
            maskFilter = BlurMaskFilter(8f, BlurMaskFilter.Blur.NORMAL)
        })
        // Jasny obrys na zewnątrz ciemnego konturu: znacznik odcina się od każdej drogi i tła
        c.drawPath(arrow, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xF2FFFFFF.toInt(); pathEffect = round
            style = Paint.Style.STROKE; strokeWidth = 12f; strokeJoin = Paint.Join.ROUND
        })
        // Cienki ciemny kontur między jasnym obrysem a wypełnieniem
        c.drawPath(arrow, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF0F1216.toInt(); pathEffect = round
            style = Paint.Style.STROKE; strokeWidth = 7f; strokeJoin = Paint.Join.ROUND
        })
        // Fasety: lewa ciemniejsza, prawa jaśniejsza
        val left = Path().apply { moveTo(tipX, tipY); lineTo(tipX, notchY); lineTo(wlX, wingY); close() }
        val right = Path().apply { moveTo(tipX, tipY); lineTo(wrX, wingY); lineTo(tipX, notchY); close() }
        c.drawPath(left, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(wlX, wingY, tipX, tipY,
                if (amber) 0xFF8F5A08.toInt() else 0xFF5E8410.toInt(), LIME, Shader.TileMode.CLAMP)
            pathEffect = round
        })
        c.drawPath(right, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(wrX, wingY, tipX, tipY,
                if (amber) 0xFFFFC85A.toInt() else 0xFFB9EA40.toInt(),
                if (amber) 0xFFFFEBBE.toInt() else 0xFFEAFBA0.toInt(), Shader.TileMode.CLAMP)
            pathEffect = round
        })
        // Odblask na grzbiecie i przy czubku
        c.drawLine(tipX, tipY + 6f, tipX, notchY - 4f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x99FFFFFF.toInt(); strokeWidth = 1.8f; strokeCap = Paint.Cap.ROUND
        })
        c.save()
        c.clipPath(arrow)
        c.drawOval(RectF(tipX - 20f, tipY - 4f, tipX + 20f, tipY + 40f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, tipY, 0f, tipY + 40f, 0x55FFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP)
        })
        c.restore()
        return bmp
    }

    /**
     * Pinezka punktu trasy w stylu Cockpit (czubek na dole, białe obramowanie, cień pod czubkiem).
     * [dest] = cel: limonkowa z szachownicą mety; inaczej punkt pośredni: grafitowa z limonkowym pierścieniem.
     * Szerokość [sizePx], wysokość ok. 1,32 × szerokości; kotwica obrazu to dół (czubek).
     */
    fun pin(sizePx: Int, dest: Boolean): Bitmap {
        val h = (sizePx * 1.32f).toInt()
        val bmp = Bitmap.createBitmap(sizePx, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 100f, sizePx / 100f)
        val cx = 50f; val cy = 46f; val r = 34f; val tipY = 122f

        fun drop(radius: Float, tip: Float): Path {
            val d = tip - cy
            val a = Math.acos((radius / d).toDouble())
            val sx = (radius * Math.sin(a)).toFloat()
            val sy = (radius * Math.cos(a)).toFloat()
            return Path().apply {
                moveTo(cx - sx, cy + sy); lineTo(cx, tip); lineTo(cx + sx, cy + sy); close()
                addCircle(cx, cy, radius, Path.Direction.CW)
            }
        }

        // Cień pod czubkiem
        c.drawOval(RectF(cx - 17f, tipY - 4f, cx + 17f, tipY + 6f), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xA0000000.toInt()
            maskFilter = BlurMaskFilter(4f, BlurMaskFilter.Blur.NORMAL)
        })
        c.drawPath(drop(r + 5f, tipY + 4f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        c.drawPath(drop(r, tipY), Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (dest) LIME else 0xFF1C1F24.toInt()
        })

        if (dest) {
            // Szachownica mety 4 × 4 pośrodku główki
            val n = 4
            val cell = 8f
            val x0 = cx - n * cell / 2f
            val y0 = cy - n * cell / 2f
            val dark = Paint().apply { color = 0xFF141A06.toInt() }
            val light = Paint().apply { color = 0xFFFFFFFF.toInt() }
            for (i in 0 until n) for (j in 0 until n) {
                c.drawRect(x0 + i * cell, y0 + j * cell, x0 + (i + 1) * cell, y0 + (j + 1) * cell,
                    if ((i + j) % 2 == 0) dark else light)
            }
        } else {
            c.drawCircle(cx, cy, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = LIME; style = Paint.Style.STROKE; strokeWidth = 7f
            })
            c.drawCircle(cx, cy, 5f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        }
        return bmp
    }

    /**
     * Okrągły znacznik zapisanego miejsca na mapie: grafitowa tarcza z białą obwódką i limonkową ikoną
     * ([work] = teczka dla pracy, inaczej domek). Kwadrat [sizePx] × [sizePx], kotwica pośrodku.
     */
    fun badge(sizePx: Int, work: Boolean, star: Boolean = false): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 100f, sizePx / 100f)
        c.drawCircle(50f, 54f, 43f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xA0000000.toInt()
            maskFilter = BlurMaskFilter(5f, BlurMaskFilter.Blur.NORMAL)
        })
        c.drawCircle(50f, 50f, 44f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        c.drawCircle(50f, 50f, 39f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(50f, 38f, 52f, 0xFF2E343D.toInt(), 0xFF14171C.toInt(), Shader.TileMode.CLAMP)
        })
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = LIME
            style = Paint.Style.STROKE
            strokeWidth = 5.5f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val g = Path()
        if (star) {
            // Gwiazdka ulubionego miejsca: pięć ramion, wypełniona półprzezroczystym akcentem
            val rOut = 22f; val rIn = 9.5f
            for (i in 0 until 10) {
                val r = if (i % 2 == 0) rOut else rIn
                val a = Math.toRadians(-90.0 + 36.0 * i)
                val x = 50f + r * Math.cos(a).toFloat(); val y = 52f + r * Math.sin(a).toFloat()
                if (i == 0) g.moveTo(x, y) else g.lineTo(x, y)
            }
            g.close()
            c.drawPath(g, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = lime(0x55) })
        } else if (work) {
            g.addRoundRect(RectF(27f, 40f, 73f, 70f), 6f, 6f, Path.Direction.CW)
            g.moveTo(40f, 40f); g.lineTo(40f, 32f); g.lineTo(60f, 32f); g.lineTo(60f, 40f)
            g.moveTo(27f, 55f); g.lineTo(73f, 55f)
        } else {
            g.moveTo(25f, 51f); g.lineTo(50f, 29f); g.lineTo(75f, 51f)
            g.moveTo(32f, 46f); g.lineTo(32f, 70f); g.lineTo(68f, 70f); g.lineTo(68f, 46f)
            g.moveTo(44f, 70f); g.lineTo(44f, 56f); g.lineTo(56f, 56f); g.lineTo(56f, 70f)
        }
        c.drawPath(g, line)
        return bmp
    }

    /**
     * Plakietka stałej ikony kategorii POI na mapie: grafitowa tarcza z jasną obwódką i znakiem [glyph] (emoji) pośrodku.
     * Kwadrat [sizePx] × [sizePx], kotwica pośrodku.
     */
    fun poiBadge(sizePx: Int, glyph: String): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.scale(sizePx / 100f, sizePx / 100f)
        c.drawCircle(50f, 54f, 42f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xA0000000.toInt(); maskFilter = BlurMaskFilter(5f, BlurMaskFilter.Blur.NORMAL)
        })
        c.drawCircle(50f, 50f, 44f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFFFFF.toInt() })
        c.drawCircle(50f, 50f, 38f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1C1F24.toInt() })
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER; textSize = 46f }
        c.drawText(glyph, 50f, 50f - (tp.fontMetrics.ascent + tp.fontMetrics.descent) / 2f, tp)
        return bmp
    }

    /** Stożek światła przed pojazdem (kąt ok. 68°), w limonkowym kolorze, gasnący z odległością. Siatka [sizePx] × [sizePx]. */
    /** Kolor stożka światła: w Szkle niebieski jak strzałka pozycji, inaczej akcent stylu. */
    private fun beamC(alpha: Int): Int =
        if (CockpitMode.glass) (alpha shl 24) or ((if (CockpitMode.light) 0x0EA5E9 else 0x38BDF8)) else lime(alpha)

    fun beam(sizePx: Int): Bitmap {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val cx = sizePx / 2f
        val cy = sizePx / 2f
        val r = sizePx * 0.47f
        val wedge = Path().apply {
            moveTo(cx, cy)
            arcTo(RectF(cx - r, cy - r, cx + r, cy + r), -90f - 34f, 68f)
            close()
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, r,
                intArrayOf(beamC(0x99), beamC(0x44), beamC(0x00)),
                floatArrayOf(0.12f, 0.55f, 1f), Shader.TileMode.CLAMP
            )
        }
        c.drawPath(wedge, paint)
        return bmp
    }
}