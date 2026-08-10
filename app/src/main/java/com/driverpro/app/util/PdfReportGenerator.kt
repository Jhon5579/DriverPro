package com.driverpro.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfReportGenerator {

fun sharePdf(
    context: Context,
    title: String,
    lines: List<String>
) {

    val document = PdfDocument()

    val pageWidth = 595
    val pageHeight = 842

    val margin = 42f
    val contentWidth = pageWidth - (margin * 2)

    /*
     * =====================================================
     * CORES
     * =====================================================
     */

    val darkColor = android.graphics.Color.rgb(
        30,
        30,
        35
    )

    val grayColor = android.graphics.Color.rgb(
        100,
        100,
        110
    )

    val lightGrayColor = android.graphics.Color.rgb(
        225,
        225,
        230
    )

    val greenColor = android.graphics.Color.rgb(
        25,
        150,
        90
    )

    /*
     * =====================================================
     * PAINTS
     * =====================================================
     */

    val titlePaint = Paint().apply {

        color = darkColor

        textSize = 24f

        typeface =
            Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )

        isAntiAlias = true
    }

    val reportTitlePaint = Paint().apply {

        color = darkColor

        textSize = 15f

        typeface =
            Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )

        isAntiAlias = true
    }

    val sectionPaint = Paint().apply {

        color = darkColor

        textSize = 13f

        typeface =
            Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )

        isAntiAlias = true
    }

    val textPaint = Paint().apply {

        color = darkColor

        textSize = 11f

        isAntiAlias = true
    }

    val boldPaint = Paint().apply {

        color = darkColor

        textSize = 11f

        typeface =
            Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )

        isAntiAlias = true
    }

    val smallPaint = Paint().apply {

        color = grayColor

        textSize = 9f

        isAntiAlias = true
    }

    val whitePaint = Paint().apply {

        color = android.graphics.Color.WHITE

        textSize = 11f

        typeface =
            Typeface.create(
                Typeface.DEFAULT,
                Typeface.BOLD
            )

        isAntiAlias = true
    }

    /*
     * =====================================================
     * CONTROLE DE PÁGINAS
     * =====================================================
     */

    var pageNumber = 1

    var page =
        document.startPage(
            PdfDocument.PageInfo.Builder(
                pageWidth,
                pageHeight,
                pageNumber
            ).create()
        )

    var canvas = page.canvas

    var y = margin

    /*
     * =====================================================
     * RODAPÉ
     * =====================================================
     */

    fun finishPage() {

        val footerY =
            pageHeight - 28f

        canvas.drawLine(
            margin,
            footerY - 12f,
            pageWidth - margin,
            footerY - 12f,
            Paint().apply {
                color = lightGrayColor
                strokeWidth = 1f
            }
        )

        canvas.drawText(
            "DriverPro",
            margin,
            footerY,
            smallPaint
        )

        val pageText =
            "Página $pageNumber"

        val pageWidthText =
            smallPaint.measureText(
                pageText
            )

        canvas.drawText(
            pageText,
            pageWidth - margin - pageWidthText,
            footerY,
            smallPaint
        )

        document.finishPage(
            page
        )
    }

    /*
     * =====================================================
     * NOVA PÁGINA
     * =====================================================
     */

    fun newPage() {

        finishPage()

        pageNumber++

        page =
            document.startPage(
                PdfDocument.PageInfo.Builder(
                    pageWidth,
                    pageHeight,
                    pageNumber
                ).create()
            )

        canvas =
            page.canvas

        y = margin
    }

    /*
     * =====================================================
     * QUEBRA DE TEXTO
     * =====================================================
     */

    fun drawWrappedText(
        text: String,
        paint: Paint,
        maxWidth: Float
    ) {

        val words =
            text.split(" ")

        var currentLine =
            ""

        words.forEach { word ->

            val testLine =
                if (currentLine.isEmpty()) {
                    word
                } else {
                    "$currentLine $word"
                }

            if (
                paint.measureText(
                    testLine
                ) > maxWidth
            ) {

                if (currentLine.isNotEmpty()) {

                    if (
                        y >
                        pageHeight - 65f
                    ) {
                        newPage()
                    }

                    canvas.drawText(
                        currentLine,
                        margin,
                        y,
                        paint
                    )

                    y +=
                        paint.textSize +
                                7f
                }

                currentLine =
                    word

            } else {

                currentLine =
                    testLine
            }
        }

        if (
            currentLine.isNotEmpty()
        ) {

            if (
                y >
                pageHeight - 65f
            ) {
                newPage()
            }

            canvas.drawText(
                currentLine,
                margin,
                y,
                paint
            )

            y +=
                paint.textSize +
                        7f
        }
    }

    /*
     * =====================================================
     * CABEÇALHO
     * =====================================================
     */

    canvas.drawText(
        "DRIVERPRO",
        margin,
        y + 4f,
        titlePaint
    )

    y += 32f

    drawWrappedText(
        title,
        reportTitlePaint,
        contentWidth
    )

    y += 5f

    val generatedDate =
        SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale("pt", "BR")
        ).format(
            Date()
        )

    canvas.drawText(
        "Relatório gerado em $generatedDate",
        margin,
        y,
        smallPaint
    )

    y += 18f

    /*
     * =====================================================
     * LINHA DO CABEÇALHO
     * =====================================================
     */

    canvas.drawLine(
        margin,
        y,
        pageWidth - margin,
        y,
        Paint().apply {
            color = lightGrayColor
            strokeWidth = 1.5f
        }
    )

    y += 25f

    /*
     * =====================================================
     * RESUMO
     * =====================================================
     */

    canvas.drawText(
        "RESUMO DO RELATÓRIO",
        margin,
        y,
        sectionPaint
    )

    y += 20f

    /*
     * =====================================================
     * PROCESSAMENTO DAS LINHAS
     * =====================================================
     */

    lines.forEach { originalLine ->

        val line =
            originalLine.trim()

        /*
         * Linha vazia
         */

        if (line.isEmpty()) {

            y += 9f

            return@forEach
        }

        /*
         * Títulos de seção
         */

        val isSection =
            line.endsWith(":") ||
                    line.startsWith("===") ||
                    line.startsWith("---")

        if (isSection) {

            if (
                y >
                pageHeight - 90f
            ) {
                newPage()
            }

            y += 6f

            canvas.drawText(
                line
                    .replace(
                        "=",
                        ""
                    )
                    .replace(
                        "-",
                        ""
                    )
                    .trim(),
                margin,
                y,
                sectionPaint
            )

            y += 18f

            canvas.drawLine(
                margin,
                y,
                pageWidth - margin,
                y,
                Paint().apply {
                    color =
                        lightGrayColor
                    strokeWidth = 1f
                }
            )

            y += 12f

            return@forEach
        }

        /*
         * Linhas com valor
         */

        val separatorIndex =
            line.indexOf(":")

        if (
            separatorIndex > 0 &&
            separatorIndex < line.length - 1
        ) {

            val label =
                line.substring(
                    0,
                    separatorIndex + 1
                )

            val value =
                line.substring(
                    separatorIndex + 1
                ).trim()

            if (
                y >
                pageHeight - 65f
            ) {
                newPage()
            }

            canvas.drawText(
                label,
                margin,
                y,
                textPaint
            )

            val valueWidth =
                boldPaint.measureText(
                    value
                )

            canvas.drawText(
                value,
                pageWidth -
                        margin -
                        valueWidth,
                y,
                boldPaint
            )

            y += 21f

        } else {

            /*
             * Texto normal
             */

            drawWrappedText(
                line,
                textPaint,
                contentWidth
            )

            y += 2f
        }
    }

    /*
     * =====================================================
     * RODAPÉ FINAL
     * =====================================================
     */

    if (
        y >
        pageHeight - 100f
    ) {
        newPage()
    }

    y += 15f

    canvas.drawLine(
        margin,
        y,
        pageWidth - margin,
        y,
        Paint().apply {
            color = lightGrayColor
            strokeWidth = 1f
        }
    )

    y += 22f

    canvas.drawText(
        "Relatório gerado pelo DriverPro",
        margin,
        y,
        smallPaint
    )

    finishPage()

    /*
     * =====================================================
     * SALVAR PDF
     * =====================================================
     */

    val directory =
        File(
            context.cacheDir,
            "reports"
        )

    if (!directory.exists()) {
        directory.mkdirs()
    }

    val safeName =
        title
            .replace(
                Regex(
                    "[^A-Za-z0-9À-ÿ ]"
                ),
                ""
            )
            .trim()
            .replace(
                " ",
                "_"
            )

    val file =
        File(
            directory,
            "${safeName}_${System.currentTimeMillis()}.pdf"
        )

    FileOutputStream(
        file
    ).use { output ->

        document.writeTo(
            output
        )
    }

    document.close()

    /*
     * =====================================================
     * COMPARTILHAR
     * =====================================================
     */

    val uri =
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

    val intent =
        Intent(
            Intent.ACTION_SEND
        ).apply {

            type =
                "application/pdf"

            putExtra(
                Intent.EXTRA_STREAM,
                uri
            )

            putExtra(
                Intent.EXTRA_SUBJECT,
                title
            )

            putExtra(
                Intent.EXTRA_TEXT,
                "Relatório gerado pelo DriverPro."
            )

            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

    context.startActivity(
        Intent.createChooser(
            intent,
            "Compartilhar relatório PDF"
        )
    )
}

}