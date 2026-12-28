package cn.hgz.gongshi.widget

import android.content.Context
import android.content.SharedPreferences
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.WorkState
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong

/** SharedPreferences snapshot/queue used by the home screen widgets (same keys as 5.25). */
object WidgetStore {
    private const val PREF = "gongshi_widget"
    private const val K_SNAP = "snapshot"
    private const val K_PEND = "pending"
    private const val K_TS = "updatedAt"

    private fun sp(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    fun putSnapshot(context: Context, json: String) {
        if (json.isEmpty()) return
        sp(context).edit()
            .putString(K_SNAP, json)
            .putLong(K_TS, System.currentTimeMillis())
            .apply()
    }

    fun raw(context: Context): String? = sp(context).getString(K_SNAP, null)

    fun updatedAt(context: Context): Long = sp(context).getLong(K_TS, 0L)

    fun snapshot(context: Context): JSONObject? {
        val raw = raw(context) ?: return null
        if (raw.isEmpty()) return null
        return try { JSONObject(raw) } catch (_: Exception) { null }
    }

    fun addPending(context: Context, op: String, date: String, h: Double) {
        val arr = try {
            JSONArray(sp(context).getString(K_PEND, "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }
        val o = JSONObject()
        o.put("id", "q_${System.currentTimeMillis()}_${arr.length()}")
        o.put("op", op)
        o.put("date", date)
        o.put("h", h)
        o.put("at", System.currentTimeMillis().toDouble())
        arr.put(o)
        sp(context).edit().putString(K_PEND, arr.toString()).apply()
    }

    fun pendingCount(context: Context): Int {
        return try {
            JSONArray(sp(context).getString(K_PEND, "[]") ?: "[]").length()
        } catch (_: Exception) { 0 }
    }

    fun takePending(context: Context): String {
        val p = sp(context)
        val raw = p.getString(K_PEND, "[]") ?: "[]"
        p.edit().putString(K_PEND, "[]").apply()
        return if (raw.isEmpty()) "[]" else raw
    }

    private fun round1(v: Double): Double = (v * 10.0).roundToLong() / 10.0

    /** Optimistically update the stored snapshot so quick widget taps feel instant. */
    fun optimistic(context: Context, op: String, date: String, h: Double) {
        val snap = snapshot(context) ?: return
        if (date != snap.optString("today", "")) return
        val todayH = snap.optDouble("todayH", 0.0)
        val isSet = op == "set"
        val delta = if (isSet) h - todayH else h
        val newToday = round1(max(0.0, min(24.0, if (isSet) h else todayH + h)))
        snap.put("todayH", newToday)

        val month = snap.optJSONObject("month") ?: JSONObject()
        month.put("h", round1(month.optDouble("h", 0.0) + delta))
        snap.put("month", month)

        val months = snap.optJSONArray("months") ?: JSONArray()
        val m = month.optDouble("m", 1.0).toInt()
        if (m in 1..months.length()) {
            val old = months.optDouble(m - 1, 0.0)
            months.put(m - 1, round1(max(0.0, old + delta)))
            snap.put("months", months)
        }

        val yearAgg = snap.optJSONObject("yearAgg") ?: JSONObject()
        yearAgg.put("h", round1(yearAgg.optDouble("h", 0.0) + delta))
        snap.put("yearAgg", yearAgg)

        snap.put("ts", System.currentTimeMillis().toDouble())
        sp(context).edit()
            .putString(K_SNAP, snap.toString())
            .putLong(K_TS, System.currentTimeMillis())
            .apply()
    }

    /** Build the exact 5.25 widget snapshot JSON shape from the current 6.0 state. */
    fun buildSnapshotJson(
        state: WorkState,
        accent: String,
        dark: Boolean,
        now: LocalDate = LocalDate.now(),
    ): String {
        val y = state.profile.year
        val view = Engine.viewOf(state)
        val ys = Engine.yearStats(view, y)
        val t = Engine.today(now)
        val mm = now.monthValue
        val ms = Engine.monthStats(view, y, mm)
        val activeName = state.activeMemberName()
        val jobName = if (state.isAllJobs()) "全部" else (Engine.activeJob(state)?.name ?: "")

        val months = JSONArray()
        for (m in ys.months) months.put(m.hours)

        val last7 = JSONArray()
        for (i in 6 downTo 0) {
            val d = now.minusDays(i.toLong())
            val k = Engine.ds(d.year, d.monthValue, d.dayOfMonth)
            val o = JSONObject()
            o.put("d", d.dayOfMonth.toString())
            o.put("h", Engine.hoursOf(view, k))
            last7.put(o)
        }

        var lastRec = ""
        for ((k, rec) in view.days) {
            if (k > lastRec && Engine.hoursOf(view, k) > 0.0) lastRec = k
        }
        val remind = state.meta.remind
        val remindObj = JSONObject()
        remindObj.put("enabled", remind?.enabled != false)
        remindObj.put("gap", if (remind != null && remind.gapDays > 0) remind.gapDays else 3)

        val monthObj = JSONObject()
        monthObj.put("m", mm)
        monthObj.put("h", ms.hours)
        monthObj.put("days", ms.days)
        monthObj.put("cents", ms.cents)

        val yearAgg = JSONObject()
        yearAgg.put("h", ys.hours)
        yearAgg.put("days", ys.days)
        yearAgg.put("pay", ys.payCents)
        yearAgg.put("paid", ys.paidCents)
        yearAgg.put("pending", ys.pendingCents)

        val root = JSONObject()
        root.put("v", 1)
        root.put("name", activeName)
        root.put("member", activeName)
        root.put("accent", accent)
        root.put("job", jobName)
        root.put("year", y)
        root.put("today", t)
        root.put("todayH", Engine.hoursOf(view, t))
        root.put("month", monthObj)
        root.put("yearAgg", yearAgg)
        root.put("months", months)
        root.put("last7", last7)
        root.put("lastRec", lastRec)
        root.put("remind", remindObj)
        root.put("dark", dark)
        root.put("ts", System.currentTimeMillis().toDouble())
        return root.toString()
    }

    val dateFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
}
