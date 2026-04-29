package com.exemplo.tiro_esportivo.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.exemplo.tiro_esportivo.adapters.DuelosAdapter
import com.exemplo.tiro_esportivo.database.entities.Duelo
import com.exemplo.tiro_esportivo.databinding.ActivityVisualizarBracketBinding
import com.exemplo.tiro_esportivo.viewmodel.ChaveamentoViewModel

class VisualizarBracketActivity : AppCompatActivity() {

    private lateinit var binding: ActivityVisualizarBracketBinding
    private val viewModel: ChaveamentoViewModel by viewModels()
    private lateinit var duelosAdapter: DuelosAdapter

    private var torneioId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVisualizarBracketBinding.inflate(layoutInflater)
        setContentView(binding.root)

        torneioId = intent.getLongExtra("torneio_id", 0)

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        // Carregar torneio
        viewModel.carregarTorneio(torneioId)
    }

    private fun setupRecyclerView() {
        duelosAdapter = DuelosAdapter(
            onDueloClick = { duelo ->
                if (duelo.status == "PENDENTE") {
                    // Abrir tela para inserir resultado
                    val intent = Intent(this, InserirResultadoDueloActivity::class.java)
                    intent.putExtra("duelo_id", duelo.id)
                    intent.putExtra("torneio_id", torneioId)
                    startActivity(intent)
                } else {
                    // Mostrar resultado
                    mostrarResultadoDuelo(duelo)
                }
            },
            onInserirResultado = { duelo ->
                // Abrir tela para inserir resultado
                val intent = Intent(this, InserirResultadoDueloActivity::class.java)
                intent.putExtra("duelo_id", duelo.id)
                intent.putExtra("torneio_id", torneioId)
                startActivity(intent)
            }
        )

        binding.recyclerViewDuelos.apply {
            adapter = duelosAdapter
            layoutManager = LinearLayoutManager(this@VisualizarBracketActivity)
        }
    }

    private fun setupClickListeners() {
        binding.btnVoltar.setOnClickListener {
            finish()
        }

        binding.btnAtualizarBracket.setOnClickListener {
            viewModel.carregarTorneio(torneioId)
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

        viewModel.torneioAtual.observe(this) { torneio ->
            if (torneio != null) {
                binding.tvNomeTorneio.text = torneio.nome
                binding.tvModalidade.text = "Modalidade: ${torneio.modalidade}"
                binding.tvStatus.text = "Status: ${torneio.status}"

                // Mostrar campeão se houver
                if (torneio.campeaoId != null) {
                    binding.cardCampeao.visibility = View.VISIBLE
                    // Buscar nome do campeão nos participantes
                    viewModel.participantes.value?.find { it.atletaId == torneio.campeaoId }?.let {
                        binding.tvCampeao.text = "🏆 CAMPEÃO: ${it.nomeAtleta}"
                    }
                }
            }
        }

        viewModel.duelos.observe(this) { duelos ->
            // Agrupar duelos por fase
            val duelosPorFase = duelos.groupBy { it.fase }

            // Atualizar adapter com estrutura de fases
            duelosAdapter.atualizarLista(duelos)

            // Mostrar informações adicionais
            if (duelos.isNotEmpty()) {
                val pendentes = duelos.count { it.status == "PENDENTE" }
                val finalizados = duelos.count { it.status == "FINALIZADO" }

                binding.tvInfoDuelos.text = """
                    📊 Duelos: $pendentes pendentes, $finalizados finalizados
                """.trimIndent()
                binding.tvInfoDuelos.visibility = View.VISIBLE
            }
        }

        viewModel.atletaComBye.observe(this) { atletaBye ->
            if (atletaBye != null) {
                binding.cardBye.visibility = View.VISIBLE
                binding.tvAtletaBye.text = "🎯 ${atletaBye.nomeAtleta} recebeu BYE e aguarda o melhor perdedor"
            }
        }

        viewModel.melhorPerdedor.observe(this) { melhorPerdedor ->
            if (melhorPerdedor != null) {
                binding.cardMelhorPerdedor.visibility = View.VISIBLE
                binding.tvMelhorPerdedor.text = "🌟 Melhor Perdedor: ${melhorPerdedor.nomeAtleta}"
            }
        }
    }

    private fun mostrarResultadoDuelo(duelo: Duelo) {
        val vencedor = if (duelo.vencedorId == duelo.atleta1Id) {
            duelo.atleta1Nome
        } else {
            duelo.atleta2Nome
        }

        AlertDialog.Builder(this)
            .setTitle("Resultado do Duelo")
            .setMessage("""
                ${duelo.atleta1Nome} vs ${duelo.atleta2Nome}
                
                Vencedor: $vencedor
                
                Pontuações:
                ${duelo.atleta1Nome}: ${duelo.pontuacaoAtleta1 ?: "-"} pts, ${duelo.tempoAtleta1 ?: "-"}s
                ${duelo.atleta2Nome}: ${duelo.pontuacaoAtleta2 ?: "-"} pts, ${duelo.tempoAtleta2 ?: "-"}s
            """.trimIndent())
            .setPositiveButton("OK", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        viewModel.carregarTorneio(torneioId)
    }
}