package com.exemplo.tiro_esportivo.repository

import com.exemplo.tiro_esportivo.database.AppDatabase
import com.exemplo.tiro_esportivo.database.entities.AtletaIDSC
import com.exemplo.tiro_esportivo.database.entities.CompeticaoIDSC
import com.exemplo.tiro_esportivo.database.entities.PontuacaoIDSC

class IDSCRepository(private val database: AppDatabase) {

    private val competicaoIDSCDao = database.competicaoIDSCDao()
    private val atletaIDSCDao = database.atletaIDSCDao()
    private val pontuacaoIDSCDao = database.pontuacaoIDSCDao()

    // ===== COMPETIÃ‡Ã•ES IDSC =====
    suspend fun inserirCompeticaoIDSC(competicao: CompeticaoIDSC): Long {
        return competicaoIDSCDao.inserir(competicao)
    }

    suspend fun buscarTodasCompeticoesIDSC(): List<CompeticaoIDSC> {
        return competicaoIDSCDao.buscarTodas()
    }

    suspend fun buscarCompeticaoIDSCPorId(id: Long): CompeticaoIDSC? {
        return competicaoIDSCDao.buscarPorId(id)
    }

    suspend fun buscarCompeticoesIDSCPorTipo(tipo: String): List<CompeticaoIDSC> {
        return competicaoIDSCDao.buscarPorTipo(tipo)
    }

    suspend fun contarCompeticoesIDSC(): Int {
        return competicaoIDSCDao.contarCompeticoes()
    }

    suspend fun deletarTodasCompeticoesIDSC() {
        return competicaoIDSCDao.deletarTodas()
    }

    suspend fun atualizarCompeticaoIDSC(competicao: CompeticaoIDSC) {
        return competicaoIDSCDao.atualizar(competicao)
    }

    suspend fun deletarCompeticaoIDSC(competicao: CompeticaoIDSC) {
        return competicaoIDSCDao.deletar(competicao)
    }

    // ===== ATLETAS IDSC =====
    suspend fun inserirAtletaIDSC(atleta: AtletaIDSC): Long {
        return atletaIDSCDao.inserir(atleta)
    }

    suspend fun buscarTodosAtletasIDSC(): List<AtletaIDSC> {
        return atletaIDSCDao.buscarTodos()
    }

    suspend fun buscarAtletasIDSCPorCompeticao(competicaoId: Long): List<AtletaIDSC> {
        return atletaIDSCDao.buscarPorCompeticao(competicaoId)
    }

    suspend fun buscarAtletaIDSCPorId(id: Long): AtletaIDSC? {
        return atletaIDSCDao.buscarPorId(id)
    }

    suspend fun buscarAtletaIDSCPorNomeECompeticao(nome: String, competicaoId: Long): AtletaIDSC? {
        return atletaIDSCDao.buscarPorNomeECompeticao(nome, competicaoId)
    }

    suspend fun buscarAtletasIDSCPorDivisao(divisao: String, competicaoId: Long): List<AtletaIDSC> {
        return atletaIDSCDao.buscarPorDivisaoECompeticao(divisao, competicaoId)
    }

    suspend fun contarTodosAtletasIDSC(): Int {
        return atletaIDSCDao.contarTodosAtletas()
    }

    suspend fun deletarTodosAtletasIDSC() {
        return atletaIDSCDao.deletarTodos()
    }

    suspend fun atualizarAtletaIDSC(atleta: AtletaIDSC) {
        return atletaIDSCDao.atualizar(atleta)
    }

    suspend fun deletarAtletaIDSC(atleta: AtletaIDSC) {
        return atletaIDSCDao.deletar(atleta)
    }

    suspend fun buscarDivisoesPorCompeticao(competicaoId: Long): List<String> {
        return atletaIDSCDao.buscarDivisoesPorCompeticao(competicaoId)
    }

    // ===== PONTUAÃ‡Ã•ES IDSC =====
    suspend fun salvarPontuacaoIDSC(pontuacao: PontuacaoIDSC): Long {
        return pontuacaoIDSCDao.inserir(pontuacao)
    }

    suspend fun atualizarPontuacaoIDSC(pontuacao: PontuacaoIDSC) {
        return pontuacaoIDSCDao.atualizar(pontuacao)
    }

    suspend fun buscarRankingIDSCPorCompeticao(competicaoId: Long): List<PontuacaoIDSC> {
        return pontuacaoIDSCDao.buscarRankingPorCompeticao(competicaoId)
    }

    suspend fun buscarRankingIDSCPorDivisao(competicaoId: Long, divisao: String): List<PontuacaoIDSC> {
        return pontuacaoIDSCDao.buscarRankingPorDivisao(competicaoId, divisao)
    }

    suspend fun buscarPontuacoesIDSCPorAtleta(atletaId: Long): List<PontuacaoIDSC> {
        return pontuacaoIDSCDao.buscarPorAtleta(atletaId)
    }

    suspend fun buscarPontuacaoIDSCEspecifica(atletaId: Long, competicaoId: Long, pista: String): PontuacaoIDSC? {
        return pontuacaoIDSCDao.buscarPontuacaoEspecifica(atletaId, competicaoId, pista)
    }

    suspend fun buscarPontuacaoIDSCPorId(id: Long): PontuacaoIDSC? {
        return pontuacaoIDSCDao.buscarPorId(id)
    }

    suspend fun buscarRankingIDSCPorPista(competicaoId: Long, pista: String): List<PontuacaoIDSC> {
        return pontuacaoIDSCDao.buscarRankingPorPista(competicaoId, pista)
    }

    suspend fun deletarTodasPontuacoesIDSC() {
        return pontuacaoIDSCDao.deletarTodas()
    }

    suspend fun deletarPontuacoesIDSCPorCompeticao(competicaoId: Long) {
        return pontuacaoIDSCDao.deletarPorCompeticao(competicaoId)
    }

    suspend fun contarPontuacoesIDSCPorCompeticao(competicaoId: Long): Int {
        return pontuacaoIDSCDao.contarPontuacoesPorCompeticao(competicaoId)
    }

    suspend fun buscarPistasIDSCPorCompeticao(competicaoId: Long): List<String> {
        return pontuacaoIDSCDao.buscarPistasPorCompeticao(competicaoId)
    }

    suspend fun buscarMelhorTempoIDSC(atletaId: Long, competicaoId: Long): Double? {
        return pontuacaoIDSCDao.buscarMelhorTempo(atletaId, competicaoId)
    }

    suspend fun calcularTempoMedioIDSC(competicaoId: Long): Double? {
        return pontuacaoIDSCDao.calcularTempoMedio(competicaoId)
    }
}