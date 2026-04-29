// RankingActivity.kt - Corrigido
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

// RankingIDSCActivity.kt - Corrigido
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
import com.exemplo.tiro_esportivo.adapters.RankingIDSCAdapter
import com.exemplo.tiro_esportivo.databinding.ActivityRankingIdscBinding
import com.exemplo.tiro_esportivo.utils.PdfGeneratorIDSC
import com.exemplo.tiro_esportivo.viewmodel.IDSCViewModel
import java.io.File

class RankingIDSCActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRankingIdscBinding
    private lateinit var viewModel: IDSCViewModel
    private lateinit var rankingAdapter: RankingIDSCAdapter
    private var competicaoSelecionadaId: Long = 0
    private var nomeCompeticaoSelecionada: String = ""

    // Mapa para armazenar nomes dos atletas
    private val atletasNomes = mutableMapOf<Long, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRankingIdscBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[IDSCViewModel::class.java]

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()

        // Carregar competições IDSC
        viewModel.carregarCompeticoesIDSC()
    }

    private fun setupRecyclerView() {
        rankingAdapter = RankingIDSCAdapter(this, viewModel)
        binding.recyclerViewRankingIdsc.apply {
            adapter = rankingAdapter
            layoutManager = LinearLayoutManager(this@RankingIDSCActivity)
            setHasFixedSize(true)
        }
    }

    private fun setupClickListeners() {
        binding.btnSelecionarCompeticao.setOnClickListener {
            mostrarDialogCompeticoes()
        }

        binding.btnAtualizarRanking.setOnClickListener {
            if (competicaoSelecionadaId != 0L) {
                viewModel.carregarRankingIDSC(competicaoSelecionadaId)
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

        // Filtrar por divisão
        binding.btnFiltrarDivisao.setOnClickListener {
            if (competicaoSelecionadaId != 0L) {
                mostrarDialogDivisoes()
            } else {
                Toast.makeText(this, "Selecione uma competição primeiro", Toast.LENGTH_SHORT).show()
            }
        }

        // Mostrar todos os atletas
        binding.btnTodosAtletas.setOnClickListener {
            if (competicaoSelecionadaId != 0L) {
                viewModel.carregarRankingIDSC(competicaoSelecionadaId)
                binding.tvFiltroAtivo.visibility = View.GONE
            } else {
                Toast.makeText(this, "Selecione uma competição primeiro", Toast.LENGTH_SHORT).show()
            }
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

        viewModel.competicoesIDSC.observe(this) { competicoes ->
            // Competições carregadas
        }

        // Observador para atletas - atualiza nomes
        viewModel.atletasIDSC.observe(this) { atletas ->
            atletas.forEach { atleta ->
                atletasNomes[atleta.id] = atleta.nome
            }
            rankingAdapter.atualizarNomesAtletas(atletasNomes)
        }

        viewModel.rankingIDSC.observe(this) { ranking ->
            rankingAdapter.atualizarRanking(ranking)

            if (ranking.isEmpty()) {
                binding.tvMensagemVazia.visibility = View.VISIBLE
                binding.recyclerViewRankingIdsc.visibility = View.GONE
                binding.tvTotalParticipantes.visibility = View.GONE
                binding.btnSalvarPdf.isEnabled = false
            } else {
                binding.tvMensagemVazia.visibility = View.GONE
                binding.recyclerViewRankingIdsc.visibility = View.VISIBLE
                binding.tvTotalParticipantes.visibility = View.VISIBLE
                binding.tvTotalParticipantes.text = "Total: ${ranking.size} participantes"
                binding.btnSalvarPdf.isEnabled = true

                // Carregar nomes dos atletas se necessário
                ranking.forEach { pontuacao ->
                    if (!atletasNomes.containsKey(pontuacao.atletaId)) {
                        viewModel.carregarTodosAtletasIDSC()
                    }
                }
            }
        }
    }

    private fun mostrarDialogCompeticoes() {
        viewModel.competicoesIDSC.value?.let { competicoes ->
            if (competicoes.isEmpty()) {
                Toast.makeText(this, "Nenhuma competição IDSC encontrada", Toast.LENGTH_SHORT).show()
                return
            }

            val nomes = competicoes.map { "${it.nome} (${it.data})" }.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Selecionar Competição IDSC")
                .setItems(nomes) { _, which ->
                    val competicao = competicoes[which]
                    competicaoSelecionadaId = competicao.id
                    nomeCompeticaoSelecionada = competicao.nome

                    binding.tvCompeticaoSelecionada.text = competicao.nome
                    binding.tvCompeticaoSelecionada.visibility = View.VISIBLE

                    // Carregar ranking automaticamente
                    viewModel.carregarRankingIDSC(competicaoSelecionadaId)

                    // Carregar atletas da competição
                    viewModel.carregarAtletasPorCompeticao(competicaoSelecionadaId)

                    // Reset filtros
                    binding.tvFiltroAtivo.visibility = View.GONE
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun mostrarDialogDivisoes() {
        viewModel.buscarDivisoesPorCompeticao(competicaoSelecionadaId) { divisoes ->
            if (divisoes.isEmpty()) {
                Toast.makeText(this, "Nenhuma divisão encontrada para esta competição", Toast.LENGTH_SHORT).show()
                return@buscarDivisoesPorCompeticao
            }

            val divisoesArray = divisoes.toTypedArray()

            AlertDialog.Builder(this)
                .setTitle("Filtrar por Divisão")
                .setItems(divisoesArray) { _, which ->
                    val divisaoSelecionada = divisoesArray[which]
                    viewModel.carregarRankingPorDivisao(competicaoSelecionadaId, divisaoSelecionada)

                    binding.tvFiltroAtivo.text = "Filtro: $divisaoSelecionada"
                    binding.tvFiltroAtivo.visibility = View.VISIBLE
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun salvarPdfRanking() {
        val ranking = viewModel.rankingIDSC.value
        if (ranking.isNullOrEmpty()) {
            Toast.makeText(this, "Nenhum dado para exportar", Toast.LENGTH_SHORT).show()
            return
        }

        if (atletasNomes.isEmpty()) {
            // Carregar nomes dos atletas se ainda não foram carregados
            viewModel.carregarTodosAtletasIDSC()
            Toast.makeText(this, "Carregando dados dos atletas...", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val arquivo = PdfGeneratorIDSC.gerarRelatorioRanking(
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
            .setTitle("PDF IDSC Gerado com Sucesso!")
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
                putExtra(Intent.EXTRA_SUBJECT, "Ranking IDSC - $nomeCompeticaoSelecionada")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(intent, "Compartilhar Ranking IDSC"))
        } catch (e: Exception) {
            Toast.makeText(this, "Erro ao compartilhar: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}