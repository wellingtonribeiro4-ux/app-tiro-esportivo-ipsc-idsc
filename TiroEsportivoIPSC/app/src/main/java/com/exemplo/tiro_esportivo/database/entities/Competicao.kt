package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "competicoes")
data class Competicao(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val data: String,
    val local: String = "",
    val modalidades: String = "" // JSON das modalidades selecionadas
)