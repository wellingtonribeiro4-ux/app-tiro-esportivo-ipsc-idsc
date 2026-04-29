package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.exemplo.tiro_esportivo.adapters.AtletasCompeticaoAdapter
import com.exemplo.tiro_esportivo.databinding.ActivityListarAtletasBinding
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel

class ListarAtletasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityListarAtletasBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var atletasAdapter: AtletasCompeticaoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityListarAtletasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        viewModel.carregarCompeticoes()
        viewModel.carregarTodosAtletas()
    }

    private fun setupRecyclerView() {
        atletasAdapter = AtletasCompeticaoAdapter(viewModel)
        binding.recyclerViewAtletas.apply {
            adapter = atletasAdapter
            layoutManager = LinearLayoutManager(this@ListarAtletasActivity)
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
            atletasAdapter.atualizarCompeticoes(competicoes)
        }

        viewModel.atletas.observe(this) { atletas ->
            atletasAdapter.atualizarAtletas(atletas)

            if (atletas.isEmpty()) {
                binding.tvMensagemVazia.visibility = View.VISIBLE
                binding.recyclerViewAtletas.visibility = View.GONE
            } else {
                binding.tvMensagemVazia.visibility = View.GONE
                binding.recyclerViewAtletas.visibility = View.VISIBLE
                binding.tvTotalAtletas.text = "Total: ${atletas.size} atletas"
            }
        }
    }
}
