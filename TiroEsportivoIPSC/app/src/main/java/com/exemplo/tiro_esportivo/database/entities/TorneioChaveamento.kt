// File: database/entities/TorneioChaveamento.kt (ATUALIZADO)
package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "torneios_chaveamento")
data class TorneioChaveamento(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val modalidade: String, // IPSC ou IDSC
    val dataInicio: String,
    val status: String, // CRIADO, EM_ANDAMENTO, FINALIZADO
    val numeroParticipantes: Int,
    val tipoEliminacao: String, // SIMPLES, DUPLA, REPESCAGEM
    val melhorDe: Int = 1, // 1, 3 ou 5 rounds
    val campeaoId: Long? = null,
    val viceCampeaoId: Long? = null,
    val terceiroId: Long? = null,
    val observacoes: String = "",
    // Campos para sistema de repescagem
    val temRepescagem: Boolean = false,
    val atletaComByeId: Long? = null,
    val melhorPerdedorId: Long? = null,
    val faseRepescagemCompleta: Boolean = false
)