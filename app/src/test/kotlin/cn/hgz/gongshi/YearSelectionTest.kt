package cn.hgz.gongshi

import cn.hgz.gongshi.engine.DayRecord
import cn.hgz.gongshi.engine.Deduction
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.Job
import cn.hgz.gongshi.engine.Member
import cn.hgz.gongshi.engine.Payout
import cn.hgz.gongshi.engine.WorkState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class YearSelectionTest {
    private fun state(): WorkState {
        val job = Job(
            id = "j1",
            name = "工作",
            days = linkedMapOf(
                "2026-03-01" to DayRecord(hours = 8.0),
                "2025-02-02" to DayRecord(hours = 0.0, note = "只写了备注"),
                "2024-04-03" to DayRecord(hours = 0.0, costs = linkedMapOf("路费" to 12.0)),
                "2021-01-01" to DayRecord(hours = 7.0, rawNumber = true),
                "2020-01-01" to DayRecord(),
            ),
            payouts = mutableListOf(Payout(date = "2023-06-01", amount = 100.0)),
            deductions = mutableListOf(Deduction(date = "2022-07-01", amount = 10.0, kind = "其它", note = "")),
        )
        return WorkState(
            v = 3,
            members = mutableListOf(Member(id = "m1", name = "测试", jobs = mutableListOf(job))),
            meta = cn.hgz.gongshi.engine.Meta(activeMember = "m1", activeJob = "j1"),
        )
    }

    @Test
    fun recordsCoverHoursNotesCostsPayoutsAndDeductionsButIgnoreEmptyOrRawOnlyYears() {
        val ledger = Engine.viewOf(state())
        assertEquals(listOf(2022, 2023, 2024, 2025, 2026), ledgerRecordYears(ledger))
        assertTrue(ledgerHasYearRecords(ledger, 2026))
        assertTrue(ledgerHasYearRecords(ledger, 2025))
        assertTrue(ledgerHasYearRecords(ledger, 2024))
        assertTrue(ledgerHasYearRecords(ledger, 2023))
        assertTrue(ledgerHasYearRecords(ledger, 2022))
        assertFalse(ledgerHasYearRecords(ledger, 2021))
        assertFalse(ledgerHasYearRecords(ledger, 2020))
    }

    @Test
    fun deletingLastRecordOfHistoricalYearFallsBackToCurrentYear() {
        val work = state()
        val ledger = Engine.viewOf(work)
        assertEquals(2025, normalizedSelectedYear(ledger, 2025, 2027))
        assertEquals(2027, normalizedSelectedYear(ledger, 2020, 2027))
        assertEquals(2027, normalizedSelectedYear(ledger, 2027, 2027))
    }

    @Test
    fun currentNaturalYearAlwaysAppearsAndImportPrefersCurrentThenLatest() {
        val ledger = Engine.viewOf(state())
        assertEquals(listOf(2022, 2023, 2024, 2025, 2026, 2027), ledgerAvailableYears(ledger, 2027))
        assertEquals(2026, preferredYearAfterImport(ledger, 2027))
        assertEquals(2026, preferredYearAfterImport(ledger, 2026))
        assertEquals(2027, preferredYearAfterImport(Engine.viewOf(WorkState()), 2027))
    }

    @Test fun hoursOnlyChangesPreserveCostsAndMergedTotalsCountDatesOnce() {
        val date = "2026-12-31"
        val job = Job()
        job.days[date] = DayRecord(8.0, costs = linkedMapOf("路费" to 12.35))
        job.updateHours(date, 9.5)
        job.updateHours(date, 0.0)
        assertEquals(12.35, job.days.getValue(date).costs!!["路费"])
        val other = Job(days = linkedMapOf(date to DayRecord(6.0, "夜班", linkedMapOf("路费" to 4.15))))
        val all = Engine.mergedJob(listOf(job, other))
        assertEquals(1650.0, Engine.dayCostCents(all, date), 0.0)
        assertEquals(1, Engine.costStats(all, 2026).days)
        assertEquals(1235.0, Engine.dayCostCents(job, date), 0.0)
        other.updateHours(date, 0.0)
        assertEquals("夜班", other.days.getValue(date).note)
        job.updateHours("2027-01-01", 0.0)
        assertFalse(job.days.containsKey("2027-01-01"))
    }
}
