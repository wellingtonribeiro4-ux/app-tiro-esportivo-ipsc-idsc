package com.exemplo.tiro_esportivo.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.database.entities.Competicao
import com.exemplo.tiro_esportivo.databinding.ItemCompeticaoBinding
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class CompeticoesAdapter : RecyclerView.Adapter<CompeticoesAdapter.CompeticaoViewHolder>() {

    private var competicoes = listOf<Competicao>()

    fun atualizarLista(novasCompeticoes: List<Competicao>) {
        competicoes = novasCompeticoes
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompeticaoViewHolder {
        val binding = ItemCompeticaoBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CompeticaoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CompeticaoViewHolder, position: Int) {
        holder.bind(competicoes[position])
    }

    override fun getItemCount() = competicoes.size

    class CompeticaoViewHolder(private val binding: ItemCompeticaoBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(competicao: Competicao) {
            binding.tvNomeCompeticao.text = competicao.nome
            binding.tvDataCompeticao.text = competicao.data
            binding.tvLocalCompeticao.text = if (competicao.local.isNotEmpty()) competicao.local else "Local não informado"

            // Converter modalidades de JSON para lista
            try {
                val modalidades: List<String> = Gson().fromJson(
                    competicao.modalidades,
                    object : TypeToken<List<String>>() {}.type
                ) ?: emptyList()

                binding.tvModalidades.text = if (modalidades.isNotEmpty()) {
                    "Modalidades: ${modalidades.joinToString(", ")}"
                } else {
                    "Nenhuma modalidade"
                }

                binding.tvTotalModalidades.text = "${modalidades.size} modalidades"

            } catch (e: Exception) {
                binding.tvModalidades.text = "Modalidades: Erro ao carregar"
                binding.tvTotalModalidades.text = "0 modalidades"
            }
        }
    }
}