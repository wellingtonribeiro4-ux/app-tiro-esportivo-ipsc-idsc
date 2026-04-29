package com.exemplo.tiro_esportivo.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.exemplo.tiro_esportivo.database.entities.PontuacaoIDSC
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfGeneratorIDSC {

    fun gerarRelatorioRanking(
        context: Context,
        ranking: List<PontuacaoIDSC>,
        atletasNomes: Map<Long, String>,
        nomeCompeticao: String
    ): File? {

        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
            val page = pdfDocument.startPage(pageInfo)

            var canvas = page.canvas

            // Configurar paints
            val paintTitle = Paint().apply {
                color = Color.rgb(213, 67, 21) // Cor secundária IDSC
                textSize = 28f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }

            val paintSubtitle = Paint().apply {
                color = Color.rgb(117, 117, 117)
                textSize = 16f
                textAlign = Paint.Align.CENTER
            }

            val paintHeader = Paint().apply {
                color = Color.BLACK
                textSize = 14f
                isFakeBoldText = true
            }

            val paintText = Paint().apply {
                color = Color.BLACK
                textSize = 12f
            }

            val paintLine = Paint().apply {
                color = Color.GRAY
                strokeWidth = 1f
            }

            val paintGold = Paint().apply {
                color = Color.rgb(255, 215, 0)
                textSize = 12f
                isFakeBoldText = true
            }

            val paintSilver = Paint().apply {
                color = Color.rgb(192, 192, 192)
                textSize = 12f
                isFakeBoldText = true
            }

            val paintBronze = Paint().apply {
                color = Color.rgb(205, 127, 50)
                textSize = 12f
                isFakeBoldText = true
            }

            var y = 80f

            // Título
            canvas.drawText("🏹 RANKING IDSC", 297f, y, paintTitle)
            y += 35f

            canvas.drawText(nomeCompeticao, 297f, y, paintSubtitle)
            y += 25f

            val dataAtual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText("Gerado em: $dataAtual", 297f, y, paintSubtitle)
            y += 20f

            // Subtítulo explicativo
            canvas.drawText("Sistema IDSC - MENOR TEMPO VENCE", 297f, y, paintSubtitle)
            y += 50f

            // Cabeçalho da tabela
            canvas.drawText("Pos.", 50f, y, paintHeader)
            canvas.drawText("Nome", 100f, y, paintHeader)
            canvas.drawText("Pista", 220f, y, paintHeader)
            canvas.drawText("T.Base", 300f, y, paintHeader)
            canvas.drawText("Penalid.", 360f, y, paintHeader)
            canvas.drawText("T.Final", 430f, y, paintHeader)
            canvas.drawText("Status", 500f, y, paintHeader)

            y += 20f
            canvas.drawLine(50f, y, 545f, y, paintLine)
            y += 15f

            // Dados do ranking
            ranking.forEachIndexed { index, pontuacao ->
                val posicao = when (index) {
                    0 -> "🥇 1º"
                    1 -> "🥈 2º"
                    2 -> "🥉 3º"
                    else -> "${index + 1}º"
                }

                val nomeAtleta = atletasNomes[pontuacao.atletaId] ?: "Atleta ${pontuacao.atletaId}"

                // Selecionar cor baseada na posição
                val paintPosition = when (index) {
                    0 -> paintGold
                    1 -> paintSilver
                    2 -> paintBronze
                    else -> paintText
                }

                canvas.drawText(posicao, 50f, y, paintPosition)
                canvas.drawText(nomeAtleta, 100f, y, paintText)
                canvas.drawText(pontuacao.pista, 220f, y, paintText)
                canvas.drawText(String.format("%.2fs", pontuacao.tempoBase), 300f, y, paintText)
                canvas.drawText(String.format("+%.2fs", pontuacao.penalidades), 360f, y, paintText)
                canvas.drawText(String.format("%.2fs", pontuacao.tempoFinal), 430f, y, paintText)

                // Status baseado no tempo
                val status = when {
                    pontuacao.tempoFinal <= 15.0 -> "Excelente"
                    pontuacao.tempoFinal <= 25.0 -> "Bom"
                    pontuacao.tempoFinal <= 35.0 -> "Regular"
                    else -> "Treinar"
                }
                canvas.drawText(status, 500f, y, paintText)

                y += 25f

                // Quebra de página se necessário
                if (y > 750f && index < ranking.size - 1) {
                    pdfDocument.finishPage(page)
                    val newPage = pdfDocument.startPage(pageInfo)
                    canvas = newPage.canvas
                    y = 80f
                }
            }

            // Rodapé
            y += 20f
            canvas.drawLine(50f, y, 545f, y, paintLine)
            y += 20f

            val totalParticipantes = "Total de participantes: ${ranking.size}"
            canvas.drawText(totalParticipantes, 297f, y, paintSubtitle)
            y += 20f

            // Estatísticas adicionais
            if (ranking.isNotEmpty()) {
                val melhorTempo = ranking.minByOrNull { it.tempoFinal }
                val piorTempo = ranking.maxByOrNull { it.tempoFinal }
                val tempoMedio = ranking.map { it.tempoFinal }.average()

                melhorTempo?.let {
                    canvas.drawText("Melhor tempo: ${String.format("%.2fs", it.tempoFinal)} - ${atletasNomes[it.atletaId]}", 297f, y, paintSubtitle)
                    y += 15f
                }

                canvas.drawText("Tempo médio: ${String.format("%.2fs", tempoMedio)}", 297f, y, paintSubtitle)
                y += 15f

                piorTempo?.let {
                    canvas.drawText("Maior tempo: ${String.format("%.2fs", it.tempoFinal)} - ${atletasNomes[it.atletaId]}", 297f, y, paintSubtitle)
                    y += 20f
                }
            }

            // Informações sobre o sistema IDSC
            canvas.drawText("Sistema IDSC: Tempo base + penalidades em segundos", 297f, y, paintSubtitle)
            y += 15f
            canvas.drawText("Zonas: Z0(+0s), Z2(+2s), Z5(+5s) | Miss(+10s), EP(+4s), Refém(+10s)", 297f, y, paintSubtitle)

            pdfDocument.finishPage(page)

            // Salvar arquivo
            val fileName = "ranking_idsc_${nomeCompeticao.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
            val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

            val fileOutputStream = FileOutputStream(file)
            pdfDocument.writeTo(fileOutputStream)
            fileOutputStream.close()
            pdfDocument.close()

            return file

        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }
}