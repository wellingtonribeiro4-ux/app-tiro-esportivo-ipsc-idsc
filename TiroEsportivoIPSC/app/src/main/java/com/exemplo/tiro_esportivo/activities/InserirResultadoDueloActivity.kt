// File: activities/InserirResultadoDueloActivity.kt
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.exemplo.tiro_esportivo.databinding.ActivityInserirResultadoDueloBinding
import com.exemplo.tiro_esportivo.viewmodel.ChaveamentoViewModel

class InserirResultadoDueloActivity : AppCompatActivity() {

    private lateinit var binding: ActivityInserirResultadoDueloBinding
    private lateinit var viewModel: ChaveamentoViewModel
    private var dueloId: Long = 0
    private var torneioId: Long = 0
    private var modalidade: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInserirResultadoDueloBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dueloId = intent.getLongExtra("duelo_id", 0)
        torneioId = intent.getLongExtra("torneio_id", 0)
        modalidade = intent.getStringExtra("modalidade") ?: "IPSC"

        viewModel = ViewModelProvider(this)[ChaveamentoViewModel::class.java]

        setupViews()
        setupObservers()
        carregarDuelo()
    }

    private fun setupViews() {
        // Mostrar/ocultar campos baseado na modalidade
        if (modalidade == "IPSC") {
            binding.layoutPontuacao.visibility = android.view.View.VISIBLE
            binding.textViewTitulo.text = "Inserir Resultado - IPSC"
        } else {
            binding.layoutPontuacao.visibility = android.view.View.GONE
            binding.textViewTitulo.text = "Inserir Resultado - IDSC (Tempo)"
        }

        binding.buttonSalvar.setOnClickListener {
            salvarResultado()
        }

        binding.buttonCancelar.setOnClickListener {
            finish()
        }
    }

    private fun setupObservers() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
            binding.buttonSalvar.isEnabled = !isLoading
        }

        viewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
                viewModel.limparErro()
            }
        }

        viewModel.mensagem.observe(this) { mensagem ->
            if (mensagem.isNotEmpty()) {
                Toast.makeText(this, mensagem, Toast.LENGTH_SHORT).show()
                viewModel.limparMensagem()
                finish()
            }
        }
    }

    private fun carregarDuelo() {
        viewModel.carregarTorneio(torneioId)

        viewModel.duelos.observe(this) { duelos ->
            val duelo = duelos.find { it.id == dueloId }
            if (duelo != null) {
                binding.textViewAtleta1.text = duelo.atleta1Nome
                binding.textViewAtleta2.text = duelo.atleta2Nome
            }
        }
    }

    private fun salvarResultado() {
        try {
            val tempo1 = binding.editTextTempo1.text.toString().replace(",", ".").toFloatOrNull()
            val tempo2 = binding.editTextTempo2.text.toString().replace(",", ".").toFloatOrNull()

            if (tempo1 == null || tempo2 == null) {
                Toast.makeText(this, "Insira tempos válidos", Toast.LENGTH_SHORT).show()
                return
            }

            val pontuacao1: Float?
            val pontuacao2: Float?

            if (modalidade == "IPSC") {
                pontuacao1 = binding.editTextPontuacao1.text.toString().toFloatOrNull()
                pontuacao2 = binding.editTextPontuacao2.text.toString().toFloatOrNull()

                if (pontuacao1 == null || pontuacao2 == null) {
                    Toast.makeText(this, "Insira pontuações válidas para IPSC", Toast.LENGTH_SHORT).show()
                    return
                }
            } else {
                pontuacao1 = null
                pontuacao2 = null
            }

            viewModel.salvarResultadoDuelo(dueloId, pontuacao1, tempo1, pontuacao2, tempo2)

        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao processar dados: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}