package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Import GPX: kolejność źródeł punktów, nazwy domyślne i odrzucanie współrzędnych spoza zakresu. */
class ExampleUnitTest {

    private fun gpx(body: String) =
        "<?xml version=\"1.0\"?><gpx version=\"1.1\">$body</gpx>"

    @Test
    fun routePointsAreImportedWithDefaultNames() {
        val text = gpx(
            "<rte><rtept lat=\"52.0\" lon=\"5.0\"/><rtept lat=\"52.1\" lon=\"5.1\"/>" +
                "<rtept lat=\"52.2\" lon=\"5.2\"/></rte>"
        )
        val result = Gpx.import(text)
        assertEquals(3, result.size)
        assertEquals("Start (GPX)", result.first().label)
        assertEquals("Cel (GPX)", result.last().label)
    }

    @Test
    fun namedPointKeepsItsName() {
        val text = gpx(
            "<wpt lat=\"52.0\" lon=\"5.0\"><name>Dom</name></wpt><wpt lat=\"52.1\" lon=\"5.1\"/>"
        )
        assertEquals("Dom", Gpx.import(text).first().label)
    }

    @Test
    fun pointsOutsideValidRangeAreDropped() {
        val text = gpx(
            "<rte><rtept lat=\"999\" lon=\"5.0\"/><rtept lat=\"52.0\" lon=\"5.0\"/>" +
                "<rtept lat=\"52.1\" lon=\"-181\"/><rtept lat=\"52.2\" lon=\"5.2\"/></rte>"
        )
        val result = Gpx.import(text)
        assertEquals(2, result.size)
        assertTrue(result.all { it.point.lat in -90.0..90.0 && it.point.lon in -180.0..180.0 })
    }

    @Test
    fun fileWithoutRouteGivesEmptyList() {
        assertTrue(Gpx.import(gpx("<wpt lat=\"52.0\" lon=\"5.0\"/>")).isEmpty())
        assertTrue(Gpx.import("to nie jest GPX").isEmpty())
    }
}
