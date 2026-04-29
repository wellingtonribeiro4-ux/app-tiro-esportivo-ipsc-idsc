// File: database/entities/ParticipanteTorneio.kt (ATUALIZADO)
package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "participantes_torneio")
data class ParticipanteTorneio(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val torneioId: Long,
    val atletaId: Long,
    val nomeAtleta: String, // Cache do nome para facilitar
    val posicaoSorteio: Int,
    val eliminado: Boolean = false,
    val posicaoFinal: Int? = null,
    val isBye: Boolean = false,
    val isRepescado: Boolean = false,
    // Campos para sistema de repescagem
    val temBye: Boolean = false,
    val melhorPerdedor: Boolean = false,
    val aguardandoRepescagem: Boolean = false,
    val fase: String = "PRIMEIRA_RODADA"
)
