package com.lichvannien.giapha.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class CalendarWidgetTextTest {
    private val provider = DayInfoProvider()

    @Test
    fun build_showsSolarDayWeekdayLunarAndCanChi() {
        val day = provider.dayInfo(LocalDate.of(2026, 2, 17))
        val texts = CalendarWidgetText.build(day, null)
        assertEquals("17", texts.solarDay)
        assertEquals(day.weekday.uppercase(), texts.weekday)
        assertEquals("Âm lịch: 01/01", texts.lunarLine)
        assertEquals("Ngày ${day.dayCanChi} · Tháng ${day.monthCanChi}", texts.canChiLine)
        assertNull(texts.upcomingLine)
    }

    @Test
    fun build_marksLeapMonth() {
        val day = provider.dayInfo(LocalDate.of(2023, 4, 1))
        assertEquals("Âm lịch: 11/02 (nhuận)", CalendarWidgetText.build(day, null).lunarLine)
    }

    @Test
    fun build_formatsTodayAndUpcomingCountdown() {
        val day = provider.dayInfo(LocalDate.of(2026, 2, 17))
        assertEquals(
            "Hôm nay: Tết Nguyên Đán",
            CalendarWidgetText.build(day, UpcomingCandidate(0, 1, "Tết Nguyên Đán")).upcomingLine,
        )
        assertEquals(
            "Còn 3 ngày: Giỗ Ông",
            CalendarWidgetText.build(day, UpcomingCandidate(3, 0, "Giỗ Ông")).upcomingLine,
        )
        assertNull(CalendarWidgetText.build(day, UpcomingCandidate(3, 0, "  ")).upcomingLine)
    }

    @Test
    fun anniversaryCandidates_showSoGioWhenNearerThanEventsAndHolidays() {
        val today = LocalDate.of(2026, 2, 10)
        val gioCandidates = CalendarWidgetText.anniversaryCandidates(
            entries = listOf(AnniversaryEntry("Giỗ Bà", lunarDay = 1, lunarMonth = 1)),
            from = today,
        )
        assertEquals(7, gioCandidates.single().days)
        assertEquals("Giỗ Bà", gioCandidates.single().title)
        assertEquals(0, gioCandidates.single().priority)

        val holidayCloser = CalendarWidgetText.nearest(
            gioCandidates + listOf(
                UpcomingCandidate(10, 0, "Sự kiện xa"),
                UpcomingCandidate(5, 1, "Ngày lễ"),
            ),
        )
        assertEquals("Ngày lễ", holidayCloser!!.title)

        val gioCloser = CalendarWidgetText.nearest(
            gioCandidates + listOf(
                UpcomingCandidate(10, 0, "Sự kiện xa"),
                UpcomingCandidate(9, 1, "Ngày lễ"),
            ),
        )
        assertEquals("Giỗ Bà", gioCloser!!.title)
        assertEquals(
            "Còn 7 ngày: Giỗ Bà",
            CalendarWidgetText.build(provider.dayInfo(today), gioCloser).upcomingLine,
        )
    }

    @Test
    fun nearest_prefersSoonestThenUserEntryAndIgnoresPast() {
        val picked = CalendarWidgetText.nearest(
            listOf(
                UpcomingCandidate(-1, 0, "Hôm qua"),
                UpcomingCandidate(5, 1, "Rằm tháng Giêng"),
                UpcomingCandidate(5, 0, "Giỗ Bà"),
                UpcomingCandidate(30, 0, "Giỗ xa"),
            ),
        )
        assertEquals(5, picked!!.days)
        assertEquals("Giỗ Bà", picked.title)
        assertNull(CalendarWidgetText.nearest(listOf(UpcomingCandidate(-2, 0, "Cũ"))))
    }
}
