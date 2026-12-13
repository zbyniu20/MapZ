package com.MapZ.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Reguły „Najszybszej”: główne drogi bez kary, im mniejsza droga, tym mocniej zniechęcona; zakazy wjazdu wykluczone. */
class FastestRulesTest {

    private fun factor(roadClass: String): Double =
        RouteApi.FASTEST_RULES.filter { (cond, _) -> cond.startsWith("road_class") && cond.contains("road_class == $roadClass") }
            .fold(1.0) { acc, (_, k) -> acc * k.toDouble() }

    @Test
    fun mainRoadsAreNotPenalized() {
        listOf("MOTORWAY", "TRUNK", "PRIMARY").forEach { assertEquals(it, 1.0, factor(it), 0.0) }
    }

    @Test
    fun smallerRoadsArePenalizedMore() {
        val order = listOf("SECONDARY", "TERTIARY", "UNCLASSIFIED", "RESIDENTIAL").map(::factor)
        assertTrue(order.toString(), order.zipWithNext().all { (a, b) -> a > b })
        // Równoległy most przy Balgzandbrug: 80 km/h zamiast 60 nie może przeważyć (potrzeba kary mocniejszej niż 60/80)
        assertTrue(factor("UNCLASSIFIED") < 60.0 / 80.0)
    }

    @Test
    fun villagesOnlyOnMainRoads() {
        val village = RouteApi.FASTEST_RULES.single { it.first.startsWith("urban_density") }
        assertTrue(village.second.toDouble() < 1.0)
        listOf("MOTORWAY", "TRUNK", "PRIMARY").forEach { assertTrue(village.first.contains("road_class != $it")) }
    }

    @Test
    fun forbiddenRoadsAreAlmostExcluded() {
        val all = RouteApi.ACCESS_RULES.joinToString(" ") { it.first }
        listOf("NO", "AGRICULTURAL", "FORESTRY", "CUSTOMERS").forEach { assertTrue(it, all.contains("road_access == $it")) }
        RouteApi.ACCESS_RULES.forEach { (_, k) -> assertTrue(k.toDouble() in 0.0..0.1) }
        // Nie zero: cel leżący na takiej drodze ma się dać wyznaczyć
        assertFalse(RouteApi.ACCESS_RULES.any { it.second.toDouble() == 0.0 })
    }
}
