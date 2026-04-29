// File: database/dao/TorneioChaveamentoDao.kt (CORRIGIDO)
package com.exemplo.tiro_esportivo.database.dao

import androidx.room.*
import com.exemplo.tiro_esportivo.database.entities.TorneioChaveamento

@Dao
interface TorneioChaveamentoDao {
    @Query("SELECT * FROM torneios_chaveamento ORDER BY dataInicio DESC")
    suspend fun buscarTodos(): List<TorneioChaveamento>

    @Query("SELECT * FROM torneios_chaveamento WHERE id = :id")
    suspend fun buscarPorId(id: Long): TorneioChaveamento?

    @Query("SELECT * FROM torneios_chaveamento WHERE status != 'FINALIZADO'")
    suspend fun buscarEmAndamento(): List<TorneioChaveamento>

    @Query("SELECT * FROM torneios_chaveamento WHERE temRepescagem = 1 AND status = 'EM_ANDAMENTO'")
    suspend fun buscarComRepescagemAtiva(): List<TorneioChaveamento>

    @Query("SELECT * FROM torneios_chaveamento WHERE numeroParticipantes % 2 != 0 AND status IN ('CRIADO', 'EM_ANDAMENTO')")
    suspend fun buscarComNumeroImpar(): List<TorneioChaveamento>

    @Insert
    suspend fun inserir(torneio: TorneioChaveamento): Long

    @Update
    suspend fun atualizar(torneio: TorneioChaveamento)

    @Delete
    suspend fun deletar(torneio: TorneioChaveamento)

    @Query("DELETE FROM torneios_chaveamento")
    suspend fun deletarTodos()

    // Queries específicas para sistema de repescagem
    @Query("UPDATE torneios_chaveamento SET temRepescagem = 1, atletaComByeId = :atletaId WHERE id = :torneioId")
    suspend fun ativarRepescagem(torneioId: Long, atletaId: Long)

    @Query("UPDATE torneios_chaveamento SET melhorPerdedorId = :atletaId WHERE id = :torneioId")
    suspend fun definirMelhorPerdedor(torneioId: Long, atletaId: Long)

    @Query("UPDATE torneios_chaveamento SET faseRepescagemCompleta = 1 WHERE id = :torneioId")
    suspend fun marcarRepescagemCompleta(torneioId: Long)

    // Estatísticas de repescagem
    @Query("SELECT COUNT(*) FROM torneios_chaveamento WHERE temRepescagem = 1")
    suspend fun contarTorneiosComRepescagem(): Int

    @Query("SELECT COUNT(*) FROM torneios_chaveamento WHERE temRepescagem = 1 AND status = 'FINALIZADO' AND atletaComByeId IN (SELECT vencedorId FROM duelos WHERE tipoEspecial = 'REPESCAGEM_BYE')")
    suspend fun contarVitoriasAtletaComBye(): Int

    @Query("SELECT AVG(CAST(faseRepescagemCompleta AS FLOAT)) FROM torneios_chaveamento WHERE temRepescagem = 1")
    suspend fun taxaCompletamentoRepescagem(): Float?
}