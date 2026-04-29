// ListarAtletasIDSCActivity.kt - Corrigido
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.exemplo.tiro_esportivo.adapters.AtletasIDSCAdapter
import com.exemplo.tiro_esportivo.databinding.ActivityListarAtletasIdscBinding
import com.exemplo.tiro_esportivo.viewmodel.IDSCViewModel

class ListarAtletasIDSCActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListarAtletasIdscBinding
    private lateinit var viewModel: IDSCViewModel
    private lateinit var atletasAdapter: AtletasIDSCAdapter
    private var competicaoSelecionadaId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListarAtletasIdscBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[IDSCViewModel::class.java]

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        // Carregar competições
        viewModel.carregarCompeticoesIDSC()
        viewModel.carregarTodosAtletasIDSC()
    }

    private fun setupRecyclerView() {
        atletasAdapter = AtletasIDSCAdapter(viewModel)
        binding.recyclerViewAtletasIdsc.apply {
            adapter = atletasAdapter
            layoutManager = LinearLayoutManager(this@ListarAtletasIDSCActivity)
            setHasFixedSize(true)
        }
    }

    private fun setupClickListeners() {
        binding.btnSelecionarCompeticao.setOnClickListener {
            mostrarDialogCompeticoes()
        }

        binding.btnFiltrarDivisao.setOnClickListener {
            if (competicaoSelecionadaId != 0L) {
                mostrarDialogDivisoes()
            } else {
                Toast.makeText(this, "Selecione uma competição primeiro", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnTodosAtletas.setOnClickListener {
            if (competicaoSelecionadaId != 0L) {
                viewModel.carregarAtletasPorCompeticao(competicaoSelecionadaId)
                binding.tvFiltroAtivo.visibility = View.GONE
            }
        }

        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
                viewModel.limparErro()
            }
        }

        viewModel.competicoesIDSC.observe(this) { competicoes ->
            // Competições carregadas
        }

        viewModel.atletasIDSC.observe(this) { atletas ->
            atletasAdapter.atualizarLista(atletas)

            if (atletas.isEmpty()) {
                binding.tvMensagemVazia.visibility = View.VISIBLE
                binding.recyclerViewAtletasIdsc.visibility = View.GONE
                binding.tvTotalAtletas.visibility = View.GONE
            } else {
                binding.tvMensagemVazia.visibility = View.GONE
                binding.recyclerViewAtletasIdsc.visibility = View.VISIBLE
                binding.tvTotalAtletas.visibility = View.VISIBLE
                binding.tvTotalAtletas.text = "Total: ${atletas.size} atletas IDSC"

                // Mostrar estatísticas por divisão
                mostrarEstatisticasDivisoes(atletas)
            }
        }
    }

    private fun mostrarDialogCompeticoes() {
        viewModel.competicoesIDSC.value?.let { competicoes ->
            if (competicoes.isEmpty()) {
                Toast.makeText(this, "Nenhuma competição IDSC encontrada", Toast.LENGTH_SHORT).show()
                return
            }

            val nomes = competicoes.map { "${it.nome} (${it.data}) - ${it.tipo}" }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Selecionar Competição IDSC")
                .setItems(nomes) { _, which ->
                    val competicao = competicoes[which]
                    competicaoSelecionadaId = competicao.id
                    binding.tvCompeticaoSelecionada.text = "${competicao.nome} (${competicao.tipo})"
                    binding.tvCompeticaoSelecionada.visibility = View.VISIBLE

                    // Carregar atletas da competição
                    viewModel.carregarAtletasPorCompeticao(competicaoSelecionadaId)
                    binding.tvFiltroAtivo.visibility = View.GONE
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun mostrarDialogDivisoes() {
        viewModel.buscarDivisoesPorCompeticao(competicaoSelecionadaId) { divisoes ->
            if (divisoes.isEmpty()) {
                Toast.makeText(this, "Nenhuma divisão encontrada para esta competição", Toast.LENGTH_SHORT).show()
                return@buscarDivisoesPorCompeticao
            }

            val divisoesArray = divisoes.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Filtrar por Divisão")
                .setItems(divisoesArray) { _, which ->
                    val divisaoSelecionada = divisoesArray[which]

                    // Filtrar atletas por divisão usando o repository
                    viewModel.atletasIDSC.value?.let { todosAtletas ->
                        val atletasFiltrados = todosAtletas.filter {
                            it.divisao == divisaoSelecionada && it.competicaoId == competicaoSelecionadaId
                        }
                        atletasAdapter.atualizarLista(atletasFiltrados)

                        binding.tvFiltroAtivo.text = "Filtro: $divisaoSelecionada"
                        binding.tvFiltroAtivo.visibility = View.VISIBLE
                        binding.tvTotalAtletas.text = "Total: ${atletasFiltrados.size} atletas em $divisaoSelecionada"
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun mostrarEstatisticasDivisoes(atletas: List<com.exemplo.tiro_esportivo.database.entities.AtletaIDSC>) {
        val divisoes = atletas.groupBy { it.divisao }
        val estatisticas = divisoes.map { (divisao, atletasDivisao) ->
            "$divisao: ${atletasDivisao.size}"
        }.joinToString(" | ")

        binding.tvEstatisticasDivisoes.text = estatisticas
        binding.tvEstatisticasDivisoes.visibility = if (estatisticas.isNotEmpty()) View.VISIBLE else View.GONE
    }
}

// ListarCompeticoesActivity.kt - Corrigido
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.exemplo.tiro_esportivo.adapters.CompeticoesAdapter
import com.exemplo.tiro_esportivo.databinding.ActivityListarCompeticoesBinding
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel

class ListarCompeticoesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListarCompeticoesBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var competicoesAdapter: CompeticoesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListarCompeticoesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        viewModel.carregarCompeticoes()
    }

    private fun setupRecyclerView() {
        competicoesAdapter = CompeticoesAdapter()
        binding.recyclerViewCompeticoes.apply {
            adapter = competicoesAdapter
            layoutManager = LinearLayoutManager(this@ListarCompeticoesActivity)
        }
    }

    private fun setupClickListeners() {
        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.competicoes.observe(this) { competicoes ->
            competicoesAdapter.atualizarLista(competicoes)

            if (competicoes.isEmpty()) {
                binding.tvMensagemVazia.visibility = View.VISIBLE
                binding.recyclerViewCompeticoes.visibility = View.GONE
            } else {
                binding.tvMensagemVazia.visibility = View.GONE
                binding.recyclerViewCompeticoes.visibility = View.VISIBLE
                binding.tvTotalCompeticoes.text = "Total: ${competicoes.size} competições"
            }
        }
    }
}

// ListarCompeticoesIDSCActivity.kt - Corrigido
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.exemplo.tiro_esportivo.adapters.CompeticoesIDSCAdapter
import com.exemplo.tiro_esportivo.databinding.ActivityListarCompeticoesIdscBinding
import com.exemplo.tiro_esportivo.viewmodel.IDSCViewModel

class ListarCompeticoesIDSCActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListarCompeticoesIdscBinding
    private lateinit var viewModel: IDSCViewModel
    private lateinit var competicoesAdapter: CompeticoesIDSCAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListarCompeticoesIdscBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[IDSCViewModel::class.java]

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        // Carregar competições IDSC
        viewModel.carregarCompeticoesIDSC()
    }

    private fun setupRecyclerView() {
        competicoesAdapter = CompeticoesIDSCAdapter()
        binding.recyclerViewCompeticoesIdsc.apply {
            adapter = competicoesAdapter
            layoutManager = LinearLayoutManager(this@ListarCompeticoesIDSCActivity)
        }
    }

    private fun setupClickListeners() {
        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
                viewModel.limparErro()
            }
        }

        viewModel.competicoesIDSC.observe(this) { competicoes ->
            competicoesAdapter.atualizarLista(competicoes)

            if (competicoes.isEmpty()) {
                binding.tvMensagemVazia.visibility = View.VISIBLE
                binding.recyclerViewCompeticoesIdsc.visibility = View.GONE
            } else {
                binding.tvMensagemVazia.visibility = View.GONE
                binding.recyclerViewCompeticoesIdsc.visibility = View.VISIBLE
                binding.tvTotalCompeticoes.text = "Total: ${competicoes.size} competições IDSC"
            }
        }
    }
}