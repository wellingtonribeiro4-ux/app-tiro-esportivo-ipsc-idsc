// File: repository/ChaveamentoRepository.kt
package com.exemplo.tiro_esportivo.repository

import com.exemplo.tiro_esportivo.database.AppDatabase
import com.exemplo.tiro_esportivo.database.entities.*

class ChaveamentoRepository(private val database: AppDatabase) {
    private val torneioDao = database.torneioChaveamentoDao()
    private val dueloDao = database.dueloDao()
    private val participanteDao = database.participanteTorneioDao()
    private val perdedorDao = database.resultadoPerdedorDao()

    // ===== TORNEIOS =====
    suspend fun criarTorneio(torneio: TorneioChaveamento): Long {
        return torneioDao.inserir(torneio)
    }

    suspend fun buscarTorneios(): List<TorneioChaveamento> {
        return torneioDao.buscarTodos()
    }

    suspend fun buscarTorneio(id: Long): TorneioChaveamento? {
        return torneioDao.buscarPorId(id)
    }

    suspend fun buscarTorneioEmAndamento(): List<TorneioChaveamento> {
        return torneioDao.buscarEmAndamento()
    }

    suspend fun atualizarTorneio(torneio: TorneioChaveamento) {
        return torneioDao.atualizar(torneio)
    }

    suspend fun deletarTorneio(torneio: TorneioChaveamento) {
        return torneioDao.deletar(torneio)
    }

    suspend fun deletarTodosTorneios() {
        return torneioDao.deletarTodos()
    }

    // ===== PARTICIPANTES =====
    suspend fun adicionarParticipante(participante: ParticipanteTorneio): Long {
        return participanteDao.inserir(participante)
    }

    suspend fun buscarParticipantes(torneioId: Long): List<ParticipanteTorneio> {
        return participanteDao.buscarPorTorneio(torneioId)
    }

    suspend fun buscarParticipantesAtivos(torneioId: Long): List<ParticipanteTorneio> {
        return participanteDao.buscarAtivos(torneioId)
    }

    suspend fun atualizarParticipante(participante: ParticipanteTorneio) {
        return participanteDao.atualizar(participante)
    }

    suspend fun eliminarParticipante(participante: ParticipanteTorneio) {
        participanteDao.atualizar(participante.copy(eliminado = true))
    }

    suspend fun deletarParticipantesPorTorneio(torneioId: Long) {
        return participanteDao.deletarPorTorneio(torneioId)
    }

    // ===== DUELOS =====
    suspend fun criarDuelo(duelo: Duelo): Long {
        return dueloDao.inserir(duelo)
    }

    suspend fun buscarDuelos(torneioId: Long): List<Duelo> {
        return dueloDao.buscarPorTorneio(torneioId)
    }

    suspend fun buscarDuelo(id: Long): Duelo? {
        return dueloDao.buscarPorId(id)
    }

    suspend fun buscarDuelosPorFase(torneioId: Long, fase: String): List<Duelo> {
        return dueloDao.buscarPorFase(torneioId, fase)
    }

    suspend fun buscarProximoDuelo(torneioId: Long): Duelo? {
        return dueloDao.buscarProximoDuelo(torneioId)
    }

    suspend fun atualizarDuelo(duelo: Duelo) {
        return dueloDao.atualizar(duelo)
    }

    suspend fun deletarDuelo(duelo: Duelo) {
        return dueloDao.deletar(duelo)
    }

    suspend fun deletarDuelosPorTorneio(torneioId: Long) {
        return dueloDao.deletarPorTorneio(torneioId)
    }

    // ===== PERDEDORES (PARA REPESCAGEM) =====
    suspend fun salvarResultadoPerdedor(resultado: ResultadoPerdedor): Long {
        return perdedorDao.inserir(resultado)
    }

    suspend fun buscarMelhorPerdedorIPSC(torneioId: Long, fase: String): ResultadoPerdedor? {
        return perdedorDao.buscarPorFaseIPSC(torneioId, fase).firstOrNull()
    }

    suspend fun buscarMelhorPerdedorIDSC(torneioId: Long, fase: String): ResultadoPerdedor? {
        return perdedorDao.buscarPorFaseIDSC(torneioId, fase).firstOrNull()
    }

    suspend fun buscarTodosPerdedoresIPSC(torneioId: Long, fase: String): List<ResultadoPerdedor> {
        return perdedorDao.buscarPorFaseIPSC(torneioId, fase)
    }

    suspend fun buscarTodosPerdedoresIDSC(torneioId: Long, fase: String): List<ResultadoPerdedor> {
        return perdedorDao.buscarPorFaseIDSC(torneioId, fase)
    }

    suspend fun deletarResultadosPerdedoresPorTorneio(torneioId: Long) {
        return perdedorDao.deletarPorTorneio(torneioId)
    }

    // ===== MÉTODOS ADICIONAIS =====
    suspend fun buscarTorneioPorId(id: Long): TorneioChaveamento? {
        return torneioDao.buscarPorId(id)
    }

    suspend fun buscarTodosTorneios(): List<TorneioChaveamento> {
        return torneioDao.buscarTodos()
    }

    suspend fun salvarResultadoDuelo(
        dueloId: Long,
        pontuacaoAtleta1: Float?,
        tempoAtleta1: Float?,
        pontuacaoAtleta2: Float?,
        tempoAtleta2: Float?
    ) {
        val duelo = dueloDao.buscarPorId(dueloId)
        if (duelo != null) {
            // Determinar vencedor baseado na modalidade
            val torneio = torneioDao.buscarPorId(duelo.torneioId)
            val vencedorId = when (torneio?.modalidade) {
                "IPSC" -> {
                    if (pontuacaoAtleta1 != null && pontuacaoAtleta2 != null &&
                        tempoAtleta1 != null && tempoAtleta2 != null) {
                        val fator1 = pontuacaoAtleta1 / tempoAtleta1
                        val fator2 = pontuacaoAtleta2 / tempoAtleta2
                        if (fator1 > fator2) duelo.atleta1Id else duelo.atleta2Id
                    } else null
                }
                "IDSC" -> {
                    if (tempoAtleta1 != null && tempoAtleta2 != null) {
                        if (tempoAtleta1 < tempoAtleta2) duelo.atleta1Id else duelo.atleta2Id
                    } else null
                }
                else -> null
            }

            if (vencedorId != null) {
                val dueloAtualizado = duelo.copy(
                    vencedorId = vencedorId,
                    pontuacaoAtleta1 = pontuacaoAtleta1,
                    pontuacaoAtleta2 = pontuacaoAtleta2,
                    tempoAtleta1 = tempoAtleta1,
                    tempoAtleta2 = tempoAtleta2,
                    status = "FINALIZADO"
                )
                dueloDao.atualizar(dueloAtualizado)
            }
        }
    }

    suspend fun buscarDuelosPorTorneio(torneioId: Long): List<Duelo> {
        return dueloDao.buscarPorTorneio(torneioId)
    }

    // ===== LIMPEZA E MANUTENÇÃO =====
    suspend fun limparTorneio(torneioId: Long) {
        deletarDuelosPorTorneio(torneioId)
        deletarParticipantesPorTorneio(torneioId)
        deletarResultadosPerdedoresPorTorneio(torneioId)
    }

    suspend fun limparTorneioCompleto(torneioId: Long) {
        limparTorneio(torneioId)
        val torneio = buscarTorneio(torneioId)
        if (torneio != null) {
            deletarTorneio(torneio)
        }
    }

    // ===== VALIDAÇÕES =====
    suspend fun verificarTorneioExiste(torneioId: Long): Boolean {
        return buscarTorneio(torneioId) != null
    }

    suspend fun verificarDueloExiste(dueloId: Long): Boolean {
        return buscarDuelo(dueloId) != null
    }
}