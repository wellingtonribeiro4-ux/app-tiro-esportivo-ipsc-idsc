package com.exemplo.tiro_esportivo.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.exemplo.tiro_esportivo.databinding.ActivityIdscMainBinding
import com.exemplo.tiro_esportivo.viewmodel.IDSCViewModel
import kotlinx.coroutines.launch

class IDSCMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIdscMainBinding
    private lateinit var viewModel: IDSCViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIdscMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[IDSCViewModel::class.java]

        setupClickListeners()
        observeViewModel()

        // Carregar dados iniciais IDSC
        carregarDadosIniciais()
    }

    private fun setupClickListeners() {
        // ✅ ATIVADO: Criar Competição IDSC
        binding.btnCriarCompeticaoIdsc.setOnClickListener {
            try {
                val intent = Intent(this, CriarCompeticaoIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Criar Competição: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ ATIVADO: Listar Competições IDSC
        binding.btnListarCompeticoesIdsc.setOnClickListener {
            try {
                val intent = Intent(this, ListarCompeticoesIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Listar Competições: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ ATIVADO: Cadastrar Atleta IDSC
        binding.btnCadastrarAtletaIdsc.setOnClickListener {
            try {
                val intent = Intent(this, CadastrarAtletaIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Cadastrar Atleta: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ ATIVADO: Listar Atletas IDSC
        binding.btnListarAtletasIdsc.setOnClickListener {
            try {
                val intent = Intent(this, ListarAtletasIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Listar Atletas: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ ATIVADO: Pontuação IDSC
        binding.btnPontuacaoIdsc.setOnClickListener {
            try {
                val intent = Intent(this, PontuacaoIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Pontuação IDSC: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ ATIVADO: Ranking IDSC
        binding.btnRankingIdsc.setOnClickListener {
            try {
                val intent = Intent(this, RankingIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Ranking IDSC: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ FUNCIONANDO: Botão de encerrar competições IDSC
        binding.btnEncerrarCompeticoesIdsc.setOnClickListener {
            mostrarDialogEncerrarCompeticoes()
        }

        // ✅ FUNCIONANDO: Botão voltar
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

        // ✅ FUNCIONANDO: Observar contadores IDSC
        viewModel.totalCompeticoesIDSC.observe(this) { total ->
            binding.tvTotalCompeticoesIdsc.text = total.toString()
        }

        viewModel.totalAtletasIDSC.observe(this) { total ->
            binding.tvTotalAtletasIdsc.text = total.toString()
        }
    }

    private fun carregarDadosIniciais() {
        viewModel.carregarCompeticoesIDSC()
        viewModel.carregarTodosAtletasIDSC()
        viewModel.atualizarEstatisticasIDSC()
    }

    private fun mostrarDialogEncerrarCompeticoes() {
        AlertDialog.Builder(this)
            .setTitle("⚠️ ENCERRAR COMPETIÇÕES IDSC")
            .setMessage("""
                ATENÇÃO! Esta ação irá:
                
                • Excluir TODAS as competições IDSC
                • Excluir TODOS os atletas IDSC  
                • Excluir TODAS as pontuações IDSC
                • Limpar dados IDSC do banco
                
                Esta ação NÃO PODE ser desfeita!
                
                Tem certeza que deseja continuar?
            """.trimIndent())
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setPositiveButton("SIM, ENCERRAR") { _, _ ->
                confirmarEncerramento()
            }
            .setNegativeButton("CANCELAR", null)
            .show()
    }

    private fun confirmarEncerramento() {
        AlertDialog.Builder(this)
            .setTitle("🔴 CONFIRMAÇÃO FINAL IDSC")
            .setMessage("Esta é sua última chance!\n\nTodos os dados IDSC serão perdidos permanentemente.\n\nConfirma o encerramento?")
            .setPositiveButton("CONFIRMAR ENCERRAMENTO") { _, _ ->
                encerrarTodasCompeticoesIDSC()
            }
            .setNegativeButton("CANCELAR", null)
            .show()
    }

    private fun encerrarTodasCompeticoesIDSC() {
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE
                viewModel.encerrarTodasCompeticoesIDSC()
                binding.progressBar.visibility = View.GONE

                AlertDialog.Builder(this@IDSCMainActivity)
                    .setTitle("✅ ENCERRAMENTO IDSC CONCLUÍDO")
                    .setMessage("Todas as competições IDSC foram encerradas com sucesso!\n\nO sistema está pronto para novas competições.")
                    .setPositiveButton("OK", null)
                    .show()

            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@IDSCMainActivity, "Erro ao encerrar: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        carregarDadosIniciais()
    }
}