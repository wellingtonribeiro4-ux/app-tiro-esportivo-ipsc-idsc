package com.exemplo.tiro_esportivo.utils

import com.exemplo.tiro_esportivo.database.entities.Pontuacao

object RankingUtils {

    fun calcularEstatisticas(ranking: List<Pontuacao>): EstatisticasRanking {
        if (ranking.isEmpty()) {
            return EstatisticasRanking()
        }

        val fatores = ranking.map { it.fator }
        val tempos = ranking.map { it.tempo }
        val pontos = ranking.map { it.pontosTotais }

        return EstatisticasRanking(
            totalParticipantes = ranking.size,
            melhorFator = fatores.maxOrNull() ?: 0.0,
            piorFator = fatores.minOrNull() ?: 0.0,
            fatorMedio = fatores.average(),
            melhorTempo = tempos.minOrNull() ?: 0.0,
            piorTempo = tempos.maxOrNull() ?: 0.0,
            tempoMedio = tempos.average(),
            maiorPontuacao = pontos.maxOrNull() ?: 0,
            menorPontuacao = pontos.minOrNull() ?: 0,
            pontuacaoMedia = pontos.average()
        )
    }

    fun obterModalidades(ranking: List<Pontuacao>): List<String> {
        return ranking.map { it.modalidade }.distinct().sorted()
    }

    fun filtrarPorModalidade(ranking: List<Pontuacao>, modalidade: String): List<Pontuacao> {
        return ranking.filter { it.modalidade == modalidade }
            .sortedByDescending { it.fator }
    }
}

data class EstatisticasRanking(
    val totalParticipantes: Int = 0,
    val melhorFator: Double = 0.0,
    val piorFator: Double = 0.0,
    val fatorMedio: Double = 0.0,
    val melhorTempo: Double = 0.0,
    val piorTempo: Double = 0.0,
    val tempoMedio: Double = 0.0,
    val maiorPontuacao: Int = 0,
    val menorPontuacao: Int = 0,
    val pontuacaoMedia: Double = 0.0
)