// PontuacaoIDSCActivity.kt - Corrigido
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.exemplo.tiro_esportivo.databinding.ActivityPontuacaoIdscBinding
import com.exemplo.tiro_esportivo.viewmodel.IDSCViewModel
import java.text.DecimalFormat

class PontuacaoIDSCActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPontuacaoIdscBinding
    private lateinit var viewModel: IDSCViewModel
    private var atletaSelecionadoId: Long = 0
    private var competicaoSelecionadaId: Long = 0
    private var pistaSelecionada: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPontuacaoIdscBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[IDSCViewModel::class.java]

        setupClickListeners()
        setupTextWatchers()
        observeViewModel()

        // Carregar competições
        viewModel.carregarCompeticoesIDSC()

        // Inicializar campos
        inicializarCampos()
    }

    private fun inicializarCampos() {
        binding.etZona0.setText("0")
        binding.etZona2.setText("0")
        binding.etZona5.setText("0")
        binding.etMisses.setText("0")
        binding.etEps.setText("0")
        binding.etRefens.setText("0")
        binding.etAntidesportiva.setText("0")
        binding.etTempoExcedido.setText("0")
        calcularPontuacaoPrevia()
    }

    private fun setupClickListeners() {
        binding.btnSelecionarCompeticao.setOnClickListener {
            mostrarDialogCompeticoes()
        }

        binding.btnSelecionarAtleta.setOnClickListener {
            if (competicaoSelecionadaId != 0L) {
                mostrarDialogAtletas()
            } else {
                Toast.makeText(this, "Selecione uma competição primeiro", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnSelecionarPista.setOnClickListener {
            mostrarDialogPistas()
        }

        binding.btnSalvarPontuacao.setOnClickListener {
            salvarPontuacao()
        }

        binding.btnLimparCampos.setOnClickListener {
            limparCampos()
        }

        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }

    private fun setupTextWatchers() {
        val textWatcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                calcularPontuacaoPrevia()
            }
        }

        binding.etTempoBase.addTextChangedListener(textWatcher)
        binding.etZona0.addTextChangedListener(textWatcher)
        binding.etZona2.addTextChangedListener(textWatcher)
        binding.etZona5.addTextChangedListener(textWatcher)
        binding.etMisses.addTextChangedListener(textWatcher)
        binding.etEps.addTextChangedListener(textWatcher)
        binding.etRefens.addTextChangedListener(textWatcher)
        binding.etAntidesportiva.addTextChangedListener(textWatcher)
        binding.etTempoExcedido.addTextChangedListener(textWatcher)
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSalvarPontuacao.isEnabled = !isLoading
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
            // Atletas carregados
        }
    }

    // Função auxiliar local
    private fun String.toDoubleBrasil(): Double? {
        return try {
            this.replace(",", ".").toDoubleOrNull()
        } catch (e: Exception) {
            Log.e("CONVERSION_ERROR", "Erro ao converter '$this': ${e.message}")
            null
        }
    }

    private fun mostrarDialogCompeticoes() {
        viewModel.competicoesIDSC.value?.let { competicoes ->
            if (competicoes.isEmpty()) {
                Toast.makeText(this, "Nenhuma competição IDSC encontrada", Toast.LENGTH_SHORT).show()
                return
            }

            // Corrigido: Usar propriedades corretas das entidades
            val nomes = competicoes.map { "${it.nome} (${it.data})" }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Selecionar Competição IDSC")
                .setItems(nomes) { _, which ->
                    val competicao = competicoes[which]
                    competicaoSelecionadaId = competicao.id
                    binding.tvCompeticaoSelecionada.text = competicao.nome
                    binding.tvCompeticaoSelecionada.visibility = View.VISIBLE

                    // Carregar atletas da competição
                    viewModel.carregarAtletasPorCompeticao(competicaoSelecionadaId)

                    // Reset seleções
                    atletaSelecionadoId = 0
                    pistaSelecionada = ""
                    binding.tvAtletaSelecionado.visibility = View.GONE
                    binding.tvPistaSelecionada.visibility = View.GONE
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun mostrarDialogAtletas() {
        viewModel.atletasIDSC.value?.let { atletas ->
            if (atletas.isEmpty()) {
                Toast.makeText(this, "Nenhum atleta encontrado para esta competição", Toast.LENGTH_SHORT).show()
                return
            }

            // Corrigido: Usar propriedades corretas das entidades AtletaIDSC
            val nomes = atletas.map { "${it.nome} (${it.divisao})" }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Selecionar Atleta")
                .setItems(nomes) { _, which ->
                    val atleta = atletas[which]
                    atletaSelecionadoId = atleta.id
                    binding.tvAtletaSelecionado.text = "${atleta.nome} - ${atleta.divisao}"
                    binding.tvAtletaSelecionado.visibility = View.VISIBLE
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun mostrarDialogPistas() {
        val pistas = arrayOf(
            "Pista 1 - Cenário Conhecido",
            "Pista 2 - Cenário Desconhecido",
            "Pista 3 - Exercício",
            "Pista 4 - Cenário Conhecido",
            "Pista 5 - Cenário Desconhecido",
            "Pista 6 - Exercício",
            "Pista 7 - Cenário Final",
            "Outra Pista (Personalizada)"
        )

        AlertDialog.Builder(this)
            .setTitle("Selecionar Pista")
            .setItems(pistas) { _, which ->
                pistaSelecionada = pistas[which]
                binding.tvPistaSelecionada.text = pistaSelecionada
                binding.tvPistaSelecionada.visibility = View.VISIBLE
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun calcularPontuacaoPrevia() {
        try {
            val tempoBase = binding.etTempoBase.text.toString().toDoubleBrasil() ?: 0.0
            val zona0 = binding.etZona0.text.toString().toIntOrNull() ?: 0
            val zona2 = binding.etZona2.text.toString().toIntOrNull() ?: 0
            val zona5 = binding.etZona5.text.toString().toIntOrNull() ?: 0
            val misses = binding.etMisses.text.toString().toIntOrNull() ?: 0
            val eps = binding.etEps.text.toString().toIntOrNull() ?: 0
            val refens = binding.etRefens.text.toString().toIntOrNull() ?: 0
            val antidesportiva = binding.etAntidesportiva.text.toString().toIntOrNull() ?: 0
            val tempoExcedido = binding.etTempoExcedido.text.toString().toDoubleBrasil() ?: 0.0

            // Cálculo IDSC inline
            val penalidades = (zona2 * 2.0) + (zona5 * 5.0) + (misses * 10.0) +
                    (eps * 4.0) + (refens * 10.0) + (antidesportiva * 25.0) + tempoExcedido

            val tempoFinal = tempoBase + penalidades

            // Atualizar displays
            val df = DecimalFormat("#0.00")
            binding.tvTempoBaseResult.text = "Tempo Base: ${df.format(tempoBase)}s"
            binding.tvPenalidadesResult.text = "Penalidades: +${df.format(penalidades)}s"
            binding.tvTempoFinal.text = "TEMPO FINAL: ${df.format(tempoFinal)}s"

            // Cores baseadas na performance
            val cor = when {
                tempoFinal <= 10.0 -> android.R.color.holo_green_dark
                tempoFinal <= 20.0 -> android.R.color.holo_orange_dark
                else -> android.R.color.holo_red_dark
            }

            binding.tvTempoFinal.setTextColor(getColor(cor))

        } catch (e: Exception) {
            Log.e("IDSC_CALC", "Erro no cálculo: ${e.message}", e)
            binding.tvTempoBaseResult.text = "Tempo Base: 0,00s"
            binding.tvPenalidadesResult.text = "Penalidades: +0,00s"
            binding.tvTempoFinal.text = "TEMPO FINAL: 0,00s"
        }
    }

    private fun salvarPontuacao() {
        // Validações
        if (atletaSelecionadoId == 0L) {
            Toast.makeText(this, "Selecione um atleta", Toast.LENGTH_SHORT).show()
            return
        }

        if (competicaoSelecionadaId == 0L) {
            Toast.makeText(this, "Selecione uma competição", Toast.LENGTH_SHORT).show()
            return
        }

        if (pistaSelecionada.isEmpty()) {
            Toast.makeText(this, "Selecione uma pista", Toast.LENGTH_SHORT).show()
            return
        }

        val tempoBase = binding.etTempoBase.text.toString().toDoubleBrasil()
        if (tempoBase == null || tempoBase <= 0) {
            binding.etTempoBase.error = "Tempo base deve ser maior que zero"
            binding.etTempoBase.requestFocus()
            return
        }

        try {
            val zona0 = binding.etZona0.text.toString().toIntOrNull() ?: 0
            val zona2 = binding.etZona2.text.toString().toIntOrNull() ?: 0
            val zona5 = binding.etZona5.text.toString().toIntOrNull() ?: 0
            val misses = binding.etMisses.text.toString().toIntOrNull() ?: 0
            val eps = binding.etEps.text.toString().toIntOrNull() ?: 0
            val refens = binding.etRefens.text.toString().toIntOrNull() ?: 0
            val antidesportiva = binding.etAntidesportiva.text.toString().toIntOrNull() ?: 0
            val tempoExcedido = binding.etTempoExcedido.text.toString().toDoubleBrasil() ?: 0.0

            viewModel.salvarPontuacaoIDSC(
                atletaSelecionadoId, competicaoSelecionadaId, pistaSelecionada,
                tempoBase, zona0, zona2, zona5, misses, eps, refens,
                antidesportiva, tempoExcedido
            )

            Toast.makeText(this, "Pontuação IDSC salva com sucesso!", Toast.LENGTH_SHORT).show()
            limparCampos()

        } catch (e: Exception) {
            Log.e("IDSC_CALC", "Erro ao salvar: ${e.message}", e)
            Toast.makeText(this, "Erro ao salvar pontuação: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun limparCampos() {
        binding.etTempoBase.setText("")
        binding.etZona0.setText("0")
        binding.etZona2.setText("0")
        binding.etZona5.setText("0")
        binding.etMisses.setText("0")
        binding.etEps.setText("0")
        binding.etRefens.setText("0")
        binding.etAntidesportiva.setText("0")
        binding.etTempoExcedido.setText("0")

        binding.tvTempoBaseResult.text = "Tempo Base: 0,00s"
        binding.tvPenalidadesResult.text = "Penalidades: +0,00s"
        binding.tvTempoFinal.text = "TEMPO FINAL: 0,00s"

        binding.etTempoBase.requestFocus()
    }
}