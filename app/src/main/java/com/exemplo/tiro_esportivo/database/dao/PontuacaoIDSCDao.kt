package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.PontuacaoIDSC

@Dao
interface PontuacaoIDSCDao {

    // Ranking por competiÃ§Ã£o (menor tempo vence no IDSC)
    @Query("SELECT * FROM pontuacoes_idsc WHERE competicaoId = :competicaoId ORDER BY tempoFinal ASC")
    suspend fun buscarRankingPorCompeticao(competicaoId: Long): List<PontuacaoIDSC>

    // Ranking por divisÃ£o (menor tempo vence)
    @Query("""
        SELECT p.* FROM pontuacoes_idsc p 
        INNER JOIN atletas_idsc a ON p.atletaId = a.id 
        WHERE p.competicaoId = :competicaoId AND a.divisao = :divisao 
        ORDER BY p.tempoFinal ASC
    """)
    suspend fun buscarRankingPorDivisao(competicaoId: Long, divisao: String): List<PontuacaoIDSC>

    @Query("SELECT * FROM pontuacoes_idsc WHERE atletaId = :atletaId ORDER BY tempoFinal ASC")
    suspend fun buscarPorAtleta(atletaId: Long): List<PontuacaoIDSC>

    @Query("SELECT * FROM pontuacoes_idsc WHERE atletaId = :atletaId AND competicaoId = :competicaoId AND pista = :pista")
    suspend fun buscarPontuacaoEspecifica(atletaId: Long, competicaoId: Long, pista: String): PontuacaoIDSC?

    @Query("SELECT * FROM pontuacoes_idsc WHERE id = :id")
    suspend fun buscarPorId(id: Long): PontuacaoIDSC?

    @Query("SELECT * FROM pontuacoes_idsc WHERE competicaoId = :competicaoId AND pista = :pista ORDER BY tempoFinal ASC")
    suspend fun buscarRankingPorPista(competicaoId: Long, pista: String): List<PontuacaoIDSC>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(pontuacao: PontuacaoIDSC): Long

    @Update
    suspend fun atualizar(pontuacao: PontuacaoIDSC)

    @Delete
    suspend fun deletar(pontuacao: PontuacaoIDSC)

    @Query("DELETE FROM pontuacoes_idsc WHERE competicaoId = :competicaoId")
    suspend fun deletarPorCompeticao(competicaoId: Long)

    @Query("SELECT COUNT(*) FROM pontuacoes_idsc WHERE competicaoId = :competicaoId")
    suspend fun contarPontuacoesPorCompeticao(competicaoId: Long): Int

    @Query("SELECT DISTINCT pista FROM pontuacoes_idsc WHERE competicaoId = :competicaoId ORDER BY pista")
    suspend fun buscarPistasPorCompeticao(competicaoId: Long): List<String>

    @Query("DELETE FROM pontuacoes_idsc")
    suspend fun deletarTodas()

    // Melhor tempo do atleta
    @Query("SELECT MIN(tempoFinal) FROM pontuacoes_idsc WHERE atletaId = :atletaId AND competicaoId = :competicaoId")
    suspend fun buscarMelhorTempo(atletaId: Long, competicaoId: Long): Double?

    // EstatÃ­sticas gerais
    @Query("SELECT AVG(tempoFinal) FROM pontuacoes_idsc WHERE competicaoId = :competicaoId")
    suspend fun calcularTempoMedio(competicaoId: Long): Double?
}