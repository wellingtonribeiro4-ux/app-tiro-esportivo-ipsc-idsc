package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pontuacoes_idsc")
data class PontuacaoIDSC(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val atletaId: Long,
    val competicaoId: Long,
    val pista: String,              // Nome/número da pista

    // TEMPO
    val tempoBase: Double = 0.0,    // Tempo base em segundos

    // ACERTOS POR ZONA
    val zona0: Int = 0,             // +0 segundos cada
    val zona2: Int = 0,             // +2 segundos cada
    val zona5: Int = 0,             // +5 segundos cada

    // PENALIDADES
    val misses: Int = 0,            // +10 segundos cada
    val eps: Int = 0,               // Erro Procedimento +4s cada
    val refens: Int = 0,            // Refém atingido +10s cada
    val antidesportiva: Int = 0,    // +25 segundos cada
    val tempoExcedido: Double = 0.0,// Tempo excedido no 1º disparo

    // CALCULADOS
    val penalidades: Double = 0.0,  // Total de penalidades em segundos
    val tempoFinal: Double = 0.0,   // Tempo base + penalidades

    // METADADOS
    val dataRegistro: String = "",  // Data/hora do registro
    val observacoes: String = ""    // Observações da prova
)