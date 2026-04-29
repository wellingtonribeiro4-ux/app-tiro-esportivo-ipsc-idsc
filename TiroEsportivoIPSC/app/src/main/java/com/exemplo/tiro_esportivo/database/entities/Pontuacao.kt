package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pontuacoes")
data class Pontuacao(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val atletaId: Long,
    val competicaoId: Long,
    val modalidade: String,

    // Targets (alvos)
    val targetA: Int = 0,
    val targetC: Int = 0,
    val targetD: Int = 0,

    // Metais
    val metaisAcertados: Int = 0,
    val metaisTotal: Int = 10,

    // Penalidades
    val misses: Int = 0,
    val noShoots: Int = 0,
    val extraPenalties: Int = 0,

    // Tempo
    val tempo: Double = 0.0,

    // Calculados
    val pontosTotais: Int = 0,
    val fator: Double = 0.0
)