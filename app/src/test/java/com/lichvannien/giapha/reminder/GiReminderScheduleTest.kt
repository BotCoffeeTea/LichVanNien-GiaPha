package com.lichvannien.giapha.reminder

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class GiReminderScheduleTest {
    private val utc = ZoneId.of("UTC")
    private val newYork = ZoneId.of("America/New_York")

    private fun instant(text: String, zone: ZoneId): Instant =
        java.time.LocalDateTime.parse(text).atZone(zone).toInstant()

    @Test
    fun invalidAndOutOfRangeHoursFallBackAndClamp() {
        assertEquals(GiReminderSchedule.HourMinute(6, 0), GiReminderSchedule.parseHourMinute(null))
        assertEquals(GiReminderSchedule.HourMinute(6, 0), GiReminderSchedule.parseHourMinute("abc"))
        assertEquals(GiReminderSchedule.HourMinute(7, 5), GiReminderSchedule.parseHourMinute("07:05"))
        assertEquals(GiReminderSchedule.HourMinute(23, 59), GiReminderSchedule.parseHourMinute("25:99"))
    }

    @Test
    fun triggerLaterTodayWhenHourHasNotPassed() {
        val now = instant("2026-03-07T05:00:00", utc)
        val next = GiReminderSchedule.nextTrigger("06:30", now, utc)
        assertEquals(instant("2026-03-07T06:30:00", utc), next)
    }

    @Test
    fun triggerMovesToTomorrowWhenHourHasPassedOrIsNow() {
        val passed = GiReminderSchedule.nextTrigger("06:30", instant("2026-03-07T06:31:00", utc), utc)
        assertEquals(instant("2026-03-08T06:30:00", utc), passed)
        val exact = GiReminderSchedule.nextTrigger("06:30", instant("2026-03-07T06:30:00", utc), utc)
        assertEquals(instant("2026-03-08T06:30:00", utc), exact)
    }

    @Test
    fun triggerKeepsLocalHourAcrossSpringForward() {
        // 2026-03-08 is the US spring-forward day; after it, 06:30 local is 10:30 UTC (EDT),
        // whereas a fixed 24-hour repeating alarm would drift to 07:30 local.
        val now = instant("2026-03-08T07:30:00", newYork)
        val next = GiReminderSchedule.nextTrigger("06:30", now, newYork)
        assertEquals(instant("2026-03-09T06:30:00", newYork), next)
        assertEquals(instant("2026-03-09T10:30:00", utc), next)
    }
}
