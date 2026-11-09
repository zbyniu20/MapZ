package com.motonav.app

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Boczne menu (szuflada) ekranu mapy. Przeniesione z MapScreen.kt — wygląd bez zmian. */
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
    ModalDrawerSheet(drawerContainerColor = MaterialTheme.colorScheme.surface) {
        // Przewijanie: w poziomie wszystkie pozycje menu nie mieszczą się na ekranie
        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("MapZ", style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Kręte trasy motocyklowe", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(Modifier.height(8.dp))

            DrawerItem("Szukaj miejsca", AppIcon.Search) { onSearch() }
            DrawerItem("Zapisane", AppIcon.Star) { onSaved() }
            DrawerItem("Moje trasy", AppIcon.Route) { onLibrary() }
            DrawerItem("Przejazdy", AppIcon.Play) { onRides() }
            DrawerItem("Ostatnie trasy", AppIcon.Pin) { onRecentRoutes() }
            DrawerItem("Historia wyszukiwania", AppIcon.History) { onRecentPlaces() }
            DrawerItem("Zaplanuj pętlę", AppIcon.Loop) { onRoundTrip() }
            DrawerItem("Importuj trasę GPX", AppIcon.Add) { onImportGpx() }
            DrawerItem("Mapy offline", AppIcon.Locate) { onOffline() }
            DrawerItem("Ustawienia", AppIcon.Settings) { onSettings() }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DrawerItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    NavigationDrawerItem(
        label = { Text(label) },
        icon = { Icon(icon, contentDescription = null) },
        selected = false,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp)
    )
}