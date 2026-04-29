package com.exemplo.tiro_esportivo.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.R
import com.exemplo.tiro_esportivo.database.entities.Pontuacao
import com.exemplo.tiro_esportivo.databinding.ItemRankingBinding
import com.exemplo.tiro_esportivo.utils.Utils
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel

class RankingAdapter(
    private val context: Context,
    private val viewModel: MainViewModel
) : RecyclerView.Adapter<RankingAdapter.RankingViewHolder>() {

    private var ranking = listOf<Pontuacao>()
    private val atletasNomes = mutableMapOf<Long, String>()

    fun atualizarRanking(novoRanking: List<Pontuacao>) {
        ranking = novoRanking

        // Carregar nomes dos atletas
        novoRanking.forEach { pontuacao ->
            if (!atletasNomes.containsKey(pontuacao.atletaId)) {
                carregarNomeAtleta(pontuacao.atletaId)
            }
        }

        notifyDataSetChanged()
    }

    // MÃ‰TODO ADICIONADO - Este Ã© o que estava faltando
    fun atualizarNomesAtletas(nomes: Map<Long, String>) {
        atletasNomes.clear()
        atletasNomes.putAll(nomes)
        notifyDataSetChanged()
    }

    private fun carregarNomeAtleta(atletaId: Long) {
        // Aqui vocÃª pode implementar a busca do nome do atleta
        // Por simplicidade, vamos usar um placeholder
        atletasNomes[atletaId] = "Atleta $atletaId"
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RankingViewHolder {
        val binding = ItemRankingBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RankingViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RankingViewHolder, position: Int) {
        holder.bind(ranking[position], position + 1)
    }

    override fun getItemCount() = ranking.size

    inner class RankingViewHolder(private val binding: ItemRankingBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(pontuacao: Pontuacao, posicao: Int) {
            // Dados bÃ¡sicos
            binding.tvPosicao.text = "${posicao}Âº"
            binding.tvNomeAtleta.text = atletasNomes[pontuacao.atletaId] ?: "Carregando..."
            binding.tvModalidade.text = pontuacao.modalidade
            binding.tvPontos.text = "${pontuacao.pontosTotais} pts"
            binding.tvTempo.text = Utils.formatarTempo(pontuacao.tempo)
            binding.tvFator.text = Utils.formatarFator(pontuacao.fator)

            // Detalhes expandidos
            binding.tvTargets.text = "A:${pontuacao.targetA} C:${pontuacao.targetC} D:${pontuacao.targetD}"
            binding.tvMetais.text = "Metais: ${pontuacao.metaisAcertados}/10"

            val penalidades = pontuacao.misses + pontuacao.noShoots + pontuacao.extraPenalties
            binding.tvPenalidades.text = "Penalidades: $penalidades"

            // Cores por posiÃ§Ã£o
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

            binding.cardRanking.setCardBackgroundColor(
                ContextCompat.getColor(context, corCard)
            )

            binding.tvPosicao.setTextColor(
                ContextCompat.getColor(context, corTexto)
            )

            // Ãcone de trofÃ©u para o top 3
            val icone = when (posicao) {
                1 -> "ðŸ¥‡"
                2 -> "ðŸ¥ˆ"
                3 -> "ðŸ¥‰"
                else -> "${posicao}Âº"
            }
            binding.tvPosicao.text = icone
        }
    }
}