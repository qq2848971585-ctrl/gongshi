package cn.hgz.gongshi

import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class BackupIntervalTest {
    @Test fun intervalsRespectYearBoundaries() {
        val first = LocalDate.of(2026, 12, 31)
        for (days in listOf(3, 7, 15, 30)) {
            assertTrue(due(null, days, first))
            assertFalse(due(first.toString(), days, first.plusDays(days - 1L)))
            assertTrue(due(first.toString(), days, first.plusDays(days.toLong())))
        }
    }
    @Test fun disablingPreventsFirstAndOverdueBackups() {
        val today = LocalDate.of(2027, 1, 1)
        assertFalse(due(null, 0, today))
        assertFalse(due("2025-01-01", 0, today))
    }
}
