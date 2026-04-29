// File: activities/CriarTorneioChaveamentoActivity.kt - CORRIGIDO
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.R
import com.exemplo.tiro_esportivo.adapters.SelecionarAtletasAdapter
import com.exemplo.tiro_esportivo.database.entities.Atleta
import com.exemplo.tiro_esportivo.database.entities.AtletaIDSC
import com.exemplo.tiro_esportivo.repository.IDSCRepository
import com.exemplo.tiro_esportivo.repository.TiroEsportivoRepository
import com.exemplo.tiro_esportivo.viewmodel.ChaveamentoViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CriarTorneioChaveamentoActivity : AppCompatActivity() {

    private lateinit var viewModel: ChaveamentoViewModel
    private lateinit var adapter: SelecionarAtletasAdapter

    // Views
    private lateinit var editTextNome: TextInputEditText
    private lateinit var spinnerModalidade: Spinner
    private lateinit var recyclerViewAtletas: RecyclerView
    private lateinit var buttonCriarTorneio: MaterialButton
    private lateinit var textViewAtletasSelecionados: TextView
    private lateinit var progressBar: ProgressBar

    private val atletasSelecionados = mutableListOf<Long>()
    private var atletasDisponiveis = listOf<Any>() // Pode ser Atleta ou AtletaIDSC

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_criar_torneio_chaveamento)

        // Inicializar ViewModel usando ViewModelProvider
        viewModel = ViewModelProvider(this)[ChaveamentoViewModel::class.java]

        setupViews()
        setupSpinner()
        setupRecyclerView()
        setupObservers()
        setupClickListeners()

        carregarAtletasIPSC() // Carregar IPSC por padrão
    }

    private fun setupViews() {
        editTextNome = findViewById(R.id.editTextNomeTorneio)
        spinnerModalidade = findViewById(R.id.spinnerModalidade)
        recyclerViewAtletas = findViewById(R.id.recyclerViewAtletas)
        buttonCriarTorneio = findViewById(R.id.buttonCriarTorneio)
        textViewAtletasSelecionados = findViewById(R.id.textViewAtletasSelecionados)
        progressBar = findViewById(R.id.progressBar)

        supportActionBar?.title = "Criar Torneio de Chaveamento"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupSpinner() {
        val modalidades = arrayOf("IPSC", "IDSC")
        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, modalidades)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerModalidade.adapter = spinnerAdapter

        spinnerModalidade.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val modalidade = modalidades[position]
                if (modalidade == "IPSC") {
                    carregarAtletasIPSC()
                } else {
                    carregarAtletasIDSC()
                }
                atletasSelecionados.clear()
                atualizarContadorSelecionados()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
    }

    private fun setupRecyclerView() {
        adapter = SelecionarAtletasAdapter { atletaId, selecionado ->
            if (selecionado) {
                atletasSelecionados.add(atletaId)
            } else {
                atletasSelecionados.remove(atletaId)
            }
            atualizarContadorSelecionados()
        }

        recyclerViewAtletas.layoutManager = LinearLayoutManager(this)
        recyclerViewAtletas.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.loading.observe(this) { isLoading ->
            progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            buttonCriarTorneio.isEnabled = !isLoading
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

                // Se torneio foi criado com sucesso, voltar para tela anterior
                if (mensagem.contains("SORTEIO REALIZADO")) {
                    finish()
                }
            }
        }
    }

    private fun setupClickListeners() {
        buttonCriarTorneio.setOnClickListener {
            criarTorneio()
        }
    }

    private fun carregarAtletasIPSC() {
        progressBar.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = TiroEsportivoRepository(
                    com.exemplo.tiro_esportivo.database.AppDatabase.getDatabase(this@CriarTorneioChaveamentoActivity)
                )
                val atletas = repository.buscarTodosAtletas()

                withContext(Dispatchers.Main) {
                    atletasDisponiveis = atletas
                    adapter.atualizarAtletasIPSC(atletas)
                    progressBar.visibility = View.GONE
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@CriarTorneioChaveamentoActivity,
                        "Erro ao carregar atletas IPSC: ${e.message}", Toast.LENGTH_LONG).show()
                    progressBar.visibility = View.GONE
                }
            }
        }
    }

    private fun carregarAtletasIDSC() {
        progressBar.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val repository = IDSCRepository(
                    com.exemplo.tiro_esportivo.database.AppDatabase.getDatabase(this@CriarTorneioChaveamentoActivity)
                )
                val atletas = repository.buscarTodosAtletas()

                withContext(Dispatchers.Main) {
                    atletasDisponiveis = atletas
                    adapter.atualizarAtletasIDSC(atletas)
                    progressBar.visibility = View.GONE
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@CriarTorneioChaveamentoActivity,
                        "Erro ao carregar atletas IDSC: ${e.message}", Toast.LENGTH_LONG).show()
                    progressBar.visibility = View.GONE
                }
            }
        }
    }

    private fun atualizarContadorSelecionados() {
        val total = atletasSelecionados.size
        textViewAtletasSelecionados.text = "Atletas selecionados: $total"

        // Validação mínima
        buttonCriarTorneio.isEnabled = total >= 4 // Mínimo 4 atletas para um torneio

        // Mostrar informação sobre BYE se número ímpar
        if (total > 0 && total % 2 != 0) {
            textViewAtletasSelecionados.text = "${textViewAtletasSelecionados.text} (1 atleta terá BYE)"
        }
    }

    private fun criarTorneio() {
        val nome = editTextNome.text.toString().trim()
        val modalidade = spinnerModalidade.selectedItem.toString()

        if (nome.isEmpty()) {
            Toast.makeText(this, "Digite o nome do torneio", Toast.LENGTH_SHORT).show()
            return
        }

        if (atletasSelecionados.size < 4) {
            Toast.makeText(this, "Selecione pelo menos 4 atletas", Toast.LENGTH_SHORT).show()
            return
        }

        viewModel.criarTorneioComRepescagem(nome, modalidade, atletasSelecionados)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}