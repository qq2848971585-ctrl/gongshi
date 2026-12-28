package cn.hgz.gongshi.engine

/** One month column of the printed attendance table. */
data class PrintMonth(
    val month: Int,
    val hours: Double,
    val cents: Double,
    val hoursText: String,
    val moneyText: String,
)

/** One day cell in the printed attendance table. */
data class PrintCell(
    val text: String,
    val highlight: Boolean,
)

data class PrintRow(
    val day: Int,
    val cells: List<PrintCell>,
)

/**
 * Platform-independent print/PDF content for the yearly attendance sheet.
 * Mirrors the DOM built by 5.25 `doPrint`; HTML and native PDF renderers
 * consume the same data so both stay equivalent.
 */
data class PrintSpec(
    val year: Int,
    val title: String,
    val meta: String,
    val months: List<PrintMonth>,
    val rows: List<PrintRow>,
    val totalLabel: String,
    val totalHours: List<String>,
    val payLabel: String,
    val totalPay: List<String>,
)

object PrintSpecBuilder {
    fun build(state: WorkState): PrintSpec {
        val y = state.profile.year
        val view = Engine.exportViewOf(state)
        val ys = Engine.yearStats(view, y)
        val months = ys.months.map { s ->
            PrintMonth(
                month = s.m,
                hours = s.hours,
                cents = s.cents,
                hoursText = Engine.hours(s.hours),
                moneyText = Engine.moneyPlain(s.cents),
            )
        }
        val rows = ArrayList<PrintRow>(31)
        for (d in 1..31) {
            val cells = ArrayList<PrintCell>(12)
            for (m in 1..12) {
                val n = Engine.daysInMonth(y, m)
                val h = if (d <= n) Engine.hoursOf(view, Engine.ds(y, m, d)) else 0.0
                cells.add(PrintCell(text = if (h > 0) Engine.hoursShort(h) else "", highlight = h > 8))
            }
            rows.add(PrintRow(d, cells))
        }

        val memberCount = state.members.size
        val jobCount = state.activeMember()?.jobs?.size ?: 0
        val jobName = if (state.isAllJobs()) "全部" else (Engine.activeJob(state)?.name ?: "")
        val title = StringBuilder()
        if (memberCount > 1) title.append(state.activeMemberName()).append("　")
        title.append(state.activeMemberName()).append("　工时记录表")
        if (jobCount > 1) title.append("　").append(jobName)
        title.append("　").append(y).append(" 年")

        val cs = Engine.costStats(view, y, COST_NAMES)
        val meta = StringBuilder("全年 ").append(Engine.hours(ys.hours))
            .append(" 小时 · 出勤 ").append(ys.days).append(" 天 · 应得 ")
            .append(Engine.money(ys.payCents)).append(" · 已发 ").append(Engine.money(ys.paidCents))
            .append(" · 待发 ").append(Engine.money(ys.pendingCents))
        if (cs.cents > 0) meta.append(" · 报销 ").append(Engine.money(cs.cents))

        return PrintSpec(
            year = y,
            title = title.toString(),
            meta = meta.toString(),
            months = months,
            rows = rows,
            totalLabel = "合计",
            totalHours = ys.months.map { Engine.hours(it.hours) },
            payLabel = "工资",
            totalPay = ys.months.map { Engine.moneyPlain(it.cents) },
        )
    }
}
