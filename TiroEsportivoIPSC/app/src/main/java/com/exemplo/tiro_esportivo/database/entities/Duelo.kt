// File: database/entities/Duelo.kt (ATUALIZADO)
package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "duelos")
data class Duelo(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val torneioId: Long,
    val fase: String, // PRIMEIRA_RODADA, REPESCAGEM, QUARTAS, SEMI, FINAL
    val numeroRodada: Int = 1,
    val atleta1Id: Long,
    val atleta1Nome: String,
    val atleta2Id: Long,
    val atleta2Nome: String,
    val vencedorId: Long? = null,
    val pontuacaoAtleta1: Float? = null,
    val pontuacaoAtleta2: Float? = null,
    val tempoAtleta1: Float? = null,
    val tempoAtleta2: Float? = null,
    val status: String, // PENDENTE, EM_ANDAMENTO, FINALIZADO
    val dataHora: String,
    val tipoEspecial: String? = null, // REPESCAGEM_BYE, etc
    val observacao: String? = null,
    // Campo para facilitar queries
    val dataHoraCriacao: String = dataHora
)
