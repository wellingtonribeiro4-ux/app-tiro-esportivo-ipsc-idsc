package com.exemplo.tiro_esportivo.utils

object Modalidades {

    const val PISTOLA_22 = "Pistola .22"
    const val PISTOLA_380 = "Pistola .380"
    const val PISTOLA_9MM = "Pistola 9mm"
    const val PISTOLA_40 = "Pistola .40"
    const val PISTOLA_45 = "Pistola .45"

    const val REVOLVER_38 = "Revolver .38"
    const val REVOLVER_357 = "Revolver .357"

    const val RIFLE_CCP = "Rifle CCP"
    const val RIFLE_M = "M. Rifle"
    const val SHOTGUN_12GA = "Shotgun 12GA"
    const val RIFLE_OPTICS = "Rifle Optics"

    const val DIVISAO_OPEN = "Open"
    const val DIVISAO_STANDARD = "Standard"

    fun obterTodasModalidades(): List<String> {
        return listOf(
            PISTOLA_22, PISTOLA_380, PISTOLA_9MM, PISTOLA_40, PISTOLA_45,
            REVOLVER_38, REVOLVER_357,
            RIFLE_CCP, RIFLE_M, SHOTGUN_12GA, RIFLE_OPTICS
        )
    }

    fun obterDivisoes(): List<String> {
        return listOf(DIVISAO_OPEN, DIVISAO_STANDARD)
    }
}