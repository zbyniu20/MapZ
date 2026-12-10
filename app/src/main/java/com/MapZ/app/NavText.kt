package com.MapZ.app

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/** Wysokość n.p.m. jako napis: „Wys. 12 m” (trójkąt w górę przy wartości ujemnej, np. „▲ -1 m”, wprowadzał w błąd). */
fun altitudeLabel(altitudeM: Double): String = "Wys. ${Math.round(altitudeM)} m"

/** Cyfry o stałej szerokości: liczba (prędkość, czas, dystans) nie „trzęsie się” przy zmianie cyfr. */
val TabularNums = TextStyle(fontFeatureSettings = "tnum")

/**
 * Duży tekst do nawigacji, który sam się zmniejsza, gdy się nie mieści
 * (np. długa nazwa ulicy albo „135,8 km” w wąskiej kolumnie).
 * Zaczyna od [maxSize] i zmniejsza czcionkę krokami aż do [minSize]; dopiero wtedy ucina „…”.
 */
@Composable
fun NavFitText(
    text: AnnotatedString,
    color: Color,
    maxSize: TextUnit,
    minSize: TextUnit,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    maxLines: Int = 1,
    textAlign: TextAlign? = null,
    lineHeightFactor: Float = 1.08f,
    shadow: androidx.compose.ui.graphics.Shadow? = null
) {
    // Rozmiar liczony od nowa tylko, gdy zmienia się długość tekstu (żeby liczby nie migały co sekundę)
    var size by remember(text.length, maxSize) { mutableStateOf(maxSize) }
    var ready by remember(text.length, maxSize) { mutableStateOf(false) }
    Text(
        text,
        color = color,
        fontSize = size,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        lineHeight = (size.value * lineHeightFactor).sp,
        maxLines = maxLines,
        softWrap = maxLines > 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        style = if (shadow != null) TabularNums.copy(shadow = shadow) else TabularNums,
        modifier = modifier.drawWithContent { if (ready) drawContent() },
        onTextLayout = { r ->
            if (r.hasVisualOverflow && size.value > minSize.value) {
                size = (size.value * 0.92f).coerceAtLeast(minSize.value).sp
            } else {
                ready = true
            }
        }
    )
}

@Composable
fun NavFitText(
    text: String,
    color: Color,
    maxSize: TextUnit,
    minSize: TextUnit,
    modifier: Modifier = Modifier,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    maxLines: Int = 1,
    textAlign: TextAlign? = null,
    lineHeightFactor: Float = 1.08f,
    shadow: androidx.compose.ui.graphics.Shadow? = null
) = NavFitText(AnnotatedString(text), color, maxSize, minSize, modifier, fontWeight, fontFamily,
    maxLines, textAlign, lineHeightFactor, shadow)

/** „35,8 km” z mniejszą jednostką: liczba w pełnym rozmiarze, jednostka ok. 55% wysokości. */
fun numberWithUnit(number: String, unit: String, unitColor: Color): AnnotatedString = buildAnnotatedString {
    append(number)
    if (unit.isNotBlank()) {
        withStyle(SpanStyle(fontSize = 0.55.em, color = unitColor)) { append(" $unit") }
    }
}