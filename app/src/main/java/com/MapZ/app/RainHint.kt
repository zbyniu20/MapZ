package com.MapZ.app

/** Od jakiego prawdopodobieństwa opadu (%) na trasie podpowiadamy zmianę profilu na „Najszybsza”. */
const val RAIN_HINT_PERCENT = 50

/**
 * Podpowiedź przy deszczu: na mokrej nawierzchni kręta trasa jest dla motocyklisty ryzykowniejsza, więc gdy prognoza
 * zapowiada opad, a wybrany jest profil kręty („kreta”, „bardzo”), proponujemy „Najszybszą” („auto”).
 */
fun suggestFastestForRain(profile: String, maxRainChance: Int): Boolean =
    profile != "auto" && maxRainChance >= RAIN_HINT_PERCENT
