package cn.hgz.gongshi.data

import cn.hgz.gongshi.engine.Backup
import cn.hgz.gongshi.engine.DayRecord
import cn.hgz.gongshi.engine.Deduction
import cn.hgz.gongshi.engine.Goal
import cn.hgz.gongshi.engine.Job
import cn.hgz.gongshi.engine.Member
import cn.hgz.gongshi.engine.Meta
import cn.hgz.gongshi.engine.Payout
import cn.hgz.gongshi.engine.Profile
import cn.hgz.gongshi.engine.Rate
import cn.hgz.gongshi.engine.Remind as RemindModel
import cn.hgz.gongshi.engine.WorkState
import cn.hgz.gongshi.engine.asObj
import cn.hgz.gongshi.engine.asStr
import cn.hgz.gongshi.engine.jsonBool
import cn.hgz.gongshi.engine.jsonNum
import cn.hgz.gongshi.engine.jsonObj
import cn.hgz.gongshi.engine.jsonStr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StateMappingTest {
    private fun sampleState(): WorkState {
        val jobA = Job(
            id = "j1",
            name = "单位A",
            color = "#F97316",
            rates = mutableListOf(Rate("2026-06-01", 21.25), Rate("2026-01-01", 18.75)),
            days = linkedMapOf(
                "2026-01-03" to DayRecord(
                    hours = 9.5,
                    note = "加班",
                    costs = linkedMapOf("吃饭" to 20.25, "路费" to 8.0),
                    tags = null,
                ),
                "2026-01-02" to DayRecord(hours = 8.5, note = "首日", tags = listOf("路费", "吃饭")),
                "2025-01-02" to DayRecord(hours = 8.0, note = "", rawNumber = true),
            ),
            payouts = mutableListOf(
                Payout("p1", "2026-02-10", 1000.0, "微信", "红包", notePresent = true),
                Payout(null, "2026-06-30", 2000.5, "", "", notePresent = false),
            ),
            deductions = mutableListOf(
                Deduction("d1", "2026-03-01", 20.0, "借支", "现金"),
                Deduction(null, "2026-04-01", 5.0, "其它", ""),
            ),
        )
        val jobB = Job(id = "j1", name = "单位B", color = "#3B82F6")
        val memberA = Member(
            id = "m1", name = "测试甲", color = "#F97316",
            goal = Goal("hours", 200.0, ""),
            jobs = mutableListOf(jobA, jobB),
        )
        val memberB = Member(id = "m2", name = "测试乙", color = "#3B82F6", goal = null, jobs = mutableListOf(Job(id = "j2", name = "夜班")))
        val meta = Meta(
            activeMember = "m2",
            activeJob = "all",
            createdAt = "2026-01-01T00:00:00Z",
            updatedAt = "2026-01-02T00:00:00Z",
            accent = "teal",
            remind = RemindModel(enabled = false, gapDays = 7),
        )
        meta.extra["custom"] = jsonObj("n" to jsonNum(1.5), "ok" to jsonBool(true), "s" to jsonStr("x"))
        return WorkState(
            v = 3,
            profile = Profile(2026),
            members = mutableListOf(memberA, memberB),
            meta = meta,
        )
    }

    @Test
    fun roundTripPreservesOrderIdsAndOptionalFields() {
        val state = sampleState()
        val rows = StateMapper.stateToRows(state)

        assertEquals(2, rows.members.size)
        assertEquals(3, rows.jobs.size)
        assertEquals(3, rows.days.size)
        assertEquals(2, rows.dayCosts.size)
        assertEquals(2, rows.payouts.size)
        assertEquals(2, rows.deductions.size)
        assertNotNull(rows.meta)

        val restored = StateMapper.rowsToState(rows)
        assertNotNull(restored)
        restored!!
        assertEquals(Backup.exportJsonValue(state), Backup.exportJsonValue(restored))

        // json equality also checks absence of note on Excel-style payouts
        assertTrue(Backup.export(restored).contains("\"date\": \"2026-06-30\""))
        val payout2 = restored.members[0].jobs[0].payouts[1]
        assertFalse(payout2.notePresent)
        assertEquals("", payout2.note)

        val raw = restored.members[0].jobs[0].days["2025-01-02"]!!
        assertTrue(raw.rawNumber)
        assertEquals(8.0, raw.hours, 0.0)
        assertEquals(listOf("路费", "吃饭"), restored.members[0].jobs[0].days["2026-01-02"]!!.tags)
        assertEquals(listOf("吃饭", "路费"), restored.members[0].jobs[0].days["2026-01-03"]!!.costs!!.keys.toList())
        assertEquals("2026-06-01", restored.members[0].jobs[0].rates[0].effectiveFrom)
        assertEquals("2026-01-01", restored.members[0].jobs[0].rates[1].effectiveFrom)
        assertEquals("all", restored.meta.activeJob)
        assertEquals(false, restored.meta.remind!!.enabled)
        assertEquals(7, restored.meta.remind!!.gapDays)
        assertEquals("x", restored.meta.extra["custom"]!!.asObj()!!.fields["s"]!!.asStr())
    }

    @Test
    fun emptyRowsReturnNull() {
        val empty = StateRows(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), null)
        assertNull(StateMapper.rowsToState(empty))
    }
}
