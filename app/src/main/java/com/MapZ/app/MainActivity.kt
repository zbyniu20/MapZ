package com.MapZ.app

import org.maplibre.android.offline.OfflineManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView

class MainActivity : ComponentActivity() {

    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        MapFonts.appContext = applicationContext
        super.onCreate(savedInstanceState)

        // Android 12+: systemowy ekran startowy znika miękko (bez cięcia), bo zaraz po nim rusza animowany SplashIntro
        if (android.os.Build.VERSION.SDK_INT >= 31) {
            splashScreen.setOnExitAnimationListener { splash ->
                splash.animate().alpha(0f).setDuration(180L).withEndAction { splash.remove() }.start()
            }
        }

        // Rdzeń nawigacji (GPS, prowadzenie, głos) — wspólny z Android Auto
        NavSession.init(this)

        // Cel z innej aplikacji (intencja geo:): odkładamy go do PendingGeo i dopisujemy do ostatnich miejsc
        if (savedInstanceState == null) handleGeoIntent(intent)

        // MapLibre musi zostać zainicjowany przed utworzeniem MapView
        MapLibre.getInstance(this)
        // Większa pamięć kafelków mapy (300 MB): znane okolice ładują się od razu, także bez internetu
        try {
            OfflineManager.getInstance(this).setMaximumAmbientCacheSize(
                300L * 1024 * 1024,
                object : OfflineManager.FileSourceCallback {
                    override fun onSuccess() {}
                    override fun onError(message: String) {}
                }
            )
        } catch (e: Exception) { logIgnored("MainActivity", e) }
        mapView = MapView(this)
        mapView.onCreate(savedInstanceState)

        // Ekran powitalny tylko przy pierwszym uruchomieniu (nie po powrocie do aplikacji)
        val firstStart = savedInstanceState == null

        // Wygląd paneli (ciemny / jasny) ustawiony przed pierwszą klatką
        val startSettings = AppStorage(this).loadSettings()
        CockpitMode.light = !SunTimes.isDark(
            startSettings.theme, System.currentTimeMillis(), null, null,
            java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        )
        CockpitMode.amber = startSettings.uiStyle == "amber"

        enableEdgeToEdge()
        setContent {
            MotoTheme {
                var showIntro by rememberSaveable { mutableStateOf(firstStart) }
                Box(modifier = Modifier.fillMaxSize()) {
                    // Mapa ładuje się od razu pod ekranem powitalnym
                    MapScreen(mapView)
                    AnimatedVisibility(
                        visible = showIntro,
                        enter = EnterTransition.None,
                        exit = fadeOut(tween(350))
                    ) {
                        SplashIntro(onFinished = { showIntro = false })
                    }
                }
            }
        }
    }

    /** Aktywność działa jako singleTask: kolejna intencja geo: trafia tutaj bez tworzenia drugiego okna. */
    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleGeoIntent(intent)
    }

    /**
     * Intencja ACTION_VIEW z adresem geo: (np. „Otwórz w…” z innej aplikacji). Nie startujemy nawigacji sami:
     * miejsce trafia do ostatnich (widoczne w wyszukiwarce), a [PendingGeo] czeka na ekran mapy.
     */
    private fun handleGeoIntent(intent: android.content.Intent?) {
        if (intent?.action != android.content.Intent.ACTION_VIEW) return
        val target = GeoUri.fromIntent(intent) ?: return
        try { target.toPlace()?.let { AppStorage(this).addRecentPlace(it) } } catch (e: Exception) { logIgnored("MainActivity", e) }
        PendingGeo.set(target)
    }

    // MapView wymaga przekazywania zdarzeń cyklu życia aktywności
    override fun onStart() { super.onStart(); mapView.onStart(); NavSession.setUiVisible(true) }
    override fun onResume() { super.onResume(); mapView.onResume() }
    override fun onPause() { mapView.onPause(); super.onPause() }
    override fun onStop() { mapView.onStop(); NavSession.setUiVisible(false); super.onStop() }
    override fun onLowMemory() { super.onLowMemory(); mapView.onLowMemory() }
    override fun onDestroy() { mapView.onDestroy(); super.onDestroy() }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        mapView.onSaveInstanceState(outState)
    }
}