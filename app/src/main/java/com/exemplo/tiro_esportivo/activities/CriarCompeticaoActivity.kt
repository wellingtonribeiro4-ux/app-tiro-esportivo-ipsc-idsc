// CriarCompeticaoActivity.kt - Corrigido
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.exemplo.tiro_esportivo.databinding.ActivityCriarCompeticaoBinding
import com.exemplo.tiro_esportivo.utils.Modalidades
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel

class CriarCompeticaoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCriarCompeticaoBinding
    private lateinit var viewModel: MainViewModel
    private val modalidadesSelecionadas = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCriarCompeticaoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupUI()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupUI() {
        // Configurar CheckBoxes das modalidades
        val modalidades = Modalidades.obterTodasModalidades()

        modalidades.forEach { modalidade ->
            val checkBox = CheckBox(this).apply {
                text = modalidade
                textSize = 16f
                setPadding(8, 16, 8, 16)
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        modalidadesSelecionadas.add(modalidade)
                    } else {
                        modalidadesSelecionadas.remove(modalidade)
                    }
                }
            }
            binding.layoutModalidades.addView(checkBox)
        }
    }

    private fun setupClickListeners() {
        binding.btnSalvarCompeticao.setOnClickListener {
            salvarCompeticao()
        }

        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
                viewModel.limparErro()
            }
        }
    }

    private fun salvarCompeticao() {
        val nome = binding.etNomeCompeticao.text.toString().trim()
        val local = binding.etLocalCompeticao.text.toString().trim()

        // Validações
        if (nome.isEmpty()) {
            binding.etNomeCompeticao.error = "Nome é obrigatório"
            return
        }

        if (modalidadesSelecionadas.isEmpty()) {
            Toast.makeText(this, "Selecione pelo menos uma modalidade", Toast.LENGTH_SHORT).show()
            return
        }

        // Salvar competição
        viewModel.criarCompeticao(nome, modalidadesSelecionadas, local)

        Toast.makeText(this, "Competição criada com sucesso!", Toast.LENGTH_SHORT).show()
        finish()
    }
}

// CriarCompeticaoIDSCActivity.kt - Corrigido
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.CheckBox
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.exemplo.tiro_esportivo.databinding.ActivityCriarCompeticaoIdscBinding
import com.exemplo.tiro_esportivo.viewmodel.IDSCViewModel

class CriarCompeticaoIDSCActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCriarCompeticaoIdscBinding
    private lateinit var viewModel: IDSCViewModel
    private val pistasSelecionadas = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCriarCompeticaoIdscBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[IDSCViewModel::class.java]

        setupUI()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupUI() {
        // Configurar Spinner de Tipo
        val tiposCompeticao = arrayOf(
            "NACIONAL",
            "REGIONAL",
            "ESTADUAL",
            "LOCAL",
            "TREINAMENTO"
        )
        val adapterTipo = ArrayAdapter(this, android.R.layout.simple_spinner_item, tiposCompeticao)
        adapterTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerTipo.adapter = adapterTipo

        // Configurar Spinner de Nível
        val niveisCompeticao = arrayOf(
            "NIVEL_1",
            "NIVEL_2",
            "NIVEL_3"
        )
        val adapterNivel = ArrayAdapter(this, android.R.layout.simple_spinner_item, niveisCompeticao)
        adapterNivel.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerNivel.adapter = adapterNivel

        // Configurar CheckBoxes das pistas IDSC
        val pistasIdsc = listOf(
            "Pista 1 - Cenário Conhecido",
            "Pista 2 - Cenário Desconhecido",
            "Pista 3 - Exercício de Precisão",
            "Pista 4 - Cenário Conhecido",
            "Pista 5 - Cenário Desconhecido",
            "Pista 6 - Exercício de Velocidade",
            "Pista 7 - Cenário Final",
            "Pista Extra - Desempate"
        )

        pistasIdsc.forEach { pista ->
            val checkBox = CheckBox(this).apply {
                text = pista
                textSize = 14f
                setPadding(8, 12, 8, 12)
                setTextColor(getColor(android.R.color.black))
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        pistasSelecionadas.add(pista)
                    } else {
                        pistasSelecionadas.remove(pista)
                    }
                    atualizarContadorPistas()
                }
            }
            binding.layoutPistas.addView(checkBox)
        }
    }

    private fun setupClickListeners() {
        binding.btnSalvarCompeticao.setOnClickListener {
            salvarCompeticaoIDSC()
        }

        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSalvarCompeticao.isEnabled = !isLoading
        }

        viewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
                viewModel.limparErro()
            }
        }
    }

    private fun atualizarContadorPistas() {
        // Atualizar título com contador
        val titulo = "🏆 PISTAS DISPONÍVEIS (${pistasSelecionadas.size} selecionadas):"
        // Aqui você pode atualizar um TextView se quiser mostrar o contador
    }

    private fun salvarCompeticaoIDSC() {
        val nome = binding.etNomeCompeticao.text.toString().trim()
        val local = binding.etLocalCompeticao.text.toString().trim()
        val tipo = binding.spinnerTipo.selectedItem.toString()
        val nivel = binding.spinnerNivel.selectedItem.toString()
        val observacoes = binding.etObservacoes.text.toString().trim()

        // Validações
        if (nome.isEmpty()) {
            binding.etNomeCompeticao.error = "Nome é obrigatório"
            binding.etNomeCompeticao.requestFocus()
            return
        }

        if (nome.length < 3) {
            binding.etNomeCompeticao.error = "Nome deve ter pelo menos 3 caracteres"
            binding.etNomeCompeticao.requestFocus()
            return
        }

        if (pistasSelecionadas.isEmpty()) {
            Toast.makeText(this, "⚠️ Selecione pelo menos uma pista IDSC", Toast.LENGTH_SHORT).show()
            return
        }

        if (pistasSelecionadas.size < 3) {
            Toast.makeText(this, "⚠️ IDSC requer pelo menos 3 pistas selecionadas", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            // Salvar competição IDSC
            viewModel.criarCompeticaoIDSC(
                nome = nome,
                local = local,
                tipo = tipo,
                nivel = nivel,
                pistas = pistasSelecionadas,
                observacoes = observacoes
            )

            Toast.makeText(this, "Competição IDSC criada com sucesso!", Toast.LENGTH_SHORT).show()
            finish()

        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao criar competição: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }
}