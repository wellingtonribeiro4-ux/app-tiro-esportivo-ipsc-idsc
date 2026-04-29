package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.Pontuacao

@Dao
interface PontuacaoDao {

    @Query("SELECT * FROM pontuacoes WHERE competicaoId = :competicaoId ORDER BY fator DESC")
    suspend fun buscarRankingPorCompeticao(competicaoId: Long): List<Pontuacao>

    @Query("SELECT * FROM pontuacoes WHERE atletaId = :atletaId ORDER BY id DESC")
    suspend fun buscarPorAtleta(atletaId: Long): List<Pontuacao>

    @Query("SELECT * FROM pontuacoes WHERE atletaId = :atletaId AND competicaoId = :competicaoId AND modalidade = :modalidade")
    suspend fun buscarPontuacaoEspecifica(atletaId: Long, competicaoId: Long, modalidade: String): Pontuacao?

    @Query("SELECT * FROM pontuacoes WHERE id = :id")
    suspend fun buscarPorId(id: Long): Pontuacao?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(pontuacao: Pontuacao): Long

    @Update
    suspend fun atualizar(pontuacao: Pontuacao)

    @Delete
    suspend fun deletar(pontuacao: Pontuacao)

    @Query("DELETE FROM pontuacoes WHERE competicaoId = :competicaoId")
    suspend fun deletarPorCompeticao(competicaoId: Long)

    @Query("SELECT COUNT(*) FROM pontuacoes WHERE competicaoId = :competicaoId")
    suspend fun contarPontuacoesPorCompeticao(competicaoId: Long): Int

    @Query("SELECT modalidade FROM pontuacoes WHERE competicaoId = :competicaoId GROUP BY modalidade")
    suspend fun buscarModalidadesPorCompeticao(competicaoId: Long): List<String>

    @Query("DELETE FROM pontuacoes")
    suspend fun deletarTodas()
}