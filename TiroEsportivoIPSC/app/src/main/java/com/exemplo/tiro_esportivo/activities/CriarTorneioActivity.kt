// File: activities/CriarTorneioActivity.kt - CORRIGIDO
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.exemplo.tiro_esportivo.adapters.SelecionarAtletaAdapter
import com.exemplo.tiro_esportivo.database.entities.Atleta
import com.exemplo.tiro_esportivo.databinding.ActivityCriarTorneioChaveamentoBinding
import com.exemplo.tiro_esportivo.repository.TiroEsportivoRepository
import com.exemplo.tiro_esportivo.viewmodel.ChaveamentoViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CriarTorneioActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCriarTorneioChaveamentoBinding
    private lateinit var viewModel: ChaveamentoViewModel
    private lateinit var atletasAdapter: SelecionarAtletaAdapter
    private val atletasSelecionados = mutableListOf<Atleta>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCriarTorneioChaveamentoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ChaveamentoViewModel::class.java]

        setupViews()
        setupObservers()
        carregarAtletas()
    }

    private fun setupViews() {
        // Setup spinner modalidade
        val modalidades = arrayOf("IPSC", "IDSC")
        val modalidadeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, modalidades)
        modalidadeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerModalidade.adapter = modalidadeAdapter

        // Setup RecyclerView
        atletasAdapter = SelecionarAtletaAdapter { atleta, selecionado ->
            if (selecionado) {
                atletasSelecionados.add(atleta)
            } else {
                atletasSelecionados.remove(atleta)
            }
            atualizarContadorAtletas()
            verificarBotaoHabilitado()
        }

        binding.recyclerViewAtletas.apply {
            adapter = atletasAdapter
            layoutManager = LinearLayoutManager(this@CriarTorneioActivity)
        }

        // Setup botão criar torneio
        binding.buttonCriarTorneio.setOnClickListener {
            criarTorneio()
        }
    }

    private fun setupObservers() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
            binding.buttonCriarTorneio.isEnabled = !isLoading
        }

        viewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
                viewModel.limparErro()
            }
        }

        viewModel.mensagem.observe(this) { mensagem ->
            if (mensagem.isNotEmpty()) {
                Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
                viewModel.limparMensagem()
                finish() // Voltar após sucesso
            }
        }
    }

    private fun carregarAtletas() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val database = com.exemplo.tiro_esportivo.database.AppDatabase.getDatabase(this@CriarTorneioActivity)
                val repository = TiroEsportivoRepository(database)
                val atletas = repository.buscarTodosAtletas()

                withContext(Dispatchers.Main) {
                    atletasAdapter.atualizarLista(atletas)
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@CriarTorneioActivity, "Erro ao carregar atletas: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun atualizarContadorAtletas() {
        binding.textViewAtletasSelecionados.text = "Atletas selecionados: ${atletasSelecionados.size}"
    }

    private fun verificarBotaoHabilitado() {
        val nomeValido = binding.editTextNomeTorneio.text.toString().trim().length >= 3
        val atletasSuficientes = atletasSelecionados.size >= 3
        binding.buttonCriarTorneio.isEnabled = nomeValido && atletasSuficientes
    }

    private fun criarTorneio() {
        val nome = binding.editTextNomeTorneio.text.toString().trim()
        val modalidade = binding.spinnerModalidade.selectedItem.toString()

        if (nome.length < 3) {
            Toast.makeText(this, "Nome deve ter pelo menos 3 caracteres", Toast.LENGTH_SHORT).show()
            return
        }

        if (atletasSelecionados.size < 3) {
            Toast.makeText(this, "Selecione pelo menos 3 atletas", Toast.LENGTH_SHORT).show()
            return
        }

        val atletasIds = atletasSelecionados.map { it.id }
        val atletasNomes = atletasSelecionados.map { it.nome }

        viewModel.criarTorneio(nome, modalidade, atletasIds, atletasNomes)
    }
}