// File: database/dao/DueloDao.kt (CORRIGIDO)
package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.Duelo

@Dao
interface DueloDao {
    @Query("SELECT * FROM duelos WHERE torneioId = :torneioId ORDER BY fase, numeroRodada")
    suspend fun buscarPorTorneio(torneioId: Long): List<Duelo>

    @Query("SELECT * FROM duelos WHERE torneioId = :torneioId AND fase = :fase")
    suspend fun buscarPorFase(torneioId: Long, fase: String): List<Duelo>

    @Query("SELECT * FROM duelos WHERE id = :id")
    suspend fun buscarPorId(id: Long): Duelo?

    @Query("SELECT * FROM duelos WHERE torneioId = :torneioId AND status = 'PENDENTE'")
    suspend fun buscarProximoDuelo(torneioId: Long): Duelo?

    // Queries específicas para sistema de repescagem
    @Query("SELECT * FROM duelos WHERE torneioId = :torneioId AND fase = 'PRIMEIRA_RODADA' AND status = 'FINALIZADO'")
    suspend fun buscarDuelosPrimeiraRodadaFinalizados(torneioId: Long): List<Duelo>

    @Query("SELECT * FROM duelos WHERE torneioId = :torneioId AND tipoEspecial = 'REPESCAGEM_BYE'")
    suspend fun buscarDueloRepescagem(torneioId: Long): Duelo?

    @Query("SELECT * FROM duelos WHERE torneioId = :torneioId AND fase = 'PRIMEIRA_RODADA' AND status = 'FINALIZADO'")
    suspend fun buscarDuelosComPerdedores(torneioId: Long): List<Duelo>

    @Query("SELECT COUNT(*) FROM duelos WHERE torneioId = :torneioId AND fase = 'PRIMEIRA_RODADA' AND status = 'PENDENTE'")
    suspend fun contarDuelosPendentesPrimeiraRodada(torneioId: Long): Int

    @Insert
    suspend fun inserir(duelo: Duelo): Long

    @Update
    suspend fun atualizar(duelo: Duelo)

    @Delete
    suspend fun deletar(duelo: Duelo)

    @Query("DELETE FROM duelos WHERE torneioId = :torneioId")
    suspend fun deletarPorTorneio(torneioId: Long)

    // Métodos para criação automática de duelos de repescagem
    @Query("UPDATE duelos SET observacao = :observacao WHERE id = :dueloId")
    suspend fun atualizarObservacao(dueloId: Long, observacao: String)

    @Query("SELECT * FROM duelos WHERE torneioId = :torneioId AND tipoEspecial IS NOT NULL ORDER BY dataHoraCriacao DESC")
    suspend fun buscarDuelosEspeciais(torneioId: Long): List<Duelo>
}
