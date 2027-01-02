package com.lichvannien.giapha.core.calendar

import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.RepeatRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class MonthObservancesTextTest {
    @Test
    fun build_includesSummaryDaysItemsAndReminders() {
        val month = YearMonth.of(2026, 2)
        val observances = MonthObservancesBuilder.build(
            month = month,
            holidays = mapOf(
                LocalDate.of(2026, 2, 17) to listOf(Holiday("Tết Nguyên Đán", isMajor = true)),
            ),
            events = listOf(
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
            ),
            anniversaries = listOf(AnniversaryEntry("Giỗ Bà", lunarDay = 1, lunarMonth = 1)),
            giReminderHour = "06:00",
        )
        val text = MonthObservancesText.build(observances)

        assertTrue(text.contains("Lễ & Giỗ tháng 2 · 2026"))
        assertTrue(text.contains("Tóm tắt: 1 ngày lễ · 1 sự kiện · 1 ngày giỗ"))
        assertTrue(text.contains("14/2/2026 · Thứ Bảy"))
        assertTrue(text.contains("• Giỗ Ông — Sự kiện · Trước 1 ngày · 07:30"))
        assertTrue(text.contains("17/2/2026 · Thứ Ba"))
        assertTrue(text.contains("Âm lịch: 1/1 · Ngày ${observances.days[1].dayCanChi}"))
        assertTrue(text.contains("• Tết Nguyên Đán — Ngày lễ"))
        assertTrue(text.contains("• Giỗ Bà — Ngày giỗ · Nhắc lúc 06:00"))
        assertTrue(text.indexOf("14/2/2026") < text.indexOf("17/2/2026"))
    }

    @Test
    fun build_emptyMonthIncludesZeroSummaryAndEmptyMessage() {
        val empty = MonthObservancesBuilder.build(
            month = YearMonth.of(2026, 2),
            holidays = emptyMap(),
            events = emptyList(),
            anniversaries = emptyList(),
            giReminderHour = null,
        )
        val text = MonthObservancesText.build(empty)
        assertTrue(text.contains("Tóm tắt: 0 ngày lễ · 0 sự kiện · 0 ngày giỗ"))
        assertTrue(text.contains("Tháng này chưa có ngày lễ hay sự kiện nào."))
        assertFalse(text.contains("•"))
    }

    @Test
    fun build_marksLeapLunarMonthAndOmitsMissingReminder() {
        val month = YearMonth.of(2023, 4)
        val day = ObservanceDay(
            date = LocalDate.of(2023, 4, 1),
            weekday = "Thứ Bảy",
            lunarDay = 11,
            lunarMonth = 2,
            lunarLeap = true,
            dayCanChi = "Giáp Tý",
            items = listOf(ObservanceItem("Lễ thử", ObservanceKind.HOLIDAY, null)),
        )
        val text = MonthObservancesText.build(
            MonthObservances(
                month = month,
                days = listOf(day),
                holidayCount = 1,
                eventCount = 0,
                giCount = 0,
            ),
        )
        assertTrue(text.contains("Âm lịch: 11/2 nhuận · Ngày Giáp Tý"))
        assertTrue(text.contains("• Lễ thử — Ngày lễ"))
        assertFalse(text.contains("Nhắc lúc"))
    }

    @Test
    fun title_namesMonthAndYear() {
        assertEquals("Lễ & Giỗ tháng 2 · 2026", MonthObservancesText.title(YearMonth.of(2026, 2)))
    }
}
