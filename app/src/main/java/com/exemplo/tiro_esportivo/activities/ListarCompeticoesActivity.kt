// ListarCompeticoesActivity.kt - Corrigido
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.view.View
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