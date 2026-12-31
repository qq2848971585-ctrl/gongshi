package cn.hgz.gongshi.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportCachedTotalsTest {
    @Test
    fun templateCachedSummaryMatchesLedgerOnEverySheet() {
        val st = defaultState(2026)
        val job = st.activeJob()!!
        job.rates.clear()
        job.rates.add(Rate("2026-01-01", 20.0))
        job.rates.add(Rate("2026-10-27", 21.0))
        job.days["2026-04-01"] = DayRecord(8.0)
        job.days["2026-11-13"] = DayRecord(9.5, "", linkedMapOf("路费" to 34.0, "充电" to 22.0))
        job.days["2026-11-22"] = DayRecord(11.0, "", linkedMapOf("吃饭" to 12.0))
        job.days["2026-11-24"] = DayRecord(6.0, "夜班", linkedMapOf("路费" to 34.0))
        job.days["2026-12-31"] = DayRecord(8.0)
        job.payouts.add(Payout(date = "2026-11-20", amount = 300.0))
        val template = javaClass.getResourceAsStream("/golden/template.xlsx")!!.readBytes()
        val bytes = TemplateXlsx.buildFrom(template, Exporter.templatePayload(st), 11)
        val wb = XlsxReader.parseWorkbook(bytes)
        val ws = wb.sheets["工时记录"]!!

        for (m in 1..12) {
            var h = 0.0
            for (d in 1..31) {
                val dim = java.time.YearMonth.of(2026, m).lengthOfMonth()
                val v = if (d <= dim) ws.get(2 + d, 8 + m).toDoubleOrNull() ?: 0.0 else 0.0
                h += v
            }
            assertEquals("month $m total", h, ws.get(34, 8 + m).toDouble(), 0.0001)
        }
        assertEquals("42.5", ws.get(9, 2))
        assertEquals("5", ws.get(9, 4))
        assertEquals("26.5", ws.get(9, 6))
        assertEquals("8", ws.get(22, 3))   // April glance
        assertEquals("26.5", ws.get(21, 7)) // November glance
        assertEquals("160", ws.get(12, 2))
        assertEquals("724.5", ws.get(12, 4))
        assertEquals("884.5", ws.get(12, 6))
        assertEquals("300", ws.get(16, 2))
        assertEquals("584.5", ws.get(16, 4))
        assertEquals("1", ws.get(16, 6))
        assertEquals("路费", ws.get(13, 2))
        assertEquals("吃饭", ws.get(13, 3))
        assertEquals("充电", ws.get(13, 6))
        assertEquals("68", ws.get(14, 2))
        assertEquals("12", ws.get(14, 3))
        assertEquals("22", ws.get(14, 6))
        assertEquals("0", ws.get(14, 4))
        assertEquals("报销合计：¥102.00（3 天有报销）", ws.get(17, 2))

        val m = wb.sheets["月度汇总"]!!
        assertTrue(m.get(2, 2).contains("原时薪：¥20.00"))
        assertTrue(m.get(2, 2).contains("新时薪：¥21.00（2026-10-27 起）"))
        assertTrue(m.get(2, 2).contains("全年工时：42.5 小时"))
        assertEquals("8", m.get(8, 3))     // April row
        assertEquals("160", m.get(8, 7))
        assertEquals("26.5", m.get(15, 3)) // November row
        assertEquals("3", m.get(15, 4))
        assertEquals("556.5", m.get(15, 7))
        assertEquals("8", m.get(16, 3))    // December row
        assertEquals("168", m.get(16, 7))
        assertEquals("42.5", m.get(17, 3))
        assertEquals("5", m.get(17, 4))
        assertEquals("884.5", m.get(17, 7))
        assertEquals("—", m.get(5, 5))

        val d = wb.sheets["每日备注"]!!
        assertEquals("9.5", d.get(321, 4)) // 2026-11-13
        assertEquals("21", d.get(321, 5))
        assertEquals("199.5", d.get(321, 6))
        assertEquals("34", d.get(321, 9))
        assertEquals("22", d.get(321, 13))
        assertEquals("夜班", d.get(332, 8)) // 2026-11-24
        assertEquals("34", d.get(332, 9))

        val p = wb.sheets["发薪记录"]!!
        assertEquals("300", p.get(5, 4))
        assertTrue(p.get(2, 2).contains("已发合计：¥300.00"))
        assertTrue(p.get(2, 2).contains("发薪 1 次"))
        assertTrue(p.get(2, 2).contains("最近：2026-11-20"))
        assertTrue(p.get(2, 2).contains("待发：¥584.50"))
        assertEquals("300", p.get(30, 4))
        assertEquals("共 1 次", p.get(30, 5))

        val costs = wb.sheets["报销项目"]!!
        assertEquals("68", costs.get(14, 3))
        assertEquals("12", costs.get(14, 4))
        assertEquals("102", costs.get(14, 9))
        assertEquals("3", costs.get(14, 10))
        assertEquals("102", costs.get(16, 9))
        assertEquals("3", costs.get(16, 10))

        val imported = XlsxReader.extract(wb)
        assertEquals(5, imported.days.size)
        assertEquals(8.0, imported.days["2026-12-31"]?.hours)
        assertEquals("夜班", imported.days["2026-11-24"]?.note)
        assertEquals(1, imported.payouts.size)
        assertEquals("2026-11-20", imported.payouts[0].date)
        assertEquals(300.0, imported.payouts[0].amount, 0.0001)
    }
}
