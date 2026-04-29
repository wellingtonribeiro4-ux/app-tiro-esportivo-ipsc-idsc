package com.exemplo.tiro_esportivo.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.exemplo.tiro_esportivo.database.entities.Atleta
import com.exemplo.tiro_esportivo.database.entities.Competicao
import com.exemplo.tiro_esportivo.database.entities.Pontuacao
import com.exemplo.tiro_esportivo.databinding.ItemCompeticaoAtletasBinding
import com.exemplo.tiro_esportivo.databinding.ItemAtletaPontuacaoBinding
import com.exemplo.tiro_esportivo.utils.Utils
import com.exemplo.tiro_esportivo.viewmodel.MainViewModel

class AtletasCompeticaoAdapter(private val viewModel: MainViewModel) :
    RecyclerView.Adapter<AtletasCompeticaoAdapter.CompeticaoViewHolder>() {

    private var competicoes = listOf<Competicao>()
    private var atletas = listOf<Atleta>()

    fun atualizarCompeticoes(novasCompeticoes: List<Competicao>) {
        competicoes = novasCompeticoes
        notifyDataSetChanged()
    }

    fun atualizarAtletas(novosAtletas: List<Atleta>) {
        atletas = novosAtletas
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CompeticaoViewHolder {
        val binding = ItemCompeticaoAtletasBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return CompeticaoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CompeticaoViewHolder, position: Int) {
        holder.bind(competicoes[position])
    }

    override fun getItemCount() = competicoes.size

    inner class CompeticaoViewHolder(private val binding: ItemCompeticaoAtletasBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(competicao: Competicao) {
            binding.tvNomeCompeticao.text = competicao.nome
            binding.tvDataCompeticao.text = competicao.data

            val atletasCompeticao = atletas.filter { it.competicaoId == competicao.id }
            binding.tvTotalAtletas.text = "${atletasCompeticao.size} atletas"

            if (atletasCompeticao.isEmpty()) {
                binding.tvMensagemSemAtletas.visibility = View.VISIBLE
                binding.recyclerViewAtletas.visibility = View.GONE
            } else {
                binding.tvMensagemSemAtletas.visibility = View.GONE
                binding.recyclerViewAtletas.visibility = View.VISIBLE

                val atletasAdapter = AtletasAdapter(atletasCompeticao, viewModel)
                binding.recyclerViewAtletas.apply {
                    adapter = atletasAdapter
                    layoutManager = LinearLayoutManager(context)
                    isNestedScrollingEnabled = false
                }
            }
        }
    }

    class AtletasAdapter(
        private val atletas: List<Atleta>,
        private val viewModel: MainViewModel
    ) : RecyclerView.Adapter<AtletasAdapter.AtletaViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AtletaViewHolder {
            val binding = ItemAtletaPontuacaoBinding.inflate(
                LayoutInflater.from(parent.context), parent, false
            )
            return AtletaViewHolder(binding)
        }

        override fun onBindViewHolder(holder: AtletaViewHolder, position: Int) {
            holder.bind(atletas[position])
        }

        override fun getItemCount() = atletas.size

        inner class AtletaViewHolder(private val binding: ItemAtletaPontuacaoBinding) :
            RecyclerView.ViewHolder(binding.root) {

            fun bind(atleta: Atleta) {
                // ✅ DADOS BÁSICOS (SEM CPF)
                binding.tvNomeAtleta.text = atleta.nome

                // ❌ REMOVIDO: CPF
                // binding.tvCpfAtleta.text = "CPF: ${atleta.cpf}"

                // ✅ TELEFONE (se houver)
                if (atleta.telefone.isNotEmpty()) {
                    binding.tvTelefoneAtleta.text = "Tel: ${atleta.telefone}"
                    binding.tvTelefoneAtleta.visibility = View.VISIBLE
                } else {
                    binding.tvTelefoneAtleta.visibility = View.GONE
                }

                // ✅ CORRIGIDO: Carregar e exibir pontuações do atleta
                viewModel.buscarPontuacoesPorAtleta(atleta.id) { pontuacoes ->
                    if (pontuacoes.isNotEmpty()) {
                        // Pegar a melhor pontuação (maior fator)
                        val melhorPontuacao = pontuacoes.maxByOrNull { it.fator }
                        melhorPontuacao?.let { pontuacao ->
                            mostrarPontuacao(pontuacao)
                        }
                    } else {
                        mostrarSemPontuacao()
                    }
                }
            }

            private fun mostrarPontuacao(pontuacao: Pontuacao) {
                binding.layoutPontuacao.visibility = View.VISIBLE
                binding.tvSemPontuacao.visibility = View.GONE

                binding.tvModalidadePontuacao.text = pontuacao.modalidade
                binding.tvDetalhesPontuacao.text =
                    "Pontos: ${pontuacao.pontosTotais} | Tempo: ${Utils.formatarTempo(pontuacao.tempo)}"
                binding.tvFatorPontuacao.text = Utils.formatarFator(pontuacao.fator)
            }

            private fun mostrarSemPontuacao() {
                binding.layoutPontuacao.visibility = View.GONE
                binding.tvSemPontuacao.visibility = View.VISIBLE
            }
        }
    }
}