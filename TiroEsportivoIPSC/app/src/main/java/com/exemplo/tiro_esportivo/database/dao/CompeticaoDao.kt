package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.Competicao

@Dao
interface CompeticaoDao {

    @Query("SELECT * FROM competicoes ORDER BY data DESC")
    suspend fun buscarTodas(): List<Competicao>

    @Query("SELECT * FROM competicoes WHERE id = :id")
    suspend fun buscarPorId(id: Long): Competicao?

    @Insert
    suspend fun inserir(competicao: Competicao): Long

    @Update
    suspend fun atualizar(competicao: Competicao)

    @Delete
    suspend fun deletar(competicao: Competicao)

    @Query("SELECT COUNT(*) FROM competicoes")
    suspend fun contarCompeticoes(): Int

    @Query("DELETE FROM competicoes")
    suspend fun deletarTodas()
}