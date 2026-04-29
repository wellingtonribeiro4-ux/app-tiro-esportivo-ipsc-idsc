package com.exemplo.tiro_esportivo.repository

import com.exemplo.tiro_esportivo.database.AppDatabase
import com.exemplo.tiro_esportivo.database.entities.Atleta
import com.exemplo.tiro_esportivo.database.entities.Competicao
import com.exemplo.tiro_esportivo.database.entities.Pontuacao

class TiroEsportivoRepository(private val database: AppDatabase) {

    private val competicaoDao = database.competicaoDao()
    private val atletaDao = database.atletaDao()
    private val pontuacaoDao = database.pontuacaoDao()

    // ===== COMPETIÇÕES =====
    suspend fun inserirCompeticao(competicao: Competicao): Long {
        return competicaoDao.inserir(competicao)
    }

    suspend fun buscarTodasCompeticoes(): List<Competicao> {
        return competicaoDao.buscarTodas()
    }

    suspend fun buscarCompeticaoPorId(id: Long): Competicao? {
        return competicaoDao.buscarPorId(id)
    }

    suspend fun contarCompeticoes(): Int {
        return competicaoDao.contarCompeticoes()
    }

    suspend fun deletarTodasCompeticoes() {
        return competicaoDao.deletarTodas()
    }

    // ===== ATLETAS =====
    suspend fun inserirAtleta(atleta: Atleta): Long {
        return atletaDao.inserir(atleta)
    }

    suspend fun buscarTodosAtletas(): List<Atleta> {
        return atletaDao.buscarTodos()
    }

    suspend fun buscarAtletasPorCompeticao(competicaoId: Long): List<Atleta> {
        return atletaDao.buscarPorCompeticao(competicaoId)
    }

    suspend fun buscarAtletaPorId(id: Long): Atleta? {
        return atletaDao.buscarPorId(id)
    }

    // ❌ REMOVIDO: buscarAtletaPorCpf(cpf: String)

    // ✅ NOVO: Buscar por nome E competição
    suspend fun buscarAtletaPorNomeECompeticao(nome: String, competicaoId: Long): Atleta? {
        return atletaDao.buscarPorNomeECompeticao(nome, competicaoId)
    }

    // ✅ NOVO: Contar TODOS os atletas
    suspend fun contarTodosAtletas(): Int {
        return atletaDao.contarTodosAtletas()
    }

    suspend fun deletarTodosAtletas() {
        return atletaDao.deletarTodos()
    }

    // ===== PONTUAÇÕES =====
    suspend fun salvarPontuacao(pontuacao: Pontuacao): Long {
        return pontuacaoDao.inserir(pontuacao)
    }

    // ✅ NOVO: Atualizar pontuação existente
    suspend fun atualizarPontuacao(pontuacao: Pontuacao) {
        return pontuacaoDao.atualizar(pontuacao)
    }

    suspend fun buscarRankingPorCompeticao(competicaoId: Long): List<Pontuacao> {
        return pontuacaoDao.buscarRankingPorCompeticao(competicaoId)
    }

    suspend fun buscarPontuacoesPorAtleta(atletaId: Long): List<Pontuacao> {
        return pontuacaoDao.buscarPorAtleta(atletaId)
    }

    suspend fun buscarPontuacaoEspecifica(
        atletaId: Long,
        competicaoId: Long,
        modalidade: String
    ): Pontuacao? {
        return pontuacaoDao.buscarPontuacaoEspecifica(atletaId, competicaoId, modalidade)
    }

    suspend fun deletarTodasPontuacoes() {
        return pontuacaoDao.deletarTodas()
    }
}