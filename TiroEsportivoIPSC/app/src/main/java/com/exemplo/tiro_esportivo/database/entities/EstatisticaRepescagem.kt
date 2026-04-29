// File: database/entities/EstatisticaRepescagem.kt
package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "estatisticas_repescagem")
data class EstatisticaRepescagem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val torneioId: Long,
    val modalidade: String, // IPSC ou IDSC
    val atletaComByeId: Long,
    val atletaComByeNome: String,
    val melhorPerdedorId: Long,
    val melhorPerdedorNome: String,
    val melhorPerdedorPontuacao: Float, // Fator para IPSC, Tempo para IDSC
    val atletaByeVenceu: Boolean = false,
    val melhorPerdedorChegouFinal: Boolean = false,
    val melhorPerdedorChegouSemi: Boolean = false,
    val faseEliminacaoMelhorPerdedor: String? = null, // REPESCAGEM, QUARTAS, SEMI, FINAL
    val dataRegistro: String,
    val observacoes: String = ""
)
