// AtletasIDSCAdapter.kt - Corrigido
package com.exemplo.tiro_esportivo.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.R
import com.exemplo.tiro_esportivo.database.entities.AtletaIDSC
import com.exemplo.tiro_esportivo.databinding.ItemAtletaIdscBinding
import com.exemplo.tiro_esportivo.utils.IDSCCalculator
import com.exemplo.tiro_esportivo.viewmodel.IDSCViewModel

class AtletasIDSCAdapter(
    private val viewModel: IDSCViewModel
) : RecyclerView.Adapter<AtletasIDSCAdapter.AtletaIDSCViewHolder>() {

    private var atletas = listOf<AtletaIDSC>()

    fun atualizarLista(novosAtletas: List<AtletaIDSC>) {
        atletas = novosAtletas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AtletaIDSCViewHolder {
        val binding = ItemAtletaIdscBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AtletaIDSCViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AtletaIDSCViewHolder, position: Int) {
        holder.bind(atletas[position])
    }

    override fun getItemCount() = atletas.size

    inner class AtletaIDSCViewHolder(
        private val binding: ItemAtletaIdscBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(atleta: AtletaIDSC) {
            // 👤 DADOS BÁSICOS
            binding.tvNomeAtleta.text = atleta.nome
            binding.tvDivisaoAtleta.text = atleta.divisao
            binding.tvCalibreAtleta.text = atleta.calibre

            // 📱 TELEFONE (se houver)
            if (atleta.telefone.isNotEmpty()) {
                binding.tvTelefoneAtleta.text = "📞 ${atleta.telefone}"
                binding.tvTelefoneAtleta.visibility = View.VISIBLE
            } else {
                binding.tvTelefoneAtleta.visibility = View.GONE
            }

            // 🔫 DADOS DA ARMA
            binding.tvNumeroArma.text = "🔫 ${atleta.numeroArma}"

            val dadosArma = mutableListOf<String>()
            if (atleta.modelo.isNotEmpty()) dadosArma.add(atleta.modelo)
            if (atleta.fabricante.isNotEmpty()) dadosArma.add(atleta.fabricante)

            if (dadosArma.isNotEmpty()) {
                binding.tvDadosArma.text = dadosArma.joinToString(" - ")
                binding.tvDadosArma.visibility = View.VISIBLE
            } else {
                binding.tvDadosArma.visibility = View.GONE
            }

            // ⚡ FATOR DECLARADO
            binding.tvFatorDeclarado.text = "⚡ Fator: ${atleta.fatorDeclarado}"

            // Verificar se o fator está adequado
            val fatorMinimo = IDSCCalculator.obterFatorMinimo(atleta.divisao)
            val corFator = if (atleta.fatorDeclarado >= fatorMinimo) {
                R.color.success
            } else {
                R.color.danger
            }
            binding.tvFatorDeclarado.setTextColor(
                ContextCompat.getColor(binding.root.context, corFator)
            )

            // ✅ STATUS DE VERIFICAÇÃO
            if (atleta.fatorVerificado) {
                binding.tvStatusVerificacao.text = "✅ Fator Verificado"
                binding.tvStatusVerificacao.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.success)
                )
                binding.tvStatusVerificacao.visibility = View.VISIBLE
                binding.cardAtleta.setCardBackgroundColor(
                    ContextCompat.getColor(binding.root.context, R.color.success_light)
                )
            } else {
                binding.tvStatusVerificacao.text = "⏳ Aguardando Verificação"
                binding.tvStatusVerificacao.setTextColor(
                    ContextCompat.getColor(binding.root.context, R.color.warning)
                )
                binding.tvStatusVerificacao.visibility = View.VISIBLE
                binding.cardAtleta.setCardBackgroundColor(
                    ContextCompat.getColor(binding.root.context, R.color.warning_light)
                )
            }

            // 🏆 CORES POR DIVISÃO
            val corDivisao = when (atleta.divisao) {
                "Hard Pistol" -> R.color.danger
                "Soft Pistol" -> R.color.primary
                "Mini Pistol" -> R.color.accent
                "Hard Revolver" -> R.color.secondary
                "Soft Revolver" -> R.color.info
                "Mini Revolver" -> R.color.success
                else -> R.color.text_secondary
            }

            binding.tvDivisaoAtleta.setTextColor(
                ContextCompat.getColor(binding.root.context, corDivisao)
            )

            // 📊 INFORMAÇÕES REGULAMENTARES
            val infoRegulamento = IDSCCalculator.validarCaixa(atleta.divisao)
            binding.tvInfoRegulamento.text = infoRegulamento
            binding.tvInfoRegulamento.visibility = View.VISIBLE

            // 🏁 CARREGAR PONTUAÇÕES DO ATLETA
            viewModel.buscarPontuacoesIDSCPorAtleta(atleta.id) { pontuacoes ->
                if (pontuacoes.isNotEmpty()) {
                    // Pegar o melhor tempo (menor tempo vence no IDSC)
                    val melhorTempo = pontuacoes.minByOrNull { it.tempoFinal }
                    melhorTempo?.let { pontuacao ->
                        mostrarMelhorPontuacao(pontuacao)
                    }
                } else {
                    mostrarSemPontuacao()
                }
            }

            // 🏮 CLICK LISTENER para expandir detalhes
            binding.cardAtleta.setOnClickListener {
                toggleDetalhes()
            }
        }

        private fun mostrarMelhorPontuacao(pontuacao: com.exemplo.tiro_esportivo.database.entities.PontuacaoIDSC) {
            binding.layoutPontuacao.visibility = View.VISIBLE
            binding.tvSemPontuacao.visibility = View.GONE

            binding.tvPistaResultado.text = "🏆 ${pontuacao.pista}"
            binding.tvTempoFinal.text = "⏱️ ${String.format("%.2f", pontuacao.tempoFinal)}s"

            // Formatação detalhada dos resultados
            val detalhes = StringBuilder()
            detalhes.append("Tempo Base: ${String.format("%.2f", pontuacao.tempoBase)}s")

            if (pontuacao.penalidades > 0) {
                detalhes.append(" + ${String.format("%.2f", pontuacao.penalidades)}s pen.")
            }

            // Detalhamento das penalidades
            val penDetalhes = mutableListOf<String>()
            if (pontuacao.zona2 > 0) penDetalhes.add("${pontuacao.zona2}×Z2")
            if (pontuacao.zona5 > 0) penDetalhes.add("${pontuacao.zona5}×Z5")
            if (pontuacao.misses > 0) penDetalhes.add("${pontuacao.misses}×Miss")
            if (pontuacao.eps > 0) penDetalhes.add("${pontuacao.eps}×EP")
            if (pontuacao.refens > 0) penDetalhes.add("${pontuacao.refens}×Refém")
            if (pontuacao.antidesportiva > 0) penDetalhes.add("${pontuacao.antidesportiva}×Anti")

            if (penDetalhes.isNotEmpty()) {
                detalhes.append(" (${penDetalhes.joinToString(", ")})")
            }

            binding.tvDetalhesResultado.text = detalhes.toString()

            // Cor baseada na performance
            val cor = when {
                pontuacao.tempoFinal <= 15.0 -> R.color.success
                pontuacao.tempoFinal <= 25.0 -> R.color.warning
                else -> R.color.danger
            }

            binding.tvTempoFinal.setTextColor(
                ContextCompat.getColor(binding.root.context, cor)
            )
        }

        private fun mostrarSemPontuacao() {
            binding.layoutPontuacao.visibility = View.GONE
            binding.tvSemPontuacao.visibility = View.VISIBLE
            binding.tvSemPontuacao.text = "📊 Nenhuma pontuação registrada"
        }

        private fun toggleDetalhes() {
            val isVisible = binding.layoutDetalhes.visibility == View.VISIBLE
            binding.layoutDetalhes.visibility = if (isVisible) View.GONE else View.VISIBLE

            // Animar ícone de expansão
            binding.iconExpandir.rotation = if (isVisible) 0f else 180f
        }
    }
}