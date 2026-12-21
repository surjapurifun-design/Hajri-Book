package com.gulab.workerbook.pdf

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.gulab.workerbook.R
import com.gulab.workerbook.data.HisabSummary
import com.gulab.workerbook.data.Worker
import com.gulab.workerbook.data.WorkerBookCalculations
import com.gulab.workerbook.data.WorkerBookData
import com.gulab.workerbook.data.WorkerDailyEntry
import com.gulab.workerbook.util.DateUtils
import java.io.File
import java.io.FileOutputStream

object PdfReportGenerator {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val OUTER_PAD = 18f
    private const val INNER_PAD = 22f
    private const val MARGIN = 32f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2

    private val colorNavy = Color.parseColor("#1A3A7A")
    private val colorNavyDark = Color.parseColor("#102A5E")
    private val colorGold = Color.parseColor("#F59E0B")
    private val colorText = Color.parseColor("#1F2937")
    private val colorMuted = Color.parseColor("#64748B")
    private val colorGrid = Color.parseColor("#64748B")
    private val colorGridHeader = Color.parseColor("#1E293B")
    private val colorLightBg = Color.parseColor("#F8FAFC")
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
        val fileName = "SnSharmaHisabBook_Hisab_$safeMonth.pdf"
        val logo = loadAppLogo(context)

        val document = PdfDocument()
        try {
            drawMonthlyHisabPages(document, logo, summary, monthLabel)
            val cacheFile = writeDocumentToCache(context, document, fileName)
            val savedMsg = if (saveToDownloads) saveCacheFileToDownloads(context, cacheFile, fileName) else null
            return PdfResult(cacheFile = cacheFile, displayName = fileName, savedLocationMessage = savedMsg)
        } finally {
            document.close()
            logo?.recycle()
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
        val fileName = "SnSharmaHisabBook_${safeName}_$safeMonth.pdf"
        val logo = loadAppLogo(context)

        val document = PdfDocument()
        try {
            drawWorkerDetailPages(
                document = document,
                logo = logo,
                worker = worker,
                totalHajri = summary.totalHajri,
                totalEarned = summary.totalEarned,
                totalAdvance = summary.totalAdvance,
                netBaki = summary.netBaki,
                entries = entries,
                monthLabel = monthLabel
            )
            val cacheFile = writeDocumentToCache(context, document, fileName)
            val savedMsg = if (saveToDownloads) saveCacheFileToDownloads(context, cacheFile, fileName) else null
            return PdfResult(cacheFile = cacheFile, displayName = fileName, savedLocationMessage = savedMsg)
        } finally {
            document.close()
            logo?.recycle()
        }
    }

    private fun loadAppLogo(context: Context): Bitmap? {
        return try {
            BitmapFactory.decodeResource(context.resources, R.drawable.app_logo)
        } catch (_: Exception) {
            null
        }
    }

    private fun drawOuterPageFrame(canvas: Canvas) {
        val outerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorNavy
            style = Paint.Style.STROKE
            strokeWidth = 1.6f
        }
        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGrid
            style = Paint.Style.STROKE
            strokeWidth = 0.6f
        }
        canvas.drawRect(OUTER_PAD, OUTER_PAD, PAGE_WIDTH - OUTER_PAD, PAGE_HEIGHT - OUTER_PAD, outerPaint)
        canvas.drawRect(INNER_PAD, INNER_PAD, PAGE_WIDTH - INNER_PAD, PAGE_HEIGHT - INNER_PAD, innerPaint)
    }

    private fun drawMonthlyHisabPages(
        document: PdfDocument,
        logo: Bitmap?,
        summary: HisabSummary,
        monthLabel: String
    ) {
        // Column boundary X positions (length = columns + 1) for full Excel vertical gridlines
        val colBounds = floatArrayOf(
            MARGIN,          // 0: #
            MARGIN + 28f,    // 1: Worker Name
            MARGIN + 184f,   // 2: Rate
            MARGIN + 246f,   // 3: Total Hajri
            MARGIN + 312f,   // 4: Earned
            MARGIN + 388f,   // 5: Advance
            MARGIN + 460f,   // 6: Baki
            MARGIN + CONTENT_WIDTH
        )
        val headers = arrayOf("#", "Worker Name", "Rate", "Total Hajri", "Earned", "Advance", "Pay/Adv")
        val maxY = PAGE_HEIGHT - 58f

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = drawExecutiveHeader(canvas, logo, "Monthly Worker Attendance & Hisab  |  $monthLabel")

        y = drawSummaryGridTable(
            canvas = canvas,
            topY = y,
            items = listOf(
                Triple("TOTAL HAJRI", WorkerBookCalculations.formatHajri(summary.totalHajri), colorAmber),
                Triple("TOTAL EARNED", "₹${summary.totalEarned}", colorNavy),
                Triple("TOTAL ADVANCE", "₹${summary.totalAdvance}", colorRed),
                Triple("PAY/ADV", "₹${summary.netBaki}", if (summary.netBaki >= 0) colorGreen else colorRed)
            )
        )

        y = drawExcelTableHeader(canvas, y, colBounds, headers)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9.5f; color = colorText }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9.5f
            color = colorText
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val rowBgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGrid
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }
        val totalBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorNavy
            style = Paint.Style.STROKE
            strokeWidth = 1.0f
        }

        val rowHeight = 24f

        if (summary.rows.isEmpty()) {
            drawRowCells(canvas, y, rowHeight, colBounds, gridPaint)
            textPaint.color = colorMuted
            canvas.drawText("No workers added yet.", colBounds[1] + 6f, y + 16f, textPaint)
            y += rowHeight
        } else {
            summary.rows.forEachIndexed { idx, row ->
                if (y + rowHeight > maxY) {
                    drawFooterAndFrame(canvas, pageNum)
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = drawContinuationHeader(canvas, "Sn Sharma Hisab Book — Hisab ($monthLabel)")
                    y = drawExcelTableHeader(canvas, y, colBounds, headers)
                }

                if (idx % 2 == 1) {
                    rowBgPaint.color = colorLightBg
                    canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + rowHeight, rowBgPaint)
                }

                val baseline = y + 15.5f
                textPaint.color = colorMuted
                textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("${idx + 1}", (colBounds[0] + colBounds[1]) / 2f, baseline, textPaint)

                boldPaint.color = colorText
                boldPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(truncateText(row.worker.name, 22), colBounds[1] + 6f, baseline, boldPaint)

                textPaint.color = colorText
                textPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("₹${row.worker.rate}", colBounds[3] - 6f, baseline, textPaint)

                textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(WorkerBookCalculations.formatHajri(row.totalHajri), (colBounds[3] + colBounds[4]) / 2f, baseline, textPaint)

                textPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("₹${row.totalEarned}", colBounds[5] - 6f, baseline, textPaint)

                textPaint.color = if (row.totalAdvance > 0) colorRed else colorMuted
                canvas.drawText("₹${row.totalAdvance}", colBounds[6] - 6f, baseline, textPaint)

                boldPaint.color = if (row.netBaki >= 0) colorNavyDark else colorRed
                boldPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("₹${row.netBaki}", colBounds[7] - 6f, baseline, boldPaint)

                drawRowCells(canvas, y, rowHeight, colBounds, gridPaint)
                y += rowHeight
            }

            // Grand Total Row with thick navy Excel border
            if (y + 26f > maxY) {
                drawFooterAndFrame(canvas, pageNum)
                document.finishPage(page)
                pageNum++
                page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = drawContinuationHeader(canvas, "Sn Sharma Hisab Book — Hisab ($monthLabel)")
            }

            val totalHeight = 26f
            rowBgPaint.color = colorBlueLight
            canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + totalHeight, rowBgPaint)

            val totalBaseline = y + 16.5f
            boldPaint.color = colorNavyDark
            boldPaint.textAlign = Paint.Align.LEFT
            canvas.drawText("TOTAL (Grand Total)", colBounds[1] + 6f, totalBaseline, boldPaint)

            boldPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(WorkerBookCalculations.formatHajri(summary.totalHajri), (colBounds[3] + colBounds[4]) / 2f, totalBaseline, boldPaint)

            boldPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText("₹${summary.totalEarned}", colBounds[5] - 6f, totalBaseline, boldPaint)

            boldPaint.color = colorRed
            canvas.drawText("₹${summary.totalAdvance}", colBounds[6] - 6f, totalBaseline, boldPaint)

            boldPaint.color = if (summary.netBaki >= 0) colorGreen else colorRed
            canvas.drawText("₹${summary.netBaki}", colBounds[7] - 6f, totalBaseline, boldPaint)

            drawRowCells(canvas, y, totalHeight, colBounds, totalBorderPaint)
        }

        drawFooterAndFrame(canvas, pageNum)
        document.finishPage(page)
    }

    private fun drawWorkerDetailPages(
        document: PdfDocument,
        logo: Bitmap?,
        worker: Worker,
        totalHajri: Double,
        totalEarned: Int,
        totalAdvance: Int,
        netBaki: Int,
        entries: List<WorkerDailyEntry>,
        monthLabel: String
    ) {
        val colBounds = floatArrayOf(
            MARGIN,          // 0: Date
            MARGIN + 88f,    // 1: Hajri
            MARGIN + 148f,   // 2: Earned
            MARGIN + 228f,   // 3: Advance
            MARGIN + 306f,   // 4: Work Note
            MARGIN + CONTENT_WIDTH
        )
        val headers = arrayOf("Date", "Hajri", "Earned", "Advance", "Work Note")
        val maxY = PAGE_HEIGHT - 58f

        var pageNum = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        val subtitle = buildString {
            append("${worker.name}  |  Rate: ₹${worker.rate}/hajri")
            if (worker.phone.isNotBlank()) append("  |  Ph: ${worker.phone}")
            append("  |  $monthLabel")
        }
        var y = drawExecutiveHeader(canvas, logo, subtitle)

        y = drawSummaryGridTable(
            canvas = canvas,
            topY = y,
            items = listOf(
                Triple("TOTAL HAJRI", WorkerBookCalculations.formatHajri(totalHajri), colorAmber),
                Triple("TOTAL EARNED", "₹$totalEarned", colorNavy),
                Triple("TOTAL ADVANCE", "₹$totalAdvance", colorRed),
                Triple("PAY/ADV", "₹$netBaki", if (netBaki >= 0) colorGreen else colorRed)
            )
        )

        y = drawExcelTableHeader(canvas, y, colBounds, headers)

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = 9.5f; color = colorText }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 9.5f
            color = colorNavyDark
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val rowBgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGrid
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }
        val totalBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorNavy
            style = Paint.Style.STROKE
            strokeWidth = 1.0f
        }

        val rowHeight = 22f

        if (entries.isEmpty()) {
            drawRowCells(canvas, y, rowHeight, colBounds, gridPaint)
            textPaint.color = colorMuted
            canvas.drawText("No entries for this period.", colBounds[0] + 8f, y + 15f, textPaint)
        } else {
            entries.forEachIndexed { idx, entry ->
                if (y + rowHeight > maxY) {
                    drawFooterAndFrame(canvas, pageNum)
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = drawContinuationHeader(canvas, "${worker.name} — Daily Hisab ($monthLabel)")
                    y = drawExcelTableHeader(canvas, y, colBounds, headers)
                }

                if (idx % 2 == 1) {
                    rowBgPaint.color = colorLightBg
                    canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + rowHeight, rowBgPaint)
                }

                val baseline = y + 14.5f
                textPaint.color = colorText
                textPaint.textAlign = Paint.Align.CENTER
                canvas.drawText(DateUtils.formatDisplayDate(entry.date), (colBounds[0] + colBounds[1]) / 2f, baseline, textPaint)
                canvas.drawText(WorkerBookCalculations.formatHajriCompact(entry.hajri), (colBounds[1] + colBounds[2]) / 2f, baseline, textPaint)

                textPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("₹${entry.earned}", colBounds[3] - 6f, baseline, textPaint)
                textPaint.color = if (entry.advance > 0) colorRed else colorMuted
                canvas.drawText("₹${entry.advance}", colBounds[4] - 6f, baseline, textPaint)

                textPaint.color = colorMuted
                textPaint.textAlign = Paint.Align.LEFT
                canvas.drawText(truncateText(entry.note.ifBlank { "-" }, 34), colBounds[4] + 6f, baseline, textPaint)

                drawRowCells(canvas, y, rowHeight, colBounds, gridPaint)
                y += rowHeight
            }

            // Total row
            if (y + 24f <= maxY) {
                rowBgPaint.color = colorBlueLight
                canvas.drawRect(MARGIN, y, MARGIN + CONTENT_WIDTH, y + 24f, rowBgPaint)
                val base = y + 15.5f
                boldPaint.textAlign = Paint.Align.CENTER
                canvas.drawText("TOTAL", (colBounds[0] + colBounds[1]) / 2f, base, boldPaint)
                canvas.drawText(WorkerBookCalculations.formatHajri(totalHajri), (colBounds[1] + colBounds[2]) / 2f, base, boldPaint)
                boldPaint.textAlign = Paint.Align.RIGHT
                canvas.drawText("₹$totalEarned", colBounds[3] - 6f, base, boldPaint)
                boldPaint.color = colorRed
                canvas.drawText("₹$totalAdvance", colBounds[4] - 6f, base, boldPaint)
                boldPaint.color = if (netBaki >= 0) colorGreen else colorRed
                boldPaint.textAlign = Paint.Align.LEFT
                canvas.drawText("Pay/Adv: ₹$netBaki", colBounds[4] + 6f, base, boldPaint)
                drawRowCells(canvas, y, 24f, colBounds, totalBorderPaint)
            }
        }

        drawFooterAndFrame(canvas, pageNum)
        document.finishPage(page)
    }

    private fun drawExecutiveHeader(canvas: Canvas, logo: Bitmap?, subtitle: String): Float {
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorNavy }
        val goldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorGold }
        val greenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorGreen }

        canvas.drawRect(INNER_PAD, INNER_PAD, PAGE_WIDTH - INNER_PAD, 92f, bannerPaint)
        canvas.drawRect(INNER_PAD, 92f, PAGE_WIDTH - INNER_PAD, 95f, goldPaint)
        canvas.drawRect(INNER_PAD, 95f, PAGE_WIDTH - INNER_PAD, 98f, greenPaint)

        var textX = MARGIN + 4f
        if (logo != null) {
            val frameRect = RectF(MARGIN, 30f, MARGIN + 54f, 84f)
            val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
            canvas.drawRoundRect(frameRect, 8f, 8f, whitePaint)

            val logoRect = RectF(MARGIN + 2f, 32f, MARGIN + 52f, 82f)
            val clipPath = Path().apply { addRoundRect(logoRect, 7f, 7f, Path.Direction.CW) }
            canvas.save()
            canvas.clipPath(clipPath)
            canvas.drawBitmap(logo, null, logoRect, Paint(Paint.FILTER_BITMAP_FLAG))
            canvas.restore()
            textX = MARGIN + 66f
        }

        // Executive Serif Bold Title: Sn Sharma Hisab Book
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 21f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText("Sn Sharma Hisab Book", textX, 55f, titlePaint)

        // Gold underline beneath title
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGold
            strokeWidth = 1.3f
        }
        canvas.drawLine(textX, 61f, textX + 240f, 61f, linePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#DBEAFE")
            textSize = 9.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(truncateText(subtitle, 78), textX, 76f, subtitlePaint)

        return 114f
    }

    private fun drawContinuationHeader(canvas: Canvas, text: String): Float {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorNavyDark
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        canvas.drawText(text, MARGIN, 38f, paint)
        return 48f
    }

    private fun drawSummaryGridTable(
        canvas: Canvas,
        topY: Float,
        items: List<Triple<String, String, Int>>
    ): Float {
        val cellWidth = CONTENT_WIDTH / items.size
        val headerH = 20f
        val valueH = 30f

        val headerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorBlueLight }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGrid
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorNavy
            textSize = 8f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = 13.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        canvas.drawRect(MARGIN, topY, MARGIN + CONTENT_WIDTH, topY + headerH, headerBg)
        items.forEachIndexed { idx, (label, value, color) ->
            val left = MARGIN + idx * cellWidth
            val right = left + cellWidth
            val centerX = (left + right) / 2f
            canvas.drawRect(left, topY, right, topY + headerH, borderPaint)
            canvas.drawRect(left, topY + headerH, right, topY + headerH + valueH, borderPaint)
            canvas.drawText(label, centerX, topY + 13.5f, labelPaint)
            valuePaint.color = color
            canvas.drawText(value, centerX, topY + headerH + 20f, valuePaint)
        }

        return topY + headerH + valueH + 16f
    }

    private fun drawExcelTableHeader(
        canvas: Canvas,
        topY: Float,
        colBounds: FloatArray,
        headers: Array<String>
    ): Float {
        val height = 25f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorNavy }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGridHeader
            style = Paint.Style.STROKE
            strokeWidth = 0.85f
        }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 9f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        canvas.drawRect(MARGIN, topY, MARGIN + CONTENT_WIDTH, topY + height, bgPaint)
        headers.forEachIndexed { i, title ->
            val centerX = (colBounds[i] + colBounds[i + 1]) / 2f
            canvas.drawText(title, centerX, topY + 16f, headerPaint)
        }
        drawRowCells(canvas, topY, height, colBounds, borderPaint)
        return topY + height
    }

    private fun drawRowCells(
        canvas: Canvas,
        topY: Float,
        height: Float,
        colBounds: FloatArray,
        strokePaint: Paint
    ) {
        val bottomY = topY + height
        canvas.drawRect(colBounds.first(), topY, colBounds.last(), bottomY, strokePaint)
        for (i in 1 until colBounds.size - 1) {
            canvas.drawLine(colBounds[i], topY, colBounds[i], bottomY, strokePaint)
        }
    }

    private fun drawFooterAndFrame(canvas: Canvas, pageNum: Int) {
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorGrid
            strokeWidth = 0.7f
        }
        canvas.drawLine(MARGIN, PAGE_HEIGHT - 44f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 44f, linePaint)
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorMuted
            textSize = 8f
        }
        canvas.drawText(
            "Generated by Sn Sharma Hisab Book  •  ${DateUtils.timestampForFooter()}",
            MARGIN,
            PAGE_HEIGHT - 30f,
            footerPaint
        )
        footerPaint.textAlign = Paint.Align.RIGHT
        footerPaint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Page $pageNum", PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 30f, footerPaint)

        drawOuterPageFrame(canvas)
    }

    private fun writeDocumentToCache(context: Context, document: PdfDocument, fileName: String): File {
        val dir = File(context.cacheDir, "pdfs").apply { if (!exists()) mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out -> document.writeTo(out) }
        return file
    }

    private fun saveCacheFileToDownloads(context: Context, source: File, fileName: String): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/SnSharmaHisabBook")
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
            "Downloads/SnSharmaHisabBook/$fileName"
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
