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

    @Synchronized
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

    /**
     * Roll the stored snapshot forward to "today" when the date has changed while the app was closed.
     * Keeps yesterday's hours in month/year aggregates, zeros today's hours, updates lastRec for the
     * reminder, and resets month/year blocks on month or year boundaries.
     */
    @Synchronized
    fun ensureToday(context: Context, today: LocalDate = LocalDate.now()): JSONObject? {
        val snap = snapshot(context) ?: return null
        val todayStr = today.toString()
        val oldDateStr = snap.optString("today", "")
        if (oldDateStr == todayStr) return snap
        val oldDate = try { LocalDate.parse(oldDateStr) } catch (_: Exception) { today }
        val oldTodayH = snap.optDouble("todayH", 0.0)
        if (oldTodayH > 0.0 && oldDateStr.length == 10) {
            val lastRec = snap.optString("lastRec", "")
            if (oldDateStr > lastRec) snap.put("lastRec", oldDateStr)
        }
        val upcoming = snap.optJSONObject("upcoming")
        val booked = upcoming?.optDouble(todayStr, 0.0) ?: 0.0
        snap.put("todayH", booked)
        snap.put("today", todayStr)

        // Roll last7 window forward using the old sequence indexed from oldDate.
        val oldLast7 = snap.optJSONArray("last7")
        if (oldLast7 != null) {
            val newLast7 = JSONArray()
            for (i in 6 downTo 0) {
                val d = today.minusDays(i.toLong())
                val offset = java.time.temporal.ChronoUnit.DAYS.between(oldDate, d).toInt()
                val oldIdx = 6 + offset
                val h = if (d > oldDate) upcoming?.optDouble(d.toString(), 0.0) ?: 0.0 else if (oldIdx in 0 until oldLast7.length()) {
                    oldLast7.optJSONObject(oldIdx)?.optDouble("h", 0.0) ?: 0.0
                } else 0.0
                newLast7.put(JSONObject().put("d", d.dayOfMonth.toString()).put("h", h))
            }
            snap.put("last7", newLast7)
        }

        val oldYear = snap.optInt("year", oldDate.year)
        val oldMonth = snap.optJSONObject("month")?.optInt("m", oldDate.monthValue) ?: oldDate.monthValue
        if (oldYear != today.year) {
            snap.put("year", today.year)
            val months = JSONArray()
            for (i in 0 until 12) months.put(0.0)
            snap.put("months", months)
            snap.put("yearAgg", JSONObject().put("h", 0.0).put("days", 0).put("pay", 0.0).put("paid", 0.0).put("pending", 0.0))
            snap.put("month", JSONObject().put("m", today.monthValue).put("h", 0.0).put("days", 0).put("cents", 0.0))
        } else if (oldMonth != today.monthValue) {
            snap.put("month", JSONObject().put("m", today.monthValue).put("h", 0.0).put("days", 0).put("cents", 0.0))
            val months = snap.optJSONArray("months") ?: JSONArray()
            while (months.length() < 12) months.put(0.0)
            if (today.monthValue - 1 in 0 until months.length()) months.put(today.monthValue - 1, 0.0)
            snap.put("months", months)
        }
        if (upcoming != null) {
            val monthChanged = oldYear != today.year || oldMonth != today.monthValue
            val monthly = DoubleArray(12)
            var count = 0
            var inMonth = 0
            for (key in upcoming.keys()) {
                val date = LocalDate.parse(key)
                if (date <= today && key > snap.optString("lastRec")) snap.put("lastRec", key)
                if (date.year != today.year) continue
                monthly[date.monthValue - 1] += upcoming.getDouble(key)
                count++
                if (date.monthValue == today.monthValue) inMonth++
            }
            if (oldYear != today.year) {
                snap.put("months", JSONArray(monthly.toList()))
                snap.getJSONObject("yearAgg").put("h", monthly.sum()).put("days", count)
            }
            if (monthChanged) {
                snap.getJSONObject("month").put("h", monthly[today.monthValue - 1]).put("days", inMonth)
                snap.getJSONArray("months").put(today.monthValue - 1, monthly[today.monthValue - 1])
            }
        }
        snap.put("ts", System.currentTimeMillis().toDouble())
        putSnapshot(context, snap.toString())
        return snap
    }

    fun snapshotForToday(context: Context): JSONObject? = ensureToday(context)

    @Synchronized
    fun addPending(context: Context, op: String, date: String, h: Double) {
        val arr = try {
            JSONArray(sp(context).getString(K_PEND, "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }
        val o = JSONObject()
        o.put("id", java.util.UUID.randomUUID().toString())
        o.put("op", op)
        o.put("date", date)
        o.put("h", h)
        o.put("at", System.currentTimeMillis().toDouble())
        arr.put(o)
        sp(context).edit().putString(K_PEND, arr.toString()).apply()
    }

    @Synchronized
    fun publish(context: Context, json: String, included: Set<String>) {
        val queue = pending(context)
        if ((0 until queue.length()).any { queue.optJSONObject(it)?.optString("id") !in included }) return
        putSnapshot(context, json)
    }

    fun pendingCount(context: Context): Int {
        return try {
            JSONArray(sp(context).getString(K_PEND, "[]") ?: "[]").length()
        } catch (_: Exception) { 0 }
    }

    @Synchronized
    fun pending(context: Context): JSONArray = runCatching {
        JSONArray(sp(context).getString(K_PEND, "[]"))
    }.getOrDefault(JSONArray())

    @Synchronized
    fun acknowledge(context: Context, ids: Set<String>) {
        val queue = pending(context)
        val remaining = JSONArray()
        for (i in 0 until queue.length()) {
            val item = queue.optJSONObject(i) ?: continue
            if (item.optString("id") !in ids) remaining.put(item)
        }
        sp(context).edit().putString(K_PEND, remaining.toString()).commit()
    }

    fun takePending(context: Context): String {
        val p = sp(context)
        val raw = p.getString(K_PEND, "[]") ?: "[]"
        p.edit().putString(K_PEND, "[]").apply()
        return if (raw.isEmpty()) "[]" else raw
    }

    private fun round1(v: Double): Double = (v * 10.0).roundToLong() / 10.0

    /** Optimistically update the stored snapshot so quick widget taps feel instant. */
    @Synchronized
    fun optimistic(context: Context, op: String, date: String, h: Double) {
        val snap = ensureToday(context) ?: return
        if (date != snap.optString("today", "")) return
        val todayH = snap.optDouble("todayH", 0.0)
        val isSet = op == "set"
        if (!h.isFinite()) return
        val newToday = Engine.sanitize(if (isSet) h else todayH + h)
        val delta = newToday - todayH
        val attendance = newToday.compareTo(0.0) - todayH.compareTo(0.0)
        snap.optJSONArray("last7")?.optJSONObject(6)?.put("h", newToday)
        if (snap.optJSONObject("upcoming")?.has(date) == true) {
            if (newToday > 0) snap.getJSONObject("upcoming").put(date, newToday)
            else snap.getJSONObject("upcoming").remove(date)
        }
        snap.put("todayH", newToday)

        val month = snap.optJSONObject("month") ?: JSONObject()
        month.put("days", max(0, month.optInt("days") + attendance))
        month.put("h", max(0.0, round1(month.optDouble("h", 0.0) + delta)))
        snap.put("month", month)

        val months = snap.optJSONArray("months") ?: JSONArray()
        val m = month.optDouble("m", 1.0).toInt()
        if (m in 1..months.length()) {
            val old = months.optDouble(m - 1, 0.0)
            months.put(m - 1, round1(max(0.0, old + delta)))
            snap.put("months", months)
        }

        val yearAgg = snap.optJSONObject("yearAgg") ?: JSONObject()
        yearAgg.put("days", max(0, yearAgg.optInt("days") + attendance))
        yearAgg.put("h", max(0.0, round1(yearAgg.optDouble("h", 0.0) + delta)))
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
        // Widgets always follow the real current date, regardless of the year viewed in the App.
        val y = now.year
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

        val upcoming = JSONObject()
        var lastRec = ""
        for ((k, rec) in view.days) {
            val hours = Engine.hoursOf(view, k)
            if (hours <= 0.0) continue
            if (k <= t && k > lastRec) lastRec = k
            if (k > t && runCatching { LocalDate.parse(k) }.isSuccess) upcoming.put(k, hours)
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
        root.put("upcoming", upcoming)
        root.put("lastRec", lastRec)
        root.put("remind", remindObj)
        root.put("dark", dark)
        root.put("ts", System.currentTimeMillis().toDouble())
        return root.toString()
    }

    val dateFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
}
