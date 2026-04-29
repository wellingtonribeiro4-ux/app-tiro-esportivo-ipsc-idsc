// File: database/entities/Atleta.kt (CORRIGIDO)
package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "atletas") // ✅ CORRIGIDO: Nome da tabela
data class Atleta(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val telefone: String = "",
    val sigma: String = "",
    val cr: String = "",
    val numeroSerie: String = "", // ✅ ADICIONADO: Campo faltante
    val modelo: String = "",      // ✅ ADICIONADO: Campo faltante
    val competicaoId: Long        // ✅ ADICIONADO: Campo faltante
)