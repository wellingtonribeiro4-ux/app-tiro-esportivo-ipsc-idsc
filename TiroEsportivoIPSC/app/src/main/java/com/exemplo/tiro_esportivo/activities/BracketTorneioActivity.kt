// File: activities/BracketTorneioActivity.kt - CORREÇÃO FINAL
package com.exemplo.tiro_esportivo.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.R
import com.exemplo.tiro_esportivo.adapters.DuelosAdapter
import com.exemplo.tiro_esportivo.database.entities.Duelo
import com.exemplo.tiro_esportivo.database.entities.TorneioChaveamento
import com.exemplo.tiro_esportivo.viewmodel.ChaveamentoViewModel
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.google.android.material.textview.MaterialTextView

class BracketTorneioActivity : AppCompatActivity() {

    private lateinit var viewModel: ChaveamentoViewModel
    private lateinit var adapter: DuelosAdapter
    private var torneioId: Long = 0

    // Views
    private lateinit var textViewNomeTorneio: MaterialTextView
    private lateinit var textViewModalidade: MaterialTextView
    private lateinit var chipStatus: Chip
    private lateinit var chipTipoEliminacao: Chip
    private lateinit var recyclerViewDuelos: RecyclerView
    private lateinit var progressIndicator: LinearProgressIndicator
    private lateinit var cardInformacoes: MaterialCardView
    private lateinit var textViewParticipantes: MaterialTextView
    private lateinit var textViewProximoDuelo: MaterialTextView
    private lateinit var cardRepescagem: MaterialCardView
    private lateinit var textViewRepescagem: MaterialTextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bracket_torneio)

        // Inicializar ViewModel usando ViewModelProvider
        viewModel = ViewModelProvider(this)[ChaveamentoViewModel::class.java]

        torneioId = intent.getLongExtra("TORNEIO_ID", 0)
        if (torneioId == 0L) {
            Toast.makeText(this, "Erro: ID do torneio inválido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupViews()
        setupRecyclerView()
        setupObservers()

        viewModel.carregarTorneio(torneioId)
    }

    private fun setupViews() {
        textViewNomeTorneio = findViewById(R.id.textViewNomeTorneio)
        textViewModalidade = findViewById(R.id.textViewModalidade)
        chipStatus = findViewById(R.id.chipStatus)
        chipTipoEliminacao = findViewById(R.id.chipTipoEliminacao)
        recyclerViewDuelos = findViewById(R.id.recyclerViewDuelos)
        progressIndicator = findViewById(R.id.progressIndicator)
        cardInformacoes = findViewById(R.id.cardInformacoes)
        textViewParticipantes = findViewById(R.id.textViewParticipantes)
        textViewProximoDuelo = findViewById(R.id.textViewProximoDuelo)
        cardRepescagem = findViewById(R.id.cardRepescagem)
        textViewRepescagem = findViewById(R.id.textViewRepescagem)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun setupRecyclerView() {
        adapter = DuelosAdapter(
            onDueloClick = { duelo ->
                // Mostrar detalhes do duelo
                mostrarDetalhesDuelo(duelo)
            },
            onInserirResultado = { duelo ->
                // Abrir tela para inserir resultado
                abrirInserirResultado(duelo)
            }
        )

        recyclerViewDuelos.layoutManager = LinearLayoutManager(this)
        recyclerViewDuelos.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.torneioAtual.observe(this) { torneio ->
            if (torneio != null) {
                atualizarInfoTorneio(torneio)
                supportActionBar?.title = torneio.nome
            }
        }

        viewModel.duelos.observe(this) { duelos ->
            adapter.atualizarLista(duelos)
            atualizarProximoDuelo(duelos)
        }

        viewModel.participantes.observe(this) { participantes ->
            val total = participantes.size
            val eliminados = participantes.count { it.eliminado }
            val ativos = total - eliminados

            textViewParticipantes.text = "Participantes: $ativos ativos / $total total"
        }

        viewModel.atletaComBye.observe(this) { atletaBye ->
            if (atletaBye != null) {
                cardRepescagem.visibility = View.VISIBLE
                textViewRepescagem.text = "🎲 ${atletaBye.nomeAtleta} pegou BYE e aguarda o melhor perdedor!"
            } else {
                cardRepescagem.visibility = View.GONE
            }
        }

        viewModel.melhorPerdedor.observe(this) { melhorPerdedor ->
            if (melhorPerdedor != null) {
                textViewRepescagem.text = "⭐ ${melhorPerdedor.nomeAtleta} foi o MELHOR PERDEDOR!"
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            progressIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.erro.observe(this) { erro ->
            if (erro.isNotEmpty()) {
                Toast.makeText(this, erro, Toast.LENGTH_LONG).show()
                viewModel.limparErro()
            }
        }

        viewModel.mensagem.observe(this) { mensagem ->
            if (mensagem.isNotEmpty()) {
                Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
                viewModel.limparMensagem()
            }
        }
    }

    private fun atualizarInfoTorneio(torneio: TorneioChaveamento) {
        textViewNomeTorneio.text = torneio.nome
        textViewModalidade.text = "Modalidade: ${torneio.modalidade}"

        // Status
        chipStatus.text = when (torneio.status) {
            "CRIADO" -> "Criado"
            "EM_ANDAMENTO" -> "Em Andamento"
            "FINALIZADO" -> "Finalizado"
            else -> torneio.status
        }

        chipStatus.setChipBackgroundColorResource(
            when (torneio.status) {
                "CRIADO" -> R.color.gray
                "EM_ANDAMENTO" -> R.color.primary
                "FINALIZADO" -> R.color.success
                else -> R.color.gray
            }
        )

        // Tipo de eliminação
        chipTipoEliminacao.text = when (torneio.tipoEliminacao) {
            "SIMPLES" -> "Eliminação Simples"
            "REPESCAGEM" -> "Com Repescagem"
            "DUPLA" -> "Eliminação Dupla"
            else -> torneio.tipoEliminacao
        }
    }

    private fun atualizarProximoDuelo(duelos: List<Duelo>) {
        val proximoDuelo = duelos.firstOrNull { it.status == "PENDENTE" }

        if (proximoDuelo != null) {
            textViewProximoDuelo.text = "Próximo: ${proximoDuelo.atleta1Nome} vs ${proximoDuelo.atleta2Nome}"
            textViewProximoDuelo.visibility = View.VISIBLE
        } else {
            textViewProximoDuelo.visibility = View.GONE
        }
    }

    private fun mostrarDetalhesDuelo(duelo: Duelo) {
        // Implementar dialog com detalhes do duelo
        val detalhes = StringBuilder()
        detalhes.append("Fase: ${duelo.fase}\n")
        detalhes.append("Status: ${duelo.status}\n")
        detalhes.append("Data/Hora: ${duelo.dataHora}\n")

        if (duelo.status == "FINALIZADO") {
            detalhes.append("\nResultados:\n")
            detalhes.append("${duelo.atleta1Nome}: ${duelo.pontuacaoAtleta1} (${duelo.tempoAtleta1}s)\n")
            detalhes.append("${duelo.atleta2Nome}: ${duelo.pontuacaoAtleta2} (${duelo.tempoAtleta2}s)\n")

            val vencedorNome = if (duelo.vencedorId == duelo.atleta1Id) {
                duelo.atleta1Nome
            } else {
                duelo.atleta2Nome
            }
            detalhes.append("\nVencedor: $vencedorNome")
        }

        androidx.appcompat.app.AlertDialog.Builder(this)
            .setTitle("Detalhes do Duelo")
            .setMessage(detalhes.toString())
            .setPositiveButton("OK", null)
            .show()
    }

    private fun abrirInserirResultado(duelo: Duelo) {
        val intent = Intent(this, InserirResultadoDueloActivity::class.java)
        intent.putExtra("DUELO_ID", duelo.id)
        intent.putExtra("TORNEIO_ID", torneioId)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.carregarTorneio(torneioId)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}