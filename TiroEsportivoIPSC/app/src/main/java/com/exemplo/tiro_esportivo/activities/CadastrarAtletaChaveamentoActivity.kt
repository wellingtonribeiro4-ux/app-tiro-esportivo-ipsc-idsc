// File: activities/CadastrarAtletaChaveamentoActivity.kt
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.exemplo.tiro_esportivo.R

class CadastrarAtletaChaveamentoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Layout temporário

        supportActionBar?.title = "Cadastrar Atleta - Chaveamento"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        Toast.makeText(this, "Em desenvolvimento", Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}

// File: activities/ListarAtletasChaveamentoActivity.kt
package com.exemplo.tiro_esportivo.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.exemplo.tiro_esportivo.R

class ListarAtletasChaveamentoActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Layout temporário

        supportActionBar?.title = "Atletas - Chaveamento"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        Toast.makeText(this, "Em desenvolvimento", Toast.LENGTH_SHORT).show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}

// File: adapters/SelecionarAtletasAdapter.kt - CORRIGIDO
package com.exemplo.tiro_esportivo.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.R
import com.google.android.material.card.MaterialCardView

class SelecionarAtletasAdapter(
    private val onAtletaSelected: (Long, Boolean) -> Unit
) : RecyclerView.Adapter<SelecionarAtletasAdapter.AtletaViewHolder>() {

    private var atletas = listOf<Any>()
    private val atletasSelecionados = mutableSetOf<Long>()

    fun atualizarAtletasIPSC(novaLista: List<Any>) {
        atletas = novaLista
        atletasSelecionados.clear()
        notifyDataSetChanged()
    }

    fun atualizarAtletasIDSC(novaLista: List<Any>) {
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
        // Mock binding por enquanto
        holder.bind(position.toLong())
    }

    override fun getItemCount() = atletas.size

    inner class AtletaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardAtleta: MaterialCardView = itemView.findViewById(R.id.cardAtleta)
        private val textViewNomeAtleta: TextView = itemView.findViewById(R.id.textViewNomeAtleta)
        private val textViewInfoAtleta: TextView = itemView.findViewById(R.id.textViewInfoAtleta)
        private val checkBoxSelecionado: CheckBox = itemView.findViewById(R.id.checkBoxSelecionado)

        fun bind(atletaId: Long) {
            textViewNomeAtleta.text = "Atleta Mock $atletaId"
            textViewInfoAtleta.text = "Em desenvolvimento"

            checkBoxSelecionado.isChecked = atletasSelecionados.contains(atletaId)

            checkBoxSelecionado.setOnCheckedChangeListener(null)
            checkBoxSelecionado.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    atletasSelecionados.add(atletaId)
                } else {
                    atletasSelecionados.remove(atletaId)
                }
                onAtletaSelected(atletaId, isChecked)
            }

            cardAtleta.setOnClickListener {
                checkBoxSelecionado.toggle()
            }
        }
    }
}