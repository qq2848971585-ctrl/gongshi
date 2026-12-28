package cn.hgz.gongshi.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PrintSpecTest {
    private fun fixture(name: String): WorkState =
        Backup.parseBackup(javaClass.getResourceAsStream("/golden/fixtures/$name.json")!!.use { it.readBytes().toString(Charsets.UTF_8) })

    @Test
    fun tableHas31RowsAnd12MonthsWithYearStats() {
        val st = fixture("v3-main")
        val spec = PrintSpecBuilder.build(st)
        assertEquals(2026, spec.year)
        assertEquals(12, spec.months.size)
        assertEquals(31, spec.rows.size)
        assertTrue(spec.rows.all { it.cells.size == 12 })
        assertEquals("测试甲　测试甲　工时记录表　单位A　2026 年", spec.title)
        assertTrue(spec.meta.contains("全年 58.5 小时"))
        assertTrue(spec.meta.contains("报销 ¥40.75"))
        // 2026-02-01 has 10 hours -> highlighted; 2026-02-14 has 0 hours but note -> empty cell, not highlighted
        assertEquals("10", spec.rows[0].cells[1].text)
        assertTrue(spec.rows[0].cells[1].highlight)
        assertEquals("", spec.rows[13].cells[1].text)
        assertFalse(spec.rows[13].cells[1].highlight)
        // 2026-03 has no 31st day
        assertFalse(spec.rows[30].cells[2].highlight)
        assertEquals("", spec.rows[30].cells[2].text)
        assertEquals("合计", spec.totalLabel)
        assertEquals("工资", spec.payLabel)
        assertEquals(12, spec.totalHours.size)
        assertEquals(12, spec.totalPay.size)
    }

    @Test
    fun allJobsViewTitleUsesAllLabelAndZeroPay() {
        val st = fixture("v3-main")
        st.meta.activeJob = TAG_ALL
        val spec = PrintSpecBuilder.build(st)
        assertTrue(spec.title.endsWith("工时记录表　全部　2026 年"))
        assertTrue(spec.totalPay.all { it == "0.00" })
    }

    @Test
    fun htmlUsesEscapedTitleAndCells() {
        val st = fixture("v3-main")
        st.members[0].name = "A&B<C>"
        val html = Exporter.buildPrintHtml(st)
        assertTrue(html.startsWith("<h1>A&amp;B&lt;C&gt;"))
        assertTrue(html.contains("<th>12月</th></tr></thead><tbody>"))
        assertTrue(html.contains("</tbody><tfoot><tr><td>合计</td>"))
    }
}
