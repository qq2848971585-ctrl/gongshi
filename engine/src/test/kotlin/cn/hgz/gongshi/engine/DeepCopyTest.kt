package cn.hgz.gongshi.engine

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotSame
import kotlin.test.assertTrue

class DeepCopyTest {
    @Test
    fun deepCopyIsIndependentAndRoundTripsSameJson() {
        val src = defaultState(2026)
        val job = src.activeJob()!!
        job.rates.add(Rate("2026-01-01", 20.0))
        job.days["2026-03-02"] = DayRecord(
            hours = 8.5,
            note = "夜班",
            costs = linkedMapOf("路费" to 12.0),
            tags = listOf("a"),
        )
        job.payouts.add(Payout(id = "p1", date = "2026-03-05", amount = 100.0, method = "微信", note = "x"))
        job.deductions.add(Deduction(id = "d1", date = "2026-03-06", amount = 5.0, kind = "借支", note = "y"))
        src.meta.remind = Remind(enabled = true, gapDays = 5)

        val copy = src.deepCopy()
        assertEquals(Backup.export(src), Backup.export(copy))

        copy.members[0].name = "changed"
        copy.activeJob()!!.days["2026-03-02"]!!.hours = 1.0
        copy.activeJob()!!.days["2026-03-02"]!!.costs!!["路费"] = 99.0
        copy.activeJob()!!.payouts[0].amount = 1.0
        copy.activeJob()!!.deductions[0].amount = 2.0
        copy.meta.remind!!.gapDays = 7
        copy.members[0].goal = Goal("hours", 100.0, "")

        assertEquals("我", src.members[0].name)
        assertEquals(8.5, src.activeJob()!!.days["2026-03-02"]!!.hours)
        assertEquals(12.0, src.activeJob()!!.days["2026-03-02"]!!.costs!!["路费"])
        assertEquals(100.0, src.activeJob()!!.payouts[0].amount)
        assertEquals(5.0, src.activeJob()!!.deductions[0].amount)
        assertEquals(5, src.meta.remind!!.gapDays)
        assertEquals(null, src.members[0].goal)
        assertNotSame(src.members[0], copy.members[0])
        assertNotSame(src.meta, copy.meta)
        assertTrue(Backup.export(src).contains("我"))
    }
}
