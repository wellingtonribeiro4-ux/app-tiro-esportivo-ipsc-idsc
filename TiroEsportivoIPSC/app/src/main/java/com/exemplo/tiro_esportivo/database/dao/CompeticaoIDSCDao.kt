package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.CompeticaoIDSC

@Dao
interface CompeticaoIDSCDao {

    @Query("SELECT * FROM competicoes_idsc ORDER BY data DESC")
    suspend fun buscarTodas(): List<CompeticaoIDSC>

    @Query("SELECT * FROM competicoes_idsc WHERE id = :id")
    suspend fun buscarPorId(id: Long): CompeticaoIDSC?

    @Query("SELECT * FROM competicoes_idsc WHERE tipo = :tipo ORDER BY data DESC")
    suspend fun buscarPorTipo(tipo: String): List<CompeticaoIDSC>

    @Insert
    suspend fun inserir(competicao: CompeticaoIDSC): Long

    @Update
    suspend fun atualizar(competicao: CompeticaoIDSC)

    @Delete
    suspend fun deletar(competicao: CompeticaoIDSC)

    @Query("SELECT COUNT(*) FROM competicoes_idsc")
    suspend fun contarCompeticoes(): Int

    @Query("DELETE FROM competicoes_idsc")
    suspend fun deletarTodas()
}