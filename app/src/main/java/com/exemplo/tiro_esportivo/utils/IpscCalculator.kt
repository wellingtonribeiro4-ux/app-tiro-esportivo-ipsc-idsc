package com.exemplo.tiro_esportivo.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object IpscCalculator {

    // Pontos por zona do alvo
    const val PONTOS_A = 5
    const val PONTOS_C = 3
    const val PONTOS_D = 1
    const val PONTOS_METAL = 5

    // Penalidades
    const val PENALIDADE_MISS = -10
    const val PENALIDADE_NO_SHOOT = -10
    const val PENALIDADE_EXTRA = -5

    fun calcularPontuacao(
        targetA: Int,
        targetC: Int,
        targetD: Int,
        metaisAcertados: Int,
        misses: Int,
        noShoots: Int,
        extraPenalties: Int
    ): Int {
        val pontosPositivos = (targetA * PONTOS_A) +
                (targetC * PONTOS_C) +
                (targetD * PONTOS_D) +
                (metaisAcertados * PONTOS_METAL)

        val pontosNegativos = (misses * PENALIDADE_MISS) +
                (noShoots * PENALIDADE_NO_SHOOT) +
                (extraPenalties * PENALIDADE_EXTRA)

        return maxOf(0, pontosPositivos + pontosNegativos)
    }

    fun calcularFator(pontosTotais: Int, tempo: Double): Double {
        return if (tempo > 0) {
            // CORREÃ‡ÃƒO: Usar Locale.US para garantir ponto como separador decimal
            val fator = pontosTotais / tempo

            // Arredondar para 4 casas decimais usando formato americano
            val df = DecimalFormat("0.0000", DecimalFormatSymbols(Locale.US))
            df.format(fator).toDouble()
        } else 0.0
    }
}