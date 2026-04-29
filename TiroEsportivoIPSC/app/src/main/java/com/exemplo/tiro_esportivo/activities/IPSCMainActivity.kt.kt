package com.exemplo.tiro_esportivo.activities // ← MUDANÇA: Mover para pasta activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.exemplo.tiro_esportivo.activities.CadastrarAtletaActivity
import com.exemplo.tiro_esportivo.activities.CriarCompeticaoActivity
import com.exemplo.tiro_esportivo.activities.ListarAtletasActivity
import com.exemplo.tiro_esportivo.activities.ListarCompeticoesActivity
import com.exemplo.tiro_esportivo.activities.PontuacaoActivity
import com.exemplo.tiro_esportivo.activities.RankingActivity
import com.exemplo.tiro_esportivo.databinding.ActivityIpscMainBinding // ← MUDANÇA: Novo binding
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class IPSCMainActivity : AppCompatActivity() { // ← MUDANÇA: Nome da classe sem .kt

    private lateinit var binding: ActivityIpscMainBinding // ← MUDANÇA: Novo binding
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIpscMainBinding.inflate(layoutInflater) // ← MUDANÇA: Novo binding
        setContentView(binding.root)

        // Inicializar ViewModel
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupClickListeners()
        observeViewModel()

        // ✅ MANTIDO: Carregar dados iniciais
        carregarDadosIniciais()
    }

    private fun setupClickListeners() {
        // ✅ MANTIDO: Todos os botões principais funcionando
        binding.btnCriarCompeticao.setOnClickListener {
            startActivity(Intent(this, CriarCompeticaoActivity::class.java))
        }

        binding.btnListarCompeticoes.setOnClickListener {
            startActivity(Intent(this, ListarCompeticoesActivity::class.java))
        }

        binding.btnCadastrarAtleta.setOnClickListener {
            startActivity(Intent(this, CadastrarAtletaActivity::class.java))
        }

        binding.btnListarAtletas.setOnClickListener {
            startActivity(Intent(this, ListarAtletasActivity::class.java))
        }

        binding.btnPontuacao.setOnClickListener {
            startActivity(Intent(this, PontuacaoActivity::class.java))
        }

        binding.btnRanking.setOnClickListener {
            startActivity(Intent(this, RankingActivity::class.java))
        }

        // ✅ MANTIDO: Botão de encerrar competições
        binding.btnEncerrarCompeticoes.setOnClickListener {
            mostrarDialogEncerrarCompeticoes()
        }
    }

    private fun observeViewModel() {
        // ✅ MANTIDO: Observar loading
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // ✅ MANTIDO: Observar erros
        viewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
                viewModel.limparErro()
            }
        }

        // ✅ MANTIDO: Observar contadores separadamente (funcionando)
        viewModel.totalCompeticoes.observe(this) { total ->
            binding.tvTotalCompeticoes.text = total.toString()
        }

        viewModel.totalAtletas.observe(this) { total ->
            binding.tvTotalAtletas.text = total.toString()
        }
    }

    // ✅ MANTIDO: Carregar dados iniciais (funcionando)
    private fun carregarDadosIniciais() {
        viewModel.carregarCompeticoes()
        viewModel.carregarTodosAtletas()
        viewModel.atualizarEstatisticas()
    }

    // ✅ MANTIDO: Dialog de encerramento (funcionando)
    private fun mostrarDialogEncerrarCompeticoes() {
        AlertDialog.Builder(this)
            .setTitle("⚠️ ENCERRAR COMPETIÇÕES")
            .setMessage("""
                ATENÇÃO! Esta ação irá:
                
                • Excluir TODAS as competições
                • Excluir TODOS os atletas  
                • Excluir TODAS as pontuações
                • Limpar COMPLETAMENTE o banco de dados
                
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

    // ✅ MANTIDO: Confirmação final (funcionando)
    private fun confirmarEncerramento() {
        AlertDialog.Builder(this)
            .setTitle("🔴 CONFIRMAÇÃO FINAL")
            .setMessage("Esta é sua última chance!\n\nTodos os dados serão perdidos permanentemente.\n\nConfirma o encerramento?")
            .setPositiveButton("CONFIRMAR ENCERRAMENTO") { _, _ ->
                encerrarTodasCompeticoes()
            }
            .setNegativeButton("CANCELAR", null)
            .show()
    }

    // ✅ MANTIDO: Encerramento das competições (funcionando)
    private fun encerrarTodasCompeticoes() {
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE

                // Limpar todas as tabelas
                viewModel.encerrarTodasCompeticoes()

                binding.progressBar.visibility = View.GONE

                // Mostrar sucesso
                AlertDialog.Builder(this@IPSCMainActivity)
                    .setTitle("✅ ENCERRAMENTO CONCLUÍDO")
                    .setMessage("Todas as competições foram encerradas com sucesso!\n\nO sistema está pronto para novas competições.")
                    .setPositiveButton("OK", null)
                    .show()

            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@IPSCMainActivity, "Erro ao encerrar: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // ✅ MANTIDO: Recarregar dados no onResume (funcionando)
    override fun onResume() {
        super.onResume()
        carregarDadosIniciais()
    }
}