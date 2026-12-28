package cn.hgz.gongshi.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Build
import android.util.Log
import android.widget.RemoteViews
import cn.hgz.gongshi.MainActivity
import cn.hgz.gongshi.R
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

open class WidgetProvider : AppWidgetProvider() {
    protected open fun defaultLayout(): Int = 0

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateOne(context, appWidgetManager, id, defaultLayout())
        }
    }

    override fun onAppWidgetOptionsChanged(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int, newOptions: android.os.Bundle?) {
        updateOne(context, appWidgetManager, appWidgetId, 0)
    }

    companion object {
        const val ACTION_QUICK = "cn.hgz.gongshi.widget.QUICK"
        const val EXTRA_OP = "op"
        const val EXTRA_H = "h"
        private val CHIP_VALUES = intArrayOf(7, 8, 9, 10, 11, 12)
        private val CHIP_IDS = intArrayOf(
            R.id.chip0, R.id.chip1, R.id.chip2, R.id.chip3, R.id.chip4, R.id.chip5,
        )

        private fun isDark(context: Context): Boolean {
            val mode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
            return mode == Configuration.UI_MODE_NIGHT_YES
        }

        private fun accentInk(context: Context): Int = context.getColor(R.color.w_accent_ink)

        private fun layoutFor(w: Int, h: Int): Int {
            val cols = ((w + 30) / 70f).roundToInt()
            val rows = ((h + 30) / 70f).roundToInt()
            return when {
                rows <= 2 && cols <= 2 -> R.layout.widget_small
                rows <= 2 -> R.layout.widget_medium
                else -> R.layout.widget_large
            }
        }

        fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

        fun trim(v: Double): String =
            if (abs(v - rint(v)) < 0.05) rint(v).toLong().toString()
            else String.format(Locale.US, "%.1f", v)

        private fun rint(v: Double): Double = Math.rint(v)

        private fun quickIntent(context: Context, widgetId: Int, op: String, h: Double, req: Int): PendingIntent {
            val intent = Intent(context, QuickAddReceiver::class.java).apply {
                action = ACTION_QUICK
                putExtra(EXTRA_OP, op)
                putExtra(EXTRA_H, h)
            }
            var flags = PendingIntent.FLAG_UPDATE_CURRENT
            if (Build.VERSION.SDK_INT >= 23) flags = flags or PendingIntent.FLAG_IMMUTABLE
            return PendingIntent.getBroadcast(context, widgetId * 100 + req, intent, flags)
        }

        private fun immutableUpdate(): Int {
            var flags = PendingIntent.FLAG_UPDATE_CURRENT
            if (Build.VERSION.SDK_INT >= 23) flags = flags or PendingIntent.FLAG_IMMUTABLE
            return flags
        }

        private fun minimal(context: Context): RemoteViews {
            val rv = RemoteViews(context.packageName, R.layout.widget_min)
            val snap = WidgetStore.snapshot(context)
            val todayH = snap?.optDouble("todayH", 0.0) ?: 0.0
            rv.setTextViewText(R.id.today, if (snap != null && todayH > 0) trim(todayH) else "—")
            rv.setTextViewText(R.id.unit, if (snap == null) context.getString(R.string.widget_empty) else "h")
            val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val pi = PendingIntent.getActivity(context, 99, intent, immutableUpdate())
            rv.setOnClickPendingIntent(R.id.wroot, pi)
            return rv
        }

        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val classes = listOf(WidgetSmall::class.java, WidgetMedium::class.java, WidgetLarge::class.java)
            for (cls in classes) {
                val ids = mgr.getAppWidgetIds(ComponentName(context, cls))
                for (id in ids) updateOne(context, mgr, id, 0)
            }
        }

        fun updateOne(context: Context, mgr: AppWidgetManager, widgetId: Int, defaultLayout: Int) {
            val opts = mgr.getAppWidgetOptions(widgetId)
            val minW = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250)
            val minH = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 250)
            val layout = if (minW > 0 && minH > 0) layoutFor(minW, minH)
            else if (defaultLayout != 0) defaultLayout else R.layout.widget_medium

            val rv = RemoteViews(context.packageName, layout)
            val snap = WidgetStore.snapshot(context)
            val dark = isDark(context)
            val has = snap != null
            val todayH = snap?.optDouble("todayH", 0.0) ?: 0.0
            rv.setTextViewText(R.id.today, if (has && todayH > 0) trim(todayH) else "—")
            rv.setTextViewText(R.id.unit, "h")

            if (layout == R.layout.widget_medium || layout == R.layout.widget_large) {
                val sub = if (!has) {
                    context.getString(R.string.widget_empty)
                } else {
                    val month = snap!!.optJSONObject("month") ?: JSONObject()
                    val h = trim(month.optDouble("h", 0.0))
                    val days = month.optDouble("days", 0.0).roundToInt()
                    "本月 $h h · $days 天"
                }
                rv.setTextViewText(R.id.sub, sub)
            }

            if (layout == R.layout.widget_medium) {
                var prog = 0
                if (has) {
                    val month = snap!!.optJSONObject("month") ?: JSONObject()
                    val h = month.optDouble("h", 0.0)
                    val arr = snap.optJSONArray("months") ?: JSONArray()
                    var maxH = 1.0
                    for (i in 0 until arr.length()) {
                        val v = arr.opt(i)
                        if (v is Number) maxH = max(maxH, v.toDouble())
                    }
                    prog = (min(1.0, max(0.0, h / maxH)) * 100.0).roundToInt().coerceIn(0, 100)
                }
                rv.setProgressBar(R.id.prog, 100, prog, false)
            }

            if (layout == R.layout.widget_large) {
                val density = context.resources.displayMetrics.density
                val raw = min(minW, minH) * density * 0.8f
                val px = raw.toInt().coerceIn(140, 300)
                val bmp: Bitmap = RingRenderer.render(snap, px, dark)
                rv.setImageViewBitmap(R.id.ring, bmp)
            }

            if (layout == R.layout.widget_small) {
                setupSmallChip(context, rv, R.id.set8, 8, has, todayH, widgetId, 20)
                setupSmallChip(context, rv, R.id.set11, 11, has, todayH, widgetId, 21)
            } else {
                for (i in CHIP_IDS.indices) {
                    val id = CHIP_IDS[i]
                    val value = CHIP_VALUES[i]
                    rv.setTextViewText(id, value.toString())
                    val active = has && abs(todayH - value) < 0.05
                    rv.setInt(id, "setBackgroundResource", if (active) R.drawable.widget_chip_on else R.drawable.widget_chip)
                    rv.setTextColor(id, if (active) Color.WHITE else accentInk(context))
                    rv.setOnClickPendingIntent(id, quickIntent(context, widgetId, "set", value.toDouble(), 100 + i))
                }
            }

            if (layout == R.layout.widget_large) {
                val qi = Intent(context, QuickInputActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val qiPi = PendingIntent.getActivity(context, widgetId * 10 + 7, qi, immutableUpdate())
                rv.setOnClickPendingIntent(R.id.pill_input, qiPi)
            }

            val open = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val openPi = PendingIntent.getActivity(context, widgetId * 10, open, immutableUpdate())
            rv.setOnClickPendingIntent(R.id.wroot, openPi)

            try {
                mgr.updateAppWidget(widgetId, rv)
            } catch (e: Throwable) {
                Log.e("gongshi", "widget bind failed (layout=$layout)", e)
                try {
                    mgr.updateAppWidget(widgetId, minimal(context))
                } catch (e2: Throwable) {
                    Log.e("gongshi", "widget minimal fallback failed", e2)
                }
            }
        }

        private fun setupSmallChip(
            context: Context,
            rv: RemoteViews,
            viewId: Int,
            value: Int,
            has: Boolean,
            todayH: Double,
            widgetId: Int,
            req: Int,
        ) {
            rv.setTextViewText(viewId, value.toString())
            val active = has && abs(todayH - value) < 0.05
            rv.setInt(viewId, "setBackgroundResource", if (active) R.drawable.widget_chip_on else R.drawable.widget_chip)
            rv.setTextColor(viewId, if (active) Color.WHITE else accentInk(context))
            rv.setOnClickPendingIntent(viewId, quickIntent(context, widgetId, "set", value.toDouble(), req))
        }
    }
}

class WidgetSmall : WidgetProvider() {
    override fun defaultLayout(): Int = R.layout.widget_small
}

class WidgetMedium : WidgetProvider() {
    override fun defaultLayout(): Int = R.layout.widget_medium
}

class WidgetLarge : WidgetProvider() {
    override fun defaultLayout(): Int = R.layout.widget_large
}
