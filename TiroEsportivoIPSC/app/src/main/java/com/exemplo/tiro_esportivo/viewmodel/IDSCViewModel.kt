package com.exemplo.tiro_esportivo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.exemplo.tiro_esportivo.database.AppDatabase
import com.exemplo.tiro_esportivo.database.entities.*
import com.exemplo.tiro_esportivo.repository.IDSCRepository
import com.exemplo.tiro_esportivo.utils.IDSCCalculator
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class IDSCViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: IDSCRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = IDSCRepository(database)
    }

    // ===== LIVEDATA =====
    private val _competicoesIDSC = MutableLiveData<List<CompeticaoIDSC>>()
    val competicoesIDSC: LiveData<List<CompeticaoIDSC>> = _competicoesIDSC

    private val _atletasIDSC = MutableLiveData<List<AtletaIDSC>>()
    val atletasIDSC: LiveData<List<AtletaIDSC>> = _atletasIDSC

    private val _rankingIDSC = MutableLiveData<List<PontuacaoIDSC>>()
    val rankingIDSC: LiveData<List<PontuacaoIDSC>> = _rankingIDSC

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _erro = MutableLiveData<String>()
    val erro: LiveData<String> = _erro

    // ESTATÍSTICAS DASHBOARD
    private val _totalCompeticoesIDSC = MutableLiveData<Int>()
    val totalCompeticoesIDSC: LiveData<Int> = _totalCompeticoesIDSC

    private val _totalAtletasIDSC = MutableLiveData<Int>()
    val totalAtletasIDSC: LiveData<Int> = _totalAtletasIDSC

    // ===== COMPETIÇÕES IDSC =====
    fun criarCompeticaoIDSC(
        nome: String,
        local: String = "",
        tipo: String = "NACIONAL",
        nivel: String = "NIVEL_1",
        pistas: List<String> = emptyList(),
        observacoes: String = ""
    ) {
        viewModelScope.launch {
            try {
                _loading.value = true

                val competicao = CompeticaoIDSC(
                    nome = nome,
                    data = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()),
                    local = local,
                    tipo = tipo,
                    nivel = nivel,
                    pistas = Gson().toJson(pistas),
                    observacoes = observacoes
                )

                repository.inserirCompeticaoIDSC(competicao)
                carregarCompeticoesIDSC()
                atualizarEstatisticasIDSC()

            } catch (e: Exception) {
                _erro.value = "Erro ao criar competição IDSC: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarCompeticoesIDSC() {
        viewModelScope.launch {
            try {
                _loading.value = true
                val lista = repository.buscarTodasCompeticoesIDSC()
                _competicoesIDSC.value = lista
                _totalCompeticoesIDSC.value = lista.size
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar competições IDSC: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    // ===== ATLETAS IDSC =====
    fun cadastrarAtletaIDSC(
        nome: String,
        telefone: String,
        divisao: String,
        calibre: String,
        numeroArma: String,
        modelo: String,
        fabricante: String,
        fatorDeclarado: Int,
        competicaoId: Long
    ) {
        viewModelScope.launch {
            try {
                _loading.value = true

                // Verificar se atleta já existe na competição
                val atletaExistente = repository.buscarAtletaIDSCPorNomeECompeticao(nome, competicaoId)
                if (atletaExistente != null) {
                    _erro.value = "Atleta '$nome' já está cadastrado nesta competição IDSC!"
                    return@launch
                }

                // Validar divisão e calibre
                if (!IDSCCalculator.validarDivisao(calibre, divisao)) {
                    _erro.value = "Calibre '$calibre' não é compatível com a divisão '$divisao'"
                    return@launch
                }

                // Validar fator mínimo
                val fatorMinimo = IDSCCalculator.obterFatorMinimo(divisao)
                if (fatorDeclarado < fatorMinimo) {
                    _erro.value = "Fator declarado ($fatorDeclarado) é menor que o mínimo para $divisao ($fatorMinimo)"
                    return@launch
                }

                val atleta = AtletaIDSC(
                    nome = nome,
                    telefone = telefone,
                    divisao = divisao,
                    calibre = calibre,
                    numeroArma = numeroArma,
                    modelo = modelo,
                    fabricante = fabricante,
                    fatorDeclarado = fatorDeclarado,
                    fatorVerificado = false,
                    competicaoId = competicaoId
                )

                repository.inserirAtletaIDSC(atleta)
                carregarAtletasPorCompeticao(competicaoId)
                atualizarEstatisticasIDSC()

            } catch (e: Exception) {
                _erro.value = "Erro ao cadastrar atleta IDSC: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarAtletasPorCompeticao(competicaoId: Long) {
        viewModelScope.launch {
            try {
                _loading.value = true
                val lista = repository.buscarAtletasIDSCPorCompeticao(competicaoId)
                _atletasIDSC.value = lista
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar atletas IDSC: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarTodosAtletasIDSC() {
        viewModelScope.launch {
            try {
                _loading.value = true
                val lista = repository.buscarTodosAtletasIDSC()
                _atletasIDSC.value = lista
                _totalAtletasIDSC.value = lista.size
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar atletas IDSC: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    // ===== PONTUAÇÕES IDSC =====
    fun salvarPontuacaoIDSC(
        atletaId: Long,
        competicaoId: Long,
        pista: String,
        tempoBase: Double,
        zona0: Int,
        zona2: Int,
        zona5: Int,
        misses: Int,
        eps: Int,
        refens: Int,
        antidesportiva: Int,
        tempoExcedido: Double
    ) {
        viewModelScope.launch {
            try {
                _loading.value = true

                // Calcular penalidades usando sistema IDSC
                val penalidades = IDSCCalculator.calcularPenalidades(
                    zona0, zona2, zona5, misses, eps, refens, antidesportiva, tempoExcedido
                )

                val tempoFinal = IDSCCalculator.calcularTempoFinal(tempoBase, penalidades)

                // Verificar se já existe pontuação para esta pista
                val pontuacaoExistente = repository.buscarPontuacaoIDSCEspecifica(
                    atletaId, competicaoId, pista
                )

                val novaPontuacao = PontuacaoIDSC(
                    id = pontuacaoExistente?.id ?: 0,
                    atletaId = atletaId,
                    competicaoId = competicaoId,
                    pista = pista,
                    tempoBase = tempoBase,
                    zona0 = zona0,
                    zona2 = zona2,
                    zona5 = zona5,
                    misses = misses,
                    eps = eps,
                    refens = refens,
                    antidesportiva = antidesportiva,
                    tempoExcedido = tempoExcedido,
                    penalidades = penalidades,
                    tempoFinal = tempoFinal,
                    dataRegistro = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
                )

                if (pontuacaoExistente != null) {
                    // No IDSC, só substitui se o novo tempo for MENOR (melhor)
                    if (tempoFinal < pontuacaoExistente.tempoFinal) {
                        repository.atualizarPontuacaoIDSC(novaPontuacao)
                        _erro.value = "✅ Novo tempo é melhor! Pontuação atualizada."
                    } else {
                        _erro.value = "ℹ️ Tempo atual (${String.format("%.2f", pontuacaoExistente.tempoFinal)}s) é melhor que o novo (${String.format("%.2f", tempoFinal)}s). Mantida a anterior."
                    }
                } else {
                    // Primeira pontuação, salvar normalmente
                    repository.salvarPontuacaoIDSC(novaPontuacao)
                    _erro.value = "✅ Pontuação IDSC salva com sucesso!"
                }

                carregarRankingIDSC(competicaoId)

            } catch (e: Exception) {
                _erro.value = "Erro ao salvar pontuação IDSC: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarRankingIDSC(competicaoId: Long) {
        viewModelScope.launch {
            try {
                _loading.value = true
                val lista = repository.buscarRankingIDSCPorCompeticao(competicaoId)
                _rankingIDSC.value = lista
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar ranking IDSC: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarRankingPorDivisao(competicaoId: Long, divisao: String) {
        viewModelScope.launch {
            try {
                _loading.value = true
                val lista = repository.buscarRankingIDSCPorDivisao(competicaoId, divisao)
                _rankingIDSC.value = lista
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar ranking por divisão: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    // ===== ESTATÍSTICAS =====
    fun atualizarEstatisticasIDSC() {
        viewModelScope.launch {
            try {
                val totalComp = repository.contarCompeticoesIDSC()
                val totalAtl = repository.contarTodosAtletasIDSC()

                _totalCompeticoesIDSC.value = totalComp
                _totalAtletasIDSC.value = totalAtl
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar estatísticas IDSC: ${e.message}"
            }
        }
    }

    // ===== ENCERRAR COMPETIÇÕES IDSC =====
    fun encerrarTodasCompeticoesIDSC() {
        viewModelScope.launch {
            try {
                _loading.value = true

                // Deletar todas as pontuações IDSC
                repository.deletarTodasPontuacoesIDSC()

                // Deletar todos os atletas IDSC
                repository.deletarTodosAtletasIDSC()

                // Deletar todas as competições IDSC
                repository.deletarTodasCompeticoesIDSC()

                // Limpar LiveData
                _competicoesIDSC.value = emptyList()
                _atletasIDSC.value = emptyList()
                _rankingIDSC.value = emptyList()
                _totalCompeticoesIDSC.value = 0
                _totalAtletasIDSC.value = 0

            } catch (e: Exception) {
                _erro.value = "Erro ao encerrar competições IDSC: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    // ===== UTILITÁRIOS =====
    fun limparErro() {
        _erro.value = ""
    }

    // Buscar pontuações por atleta (callback)
    fun buscarPontuacoesIDSCPorAtleta(atletaId: Long, callback: (List<PontuacaoIDSC>) -> Unit) {
        viewModelScope.launch {
            try {
                val pontuacoes = repository.buscarPontuacoesIDSCPorAtleta(atletaId)
                callback(pontuacoes)
            } catch (e: Exception) {
                callback(emptyList())
            }
        }
    }

    // Buscar divisões de uma competição
    fun buscarDivisoesPorCompeticao(competicaoId: Long, callback: (List<String>) -> Unit) {
        viewModelScope.launch {
            try {
                val divisoes = repository.buscarDivisoesPorCompeticao(competicaoId)
                callback(divisoes)
            } catch (e: Exception) {
                callback(emptyList())
            }
        }
    }
}