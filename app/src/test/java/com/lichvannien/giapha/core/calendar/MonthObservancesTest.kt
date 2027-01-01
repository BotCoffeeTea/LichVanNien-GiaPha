package com.lichvannien.giapha.core.calendar

import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.RepeatRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class MonthObservancesTest {
    @Test
    fun build_groupsByDateAndCountsHolidaysEventsAndAnniversaries() {
        val month = YearMonth.of(2026, 2)
        val holidays = mapOf(
            LocalDate.of(2026, 2, 17) to listOf(Holiday("Tết Nguyên Đán", isMajor = true)),
        )
        val events = listOf(
            Event(
                id = "e1",
                title = "Giỗ Ông",
                calendarType = CalendarType.SOLAR,
                solarDate = LocalDate.of(2026, 2, 14),
                repeatRule = RepeatRule.ANNUAL,
                leadDays = 1,
                reminderHour = 7,
                reminderMinute = 30,
            ),
            Event(
                id = "e2",
                title = "Sự kiện đã tắt",
                solarDate = LocalDate.of(2026, 2, 15),
                enabled = false,
            ),
        )
        val anniversaries = listOf(
            AnniversaryEntry("Giỗ Bà", lunarDay = 1, lunarMonth = 1),
            AnniversaryEntry("Giỗ Cụ", lunarDay = 2, lunarMonth = 1),
        )
        val result = MonthObservancesBuilder.build(
            month = month,
            holidays = holidays,
            events = events,
            anniversaries = anniversaries,
            giReminderHour = "06:00",
        )

        assertFalse(result.isEmpty)
        assertEquals(
            listOf(
                LocalDate.of(2026, 2, 14),
                LocalDate.of(2026, 2, 17),
                LocalDate.of(2026, 2, 18),
            ),
            result.days.map { it.date },
        )
        assertEquals(1, result.holidayCount)
        assertEquals(1, result.eventCount)
        assertEquals(2, result.giCount)

        val eventDay = result.days[0]
        assertEquals(ObservanceKind.EVENT, eventDay.items.single().kind)
        assertEquals("Giỗ Ông", eventDay.items.single().title)
        assertEquals("Trước 1 ngày · 07:30", eventDay.items.single().reminder)

        val tetDay = result.days[1]
        assertEquals("Thứ Ba", tetDay.weekday)
        assertEquals(1, tetDay.lunarDay)
        assertEquals(1, tetDay.lunarMonth)
        assertTrue(tetDay.dayCanChi.isNotBlank())
        assertEquals(listOf(ObservanceKind.HOLIDAY, ObservanceKind.GI), tetDay.items.map { it.kind })
        assertEquals("Nhắc lúc 06:00", tetDay.items.last().reminder)

        val nextDay = result.days[2]
        assertEquals(ObservanceKind.GI, nextDay.items.single().kind)
    }

    @Test
    fun build_matchesAnnualLunarEventsInTheirMonth() {
        val event = Event(
            id = "lunar",
            title = "Lễ Tết",
            calendarType = CalendarType.LUNAR,
            lunarDate = LunarDate(2026, 1, 1, false),
            repeatRule = RepeatRule.ANNUAL,
            reminderHour = 8,
        )
        val result = MonthObservancesBuilder.build(
            month = YearMonth.of(2026, 2),
            holidays = emptyMap(),
            events = listOf(event),
            anniversaries = emptyList(),
            giReminderHour = null,
        )
        assertEquals(1, result.eventCount)
        assertEquals(LocalDate.of(2026, 2, 17), result.days.single().date)
    }

    @Test
    fun build_emptyMonthHasZeroCountsAndNoDays() {
        val result = MonthObservancesBuilder.build(
            month = YearMonth.of(2026, 2),
            holidays = emptyMap(),
            events = emptyList(),
            anniversaries = listOf(AnniversaryEntry("Giỗ tháng 3", lunarDay = 10, lunarMonth = 3)),
            giReminderHour = "06:00",
        )
        assertTrue(result.isEmpty)
        assertTrue(result.days.isEmpty())
        assertEquals(0, result.holidayCount)
        assertEquals(0, result.eventCount)
        assertEquals(0, result.giCount)
    }

    @Test
    fun upcomingAnniversaries_returnsSortedNextOccurrencesAndSkipsInvalidEntries() {
        val from = LocalDate.of(2026, 2, 10)
        val result = MonthObservancesBuilder.upcomingAnniversaries(
            entries = listOf(
                AnniversaryEntry("Giỗ Bà", lunarDay = 2, lunarMonth = 1),
                AnniversaryEntry("Giỗ Cụ", lunarDay = 1, lunarMonth = 1),
                AnniversaryEntry("   ", lunarDay = 3, lunarMonth = 1),
                AnniversaryEntry("Sai ngày", lunarDay = 0, lunarMonth = 1),
            ),
            from = from,
        )
        assertEquals(
            listOf("Giỗ Cụ", "Giỗ Bà", "Ngày giỗ"),
            result.map { it.title },
        )
        assertEquals(
            listOf(
                LocalDate.of(2026, 2, 17),
                LocalDate.of(2026, 2, 18),
                LocalDate.of(2026, 2, 19),
            ),
            result.map { it.date },
        )
    }

    @Test
    fun upcomingAnniversaries_keepsTodayAndRollsPastOccurrenceToNextYear() {
        val today = LocalDate.of(2026, 2, 17)
        val onDay = MonthObservancesBuilder.upcomingAnniversaries(
            entries = listOf(AnniversaryEntry("Giỗ Bà", lunarDay = 1, lunarMonth = 1)),
            from = today,
        )
        assertEquals(today, onDay.single().date)

        val after = LocalDate.of(2026, 2, 20)
        val rolled = MonthObservancesBuilder.upcomingAnniversaries(
            entries = listOf(AnniversaryEntry("Giỗ Bà", lunarDay = 1, lunarMonth = 1)),
            from = after,
        )
        val expected = LunarCalendar.lunarToSolar(LunarDate(2027, 1, 1, false))
        assertEquals(expected, rolled.single().date)
        assertTrue(rolled.single().date.isAfter(after))
    }

    @Test
    fun upcomingAnniversaries_usesDay29FallbackForShortLunarMonth() {
        var fallbackDay29: LocalDate? = null
        var lunarMonth = 0
        outer@ for (year in 2024..2030) {
            for (month in 1..12) {
                val has30 = runCatching { LunarCalendar.lunarToSolar(LunarDate(year, month, 30, false)) }.isSuccess
                if (!has30) {
                    val day29 = runCatching { LunarCalendar.lunarToSolar(LunarDate(year, month, 29, false)) }.getOrNull()
                    if (day29 != null) {
                        fallbackDay29 = day29
                        lunarMonth = month
                        break@outer
                    }
                }
            }
        }
        assertNotNull(fallbackDay29)
        val from = fallbackDay29!!.minusDays(1)
        val result = MonthObservancesBuilder.upcomingAnniversaries(
            entries = listOf(AnniversaryEntry("Giỗ ngày 30", lunarDay = 30, lunarMonth = lunarMonth)),
            from = from,
        )
        assertEquals(fallbackDay29, result.single().date)
    }

    @Test
    fun build_day30AnniversaryFallsBackToDay29WhenLunarMonthIsShort() {
        var fallbackMonth: YearMonth? = null
        var fallbackDay29: LocalDate? = null
        var lunarMonth = 0
        outer@ for (year in 2024..2030) {
            for (month in 1..12) {
                val has30 = runCatching { LunarCalendar.lunarToSolar(LunarDate(year, month, 30, false)) }.isSuccess
                if (!has30) {
                    val day29 = runCatching { LunarCalendar.lunarToSolar(LunarDate(year, month, 29, false)) }.getOrNull()
                    if (day29 != null) {
                        fallbackMonth = YearMonth.from(day29)
                        fallbackDay29 = day29
                        lunarMonth = month
                        break@outer
                    }
                }
            }
        }
        assertNotNull(fallbackMonth)
        assertNotNull(fallbackDay29)

        val result = MonthObservancesBuilder.build(
            month = fallbackMonth!!,
            holidays = emptyMap(),
            events = emptyList(),
            anniversaries = listOf(AnniversaryEntry("Giỗ ngày 30", lunarDay = 30, lunarMonth = lunarMonth)),
            giReminderHour = "06:00",
        )
        assertEquals(1, result.giCount)
        assertEquals(fallbackDay29, result.days.single().date)
    }
}
