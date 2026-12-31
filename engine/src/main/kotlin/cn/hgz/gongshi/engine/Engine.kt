package cn.hgz.gongshi.engine

import java.time.LocalDate
import java.time.YearMonth

/** A unit/job or an aggregated "all jobs" view that calculations can read. */
interface Ledger {
    val days: Map<String, DayRecord>
    val rates: List<Rate>
    val payouts: List<Payout>
    val deductions: List<Deduction>
    val rateOverride: Map<String, Double> get() = emptyMap()
    val centsOverride: Map<String, Double> get() = emptyMap()
}

object EmptyLedger : Ledger {
    override val days: Map<String, DayRecord> = emptyMap()
    override val rates: List<Rate> = emptyList()
    override val payouts: List<Payout> = emptyList()
    override val deductions: List<Deduction> = emptyList()
}

class MergedLedger(
    override val days: LinkedHashMap<String, DayRecord>,
    override val payouts: List<Payout>,
    override val deductions: List<Deduction>,
    override val rateOverride: Map<String, Double>,
    override val centsOverride: Map<String, Double>,
) : Ledger {
    override val rates: List<Rate> = emptyList()
}

data class MonthStats(
    val y: Int, val m: Int,
    val hours: Double, val days: Int,
    val avg: Double, val conv: Double, val cents: Double,
)

data class YearStats(
    val year: Int,
    val months: List<MonthStats>,
    val hours: Double,
    val days: Int,
    val payCents: Double,
    val paidCents: Double,
    val deductCents: Double,
    val deductCount: Int,
    val pendingCents: Double,
    val payCount: Int,
    val lastPay: String?,
    val conv: Double,
    val avg: Double,
)

data class RateSegment(
    val rate: Double,
    var hours: Double,
    var days: Int,
    var cents: Double,
    var from: String,
    var to: String,
)

data class DayHours(val date: String, val hours: Double)

data class Insights(
    val maxDay: DayHours?,
    val minDay: DayHours?,
    val over8: Int,
    val weekend: Int,
    val workDays: Int,
    val bestStreak: Int,
    val first: String?,
    val last: String?,
)

data class DeductSummary(val cents: Double, val count: Int)

data class CostMonth(
    val m: Int,
    val cents: Double,
    val days: Int,
    val values: Map<String, Double>,
)

data class CostStats(
    val year: Int,
    val names: List<String>,
    val months: List<CostMonth>,
    val total: Map<String, Double>,
    val cents: Double,
    val days: Int,
)

object Engine {
    const val STEPS = 2

    fun pad(n: Int): String = if (n < 10) "0$n" else n.toString()
    // Reuse immutable date keys across month/year, weekday, cost and rate scans.
    // Bound memory to one year per worker; never cache mutable ledger entries.
    private class DateKeys(val year: Int) {
        val months = Array(12) { m -> Array(31) { d -> "$year-${pad(m + 1)}-${pad(d + 1)}" } }
    }
    private val dates = ThreadLocal<DateKeys>()
    fun ds(y: Int, m: Int, d: Int): String {
        if (m !in 1..12 || d !in 1..31) return "$y-${pad(m)}-${pad(d)}"
        val keys = dates.get()?.takeIf { it.year == y } ?: DateKeys(y).also { dates.set(it) }
        return keys.months[m - 1][d - 1]
    }
    fun ymd(s: String): Triple<Int, Int, Int> {
        val p = s.split("-")
        return Triple(p.getOrNull(0)?.toIntOrNull() ?: 0, p.getOrNull(1)?.toIntOrNull() ?: 0, p.getOrNull(2)?.toIntOrNull() ?: 0)
    }
    fun daysInMonth(y: Int, m: Int): Int = try { YearMonth.of(y, m).lengthOfMonth() } catch (e: Exception) { 0 }
    fun weekdayCN(s: String): String {
        val p = ymd(s)
        val d = try { LocalDate.of(p.first, p.second, p.third) } catch (e: Exception) { return "周日" }
        return "周" + "日一二三四五六"[d.dayOfWeek.value % 7]
    }
    fun isWeekend(s: String): Boolean {
        val p = ymd(s)
        val d = try { LocalDate.of(p.first, p.second, p.third) } catch (e: Exception) { return false }
        val w = d.dayOfWeek.value % 7
        return w == 0 || w == 6
    }
    fun today(now: LocalDate = LocalDate.now()): String = ds(now.year, now.monthValue, now.dayOfMonth)

    fun hoursOf(st: Ledger, date: String): Double {
        val e = st.days[date] ?: return 0.0
        if (e.rawNumber) return 0.0
        val h = e.hours
        return if (h.isFinite()) h else 0.0
    }

    fun rateFor(st: Ledger, date: String): Double {
        val ov = st.rateOverride[date]
        if (ov != null) return ov
        var best: Rate? = null
        for (r in st.rates) {
            if (r.effectiveFrom <= date && (best == null || r.effectiveFrom >= best.effectiveFrom)) best = r
        }
        return best?.rate ?: 0.0
    }

    /** Opening rate includes any change effective on January 1. */
    fun yearRates(st: Ledger, year: Int): List<Rate> {
        val start = "$year-01-01"
        val opening = rateFor(st, start)
        val changes = st.rates.filter { it.effectiveFrom > start && it.effectiveFrom.startsWith("$year-") }
            .sortedBy { it.effectiveFrom }
        if (opening <= 0 && changes.isEmpty()) return emptyList()
        return listOf(Rate(start, opening)) + changes
    }

    fun replaceYearRates(job: Job, year: Int, rates: List<Rate>) {
        require(rates.all { it.effectiveFrom.startsWith("$year-") })
        job.rates.removeAll { it.effectiveFrom.startsWith("$year-") }
        job.rates.addAll(rates)
        job.rates.sortBy { it.effectiveFrom }
    }

    fun dayCents(st: Ledger, date: String): Double {
        val ov = st.centsOverride[date]
        if (ov != null) return ov
        val h = hoursOf(st, date)
        if (h == 0.0) return 0.0
        return h * jsRound(rateFor(st, date) * 100.0)
    }

    fun monthStats(st: Ledger, y: Int, m: Int): MonthStats {
        var tot = 0.0
        var days = 0
        var cents = 0.0
        val n = daysInMonth(y, m)
        for (d in 1..n) {
            val k = ds(y, m, d)
            val h = hoursOf(st, k)
            if (h > 0) {
                tot += h
                days++
                cents += dayCents(st, k)
            }
        }
        return MonthStats(y, m, tot, days, if (days > 0) tot / days else 0.0, tot / 8.0, cents)
    }

    fun deductOf(st: Ledger, y: Int?): DeductSummary {
        var sum = 0.0
        var cnt = 0
        for (d in st.deductions) {
            if (d.date.isEmpty()) continue
            if (y != null && !d.date.startsWith("$y-")) continue
            val a = jsRound((if (d.amount.isFinite()) d.amount else 0.0) * 100.0)
            if (a <= 0) continue
            sum += a
            cnt++
        }
        return DeductSummary(sum, cnt)
    }

    fun yearStats(st: Ledger, y: Int): YearStats {
        val months = ArrayList<MonthStats>(12)
        var totH = 0.0
        var totD = 0
        var cents = 0.0
        for (m in 1..12) {
            val s = monthStats(st, y, m)
            months.add(s)
            totH += s.hours
            totD += s.days
            cents += s.cents
        }
        var paidC = 0.0
        val pays = st.payouts.filter { it.date.startsWith("$y-") }.sortedBy { it.date }
        for (p in pays) paidC += jsRound((if (p.amount.isFinite()) p.amount else 0.0) * 100.0)
        val ded = deductOf(st, y)
        return YearStats(
            year = y, months = months,
            hours = totH, days = totD, payCents = cents,
            paidCents = paidC, deductCents = ded.cents, deductCount = ded.count,
            pendingCents = cents - paidC - ded.cents,
            payCount = pays.size,
            lastPay = pays.lastOrNull()?.date,
            conv = totH / 8.0,
            avg = if (totD > 0) totH / totD else 0.0,
        )
    }

    fun segments(st: Ledger, y: Int): List<RateSegment> {
        val map = LinkedHashMap<String, RateSegment>()
        val order = ArrayList<String>()
        for (m in 1..12) {
            val n = daysInMonth(y, m)
            for (d in 1..n) {
                val k = ds(y, m, d)
                val h = hoursOf(st, k)
                if (!(h > 0)) continue
                val r = rateFor(st, k)
                val key = jsToFixed(r, 2)
                val o = map[key]
                if (o == null) {
                    val seg = RateSegment(r, 0.0, 0, 0.0, k, k)
                    map[key] = seg
                    order.add(key)
                }
                val seg = map[key]!!
                seg.hours += h
                seg.days++
                seg.cents += dayCents(st, k)
                if (k < seg.from) seg.from = k
                if (k > seg.to) seg.to = k
            }
        }
        return order.map { map[it]!! }.sortedWith(compareBy { it.from })
    }

    fun insights(st: Ledger, y: Int, standard: Double = 8.0): Insights {
        var maxDay: DayHours? = null
        var minDay: DayHours? = null
        var over = 0
        var weekend = 0
        var workDays = 0
        var streak = 0
        var bestStreak = 0
        var first: String? = null
        var last: String? = null
        for (m in 1..12) {
            val n = daysInMonth(y, m)
            for (d in 1..n) {
                val k = ds(y, m, d)
                val h = hoursOf(st, k)
                if (h > 0) {
                    if (first == null) first = k
                    last = k
                    workDays++
                    if (maxDay == null || h > maxDay.hours) maxDay = DayHours(k, h)
                    if (minDay == null || h < minDay.hours) minDay = DayHours(k, h)
                    if (h > standard) over++
                    if (LocalDate.of(y, m, d).dayOfWeek.value >= 6) weekend++
                    streak++ // The loop already visits consecutive calendar dates, including leap days.
                    if (streak > bestStreak) bestStreak = streak
                } else {
                    streak = 0
                }
            }
        }
        return Insights(maxDay, minDay, over, weekend, workDays, bestStreak, first, last)
    }

    fun weekdayDist(st: Ledger, y: Int): DoubleArray {
        val arr = DoubleArray(7)
        for (m in 1..12) {
            val n = daysInMonth(y, m)
            for (d in 1..n) {
                val k = ds(y, m, d)
                val h = hoursOf(st, k)
                if (h > 0) {
                    val dow = LocalDate.of(y, m, d).dayOfWeek.value - 1
                    arr[dow] += h
                }
            }
        }
        return arr
    }

    fun jobs(st: WorkState): List<Job> = st.activeMember()?.jobs ?: emptyList()
    fun jobById(st: WorkState, id: String?): Job? = jobs(st).firstOrNull { it.id == id }
    fun jobById(jobs: List<Job>, id: String?): Job? = jobs.firstOrNull { it.id == id }

    fun activeJob(st: WorkState): Job? {
        val list = jobs(st)
        if (list.isEmpty()) return null
        if (st.meta.activeJob == TAG_ALL) return null
        return jobById(list, st.meta.activeJob) ?: list.first()
    }

    fun mergedJob(jobs: List<Job>): MergedLedger {
        val days = LinkedHashMap<String, DayRecord>()
        val cents = HashMap<String, Double>()
        val rateOf = HashMap<String, Double>()
        val pays = ArrayList<Payout>()
        val deds = ArrayList<Deduction>()
        for (j in jobs) {
            for ((k, e) in j.days) {
                if (e.rawNumber) continue
                val h = if (e.hours.isFinite()) e.hours else 0.0
                if (!(h > 0) && e.note.isEmpty() && e.costs.isNullOrEmpty()) continue
                val cur = days[k]
                if (cur != null) {
                    cur.hours = jsRound((cur.hours + h) * 10.0) / 10.0
                    if (e.note.isNotEmpty()) cur.note = if (cur.note.isNotEmpty()) cur.note + " · " + e.note else e.note
                } else {
                    days[k] = DayRecord(hours = h, note = e.note)
                }
                e.costs?.let { costs ->
                    val day = days.getValue(k)
                    val totals = day.costs ?: linkedMapOf<String, Double>().also { day.costs = it }
                    for ((tag, amount) in costs) {
                        totals[tag] = (jsRound((totals[tag] ?: 0.0) * 100) + jsRound(amount * 100)) / 100
                    }
                }
                if (h > 0) cents[k] = (cents[k] ?: 0.0) + dayCents(j, k)
            }
            pays.addAll(j.payouts)
            deds.addAll(j.deductions)
        }
        for (d in days.keys) {
            val hh = days[d]?.hours ?: 0.0
            rateOf[d] = if (hh > 0) ((cents[d] ?: 0.0) / hh) / 100.0 else 0.0
        }
        return MergedLedger(days, pays, deds, rateOf, cents)
    }

    fun viewOf(st: WorkState): Ledger {
        val list = jobs(st)
        if (list.isEmpty()) return EmptyLedger
        return if (st.meta.activeJob == TAG_ALL) mergedJob(list) else (activeJob(st) ?: list.first())
    }

    /**
     * Mirrors the 5.25 `state` object used by exportCSV / doPrint / buildXlsx:
     * its accessors expose days/payouts/deductions of the merged view but rates = []
     * and no _cents/_rateOf overrides, so the "全部" export shows 0 pay.
     */
    fun exportViewOf(st: WorkState): Ledger {
        val list = jobs(st)
        if (list.isEmpty()) return EmptyLedger
        return if (st.meta.activeJob == TAG_ALL) {
            val m = mergedJob(list)
            MergedLedger(m.days, m.payouts, m.deductions, emptyMap(), emptyMap())
        } else (activeJob(st) ?: list.first())
    }

    fun costOf(st: Ledger, date: String): Map<String, Double> {
        val e = st.days[date] ?: return emptyMap()
        if (e.costs != null) return e.costs!!
        if (e.tags != null) return e.tags!!.associateWith { 0.0 }
        return emptyMap()
    }

    fun dayCostCents(st: Ledger, date: String): Double {
        var sum = 0.0
        for (v in costOf(st, date).values) {
            val c = jsRound((if (v.isFinite()) v else 0.0) * 100.0)
            if (c > 0) sum += c
        }
        return sum
    }

    fun costStats(st: Ledger, y: Int, names: List<String> = COST_NAMES): CostStats {
        val total = LinkedHashMap<String, Double>()
        for (n in names) total[n] = 0.0
        val months = ArrayList<CostMonth>()
        var outCents = 0.0
        var outDays = 0
        for (m in 1..12) {
            var rowCents = 0.0
            var rowDays = 0
            val values = LinkedHashMap<String, Double>()
            for (n in names) values[n] = 0.0
            val n = daysInMonth(y, m)
            for (d in 1..n) {
                val k = ds(y, m, d)
                val c = costOf(st, k)
                if (c.isEmpty()) continue
                var any = false
                for (nm in names) {
                    val v = jsRound((c[nm] ?: 0.0) * 100.0)
                    if (v > 0) {
                        values[nm] = (values[nm] ?: 0.0) + v
                        rowCents += v
                        any = true
                    }
                }
                if (any) rowDays++
            }
            for (nm in names) total[nm] = (total[nm] ?: 0.0) + (values[nm] ?: 0.0)
            outCents += rowCents
            outDays += rowDays
            months.add(CostMonth(m, rowCents, rowDays, values))
        }
        return CostStats(y, names.toList(), months, total, outCents, outDays)
    }

    fun money(c: Double): String {
        val rounded = if (c.isNaN() || c.isInfinite()) 0L else jsRound(c).toLong()
        val neg = rounded < 0
        val abs = kotlin.math.abs(rounded)
        val whole = abs / 100
        val frac = abs % 100
        val s = whole.toString().reversed().chunked(3).joinToString(",").reversed()
        return (if (neg) "-¥" else "¥") + s + "." + pad(frac.toInt())
    }

    fun moneyPlain(c: Double): String {
        val rounded = if (c.isNaN() || c.isInfinite()) 0L else jsRound(c).toLong()
        val neg = rounded < 0
        val abs = kotlin.math.abs(rounded)
        return (if (neg) "-" else "") + (abs / 100) + "." + pad((abs % 100).toInt())
    }

    fun hours(h: Double): String {
        val tenths = if (h.isNaN() || h.isInfinite()) 0L else jsRound(h * 10.0).toLong()
        val neg = tenths < 0
        val abs = kotlin.math.abs(tenths)
        return (if (neg) "-" else "") + (abs / 10) + "." + (abs % 10)
    }

    fun hoursShort(h: Double): String {
        val tenths = if (h.isNaN() || h.isInfinite()) 0L else jsRound(h * 10.0).toLong()
        val neg = tenths < 0
        val abs = kotlin.math.abs(tenths)
        return if (abs % 10 == 0L) (if (neg) "-" else "") + (abs / 10)
        else (if (neg) "-" else "") + (abs / 10) + "." + (abs % 10)
    }

    fun timeFromMs(ms: Long): String {
        val t = kotlin.math.max(0L, ms / 1000L)
        return pad((t / 3600).toInt()) + ":" + pad(((t % 3600) / 60).toInt()) + ":" + pad((t % 60).toInt())
    }

    fun clampStep(h: Double): Double = kotlin.math.max(0.0, jsRound(h * STEPS) / STEPS)

    fun sanitize(h: Double): Double {
        val base = if (h.isFinite()) h else 0.0
        val v = jsRound(base * 10.0) / 10.0
        return kotlin.math.max(0.0, kotlin.math.min(24.0, v))
    }
}

// -------- JSON encoders matching 5.25 Engine return shapes (for goldens / export) --------
fun MonthStats.toJson(): JsonValue.Obj = jsonObj(
    "y" to jsonInt(y), "m" to jsonInt(m), "hours" to jsonNum(hours), "days" to jsonInt(days),
    "avg" to jsonNum(avg), "conv" to jsonNum(conv), "cents" to jsonNum(cents),
)

fun YearStats.toJson(): JsonValue.Obj = jsonObj(
    "year" to jsonInt(year),
    "months" to JsonValue.Arr(months.map { it.toJson() as JsonValue }.toMutableList()),
    "hours" to jsonNum(hours), "days" to jsonInt(days), "payCents" to jsonNum(payCents),
    "paidCents" to jsonNum(paidCents), "deductCents" to jsonNum(deductCents),
    "deductCount" to jsonInt(deductCount), "pendingCents" to jsonNum(pendingCents),
    "payCount" to jsonInt(payCount), "lastPay" to jsonStr(lastPay),
    "conv" to jsonNum(conv), "avg" to jsonNum(avg),
)

fun RateSegment.toJson(): JsonValue.Obj = jsonObj(
    "rate" to jsonNum(rate), "hours" to jsonNum(hours), "days" to jsonInt(days),
    "cents" to jsonNum(cents), "from" to jsonStr(from), "to" to jsonStr(to),
)

fun DayHours.toJson(): JsonValue.Obj = jsonObj("date" to jsonStr(date), "hours" to jsonNum(hours))

fun Insights.toJson(): JsonValue.Obj = jsonObj(
    "maxDay" to (maxDay?.toJson() ?: JsonValue.Null),
    "minDay" to (minDay?.toJson() ?: JsonValue.Null),
    "over8" to jsonInt(over8), "weekend" to jsonInt(weekend), "workDays" to jsonInt(workDays),
    "bestStreak" to jsonInt(bestStreak), "first" to jsonStr(first), "last" to jsonStr(last),
)

fun CostStats.toJson(): JsonValue.Obj {
    val totalObj = JsonValue.Obj()
    for (n in names) totalObj.fields[n] = jsonNum(total[n] ?: 0.0)
    val monthsArr = JsonValue.Arr()
    for (cm in months) {
        val o = JsonValue.Obj()
        o.fields["m"] = jsonInt(cm.m)
        o.fields["cents"] = jsonNum(cm.cents)
        o.fields["days"] = jsonInt(cm.days)
        for (n in names) o.fields[n] = jsonNum(cm.values[n] ?: 0.0)
        monthsArr.items.add(o)
    }
    return jsonObj(
        "year" to jsonInt(year),
        "names" to JsonValue.Arr(names.map { JsonValue.Str(it) as JsonValue }.toMutableList()),
        "months" to monthsArr, "total" to totalObj,
        "cents" to jsonNum(cents), "days" to jsonInt(days),
    )
}

fun Engine.viewMetricsJson(ledger: Ledger, y: Int): JsonValue.Obj = jsonObj(
    "yearStats" to Engine.yearStats(ledger, y).toJson(),
    "segments" to JsonValue.Arr(Engine.segments(ledger, y).map { it.toJson() as JsonValue }.toMutableList()),
    "insights" to Engine.insights(ledger, y).toJson(),
    "weekdayDist" to JsonValue.Arr(Engine.weekdayDist(ledger, y).map { jsonNum(it) }.toMutableList()),
    "costStats" to Engine.costStats(ledger, y, COST_NAMES).toJson(),
)
