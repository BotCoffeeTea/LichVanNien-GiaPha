package com.lichvannien.giapha.core.events

import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.RepeatRule
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.min

object EventSchedule {
    fun nextOccurrence(
        event: Event,
        from: LocalDate,
        zone: ZoneId = ZoneId.systemDefault(),
    ): LocalDate? {
        if (!event.enabled) return null
        return when (event.calendarType) {
            CalendarType.SOLAR -> nextSolar(event, from)
            CalendarType.LUNAR -> nextLunar(event, from)
        }
    }

    fun occursOn(event: Event, date: LocalDate): Boolean {
        return when (event.calendarType) {
            CalendarType.SOLAR -> {
                val base = event.solarDate ?: return false
                if (event.repeatRule == RepeatRule.ANNUAL) {
                    // Matches nextOccurrence, which clamps 29 February to 28 February in other years.
                    safeDate(date.year, base.monthValue, base.dayOfMonth) == date
                } else {
                    base == date
                }
            }

            CalendarType.LUNAR -> {
                val base = event.lunarDate ?: return false
                val lunar = LunarCalendar.solarToLunar(date)
                if (event.repeatRule == RepeatRule.ANNUAL) {
                    // Annual lunar events are observed in the regular month, matching nextOccurrence,
                    // including the day-29 fallback when a month has no 30th day.
                    if (lunar.isLeapMonth || lunar.month != base.month) return false
                    lunarCandidate(lunar.year, base) == date
                } else {
                    base == lunar
                }
            }
        }
    }

    fun nextReminderInstant(
        event: Event,
        now: Instant = Instant.now(),
        zone: ZoneId = ZoneId.systemDefault(),
    ): Instant? {
        if (!event.enabled) return null
        val today = now.atZone(zone).toLocalDate()
        var occurrence = nextOccurrence(event, today, zone) ?: return null
        var reminder = reminderInstant(event, occurrence, zone)
        if (!reminder.isAfter(now) && event.repeatRule == RepeatRule.ANNUAL) {
            occurrence = nextOccurrence(event, occurrence.plusDays(1), zone) ?: return null
            reminder = reminderInstant(event, occurrence, zone)
        }
        return reminder.takeIf { it.isAfter(now) }
    }

    fun reminderInstant(event: Event, occurrence: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Instant =
        occurrence.minusDays(event.leadDays.toLong())
            .atTime(event.reminderHour, event.reminderMinute)
            .atZone(zone)
            .toInstant()

    fun reminderDate(event: Event, occurrence: LocalDate): LocalDate =
        occurrence.minusDays(event.leadDays.toLong())

    private fun nextSolar(event: Event, from: LocalDate): LocalDate? {
        val base = event.solarDate ?: return null
        if (event.repeatRule == RepeatRule.NONE) {
            return base.takeIf { !it.isBefore(from) }
        }
        var candidate = safeDate(from.year, base.monthValue, base.dayOfMonth)
        if (candidate.isBefore(from)) {
            candidate = safeDate(from.year + 1, base.monthValue, base.dayOfMonth)
        }
        return candidate
    }

    private fun nextLunar(event: Event, from: LocalDate): LocalDate? {
        val base = event.lunarDate ?: return null
        if (event.repeatRule == RepeatRule.NONE) {
            return runCatching { LunarCalendar.lunarToSolar(base) }.getOrNull()
                ?.takeIf { !it.isBefore(from) }
        }
        val lunarYear = LunarCalendar.solarToLunar(from).year
        var candidate = lunarCandidate(lunarYear, base)
        if (candidate == null || candidate.isBefore(from)) {
            candidate = lunarCandidate(lunarYear + 1, base)
        }
        return candidate
    }

    private fun lunarCandidate(year: Int, base: LunarDate): LocalDate? {
        val day = min(base.day, 30)
        return runCatching {
            LunarCalendar.lunarToSolar(LunarDate(year, base.month, day, false))
        }.getOrNull() ?: if (day == 30) {
            runCatching {
                LunarCalendar.lunarToSolar(LunarDate(year, base.month, 29, false))
            }.getOrNull()
        } else {
            null
        }
    }

    private fun safeDate(year: Int, month: Int, day: Int): LocalDate {
        val safeDay = min(day, java.time.YearMonth.of(year, month).lengthOfMonth())
        return LocalDate.of(year, month, safeDay)
    }
}
