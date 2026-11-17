package com.motonav.app

import java.util.Locale

/**
 * Teksty latarni na mapie („Potem 350 m” + nazwa ulicy). Wspólne dla telefonu (MapScreen) i Android Auto
 * (CarMapRenderer), żeby oba ekrany pokazywały dokładnie to samo.
 */

/** Odległość do kolejnego manewru zaokrąglona jak na telefonie: co 5 m do 100 m, co 10 m do 1 km, dalej co 100 m. */
fun beaconDistanceRounded(distanceM: Double?): Int? {
    val d = distanceM?.takeIf { it > 0.0 } ?: return null
    return when {
        d < 100.0 -> (d / 5).toInt() * 5
        d < 1000.0 -> (d / 10).toInt() * 10
        else -> (d / 100).toInt() * 100
    }
}

/** „Potem 350 m” albo „Potem 1,2 km”: „Potem” zaznacza, że to manewr po bieżącym skręcie, nie bieżący. */
fun beaconDistanceText(roundedM: Int): String {
    val dist = if (roundedM >= 1000) String.format(Locale.US, "%.1f km", roundedM / 1000.0).replace('.', ',') else "$roundedM m"
    return "Potem $dist"
}

/** Nazwa ulicy z instrukcji manewru (bez „jedź prosto” i mety); przy zjeździe tylko nazwa za kropką albo nic. */
fun beaconStreetOf(i: Instruction?): String? = i?.takeIf { it.sign != Sign.CONTINUE && it.sign != Sign.FINISH }
    ?.let { parseInstruction(it.text).road }
    ?.let { r -> if (r.startsWith("Zjazd ")) (if (" · " in r) r.substringAfter(" · ") else null) else r }
