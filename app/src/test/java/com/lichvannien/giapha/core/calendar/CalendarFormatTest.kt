package com.lichvannien.giapha.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class CalendarFormatTest {
    @Test
    fun lunarLong_usesVietnameseDayAndMonthNames() {
        assertEquals(
            "Mùng 1 tháng Giêng, năm Giáp Thìn",
            CalendarFormat.lunarLong(LunarDate(2024, 1, 1), "Giáp Thìn"),
        )
        assertEquals(
            "Rằm tháng Bảy, năm Giáp Thìn",
            CalendarFormat.lunarLong(LunarDate(2024, 7, 15), "Giáp Thìn"),
        )
        assertEquals(
            "Ngày 5 tháng Mười một, năm Giáp Thìn",
            CalendarFormat.lunarLong(LunarDate(2024, 11, 5), "Giáp Thìn"),
        )
    }

    @Test
    fun lunarLong_marksLeapMonth() {
        assertEquals(
            "Ngày 10 tháng Ba nhuận, năm Giáp Thìn",
            CalendarFormat.lunarLong(LunarDate(2024, 3, 10, isLeapMonth = true), "Giáp Thìn"),
        )
    }

    @Test
    fun lunarMonthName_fallsBackForUnknownMonth() {
        assertEquals("tháng 13", CalendarNames.lunarMonthName(13))
        assertEquals("Hai nhuận", CalendarNames.lunarMonthName(2, isLeap = true))
    }

    @Test
    fun weekday_namesUseConsistentTitleCase() {
        assertEquals("Thứ Hai", CalendarFormat.weekday(LocalDate.of(2026, 2, 16)))
        assertEquals("Thứ Ba", CalendarFormat.weekday(LocalDate.of(2026, 2, 17)))
        assertEquals("Thứ Bảy", CalendarFormat.weekday(LocalDate.of(2026, 2, 14)))
        assertEquals("Chủ Nhật", CalendarFormat.weekday(LocalDate.of(2026, 2, 15)))
        assertEquals("Chủ Nhật, 15 tháng 2, 2026", CalendarFormat.solarLong(LocalDate.of(2026, 2, 15)))
    }
}
