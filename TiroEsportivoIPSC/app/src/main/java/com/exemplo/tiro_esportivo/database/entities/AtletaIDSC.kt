package com.exemplo.tiro_esportivo.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "atletas_idsc")
data class AtletaIDSC(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nome: String,
    val telefone: String = "",

    // ESPECÍFICOS IDSC
    val divisao: String,        // Hard Pistol, Soft Pistol, etc.
    val calibre: String,        // 9mm, .380, .38, etc.
    val numeroArma: String = "",// Número de registro da arma
    val modelo: String = "",    // Modelo da arma
    val fabricante: String = "",// Fabricante da arma

    // DADOS DE FATOR
    val fatorDeclarado: Int = 0,// Fator mínimo declarado
    val fatorVerificado: Boolean = false, // Se foi verificado

    // COMPETIÇÃO
    val competicaoId: Long
)