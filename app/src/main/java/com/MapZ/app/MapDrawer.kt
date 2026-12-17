package com.MapZ.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Boczne menu (szuflada) ekranu mapy w stylu Cockpit: grafitowe tło z limonkową poświatą w nagłówku,
 * znak MapZ (kręta droga ze strzałką, jak na ekranie startowym), pozycje z limonkowymi ikonami.
 */
@Composable
fun MapDrawerContent(
    onSearch: () -> Unit,
    onSaved: () -> Unit,
    onLibrary: () -> Unit,
    onRides: () -> Unit,
    onRecentRoutes: () -> Unit,
    onRecentPlaces: () -> Unit,
    onRoundTrip: () -> Unit,
    onImportGpx: () -> Unit,
    onOffline: () -> Unit,
    onSettings: () -> Unit
) {
    ModalDrawerSheet(
        // Szkło: gradientowa krawędź szuflady (jasna u góry, przygaszona w środku), jak obwódki paneli
        modifier = if (CockpitMode.glass) Modifier.drawWithContent {
            drawContent()
            val w = 1.5.dp.toPx()
            drawRect(
                Brush.verticalGradient(listOf(GlassTokens.edge1, GlassTokens.edge2, GlassTokens.edge3)),
                topLeft = Offset(size.width - w, 28.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(w, size.height - 56.dp.toPx())
            )
        } else Modifier,
        drawerShape = if (CockpitMode.amber) androidx.compose.ui.graphics.RectangleShape else RoundedCornerShape(topEnd = 28.dp, bottomEnd = 28.dp),
        drawerContainerColor = if (CockpitMode.glass) panelColor(PanelKind.Sheet).copy(alpha = 1f) else Cockpit.Panel,   // bez prześwitu: napisy mapy za menu psuły czytelność
        drawerContentColor = Cockpit.Text,
        drawerTonalElevation = 0.dp,
        windowInsets = androidx.compose.foundation.layout.WindowInsets(0)   // nagłówek sięga pod pasek stanu, bez białego pasa u góry
    ) {
        // Przewijanie: w poziomie wszystkie pozycje menu nie mieszczą się na ekranie
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            // Nagłówek: poświata, znak i nazwa
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .drawBehind {
                        drawRect(
                            Brush.radialGradient(
                                colors = listOf(Cockpit.Accent.copy(alpha = 0.20f), Color.Transparent),
                                center = Offset(size.width * 0.18f, size.height * 0.45f),
                                radius = size.width * 0.85f
                            )
                        )
                        val h = 1.5.dp.toPx()
                        drawRect(
                            Brush.horizontalGradient(listOf(Cockpit.Accent.copy(alpha = 0.7f), Color.Transparent)),
                            topLeft = Offset(0f, size.height - h),
                            size = androidx.compose.ui.geometry.Size(size.width, h)
                        )
                    }
                    .statusBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 32.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MapZMark(Modifier.size(64.dp))
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        "MapZ", fontFamily = NumberFont, fontSize = 38.sp, fontWeight = FontWeight.Bold,
                        color = if (CockpitMode.light) Cockpit.Text else Color.White, lineHeight = 40.sp,
                        style = TextStyle(shadow = Shadow(Cockpit.Accent.copy(alpha = 0.40f), blurRadius = 24f))
                    )
                    Text("Kręte trasy motocyklowe", fontSize = 13.sp, color = Cockpit.TextDim)
                }
            }
            Spacer(Modifier.height(10.dp))

            // Trzy grupy: planowanie, moje rzeczy, aplikacja (etykiety sekcji ułatwiają odnalezienie pozycji w rękawicach)
            DrawerSection("Planuj")
            DrawerItem("Szukaj miejsca", AppIcon.Search) { onSearch() }
            DrawerItem("Zaplanuj pętlę", AppIcon.Loop) { onRoundTrip() }
            DrawerItem("Importuj trasę GPX", AppIcon.Add) { onImportGpx() }

            DrawerSection("Moje")
            DrawerItem("Zapisane", AppIcon.Star) { onSaved() }
            DrawerItem("Moje trasy", AppIcon.Route) { onLibrary() }
            DrawerItem("Przejazdy", AppIcon.Play) { onRides() }
            DrawerItem("Ostatnie trasy", AppIcon.Pin) { onRecentRoutes() }
            DrawerItem("Historia wyszukiwania", AppIcon.History) { onRecentPlaces() }

            DrawerSection("Aplikacja")
            DrawerItem("Mapy offline", AppIcon.Download) { onOffline() }
            DrawerItem("Ustawienia", AppIcon.Settings) { onSettings() }
            Spacer(Modifier.height(16.dp))
        }
    }
}

/** Etykieta grupy w menu: mały limonkowy napis wielkimi literami z cienką linią (jak nagłówki w Ustawieniach). */
@Composable
private fun DrawerSection(title: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 14.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp,
            color = Cockpit.Accent)
        Spacer(Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f).height(1.dp).background(Cockpit.Line))
    }
}

/**
 * Pozycja menu: wysoka (56 dp pod rękawice), limonkowa ikona w ciemnym kółku z obwódką (jak okrągłe ikony na listach)
 * i zapadanie się przy dotyku.
 */
@Composable
private fun DrawerItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        shape = cockpitPanelShape(18.dp),
        color = Color.Transparent,
        interactionSource = source,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp).fillMaxWidth().height(56.dp).pressScale(source)
    ) {
        Row(modifier = Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(40.dp).clip(cockpitRoundShape(40f)).background(Cockpit.PanelHigh)
                    .border(1.dp, Cockpit.Line, cockpitRoundShape(40f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Cockpit.Accent, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
            Text(label, fontSize = 17.sp, fontWeight = FontWeight.Medium, color = Cockpit.Text,
                maxLines = 1, modifier = Modifier.weight(1f))
        }
    }
}

/** Znak MapZ: kręta droga ze świecącą linią i strzałką (ten sam kształt co na ekranie startowym). */
@Composable
private fun MapZMark(modifier: Modifier = Modifier) {
    val roadPath = remember {
        Path().apply {
            moveTo(42f, 84f)
            cubicTo(33f, 71f, 45f, 65f, 55f, 61f)
            cubicTo(67f, 56f, 66f, 50f, 66f, 42f)
        }
    }
    val arrowPath = remember {
        Path().apply {
            moveTo(66f, 19f); lineTo(75f, 37f); lineTo(66f, 32f); lineTo(57f, 37f); close()
        }
    }
    Canvas(modifier = modifier) {
        val k = size.minDimension / 108f
        scale(k, k, pivot = Offset.Zero) {
            drawPath(roadPath, Cockpit.Accent.copy(alpha = 0.12f), style = Stroke(width = 24f, cap = StrokeCap.Round))
            drawPath(roadPath, Cockpit.Accent.copy(alpha = 0.25f), style = Stroke(width = 15f, cap = StrokeCap.Round))
            drawPath(roadPath, Cockpit.Accent, style = Stroke(width = 8.5f, cap = StrokeCap.Round))
            drawPath(
                roadPath, Cockpit.Panel,
                style = Stroke(width = 1.6f, cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.2f, 3.6f), 0f))
            )
            drawPath(arrowPath, Color.White)
            drawPath(arrowPath, Color.White, style = Stroke(width = 1.5f))
        }
    }
}