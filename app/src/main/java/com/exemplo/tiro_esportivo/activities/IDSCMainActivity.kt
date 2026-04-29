// IDSCMainActivity.kt - Corrigido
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
        // Ativado: Criar Competição IDSC
        binding.btnCriarCompeticaoIdsc.setOnClickListener {
            try {
                val intent = Intent(this, CriarCompeticaoIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Criar Competição: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // Ativado: Listar Competições IDSC
        binding.btnListarCompeticoesIdsc.setOnClickListener {
            try {
                val intent = Intent(this, ListarCompeticoesIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Listar Competições: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // Ativado: Cadastrar Atleta IDSC
        binding.btnCadastrarAtletaIdsc.setOnClickListener {
            try {
                val intent = Intent(this, CadastrarAtletaIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Cadastrar Atleta: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // Ativado: Listar Atletas IDSC
        binding.btnListarAtletasIdsc.setOnClickListener {
            try {
                val intent = Intent(this, ListarAtletasIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Listar Atletas: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // Ativado: Pontuação IDSC
        binding.btnPontuacaoIdsc.setOnClickListener {
            try {
                val intent = Intent(this, PontuacaoIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Pontuação IDSC: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // Ativado: Ranking IDSC
        binding.btnRankingIdsc.setOnClickListener {
            try {
                val intent = Intent(this, RankingIDSCActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Ranking IDSC: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // Funcionando: Botão de encerrar competições IDSC
        binding.btnEncerrarCompeticoesIdsc.setOnClickListener {
            mostrarDialogEncerrarCompeticoes()
        }

        // Funcionando: Botão voltar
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

        // Funcionando: Observar contadores IDSC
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
            .setTitle("Encerrar Competições IDSC")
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
            .setTitle("Confirmação Final IDSC")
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
                    .setTitle("Encerramento IDSC Concluído")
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

// IPSCMainActivity.kt - Corrigido
package com.exemplo.tiro_esportivo.activities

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
import com.exemplo.tiro_esportivo.databinding.ActivityIpscMainBinding
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel
import kotlinx.coroutines.launch

class IPSCMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityIpscMainBinding
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIpscMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inicializar ViewModel
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupClickListeners()
        observeViewModel()

        // Mantido: Carregar dados iniciais
        carregarDadosIniciais()
    }

    private fun setupClickListeners() {
        // Mantido: Todos os botões principais funcionando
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

        // Mantido: Botão de encerrar competições
        binding.btnEncerrarCompeticoes.setOnClickListener {
            mostrarDialogEncerrarCompeticoes()
        }
    }

    private fun observeViewModel() {
        // Mantido: Observar loading
        viewModel.loading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        // Mantido: Observar erros
        viewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
                viewModel.limparErro()
            }
        }

        // Mantido: Observar contadores separadamente (funcionando)
        viewModel.totalCompeticoes.observe(this) { total ->
            binding.tvTotalCompeticoes.text = total.toString()
        }

        viewModel.totalAtletas.observe(this) { total ->
            binding.tvTotalAtletas.text = total.toString()
        }
    }

    // Mantido: Carregar dados iniciais (funcionando)
    private fun carregarDadosIniciais() {
        viewModel.carregarCompeticoes()
        viewModel.carregarTodosAtletas()
        viewModel.atualizarEstatisticas()
    }

    // Mantido: Dialog de encerramento (funcionando)
    private fun mostrarDialogEncerrarCompeticoes() {
        AlertDialog.Builder(this)
            .setTitle("Encerrar Competições")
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

    // Mantido: Confirmação final (funcionando)
    private fun confirmarEncerramento() {
        AlertDialog.Builder(this)
            .setTitle("Confirmação Final")
            .setMessage("Esta é sua última chance!\n\nTodos os dados serão perdidos permanentemente.\n\nConfirma o encerramento?")
            .setPositiveButton("CONFIRMAR ENCERRAMENTO") { _, _ ->
                encerrarTodasCompeticoes()
            }
            .setNegativeButton("CANCELAR", null)
            .show()
    }

    // Mantido: Encerramento das competições (funcionando)
    private fun encerrarTodasCompeticoes() {
        lifecycleScope.launch {
            try {
                binding.progressBar.visibility = View.VISIBLE

                // Limpar todas as tabelas
                viewModel.encerrarTodasCompeticoes()

                binding.progressBar.visibility = View.GONE

                // Mostrar sucesso
                AlertDialog.Builder(this@IPSCMainActivity)
                    .setTitle("Encerramento Concluído")
                    .setMessage("Todas as competições foram encerradas com sucesso!\n\nO sistema está pronto para novas competições.")
                    .setPositiveButton("OK", null)
                    .show()

            } catch (e: Exception) {
                binding.progressBar.visibility = View.GONE
                Toast.makeText(this@IPSCMainActivity, "Erro ao encerrar: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    // Mantido: Recarregar dados no onResume (funcionando)
    override fun onResume() {
        super.onResume()
        carregarDadosIniciais()
    }
}