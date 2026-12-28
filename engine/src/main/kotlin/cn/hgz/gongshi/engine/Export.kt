package cn.hgz.gongshi.engine

import java.time.LocalDate
import java.util.Locale

object Exporter {
    private const val TAGS = "路费,吃饭,住宿,工地,充电,加油"
    private val TAG_LIST = COST_NAMES

    private fun cell(v: Any?, s: Int = 8): XlsxCell = XlsxCell(v, s)
    private fun T(v: Any?, s: Int = 8) = cell(v, s)
    private fun H(v: Any?) = cell(v, 2)
    private fun N(v: Any?, s: Int = 3) = cell(v, s)

    private fun escHtml(s: String): String =
        s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    private fun yuan(c: Double): Double = jsRound(c) / 100.0
    private fun row(vararg cells: XlsxCell?): MutableList<XlsxCell?> = cells.toMutableList()
    private fun MutableList<XlsxCell?>.addCell(c: XlsxCell?) { add(c) }

    /** 7-sheet workbook generated purely in Kotlin (fallback / gold-standard output). */
    fun buildXlsx(state: WorkState, buildLabel: String = "6.0"): ByteArray {
        val y = state.profile.year
        val view = Engine.exportViewOf(state)
        val name = state.activeMemberName()
        val ys = Engine.yearStats(view, y)
        val rsort = view.rates.sortedWith { a, b -> if (a.effectiveFrom < b.effectiveFrom) -1 else 1 }
        val base = if (rsort.isNotEmpty()) rsort[0].rate else 0.0
        val last = if (rsort.size > 1) rsort.last() else null

        // Sheet 1 工时记录
        val s1 = ArrayList<List<XlsxCell?>>()
        s1.add(row(T("$name　工时记录表　$y 年", 1)))
        s1.add(ArrayList())
        s1.add(row(H("姓名"), T(name), null, H("年份"), cell(y, 5)))
        s1.add(
            row(
                H("原时薪"), cell(base, 4), null, H("调薪后时薪"),
                if (last != null) cell(last.rate, 4) else T("—"), null, H("调薪日"),
                if (last != null) T(last.effectiveFrom) else T("—")
            )
        )
        s1.add(ArrayList())
        val head = ArrayList<XlsxCell?>()
        head.add(H("日期"))
        for (m in 1..12) head.add(H("${m}月"))
        head.add(H("合计"))
        s1.add(head)
        for (d in 1..31) {
            val r = ArrayList<XlsxCell?>()
            r.add(cell(d, 5))
            var tot = 0.0
            for (m in 1..12) {
                val k = Engine.ds(y, m, d)
                val h = if (d <= Engine.daysInMonth(y, m)) Engine.hoursOf(view, k) else 0.0
                if (h > 0) {
                    r.add(N(h))
                    tot += h
                } else r.add(null)
            }
            r.add(cell(jsRound(tot * 10.0) / 10.0, 6))
            s1.add(r)
        }
        val foot = ArrayList<XlsxCell?>()
        foot.add(cell("总计", 6))
        var grand = 0.0
        for (m in 1..12) {
            val ms = Engine.monthStats(view, y, m)
            foot.add(cell(ms.hours, 6))
            grand += ms.hours
        }
        foot.add(cell(jsRound(grand * 10.0) / 10.0, 6))
        s1.add(foot)
        s1.add(ArrayList())
        s1.add(row(H("全年总工时"), N(ys.hours), null, H("出勤天数"), cell(ys.days, 5)))
        s1.add(row(H("应得合计"), cell(yuan(ys.payCents), 4), null, H("已发"), cell(yuan(ys.paidCents), 4)))
        s1.add(row(H("待发"), cell(yuan(ys.pendingCents), 4), null, H("发薪次数"), cell(ys.payCount, 5)))
        if (ys.deductCents > 0) {
            s1.add(row(H("扣款合计"), cell(yuan(ys.deductCents), 4), null, H("扣款笔数"), cell(ys.deductCount, 5)))
        }

        // Sheet 2 月度汇总
        val s2 = ArrayList<List<XlsxCell?>>()
        s2.add(row(T("月度汇总　$y 年", 1)))
        s2.add(ArrayList())
        s2.add(row(H("月份"), H("工时合计(h)"), H("出勤天数"), H("日均(h)"), H("折算天数(8h)"), H("应得工资(元)"), H("占全年")))
        for (x in ys.months) {
            s2.add(
                row(
                    T("${x.m} 月"), N(x.hours), cell(x.days, 5),
                    if (x.days > 0) N(jsRound(x.avg * 10.0) / 10.0) else T("—"),
                    N(jsRound(x.conv * 10000.0) / 10000.0),
                    cell(yuan(x.cents), 4),
                    if (ys.hours != 0.0) T(jsToFixed(x.hours / ys.hours * 100.0, 1) + "%") else T("—")
                )
            )
        }
        s2.add(
            row(
                cell("合计", 6), cell(ys.hours, 6), cell(ys.days, 6),
                N(jsRound(ys.avg * 10.0) / 10.0), cell(jsRound(ys.conv * 10000.0) / 10000.0, 6),
                cell(yuan(ys.payCents), 7), cell("100%", 6)
            )
        )

        // Sheet 3 每日备注
        val s3 = ArrayList<List<XlsxCell?>>()
        s3.add(row(T("每日备注　$y 年", 1)))
        s3.add(ArrayList())
        val h3 = ArrayList<XlsxCell?>()
        h3.addAll(listOf(H("日期"), H("星期"), H("工时"), H("时薪"), H("工资"), H("发薪(元)")))
        for (t in TAG_LIST) h3.add(H(t))
        h3.add(H("备注"))
        s3.add(h3)
        val days = view.days.keys.filter { k ->
            Engine.hoursOf(view, k) > 0 || !(view.days[k]?.note ?: "").isEmpty()
        }.sorted()
        for (k in days) {
            val e = view.days[k]
            val h = Engine.hoursOf(view, k)
            val rate = Engine.rateFor(view, k)
            var pay = 0.0
            for (p in view.payouts) if (p.date == k) pay += p.amount
            val dCost = Engine.costOf(view, k)
            val r3 = ArrayList<XlsxCell?>()
            r3.add(T(k))
            r3.add(T(Engine.weekdayCN(k)))
            r3.add(if (h > 0) N(h) else null)
            r3.add(cell(rate, 4))
            r3.add(cell(yuan(Engine.dayCents(view, k)), 4))
            r3.add(if (pay != 0.0) cell(pay, 4) else null)
            var sumC = 0.0
            for (t in TAG_LIST) {
                val v = dCost[t] ?: 0.0
                if (v > 0) {
                    r3.add(cell(v, 4))
                    sumC += v
                } else r3.add(null)
            }
            r3.add(if (sumC > 0) cell(sumC, 4) else null)
            r3.add(T(e?.note ?: "", 8))
            s3.add(r3)
        }

        // Sheet 4 发薪记录
        val s4 = ArrayList<List<XlsxCell?>>()
        s4.add(row(T("发薪记录　$y 年", 1)))
        s4.add(ArrayList())
        s4.add(row(H("序号"), H("发薪日期"), H("金额(元)"), H("方式"), H("说明")))
        val pays = view.payouts.sortedWith { a, b -> if (a.date < b.date) -1 else 1 }
        var paidTotal = 0.0
        pays.forEachIndexed { idx, p ->
            val m = p.amount
            paidTotal += m
            s4.add(row(cell(idx + 1, 5), T(p.date), cell(m, 4), T(p.method, 8), T(p.note, 8)))
        }
        s4.add(row(cell("合计", 6), null, cell(paidTotal, 7), T("共 ${pays.size} 次", 6), null))

        // Sheet 5 扣款项
        val s5 = ArrayList<List<XlsxCell?>>()
        s5.add(row(T("扣款项　$y 年", 1)))
        s5.add(ArrayList())
        s5.add(row(H("序号"), H("日期"), H("类型"), H("金额(元)"), H("备注")))
        val deds = view.deductions.filter { it.date.startsWith("$y-") }
            .sortedWith { a, b -> if (a.date < b.date) -1 else 1 }
        var dedTotal = 0.0
        deds.forEachIndexed { idx, p ->
            dedTotal += p.amount
            s5.add(row(cell(idx + 1, 5), T(p.date), T(p.kind.ifEmpty { "其它" }, 8), cell(p.amount, 4), T(p.note, 8)))
        }
        s5.add(row(cell("合计", 6), null, T("共 ${deds.size} 笔", 6), cell(dedTotal, 7), null))

        // Sheet 6 报销项目
        val ts = Engine.costStats(view, y, TAG_LIST)
        val s7 = ArrayList<List<XlsxCell?>>()
        s7.add(row(T("报销项目　$y 年", 1)))
        s7.add(ArrayList())
        val h7 = ArrayList<XlsxCell?>()
        h7.add(H("月份"))
        for (t in TAG_LIST) h7.add(H("$t(元)"))
        h7.add(H("本月合计"))
        h7.add(H("有天数的天数"))
        s7.add(h7)
        for (cm in ts.months) {
            val r = ArrayList<XlsxCell?>()
            r.add(T("${cm.m} 月"))
            for (t in TAG_LIST) r.add(cell(yuan(cm.values[t] ?: 0.0), 4))
            r.add(cell(yuan(cm.cents), 4))
            r.add(cell(cm.days, 5))
            s7.add(r)
        }
        val tot7 = ArrayList<XlsxCell?>()
        tot7.add(cell("合计", 6))
        for (t in TAG_LIST) tot7.add(cell(yuan(ts.total[t] ?: 0.0), 7))
        tot7.add(cell(yuan(ts.cents), 7))
        tot7.add(cell(ts.days, 7))
        s7.add(tot7)

        // Sheet 7 使用说明
        val s6 = ArrayList<List<XlsxCell?>>()
        s6.add(row(T("使用说明", 1)))
        s6.add(ArrayList())
        val instructions = listOf(
            "① 工时记录" to "行是 1–31 日，列是 1–12 月，格子里是当天工时；灰色合计行为该月总计。",
            "② 调薪" to "「原时薪 / 调薪后时薪 / 调薪日」在 App 的工资页设置，本表按日期自动分档。",
            "③ 每日备注" to "工时、时薪、工资、发薪都会自动带出，备注列是你在 App 里写的当日情况。",
            "④ 发薪记录" to "记录每次实际到账，App 里的「待发」= 应得合计 − 已发合计 − 扣款合计。",
            "⑤ 扣款项" to "借支、餐费、社保等从工资里扣掉的部分，按日期列出，末行是合计。",
            "⑥ 报销项目" to "路费 / 吃饭 / 住宿 / 工地 / 充电 / 加油 按天填金额；「每日备注」表 G–L 列是当天各项，M 列是当天合计，本表按月汇总。",
            "⑦ 来源" to "本文件由「工时」App 一键导出，数据即 App 内的当前数据（构建 $buildLabel）。"
        )
        for ((a, b) in instructions) {
            s6.add(row(cell(a, 6), cell(b, 8)))
            s6.add(ArrayList())
        }

        val widths12 = ArrayList<Double>()
        widths12.add(7.0)
        repeat(12) { widths12.add(6.0) }
        widths12.add(9.0)

        return XlsxWriter.build(
            listOf(
                XlsxSheetSpec("工时记录", widths12, s1, listOf("A1:N1"), mapOf(0 to 26.0, 5 to 20.0)),
                XlsxSheetSpec("月度汇总", listOf(10.0, 13.0, 11.0, 10.0, 15.0, 15.0, 10.0), s2, listOf("A1:G1"), mapOf(0 to 26.0, 2 to 20.0)),
                XlsxSheetSpec("每日备注", listOf(13.0, 8.0, 8.0, 10.0, 12.0, 11.0, 9.0, 9.0, 9.0, 9.0, 9.0, 9.0, 11.0, 30.0), s3, listOf("A1:N1"), mapOf(0 to 26.0, 2 to 20.0)),
                XlsxSheetSpec("发薪记录", listOf(7.0, 13.0, 13.0, 12.0, 24.0), s4, listOf("A1:E1"), mapOf(0 to 26.0, 2 to 20.0)),
                XlsxSheetSpec("扣款项", listOf(7.0, 13.0, 12.0, 13.0, 24.0), s5, listOf("A1:E1"), mapOf(0 to 26.0, 2 to 20.0)),
                XlsxSheetSpec("报销项目", listOf(9.0, 11.0, 11.0, 11.0, 11.0, 11.0, 11.0, 12.0, 15.0), s7, listOf("A1:I1"), mapOf(0 to 26.0, 2 to 20.0)),
                XlsxSheetSpec("使用说明", listOf(16.0, 78.0), s6, listOf("A1:B1"), mapOf(0 to 26.0))
            )
        )
    }

    /** CSV text (BOM included), matching 5.25 exportCSV. */
    fun buildCsv(state: WorkState, fileNameToday: String = Engine.today()): String {
        val view = Engine.exportViewOf(state)
        val lines = ArrayList<String>()
        lines.add("日期,星期,工时,时薪,工资,发薪,备注")
        val keys = view.days.keys.filter { k ->
            Engine.hoursOf(view, k) > 0 || !(view.days[k]?.note ?: "").isEmpty()
        }.sorted()
        for (k in keys) {
            val e = view.days[k]
            val h = Engine.hoursOf(view, k)
            val r = Engine.rateFor(view, k)
            var pay = 0.0
            for (p in view.payouts) if (p.date == k) pay += p.amount
            lines.add(
                listOf(
                    k,
                    Engine.weekdayCN(k),
                    formatJsNumber(h),
                    Engine.moneyPlain(jsRound(r * 100.0)),
                    Engine.moneyPlain(Engine.dayCents(view, k)),
                    if (pay != 0.0) formatJsNumber(pay) else "",
                    "\"" + (e?.note ?: "").replace("\"", "\"\"") + "\""
                ).joinToString(",")
            )
        }
        return "\uFEFF" + lines.joinToString("\n")
    }

    fun csvFileName(state: WorkState, today: String = Engine.today()): String = "工时明细_$today.csv"

    /** HTML fragment inserted into #printroot, matching 5.25 doPrint. */
    fun buildPrintHtml(state: WorkState): String {
        val spec = PrintSpecBuilder.build(state)
        val sb = StringBuilder()
        sb.append("<h1>").append(escHtml(spec.title)).append("</h1>")
        sb.append("<div class=\"meta\">").append(escHtml(spec.meta)).append("</div>")
        sb.append("<table><thead><tr><th style=\"width:44pt\">日期</th>")
        for (m in spec.months) sb.append("<th>").append(m.month).append("月</th>")
        sb.append("</tr></thead><tbody>")
        for (row in spec.rows) {
            sb.append("<tr><td>").append(row.day).append("</td>")
            for (c in row.cells) {
                sb.append("<td class=\"").append(if (c.highlight) "b" else "").append("\">")
                sb.append(escHtml(c.text))
                sb.append("</td>")
            }
            sb.append("</tr>")
        }
        sb.append("</tbody><tfoot><tr><td>").append(spec.totalLabel).append("</td>")
        for (t in spec.totalHours) sb.append("<td>").append(escHtml(t)).append("</td>")
        sb.append("</tr><tr><td>").append(spec.payLabel).append("</td>")
        for (t in spec.totalPay) sb.append("<td>").append(escHtml(t)).append("</td>")
        sb.append("</tr></tfoot></table>")
        return sb.toString()
    }

    // ---------------- template.xlsx payload ----------------

    private fun payloadOf(v: Ledger, y: Int, name: String): JsonValue.Obj {
        val rs = v.rates.sortedWith { a, b -> if (a.effectiveFrom < b.effectiveFrom) -1 else 1 }
        val days = JsonValue.Obj()
        val notes = JsonValue.Obj()
        val costs = JsonValue.Obj()
        for ((k, e) in v.days) {
            if (!k.startsWith("$y-")) continue
            if (e.rawNumber) continue
            if (e.hours > 0) days.fields[k] = jsonNum(e.hours)
            if (e.note.isNotEmpty()) notes.fields[k] = jsonStr(e.note)
            if (e.costs != null) {
                val cc = JsonValue.Obj()
                for (t in TAG_LIST) {
                    val x = e.costs!![t] ?: 0.0
                    if (x > 0) cc.fields[t] = jsonNum(jsRound(x * 100.0) / 100.0)
                }
                if (cc.fields.isNotEmpty()) costs.fields[k] = cc
            }
        }
        val payouts = JsonValue.Arr()
        for (p in v.payouts) {
            if (!p.date.startsWith("$y-")) continue
            payouts.items.add(jsonObj("date" to jsonStr(p.date), "amount" to jsonNum(p.amount)))
        }
        val deductions = JsonValue.Arr()
        for (p in v.deductions) {
            if (!p.date.startsWith("$y-")) continue
            deductions.items.add(
                jsonObj(
                    "date" to jsonStr(p.date), "amount" to jsonNum(p.amount),
                    "kind" to jsonStr(p.kind.ifEmpty { "其它" }), "note" to jsonStr(p.note)
                )
            )
        }
        return jsonObj(
            "name" to jsonStr(name),
            "base" to jsonNum(if (rs.isNotEmpty()) rs[0].rate else 0.0),
            "newRate" to jsonNum(if (rs.size > 1) rs.last().rate else 0.0),
            "switchDate" to jsonStr(if (rs.size > 1) rs.last().effectiveFrom else ""),
            "days" to days,
            "notes" to notes,
            "costs" to costs,
            "payouts" to payouts,
            "deductions" to deductions,
        )
    }

    /** Payload passed to TemplateXlsx (same shape as 5.25 tplPayload). */
    fun templatePayload(state: WorkState): JsonValue.Obj {
        val y = state.profile.year
        val view = Engine.viewOf(state)
        val cur = payloadOf(view, y, state.activeMemberName())
        cur.fields["year"] = jsonInt(y)
        cur.fields["job"] = jsonStr(if (state.isAllJobs()) "全部" else (Engine.activeJob(state)?.name ?: ""))
        cur.fields["member"] = jsonStr(state.activeMemberName())
        cur.fields["tagNames"] = JsonValue.Arr(TAG_LIST.map { JsonValue.Str(it) as JsonValue }.toMutableList())
        val jobs = JsonValue.Arr()
        for (j in Engine.jobs(state)) {
            val o = payloadOf(j, y, j.name)
            o.fields["color"] = jsonStr(j.color)
            jobs.items.add(o)
        }
        cur.fields["jobs"] = jobs
        return cur
    }

    fun buildTemplateXlsx(state: WorkState, template: ByteArray): ByteArray =
        TemplateXlsx.buildFrom(template, templatePayload(state))
}
