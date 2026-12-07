package com.MapZ.app

/** Polska nazwa rodzaju miejsca z podkładu mapy (pole „class” / „subclass” kafelków OpenMapTiles). */
fun basePoiKind(raw: String?): String = when (raw?.lowercase()) {
    null, "" -> "Miejsce"
    "fuel" -> "Stacja paliw"
    "restaurant", "fast_food" -> "Restauracja"
    "cafe", "coffee" -> "Kawiarnia"
    "bar", "pub", "biergarten" -> "Bar"
    "supermarket", "convenience", "grocery", "mall", "department_store", "shop" -> "Sklep"
    "bakery" -> "Piekarnia"
    "pharmacy" -> "Apteka"
    "hospital", "clinic", "doctors" -> "Opieka medyczna"
    "bank", "atm" -> "Bank"
    "parking" -> "Parking"
    "hotel", "motel", "hostel", "guest_house", "lodging" -> "Nocleg"
    "camp_site", "caravan_site" -> "Kemping"
    "charging_station" -> "Stacja ładowania"
    "car_repair", "car", "motorcycle" -> "Warsztat / salon"
    "viewpoint", "attraction" -> "Atrakcja"
    "museum" -> "Muzeum"
    "castle" -> "Zamek"
    "park", "garden" -> "Park"
    "post", "post_office" -> "Poczta"
    "school", "college", "university", "kindergarten" -> "Szkoła"
    "place_of_worship", "church" -> "Miejsce kultu"
    else -> raw.replace('_', ' ').replaceFirstChar { it.uppercase() }
}
