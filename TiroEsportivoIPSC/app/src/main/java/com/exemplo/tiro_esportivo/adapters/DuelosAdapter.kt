// File: adapters/DuelosAdapter.kt
package com.exemplo.tiro_esportivo.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.R
import com.exemplo.tiro_esportivo.database.entities.Duelo
import com.exemplo.tiro_esportivo.utils.ChaveamentoUtils
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import java.text.DecimalFormat

class DuelosAdapter(
    private val onDueloClick: (Duelo) -> Unit,
    private val onInserirResultado: (Duelo) -> Unit
) : RecyclerView.Adapter<DuelosAdapter.ViewHolder>() {

    private var duelos = listOf<Duelo>()
    private val decimalFormat = DecimalFormat("#0.00")

    fun atualizarLista(novosDuelos: List<Duelo>) {
        duelos = novosDuelos.sortedWith(compareBy<Duelo> {
            // Ordenar por ordem de importância das fases
            when (it.fase) {
                "FINAL" -> 0
                "SEMI" -> 1
                "QUARTAS" -> 2
                "REPESCAGEM" -> 3
                "PRIMEIRA_RODADA" -> 4
                else -> 5
            }
        }.thenBy {
            // Depois por status (pendentes primeiro)
            when (it.status) {
                "PENDENTE" -> 0
                "EM_ANDAMENTO" -> 1
                "FINALIZADO" -> 2
                else -> 3
            }
        }.thenBy {
            it.numeroRodada
        })
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_duelo, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(duelos[position])
    }

    override fun getItemCount(): Int = duelos.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardDuelo: MaterialCardView = itemView.findViewById(R.id.cardDuelo)
        private val textViewAtleta1: TextView = itemView.findViewById(R.id.textViewAtleta1)
        private val textViewAtleta2: TextView = itemView.findViewById(R.id.textViewAtleta2)
        private val textViewVersus: TextView = itemView.findViewById(R.id.textViewVersus)
        private val chipFase: Chip = itemView.findViewById(R.id.chipFase)
        private val chipStatus: Chip = itemView.findViewById(R.id.chipStatus)
        private val textViewResultado: TextView = itemView.findViewById(R.id.textViewResultado)
        private val buttonInserirResultado: MaterialButton = itemView.findViewById(R.id.buttonInserirResultado)
        private val textViewObservacao: TextView = itemView.findViewById(R.id.textViewObservacao)

        fun bind(duelo: Duelo) {
            // Configurar nomes dos atletas
            textViewAtleta1.text = duelo.atleta1Nome
            textViewAtleta2.text = duelo.atleta2Nome

            // Configurar fase
            chipFase.text = ChaveamentoUtils.formatarFase(duelo.fase)
            configurarCorFase(duelo.fase)

            // Configurar status
            chipStatus.text = ChaveamentoUtils.formatarStatus(duelo.status)
            configurarCorStatus(duelo.status)

            // Configurar resultado se finalizado
            if (duelo.status == "FINALIZADO" && duelo.vencedorId != null) {
                configurarResultadoFinalizado(duelo)
                buttonInserirResultado.visibility = View.GONE
            } else {
                textViewResultado.visibility = View.GONE
                buttonInserirResultado.visibility = if (duelo.status == "PENDENTE") View.VISIBLE else View.GONE
            }

            // Configurar observação especial
            if (!duelo.observacao.isNullOrEmpty()) {
                textViewObservacao.text = duelo.observacao
                textViewObservacao.visibility = View.VISIBLE
            } else {
                textViewObservacao.visibility = View.GONE
            }

            // Destacar duelos especiais
            configurarVisualEspecial(duelo)

            // Configurar listeners
            cardDuelo.setOnClickListener {
                onDueloClick(duelo)
            }

            buttonInserirResultado.setOnClickListener {
                onInserirResultado(duelo)
            }
        }

        private fun configurarCorFase(fase: String) {
            val cor = ChaveamentoUtils.corDaFase(fase)
            chipFase.setChipBackgroundColorResource(cor)

            // Configurar cor do texto baseado na fase
            val corTexto = when (fase) {
                "FINAL", "SEMI" -> android.R.color.black
                else -> android.R.color.white
            }
            chipFase.setTextColor(ContextCompat.getColor(itemView.context, corTexto))
        }

        private fun configurarCorStatus(status: String) {
            val cor = ChaveamentoUtils.corDoStatus(status)
            chipStatus.setChipBackgroundColorResource(cor)

            val corTexto = when (status) {
                "PENDENTE" -> android.R.color.black
                else -> android.R.color.white
            }
            chipStatus.setTextColor(ContextCompat.getColor(itemView.context, corTexto))
        }

        private fun configurarResultadoFinalizado(duelo: Duelo) {
            val vencedorNome = if (duelo.vencedorId == duelo.atleta1Id) {
                duelo.atleta1Nome
            } else {
                duelo.atleta2Nome
            }

            val resultado = StringBuilder()
            resultado.append("VENCEDOR: $vencedorNome\n")

            // Mostrar detalhes das pontuações se disponíveis
            if (duelo.pontuacaoAtleta1 != null && duelo.pontuacaoAtleta2 != null &&
                duelo.tempoAtleta1 != null && duelo.tempoAtleta2 != null) {

                resultado.append("\nDetalhes:\n")
                resultado.append("${duelo.atleta1Nome}: ")
                resultado.append("${decimalFormat.format(duelo.pontuacaoAtleta1)} ")
                resultado.append("(${decimalFormat.format(duelo.tempoAtleta1)}s)")

                if (duelo.vencedorId == duelo.atleta1Id) {
                    resultado.append(" 🏆")
                }

                resultado.append("\n${duelo.atleta2Nome}: ")
                resultado.append("${decimalFormat.format(duelo.pontuacaoAtleta2)} ")
                resultado.append("(${decimalFormat.format(duelo.tempoAtleta2)}s)")

                if (duelo.vencedorId == duelo.atleta2Id) {
                    resultado.append(" 🏆")
                }
            }

            textViewResultado.text = resultado.toString()
            textViewResultado.visibility = View.VISIBLE

            // Configurar cor de fundo do resultado
            val corFundo = ContextCompat.getColor(itemView.context, R.color.success_light)
            textViewResultado.setBackgroundColor(corFundo)
            textViewResultado.setPadding(16, 12, 16, 12)
        }

        private fun configurarVisualEspecial(duelo: Duelo) {
            when {
                duelo.fase == "FINAL" -> {
                    // Final com destaque dourado
                    val corFundo = ContextCompat.getColor(itemView.context, R.color.gold_light)
                    cardDuelo.setCardBackgroundColor(corFundo)
                    cardDuelo.strokeWidth = 4
                    cardDuelo.strokeColor = ContextCompat.getColor(itemView.context, R.color.gold)
                }

                duelo.fase == "SEMI" -> {
                    // Semifinal com destaque prateado
                    val corFundo = ContextCompat.getColor(itemView.context, R.color.silver_light)
                    cardDuelo.setCardBackgroundColor(corFundo)
                    cardDuelo.strokeWidth = 2
                    cardDuelo.strokeColor = ContextCompat.getColor(itemView.context, R.color.silver)
                }

                duelo.tipoEspecial == "REPESCAGEM_BYE" -> {
                    // Duelo de repescagem com destaque laranja
                    val corFundo = ContextCompat.getColor(itemView.context, R.color.orange_light)
                    cardDuelo.setCardBackgroundColor(corFundo)
                    cardDuelo.strokeWidth = 2
                    cardDuelo.strokeColor = ContextCompat.getColor(itemView.context, R.color.orange)
                }

                duelo.status == "PENDENTE" && duelo.fase == "PRIMEIRA_RODADA" -> {
                    // Duelos pendentes da primeira rodada com leve destaque
                    val corFundo = ContextCompat.getColor(itemView.context, R.color.primary_light)
                    cardDuelo.setCardBackgroundColor(corFundo)
                    cardDuelo.strokeWidth = 1
                    cardDuelo.strokeColor = ContextCompat.getColor(itemView.context, R.color.primary)
                }

                else -> {
                    // Duelos normais
                    val corFundo = ContextCompat.getColor(itemView.context, android.R.color.white)
                    cardDuelo.setCardBackgroundColor(corFundo)
                    cardDuelo.strokeWidth = 1
                    cardDuelo.strokeColor = ContextCompat.getColor(itemView.context, R.color.gray_light)
                }
            }

            // Configurar elevação baseada na importância
            cardDuelo.cardElevation = when (duelo.fase) {
                "FINAL" -> 8f
                "SEMI" -> 6f
                "QUARTAS" -> 4f
                "REPESCAGEM" -> 6f
                else -> 2f
            }
        }
    }

    // Métodos auxiliares para filtrar e contar
    fun filtrarPorFase(fase: String): List<Duelo> {
        return duelos.filter { it.fase == fase }
    }

    fun filtrarPorStatus(status: String): List<Duelo> {
        return duelos.filter { it.status == status }
    }

    fun contarDuelosPorFase(): Map<String, Int> {
        return duelos.groupBy { it.fase }.mapValues { it.value.size }
    }

    fun temDuelosPendentes(): Boolean {
        return duelos.any { it.status == "PENDENTE" }
    }

    fun obterProximoDueloPendente(): Duelo? {
        return duelos
            .filter { it.status == "PENDENTE" }
            .sortedWith(compareBy<Duelo> {
                when (it.fase) {
                    "FINAL" -> 0
                    "SEMI" -> 1
                    "QUARTAS" -> 2
                    "REPESCAGEM" -> 3
                    "PRIMEIRA_RODADA" -> 4
                    else -> 5
                }
            }.thenBy { it.numeroRodada })
            .firstOrNull()
    }

    fun calcularProgresso(): Pair<Int, Int> {
        val total = duelos.size
        val finalizados = duelos.count { it.status == "FINALIZADO" }
        return Pair(finalizados, total)
    }
}