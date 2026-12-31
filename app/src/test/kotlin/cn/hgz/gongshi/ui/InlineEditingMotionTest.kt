package cn.hgz.gongshi.ui

import cn.hgz.gongshi.parseHomeNoteCosts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InlineEditingMotionTest {
    @Test
    fun collapsingProgressFollowsScrollAndClamps() {
        assertEquals(0f, collapsingProgress(-10f, 56f), 0.001f)
        assertEquals(0.5f, collapsingProgress(28f, 56f), 0.001f)
        assertEquals(1f, collapsingProgress(120f, 56f), 0.001f)
        assertEquals(0f, collapsingProgress(20f, 0f), 0.001f)
    }

    @Test
    fun noteCostsIgnoreUnknownEmptyInvalidAndNonPositiveValues() {
        val parsed = parseHomeNoteCosts(
            mapOf(
                "路费" to " 12.50 ",
                "吃饭" to "",
                "住宿工地" to "bad",
                "充电" to "-3",
                "加油" to "0",
            )
        )

        assertEquals(1, parsed.size)
        assertEquals(12.5, parsed["路费"] ?: 0.0, 0.0001)
        assertTrue(parsed.keys.none { it == "吃饭" || it == "住宿工地" || it == "充电" || it == "加油" })
    }
}
