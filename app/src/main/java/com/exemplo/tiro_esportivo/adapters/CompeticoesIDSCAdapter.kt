// CompeticoesIDSCAdapter.kt - Corrigido
package com.exemplo.tiro_esportivo.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.R
import com.exemplo.tiro_esportivo.database.entities.CompeticaoIDSC
import com.exemplo.tiro_esportivo.databinding.ItemCompeticaoIdscBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CompeticoesIDSCAdapter : RecyclerView.Adapter<CompeticoesIDSCAdapter.CompeticaoIDSCViewHolder>() {

    private var competicoes = listOf<CompeticaoIDSC>()

    fun atualizarLista(novasCompeticoes: List<CompeticaoIDSC>) {
        competicoes = novasCompeticoes
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompeticaoIDSCViewHolder {
        val binding = ItemCompeticaoIdscBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CompeticaoIDSCViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CompeticaoIDSCViewHolder, position: Int) {
        holder.bind(competicoes[position])
    }

    override fun getItemCount() = competicoes.size

    class CompeticaoIDSCViewHolder(private val binding: ItemCompeticaoIdscBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(competicao: CompeticaoIDSC) {
            // 🔹 DADOS BÁSICOS
            binding.tvNomeCompeticao.text = competicao.nome
            binding.tvDataCompeticao.text = competicao.data
            binding.tvLocalCompeticao.text = if (competicao.local.isNotEmpty()) {
                "📍 ${competicao.local}"
            } else {
                "Local não informado"
            }

            // 🏆 TIPO E NÍVEL IDSC
            binding.tvTipoCompeticao.text = competicao.tipo
            binding.tvNivelCompeticao.text = competicao.nivel

            // 🎨 CORES POR TIPO
            val corTipo = when (competicao.tipo) {
                "NACIONAL" -> R.color.danger
                "REGIONAL" -> R.color.warning
                "ESTADUAL" -> R.color.info
                else -> R.color.text_secondary
            }

            binding.tvTipoCompeticao.setTextColor(
                ContextCompat.getColor(binding.root.context, corTipo)
            )

            // 📋 PISTAS DISPONÍVEIS
            try {
                val pistas: List<String> = Gson().fromJson(
                    competicao.pistas,
                    object : TypeToken<List<String>>() {}.type
                ) ?: emptyList()

                if (pistas.isNotEmpty()) {
                    binding.tvPistasDisponiveis.text = "🏆 Pistas: ${pistas.joinToString(", ")}"
                    binding.tvTotalPistas.text = "${pistas.size} pistas disponíveis"
                } else {
                    binding.tvPistasDisponiveis.text = "🏆 Nenhuma pista configurada"
                    binding.tvTotalPistas.text = "0 pistas"
                }

            } catch (e: Exception) {
                binding.tvPistasDisponiveis.text = "🏆 Erro ao carregar pistas"
                binding.tvTotalPistas.text = "0 pistas"
            }

            // 📝 OBSERVAÇÕES
            if (competicao.observacoes.isNotEmpty()) {
                binding.tvObservacoes.text = "💬 ${competicao.observacoes}"
                binding.tvObservacoes.visibility = android.view.View.VISIBLE
            } else {
                binding.tvObservacoes.visibility = android.view.View.GONE
            }

            // 🏅 ÍCONE POR NÍVEL
            val iconeNivel = when (competicao.nivel) {
                "NIVEL_1" -> "🥉"
                "NIVEL_2" -> "🥈"
                "NIVEL_3" -> "🥇"
                else -> "🏆"
            }

            binding.tvIconeNivel.text = iconeNivel
        }
    }
}