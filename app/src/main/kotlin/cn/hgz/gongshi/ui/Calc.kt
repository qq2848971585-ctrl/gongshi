package cn.hgz.gongshi.ui

import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.Goal
import cn.hgz.gongshi.engine.Ledger
import cn.hgz.gongshi.engine.Member
import java.time.LocalDate
import kotlin.math.floor
import kotlin.math.roundToLong

fun todayStr(): String = Engine.today()

fun jsonEscape(s: String): String = s

/** Mirrors 5.25 goalOf(y, m): the active member's goal applies when month is empty or matches YYYY-MM. */
fun goalOf(member: Member?, y: Int, m: Int): Goal? {
    val g = member?.goal ?: return null
    if (!(g.value > 0)) return null
    if (g.month.isNotEmpty() && g.month != "$y-${Engine.pad(m)}") return null
    return g
}

class GoalProgress(val cur: Double, val target: Double, val pct: Float, val raw: Float, val done: Boolean)

fun goalProgress(g: Goal?, msHours: Double, msCents: Double): GoalProgress? {
    if (g == null || !(g.value > 0)) return null
    val cur = if (g.type == "money") msCents / 100.0 else msHours
    val raw = (cur / g.value).toFloat()
    return GoalProgress(cur, g.value, raw.coerceIn(0f, 1f), raw, raw >= 1f)
}

class Forecast(
    val ok: Boolean,
    val h: Double,
    val left: Int,
    val days: Int,
    val avg: Double,
    val attend: Double,
    val attendH: Double,
    val allH: Double,
    val paceH: Double,
    val rate: Double,
)

/** Mirrors 5.25 forecast(now) for the current calendar month. */
fun forecastFor(ledger: Ledger, now: LocalDate = LocalDate.now()): Forecast {
    val y = now.year
    val m = now.monthValue
    val today = now.dayOfMonth
    val dim = Engine.daysInMonth(y, m)
    val left = dim - today
    var h = 0.0
    var n = 0
    for (d in 1..today) {
        val k = Engine.ds(y, m, d)
        val v = Engine.hoursOf(ledger, k)
        if (v > 0) {
            h += v
            n++
        }
    }
    if (n == 0) return Forecast(false, 0.0, left, 0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)
    val avg = h / n
    val attend = n.toDouble() / today
    val addAttend = avg * left * attend
    val addAll = avg * left
    return Forecast(
        ok = true, h = h, left = left, days = n, avg = avg, attend = attend,
        attendH = h + addAttend, allH = h + addAll, paceH = h + addAll,
        rate = Engine.rateFor(ledger, Engine.today(now)),
    )
}

fun thousands(n: Double): String {
    val s = kotlin.math.round(n).toLong().toString()
    val neg = s.startsWith("-")
    val digits = if (neg) s.substring(1) else s
    val out = StringBuilder()
    for (i in digits.indices) {
        if (i > 0 && (digits.length - i) % 3 == 0) out.append(',')
        out.append(digits[i])
    }
    return if (neg) "-$out" else out.toString()
}

/** Mirrors 5.25 forecastLine(f) with active member's recurring goal tail. */
fun forecastLine(f: Forecast, member: Member?, now: LocalDate = LocalDate.now()): String {
    if (!f.ok) return "本月还没记录，先记一笔再看预测"
    val cur = f.h
    val tgt = f.attendH
    val moneyCents = kotlin.math.round(tgt * 2) * kotlin.math.round(f.rate * 100) / 2.0
    val g = member?.goal
    val tail = if (g != null && g.value > 0 && g.month.isEmpty()) {
        if (g.type == "hours") {
            val need = g.value - cur
            if (need > 0) " · 还差 ${Engine.hours(need)} h 到目标" else " · 已超目标 ${Engine.hours(-need)} h"
        } else {
            val needM = g.value - moneyCents / 100.0
            if (needM > 0) " · 还差 ¥${thousands(needM)}" else " · 已超目标"
        }
    } else ""
    return "月底预计 ${Engine.hours(tgt)} h · ${Engine.money(moneyCents)}$tail"
}

fun plainNum(v: Double): String {
    val rounded = kotlin.math.round(v)
    return if (kotlin.math.abs(v - rounded) < 1e-9) rounded.toLong().toString() else v.toString()
}

fun daysInMonth(y: Int, m: Int): Int = Engine.daysInMonth(y, m)

/** Find the most recent rate change within the profile year that is after January. */
fun rateSwitchInYear(ledger: Ledger, year: Int): Pair<String, Float>? {
    var best: String? = null
    for (r in ledger.rates) {
        val p = Engine.ymd(r.effectiveFrom)
        if (p.first == year && p.second > 1) {
            best = r.effectiveFrom
        }
    }
    val d = best ?: return null
    val p = Engine.ymd(d)
    val pct = ((p.second - 1 + (p.third - 1) / 31.0) / 12.0).toFloat()
    return d to pct
}
