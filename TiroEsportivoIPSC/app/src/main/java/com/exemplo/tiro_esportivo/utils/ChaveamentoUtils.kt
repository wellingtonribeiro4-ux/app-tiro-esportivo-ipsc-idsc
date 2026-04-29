// File: utils/ChaveamentoUtils.kt
package com.exemplo.tiro_esportivo.utils

import com.exemplo.tiro_esportivo.R
import kotlin.math.*

object ChaveamentoUtils {

    // ===== VALIDAÇÕES DE TORNEIO =====

    /**
     * Verifica se o número de participantes é válido para torneio
     */
    fun validarNumeroParticipantes(numero: Int): Boolean {
        return numero >= 4 && numero <= 64 // Limite razoável para interface
    }

    /**
     * Verifica se o nome do torneio é válido
     */
    fun validarNomeTorneio(nome: String): Boolean {
        return nome.trim().length >= 3 && nome.trim().length <= 50
    }

    /**
     * Verifica se a modalidade é válida
     */
    fun validarModalidade(modalidade: String): Boolean {
        return modalidade in listOf("IPSC", "IDSC")
    }

    // ===== CÁLCULOS DE ESTRUTURA DO TORNEIO =====

    /**
     * Calcula o número total de rodadas necessárias
     */
    fun calcularNumeroRodadas(numeroParticipantes: Int): Int {
        return ceil(log2(numeroParticipantes.toDouble())).toInt()
    }

    /**
     * Calcula a próxima potência de 2 maior ou igual ao número
     */
    fun proximaPotenciaDe2(numero: Int): Int {
        var potencia = 1
        while (potencia < numero) {
            potencia *= 2
        }
        return potencia
    }

    /**
     * Verifica se precisa de BYE (número ímpar de participantes)
     */
    fun precisaBye(numeroParticipantes: Int): Boolean {
        return numeroParticipantes % 2 != 0
    }

    /**
     * Calcula quantos BYEs são necessários
     */
    fun calcularNumeroByes(numeroParticipantes: Int): Int {
        val proximaPotencia = proximaPotenciaDe2(numeroParticipantes)
        return proximaPotencia - numeroParticipantes
    }

    /**
     * Calcula número total de duelos no torneio
     */
    fun calcularTotalDuelos(numeroParticipantes: Int): Int {
        // Em eliminação simples: N-1 duelos para eliminar N-1 atletas
        return numeroParticipantes - 1
    }

    /**
     * Calcula número de duelos por fase
     */
    fun calcularDuelosPorFase(numeroParticipantes: Int, fase: String): Int {
        return when (fase) {
            "PRIMEIRA_RODADA" -> {
                if (precisaBye(numeroParticipantes)) {
                    (numeroParticipantes - 1) / 2
                } else {
                    numeroParticipantes / 2
                }
            }
            "REPESCAGEM" -> if (precisaBye(numeroParticipantes)) 1 else 0
            "QUARTAS" -> if (numeroParticipantes >= 8) 4 else 0
            "SEMI" -> if (numeroParticipantes >= 4) 2 else 0
            "FINAL" -> 1
            "TERCEIRO_LUGAR" -> 1
            else -> 0
        }
    }

    // ===== FORMATAÇÃO E EXIBIÇÃO =====

    /**
     * Formata nome da fase para exibição
     */
    fun formatarFase(fase: String): String {
        return when (fase) {
            "PRIMEIRA_RODADA" -> "1ª Rodada"
            "REPESCAGEM" -> "Repescagem"
            "QUARTAS" -> "Quartas de Final"
            "SEMI" -> "Semifinal"
            "FINAL" -> "Final"
            "TERCEIRO_LUGAR" -> "Disputa de 3º Lugar"
            else -> fase
        }
    }

    /**
     * Formata status para exibição
     */
    fun formatarStatus(status: String): String {
        return when (status) {
            "CRIADO" -> "Criado"
            "EM_ANDAMENTO" -> "Em Andamento"
            "FINALIZADO" -> "Finalizado"
            "PENDENTE" -> "Pendente"
            else -> status
        }
    }

    /**
     * Formata tipo de eliminação para exibição
     */
    fun formatarTipoEliminacao(tipo: String): String {
        return when (tipo) {
            "SIMPLES" -> "Eliminação Simples"
            "REPESCAGEM" -> "Com Repescagem"
            "DUPLA" -> "Eliminação Dupla"
            else -> tipo
        }
    }

    // ===== CORES PARA INTERFACE =====

    /**
     * Retorna cor para o status
     */
    fun corDoStatus(status: String): Int {
        return when (status) {
            "CRIADO" -> R.color.gray
            "EM_ANDAMENTO" -> R.color.primary
            "FINALIZADO" -> R.color.success
            "PENDENTE" -> R.color.orange
            else -> R.color.gray
        }
    }

    /**
     * Retorna cor para a fase
     */
    fun corDaFase(fase: String): Int {
        return when (fase) {
            "FINAL" -> R.color.gold
            "SEMI" -> R.color.silver
            "QUARTAS" -> R.color.primary
            "REPESCAGEM" -> R.color.orange
            "PRIMEIRA_RODADA" -> R.color.primary_light
            else -> R.color.gray
        }
    }

    /**
     * Retorna cor de fundo para a fase
     */
    fun corFundoFase(fase: String): Int {
        return when (fase) {
            "FINAL" -> R.color.gold_light
            "SEMI" -> R.color.silver_light
            "QUARTAS" -> R.color.primary_light
            "REPESCAGEM" -> R.color.orange_light
            else -> R.color.white
        }
    }

    // ===== VALIDAÇÃO DE PONTUAÇÃO =====

    /**
     * Valida pontuação IPSC
     */
    fun validarPontuacaoIPSC(pontos: Float, tempo: Float): Boolean {
        return pontos >= 0 && tempo > 0 && pontos <= 200 && tempo <= 300 // Limites razoáveis
    }

    /**
     * Valida tempo IDSC
     */
    fun validarTempoIDSC(tempo: Float, penalidades: Float): Boolean {
        return tempo > 0 && penalidades >= 0 && tempo <= 300 && penalidades <= 100
    }

    /**
     * Calcula fator IPSC
     */
    fun calcularFatorIPSC(pontos: Float, tempo: Float): Float {
        return if (tempo > 0) pontos / tempo else 0f
    }

    /**
     * Calcula tempo total IDSC
     */
    fun calcularTempoTotalIDSC(tempo: Float, penalidades: Float): Float {
        return tempo + penalidades
    }

    // ===== DETERMINAÇÃO DE VENCEDOR =====

    /**
     * Determina vencedor em duelo IPSC
     */
    fun determinarVencedorIPSC(
        pontos1: Float, tempo1: Float,
        pontos2: Float, tempo2: Float
    ): Int {
        val fator1 = calcularFatorIPSC(pontos1, tempo1)
        val fator2 = calcularFatorIPSC(pontos2, tempo2)

        return when {
            fator1 > fator2 -> 1
            fator2 > fator1 -> 2
            else -> 0 // Empate (improvável mas possível)
        }
    }

    /**
     * Determina vencedor em duelo IDSC
     */
    fun determinarVencedorIDSC(
        tempo1: Float, penalidades1: Float,
        tempo2: Float, penalidades2: Float
    ): Int {
        val total1 = calcularTempoTotalIDSC(tempo1, penalidades1)
        val total2 = calcularTempoTotalIDSC(tempo2, penalidades2)

        return when {
            total1 < total2 -> 1
            total2 < total1 -> 2
            else -> 0 // Empate
        }
    }

    // ===== GERAÇÃO DE BRACKET =====

    /**
     * Gera estrutura de bracket para visualização
     */
    fun gerarEstruturaBracket(numeroParticipantes: Int): Map<String, List<Int>> {
        val estrutura = mutableMapOf<String, List<Int>>()

        // Primeira rodada
        val duelosPrimeiraRodada = calcularDuelosPorFase(numeroParticipantes, "PRIMEIRA_RODADA")
        estrutura["PRIMEIRA_RODADA"] = (1..duelosPrimeiraRodada).toList()

        // Repescagem se necessária
        if (precisaBye(numeroParticipantes)) {
            estrutura["REPESCAGEM"] = listOf(1)
        }

        // Fases subsequentes
        var participantesRestantes = if (precisaBye(numeroParticipantes)) {
            (numeroParticipantes + 1) / 2
        } else {
            numeroParticipantes / 2
        }

        val fases = listOf("QUARTAS", "SEMI", "FINAL")
        for (fase in fases) {
            if (participantesRestantes >= 2) {
                val duelos = participantesRestantes / 2
                if (duelos > 0) {
                    estrutura[fase] = (1..duelos).toList()
                }
                participantesRestantes = duelos
            }
        }

        return estrutura
    }

    // ===== PRÓXIMA FASE =====

    /**
     * Determina qual é a próxima fase
     */
    fun determinarProximaFase(faseAtual: String, numeroParticipantes: Int): String? {
        return when (faseAtual) {
            "PRIMEIRA_RODADA" -> {
                if (precisaBye(numeroParticipantes)) "REPESCAGEM" else determinarFasePorNumero(numeroParticipantes / 2)
            }
            "REPESCAGEM" -> determinarFasePorNumero((numeroParticipantes + 1) / 2)
            "QUARTAS" -> "SEMI"
            "SEMI" -> "FINAL"
            "FINAL" -> null // Torneio acabou
            else -> null
        }
    }

    /**
     * Determina fase baseada no número de participantes restantes
     */
    private fun determinarFasePorNumero(numero: Int): String {
        return when {
            numero > 8 -> "OITAVAS"
            numero > 4 -> "QUARTAS"
            numero > 2 -> "SEMI"
            numero == 2 -> "FINAL"
            else -> "FINAL"
        }
    }

    // ===== PROGRESSO DO TORNEIO =====

    /**
     * Calcula porcentagem de progresso do torneio
     */
    fun calcularProgressoTorneio(duelosFinalizados: Int, totalDuelos: Int): Int {
        return if (totalDuelos > 0) {
            (duelosFinalizados * 100) / totalDuelos
        } else 0
    }

    /**
     * Verifica se torneio está finalizado
     */
    fun torneioFinalizado(duelosFinalizados: Int, totalDuelos: Int): Boolean {
        return duelosFinalizados == totalDuelos && totalDuelos > 0
    }

    // ===== MENSAGENS E TEXTOS =====

    /**
     * Gera mensagem de criação de torneio
     */
    fun gerarMensagemCriacaoTorneio(nome: String, numeroParticipantes: Int, atletaByeNome: String?): String {
        val base = "Torneio '$nome' criado com sucesso!\n$numeroParticipantes atletas participando."

        return if (atletaByeNome != null) {
            "$base\n\n$atletaByeNome pegou BYE e aguardará o melhor perdedor!"
        } else {
            base
        }
    }

    /**
     * Gera mensagem de resultado de duelo
     */
    fun gerarMensagemResultado(
        vencedorNome: String,
        perdedorNome: String,
        modalidade: String,
        valor1: Float,
        valor2: Float
    ): String {
        val metrica = if (modalidade == "IPSC") "fator" else "tempo"
        return "$vencedorNome venceu $perdedorNome!\n($metrica: $valor1 vs $valor2)"
    }

    /**
     * Gera texto de estatísticas
     */
    fun gerarTextoEstatisticas(
        totalTorneios: Int,
        torneiosAtivos: Int,
        totalDuelos: Int,
        duelosFinalizados: Int
    ): String {
        return "Torneios: $totalTorneios total ($torneiosAtivos ativos)\n" +
                "Duelos: $duelosFinalizados/$totalDuelos finalizados"
    }
}