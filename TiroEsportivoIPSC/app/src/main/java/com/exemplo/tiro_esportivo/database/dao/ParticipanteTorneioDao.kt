// File: database/dao/ParticipanteTorneioDao.kt (CORRIGIDO)
package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.ParticipanteTorneio

@Dao
interface ParticipanteTorneioDao {
    @Query("SELECT * FROM participantes_torneio WHERE torneioId = :torneioId ORDER BY posicaoSorteio")
    suspend fun buscarPorTorneio(torneioId: Long): List<ParticipanteTorneio>

    @Query("SELECT * FROM participantes_torneio WHERE torneioId = :torneioId AND eliminado = 0")
    suspend fun buscarAtivos(torneioId: Long): List<ParticipanteTorneio>

    @Query("SELECT * FROM participantes_torneio WHERE torneioId = :torneioId AND temBye = 1")
    suspend fun buscarAtletaComBye(torneioId: Long): ParticipanteTorneio?

    @Query("SELECT * FROM participantes_torneio WHERE torneioId = :torneioId AND eliminado = 1 AND fase = 'PRIMEIRA_RODADA'")
    suspend fun buscarEliminadosPrimeiraRodada(torneioId: Long): List<ParticipanteTorneio>

    @Insert
    suspend fun inserir(participante: ParticipanteTorneio): Long

    @Update
    suspend fun atualizar(participante: ParticipanteTorneio)

    @Query("DELETE FROM participantes_torneio WHERE torneioId = :torneioId")
    suspend fun deletarPorTorneio(torneioId: Long)

    // Métodos específicos para repescagem
    @Query("UPDATE participantes_torneio SET temBye = 1 WHERE torneioId = :torneioId AND atletaId = :atletaId")
    suspend fun marcarAtletaComBye(torneioId: Long, atletaId: Long)

    @Query("UPDATE participantes_torneio SET melhorPerdedor = 1 WHERE torneioId = :torneioId AND atletaId = :atletaId")
    suspend fun marcarMelhorPerdedor(torneioId: Long, atletaId: Long)

    @Query("UPDATE participantes_torneio SET aguardandoRepescagem = 1 WHERE torneioId = :torneioId AND temBye = 1")
    suspend fun marcarAguardandoRepescagem(torneioId: Long)

    @Query("SELECT COUNT(*) FROM participantes_torneio WHERE torneioId = :torneioId AND temBye = 1")
    suspend fun contarAtletasComBye(torneioId: Long): Int
}