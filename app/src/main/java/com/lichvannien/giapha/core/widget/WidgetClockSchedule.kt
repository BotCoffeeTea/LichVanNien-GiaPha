package com.lichvannien.giapha.core.widget

import java.time.LocalDateTime
import java.util.Locale

/** Pure clock formatting and next-minute trigger for home-screen widget clock updates. */
object WidgetClockSchedule {
    private const val TRIGGER_NANO = 500_000_000

    fun nextTrigger(now: LocalDateTime): LocalDateTime =
        now.plusMinutes(1).withSecond(0).withNano(TRIGGER_NANO)

    fun formatClock(now: LocalDateTime): String =
        String.format(Locale.US, "%02d:%02d", now.hour, now.minute)
}
