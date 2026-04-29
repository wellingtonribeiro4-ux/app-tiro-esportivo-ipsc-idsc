package com.exemplo.tiro_esportivo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.exemplo.tiro_esportivo.database.AppDatabase
import com.exemplo.tiro_esportivo.database.entities.Atleta
import com.exemplo.tiro_esportivo.database.entities.Competicao
import com.exemplo.tiro_esportivo.database.entities.Pontuacao
import com.exemplo.tiro_esportivo.repository.TiroEsportivoRepository
import com.exemplo.tiro_esportivo.utils.IpscCalculator
import com.google.gson.Gson
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TiroEsportivoRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TiroEsportivoRepository(database)
    }

    // ===== LIVEDATA =====
    private val _competicoes = MutableLiveData<List<Competicao>>()
    val competicoes: LiveData<List<Competicao>> = _competicoes

    private val _atletas = MutableLiveData<List<Atleta>>()
    val atletas: LiveData<List<Atleta>> = _atletas

    private val _ranking = MutableLiveData<List<Pontuacao>>()
    val ranking: LiveData<List<Pontuacao>> = _ranking

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _erro = MutableLiveData<String>()
    val erro: LiveData<String> = _erro

    // ✅ NOVO: Estatísticas para o dashboard
    private val _totalCompeticoes = MutableLiveData<Int>()
    val totalCompeticoes: LiveData<Int> = _totalCompeticoes

    private val _totalAtletas = MutableLiveData<Int>()
    val totalAtletas: LiveData<Int> = _totalAtletas

    // ===== COMPETIÇÕES =====
    fun criarCompeticao(nome: String, modalidades: List<String>, local: String = "") {
        viewModelScope.launch {
            try {
                _loading.value = true

                val competicao = Competicao(
                    nome = nome,
                    data = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date()),
                    local = local,
                    modalidades = Gson().toJson(modalidades)
                )

                repository.inserirCompeticao(competicao)
                carregarCompeticoes()
                atualizarEstatisticas() // ✅ NOVO: Atualizar contadores

            } catch (e: Exception) {
                _erro.value = "Erro ao criar competição: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarCompeticoes() {
        viewModelScope.launch {
            try {
                _loading.value = true
                val lista = repository.buscarTodasCompeticoes()
                _competicoes.value = lista
                _totalCompeticoes.value = lista.size // ✅ NOVO: Atualizar contador
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar competições: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    // ===== ATLETAS =====
    fun cadastrarAtleta(
        nome: String, telefone: String,
        sigma: String, cr: String, numeroSerie: String,
        modelo: String, competicaoId: Long
    ) {
        viewModelScope.launch {
            try {
                _loading.value = true

                // ✅ NOVA VALIDAÇÃO: Verificar se atleta já existe na MESMA competição
                val atletaExistente = repository.buscarAtletaPorNomeECompeticao(nome, competicaoId)
                if (atletaExistente != null) {
                    _erro.value = "Atleta '$nome' já está cadastrado nesta competição!"
                    return@launch
                }

                val atleta = Atleta(
                    nome = nome,
                    // ❌ REMOVIDO: cpf = cpf,
                    telefone = telefone,
                    sigma = sigma,
                    cr = cr,
                    numeroSerie = numeroSerie,
                    modelo = modelo,
                    competicaoId = competicaoId
                )

                repository.inserirAtleta(atleta)
                carregarAtletasPorCompeticao(competicaoId)
                atualizarEstatisticas() // ✅ NOVO: Atualizar contadores

            } catch (e: Exception) {
                _erro.value = "Erro ao cadastrar atleta: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarAtletasPorCompeticao(competicaoId: Long) {
        viewModelScope.launch {
            try {
                _loading.value = true
                val lista = repository.buscarAtletasPorCompeticao(competicaoId)
                _atletas.value = lista
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar atletas: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarTodosAtletas() {
        viewModelScope.launch {
            try {
                _loading.value = true
                val lista = repository.buscarTodosAtletas()
                _atletas.value = lista
                _totalAtletas.value = lista.size // ✅ NOVO: Atualizar contador correto
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar atletas: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    // ✅ NOVO: Buscar pontuações por atleta
    fun buscarPontuacoesPorAtleta(atletaId: Long, callback: (List<Pontuacao>) -> Unit) {
        viewModelScope.launch {
            try {
                val pontuacoes = repository.buscarPontuacoesPorAtleta(atletaId)
                callback(pontuacoes)
            } catch (e: Exception) {
                callback(emptyList())
            }
        }
    }

    // ===== PONTUAÇÕES =====
    fun salvarPontuacao(
        atletaId: Long, competicaoId: Long, modalidade: String,
        targetA: Int, targetC: Int, targetD: Int,
        metaisAcertados: Int, misses: Int, noShoots: Int,
        extraPenalties: Int, tempo: Double
    ) {
        viewModelScope.launch {
            try {
                _loading.value = true

                val pontosTotais = IpscCalculator.calcularPontuacao(
                    targetA, targetC, targetD, metaisAcertados,
                    misses, noShoots, extraPenalties
                )

                val fator = IpscCalculator.calcularFator(pontosTotais, tempo)

                // ✅ NOVA LÓGICA: Verificar se já existe pontuação para esta modalidade
                val pontuacaoExistente = repository.buscarPontuacaoEspecifica(
                    atletaId, competicaoId, modalidade
                )

                val novaPontuacao = Pontuacao(
                    id = pontuacaoExistente?.id ?: 0, // Se existe, usar o mesmo ID para substituir
                    atletaId = atletaId,
                    competicaoId = competicaoId,
                    modalidade = modalidade,
                    targetA = targetA,
                    targetC = targetC,
                    targetD = targetD,
                    metaisAcertados = metaisAcertados,
                    metaisTotal = 10,
                    misses = misses,
                    noShoots = noShoots,
                    extraPenalties = extraPenalties,
                    tempo = tempo,
                    pontosTotais = pontosTotais,
                    fator = fator
                )

                if (pontuacaoExistente != null) {
                    // ✅ REGRA: Só substitui se a nova pontuação for melhor
                    if (fator > pontuacaoExistente.fator) {
                        repository.atualizarPontuacao(novaPontuacao)
                        _erro.value = "✅ Nova pontuação é melhor! Atualizada com sucesso!"
                    } else {
                        _erro.value = "ℹ️ Pontuação atual (${String.format("%.4f", pontuacaoExistente.fator)}) é melhor que a nova (${String.format("%.4f", fator)}). Mantida a anterior."
                    }
                } else {
                    // Primeira pontuação, salvar normalmente
                    repository.salvarPontuacao(novaPontuacao)
                }

                carregarRanking(competicaoId)

            } catch (e: Exception) {
                _erro.value = "Erro ao salvar pontuação: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarRanking(competicaoId: Long) {
        viewModelScope.launch {
            try {
                _loading.value = true
                val lista = repository.buscarRankingPorCompeticao(competicaoId)
                _ranking.value = lista
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar ranking: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    // ===== ESTATÍSTICAS =====
    // ✅ NOVO: Atualizar estatísticas do dashboard
    fun atualizarEstatisticas() {
        viewModelScope.launch {
            try {
                val totalComp = repository.contarCompeticoes()
                val totalAtl = repository.contarTodosAtletas() // ✅ CORRIGIDO: Conta TODOS os atletas

                _totalCompeticoes.value = totalComp
                _totalAtletas.value = totalAtl
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar estatísticas: ${e.message}"
            }
        }
    }

    // ===== ENCERRAR COMPETIÇÕES =====
    fun encerrarTodasCompeticoes() {
        viewModelScope.launch {
            try {
                _loading.value = true

                // Deletar todas as pontuações
                repository.deletarTodasPontuacoes()

                // Deletar todos os atletas
                repository.deletarTodosAtletas()

                // Deletar todas as competições
                repository.deletarTodasCompeticoes()

                // Limpar LiveData
                _competicoes.value = emptyList()
                _atletas.value = emptyList()
                _ranking.value = emptyList()
                _totalCompeticoes.value = 0
                _totalAtletas.value = 0

            } catch (e: Exception) {
                _erro.value = "Erro ao encerrar competições: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    // ===== UTILITÁRIOS =====
    fun limparErro() {
        _erro.value = ""
    }
}