// File: adapters/SelecionarAtletaAdapter.kt - SIMPLIFICADO
package com.exemplo.tiro_esportivo.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.R
import com.exemplo.tiro_esportivo.database.entities.Atleta
import com.google.android.material.card.MaterialCardView

class SelecionarAtletaAdapter(
    private val onAtletaSelected: (Atleta, Boolean) -> Unit
) : RecyclerView.Adapter<SelecionarAtletaAdapter.AtletaViewHolder>() {

    private var atletas = listOf<Atleta>()
    private val atletasSelecionados = mutableSetOf<Long>()

    fun atualizarLista(novaLista: List<Atleta>) {
        atletas = novaLista
        atletasSelecionados.clear()
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AtletaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_selecionar_atleta, parent, false)
        return AtletaViewHolder(view)
    }

    override fun onBindViewHolder(holder: AtletaViewHolder, position: Int) {
        holder.bind(atletas[position])
    }

    override fun getItemCount() = atletas.size

    inner class AtletaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardAtleta: MaterialCardView = itemView.findViewById(R.id.cardAtleta)
        private val textViewNomeAtleta: TextView = itemView.findViewById(R.id.textViewNomeAtleta)
        private val textViewInfoAtleta: TextView = itemView.findViewById(R.id.textViewInfoAtleta)
        private val checkBoxSelecionado: CheckBox = itemView.findViewById(R.id.checkBoxSelecionado)

        fun bind(atleta: Atleta) {
            textViewNomeAtleta.text = atleta.nome

            val info = buildString {
                if (atleta.telefone.isNotEmpty()) {
                    append("Tel: ${atleta.telefone}")
                }
                if (atleta.sigma.isNotEmpty()) {
                    if (isNotEmpty()) append(" • ")
                    append("SIGMA: ${atleta.sigma}")
                }
                if (atleta.cr.isNotEmpty()) {
                    if (isNotEmpty()) append(" • ")
                    append("CR: ${atleta.cr}")
                }
            }

            textViewInfoAtleta.text = if (info.isNotEmpty()) info else "Sem informações adicionais"

            checkBoxSelecionado.isChecked = atletasSelecionados.contains(atleta.id)

            // Listener para checkbox
            checkBoxSelecionado.setOnCheckedChangeListener(null) // Remove listener anterior
            checkBoxSelecionado.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    atletasSelecionados.add(atleta.id)
                } else {
                    atletasSelecionados.remove(atleta.id)
                }
                onAtletaSelected(atleta, isChecked)
            }

            // Listener para o card
            cardAtleta.setOnClickListener {
                checkBoxSelecionado.toggle()
            }
        }
    }

    fun getAtletasSelecionados(): Set<Long> {
        return atletasSelecionados.toSet()
    }

    fun clearSelection() {
        atletasSelecionados.clear()
        notifyDataSetChanged()
    }
}