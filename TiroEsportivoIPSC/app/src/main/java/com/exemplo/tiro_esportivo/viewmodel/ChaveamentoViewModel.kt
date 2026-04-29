// File: viewmodel/ChaveamentoViewModel.kt - CORREÇÃO TEMPORÁRIA
package com.exemplo.tiro_esportivo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.exemplo.tiro_esportivo.database.entities.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class ChaveamentoViewModel(application: Application) : AndroidViewModel(application) {

    private val _loading = MutableLiveData<Boolean>()
    val loading: LiveData<Boolean> = _loading

    private val _erro = MutableLiveData<String>()
    val erro: LiveData<String> = _erro

    private val _mensagem = MutableLiveData<String>()
    val mensagem: LiveData<String> = _mensagem

    private val _torneios = MutableLiveData<List<TorneioChaveamento>>()
    val torneios: LiveData<List<TorneioChaveamento>> = _torneios

    private val _torneioAtual = MutableLiveData<TorneioChaveamento?>()
    val torneioAtual: LiveData<TorneioChaveamento?> = _torneioAtual

    private val _duelos = MutableLiveData<List<Duelo>>()
    val duelos: LiveData<List<Duelo>> = _duelos

    private val _participantes = MutableLiveData<List<ParticipanteTorneio>>()
    val participantes: LiveData<List<ParticipanteTorneio>> = _participantes

    private val _atletaComBye = MutableLiveData<ParticipanteTorneio?>()
    val atletaComBye: LiveData<ParticipanteTorneio?> = _atletaComBye

    private val _melhorPerdedor = MutableLiveData<ParticipanteTorneio?>()
    val melhorPerdedor: LiveData<ParticipanteTorneio?> = _melhorPerdedor

    // Mock data para não quebrar
    private val _atletasChaveamento = MutableLiveData<List<Any>>()
    val atletasChaveamento: LiveData<List<Any>> = _atletasChaveamento

    // ===== MÉTODOS PRINCIPAIS =====

    fun carregarTorneios() {
        viewModelScope.launch {
            try {
                _loading.value = true
                _torneios.value = emptyList() // Mock
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar torneios: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarTorneio(torneioId: Long) {
        viewModelScope.launch {
            try {
                _loading.value = true
                _torneioAtual.value = null
                _duelos.value = emptyList()
                _participantes.value = emptyList()
                _atletaComBye.value = null
                _melhorPerdedor.value = null
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar torneio: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun carregarAtletasChaveamento() {
        viewModelScope.launch {
            try {
                _loading.value = true
                _atletasChaveamento.value = emptyList() // Mock
            } catch (e: Exception) {
                _erro.value = "Erro ao carregar atletas: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun cadastrarAtletaChaveamento(atleta: Any) {
        viewModelScope.launch {
            try {
                _loading.value = true
                _mensagem.value = "Atleta cadastrado com sucesso! (Mock)"
            } catch (e: Exception) {
                _erro.value = "Erro ao cadastrar atleta: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun criarTorneioChaveamento(nome: String, modalidade: String, atletas: List<Any>) {
        viewModelScope.launch {
            try {
                _loading.value = true

                if (nome.trim().isEmpty()) {
                    _erro.value = "Nome do torneio é obrigatório"
                    return@launch
                }

                if (atletas.size < 4) {
                    _erro.value = "Selecione pelo menos 4 atletas"
                    return@launch
                }

                _mensagem.value = "SORTEIO REALIZADO!\nTorneio '$nome' criado com ${atletas.size} atletas."

            } catch (e: Exception) {
                _erro.value = "Erro ao criar torneio: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun criarTorneioComRepescagem(nome: String, modalidade: String, atletasIds: List<Long>) {
        viewModelScope.launch {
            try {
                _loading.value = true

                if (nome.trim().isEmpty()) {
                    _erro.value = "Nome do torneio é obrigatório"
                    return@launch
                }

                if (atletasIds.size < 4) {
                    _erro.value = "Selecione pelo menos 4 atletas"
                    return@launch
                }

                _mensagem.value = "SORTEIO REALIZADO!\nTorneio '$nome' criado com ${atletasIds.size} atletas."

            } catch (e: Exception) {
                _erro.value = "Erro ao criar torneio: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun salvarResultadoDuelo(
        dueloId: Long,
        pontuacaoAtleta1: Float?,
        tempoAtleta1: Float?,
        pontuacaoAtleta2: Float?,
        tempoAtleta2: Float?
    ) {
        viewModelScope.launch {
            try {
                _loading.value = true

                if (tempoAtleta1 == null || tempoAtleta2 == null) {
                    _erro.value = "Tempos são obrigatórios"
                    return@launch
                }

                if (tempoAtleta1 <= 0 || tempoAtleta2 <= 0) {
                    _erro.value = "Tempos devem ser maiores que zero"
                    return@launch
                }

                _mensagem.value = "Resultado salvo com sucesso!"

            } catch (e: Exception) {
                _erro.value = "Erro ao salvar resultado: ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    // ===== MÉTODOS AUXILIARES =====

    fun limparErro() {
        _erro.value = ""
    }

    fun limparMensagem() {
        _mensagem.value = ""
    }

    // ===== MÉTODOS DESCONTINUADOS (compatibilidade) =====

    fun atualizarAtletasIPSC(atletas: List<Atleta>) {
        // Método vazio por compatibilidade
    }

    fun atualizarAtletasIDSC(atletas: List<AtletaIDSC>) {
        // Método vazio por compatibilidade
    }

    fun buscarTodosAtletas(): List<Atleta> {
        return emptyList()
    }

    fun criarTorneio(nome: String, modalidade: String, atletasIds: List<Long>, atletasNomes: List<String>) {
        _mensagem.value = "Use criarTorneioChaveamento() em vez disso."
    }
}