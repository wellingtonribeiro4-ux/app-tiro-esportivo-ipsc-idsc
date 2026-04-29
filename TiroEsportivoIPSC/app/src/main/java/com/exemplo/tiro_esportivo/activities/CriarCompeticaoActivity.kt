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
