package cn.hgz.gongshi.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Native bitmap renderer for the 4×4 widget's yearly hours ring. */
object RingRenderer {
    fun render(snapshot: JSONObject?, sizeIn: Int, dark: Boolean): Bitmap {
        val size = sizeIn.coerceIn(60, 240)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(0)

        val track = if (dark) 0xFF3A302A.toInt() else 0xFFE8E0D6.toInt()
        val fg = if (dark) 0xFFF5EFE9.toInt() else 0xFF1C1917.toInt()
        val dim = if (dark) 0xFFA8A29E.toInt() else 0xFF6E6862.toInt()
        val accentId = snapshot?.optString("accent", "amber") ?: "amber"
        val accent = when (accentId) {
            "rose" -> if (dark) 0xFFFDA4AF.toInt() else 0xFFF43F5E.toInt()
            "teal" -> if (dark) 0xFF5EEAD4.toInt() else 0xFF14B8A6.toInt()
            "indigo" -> if (dark) 0xFFA5B4FC.toInt() else 0xFF6366F1.toInt()
            "graphite" -> if (dark) 0xFFD6D3D1.toInt() else 0xFF57534E.toInt()
            else -> if (dark) 0xFFFDBA74.toInt() else 0xFFF97316.toInt()
        }

        val fSize = size.toFloat()
        val strokeW = 0.072f * fSize
        val inset = strokeW / 2f + 0.02f * fSize
        val rect = RectF(inset, inset, fSize - inset, fSize - inset)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            this.strokeWidth = strokeW
            color = track
        }
        canvas.drawArc(rect, 0f, 360f, false, paint)

        val months = snapshot?.optJSONArray("months")
        var total = 0.0
        if (months != null) for (i in 0 until months.length()) {
            val v = months.opt(i)
            if (v is Number) total += v.toDouble()
        }
        if (months != null && total > 0.0) {
            var maxH = 0.0
            for (i in 0 until months.length()) {
                val v = months.opt(i)
                if (v is Number) maxH = max(maxH, v.toDouble())
            }
            paint.strokeCap = Paint.Cap.ROUND
            var start = -90f
            for (i in 0 until months.length()) {
                val v = months.opt(i)
                if (v !is Number) continue
                val h = v.toDouble()
                if (h <= 0.0) continue
                val share = (h / total * 360.0).toFloat()
                val pad = min(2.2f, 0.16f * share)
                val alpha = 0.55 + (h / max(1.0, maxH)) * 0.45
                paint.color = withAlpha(accent, alpha.toFloat())
                canvas.drawArc(rect, start + pad, share - 2f * pad, false, paint)
                start += share
            }
        }

        val yearAgg = snapshot?.optJSONObject("yearAgg")
        val yearH = yearAgg?.optDouble("h", 0.0) ?: 0.0
        val yearDays = yearAgg?.optDouble("days", 0.0) ?: 0.0

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            color = fg
            textSize = 0.185f * fSize
        }
        val center = fSize / 2f
        val main = if (yearH > 0.0) Expr.trim(yearH) else "—"
        if (textPaint.measureText(main) > fSize * 0.72f) textPaint.textSize *= fSize * 0.72f / textPaint.measureText(main)
        canvas.drawText(main, center, center + textPaint.textSize * 0.1f, textPaint)

        textPaint.typeface = Typeface.DEFAULT
        textPaint.color = dim
        textPaint.textSize = 0.093f * fSize
        val sub = if (yearH > 0.0) "小时 · ${Math.round(yearDays)} 天" else "开始记录"
        canvas.drawText(sub, center, center + 0.2f * fSize, textPaint)
        return bmp
    }

    private fun withAlpha(color: Int, alpha: Float): Int {
        val a = (alpha * 255f).toInt().coerceIn(0, 255)
        return (color and 0x00FFFFFF) or (a shl 24)
    }
}
