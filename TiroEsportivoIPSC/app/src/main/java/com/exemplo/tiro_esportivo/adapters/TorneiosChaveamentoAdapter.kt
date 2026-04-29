// File: adapters/TorneiosChaveamentoAdapter.kt
package com.exemplo.tiro_esportivo.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.R
import com.exemplo.tiro_esportivo.database.entities.TorneioChaveamento
import com.exemplo.tiro_esportivo.utils.ChaveamentoUtils
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip

class TorneiosChaveamentoAdapter(
    private val onTorneioClick: (TorneioChaveamento) -> Unit
) : RecyclerView.Adapter<TorneiosChaveamentoAdapter.ViewHolder>() {

    private var torneios = listOf<TorneioChaveamento>()

    fun atualizarLista(novosTorneios: List<TorneioChaveamento>) {
        torneios = novosTorneios.sortedWith(compareBy<TorneioChaveamento> {
            // Ordenar por status (em andamento primeiro)
            when (it.status) {
                "EM_ANDAMENTO" -> 0
                "CRIADO" -> 1
                "FINALIZADO" -> 2
                else -> 3
            }
        }.thenByDescending {
            it.dataInicio // Depois por data mais recente
        })
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_torneio_chaveamento, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(torneios[position])
    }

    override fun getItemCount(): Int = torneios.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardTorneio: MaterialCardView = itemView.findViewById(R.id.cardTorneio)
        private val textViewNome: TextView = itemView.findViewById(R.id.textViewNomeTorneio)
        private val textViewData: TextView = itemView.findViewById(R.id.textViewDataTorneio)
        private val textViewParticipantes: TextView = itemView.findViewById(R.id.textViewParticipantes)
        private val chipModalidade: Chip = itemView.findViewById(R.id.chipModalidade)
        private val chipStatus: Chip = itemView.findViewById(R.id.chipStatus)
        private val chipTipo: Chip = itemView.findViewById(R.id.chipTipoEliminacao)

        fun bind(torneio: TorneioChaveamento) {
            textViewNome.text = torneio.nome
            textViewData.text = "Data: ${torneio.dataInicio}"
            textViewParticipantes.text = "${torneio.numeroParticipantes} atletas"

            // Configurar chip de modalidade
            chipModalidade.text = torneio.modalidade
            val corModalidade = if (torneio.modalidade == "IPSC") R.color.primary else R.color.orange
            chipModalidade.setChipBackgroundColorResource(corModalidade)
            chipModalidade.setTextColor(ContextCompat.getColor(itemView.context, R.color.white))

            // Configurar chip de status
            chipStatus.text = ChaveamentoUtils.formatarStatus(torneio.status)
            val corStatus = ChaveamentoUtils.corDoStatus(torneio.status)
            chipStatus.setChipBackgroundColorResource(corStatus)

            val corTextoStatus = when (torneio.status) {
                "PENDENTE" -> R.color.black
                else -> R.color.white
            }
            chipStatus.setTextColor(ContextCompat.getColor(itemView.context, corTextoStatus))

            // Configurar chip de tipo de eliminação
            chipTipo.text = ChaveamentoUtils.formatarTipoEliminacao(torneio.tipoEliminacao)
            val corTipo = when (torneio.tipoEliminacao) {
                "REPESCAGEM" -> R.color.orange
                "DUPLA" -> R.color.accent
                else -> R.color.gray
            }
            chipTipo.setChipBackgroundColorResource(corTipo)
            chipTipo.setTextColor(ContextCompat.getColor(itemView.context, R.color.white))

            // Configurar visual do card baseado no status
            configurarVisualCard(torneio)

            // Configurar listener
            cardTorneio.setOnClickListener {
                onTorneioClick(torneio)
            }
        }

        private fun configurarVisualCard(torneio: TorneioChaveamento) {
            when (torneio.status) {
                "EM_ANDAMENTO" -> {
                    cardTorneio.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.primary_light)
                    )
                    cardTorneio.strokeWidth = 2
                    cardTorneio.strokeColor = ContextCompat.getColor(itemView.context, R.color.primary)
                    cardTorneio.cardElevation = 4f
                }
                "FINALIZADO" -> {
                    cardTorneio.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.success_light)
                    )
                    cardTorneio.strokeWidth = 1
                    cardTorneio.strokeColor = ContextCompat.getColor(itemView.context, R.color.success)
                    cardTorneio.cardElevation = 2f
                }
                "CRIADO" -> {
                    cardTorneio.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.warning_light)
                    )
                    cardTorneio.strokeWidth = 1
                    cardTorneio.strokeColor = ContextCompat.getColor(itemView.context, R.color.warning)
                    cardTorneio.cardElevation = 3f
                }
                else -> {
                    cardTorneio.setCardBackgroundColor(
                        ContextCompat.getColor(itemView.context, R.color.white)
                    )
                    cardTorneio.strokeWidth = 1
                    cardTorneio.strokeColor = ContextCompat.getColor(itemView.context, R.color.gray_light)
                    cardTorneio.cardElevation = 2f
                }
            }
        }
    }

    // Métodos auxiliares
    fun filtrarPorStatus(status: String): List<TorneioChaveamento> {
        return torneios.filter { it.status == status }
    }

    fun filtrarPorModalidade(modalidade: String): List<TorneioChaveamento> {
        return torneios.filter { it.modalidade == modalidade }
    }

    fun contarPorStatus(): Map<String, Int> {
        return torneios.groupBy { it.status }.mapValues { it.value.size }
    }
}