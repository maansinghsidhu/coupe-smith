package com.northfield.coupesmith.domain.export

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.coupesmith.domain.engine.BatchScalerEngine
import com.northfield.coupesmith.domain.engine.CocktailThermodynamicsEngine
import com.northfield.coupesmith.domain.model.CocktailSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object PdfMenuExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40f

    suspend fun exportMenuBooklet(
        context: Context,
        specs: List<CocktailSpec>,
        batchServings: Int = 8,
    ): File = withContext(Dispatchers.IO) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val outFile = File(exportDir, "coupesmith-bar-menu-prep.pdf")

        val document = PdfDocument()
        try {
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#181A1C")
                textSize = 20f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#9E3B33")
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#2A2A2A")
                textSize = 10f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }
            val rulePaint = Paint().apply {
                color = Color.parseColor("#CFC6B8")
                strokeWidth = 1f
            }

            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            var canvas: Canvas = page.canvas
            var y = drawHeader(canvas, titlePaint, subPaint, rulePaint, batchServings, pageNumber)

            specs.take(36).forEach { spec ->
                val thermo = CocktailThermodynamicsEngine.analyze(spec)
                val batch = BatchScalerEngine.scaleByServings(spec, batchServings)
                val blockHeight = 62f + (batch.lines.size * 13f)
                if (y + blockHeight > PAGE_HEIGHT - MARGIN) {
                    document.finishPage(page)
                    pageNumber += 1
                    page = document.startPage(
                        PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create(),
                    )
                    canvas = page.canvas
                    y = drawHeader(canvas, titlePaint, subPaint, rulePaint, batchServings, pageNumber)
                }

                canvas.drawText(
                    "${spec.name} [${spec.styleTag}]",
                    MARGIN,
                    y,
                    subPaint,
                )
                y += 14f
                canvas.drawText(
                    String.format(
                        Locale.US,
                        "Post %.1f%% ABV | Dil %.1f%% | %.1f Bx | %.2f%% TA | Batch(%dx): %.0f mL | $%.2f/pour",
                        thermo.postDilutionAbvPercent,
                        thermo.predictedDilutionPercent,
                        thermo.finalBrix,
                        thermo.finalAcidPercent,
                        batch.servings,
                        batch.totalBatchVolumeMl,
                        batch.costPerServeUsd,
                    ),
                    MARGIN,
                    y,
                    bodyPaint,
                )
                y += 13f
                batch.lines.forEach { line ->
                    canvas.drawText(
                        String.format(Locale.US, "  • %.0f mL %s", line.batchMl, line.name),
                        MARGIN,
                        y,
                        bodyPaint,
                    )
                    y += 12f
                }
                if (batch.preDilutionWaterMl > 0.0) {
                    canvas.drawText(
                        String.format(Locale.US, "  • %.0f mL Pre-Dilution Water", batch.preDilutionWaterMl),
                        MARGIN,
                        y,
                        bodyPaint,
                    )
                    y += 12f
                }
                canvas.drawLine(MARGIN, y + 4f, PAGE_WIDTH - MARGIN, y + 4f, rulePaint)
                y += 16f
            }

            document.finishPage(page)
            FileOutputStream(outFile).use { stream ->
                document.writeTo(stream)
            }
        } finally {
            document.close()
        }
        outFile
    }

    private fun drawHeader(
        canvas: Canvas,
        titlePaint: Paint,
        subPaint: Paint,
        rulePaint: Paint,
        batchServings: Int,
        pageNumber: Int,
    ): Float {
        canvas.drawText("COUPESMITH — BAR MENU & PREP BOOKLET", MARGIN, 48f, titlePaint)
        canvas.drawText(
            "Batch Prep Yield: ${batchServings}x Servings | Page $pageNumber",
            MARGIN,
            66f,
            subPaint,
        )
        canvas.drawLine(MARGIN, 74f, PAGE_WIDTH - MARGIN, 74f, rulePaint)
        return 94f
    }
}
