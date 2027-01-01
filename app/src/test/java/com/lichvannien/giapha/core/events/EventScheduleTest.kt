package com.lichvannien.giapha.core.events

import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.RepeatRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class EventScheduleTest {
    private val zone = ZoneId.of("Asia/Ho_Chi_Minh")

    @Test
    fun annualSolarEvent_rollsToNextYearAfterPassing() {
        val event = Event(
            id = "1",
            title = "Sinh nhật",
            solarDate = LocalDate.of(1990, 3, 10),
            repeatRule = RepeatRule.ANNUAL,
        )
        assertEquals(LocalDate.of(2027, 3, 10), EventSchedule.nextOccurrence(event, LocalDate.of(2026, 3, 11)))
    }

    @Test
    fun annualSolarEvent_keepsTodayAsOccurrence() {
        val event = Event(
            id = "1",
            title = "Sinh nhật",
            solarDate = LocalDate.of(1990, 3, 10),
            repeatRule = RepeatRule.ANNUAL,
        )
        assertEquals(LocalDate.of(2026, 3, 10), EventSchedule.nextOccurrence(event, LocalDate.of(2026, 3, 10)))
    }

    @Test
    fun oneTimeEvent_inPast_hasNoNextOccurrence() {
        val event = Event(
            id = "1",
            title = "Họp mặt",
            solarDate = LocalDate.of(2025, 1, 1),
            repeatRule = RepeatRule.NONE,
        )
        assertNull(EventSchedule.nextOccurrence(event, LocalDate.of(2026, 1, 1)))
    }

    @Test
    fun lunarAnnualEvent_convertsEachLunarYear() {
        val event = Event(
            id = "1",
            title = "Giỗ",
            calendarType = CalendarType.LUNAR,
            lunarDate = LunarDate(2020, 1, 1),
            repeatRule = RepeatRule.ANNUAL,
        )
        assertEquals(LocalDate.of(2026, 2, 17), EventSchedule.nextOccurrence(event, LocalDate.of(2026, 1, 1)))
    }

    @Test
    fun disabledEvent_isNotScheduled() {
        val event = Event(
            id = "1",
            title = "Tắt",
            solarDate = LocalDate.of(2026, 5, 1),
            repeatRule = RepeatRule.NONE,
            enabled = false,
        )
        assertNull(EventSchedule.nextOccurrence(event, LocalDate.of(2026, 1, 1)))
    }

    @Test
    fun reminderInstant_subtractsLeadDaysAndUsesChosenTime() {
        val event = Event(
            id = "1",
            title = "Giỗ",
            solarDate = LocalDate.of(2026, 6, 10),
            repeatRule = RepeatRule.NONE,
            leadDays = 3,
            reminderHour = 6,
            reminderMinute = 30,
        )
        val reminder = EventSchedule.reminderInstant(event, LocalDate.of(2026, 6, 10), zone)
        assertEquals(Instant.parse("2026-06-06T23:30:00Z"), reminder)
    }

    @Test
    fun brokenLunarDate_usesDay29Fallback() {
        val event = Event(
            id = "1",
            title = "Giỗ",
            calendarType = CalendarType.LUNAR,
            lunarDate = LunarDate(2020, 2, 30),
            repeatRule = RepeatRule.ANNUAL,
        )
        val next = EventSchedule.nextOccurrence(event, LocalDate.of(2026, 1, 1), zone)
        assertTrue(next != null)
        assertEquals(2, com.lichvannien.giapha.core.calendar.LunarCalendar.solarToLunar(next!!).month)
    }

    @Test
    fun annualReminder_passedToday_rollsToNextYear() {
        val event = Event(
            id = "1",
            title = "Sinh nhật",
            solarDate = LocalDate.of(1990, 3, 10),
            repeatRule = RepeatRule.ANNUAL,
            reminderHour = 8,
            reminderMinute = 0,
        )
        val now = Instant.parse("2026-03-10T03:00:00Z") // 10:00 in Vietnam
        val next = EventSchedule.nextReminderInstant(event, now, zone)
        assertEquals(Instant.parse("2027-03-10T01:00:00Z"), next)
    }

    @Test
    fun annualLunarEvent_happensOnceInLeapYearInTheRegularMonth() {
        val event = Event(
            id = "gio",
            title = "Giỗ",
            calendarType = CalendarType.LUNAR,
            lunarDate = LunarDate(2020, 2, 11, false),
            repeatRule = RepeatRule.ANNUAL,
        )
        val regular = LunarCalendar.lunarToSolar(LunarDate(2023, 2, 11, false))
        val leapDate = LocalDate.of(2023, 4, 1) // lunar 2023 month 2 (leap) day 11
        assertTrue(LunarCalendar.solarToLunar(leapDate).isLeapMonth)
        assertTrue(EventSchedule.occursOn(event, regular))
        assertTrue(!EventSchedule.occursOn(event, leapDate))
        assertEquals(regular, EventSchedule.nextOccurrence(event, LocalDate.of(2023, 1, 1), zone))
    }

    @Test
    fun oneTimeLunarEventInLeapMonth_onlyMatchesThatLeapMonth() {
        val event = Event(
            id = "le",
            title = "Lễ nhuận",
            calendarType = CalendarType.LUNAR,
            lunarDate = LunarDate(2023, 2, 11, true),
            repeatRule = RepeatRule.NONE,
        )
        val leapDate = LocalDate.of(2023, 4, 1)
        val regular = LunarCalendar.lunarToSolar(LunarDate(2023, 2, 11, false))
        assertTrue(EventSchedule.occursOn(event, leapDate))
        assertTrue(!EventSchedule.occursOn(event, regular))
    }

    @Test
    fun annualLeapDayEvent_matchesClampedDateInOtherYears() {
        val event = Event(
            id = "leap",
            title = "Sinh nhật",
            solarDate = LocalDate.of(2024, 2, 29),
            repeatRule = RepeatRule.ANNUAL,
        )
        assertTrue(EventSchedule.occursOn(event, LocalDate.of(2024, 2, 29)))
        assertTrue(EventSchedule.occursOn(event, LocalDate.of(2025, 2, 28)))
        assertTrue(!EventSchedule.occursOn(event, LocalDate.of(2025, 3, 1)))
        assertEquals(LocalDate.of(2025, 2, 28), EventSchedule.nextOccurrence(event, LocalDate.of(2025, 1, 1), zone))
    }

    @Test
    fun annualLunarDay30Event_matchesDay29FallbackInShortMonth() {
        assertFalse(LunarCalendar.isValidLunarDate(30, 1, 2024))
        val event = Event(
            id = "lunar30",
            title = "Giỗ",
            calendarType = CalendarType.LUNAR,
            lunarDate = LunarDate(2020, 1, 30, false),
            repeatRule = RepeatRule.ANNUAL,
        )
        val fallback = LunarCalendar.lunarToSolar(LunarDate(2024, 1, 29))
        assertTrue(EventSchedule.occursOn(event, fallback))
        assertTrue(!EventSchedule.occursOn(event, fallback.minusDays(1)))
        assertTrue(!EventSchedule.occursOn(event, fallback.plusDays(1)))
        assertEquals(fallback, EventSchedule.nextOccurrence(event, LocalDate.of(2024, 1, 1), zone))
    }
}
