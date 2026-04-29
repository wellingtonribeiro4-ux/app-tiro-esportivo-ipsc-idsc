package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.exemplo.tiro_esportivo.databinding.ActivityCadastrarAtletaBinding
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel

class CadastrarAtletaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastrarAtletaBinding
    private lateinit var viewModel: MainViewModel
    private var competicaoSelecionadaId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastrarAtletaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupClickListeners()
        setupTextWatchers()
        observeViewModel()

        // Carregar competições
        viewModel.carregarCompeticoes()
    }

    private fun setupClickListeners() {
        binding.btnSelecionarCompeticao.setOnClickListener {
            mostrarDialogCompeticoes()
        }

        binding.btnSalvarAtleta.setOnClickListener {
            salvarAtleta()
        }

        binding.btnVoltar.setOnClickListener {
            finish()
        }
    }

    private fun setupTextWatchers() {
        // ❌ REMOVIDO: Formatação de CPF

        // ✅ MANTIDO: Formatação automática de telefone (OPCIONAL)
        binding.etTelefone.addTextChangedListener(object : TextWatcher {
            private var isUpdating = false

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (isUpdating) return

                s?.let { editable ->
                    val telefone = editable.toString().replace(Regex("[^0-9]"), "")
                    if (telefone.length <= 11) {
                        isUpdating = true
                        val formatted = formatTelefoneWhileTyping(telefone)
                        editable.clear()
                        editable.append(formatted)
                        isUpdating = false
                    }
                }
            }
        })
    }

    private fun observeViewModel() {
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            binding.btnSalvarAtleta.isEnabled = !isLoading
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
    }

    private fun mostrarDialogCompeticoes() {
        viewModel.competicoes.value?.let { competicoes ->
            if (competicoes.isEmpty()) {
                Toast.makeText(this, "Nenhuma competição encontrada. Crie uma primeiro!", Toast.LENGTH_LONG).show()
                return
            }

            val nomes = competicoes.map { "${it.nome} (${it.data})" }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Selecionar Competição")
                .setItems(nomes) { _, which ->
                    val competicaoSelecionada = competicoes[which]
                    competicaoSelecionadaId = competicaoSelecionada.id
                    binding.tvCompeticaoSelecionada.text = competicaoSelecionada.nome
                    binding.tvCompeticaoSelecionada.visibility = View.VISIBLE
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun salvarAtleta() {
        val nome = binding.etNome.text.toString().trim()
        val telefone = binding.etTelefone.text.toString().trim()
        val sigma = binding.etSigma.text.toString().trim()
        val cr = binding.etCr.text.toString().trim()
        val numeroSerie = binding.etNumeroSerie.text.toString().trim()
        val modelo = binding.etModelo.text.toString().trim()

        // ✅ VALIDAÇÕES MANTIDAS:

        // 1. Nome obrigatório
        if (nome.isEmpty()) {
            binding.etNome.error = "Nome é obrigatório"
            binding.etNome.requestFocus()
            return
        }

        // 2. Competição obrigatória
        if (competicaoSelecionadaId == 0L) {
            Toast.makeText(this, "Selecione uma competição", Toast.LENGTH_SHORT).show()
            return
        }

        // ❌ REMOVIDO: Validação de CPF
        // ✅ NOTA: Campos da arma são todos opcionais (sem validação)

        // Salvar atleta (SEM CPF)
        viewModel.cadastrarAtleta(
            nome, telefone, sigma, cr, numeroSerie, modelo, competicaoSelecionadaId
        )

        Toast.makeText(this, "Atleta cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
        finish()
    }

    // ✅ MANTIDO: Formatação de telefone (opcional)
    private fun formatTelefoneWhileTyping(telefone: String): String {
        return when (telefone.length) {
            in 0..2 -> telefone
            in 3..6 -> "(${telefone.substring(0, 2)}) ${telefone.substring(2)}"
            in 7..10 -> "(${telefone.substring(0, 2)}) ${telefone.substring(2, 6)}-${telefone.substring(6)}"
            11 -> "(${telefone.substring(0, 2)}) ${telefone.substring(2, 7)}-${telefone.substring(7)}"
            else -> telefone
        }
    }
}