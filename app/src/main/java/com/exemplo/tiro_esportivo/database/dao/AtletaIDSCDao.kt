package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.AtletaIDSC

@Dao
interface AtletaIDSCDao {

    @Query("SELECT * FROM atletas_idsc ORDER BY nome ASC")
    suspend fun buscarTodos(): List<AtletaIDSC>

    @Query("SELECT * FROM atletas_idsc WHERE competicaoId = :competicaoId ORDER BY divisao, nome ASC")
    suspend fun buscarPorCompeticao(competicaoId: Long): List<AtletaIDSC>

    @Query("SELECT * FROM atletas_idsc WHERE id = :id")
    suspend fun buscarPorId(id: Long): AtletaIDSC?

    @Query("SELECT * FROM atletas_idsc WHERE nome = :nome AND competicaoId = :competicaoId")
    suspend fun buscarPorNomeECompeticao(nome: String, competicaoId: Long): AtletaIDSC?

    @Query("SELECT * FROM atletas_idsc WHERE divisao = :divisao AND competicaoId = :competicaoId ORDER BY nome ASC")
    suspend fun buscarPorDivisaoECompeticao(divisao: String, competicaoId: Long): List<AtletaIDSC>

    @Insert
    suspend fun inserir(atleta: AtletaIDSC): Long

    @Update
    suspend fun atualizar(atleta: AtletaIDSC)

    @Delete
    suspend fun deletar(atleta: AtletaIDSC)

    @Query("SELECT COUNT(*) FROM atletas_idsc WHERE competicaoId = :competicaoId")
    suspend fun contarAtletasPorCompeticao(competicaoId: Long): Int

    @Query("SELECT COUNT(*) FROM atletas_idsc")
    suspend fun contarTodosAtletas(): Int

    @Query("SELECT DISTINCT divisao FROM atletas_idsc WHERE competicaoId = :competicaoId ORDER BY divisao")
    suspend fun buscarDivisoesPorCompeticao(competicaoId: Long): List<String>

    @Query("DELETE FROM atletas_idsc")
    suspend fun deletarTodos()

    @Query("DELETE FROM atletas_idsc WHERE competicaoId = :competicaoId")
    suspend fun deletarPorCompeticao(competicaoId: Long)
}