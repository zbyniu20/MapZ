package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Filtry stałych ikon kategorii POI: klasyfikacja miejsc z kafelków i zapis wyboru w ustawieniach. */
class PoiPinnedTest {

    private val all = PoiCategory.values().toSet()

    @Test
    fun newCategories_matchTileClasses() {
        assertEquals(PoiCategory.PHARMACY, PoiCategory.classify("pharmacy", "pharmacy", all))
        assertEquals(PoiCategory.ATM, PoiCategory.classify("bank", "atm", all))
        assertEquals(PoiCategory.LODGING, PoiCategory.classify("lodging", "hotel", all))
        assertEquals(PoiCategory.LODGING, PoiCategory.classify("", "guest_house", all))
        assertEquals(PoiCategory.VIEWPOINT, PoiCategory.classify("attraction", "viewpoint", all))
    }

    @Test
    fun classify_onlyAmongSelected() {
        assertNull(PoiCategory.classify("pharmacy", "pharmacy", setOf(PoiCategory.CAFE)))
        assertEquals(PoiCategory.CAFE, PoiCategory.classify("cafe", "", setOf(PoiCategory.CAFE, PoiCategory.FOOD)))
    }

    @Test
    fun classify_chargingStationIsNotFuel() {
        assertNull(PoiCategory.classify("fuel", "charging_station", setOf(PoiCategory.FUEL)))
        assertEquals(PoiCategory.FUEL, PoiCategory.classify("fuel", "fuel", setOf(PoiCategory.FUEL)))
    }

    @Test
    fun unrelatedPlace_matchesNothing() {
        assertNull(PoiCategory.classify("school", "school", all))
    }

    @Test
    fun settingsEncoding_roundTripsAndIgnoresUnknown() {
        val set = setOf(PoiCategory.ATM, PoiCategory.CAFE, PoiCategory.VIEWPOINT)
        assertEquals(set, PoiCategory.parseSet(PoiCategory.encode(set)))
        assertEquals(setOf(PoiCategory.FOOD), PoiCategory.parseSet("FOOD, NIE_ISTNIEJE,"))
        assertTrue(PoiCategory.parseSet("").isEmpty())
    }

    @Test
    fun everyCategory_hasGlyphAndFilters() {
        for (c in PoiCategory.values()) {
            assertTrue("${c.name} bez znaku", c.glyph.isNotBlank())
            assertTrue("${c.name} bez filtra Overpass", c.filters.isNotEmpty())
        }
    }
}
