package com.MapZ.app

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

const val MY_POSITION_LABEL = "Moja pozycja"

/** Miejsce znalezione w wyszukiwarce, np. "Arnhem" albo "Dorpsstraat 12". */
data class Place(val name: String, val detail: String, val point: GeoPoint, val city: String = "")

/** Punkt trasy z nazwą wyświetlaną na liście. */
data class Waypoint(val point: GeoPoint, val label: String)

/** Trasa zapisana w historii. */
data class SavedRoute(
    val name: String,
    val waypoints: List<Waypoint>,
    val profile: String,
    val distanceM: Double,
    val timeMs: Long,
    val savedAt: Long,
    val folder: String = "",                    // folder w „Moich trasach”
    val shape: List<GeoPoint> = emptyList()     // uproszczony kształt (miniatura)
)

/** Trwająca nawigacja: pozostałe punkty (ostatni to cel) i profil. Pozwala wznowić jazdę po ubiciu procesu. */
data class ActiveNav(val remaining: List<Waypoint>, val profile: String, val savedAt: Long)

/** Ustawienia aplikacji. */
data class AppSettings(
    val defaultProfile: String = "kreta",
    val voiceOn: Boolean = true,
    val voiceMode: String = "all",       // all = wszystkie dźwięki, important = tylko ważne alerty, off = cicho
    val simulate: Boolean = false,
    val carTestMode: Boolean = false,        // „Tryb testowy ekranu auta”: wpisy Test i Diagnostyka w menu auta (domyślnie wyłączony)
    val mapStyle: String = "auto",       // auto = jasna w dzień, ciemna w nocy
    val avoid: AvoidOptions = AvoidOptions(),
    val showFuel: Boolean = true,        // stacje paliw na mapie i wzdłuż trasy
    val curveWarnings: Boolean = true,   // ostrzeżenia o ostrych zakrętach
    val roadWarnings: Boolean = true,    // przejazdy kolejowe, szkoły, słońce w oczy
    val cameraWarnings: Boolean = true,  // fotoradary i odcinkowe pomiary
    val voiceName: String = "",          // wybrany głos ("" = najlepszy automatycznie)
    val tomtomKey: String = "",          // darmowy klucz TomTom (korki i utrudnienia)
    val showTraffic: Boolean = true,     // korki na mapie i ostrzeżenia o utrudnieniach
    val rideMode: Boolean = false,
    val vehicleIcon: String = "arrow",  // znacznik pojazdu na mapie: "arrow" (strzałka), "bike" (motocykl) albo "car" (auto)
    val theme: String = "auto",         // motyw całej aplikacji i ekranu auta: "auto" (wg słońca), "light" albo "dark"
    val panelTheme: String = "dark",    // wygląd paneli Cockpit: "dark" (ciemny) albo "light" (jasny)
    val uiStyle: String = "classic",    // styl graficzny: "classic" (grafit i limonka) albo "amber" (Bursztyn)
    val wetRoad: Boolean = false,
    val routeColorMode: String = "curves",   // kolor trasy: "curves" (krętość) albo "traffic" (utrudnienia: pomarańcz i czerwień)
    val showCategoryChips: Boolean = true,   // rząd chipsów kategorii (stacje, kawa, warsztaty…) pod wyszukiwarką; domyślnie widoczny
    val pinnedCategories: String = "",       // kategorie świecące na mapie na stałe (PoiCategory.encode), wielokrotny wybór
    val carUiSize: String = "normal",        // rozmiar interfejsu na ekranie auta: "small" (jak dawniej), "normal" (domyślny, większy), "large"
    val panelSize: String = "normal",        // rozmiar paneli w poziomie: "normal" albo "small" (więcej mapy)
    val panelOpacity: Int = 100,             // przezroczystość paneli nawigacji w procentach (60-100)
    val panelFields: String = "",            // dodatkowe pola w panelu jazdy (PanelInfo.encode): godzina, bateria, GPS, czas jazdy
    val serverKey: String = ""         // hasło serwera tras (opcjonalne, ustawiane w Caddy)
)

/** Zapisuje dane w pamięci telefonu (zostają po zamknięciu aplikacji). */
class AppStorage(context: Context) {

    private val prefs = context.getSharedPreferences("motonav", Context.MODE_PRIVATE)

    // Klucze (TomTom, hasło serwera) leżą w osobnym pliku, który kopie zapasowe pomijają (res/xml/*backup*.xml).
    // Reszta danych (dom, ulubione, trasy, ustawienia) może spokojnie trafiać do kopii.
    private val secrets = context.getSharedPreferences("motonav_secrets", Context.MODE_PRIVATE)

    init {
        // Jednorazowa migracja ze starego miejsca (klucze leżały razem z resztą w "motonav")
        if (prefs.contains(KEY_TOMTOM) || prefs.contains(KEY_SERVER)) {
            val moved = secrets.edit()
            prefs.getString(KEY_TOMTOM, null)?.let { moved.putString(KEY_TOMTOM, it) }
            prefs.getString(KEY_SERVER, null)?.let { moved.putString(KEY_SERVER, it) }
            if (moved.commit()) prefs.edit().remove(KEY_TOMTOM).remove(KEY_SERVER).apply()
        }
    }

    // ---------- Dom ----------

    fun loadHome(): Place? {
        val raw = prefs.getString(KEY_HOME, null) ?: return null
        return try { placeFromJson(JSONObject(raw)) } catch (e: Exception) { null }
    }

    fun saveHome(place: Place?) {
        val editor = prefs.edit()
        if (place == null) editor.remove(KEY_HOME) else editor.putString(KEY_HOME, placeToJson(place).toString())
        editor.apply()
    }

    // ---------- Praca ----------

    fun loadWork(): Place? {
        val raw = prefs.getString(KEY_WORK, null) ?: return null
        return try { placeFromJson(JSONObject(raw)) } catch (e: Exception) { null }
    }

    fun saveWork(place: Place?) {
        val editor = prefs.edit()
        if (place == null) editor.remove(KEY_WORK) else editor.putString(KEY_WORK, placeToJson(place).toString())
        editor.apply()
    }

    // ---------- Ulubione ----------

    fun loadFavorites(): List<Place> = readArray(KEY_FAVORITES) { placeFromJson(it) }

    fun saveFavorites(list: List<Place>) = writeArray(KEY_FAVORITES, list.map { placeToJson(it) })

    fun isSamePlace(a: Place, b: Place) = samePlace(a, b)

    // ---------- Ostatnie miejsca ----------

    /** Ostatnie miejsca bez powtórzeń (także tych zapisanych wcześniej, zanim scalaliśmy duplikaty). */
    fun loadRecentPlaces(): List<Place> =
        readArray(KEY_PLACES) { placeFromJson(it) }.fold(ArrayList<Place>()) { acc, p ->
            if (acc.none { samePlace(it, p) }) acc.add(p)
            acc
        }

    fun addRecentPlace(place: Place): List<Place> {
        val list = (listOf(place) + loadRecentPlaces().filterNot { samePlace(it, place) }).take(MAX_ITEMS)
        writeArray(KEY_PLACES, list.map { placeToJson(it) })
        return list
    }

    fun clearRecentPlaces() = prefs.edit().remove(KEY_PLACES).apply()

    // ---------- Ostatnie trasy ----------

    fun loadRecentRoutes(): List<SavedRoute> = readArray(KEY_ROUTES) { routeFromJson(it) }

    fun addRecentRoute(route: SavedRoute): List<SavedRoute> {
        val list = (listOf(route) + loadRecentRoutes().filterNot { sameRoute(it, route) }).take(MAX_ITEMS)
        writeArray(KEY_ROUTES, list.map { routeToJson(it) })
        return list
    }

    fun clearRecentRoutes() = prefs.edit().remove(KEY_ROUTES).apply()

    // ---------- Aktywna nawigacja (wznowienie po ubiciu procesu) ----------

    /** Zapisuje pozostałe punkty trasy; null kasuje zapis (nawigacja zakończona). */
    fun saveActiveNav(a: ActiveNav?) {
        val editor = prefs.edit()
        if (a == null || a.remaining.isEmpty()) {
            editor.remove(KEY_ACTIVE_NAV)
        } else {
            val wps = JSONArray()
            a.remaining.forEach { wps.put(JSONObject().put("label", it.label).put("point", pointToJson(it.point))) }
            editor.putString(
                KEY_ACTIVE_NAV,
                JSONObject().put("profile", a.profile).put("savedAt", a.savedAt).put("remaining", wps).toString()
            )
        }
        editor.apply()
    }

    fun loadActiveNav(): ActiveNav? {
        val raw = prefs.getString(KEY_ACTIVE_NAV, null) ?: return null
        return try {
            val o = JSONObject(raw)
            val arr = o.getJSONArray("remaining")
            val wps = (0 until arr.length()).map { i ->
                val w = arr.getJSONObject(i)
                Waypoint(pointFromJson(w.getJSONObject("point")), w.optString("label", "Cel"))
            }
            if (wps.isEmpty()) null else ActiveNav(wps, o.optString("profile", "kreta"), o.optLong("savedAt", 0L))
        } catch (e: Exception) {
            null
        }
    }

    // ---------- Ustawienia ----------

    fun loadSettings(): AppSettings = AppSettings(
        defaultProfile = prefs.getString("set_profile", "kreta") ?: "kreta",
        voiceOn = prefs.getBoolean("set_voice", true),
        voiceMode = prefs.getString("set_voice_mode", null) ?: (if (prefs.getBoolean("set_voice", true)) "all" else "off"),
        simulate = prefs.getBoolean("set_simulate", false),
        carTestMode = prefs.getBoolean("set_car_test_mode", false),
        mapStyle = prefs.getString("set_map_style", "auto") ?: "auto",
        avoid = AvoidOptions(
            highways = prefs.getBoolean("avoid_highways", false),
            ferries = prefs.getBoolean("avoid_ferries", false),
            unpaved = prefs.getBoolean("avoid_unpaved", false)
        ),
        showFuel = prefs.getBoolean("set_show_fuel", true),
        curveWarnings = prefs.getBoolean("set_curves", true),
        roadWarnings = prefs.getBoolean("set_road_warn", true),
        cameraWarnings = prefs.getBoolean("set_cameras", true),
        voiceName = prefs.getString("set_voice_name", "") ?: "",
        tomtomKey = secrets.getString(KEY_TOMTOM, "") ?: "",
        showTraffic = prefs.getBoolean("set_traffic", true),
        rideMode = prefs.getBoolean("set_ride", false),
        vehicleIcon = prefs.getString("set_vehicle_icon", "arrow") ?: "arrow",
        theme = prefs.getString("set_theme", "auto") ?: "auto",
        panelTheme = prefs.getString("set_panel_theme", "dark") ?: "dark",
        uiStyle = prefs.getString("set_ui_style", "classic") ?: "classic",
        wetRoad = prefs.getBoolean("set_wet", false),
        routeColorMode = prefs.getString("set_route_color", "curves") ?: "curves",
        // Nowy klucz (v2): chipy kategorii są teraz domyślnie włączone także u osób, które miały starą wartość „wyłączone”
        showCategoryChips = prefs.getBoolean("set_category_chips_v2", true),
        pinnedCategories = prefs.getString("set_pinned_poi", "") ?: "",
        carUiSize = prefs.getString("set_car_ui_size", "normal") ?: "normal",
        panelSize = prefs.getString("set_panel_size", "normal") ?: "normal",
        panelOpacity = prefs.getInt("set_panel_opacity", 100).coerceIn(60, 100),
        panelFields = prefs.getString("set_panel_fields", "") ?: "",
        serverKey = secrets.getString(KEY_SERVER, "") ?: ""
    )

    fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putString("set_profile", s.defaultProfile)
            .putBoolean("set_voice", s.voiceOn)
            .putString("set_voice_mode", s.voiceMode)
            .putBoolean("set_simulate", s.simulate)
            .putBoolean("set_car_test_mode", s.carTestMode)
            .putString("set_map_style", s.mapStyle)
            .putBoolean("avoid_highways", s.avoid.highways)
            .putBoolean("avoid_ferries", s.avoid.ferries)
            .putBoolean("avoid_unpaved", s.avoid.unpaved)
            .putBoolean("set_show_fuel", s.showFuel)
            .putBoolean("set_curves", s.curveWarnings)
            .putBoolean("set_road_warn", s.roadWarnings)
            .putBoolean("set_cameras", s.cameraWarnings)
            .putString("set_voice_name", s.voiceName)
            .putBoolean("set_traffic", s.showTraffic)
            .putBoolean("set_ride", s.rideMode)
            .putString("set_vehicle_icon", s.vehicleIcon)
            .putString("set_theme", s.theme)
            .putString("set_panel_theme", s.panelTheme)
            .putString("set_ui_style", s.uiStyle)
            .putBoolean("set_wet", s.wetRoad)
            .putString("set_route_color", s.routeColorMode)
            .putBoolean("set_category_chips_v2", s.showCategoryChips)
            .putString("set_pinned_poi", s.pinnedCategories)
            .putString("set_car_ui_size", s.carUiSize)
            .putString("set_panel_size", s.panelSize)
            .putInt("set_panel_opacity", s.panelOpacity)
            .putString("set_panel_fields", s.panelFields)
            .apply()
        secrets.edit()
            .putString(KEY_TOMTOM, s.tomtomKey.trim())
            .putString(KEY_SERVER, s.serverKey.trim())
            .apply()
    }

    // ---------- Pomocnicze ----------

    /**
     * To samo miejsce: ta sama nazwa i prawie ten sam punkt. Miejscowości i regiony (opis bez numeru, np. „Nederland”
     * i „Holandia”) mają w różnych źródłach różne środki, więc dla nich wystarcza odległość do 5 km.
     */
    private fun samePlace(a: Place, b: Place): Boolean {
        if (a.name != b.name) return false
        val d = Geo.distance(a.point, b.point)
        val area = a.detail.none { it.isDigit() } && b.detail.none { it.isDigit() }
        return d < 50 || (area && d < 5000)
    }

    private fun sameRoute(a: SavedRoute, b: SavedRoute): Boolean {
        if (a.profile != b.profile || a.waypoints.size != b.waypoints.size) return false
        return a.waypoints.indices.all { i ->
            Geo.distance(a.waypoints[i].point, b.waypoints[i].point) < 50
        }
    }

    private fun <T> readArray(key: String, parse: (JSONObject) -> T): List<T> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            // Jeden uszkodzony wpis nie może wyglądać jak pusta lista (kolejny zapis skasowałby resztę)
            (0 until arr.length()).mapNotNull { i ->
                try { parse(arr.getJSONObject(i)) } catch (e: Exception) { null }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun writeArray(key: String, items: List<JSONObject>) {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    private fun pointToJson(p: GeoPoint) = JSONObject().put("lat", p.lat).put("lon", p.lon)
    private fun pointFromJson(o: JSONObject) = GeoPoint(o.getDouble("lat"), o.getDouble("lon"))

    private fun placeToJson(p: Place) = JSONObject()
        .put("name", p.name).put("detail", p.detail).put("city", p.city).put("point", pointToJson(p.point))

    private fun placeFromJson(o: JSONObject) = Place(
        name = o.optString("name", ""),
        detail = o.optString("detail", ""),
        point = pointFromJson(o.getJSONObject("point")),
        city = o.optString("city", "")
    )

    private fun routeToJson(r: SavedRoute): JSONObject {
        val wps = JSONArray()
        r.waypoints.forEach { wps.put(JSONObject().put("label", it.label).put("point", pointToJson(it.point))) }
        return JSONObject()
            .put("name", r.name).put("profile", r.profile)
            .put("distance", r.distanceM).put("time", r.timeMs)
            .put("savedAt", r.savedAt).put("waypoints", wps)
            .put("folder", r.folder)
            .put("shape", JSONArray().apply { r.shape.forEach { put(JSONArray().put(it.lat).put(it.lon)) } })
    }

    private fun routeFromJson(o: JSONObject): SavedRoute {
        val wps = o.getJSONArray("waypoints")
        return SavedRoute(
            name = o.optString("name", "Trasa"),
            waypoints = (0 until wps.length()).map { i ->
                val w = wps.getJSONObject(i)
                Waypoint(pointFromJson(w.getJSONObject("point")), w.optString("label", "Punkt"))
            },
            profile = o.optString("profile", "kreta"),
            distanceM = o.optDouble("distance", 0.0),
            timeMs = o.optLong("time", 0L),
            savedAt = o.optLong("savedAt", 0L),
            folder = o.optString("folder", ""),
            shape = o.optJSONArray("shape")?.let { arr ->
                (0 until arr.length()).map { i -> arr.getJSONArray(i).let { GeoPoint(it.getDouble(0), it.getDouble(1)) } }
            } ?: emptyList()
        )
    }

    // ---------- Moje trasy (biblioteka) ----------

    fun loadLibrary(): List<SavedRoute> = readArray(KEY_LIBRARY) { routeFromJson(it) }

    fun saveToLibrary(route: SavedRoute): List<SavedRoute> {
        val list = listOf(route) + loadLibrary()
        writeArray(KEY_LIBRARY, list.map { routeToJson(it) })
        return list
    }

    fun removeFromLibrary(savedAt: Long): List<SavedRoute> {
        val list = loadLibrary().filterNot { it.savedAt == savedAt }
        writeArray(KEY_LIBRARY, list.map { routeToJson(it) })
        return list
    }

    // ---------- Zapisane pętle ----------

    fun loadLoops(): List<SavedRoute> = readArray(KEY_LOOPS) { routeFromJson(it) }

    fun addLoop(route: SavedRoute): List<SavedRoute> {
        val list = (listOf(route) + loadLoops()).take(MAX_ITEMS)
        writeArray(KEY_LOOPS, list.map { routeToJson(it) })
        return list
    }

    fun removeLoop(savedAt: Long): List<SavedRoute> {
        val list = loadLoops().filterNot { it.savedAt == savedAt }
        writeArray(KEY_LOOPS, list.map { routeToJson(it) })
        return list
    }

    companion object {
        private const val KEY_HOME = "home"
        private const val KEY_WORK = "work"
        private const val KEY_LOOPS = "loops"
        private const val KEY_LIBRARY = "library"
        private const val KEY_FAVORITES = "favorites"
        private const val KEY_PLACES = "recent_places"
        private const val KEY_ROUTES = "recent_routes"
        private const val KEY_ACTIVE_NAV = "active_nav"
        private const val KEY_TOMTOM = "set_tomtom_key"
        private const val KEY_SERVER = "set_server_key"
        private const val MAX_ITEMS = 20
    }
}
