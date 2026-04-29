package com.exemplo.tiro_esportivo.utils

object Utils {

    fun formatarTempo(tempo: Double): String {
        return String.format("%.2fs", tempo)
    }

    fun formatarFator(fator: Double): String {
        return String.format("%.4f", fator)
    }

    fun validarCPF(cpf: String): Boolean {
        val cpfLimpo = cpf.replace(Regex("[^0-9]"), "")
        if (cpfLimpo.length != 11) return false

        // Verificar se todos os dígitos são iguais
        if (cpfLimpo.all { it == cpfLimpo[0] }) return false

        // Validar primeiro dígito verificador
        var soma = 0
        for (i in 0..8) {
            soma += cpfLimpo[i].toString().toInt() * (10 - i)
        }
        var resto = soma % 11
        val primeiroDigito = if (resto < 2) 0 else 11 - resto

        if (primeiroDigito != cpfLimpo[9].toString().toInt()) return false

        // Validar segundo dígito verificador
        soma = 0
        for (i in 0..9) {
            soma += cpfLimpo[i].toString().toInt() * (11 - i)
        }
        resto = soma % 11
        val segundoDigito = if (resto < 2) 0 else 11 - resto

        return segundoDigito == cpfLimpo[10].toString().toInt()
    }

    fun formatarCPF(cpf: String): String {
        val cpfLimpo = cpf.replace(Regex("[^0-9]"), "")
        if (cpfLimpo.length == 11) {
            return "${cpfLimpo.substring(0, 3)}.${cpfLimpo.substring(3, 6)}.${cpfLimpo.substring(6, 9)}-${cpfLimpo.substring(9, 11)}"
        }
        return cpf
    }

    fun formatarTelefone(telefone: String): String {
        val telefoneLimpo = telefone.replace(Regex("[^0-9]"), "")
        return when (telefoneLimpo.length) {
            10 -> "(${telefoneLimpo.substring(0, 2)}) ${telefoneLimpo.substring(2, 6)}-${telefoneLimpo.substring(6, 10)}"
            11 -> "(${telefoneLimpo.substring(0, 2)}) ${telefoneLimpo.substring(2, 7)}-${telefoneLimpo.substring(7, 11)}"
            else -> telefone
        }
    }
}