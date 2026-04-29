package com.exemplo.tiro_esportivo.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.exemplo.tiro_esportivo.database.entities.Pontuacao
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object PdfGenerator {

    fun gerarRelatorioRanking(
        context: Context,
        ranking: List<Pontuacao>,
        atletasNomes: Map<Long, String>,
        nomeCompeticao: String
    ): File? {

        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4
            val page = pdfDocument.startPage(pageInfo)

            // CORREÃ‡ÃƒO: Mudar de 'val' para 'var'
            var canvas = page.canvas

            // Configurar paints
            val paintTitle = Paint().apply {
                color = Color.BLACK
                textSize = 24f
                isFakeBoldText = true
                textAlign = Paint.Align.CENTER
            }

            val paintSubtitle = Paint().apply {
                color = Color.GRAY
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

            var y = 80f

            // TÃ­tulo
            canvas.drawText("RANKING IPSC", 297f, y, paintTitle)
            y += 30f

            canvas.drawText(nomeCompeticao, 297f, y, paintSubtitle)
            y += 20f

            val dataAtual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            canvas.drawText("Gerado em: $dataAtual", 297f, y, paintSubtitle)
            y += 40f

            // CabeÃ§alho da tabela
            canvas.drawText("Pos.", 50f, y, paintHeader)
            canvas.drawText("Nome", 100f, y, paintHeader)
            canvas.drawText("Modalidade", 250f, y, paintHeader)
            canvas.drawText("Pontos", 350f, y, paintHeader)
            canvas.drawText("Tempo", 420f, y, paintHeader)
            canvas.drawText("Fator", 480f, y, paintHeader)

            y += 20f
            canvas.drawLine(50f, y, 545f, y, paintLine)
            y += 15f

            // Dados do ranking
            ranking.forEachIndexed { index, pontuacao ->
                val posicao = when (index) {
                    0 -> "ðŸ¥‡ 1Âº"
                    1 -> "ðŸ¥ˆ 2Âº"
                    2 -> "ðŸ¥‰ 3Âº"
                    else -> "${index + 1}Âº"
                }

                val nomeAtleta = atletasNomes[pontuacao.atletaId] ?: "Atleta ${pontuacao.atletaId}"

                canvas.drawText(posicao, 50f, y, paintText)
                canvas.drawText(nomeAtleta, 100f, y, paintText)
                canvas.drawText(pontuacao.modalidade, 250f, y, paintText)
                canvas.drawText("${pontuacao.pontosTotais}", 350f, y, paintText)
                canvas.drawText(Utils.formatarTempo(pontuacao.tempo), 420f, y, paintText)
                canvas.drawText(Utils.formatarFator(pontuacao.fator), 480f, y, paintText)

                y += 25f

                // Quebra de pÃ¡gina se necessÃ¡rio
                if (y > 750f && index < ranking.size - 1) {
                    pdfDocument.finishPage(page)
                    val newPage = pdfDocument.startPage(pageInfo)
                    canvas = newPage.canvas  // Agora funciona porque canvas Ã© 'var'
                    y = 80f
                }
            }

            // RodapÃ©
            y += 20f
            canvas.drawLine(50f, y, 545f, y, paintLine)
            y += 20f

            val totalParticipantes = "Total de participantes: ${ranking.size}"
            canvas.drawText(totalParticipantes, 297f, y, paintSubtitle)

            pdfDocument.finishPage(page)

            // Salvar arquivo
            val fileName = "ranking_${nomeCompeticao.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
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