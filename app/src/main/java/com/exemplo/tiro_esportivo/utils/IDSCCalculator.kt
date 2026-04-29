package com.exemplo.tiro_esportivo.utils

object IDSCCalculator {

    /**
     * Calcula as penalidades segundo o regulamento IDSC
     */
    fun calcularPenalidades(
        zona0: Int,           // +0 segundos cada
        zona2: Int,           // +2 segundos cada
        zona5: Int,           // +5 segundos cada
        misses: Int,          // +10 segundos cada
        eps: Int,             // +4 segundos cada (Erro Procedimento)
        refens: Int,          // +10 segundos cada (refÃ©m atingido)
        antidesportiva: Int,  // +25 segundos cada
        tempoExcedido: Double // Tempo excedido no primeiro disparo
    ): Double {
        return (zona2 * 2.0) +           // Zona 2: +2s cada
                (zona5 * 5.0) +           // Zona 5: +5s cada
                (misses * 10.0) +         // Miss: +10s cada
                (eps * 4.0) +             // EP: +4s cada
                (refens * 10.0) +         // RefÃ©m: +10s cada
                (antidesportiva * 25.0) + // Antidesportiva: +25s cada
                tempoExcedido             // Tempo excedido
        // Nota: Zona 0 nÃ£o adiciona penalidade (+0s)
    }

    /**
     * Calcula o tempo final (menor tempo vence no IDSC)
     */
    fun calcularTempoFinal(tempoBase: Double, penalidades: Double): Double {
        return tempoBase + penalidades
    }

    /**
     * Formatar tempo para exibiÃ§Ã£o
     */
    fun formatarTempo(tempo: Double): String {
        return String.format("%.2f s", tempo)
    }

    /**
     * Validar divisÃ£o baseada no calibre
     */
    fun validarDivisao(calibre: String, divisao: String): Boolean {
        return when (divisao.uppercase()) {
            "HARD PISTOL" -> {
                calibre.contains("9MM", true) ||
                        calibre.contains("9X19", true) ||
                        calibre.contains(".40", true) ||
                        calibre.contains(".45", true) ||
                        calibre.contains("38 SUPER", true)
            }
            "SOFT PISTOL" -> {
                calibre.contains(".380", true) ||
                        calibre.contains("7.65", true) ||
                        calibre.contains("32", true)
            }
            "HARD REVOLVER" -> {
                calibre.contains(".38", true) ||
                        calibre.contains(".357", true) ||
                        calibre.contains(".44", true)
            }
            "SOFT REVOLVER" -> {
                calibre.contains(".32", true) ||
                        calibre.contains(".22", true)
            }
            "MINI PISTOL", "MINI REVOLVER" -> true // Aceita qualquer calibre
            else -> true
        }
    }

    /**
     * Obter fatores mÃ­nimos por divisÃ£o (conforme regulamento)
     */
    fun obterFatorMinimo(divisao: String): Int {
        return when (divisao.uppercase()) {
            "HARD PISTOL" -> 125000
            "SOFT PISTOL" -> 90000
            "HARD REVOLVER" -> 105000
            "SOFT REVOLVER" -> 45000
            "MINI PISTOL" -> 45000
            "MINI REVOLVER" -> 45000  // Depende do calibre
            else -> 45000
        }
    }

    /**
     * Obter todas as divisÃµes IDSC disponÃ­veis
     */
    fun obterDivisoesIDSC(): List<String> {
        return listOf(
            "Hard Pistol",
            "Soft Pistol",
            "Mini Pistol",
            "Hard Revolver",
            "Soft Revolver",
            "Mini Revolver"
        )
    }

    /**
     * Validar medidas da caixa (apenas para Hard e Soft Pistol)
     */
    fun validarCaixa(divisao: String): String {
        return when (divisao.uppercase()) {
            "HARD PISTOL", "SOFT PISTOL" ->
                "9\" x 6 1/4\" x 2\" (22,86 x 15,24 x 5,08 cm)"
            else -> "Sem restriÃ§Ã£o de caixa"
        }
    }

    /**
     * Obter comprimento mÃ¡ximo do cano por divisÃ£o
     */
    fun obterComprimentoMaximoCano(divisao: String): String {
        return when (divisao.uppercase()) {
            "HARD PISTOL", "SOFT PISTOL" -> "5,5\""
            "MINI PISTOL" -> "2,5\" (6,35 cm)"
            "HARD REVOLVER", "SOFT REVOLVER" -> "6,0\""
            "MINI REVOLVER" -> "Comprimento total: 6,7\" (17,02 cm)"
            else -> "Consultar regulamento"
        }
    }
}