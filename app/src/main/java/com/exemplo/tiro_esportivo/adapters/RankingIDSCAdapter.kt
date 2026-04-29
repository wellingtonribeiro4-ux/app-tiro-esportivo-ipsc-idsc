package com.exemplo.tiro_esportivo.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.R
import com.exemplo.tiro_esportivo.database.entities.PontuacaoIDSC
import com.exemplo.tiro_esportivo.databinding.ItemRankingIdscBinding
import com.exemplo.tiro_esportivo.viewmodel.IDSCViewModel

class RankingIDSCAdapter(
    private val context: Context,
    private val viewModel: IDSCViewModel
) : RecyclerView.Adapter<RankingIDSCAdapter.RankingIDSCViewHolder>() {

    private var ranking = listOf<PontuacaoIDSC>()
    private val atletasNomes = mutableMapOf<Long, String>()

    fun atualizarRanking(novoRanking: List<PontuacaoIDSC>) {
        ranking = novoRanking

        // Carregar nomes dos atletas
        novoRanking.forEach { pontuacao ->
            if (!atletasNomes.containsKey(pontuacao.atletaId)) {
                carregarNomeAtleta(pontuacao.atletaId)
            }
        }

        notifyDataSetChanged()
    }

    // MÃ©todo para atualizar nomes dos atletas
    fun atualizarNomesAtletas(nomes: Map<Long, String>) {
        atletasNomes.clear()
        atletasNomes.putAll(nomes)
        notifyDataSetChanged()
    }

    private fun carregarNomeAtleta(atletaId: Long) {
        // Placeholder enquanto carrega o nome real
        atletasNomes[atletaId] = "Atleta $atletaId"
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RankingIDSCViewHolder {
        val binding = ItemRankingIdscBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RankingIDSCViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RankingIDSCViewHolder, position: Int) {
        holder.bind(ranking[position], position + 1)
    }

    override fun getItemCount() = ranking.size

    inner class RankingIDSCViewHolder(private val binding: ItemRankingIdscBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pontuacao: PontuacaoIDSC, posicao: Int) {
            // ðŸŽ¯ DADOS BÃSICOS
            binding.tvNomeAtleta.text = atletasNomes[pontuacao.atletaId] ?: "Carregando..."
            binding.tvPistaRanking.text = pontuacao.pista
            binding.tvTempoBase.text = String.format("%.2fs", pontuacao.tempoBase)
            binding.tvTempoFinal.text = String.format("%.2fs", pontuacao.tempoFinal)

            // ðŸ† POSIÃ‡ÃƒO COM ÃCONES
            val icone = when (posicao) {
                1 -> "ðŸ¥‡"
                2 -> "ðŸ¥ˆ"
                3 -> "ðŸ¥‰"
                else -> "${posicao}Âº"
            }
            binding.tvPosicao.text = icone

            // ðŸŽ¨ CORES POR POSIÃ‡ÃƒO
            val corCard = when (posicao) {
                1 -> R.color.gold
                2 -> R.color.silver
                3 -> R.color.bronze
                else -> R.color.white
            }

            val corTexto = when (posicao) {
                1, 2, 3 -> R.color.white
                else -> R.color.text_primary
            }

            binding.cardRankingIdsc.setCardBackgroundColor(
                ContextCompat.getColor(context, corCard)
            )

            binding.tvPosicao.setTextColor(
                ContextCompat.getColor(context, corTexto)
            )

            // â±ï¸ DETALHES DAS PENALIDADES
            val detalhes = mutableListOf<String>()
            if (pontuacao.zona2 > 0) detalhes.add("${pontuacao.zona2}Ã—Z2")
            if (pontuacao.zona5 > 0) detalhes.add("${pontuacao.zona5}Ã—Z5")
            if (pontuacao.misses > 0) detalhes.add("${pontuacao.misses}Ã—Miss")
            if (pontuacao.eps > 0) detalhes.add("${pontuacao.eps}Ã—EP")
            if (pontuacao.refens > 0) detalhes.add("${pontuacao.refens}Ã—RefÃ©m")
            if (pontuacao.antidesportiva > 0) detalhes.add("${pontuacao.antidesportiva}Ã—Anti")

            binding.tvDetalhesIdsc.text = if (detalhes.isNotEmpty()) {
                "Penalidades: ${detalhes.joinToString(", ")}"
            } else {
                "Sem penalidades - Tiro limpo!"
            }

            // âš¡ PENALIDADES TOTAIS
            if (pontuacao.penalidades > 0) {
                binding.tvPenalidadesTotais.text = "+${String.format("%.2f", pontuacao.penalidades)}s"
                binding.tvPenalidadesTotais.setTextColor(
                    ContextCompat.getColor(context, R.color.danger)
                )
            } else {
                binding.tvPenalidadesTotais.text = "0.00s"
                binding.tvPenalidadesTotais.setTextColor(
                    ContextCompat.getColor(context, R.color.success)
                )
            }

            // ðŸŽ¯ ACERTOS POR ZONA
            val zonas = mutableListOf<String>()
            if (pontuacao.zona0 > 0) zonas.add("${pontuacao.zona0}Ã—Z0")
            if (pontuacao.zona2 > 0) zonas.add("${pontuacao.zona2}Ã—Z2")
            if (pontuacao.zona5 > 0) zonas.add("${pontuacao.zona5}Ã—Z5")

            binding.tvZonasIdsc.text = if (zonas.isNotEmpty()) {
                "Zonas: ${zonas.joinToString(", ")}"
            } else {
                "Sem registros de zona"
            }

            // ðŸ¹ COR DO TEMPO FINAL BASEADO NA PERFORMANCE
            val corTempo = when {
                pontuacao.tempoFinal <= 15.0 -> R.color.success
                pontuacao.tempoFinal <= 25.0 -> R.color.warning
                pontuacao.tempoFinal <= 35.0 -> R.color.accent
                else -> R.color.danger
            }

            binding.tvTempoFinal.setTextColor(
                ContextCompat.getColor(context, corTempo)
            )

            // ðŸ›¡ï¸ INDICADOR IDSC
            binding.tvIndicadorIdsc.text = "IDSC"
            binding.tvIndicadorIdsc.setTextColor(
                ContextCompat.getColor(context, R.color.secondary)
            )
        }
    }
}