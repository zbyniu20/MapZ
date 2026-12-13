package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GpxTest {

    @Test fun importsRoutePointsWithNames() {
        val gpx = """<gpx><rte><rtept lat="52.1" lon="21.0"><name>A &amp; B</name></rtept>
            <rtept lat='52.2' lon='21.1'/></rte></gpx>"""
        val w = Gpx.import(gpx)
        assertEquals(2, w.size)
        assertEquals("A & B", w[0].label)
        assertEquals(GeoPoint(52.2, 21.1), w[1].point)
        assertEquals("Cel (GPX)", w[1].label)
    }

    @Test fun exportThenImportRoundTrips() {
        val wps = listOf(Waypoint(GeoPoint(50.0, 19.0), "Start"), Waypoint(GeoPoint(51.0, 20.0), "Meta"))
        assertEquals(wps, Gpx.import(Gpx.export("t", wps, null)))
    }

    @Test fun skipsOutOfRangeAndSimilarTagNames() {
        val gpx = """<gpx><wpt lat="95" lon="10"/><wptx lat="1" lon="1"/><wpt lat="1" lon="2"/><wpt lat="3" lon="4"/></gpx>"""
        assertEquals(listOf(GeoPoint(1.0, 2.0), GeoPoint(3.0, 4.0)), Gpx.import(gpx).map { it.point })
    }

    @Test fun unclosedTagsAreLinear() {
        val sb = StringBuilder("<gpx>")
        repeat(20000) { sb.append("<wpt lat=\"52.${it % 1000}\" lon=\"21.0\">") }
        val t0 = System.nanoTime()
        val w = Gpx.import(sb.toString())
        val ms = (System.nanoTime() - t0) / 1_000_000
        assertEquals(25, w.size)
        assertTrue("trwało $ms ms", ms < 2000)
    }
}
