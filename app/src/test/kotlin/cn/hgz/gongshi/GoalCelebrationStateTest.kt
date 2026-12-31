package cn.hgz.gongshi

import org.junit.Test
import org.junit.Assert.assertEquals

class GoalCelebrationStateTest {
    @Test
    fun celebrateOnceOnTransition() {
        val t = GoalTracker()
        t.observe("m1|hours|2026-12|" to false)
        t.observe("m1|hours|2026-12|" to true)
        t.observe("m1|hours|2026-12|" to true) // extra commit while already done
        assertEquals(true, t.consume())
        // second observe while still done does not re-arm
        t.observe("m1|hours|2026-12|" to true)
        assertEquals(false, t.consume())
        // extra hours while done keeps firing exactly once
        t.observe("m1|hours|2026-12|" to true)
        assertEquals(false, t.consume())
    }

    @Test
    fun alreadyDoneOnLoadDoesNotFire() {
        val t = GoalTracker()
        // baseline set from initial load without observe: simulate observe baseline
        t.observe("m1|hours|2026-12|" to true)
        assertEquals(false, t.consume())
        // same done state after unrelated save does not fire
        t.observe("m1|hours|2026-12|" to true)
        assertEquals(false, t.consume())
    }

    @Test
    fun rearmAfterDroppingBelowGoal() {
        val t = GoalTracker()
        t.observe("m1|hours|2026-12|" to true)
        t.observe("m1|hours|2026-12|" to false)
        t.observe("m1|hours|2026-12|" to true)
        assertEquals(true, t.consume())
    }

    @Test
    fun noFireForUnrelatedMonthKey() {
        val t = GoalTracker()
        t.observe("m1|hours|2026-11|" to false)
        t.observe("m1|hours|2026-12|" to true)
        assertEquals(false, t.consume())
    }
}
