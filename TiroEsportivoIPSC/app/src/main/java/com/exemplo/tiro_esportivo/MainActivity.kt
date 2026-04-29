package com.exemplo.tiro_esportivo

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.exemplo.tiro_esportivo.activities.IPSCMainActivity
import com.exemplo.tiro_esportivo.activities.IDSCMainActivity
import com.exemplo.tiro_esportivo.activities.ChaveamentoDueloActivity // ✅ ATIVADO
import com.exemplo.tiro_esportivo.databinding.ActivityMainUnificadaBinding
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel
import com.exemplo.tiro_esportivo.viewmodel.IDSCViewModel
import com.exemplo.tiro_esportivo.viewmodel.ChaveamentoViewModel // ✅ NOVO

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainUnificadaBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var idscViewModel: IDSCViewModel
    private lateinit var chaveamentoViewModel: ChaveamentoViewModel // ✅ NOVO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainUnificadaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ INICIALIZAR: Todos os ViewModels
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        idscViewModel = ViewModelProvider(this)[IDSCViewModel::class.java]
        chaveamentoViewModel = ViewModelProvider(this)[ChaveamentoViewModel::class.java] // ✅ NOVO

        setupClickListeners()
        observeViewModel()

        // Carregar estatísticas gerais
        carregarEstatisticasGerais()
    }

    private fun setupClickListeners() {
        // ✅ FUNCIONANDO: Botão IPSC
        binding.btnIpsc.setOnClickListener {
            try {
                val intent = Intent(this, IPSCMainActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir IPSC: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ FUNCIONANDO: Botão IDSC
        binding.btnIdsc.setOnClickListener {
            try {
                val intent = Intent(this, IDSCMainActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir IDSC: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }

        // ✅ NOVO FUNCIONANDO: Botão Chaveamento
        binding.btnChaveamento.setOnClickListener {
            try {
                val intent = Intent(this, ChaveamentoDueloActivity::class.java)
                startActivity(intent)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir Chaveamento: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        // ✅ IPSC: Observar estatísticas
        viewModel.totalCompeticoes.observe(this) { total ->
            binding.tvTotalCompeticoesIpsc.text = total.toString()
        }

        viewModel.totalAtletas.observe(this) { total ->
            binding.tvTotalAtletas.text = total.toString()
        }

        // ✅ IDSC: Observar estatísticas
        idscViewModel.totalCompeticoesIDSC.observe(this) { total ->
            binding.tvTotalCompeticoesIdsc.text = total.toString()
        }

        // ✅ CHAVEAMENTO: Observar estatísticas
        chaveamentoViewModel.torneios.observe(this) { torneios ->
            val totalDuelos = torneios.sumOf { torneio ->
                // Calcular número aproximado de duelos por torneio
                when {
                    torneio.numeroParticipantes <= 4 -> 3 // Semifinal + Final + 3º lugar
                    torneio.numeroParticipantes <= 8 -> 7 // Quartas + Semi + Final + 3º lugar
                    torneio.numeroParticipantes <= 16 -> 15 // Oitavas + Quartas + Semi + Final + 3º lugar
                    else -> torneio.numeroParticipantes - 1 // N-1 duelos para eliminar N-1 atletas
                }
            }
            binding.tvTotalDuelos.text = totalDuelos.toString()
        }

        // ✅ CHAVEAMENTO: Observar erros
        chaveamentoViewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_SHORT).show()
                chaveamentoViewModel.limparErro()
            }
        }
    }

    private fun carregarEstatisticasGerais() {
        // ✅ IPSC: Carregar estatísticas
        viewModel.carregarCompeticoes()
        viewModel.carregarTodosAtletas()
        viewModel.atualizarEstatisticas()

        // ✅ IDSC: Carregar estatísticas
        idscViewModel.carregarCompeticoesIDSC()
        idscViewModel.carregarTodosAtletasIDSC()
        idscViewModel.atualizarEstatisticasIDSC()

        // ✅ CHAVEAMENTO: Carregar estatísticas
        chaveamentoViewModel.carregarTorneios()
    }

    override fun onResume() {
        super.onResume()
        // ✅ ATUALIZAR: Todas as estatísticas quando voltar
        carregarEstatisticasGerais()
    }
}