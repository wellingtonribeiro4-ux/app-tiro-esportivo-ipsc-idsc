// File: adapters/TorneiosAdapter.kt
package com.exemplo.tiro_esportivo.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.database.entities.TorneioChaveamento
import com.exemplo.tiro_esportivo.databinding.ItemTorneioChaveamentoBinding
import java.text.SimpleDateFormat
import java.util.*

class TorneiosAdapter(
    private val onTorneioClick: (TorneioChaveamento) -> Unit
) : RecyclerView.Adapter<TorneiosAdapter.TorneioViewHolder>() {

    private var torneios = listOf<TorneioChaveamento>()

    fun atualizarLista(novaLista: List<TorneioChaveamento>) {
        torneios = novaLista
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TorneioViewHolder {
        val binding = ItemTorneioChaveamentoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TorneioViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TorneioViewHolder, position: Int) {
        holder.bind(torneios[position])
    }

    override fun getItemCount() = torneios.size

    inner class TorneioViewHolder(
        private val binding: ItemTorneioChaveamentoBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(torneio: TorneioChaveamento) {
            binding.textViewNomeTorneio.text = torneio.nome
            binding.textViewDataTorneio.text = "Data: ${torneio.dataInicio}"
            binding.textViewParticipantes.text = "${torneio.numeroParticipantes} atletas"

            binding.chipModalidade.text = torneio.modalidade
            binding.chipStatus.text = when (torneio.status) {
                "CRIADO" -> "Criado"
                "EM_ANDAMENTO" -> "Em Andamento"
                "FINALIZADO" -> "Finalizado"
                else -> torneio.status
            }

            binding.chipTipoEliminacao.text = when (torneio.tipoEliminacao) {
                "REPESCAGEM" -> "Com Repescagem"
                "SIMPLES" -> "Eliminação Simples"
                "DUPLA" -> "Eliminação Dupla"
                else -> torneio.tipoEliminacao
            }

            binding.cardTorneio.setOnClickListener {
                onTorneioClick(torneio)
            }
        }
    }
}