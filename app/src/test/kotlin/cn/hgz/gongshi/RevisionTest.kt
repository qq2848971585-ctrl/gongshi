package cn.hgz.gongshi

import cn.hgz.gongshi.engine.*
import org.junit.Assert.*
import org.junit.Test

class RevisionTest {
    @Test fun sharesStatsUntilNextRevision() {
        val work = defaultState(2024)
        work.meta.activeJob = TAG_ALL
        val job = work.members.first().jobs.first()
        job.days["2024-02-29"] = DayRecord(8.0)
        val before = AppData(work)
        assertSame(before.ledger, before.ledger)
        assertSame(before.annual, before.annual)
        assertEquals(8.0, before.annual.hours, 0.0)
        job.days["2024-03-01"] = DayRecord(6.0)
        val after = AppData(work, 1)
        assertEquals(14.0, after.annual.hours, 0.0)
        assertEquals(2, after.insights.bestStreak)
        assertEquals(1, before.insights.bestStreak)
    }
}
