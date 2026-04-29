package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.Atleta

@Dao
interface AtletaDao {

    @Query("SELECT * FROM atletas ORDER BY nome ASC")
    suspend fun buscarTodos(): List<Atleta>

    @Query("SELECT * FROM atletas WHERE competicaoId = :competicaoId ORDER BY nome ASC")
    suspend fun buscarPorCompeticao(competicaoId: Long): List<Atleta>

    @Query("SELECT * FROM atletas WHERE id = :id")
    suspend fun buscarPorId(id: Long): Atleta?

    // âŒ REMOVIDO: buscarPorCpf(cpf: String)

    // âœ… NOVO: Buscar por nome E competiÃ§Ã£o (permite mesmo nome em competiÃ§Ãµes diferentes)
    @Query("SELECT * FROM atletas WHERE nome = :nome AND competicaoId = :competicaoId")
    suspend fun buscarPorNomeECompeticao(nome: String, competicaoId: Long): Atleta?

    @Insert
    suspend fun inserir(atleta: Atleta): Long

    @Update
    suspend fun atualizar(atleta: Atleta)

    @Delete
    suspend fun deletar(atleta: Atleta)

    @Query("SELECT COUNT(*) FROM atletas WHERE competicaoId = :competicaoId")
    suspend fun contarAtletasPorCompeticao(competicaoId: Long): Int

    // âœ… NOVO: Contar TODOS os atletas (para dashboard)
    @Query("SELECT COUNT(*) FROM atletas")
    suspend fun contarTodosAtletas(): Int

    @Query("DELETE FROM atletas")
    suspend fun deletarTodos()
}