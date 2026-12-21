package com.gulab.workerbook.pdf

import android.content.ContentValues
import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.gulab.workerbook.data.HisabSummary
import com.gulab.workerbook.data.Worker
import com.gulab.workerbook.data.WorkerBookCalculations
import com.gulab.workerbook.data.WorkerBookData
import com.gulab.workerbook.util.DateUtils
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 32f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2

    private val colorNavy = Color.parseColor("#1A3A7A")
    private val colorNavyDark = Color.parseColor("#102A5E")
    private val colorText = Color.parseColor("#1F2937")
    private val colorMuted = Color.parseColor("#6B7280")
    private val colorBorder = Color.parseColor("#E5E7EB")
    private val colorLightBg = Color.parseColor("#F4F6F9")
    private val colorBlueLight = Color.parseColor("#EFF6FF")
    private val colorRed = Color.parseColor("#DC2626")
    private val colorGreen = Color.parseColor("#16A34A")
    private val colorAmber = Color.parseColor("#B45309")

    data class PdfResult(
        val cacheFile: File,
        val displayName: String,
        val savedLocationMessage: String? = null
    )

    fun generateMonthlyHisabPdf(
        context: Context,
        data: WorkerBookData,
        monthFilter: String,
        monthLabel: String,
        saveToDownloads: Boolean
    ): PdfResult {
        val summary = WorkerBookCalculations.calculateHisabSummary(data, monthFilter)
        val safeMonth = DateUtils.sanitizeFilenamePart(monthFilter)
        val fileName = "SnSharmaHajriBook_Hisab_$safeMonth.pdf"

        val document = PdfDocument()
        try {
            drawMonthlyHisabPages(document, summary, monthLabel)
            val cacheFile = writeDocumentToCache(context, document, fileName)
            val savedMsg = if (saveToDownloads) saveCacheFileToDownloads(context, cacheFile, fileName) else null
            return PdfResult(cacheFile = cacheFile, displayName = fileName, savedLocationMessage = savedMsg)
        } finally {
            document.close()
        }
    }

    fun generateWorkerDetailPdf(
        context: Context,
        data: WorkerBookData,
        worker: Worker,
        monthFilter: String,
        monthLabel: String,
        saveToDownloads: Boolean
    ): PdfResult {
        val summary = WorkerBookCalculations.calculateWorkerPeriodSummary(data, worker, monthFilter)
        val entries = WorkerBookCalculations.getWorkerDailyEntries(data, worker, monthFilter)
        val safeName = DateUtils.sanitizeFilenamePart(worker.name)
        val safeMonth = DateUtils.sanitizeFilenamePart(monthFilter)
        val fileName = "SnSharmaHajriBook_${safeName}_$safeMonth.pdf"

        val document = PdfDocument()
        try {
            drawWorkerDetailPages(document, worker, summary.totalHajri, summary.totalEarned, summary.totalAdvance, summary.netBaki, entries, monthLabel)
            val cacheFile = writeDocumentToCache(context, document, fileName)
            val savedMsg = if (saveToDownloads) saveCacheFileToDownloads(context, cacheFile, fileName) else null
            return PdfResult(cacheFile = cacheFile, displayName = fileName, savedLocationMessage = savedMsg)
        } finally {
            document.close()
        }
    }

    private fun drawMonthlyHisabPages(
        document: PdfDocument,
        summary: HisabSummary,
        monthLabel: String
    ) {
        val colX = floatArrayOf(
            MARGIN,          // #
            MARGIN + 26f,    // Worker Name
            MARGIN + 180f,   // Rate
            MARGIN + 240f,   // Hajri
            MARGIN + 305f,   // Earned
            MARGIN + 382f,   // Advance
            MARGIN + 455f    // Baki
        )
        val headers = arrayOf("#", "Worker Name", "Rate", "Hajri", "Earned", "Advance", "Baki")
        val maxY = PAGE_HEIGHT - 56f

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = drawHeader(canvas, "Sn Sharma Hajri Book", "Monthly Worker Hisab Report  |  $monthLabel")

        y = drawSummaryCards(
            canvas = canvas,
            topY = y,
            items = listOf(
                Triple("TOTAL HAJRI", WorkerBookCalculations.formatHajri(summary.totalHajri), colorAmber),
                Triple("TOTAL EARNED", "₹${summary.totalEarned}", colorNavy),
                Triple("TOTAL ADVANCE", "₹${summary.totalAdvance}", colorRed),
                Triple("NET BAKI", "₹${summary.netBaki}", if (summary.netBaki >= 0) colorGreen else colorRed)
            )
        )

        y = drawTableHeader(canvas, y, colX, headers)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 10f
            color = colorText
        }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 10f
            color = colorText
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val rowBgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorBorder
            strokeWidth = 0.8f
        }

        val rowHeight = 24f

        if (summary.rows.isEmpty()) {
            textPaint.color = colorMuted
            canvas.drawText("No workers added yet.", MARGIN + 10f, y + 18f, textPaint)
            y += 28f
        } else {
            summary.rows.forEachIndexed { idx, row ->
                if (y + rowHeight > maxY) {
                    drawFooter(canvas, pageNum)
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = drawContinuationHeader(canvas, "Sn Sharma Hajri Book - Hisab ($monthLabel)")
                    y = drawTableHeader(canvas, y, colX, headers)
                }

                if (idx % 2 == 1) {
                    rowBgPaint.color = colorLightBg
                    canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + rowHeight, rowBgPaint)
                }

                val baseline = y + 16f
                textPaint.color = colorMuted
                canvas.drawText("${idx + 1}", colX[0] + 6f, baseline, textPaint)

                boldPaint.color = colorText
                canvas.drawText(truncateText(row.worker.name, 22), colX[1], baseline, boldPaint)

                textPaint.color = colorText
                canvas.drawText("₹${row.worker.rate}", colX[2], baseline, textPaint)
                canvas.drawText(WorkerBookCalculations.formatHajri(row.totalHajri), colX[3], baseline, textPaint)
                canvas.drawText("₹${row.totalEarned}", colX[4], baseline, textPaint)

                textPaint.color = if (row.totalAdvance > 0) colorRed else colorMuted
                canvas.drawText("₹${row.totalAdvance}", colX[5], baseline, textPaint)

                boldPaint.color = if (row.netBaki >= 0) colorNavyDark else colorRed
                canvas.drawText("₹${row.netBaki}", colX[6], baseline, boldPaint)

                y += rowHeight
                canvas.drawLine(MARGIN, y, MARGIN + CONTENT_WIDTH, y, linePaint)
            }

            // Grand total row
            if (y + 28f > maxY) {
                drawFooter(canvas, pageNum)
                document.finishPage(page)
                pageNum++
                page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = drawContinuationHeader(canvas, "Sn Sharma Hajri Book - Hisab ($monthLabel)")
            }

            rowBgPaint.color = colorBlueLight
            canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + 26f, rowBgPaint)
            boldPaint.color = colorNavyDark
            val totalBaseline = y + 17f
            canvas.drawText("TOTAL", colX[1], totalBaseline, boldPaint)
            canvas.drawText(WorkerBookCalculations.formatHajri(summary.totalHajri), colX[3], totalBaseline, boldPaint)
            canvas.drawText("₹${summary.totalEarned}", colX[4], totalBaseline, boldPaint)
            boldPaint.color = colorRed
            canvas.drawText("₹${summary.totalAdvance}", colX[5], totalBaseline, boldPaint)
            boldPaint.color = if (summary.netBaki >= 0) colorGreen else colorRed
            canvas.drawText("₹${summary.netBaki}", colX[6], totalBaseline, boldPaint)
            y += 26f
            canvas.drawLine(MARGIN, y, MARGIN + CONTENT_WIDTH, y, linePaint)
        }

        drawFooter(canvas, pageNum)
        document.finishPage(page)
    }

    private fun drawWorkerDetailPages(
        document: PdfDocument,
        worker: Worker,
        totalHajri: Double,
        totalEarned: Int,
        totalAdvance: Int,
        netBaki: Int,
        entries: List<com.gulab.workerbook.data.WorkerDailyEntry>,
        monthLabel: String
    ) {
        val colX = floatArrayOf(
            MARGIN,          // Date
            MARGIN + 88f,    // Hajri
            MARGIN + 145f,   // Earned
            MARGIN + 225f,   // Advance
            MARGIN + 300f    // Note
        )
        val headers = arrayOf("Date", "Hajri", "Earned", "Advance", "Work Note")
        val maxY = PAGE_HEIGHT - 56f

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        val subtitle = buildString {
            append("Worker: ${worker.name}  |  Rate: ₹${worker.rate}/hajri")
            if (worker.phone.isNotBlank()) append("  |  Ph: ${worker.phone}")
            append("  |  $monthLabel")
        }
        var y = drawHeader(canvas, "Sn Sharma Hajri Book", subtitle)

        y = drawSummaryCards(
            canvas = canvas,
            topY = y,
            items = listOf(
                Triple("TOTAL HAJRI", WorkerBookCalculations.formatHajri(totalHajri), colorAmber),
                Triple("TOTAL EARNED", "₹$totalEarned", colorNavy),
                Triple("TOTAL ADVANCE", "₹$totalAdvance", colorRed),
                Triple("NET BAKI", "₹$netBaki", if (netBaki >= 0) colorGreen else colorRed)
            )
        )

        y = drawTableHeader(canvas, y, colX, headers)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9.5f
            color = colorText
        }
        val rowBgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorBorder
            strokeWidth = 0.8f
        }
        val rowHeight = 22f

        if (entries.isEmpty()) {
            textPaint.color = colorMuted
            canvas.drawText("No attendance or advance entries for this period.", MARGIN + 8f, y + 18f, textPaint)
        } else {
            entries.forEachIndexed { idx, entry ->
                if (y + rowHeight > maxY) {
                    drawFooter(canvas, pageNum)
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = drawContinuationHeader(canvas, "${worker.name} - Daily Hisab ($monthLabel)")
                    y = drawTableHeader(canvas, y, colX, headers)
                }

                if (idx % 2 == 1) {
                    rowBgPaint.color = colorLightBg
                    canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + rowHeight, rowBgPaint)
                }

                val baseline = y + 15f
                textPaint.color = colorText
                canvas.drawText(entry.date, colX[0] + 6f, baseline, textPaint)
                canvas.drawText(WorkerBookCalculations.formatHajri(entry.hajri), colX[1], baseline, textPaint)
                canvas.drawText("₹${entry.earned}", colX[2], baseline, textPaint)
                textPaint.color = if (entry.advance > 0) colorRed else colorMuted
                canvas.drawText("₹${entry.advance}", colX[3], baseline, textPaint)
                textPaint.color = colorMuted
                canvas.drawText(truncateText(entry.note.ifBlank { "-" }, 36), colX[4], baseline, textPaint)

                y += rowHeight
                canvas.drawLine(MARGIN, y, MARGIN + CONTENT_WIDTH, y, linePaint)
            }
        }

        drawFooter(canvas, pageNum)
        document.finishPage(page)
    }

    private fun drawHeader(canvas: android.graphics.Canvas, title: String, subtitle: String): Float {
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorNavy }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorGreen }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 78f, bannerPaint)
        canvas.drawRect(0f, 78f, PAGE_WIDTH.toFloat(), 82f, accentPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 10.5f
        }
        canvas.drawText(title, MARGIN, 38f, titlePaint)
        canvas.drawText(truncateText(subtitle, 88), MARGIN, 60f, subtitlePaint)
        return 100f
    }

    private fun drawContinuationHeader(canvas: android.graphics.Canvas, text: String): Float {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorNavyDark
            textSize = 12f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(text, MARGIN, 38f, paint)
        return 54f
    }

    private fun drawSummaryCards(
        canvas: android.graphics.Canvas,
        topY: Float,
        items: List<Triple<String, String, Int>>
    ): Float {
        val gap = 8f
        val cardWidth = (CONTENT_WIDTH - gap * (items.size - 1)) / items.size
        val cardHeight = 52f

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorLightBg }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorBorder
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorMuted
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        items.forEachIndexed { index, (label, value, color) ->
            val left = MARGIN + index * (cardWidth + gap)
            val rect = RectF(left, topY, left + cardWidth, topY + cardHeight)
            canvas.drawRoundRect(rect, 6f, 6f, bgPaint)
            canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
            val centerX = left + cardWidth / 2f
            canvas.drawText(label, centerX, topY + 19f, labelPaint)
            valuePaint.color = color
            canvas.drawText(value, centerX, topY + 40f, valuePaint)
        }

        return topY + cardHeight + 18f
    }

    private fun drawTableHeader(
        canvas: android.graphics.Canvas,
        topY: Float,
        colX: FloatArray,
        headers: Array<String>
    ): Float {
        val height = 24f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorNavy }
        canvas.drawRect(MARGIN, topY, MARGIN + CONTENT_WIDTH, topY + height, bgPaint)
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        headers.forEachIndexed { index, title ->
            val offset = if (index == 0) 6f else 0f
            canvas.drawText(title, colX[index] + offset, topY + 16f, headerPaint)
        }
        return topY + height
    }

    private fun drawFooter(canvas: android.graphics.Canvas, pageNum: Int) {
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorBorder
            strokeWidth = 0.8f
        }
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 40f, MARGIN + CONTENT_WIDTH, PAGE_HEIGHT - 40f, linePaint)
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorMuted
            textSize = 8.5f
        }
        canvas.drawText("Generated by Sn Sharma Hajri Book • ${DateUtils.timestampForFooter()}", MARGIN, PAGE_HEIGHT - 24f, footerPaint)
        footerPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Page $pageNum", PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 24f, footerPaint)
    }

    private fun writeDocumentToCache(context: Context, document: PdfDocument, fileName: String): File {
        val dir = File(context.cacheDir, "pdfs").apply {
            if (!exists()) mkdirs()
        }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            document.writeTo(out)
        }
        return file
    }

    private fun saveCacheFileToDownloads(context: Context, source: File, fileName: String): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SnSharmaHajriBook")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Downloads folder access failed.")
            resolver.openOutputStream(uri)?.use { out ->
                source.inputStream().use { input -> input.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            "Downloads/SnSharmaHajriBook/$fileName"
        } else {
            val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                ?: File(context.filesDir, "downloads")
            if (!downloadsDir.exists()) downloadsDir.mkdirs()
            val target = File(downloadsDir, fileName)
            source.copyTo(target, overwrite = true)
            target.absolutePath
        }
    }

    private fun truncateText(text: String, maxChars: Int): String {
        return if (text.length > maxChars) text.substring(0, maxChars - 1) + "…" else text
    }
}
