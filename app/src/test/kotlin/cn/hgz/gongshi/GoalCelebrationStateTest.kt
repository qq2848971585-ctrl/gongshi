package cn.hgz.gongshi

import org.junit.Test
import org.junit.Assert.assertEquals

/**
 * Mirrors AppViewModel's goal-celebration transition tracker: confetti fires once when done flips
 * from false to true, never fires twice for the same completion, and re-arms after data is reset.
 */
private class Tracker {
    var prevKey: String? = null
    var prevDone = false
    var pending: String? = null
    var fired = 0
    fun observe(key: String, done: Boolean) {
        val becameDone = done && prevKey == key && !prevDone
        if (becameDone) pending = key else if (!done) pending = null
        prevKey = key
        prevDone = done
    }
    fun consume(key: String) {
        if (pending == key) { pending = null; fired++ }
    }
}

class GoalCelebrationStateTest {
    @Test
    fun celebrateOnceOnTransition() {
        val t = Tracker()
        t.observe("m1|hours|2026-12|", false)
        t.observe("m1|hours|2026-12|", true)
        assertEquals("m1|hours|2026-12|", t.pending)
        t.observe("m1|hours|2026-12|", true) // extra commit while already done
        assertEquals("m1|hours|2026-12|", t.pending) // still pending until home sees it
        t.consume("m1|hours|2026-12|")
        assertEquals(1, t.fired)
        // second observe while still done does not re-arm
        t.observe("m1|hours|2026-12|", true)
        assertEquals(null, t.pending)
        // extra hours while done keeps firing exactly once
        t.observe("m1|hours|2026-12|", true)
        assertEquals(null, t.pending)
    }

    @Test
    fun alreadyDoneOnLoadDoesNotFire() {
        val t = Tracker()
        // baseline set from initial load without observe: simulate observe baseline
        t.observe("m1|hours|2026-12|", true)
        assertEquals(null, t.pending)
        // same done state after unrelated save does not fire
        t.observe("m1|hours|2026-12|", true)
        assertEquals(null, t.pending)
    }

    @Test
    fun rearmAfterDroppingBelowGoal() {
        val t = Tracker()
        t.observe("m1|hours|2026-12|", true)
        t.observe("m1|hours|2026-12|", false)
        t.observe("m1|hours|2026-12|", true)
        assertEquals("m1|hours|2026-12|", t.pending)
        t.consume("m1|hours|2026-12|")
        assertEquals(1, t.fired)
    }

    @Test
    fun noFireForUnrelatedMonthKey() {
        val t = Tracker()
        t.observe("m1|hours|2026-11|", false)
        t.observe("m1|hours|2026-12|", true)
        assertEquals(null, t.pending)
    }
}
