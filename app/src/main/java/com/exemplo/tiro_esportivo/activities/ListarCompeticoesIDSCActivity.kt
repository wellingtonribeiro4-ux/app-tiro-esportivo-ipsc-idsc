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