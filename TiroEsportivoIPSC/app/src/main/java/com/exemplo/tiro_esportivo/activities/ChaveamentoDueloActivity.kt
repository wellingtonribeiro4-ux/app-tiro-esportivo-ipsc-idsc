// File: activities/ChaveamentoDueloActivity.kt - ATUALIZADO PARA SISTEMA INDEPENDENTE
package com.exemplo.tiro_esportivo.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.exemplo.tiro_esportivo.R
import com.exemplo.tiro_esportivo.adapters.TorneiosAdapter
import com.exemplo.tiro_esportivo.database.entities.TorneioChaveamento
import com.exemplo.tiro_esportivo.databinding.ActivityChaveamentoDueloBinding
import com.exemplo.tiro_esportivo.viewmodel.ChaveamentoViewModel

class ChaveamentoDueloActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChaveamentoDueloBinding
    private lateinit var viewModel: ChaveamentoViewModel
    private lateinit var torneiosAdapter: TorneiosAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChaveamentoDueloBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[ChaveamentoViewModel::class.java]

        setupUI()
        setupClickListeners()
        setupRecyclerView()
        observeViewModel()

        // Carregar torneios
        viewModel.carregarTorneios()
    }

    private fun setupUI() {
        binding.textViewTitulo.text = "CHAVEAMENTO DE DUELO"
        binding.textViewSubtitulo.text = "Sistema Independente de Eliminação"

        // Adicionar informação sobre o sistema independente
        binding.textViewDescricao?.text = "Sistema com atletas próprios e modalidades IPSC/IDSC para pontuação"
    }

    private fun setupRecyclerView() {
        torneiosAdapter = TorneiosAdapter { torneio ->
            // Ao clicar em um torneio, abrir detalhes
            val intent = Intent(this, VisualizarBracketActivity::class.java)
            intent.putExtra("torneio_id", torneio.id)
            startActivity(intent)
        }

        binding.recyclerViewTorneios.apply {
            adapter = torneiosAdapter
            layoutManager = LinearLayoutManager(this@ChaveamentoDueloActivity)
        }
    }

    private fun setupClickListeners() {
        // Botão para criar novo torneio
        binding.buttonNovoTorneio.setOnClickListener {
            val intent = Intent(this, CriarTorneioChaveamentoActivity::class.java)
            startActivity(intent)
        }

        // Botão para cadastrar atleta (novo)
        binding.buttonCadastrarAtleta?.setOnClickListener {
            val intent = Intent(this, CadastrarAtletaChaveamentoActivity::class.java)
            startActivity(intent)
        }

        // Botão para listar atletas (novo)
        binding.buttonListarAtletas?.setOnClickListener {
            val intent = Intent(this, ListarAtletasChaveamentoActivity::class.java)
            startActivity(intent)
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
                viewModel.limparErro()
            }
        }

        viewModel.torneios.observe(this) { torneios ->
            torneiosAdapter.atualizarLista(torneios)
            atualizarEstatisticas(torneios)
        }

        viewModel.atletasChaveamento.observe(this) { atletas ->
            // Atualizar contador de atletas
            binding.textViewTotalAtletas?.text = atletas.size.toString()
        }
    }

    private fun atualizarEstatisticas(torneios: List<TorneioChaveamento>) {
        val total = torneios.size
        val emAndamento = torneios.count { it.status == "EM_ANDAMENTO" }
        val finalizados = torneios.count { it.status == "FINALIZADO" }

        binding.textViewTotalTorneios.text = total.toString()
        binding.textViewEmAndamento.text = emAndamento.toString()
        binding.textViewFinalizados.text = finalizados.toString()
    }

    override fun onResume() {
        super.onResume()
        viewModel.carregarTorneios()
        viewModel.carregarAtletasChaveamento() // Carregar atletas também
    }
}