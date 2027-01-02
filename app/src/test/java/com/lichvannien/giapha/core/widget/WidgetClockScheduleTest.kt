package com.lichvannien.giapha.core.widget

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class WidgetClockScheduleTest {
    @Test
    fun nextTrigger_roundsUpToNextMinuteWithSmallOffset() {
        assertEquals(
            LocalDateTime.of(2026, 2, 17, 10, 6, 0, 500_000_000),
            WidgetClockSchedule.nextTrigger(LocalDateTime.of(2026, 2, 17, 10, 5, 30)),
        )
        assertEquals(
            LocalDateTime.of(2026, 2, 17, 10, 6, 0, 500_000_000),
            WidgetClockSchedule.nextTrigger(LocalDateTime.of(2026, 2, 17, 10, 5, 0)),
        )
        assertEquals(
            LocalDateTime.of(2026, 2, 18, 0, 0, 0, 500_000_000),
            WidgetClockSchedule.nextTrigger(LocalDateTime.of(2026, 2, 17, 23, 59, 59)),
        )
    }

    @Test
    fun formatClock_usesLocal24HourTime() {
        assertEquals("13:07", WidgetClockSchedule.formatClock(LocalDateTime.of(2026, 2, 17, 13, 7, 45)))
        assertEquals("00:05", WidgetClockSchedule.formatClock(LocalDateTime.of(2026, 2, 17, 0, 5)))
    }
}
