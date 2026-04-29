package com.exemplo.tiro_esportivo.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.exemplo.tiro_esportivo.adapters.RankingAdapter
import com.exemplo.tiro_esportivo.databinding.ActivityRankingBinding
import com.exemplo.tiro_esportivo.utils.PdfGenerator
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel
import java.io.File

class RankingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRankingBinding
    private lateinit var viewModel: MainViewModel
    private lateinit var rankingAdapter: RankingAdapter
    private var competicaoSelecionadaId: Long = 0
    private var nomeCompeticaoSelecionada: String = ""

    // Mapa para armazenar nomes dos atletas
    private val atletasNomes = mutableMapOf<Long, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRankingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        // Carregar competições
        viewModel.carregarCompeticoes()
    }

    private fun setupRecyclerView() {
        rankingAdapter = RankingAdapter(this, viewModel)
        binding.recyclerViewRanking.apply {
            adapter = rankingAdapter
            layoutManager = LinearLayoutManager(this@RankingActivity)
            setHasFixedSize(true)
        }
    }

    private fun setupClickListeners() {
        binding.btnSelecionarCompeticao.setOnClickListener {
            mostrarDialogCompeticoes()
        }

        binding.btnAtualizarRanking.setOnClickListener {
            if (competicaoSelecionadaId != 0L) {
                viewModel.carregarRanking(competicaoSelecionadaId)
            } else {
                Toast.makeText(this, "Selecione uma competição primeiro", Toast.LENGTH_SHORT).show()
            }
        }

        // Botão para salvar PDF
        binding.btnSalvarPdf.setOnClickListener {
            salvarPdfRanking()
        }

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

        viewModel.competicoes.observe(this) { competicoes ->
            // Competições carregadas
        }

        // Observador para atletas - atualiza nomes
        viewModel.atletas.observe(this) { atletas ->
            atletas.forEach { atleta ->
                atletasNomes[atleta.id] = atleta.nome
            }
            rankingAdapter.atualizarNomesAtletas(atletasNomes)
        }

        viewModel.ranking.observe(this) { ranking ->
            rankingAdapter.atualizarRanking(ranking)

            if (ranking.isEmpty()) {
                binding.tvMensagemVazia.visibility = View.VISIBLE
                binding.recyclerViewRanking.visibility = View.GONE
                binding.tvTotalParticipantes.visibility = View.GONE
                binding.btnSalvarPdf.isEnabled = false
            } else {
                binding.tvMensagemVazia.visibility = View.GONE
                binding.recyclerViewRanking.visibility = View.VISIBLE
                binding.tvTotalParticipantes.visibility = View.VISIBLE
                binding.tvTotalParticipantes.text = "Total: ${ranking.size} participantes"
                binding.btnSalvarPdf.isEnabled = true

                // Carregar nomes dos atletas se necessário
                ranking.forEach { pontuacao ->
                    if (!atletasNomes.containsKey(pontuacao.atletaId)) {
                        viewModel.carregarTodosAtletas()
                    }
                }
            }
        }
    }

    private fun mostrarDialogCompeticoes() {
        viewModel.competicoes.value?.let { competicoes ->
            if (competicoes.isEmpty()) {
                Toast.makeText(this, "Nenhuma competição encontrada", Toast.LENGTH_SHORT).show()
                return
            }

            val nomes = competicoes.map { "${it.nome} (${it.data})" }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Selecionar Competição")
                .setItems(nomes) { _, which ->
                    val competicao = competicoes[which]
                    competicaoSelecionadaId = competicao.id
                    nomeCompeticaoSelecionada = competicao.nome

                    binding.tvCompeticaoSelecionada.text = competicao.nome
                    binding.tvCompeticaoSelecionada.visibility = View.VISIBLE

                    // Carregar ranking automaticamente
                    viewModel.carregarRanking(competicaoSelecionadaId)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun salvarPdfRanking() {
        val ranking = viewModel.ranking.value
        if (ranking.isNullOrEmpty()) {
            Toast.makeText(this, "Nenhum dado para exportar", Toast.LENGTH_SHORT).show()
            return
        }

        if (atletasNomes.isEmpty()) {
            // Carregar nomes dos atletas se ainda não foram carregados
            viewModel.carregarTodosAtletas()
            Toast.makeText(this, "Carregando dados dos atletas...", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val arquivo = PdfGenerator.gerarRelatorioRanking(
                this, ranking, atletasNomes, nomeCompeticaoSelecionada
            )

            if (arquivo != null) {
                Toast.makeText(this, "PDF salvo: ${arquivo.name}", Toast.LENGTH_LONG).show()

                // Opção de compartilhar
                mostrarDialogCompartilhar(arquivo)
            } else {
                Toast.makeText(this, "Erro ao gerar PDF", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            Toast.makeText(this, "Erro: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun mostrarDialogCompartilhar(arquivo: File) {
        AlertDialog.Builder(this)
            .setTitle("PDF Gerado com Sucesso!")
            .setMessage("O arquivo foi salvo em: ${arquivo.absolutePath}\n\nDeseja compartilhar?")
            .setPositiveButton("Compartilhar") { _, _ ->
                compartilharArquivo(arquivo)
            }
            .setNegativeButton("Apenas Salvar", null)
            .show()
    }

    private fun compartilharArquivo(arquivo: File) {
        try {
            val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", arquivo)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Ranking IPSC - $nomeCompeticaoSelecionada")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Compartilhar Ranking"))
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao compartilhar: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}