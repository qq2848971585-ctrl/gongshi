package cn.hgz.gongshi.ui

import org.junit.Assert.assertTrue
import org.junit.Test

class MonthlyBarsSpringTest {
    @Test
    fun springOvershootsAroundSixPercentAndSettles() {
        val samples = (0..100).map { springEaseOvershoot6(it / 100f) }
        val peak = samples.maxOrNull()!!
        assertTrue("peak=$peak", peak in 1.045f..1.08f)
        assertTrue(samples.first() == 0f)
        assertTrue(samples.last() == 1f)
        for (i in 1..40) assertTrue(samples[i] >= samples[i - 1] - 1e-4f)
        assertTrue(samples[90] > 0.98f && samples[90] < peak)
    }
}
