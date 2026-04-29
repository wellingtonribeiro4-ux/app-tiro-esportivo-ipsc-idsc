package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.exemplo.tiro_esportivo.databinding.ActivityCadastrarAtletaIdscBinding
import com.exemplo.tiro_esportivo.utils.IDSCCalculator
import com.exemplo.tiro_esportivo.viewmodel.IDSCViewModel

class CadastrarAtletaIDSCActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastrarAtletaIdscBinding
    private lateinit var viewModel: IDSCViewModel
    private var competicaoSelecionadaId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastrarAtletaIdscBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[IDSCViewModel::class.java]

        setupUI()
        setupClickListeners()
        setupTextWatchers()
        observeViewModel()

        // Carregar competições IDSC
        viewModel.carregarCompeticoesIDSC()
    }

    private fun setupUI() {
        // Configurar Spinner de Divisões IDSC
        val divisoes = listOf(
            "Hard Pistol",
            "Soft Pistol",
            "Mini Pistol",
            "Hard Revolver",
            "Soft Revolver",
            "Mini Revolver"
        )

        val adapterDivisao = ArrayAdapter(this, android.R.layout.simple_spinner_item, divisoes)
        adapterDivisao.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerDivisao.adapter = adapterDivisao

        // Configurar calibres iniciais
        atualizarCalibresPorDivisao("Hard Pistol")
    }

    private fun setupClickListeners() {
        binding.btnSelecionarCompeticao.setOnClickListener {
            mostrarDialogCompeticoes()
        }

        binding.btnSalvarAtleta.setOnClickListener {
            salvarAtletaIDSC()
        }

        binding.btnVoltar.setOnClickListener {
            finish()
        }

        // Listener para mudança de divisão
        binding.spinnerDivisao.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                val divisoes = listOf("Hard Pistol", "Soft Pistol", "Mini Pistol", "Hard Revolver", "Soft Revolver", "Mini Revolver")
                val divisaoSelecionada = divisoes[position]
                atualizarCalibresPorDivisao(divisaoSelecionada)
                atualizarInformacoesDivisao(divisaoSelecionada)
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun setupTextWatchers() {
        // Formatação automática de telefone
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

        // Validação de fator declarado em tempo real
        binding.etFatorDeclarado.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                validarFatorDeclarado()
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

        viewModel.competicoesIDSC.observe(this) { competicoes ->
            // Competições carregadas
        }
    }

    private fun atualizarCalibresPorDivisao(divisao: String) {
        val calibres = when (divisao.uppercase()) {
            "HARD PISTOL" -> listOf("9mm", "9x19", ".40 S&W", ".45 ACP", ".38 Super")
            "SOFT PISTOL" -> listOf(".380 ACP", "7.65mm", ".32 ACP")
            "MINI PISTOL" -> listOf(".22 LR", ".25 ACP", ".32 ACP", "Outros")
            "HARD REVOLVER" -> listOf(".38 Special", ".357 Magnum", ".44 Special", ".44 Magnum")
            "SOFT REVOLVER" -> listOf(".32 S&W", ".22 LR")
            "MINI REVOLVER" -> listOf(".22 LR", ".22 Short", "Outros")
            else -> listOf("Consultar regulamento")
        }

        val adapterCalibre = ArrayAdapter(this, android.R.layout.simple_spinner_item, calibres)
        adapterCalibre.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCalibre.adapter = adapterCalibre
    }

    private fun atualizarInformacoesDivisao(divisao: String) {
        val fatorMinimo = IDSCCalculator.obterFatorMinimo(divisao)
        val comprimentoCano = IDSCCalculator.obterComprimentoMaximoCano(divisao)
        val validacaoCaixa = IDSCCalculator.validarCaixa(divisao)

        binding.tvInfoFatorMinimo.text = "Fator Mínimo: $fatorMinimo"
        binding.tvInfoComprimentoCano.text = "Cano Max: $comprimentoCano"
        binding.tvInfoCaixa.text = validacaoCaixa

        // Atualizar hint do fator declarado
        binding.etFatorDeclarado.hint = "Fator Declarado (mín. $fatorMinimo)"
    }

    private fun validarFatorDeclarado() {
        val divisaoSelecionada = binding.spinnerDivisao.selectedItem.toString()
        val fatorMinimo = IDSCCalculator.obterFatorMinimo(divisaoSelecionada)
        val fatorDeclarado = binding.etFatorDeclarado.text.toString().toIntOrNull() ?: 0

        if (fatorDeclarado > 0 && fatorDeclarado < fatorMinimo) {
            binding.etFatorDeclarado.error = "Mínimo para $divisaoSelecionada: $fatorMinimo"
        } else {
            binding.etFatorDeclarado.error = null
        }
    }

    private fun mostrarDialogCompeticoes() {
        viewModel.competicoesIDSC.value?.let { competicoes ->
            if (competicoes.isEmpty()) {
                Toast.makeText(this, "Nenhuma competição IDSC encontrada. Crie uma primeiro!", Toast.LENGTH_LONG).show()
                return
            }

            val nomes = competicoes.map { "${it.nome} (${it.data}) - ${it.tipo}" }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("📋 Selecionar Competição IDSC")
                .setItems(nomes) { _, which ->
                    val competicaoSelecionada = competicoes[which]
                    competicaoSelecionadaId = competicaoSelecionada.id
                    binding.tvCompeticaoSelecionada.text = "${competicaoSelecionada.nome} (${competicaoSelecionada.tipo})"
                    binding.tvCompeticaoSelecionada.visibility = View.VISIBLE
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun salvarAtletaIDSC() {
        val nome = binding.etNome.text.toString().trim()
        val telefone = binding.etTelefone.text.toString().trim()
        val divisao = binding.spinnerDivisao.selectedItem.toString()
        val calibre = binding.spinnerCalibre.selectedItem.toString()
        val numeroArma = binding.etNumeroArma.text.toString().trim()
        val modelo = binding.etModelo.text.toString().trim()
        val fabricante = binding.etFabricante.text.toString().trim()
        val fatorDeclarado = binding.etFatorDeclarado.text.toString().toIntOrNull() ?: 0

        // Validações
        if (nome.isEmpty()) {
            binding.etNome.error = "Nome é obrigatório"
            binding.etNome.requestFocus()
            return
        }

        if (nome.length < 3) {
            binding.etNome.error = "Nome deve ter pelo menos 3 caracteres"
            binding.etNome.requestFocus()
            return
        }

        if (competicaoSelecionadaId == 0L) {
            Toast.makeText(this, "⚠️ Selecione uma competição IDSC", Toast.LENGTH_SHORT).show()
            return
        }

        val fatorMinimo = IDSCCalculator.obterFatorMinimo(divisao)
        if (fatorDeclarado < fatorMinimo) {
            binding.etFatorDeclarado.error = "Fator mínimo para $divisao: $fatorMinimo"
            binding.etFatorDeclarado.requestFocus()
            return
        }

        if (!IDSCCalculator.validarDivisao(calibre, divisao)) {
            Toast.makeText(this, "⚠️ Calibre '$calibre' não é compatível com '$divisao'", Toast.LENGTH_LONG).show()
            return
        }

        if (numeroArma.isEmpty()) {
            binding.etNumeroArma.error = "Número da arma é obrigatório no IDSC"
            binding.etNumeroArma.requestFocus()
            return
        }

        try {
            viewModel.cadastrarAtletaIDSC(
                nome = nome,
                telefone = telefone,
                divisao = divisao,
                calibre = calibre,
                numeroArma = numeroArma,
                modelo = modelo,
                fabricante = fabricante,
                fatorDeclarado = fatorDeclarado,
                competicaoId = competicaoSelecionadaId
            )

            Toast.makeText(this, "🎉 Atleta IDSC cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
            finish()

        } catch (e: Exception) {
            Toast.makeText(this, "❌ Erro ao cadastrar: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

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