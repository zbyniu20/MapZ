package com.MapZ.app

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.res.ResourcesCompat
import org.maplibre.android.style.expressions.Expression
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

// =====================================================================
// MapZ Cockpit: trasa kolorowana krętością, telemetria, obraz przejazdu
// =====================================================================

const val CURVY_COOL = "#4DA3FF"    // prosto
val CURVY_MID: String get() = MapLayers.brandHex()     // kręto (akcent: limonka lub bursztyn)
const val CURVY_HOT = "#FF4D3D"     // bardzo kręto
/** Szkło: prosty odcinek to cyjan (`map.route.upcoming*` z motocockpit_*.json), kręty pomarańcz (`brandHex`). */
const val GLASS_COOL_DARK = "#00C8FF"
const val GLASS_COOL_LIGHT = "#0284C7"

/** Kolor linii trasy zależny od krętości odcinka (właściwość „c”: 0 prosto, 1 kręto, 2 bardzo kręto). */
fun curvyColor(): Expression = Expression.match(
    Expression.toNumber(Expression.get("c")),
    Expression.color(android.graphics.Color.parseColor(CURVY_MID)),
    Expression.stop(0, Expression.color(android.graphics.Color.parseColor(if (CockpitMode.glass) GLASS_COOL_DARK else CURVY_COOL))),
    Expression.stop(2, Expression.color(android.graphics.Color.parseColor(CURVY_HOT)))
)

/** Trasa podzielona na odcinki według krętości (do rysowania kolorami). */
fun curvySegments(route: RouteResult?): FeatureCollection {
    val pts = route?.points ?: return FeatureCollection.fromFeatures(emptyList<Feature>())
    if (pts.size < 2) return FeatureCollection.fromFeatures(emptyList<Feature>())
    val eng = NavigationEngine(route)
    val curves = eng.curves
    val feats = mutableListOf<Feature>()
    var cur = mutableListOf<Point>()
    var curCat = -1
    var j = 0
    for (i in pts.indices) {
        val a = eng.alongOfIndex(i)
        while (j < curves.size && curves[j].endAlongM + 10.0 < a) j++
        val c = if (j < curves.size && a >= curves[j].startAlongM - 10.0) (if (curves[j].verySharp) 2 else 1) else 0
        val p = Point.fromLngLat(pts[i].lon, pts[i].lat)
        if (curCat != -1 && c != curCat) {
            cur.add(p)
            if (cur.size >= 2) feats.add(Feature.fromGeometry(LineString.fromLngLats(cur)).also { it.addNumberProperty("c", curCat) })
            cur = mutableListOf(p)
        } else {
            cur.add(p)
        }
        curCat = c
    }
    if (cur.size >= 2) feats.add(Feature.fromGeometry(LineString.fromLngLats(cur)).also { it.addNumberProperty("c", curCat) })
    return FeatureCollection.fromFeatures(feats)
}

/** Krętość nagranego śladu: kategoria (0/1/2) dla każdego odcinka między kolejnymi punktami. */
fun rideCurviness(points: List<GeoPoint>): List<Int> {
    if (points.size < 3) return List(max(0, points.size - 1)) { 0 }
    val out = MutableList(points.size - 1) { 0 }
    for (i in 1 until points.size - 1) {
        val b1 = Geo.bearing(points[i - 1], points[i])
        val b2 = Geo.bearing(points[i], points[i + 1])
        var turn = abs(b2 - b1) % 360.0
        if (turn > 180.0) turn = 360.0 - turn
        val len = Geo.distance(points[i - 1], points[i]) + Geo.distance(points[i], points[i + 1])
        val perHundred = if (len > 1.0) turn / len * 100.0 else 0.0
        val c = when {
            perHundred > 30.0 -> 2
            perHundred > 10.0 -> 1
            else -> 0
        }
        out[i - 1] = max(out[i - 1], c)
        out[i] = max(out[i], c)
    }
    return out
}

/** Liczba zakrętów w śladzie (wejścia w kręty odcinek). */
fun rideCurveCount(cats: List<Int>): Int {
    var n = 0
    var prev = 0
    for (c in cats) {
        if (c > 0 && prev == 0) n++
        prev = c
    }
    return n
}

/** Obraz przejazdu (telemetria) do udostępnienia znajomym. */
object RideShare {

    fun share(context: Context, ride: Ride): Boolean {
        return try {
            val bmp = render(context, ride)
            val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm", Locale.US).format(Date(ride.points.firstOrNull()?.t ?: 0L))
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "MapZ-przejazd-$stamp.png")
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= 29) put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/MapZ")
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            context.contentResolver.openOutputStream(uri)?.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            val send = Intent(Intent.ACTION_SEND)
                .setType("image/png")
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(Intent.createChooser(send, "Udostępnij przejazd").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (e: Exception) {
            false
        }
    }

    private fun render(context: Context, ride: Ride): Bitmap {
        val w = 1080
        val h = 1350
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        c.drawColor(android.graphics.Color.rgb(14, 17, 21))
        val numFont = ResourcesCompat.getFont(context, R.font.barlow_condensed_bold) ?: Typeface.DEFAULT_BOLD
        val txtFont = ResourcesCompat.getFont(context, R.font.inter_semibold) ?: Typeface.DEFAULT
        val accent = android.graphics.Color.parseColor(CURVY_MID)
        val dim = android.graphics.Color.rgb(169, 175, 184)

        val label = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = txtFont; textSize = 34f; color = accent; letterSpacing = 0.12f }
        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = txtFont; textSize = 44f; color = android.graphics.Color.WHITE }
        c.drawText("MAPZ · TELEMETRIA PRZEJAZDU", 72f, 120f, label)
        val date = SimpleDateFormat("EEEE, d MMMM yyyy · HH:mm", Locale.forLanguageTag("pl-PL"))
            .format(Date(ride.points.firstOrNull()?.t ?: 0L))
        c.drawText(date, 72f, 180f, title)

        // Plan trasy (jak plan toru) na siatce
        val box = RectF(72f, 240f, w - 72f, 840f)
        val panel = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(21, 24, 29) }
        c.drawRoundRect(box, 48f, 48f, panel)
        val grid = Paint().apply { color = android.graphics.Color.rgb(29, 33, 39); strokeWidth = 2f }
        var gx = box.left + 120f
        while (gx < box.right) { c.drawLine(gx, box.top, gx, box.bottom, grid); gx += 120f }
        var gy = box.top + 120f
        while (gy < box.bottom) { c.drawLine(box.left, gy, box.right, gy, grid); gy += 120f }
        val shape = simplifyShape(ride.points.map { GeoPoint(it.lat, it.lon) }, 400)
        if (shape.size >= 2) {
            val k = Math.cos(Math.toRadians(shape.first().lat))
            val xs = shape.map { it.lon * k }
            val ys = shape.map { it.lat }
            val minX = xs.min(); val maxX = xs.max(); val minY = ys.min(); val maxY = ys.max()
            val span = maxOf(maxX - minX, maxY - minY).coerceAtLeast(1e-9)
            val inner = RectF(box.left + 60f, box.top + 60f, box.right - 60f, box.bottom - 60f)
            val scale = minOf(inner.width(), inner.height()) / span
            val offX = inner.left + (inner.width() - ((maxX - minX) * scale).toFloat()) / 2f
            val offY = inner.top + (inner.height() - ((maxY - minY) * scale).toFloat()) / 2f
            fun px(i: Int) = Pair(offX + ((xs[i] - minX) * scale).toFloat(), offY + ((maxY - ys[i]) * scale).toFloat())
            val cats = rideCurviness(shape)
            val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE; strokeWidth = 36f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
                color = accent; alpha = 36
            }
            val path = Path()
            shape.indices.forEach { i -> val (x, y) = px(i); if (i == 0) path.moveTo(x, y) else path.lineTo(x, y) }
            c.drawPath(path, glow)
            val seg = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 12f; strokeCap = Paint.Cap.ROUND }
            for (i in 0 until shape.size - 1) {
                seg.color = when (cats.getOrElse(i) { 0 }) {
                    2 -> android.graphics.Color.parseColor(CURVY_HOT)
                    1 -> accent
                    else -> android.graphics.Color.parseColor(CURVY_COOL)
                }
                val (x1, y1) = px(i); val (x2, y2) = px(i + 1)
                c.drawLine(x1, y1, x2, y2, seg)
            }
            val (sx, sy) = px(0)
            c.drawCircle(sx, sy, 16f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE })
        }

        // Liczby
        val st = ride.stats()
        val cats = rideCurviness(simplifyShape(ride.points.map { GeoPoint(it.lat, it.lon) }, 400))
        val tiles = listOf(
            "DYSTANS" to formatKm(st.distanceM),
            "CZAS JAZDY" to formatDuration(st.movingMs),
            "ŚREDNIA" to "${Math.round(st.avgKmh)} km/h",
            "MAKS." to "${Math.round(st.maxKmh)} km/h",
            "PODJAZDY" to "${Math.round(st.gainM)} m",
            "ZAKRĘTY" to "${rideCurveCount(cats)}"
        )
        val tLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = txtFont; textSize = 28f; color = dim; letterSpacing = 0.1f }
        val tValue = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = numFont; textSize = 76f; color = android.graphics.Color.WHITE }
        val tileW = (w - 72f * 2 - 24f * 2) / 3f
        tiles.forEachIndexed { i, (l, v) ->
            val col = i % 3
            val row = i / 3
            val x = 72f + col * (tileW + 24f)
            val y = 880f + row * 200f
            c.drawRoundRect(RectF(x, y, x + tileW, y + 176f), 36f, 36f, panel)
            c.drawText(l, x + 28f, y + 52f, tLabel)
            tValue.color = if (l == "MAKS.") accent else android.graphics.Color.WHITE
            c.drawText(v, x + 28f, y + 140f, tValue)
        }
        val foot = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = txtFont; textSize = 30f; color = dim }
        c.drawText("Nagrane w MapZ", 72f, h - 60f, foot)
        return bmp
    }
}
