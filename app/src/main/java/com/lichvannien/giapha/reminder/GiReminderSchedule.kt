package com.lichvannien.giapha.reminder

import java.time.Instant
import java.time.ZoneId

/** Pure calculation of the next daily giỗ reminder alarm time. */
object GiReminderSchedule {
    data class HourMinute(val hour: Int, val minute: Int)

    fun parseHourMinute(raw: String?): HourMinute {
        val parts = (raw ?: "").split(":")
        val hour = (parts.getOrNull(0)?.toIntOrNull() ?: 6).coerceIn(0, 23)
        val minute = (parts.getOrNull(1)?.toIntOrNull() ?: 0).coerceIn(0, 59)
        return HourMinute(hour, minute)
    }

    /**
     * Next trigger strictly after [now] for the given saved wake-up hour in [zone]. Uses
     * calendar dates in the zone so the reminder keeps its local wall-clock time across DST.
     */
    fun nextTrigger(rawHour: String?, now: Instant, zone: ZoneId = ZoneId.systemDefault()): Instant {
        val time = parseHourMinute(rawHour)
        val localNow = now.atZone(zone)
        val today = localNow.toLocalDate()
        val todayTarget = today.atTime(time.hour, time.minute).atZone(zone).toInstant()
        if (todayTarget.isAfter(now)) return todayTarget
        return today.plusDays(1).atTime(time.hour, time.minute).atZone(zone).toInstant()
    }
}
