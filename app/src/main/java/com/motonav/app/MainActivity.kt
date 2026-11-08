package com.motonav.app

import org.maplibre.android.offline.OfflineManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.maplibre.android.MapLibre
import org.maplibre.android.maps.MapView

class MainActivity : ComponentActivity() {

    private lateinit var mapView: MapView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Rdzeń nawigacji (GPS, prowadzenie, głos) — wspólny z Android Auto
        NavSession.init(this)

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
        } catch (e: Exception) { }
        mapView = MapView(this)
        mapView.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            MotoTheme {
                MapScreen(mapView)
            }
        }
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
