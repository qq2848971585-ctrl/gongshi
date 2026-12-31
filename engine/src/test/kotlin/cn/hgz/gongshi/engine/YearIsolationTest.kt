package cn.hgz.gongshi.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YearIsolationTest {
    @Test
    fun csvOnlyContainsSelectedYearWhileJsonBackupKeepsAllYears() {
        val st = defaultState(2026)
        val job = st.activeJob()!!
        job.rates.add(Rate("2025-01-01", 20.0))
        job.days["2025-05-01"] = DayRecord(8.0, "去年")
        job.days["2026-06-01"] = DayRecord(9.0, "今年")
        job.payouts.add(Payout(date = "2025-05-10", amount = 100.0))

        st.profile.year = 2026
        val csv2026 = Exporter.buildCsv(st)
        assertTrue(csv2026.contains("2026-06-01"))
        assertFalse(csv2026.contains("2025-05-01"))

        st.profile.year = 2025
        val csv2025 = Exporter.buildCsv(st)
        assertTrue(csv2025.contains("2025-05-01"))
        assertFalse(csv2025.contains("2026-06-01"))

        val json = Backup.export(st)
        assertTrue(json.contains("2025-05-01"))
        assertTrue(json.contains("2026-06-01"))
        assertTrue(json.contains("\"year\": 2025"))
    }

    @Test fun payoutsResetAndClosingRateCarriesForward() {
        val state = defaultState(2027)
        val j = state.activeJob()!!
        j.rates.clear()
        j.rates.addAll(listOf(Rate("2026-01-01", 18.75), Rate("2026-10-27", 21.25)))
        j.payouts.add(Payout(date = "2026-12-31", amount = 10000.0))
        j.days["2027-01-01"] = DayRecord(8.0)
        val fresh = Engine.yearStats(j, 2027)
        assertEquals(0, fresh.payCount)
        assertEquals(null, fresh.lastPay)
        assertEquals(17000.0, fresh.pendingCents, 0.0)
        assertEquals(listOf(Rate("2027-01-01", 21.25)), Engine.yearRates(j, 2027))
        val tpl = javaClass.getResourceAsStream("/golden/template.xlsx")!!.use { it.readBytes() }
        val sheet = XlsxReader.parseWorkbook(Exporter.buildTemplateXlsx(state, tpl)).sheets["工时记录"]!!
        assertEquals("21.25", sheet.get(4, 3))
        assertEquals("", sheet.get(5, 3))
        assertEquals("0", sheet.get(16, 2))
        j.payouts.add(Payout(date = "2027-01-01", amount = 50.0))
        Engine.replaceYearRates(j, 2027, listOf(Rate("2027-01-01", 22.0), Rate("2027-05-01", 23.0)))
        assertEquals(18.75, Engine.rateFor(j, "2026-01-01"), 0.0)
        assertEquals(21.25, Engine.rateFor(j, "2026-12-31"), 0.0)
        assertEquals(23.0, Engine.yearRates(j, 2028).first().rate, 0.0)
        assertEquals(1000000.0, Engine.yearStats(j, 2026).paidCents, 0.0)
        assertEquals(12600.0, Engine.yearStats(j, 2027).pendingCents, 0.0)
    }

    @Test fun excelMergeKeepsLocalReimbursements() {
        val st = defaultState(2026)
        val key = "2026-05-02"
        val days = st.activeJob()!!.days
        days[key] = DayRecord(8.0, "", linkedMapOf("吃饭" to 12.35))
        Backup.applyXlsx(st, XlsxExtract(days = linkedMapOf(key to DayRecord(9.0))), ImportMode.MERGE)
        org.junit.Assert.assertEquals(9.0, days.getValue(key).hours, 0.0)
        org.junit.Assert.assertEquals(12.35, days.getValue(key).costs!!["吃饭"])
    }
}
