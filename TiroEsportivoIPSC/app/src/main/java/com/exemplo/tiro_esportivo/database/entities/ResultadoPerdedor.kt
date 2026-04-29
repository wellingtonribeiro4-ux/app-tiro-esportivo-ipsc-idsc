// File: database/entities/ResultadoPerdedor.kt (ATUALIZADO)
package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resultados_perdedores")
data class ResultadoPerdedor(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val torneioId: Long,
    val dueloId: Long,
    val atletaId: Long,
    val nomeAtleta: String,
    val pontuacao: Float, // Para IPSC: fator
    val tempo: Float,     // Para IDSC: tempo total
    val fase: String,
    // Campos para sistema de repescagem
    val modalidade: String, // IPSC ou IDSC
    val melhorPerdedor: Boolean = false
)
