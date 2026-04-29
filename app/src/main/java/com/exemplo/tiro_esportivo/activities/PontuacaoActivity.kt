// PontuacaoActivity.kt - Corrigido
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
import com.exemplo.tiro_esportivo.databinding.ActivityPontuacaoBinding
import com.exemplo.tiro_esportivo.utils.IpscCalculator
import com.exemplo.tiro_esportivo.utils.Modalidades
import com.exemplo.tiro_esportivo.utils.Utils
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel

// FUNÇÃO AUXILIAR PARA CONVERTER FORMATO BRASILEIRO
fun String.toDoubleBrasil(): Double? {
    return try {
        this.replace(",", ".").toDoubleOrNull()
    } catch (e: Exception) {
        Log.e("CONVERSION_ERROR", "Erro ao converter '$this': ${e.message}")
        null
    }
}

class PontuacaoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPontuacaoBinding
    private lateinit var viewModel: MainViewModel
    private var atletaSelecionadoId: Long = 0
    private var competicaoSelecionadaId: Long = 0
    private var modalidadeSelecionada: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPontuacaoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupClickListeners()
        setupTextWatchers()
        observeViewModel()

        // Carregar competições
        viewModel.carregarCompeticoes()

        // Inicializar valores
        inicializarCampos()
    }

    private fun inicializarCampos() {
        binding.etTargetA.setText("0")
        binding.etTargetC.setText("0")
        binding.etTargetD.setText("0")
        binding.etMetaisAcertados.setText("0")
        binding.etMisses.setText("0")
        binding.etNoShoots.setText("0")
        binding.etExtraPenalties.setText("0")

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

        binding.btnSelecionarModalidade.setOnClickListener {
            mostrarDialogModalidades()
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

        // Adicionar listener em todos os campos numéricos
        binding.etTargetA.addTextChangedListener(textWatcher)
        binding.etTargetC.addTextChangedListener(textWatcher)
        binding.etTargetD.addTextChangedListener(textWatcher)
        binding.etMetaisAcertados.addTextChangedListener(textWatcher)
        binding.etMisses.addTextChangedListener(textWatcher)
        binding.etNoShoots.addTextChangedListener(textWatcher)
        binding.etExtraPenalties.addTextChangedListener(textWatcher)
        binding.etTempo.addTextChangedListener(textWatcher)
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

        viewModel.competicoes.observe(this) { competicoes ->
            // Competições carregadas
        }

        viewModel.atletas.observe(this) { atletas ->
            // Atletas carregados
        }
    }

    private fun mostrarDialogCompeticoes() {
        viewModel.competicoes.value?.let { competicoes ->
            if (competicoes.isEmpty()) {
                Toast.makeText(this, "Nenhuma competição encontrada", Toast.LENGTH_SHORT).show()
                return
            }

            val nomes = competicoes.map { "${it.nome} (${it.data})" }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Selecionar Competição")
                .setItems(nomes) { _, which ->
                    val competicao = competicoes[which]
                    competicaoSelecionadaId = competicao.id
                    binding.tvCompeticaoSelecionada.text = competicao.nome
                    binding.tvCompeticaoSelecionada.visibility = View.VISIBLE

                    // Carregar atletas da competição
                    viewModel.carregarAtletasPorCompeticao(competicaoSelecionadaId)

                    // Reset seleções
                    atletaSelecionadoId = 0
                    modalidadeSelecionada = ""
                    binding.tvAtletaSelecionado.visibility = View.GONE
                    binding.tvModalidadeSelecionada.visibility = View.GONE
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun mostrarDialogAtletas() {
        viewModel.atletas.value?.let { atletas ->
            if (atletas.isEmpty()) {
                Toast.makeText(this, "Nenhum atleta encontrado para esta competição", Toast.LENGTH_SHORT).show()
                return
            }

            // Corrigido: Remover referência ao CPF
            val nomes = atletas.map { "${it.nome}" }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Selecionar Atleta")
                .setItems(nomes) { _, which ->
                    val atleta = atletas[which]
                    atletaSelecionadoId = atleta.id
                    binding.tvAtletaSelecionado.text = atleta.nome
                    binding.tvAtletaSelecionado.visibility = View.VISIBLE
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun mostrarDialogModalidades() {
        val modalidades = Modalidades.obterTodasModalidades().toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Selecionar Modalidade")
            .setItems(modalidades) { _, which ->
                modalidadeSelecionada = modalidades[which]
                binding.tvModalidadeSelecionada.text = modalidadeSelecionada
                binding.tvModalidadeSelecionada.visibility = View.VISIBLE
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun calcularPontuacaoPrevia() {
        try {
            val targetA = binding.etTargetA.text.toString().toIntOrNull() ?: 0
            val targetC = binding.etTargetC.text.toString().toIntOrNull() ?: 0
            val targetD = binding.etTargetD.text.toString().toIntOrNull() ?: 0
            val metaisAcertados = binding.etMetaisAcertados.text.toString().toIntOrNull() ?: 0
            val misses = binding.etMisses.text.toString().toIntOrNull() ?: 0
            val noShoots = binding.etNoShoots.text.toString().toIntOrNull() ?: 0
            val extraPenalties = binding.etExtraPenalties.text.toString().toIntOrNull() ?: 0

            // Correção: Usar função que aceita vírgula como separador decimal
            val tempoString = binding.etTempo.text.toString()
            val tempo = tempoString.toDoubleBrasil() ?: 0.0

            // LOGS PARA DEBUG
            Log.d("IPSC_CALC", "=== CÁLCULO PONTUAÇÃO ===")
            Log.d("IPSC_CALC", "TargetA: $targetA, TargetC: $targetC, TargetD: $targetD")
            Log.d("IPSC_CALC", "Metais: $metaisAcertados, Misses: $misses, NoShoots: $noShoots, Extra: $extraPenalties")
            Log.d("IPSC_CALC", "Tempo string: '$tempoString' -> Tempo double: $tempo")

            // Validar limites
            val metaisValidados = minOf(metaisAcertados, 10)
            if (metaisAcertados > 10) {
                binding.etMetaisAcertados.error = "Máximo 10 metais"
            } else {
                binding.etMetaisAcertados.error = null
            }

            val pontosTotais = IpscCalculator.calcularPontuacao(
                targetA, targetC, targetD, metaisValidados,
                misses, noShoots, extraPenalties
            )

            val fator = IpscCalculator.calcularFator(pontosTotais, tempo)

            Log.d("IPSC_CALC", "Pontos totais: $pontosTotais, Fator: $fator")

            // Atualizar displays
            binding.tvPontosTotais.text = "Pontos: $pontosTotais"
            binding.tvFator.text = "Fator: ${Utils.formatarFator(fator)}"

            // Mudar cor baseado na pontuação
            val cor = when {
                pontosTotais <= 0 -> android.R.color.holo_red_dark
                pontosTotais < 30 -> android.R.color.holo_orange_dark
                else -> android.R.color.holo_green_dark
            }

            binding.tvPontosTotais.setTextColor(getColor(cor))
            binding.tvFator.setTextColor(getColor(cor))

        } catch (e: Exception) {
            Log.e("IPSC_CALC", "Erro no cálculo: ${e.message}", e)
            binding.tvPontosTotais.text = "Pontos: 0"
            binding.tvFator.text = "Fator: 0.0000"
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

        if (modalidadeSelecionada.isEmpty()) {
            Toast.makeText(this, "Selecione uma modalidade", Toast.LENGTH_SHORT).show()
            return
        }

        // Correção: Usar função que aceita vírgula como separador decimal
        val tempo = binding.etTempo.text.toString().toDoubleBrasil()
        if (tempo == null || tempo <= 0) {
            binding.etTempo.error = "Tempo deve ser maior que zero"
            binding.etTempo.requestFocus()
            return
        }

        try {
            val targetA = binding.etTargetA.text.toString().toIntOrNull() ?: 0
            val targetC = binding.etTargetC.text.toString().toIntOrNull() ?: 0
            val targetD = binding.etTargetD.text.toString().toIntOrNull() ?: 0
            val metaisAcertados = minOf(binding.etMetaisAcertados.text.toString().toIntOrNull() ?: 0, 10)
            val misses = binding.etMisses.text.toString().toIntOrNull() ?: 0
            val noShoots = binding.etNoShoots.text.toString().toIntOrNull() ?: 0
            val extraPenalties = binding.etExtraPenalties.text.toString().toIntOrNull() ?: 0

            Log.d("IPSC_CALC", "=== SALVANDO PONTUAÇÃO ===")
            Log.d("IPSC_CALC", "Tempo final: $tempo")

            viewModel.salvarPontuacao(
                atletaSelecionadoId, competicaoSelecionadaId, modalidadeSelecionada,
                targetA, targetC, targetD, metaisAcertados,
                misses, noShoots, extraPenalties, tempo
            )

            Toast.makeText(this, "Pontuação salva com sucesso!", Toast.LENGTH_SHORT).show()

            // Limpar campos após salvar
            limparCampos()

        } catch (e: Exception) {
            Log.e("IPSC_CALC", "Erro ao salvar: ${e.message}", e)
            Toast.makeText(this, "Erro ao salvar pontuação: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun limparCampos() {
        // Manter seleções, limpar apenas campos numéricos
        binding.etTargetA.setText("0")
        binding.etTargetC.setText("0")
        binding.etTargetD.setText("0")
        binding.etMetaisAcertados.setText("0")
        binding.etMisses.setText("0")
        binding.etNoShoots.setText("0")
        binding.etExtraPenalties.setText("0")
        binding.etTempo.setText("")

        binding.tvPontosTotais.text = "Pontos: 0"
        binding.tvFator.text = "Fator: 0.0000"

        // Focar no primeiro campo
        binding.etTargetA.requestFocus()
    }
}