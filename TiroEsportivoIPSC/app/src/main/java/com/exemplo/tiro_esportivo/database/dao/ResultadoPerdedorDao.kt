// File: database/dao/ResultadoPerdedorDao.kt (CORRIGIDO)
package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.ResultadoPerdedor

@Dao
interface ResultadoPerdedorDao {
    @Query("SELECT * FROM resultados_perdedores WHERE torneioId = :torneioId AND fase = :fase ORDER BY pontuacao DESC")
    suspend fun buscarPorFaseIPSC(torneioId: Long, fase: String): List<ResultadoPerdedor>

    @Query("SELECT * FROM resultados_perdedores WHERE torneioId = :torneioId AND fase = :fase ORDER BY tempo ASC")
    suspend fun buscarPorFaseIDSC(torneioId: Long, fase: String): List<ResultadoPerdedor>

    @Query("SELECT * FROM resultados_perdedores WHERE torneioId = :torneioId AND fase = 'PRIMEIRA_RODADA' ORDER BY CASE WHEN modalidade = 'IPSC' THEN pontuacao END DESC, CASE WHEN modalidade = 'IDSC' THEN tempo END ASC LIMIT 1")
    suspend fun buscarMelhorPerdedorPrimeiraRodada(torneioId: Long): ResultadoPerdedor?

    @Insert
    suspend fun inserir(resultado: ResultadoPerdedor): Long

    @Insert
    suspend fun inserirTodos(resultados: List<ResultadoPerdedor>)

    @Update
    suspend fun atualizar(resultado: ResultadoPerdedor)

    @Query("DELETE FROM resultados_perdedores WHERE torneioId = :torneioId")
    suspend fun deletarPorTorneio(torneioId: Long)

    // Métodos para análise estatística
    @Query("SELECT AVG(pontuacao) FROM resultados_perdedores WHERE torneioId = :torneioId AND modalidade = 'IPSC'")
    suspend fun calcularMediaPontuacaoIPSC(torneioId: Long): Float?

    @Query("SELECT AVG(tempo) FROM resultados_perdedores WHERE torneioId = :torneioId AND modalidade = 'IDSC'")
    suspend fun calcularMediaTempoIDSC(torneioId: Long): Float?

    @Query("SELECT * FROM resultados_perdedores WHERE torneioId = :torneioId AND melhorPerdedor = 1")
    suspend fun buscarHistoricoMelhoresPerdedores(torneioId: Long): List<ResultadoPerdedor>
}