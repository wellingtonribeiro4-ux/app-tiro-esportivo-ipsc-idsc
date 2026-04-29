// File: database/dao/EstatisticaRepescagemDao.kt (CORRIGIDO)
package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.EstatisticaRepescagem

@Dao
interface EstatisticaRepescagemDao {
    @Insert
    suspend fun inserir(estatistica: EstatisticaRepescagem): Long

    @Query("SELECT * FROM estatisticas_repescagem WHERE torneioId = :torneioId")
    suspend fun buscarPorTorneio(torneioId: Long): List<EstatisticaRepescagem>

    @Query("SELECT * FROM estatisticas_repescagem ORDER BY dataRegistro DESC LIMIT 50")
    suspend fun buscarRecentes(): List<EstatisticaRepescagem>

    @Query("SELECT AVG(CASE WHEN atletaByeVenceu = 1 THEN 1.0 ELSE 0.0 END) FROM estatisticas_repescagem")
    suspend fun calcularTaxaVitoriaAtletaBye(): Float?

    @Query("SELECT AVG(CASE WHEN melhorPerdedorChegouFinal = 1 THEN 1.0 ELSE 0.0 END) FROM estatisticas_repescagem")
    suspend fun calcularTaxaRecuperacaoMelhorPerdedor(): Float?

    @Query("SELECT COUNT(*) FROM estatisticas_repescagem WHERE modalidade = :modalidade")
    suspend fun contarPorModalidade(modalidade: String): Int

    @Delete
    suspend fun deletar(estatistica: EstatisticaRepescagem)

    @Query("DELETE FROM estatisticas_repescagem WHERE torneioId = :torneioId")
    suspend fun deletarPorTorneio(torneioId: Long)
}