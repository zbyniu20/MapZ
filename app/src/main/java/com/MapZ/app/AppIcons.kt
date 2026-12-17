package com.MapZ.app

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.ImageVector.Builder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Autorskie ikony MotoNav. Rysowane jako wektory (ostre w każdym rozmiarze).
 * Styl: linia 2 px, zaokrąglone końce, a w kilku przypadkach wypełnienie.
 * Kolor ustawia miejsce użycia (tint), więc ikony działają w jasnym i ciemnym motywie.
 */
object AppIcon {

    val Home: ImageVector by lazy { icon("Home") {
        outline(listOf(3f to 11f, 12f to 4f, 21f to 11f))
        outline(listOf(5f to 10f, 5f to 20f, 19f to 20f, 19f to 10f))
        outline(listOf(10f to 20f, 10f to 14f, 14f to 14f, 14f to 20f))
    } }

    val Work: ImageVector by lazy { icon("Work") {
        outline(listOf(3f to 8f, 21f to 8f, 21f to 20f, 3f to 20f), closed = true)
        outline(listOf(9f to 8f, 9f to 5f, 15f to 5f, 15f to 8f))
    } }

    val Star: ImageVector by lazy { icon("Star") {
        fill(listOf(12f to 3f, 14.9f to 9.1f, 21.5f to 9.8f, 16.6f to 14.3f, 18f to 21f,
            12f to 17.6f, 6f to 21f, 7.4f to 14.3f, 2.5f to 9.8f, 9.1f to 9.1f))
    } }

    val Search: ImageVector by lazy { icon("Search") {
        outline(circle(10.5f, 10.5f, 6.5f), closed = true)
        outline(listOf(15.5f to 15.5f, 21f to 21f))
    } }

    val Menu: ImageVector by lazy { icon("Menu") {
        outline(listOf(3f to 6f, 21f to 6f))
        outline(listOf(3f to 12f, 21f to 12f))
        outline(listOf(3f to 18f, 21f to 18f))
    } }

    val History: ImageVector by lazy { icon("History") {
        outline(circle(12f, 12f, 9f), closed = true)
        outline(listOf(12f to 7f, 12f to 12f, 16f to 14f))
    } }

    val Settings: ImageVector by lazy { icon("Settings") {
        outline(listOf(3f to 6f, 21f to 6f))
        outline(listOf(3f to 12f, 21f to 12f))
        outline(listOf(3f to 18f, 21f to 18f))
        outline(circle(8f, 6f, 2.5f), closed = true)
        outline(circle(16f, 12f, 2.5f), closed = true)
        outline(circle(10f, 18f, 2.5f), closed = true)
    } }

    val Route: ImageVector by lazy { icon("Route") {
        outline(listOf(6f to 18f, 12f to 12f, 18f to 6f))
        fill(circle(6f, 18f, 3f))
        fill(circle(18f, 6f, 3f))
    } }

    val Loop: ImageVector by lazy { icon("Loop") {
        outline(arc(12f, 12f, 8f, -60f, 240f, 28))
        // grot strzałki na końcu łuku
        outline(listOf(19f to 6f, 20f to 11f, 14.5f to 9f), closed = false)
    } }

    val Add: ImageVector by lazy { icon("Add") {
        outline(listOf(12f to 5f, 12f to 19f))
        outline(listOf(5f to 12f, 19f to 12f))
    } }

    val Close: ImageVector by lazy { icon("Close") {
        outline(listOf(6f to 6f, 18f to 18f))
        outline(listOf(18f to 6f, 6f to 18f))
    } }

    val Play: ImageVector by lazy { icon("Play") {
        fill(listOf(8f to 5f, 19f to 12f, 8f to 19f), closed = true)
    } }

    val Locate: ImageVector by lazy { icon("Locate") {
        outline(circle(12f, 12f, 7f), closed = true)
        outline(circle(12f, 12f, 2f), closed = true)
        outline(listOf(12f to 2f, 12f to 5f))
        outline(listOf(12f to 19f, 12f to 22f))
        outline(listOf(2f to 12f, 5f to 12f))
        outline(listOf(19f to 12f, 22f to 12f))
    } }

    /** Pobieranie (mapy offline): strzałka w dół do tacki. Inna niż celownik GPS (Locate). */
    val Download: ImageVector by lazy { icon("Download") {
        outline(listOf(12f to 3f, 12f to 14f))
        outline(listOf(7f to 9.5f, 12f to 14.5f, 17f to 9.5f))
        outline(listOf(4f to 15f, 4f to 20f, 20f to 20f, 20f to 15f))
    } }

    val Pin: ImageVector by lazy { icon("Pin") {
        outline(pinOutline(12f, 9f, 6.5f), closed = true)
        outline(circle(12f, 9f, 2.2f), closed = true)
    } }

    val Delete: ImageVector by lazy { icon("Delete") {
        outline(listOf(4f to 7f, 20f to 7f))
        outline(listOf(9f to 7f, 9f to 4f, 15f to 4f, 15f to 7f))
        outline(listOf(6f to 7f, 7f to 21f, 17f to 21f, 18f to 7f), closed = true)
    } }

    val Volume: ImageVector by lazy { icon("Volume") {
        fill(listOf(4f to 9f, 8f to 9f, 13f to 5f, 13f to 19f, 8f to 15f, 4f to 15f))
        outline(arc(13f, 12f, 4f, -45f, 45f, 10))
        outline(arc(13f, 12f, 7.5f, -50f, 50f, 14))
    } }

    val VolumeOff: ImageVector by lazy { icon("VolumeOff") {
        fill(listOf(4f to 9f, 8f to 9f, 13f to 5f, 13f to 19f, 8f to 15f, 4f to 15f))
        outline(listOf(16f to 9f, 22f to 15f))
        outline(listOf(22f to 9f, 16f to 15f))
    } }

    val Fuel: ImageVector by lazy { icon("Fuel") {
        outline(listOf(5f to 21f, 5f to 5f, 6f to 3f, 13f to 3f, 14f to 5f, 14f to 21f))
        outline(listOf(3f to 21f, 16f to 21f))
        outline(listOf(7f to 7f, 12f to 7f, 12f to 11f, 7f to 11f), closed = true)
        outline(listOf(14f to 9f, 17f to 9f, 18f to 10f, 18f to 17f, 19.5f to 18.5f, 21f to 17f, 21f to 8f, 18f to 5f))
    } }

    val ChevronRight: ImageVector by lazy { icon("ChevronRight") {
        outline(listOf(9f to 5f, 16f to 12f, 9f to 19f))
    } }

    val Back: ImageVector by lazy { icon("Back") {
        outline(listOf(19f to 12f, 5f to 12f))
        outline(listOf(11f to 6f, 5f to 12f, 11f to 18f))
    } }

    /** Trójkąt ostrzegawczy z wykrzyknikiem. */
    val Warning: ImageVector by lazy { icon("Warning") {
        outline(listOf(12f to 3.5f, 21.5f to 20f, 2.5f to 20f), closed = true)
        outline(listOf(12f to 10f, 12f to 14f))
        fill(circle(12f, 17.1f, 1.1f))
    } }

    /** Fotoradar / odcinkowy pomiar prędkości. */
    val Camera: ImageVector by lazy { icon("Camera") {
        outline(listOf(3f to 8f, 8f to 8f, 9.5f to 5.5f, 14.5f to 5.5f, 16f to 8f, 21f to 8f, 21f to 19f, 3f to 19f), closed = true)
        outline(circle(12f, 13.5f, 3.2f), closed = true)
    } }

    /** Samochód (korki, utrudnienia). */
    val Car: ImageVector by lazy { icon("Car") {
        outline(listOf(3f to 17f, 3f to 12f, 5.5f to 7f, 18.5f to 7f, 21f to 12f, 21f to 17f), closed = true)
        outline(listOf(3f to 12f, 21f to 12f))
        fill(circle(7.5f, 17f, 1.8f))
        fill(circle(16.5f, 17f, 1.8f))
    } }

    val Folder: ImageVector by lazy { icon("Folder") {
        outline(listOf(3f to 6f, 9f to 6f, 11f to 8.5f, 21f to 8.5f, 21f to 19f, 3f to 19f), closed = true)
    } }

    /** Strzałka nawigacji (jedź do celu). */
    val Navigate: ImageVector by lazy { icon("Navigate") {
        fill(listOf(12f to 3f, 19f to 20f, 12f to 16f, 5f to 20f))
    } }

    /** Restauracje: widelec i nóż. */
    val Food: ImageVector by lazy { icon("Food") {
        outline(listOf(4f to 3f, 4f to 9f, 8f to 9f, 8f to 3f))
        outline(listOf(6f to 9f, 6f to 21f))
        outline(listOf(16f to 21f, 16f to 3f, 19f to 6f, 19f to 14f, 16f to 14f))
    } }

    /** Kawiarnie: filiżanka z parą. */
    val Cafe: ImageVector by lazy { icon("Cafe") {
        outline(listOf(4f to 9f, 4f to 15f, 7f to 19f, 14f to 19f, 17f to 15f, 17f to 9f), closed = true)
        outline(arc(17f, 12f, 3f, -90f, 90f, 10))
        outline(listOf(8f to 3f, 8f to 6f))
        outline(listOf(12f to 3f, 12f to 6f))
    } }

    /** Parking (litera P w ramce). */
    val Parking: ImageVector by lazy { icon("Parking") {
        outline(listOf(4f to 4f, 20f to 4f, 20f to 20f, 4f to 20f), closed = true)
        outline(listOf(9.5f to 17f, 9.5f to 7f, 13f to 7f, 15f to 8.5f, 15f to 11f, 13f to 12.5f, 9.5f to 12.5f))
    } }

    /** Warsztat: klucz. */
    val Wrench: ImageVector by lazy { icon("Wrench") {
        outline(listOf(4f to 20f, 12.8f to 11.2f))
        outline(arc(16f, 8f, 4.5f, 170f, 460f, 24))
    } }

    /** Toalety: dwie sylwetki (WC). */
    val Toilet: ImageVector by lazy { icon("Toilet") {
        outline(circle(8f, 5f, 2f), closed = true)
        outline(listOf(8f to 8f, 8f to 20f))
        outline(listOf(5f to 11f, 11f to 11f))
        outline(circle(16f, 5f, 2f), closed = true)
        outline(listOf(16f to 8f, 13f to 20f, 19f to 20f), closed = true)
    } }

    /** Sklepy: koszyk z uchwytem. */
    val Shop: ImageVector by lazy { icon("Shop") {
        outline(listOf(3f to 9f, 21f to 9f, 19f to 20f, 5f to 20f), closed = true)
        outline(arc(12f, 9f, 5f, 180f, 360f, 12))
    } }

    /** Noclegi: łóżko z poduszką. */
    val Bed: ImageVector by lazy { icon("Bed") {
        outline(listOf(3f to 6f, 3f to 19f))
        outline(listOf(3f to 15f, 21f to 15f, 21f to 19f))
        outline(listOf(3f to 11f, 21f to 11f, 21f to 15f))
        outline(listOf(6f to 11f, 6f to 8f, 11f to 8f, 11f to 11f))
    } }

    /** Apteki: krzyż w ramce. */
    val Pharmacy: ImageVector by lazy { icon("Pharmacy") {
        outline(listOf(4f to 4f, 20f to 4f, 20f to 20f, 4f to 20f), closed = true)
        outline(listOf(12f to 7.5f, 12f to 16.5f))
        outline(listOf(7.5f to 12f, 16.5f to 12f))
    } }

    /** Bankomaty: banknot z kółkiem. */
    val Atm: ImageVector by lazy { icon("Atm") {
        outline(listOf(3f to 6f, 21f to 6f, 21f to 18f, 3f to 18f), closed = true)
        outline(circle(12f, 12f, 3f), closed = true)
        outline(listOf(6f to 12f, 6.5f to 12f))
        outline(listOf(17.5f to 12f, 18f to 12f))
    } }

    val Sun: ImageVector by lazy { icon("Sun") {
        outline(circle(12f, 12f, 4f), closed = true)
        for (i in 0 until 8) {
            val a = Math.PI / 4 * i
            outline(listOf(
                (12 + 7 * cos(a)).toFloat() to (12 + 7 * sin(a)).toFloat(),
                (12 + 9.5 * cos(a)).toFloat() to (12 + 9.5 * sin(a)).toFloat()
            ))
        }
    } }

    val Cloud: ImageVector by lazy { icon("Cloud") {
        outline(listOf(6f to 18f, 4.5f to 16f, 6f to 13.5f, 9f to 13f, 11f to 10f, 15f to 10f, 17.5f to 13f, 19.5f to 13.5f, 21f to 15.5f, 19.5f to 18f), closed = true)
    } }

    val Rain: ImageVector by lazy { icon("Rain") {
        outline(listOf(6f to 14f, 4.5f to 12f, 6f to 9.5f, 9f to 9f, 11f to 6f, 15f to 6f, 17.5f to 9f, 19.5f to 9.5f, 21f to 11.5f, 19.5f to 14f), closed = true)
        outline(listOf(8f to 17f, 7f to 20.5f))
        outline(listOf(12f to 17f, 11f to 20.5f))
        outline(listOf(16f to 17f, 15f to 20.5f))
    } }

    // ----- budowanie -----

    private fun icon(name: String, block: Builder.() -> Unit): ImageVector =
        Builder(name = name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .apply(block).build()

    private fun Builder.outline(points: List<Pair<Float, Float>>, closed: Boolean = false) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            points.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x, y) else lineTo(x, y) }
            if (closed) close()
        }
    }

    private fun Builder.fill(points: List<Pair<Float, Float>>, closed: Boolean = true) {
        path(fill = SolidColor(Color.Black), stroke = null) {
            points.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x, y) else lineTo(x, y) }
            if (closed) close()
        }
    }

    private fun circle(cx: Float, cy: Float, r: Float, steps: Int = 24): List<Pair<Float, Float>> =
        (0..steps).map { i ->
            val a = 2.0 * Math.PI * i / steps
            (cx + r * cos(a)).toFloat() to (cy + r * sin(a)).toFloat()
        }

    private fun arc(cx: Float, cy: Float, r: Float, fromDeg: Float, toDeg: Float, steps: Int): List<Pair<Float, Float>> =
        (0..steps).map { i ->
            val a = Math.toRadians((fromDeg + (toDeg - fromDeg) * i / steps).toDouble())
            (cx + r * cos(a)).toFloat() to (cy + r * sin(a)).toFloat()
        }

    /** Kształt pinezki: czubek na dole, okrąg u góry. */
    private fun pinOutline(cx: Float, cy: Float, r: Float): List<Pair<Float, Float>> {
        val tip = cx to cy + r * 2.3f
        val ring = arc(cx, cy, r, 150f, 390f, 28)
        return listOf(tip) + ring
    }
}
