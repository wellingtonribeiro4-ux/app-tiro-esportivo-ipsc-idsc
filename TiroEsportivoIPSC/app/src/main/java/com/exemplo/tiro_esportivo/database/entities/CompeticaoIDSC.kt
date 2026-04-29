package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "competicoes_idsc")
data class CompeticaoIDSC(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val data: String,
    val local: String = "",

    // ESPECÍFICOS IDSC
    val tipo: String = "NACIONAL", // NACIONAL, REGIONAL, ESTADUAL
    val nivel: String = "NIVEL_1", // NIVEL_1, NIVEL_2, NIVEL_3
    val pistas: String = "",        // JSON das pistas disponíveis
    val observacoes: String = ""
)