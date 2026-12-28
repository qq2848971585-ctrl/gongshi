package cn.hgz.gongshi.print

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import cn.hgz.gongshi.engine.PrintSpec
import cn.hgz.gongshi.engine.PrintSpecBuilder
import cn.hgz.gongshi.engine.WorkState
import java.io.ByteArrayOutputStream
import java.io.FileOutputStream

/**
 * Native PDF renderer for the yearly attendance sheet. Mirrors the 5.25
 * print CSS: A4 landscape, 10 mm margins, 15pt title, 9pt meta line, 8pt
 * bordered table, highlighted (> 8h) cells and bold footer rows.
 * Uses the platform PdfDocument engine (system CJK fonts, no WebView).
 */
object PrintPdfRenderer {
    const val PAGE_WIDTH = 842
    const val PAGE_HEIGHT = 595
    private const val MARGIN = 28.346f // 10 mm
    private const val FIRST_COL_WIDTH = 44f

    private const val COLOR_TEXT = 0xFF000000.toInt()
    private const val COLOR_META = 0xFF444444.toInt()
    private const val COLOR_BORDER = 0xFFBBBBBB.toInt()
    private const val COLOR_HEADER_BG = 0xFFF3EDE6.toInt()
    private const val COLOR_HIGHLIGHT_BG = 0xFFFFE4C8.toInt()
    private const val COLOR_FOOTER_BG = 0xFFF7F1EA.toInt()

    fun render(state: WorkState): ByteArray = render(PrintSpecBuilder.build(state))

    fun render(spec: PrintSpec): ByteArray {
        val doc = PdfDocument()
        try {
            val page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create())
            drawPage(page.canvas, spec)
            doc.finishPage(page)
            val out = ByteArrayOutputStream()
            doc.writeTo(out)
            return out.toByteArray()
        } finally {
            doc.close()
        }
    }

    private fun drawPage(canvas: Canvas, spec: PrintSpec) {
        canvas.drawColor(Color.WHITE)
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT
            textSize = 15f * 4f / 3f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.LEFT
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_META
            textSize = 9f * 4f / 3f
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.LEFT
        }
        val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_TEXT
            textSize = 8f * 4f / 3f
            typeface = Typeface.DEFAULT
            textAlign = Paint.Align.CENTER
        }
        val boldCellPaint = Paint(cellPaint).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.6f
        }
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }

        val contentWidth = PAGE_WIDTH - 2f * MARGIN
        val titleBaseline = MARGIN + titlePaint.textSize
        canvas.drawText(fitText(spec.title, titlePaint, contentWidth), MARGIN, titleBaseline, titlePaint)

        val metaTop = titleBaseline + 2f
        val metaBaseline = metaTop + metaPaint.textSize
        canvas.drawText(fitText(spec.meta, metaPaint, contentWidth), MARGIN, metaBaseline, metaPaint)

        val tableTop = metaBaseline + 8f
        val tableBottom = PAGE_HEIGHT - MARGIN
        val rowCount = 1 + spec.rows.size + 2
        val rowHeight = minOf(20f, (tableBottom - tableTop) / rowCount)
        val firstCol = FIRST_COL_WIDTH
        val otherCol = (contentWidth - firstCol) / 12f
        val tableLeft = MARGIN
        val tableWidth = contentWidth
        val tableHeight = rowHeight * rowCount

        // Fills first so the grid lines sit on top.
        var y = tableTop
        drawRowFill(canvas, fillPaint, tableLeft, y, tableWidth, rowHeight, COLOR_HEADER_BG)
        y += rowHeight
        for (row in spec.rows) {
            for (c in 0 until 12) {
                if (row.cells[c].highlight) {
                    val x = tableLeft + firstCol + c * otherCol
                    fillPaint.color = COLOR_HIGHLIGHT_BG
                    canvas.drawRect(x, y, x + otherCol, y + rowHeight, fillPaint)
                }
            }
            y += rowHeight
        }
        drawRowFill(canvas, fillPaint, tableLeft, y, tableWidth, rowHeight, COLOR_FOOTER_BG)
        y += rowHeight
        drawRowFill(canvas, fillPaint, tableLeft, y, tableWidth, rowHeight, COLOR_FOOTER_BG)

        // Grid + text.
        y = tableTop
        for (r in 0 until rowCount) {
            var x = tableLeft
            canvas.drawRect(x, y, x + firstCol, y + rowHeight, borderPaint)
            val firstText = when {
                r == 0 -> "日期"
                r <= spec.rows.size -> spec.rows[r - 1].day.toString()
                r == spec.rows.size + 1 -> spec.totalLabel
                else -> spec.payLabel
            }
            val boldRow = r == 0 || r > spec.rows.size
            drawCentered(canvas, x, y, firstCol, rowHeight, firstText, if (boldRow) boldCellPaint else cellPaint)
            x += firstCol
            for (c in 0 until 12) {
                val cellText = when {
                    r == 0 -> "${spec.months[c].month}月"
                    r <= spec.rows.size -> spec.rows[r - 1].cells[c].text
                    r == spec.rows.size + 1 -> spec.totalHours[c]
                    else -> spec.totalPay[c]
                }
                canvas.drawRect(x, y, x + otherCol, y + rowHeight, borderPaint)
                drawCentered(canvas, x, y, otherCol, rowHeight, cellText, if (boldRow) boldCellPaint else cellPaint)
                x += otherCol
            }
            y += rowHeight
        }
        // Keep the table height explicit in case future rows spill over; one page fits 34 rows.
        check(tableHeight <= tableBottom - tableTop + 0.01f)
    }

    private fun drawRowFill(canvas: Canvas, paint: Paint, left: Float, top: Float, width: Float, height: Float, color: Int) {
        paint.color = color
        canvas.drawRect(left, top, left + width, top + height, paint)
    }

    private fun drawCentered(canvas: Canvas, left: Float, top: Float, width: Float, height: Float, text: String, paint: Paint) {
        if (text.isEmpty()) return
        val fm = paint.fontMetrics
        val baseline = top + (height - (fm.descent - fm.ascent)) / 2f - fm.ascent
        val fitted = fitText(text, paint, width - 2f)
        canvas.drawText(fitted, left + width / 2f, baseline, paint)
    }

    private fun fitText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var lo = 0
        var hi = text.length
        while (lo < hi) {
            val mid = (lo + hi + 1) / 2
            if (paint.measureText(text.substring(0, mid) + "…") <= maxWidth) lo = mid else hi = mid - 1
        }
        return if (lo <= 0) "…" else text.substring(0, lo) + "…"
    }

    /** System print framework adapter (no WebView). */
    class Adapter(private val spec: PrintSpec) : PrintDocumentAdapter() {
        override fun onLayout(
            oldAttributes: PrintAttributes?,
            newAttributes: PrintAttributes?,
            cancellationSignal: CancellationSignal?,
            callback: LayoutResultCallback,
            extras: Bundle?,
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onLayoutCancelled()
                return
            }
            val info = PrintDocumentInfo.Builder("工时记录.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(1)
                .build()
            callback.onLayoutFinished(info, true)
        }

        override fun onWrite(
            pages: Array<out PageRange>?,
            destination: ParcelFileDescriptor,
            cancellationSignal: CancellationSignal?,
            callback: WriteResultCallback,
        ) {
            if (cancellationSignal?.isCanceled == true) {
                callback.onWriteCancelled()
                return
            }
            try {
                val pdf = render(spec)
                FileOutputStream(destination.fileDescriptor).use { it.write(pdf) }
                callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
            } catch (e: Exception) {
                callback.onWriteFailed(e.message)
            }
        }
    }
}
