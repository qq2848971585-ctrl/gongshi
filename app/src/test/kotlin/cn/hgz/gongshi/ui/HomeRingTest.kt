package cn.hgz.gongshi.ui

import cn.hgz.gongshi.engine.*
import org.junit.Assert.*
import org.junit.Test

class HomeRingTest {
    @Test fun emptyMonthsNeverReserveSpace() {
        val job = Job()
        fun ends() = ringEnds(Engine.yearStats(job, 2027))
        assertTrue(ends().all { it == 0f })
        job.days["2027-03-01"] = DayRecord(3.5)
        assertEquals(360f, ends()[2], 0f)
        job.days["2027-11-01"] = DayRecord(10.5)
        assertEquals(90f, ends()[9], 0f)
        assertEquals(360f, ends()[10], 0f)
        for (m in 1..12) job.days[Engine.ds(2027,m,1)] = DayRecord(0.1 * m)
        assertEquals(360f, ends().last(), 0f)
    }
}
