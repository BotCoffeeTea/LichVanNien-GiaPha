package com.lichvannien.giapha.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class LockscreenTextTest {
    private val provider = DayInfoProvider()

    @Test
    fun build_showsSolarLunarAndCanChiLines() {
        val day = provider.dayInfo(LocalDate.of(2026, 2, 17))
        val texts = LockscreenText.build(day, null)
        assertEquals(day.weekday.uppercase(), texts.weekday)
        assertEquals("17/02", texts.solarShort)
        assertEquals("Âm lịch: 01/01 · Ngày ${day.dayCanChi}", texts.lunarLine)
        assertEquals("Lịch Âm Dương & Gia Lễ Cổ Truyền", texts.countdownLine)
    }

    @Test
    fun build_marksLeapMonthInLunarLine() {
        val day = provider.dayInfo(LocalDate.of(2023, 4, 1))
        val texts = LockscreenText.build(day, null)
        assertEquals("Âm lịch: 11/02 (nhuận) · Ngày ${day.dayCanChi}", texts.lunarLine)
    }

    @Test
    fun build_formatsTodayAndUpcomingCountdown() {
        val day = provider.dayInfo(LocalDate.of(2026, 2, 17))
        assertEquals(
            "Hôm nay: Giỗ Ông",
            LockscreenText.build(day, UpcomingCandidate(0, 0, "Giỗ Ông")).countdownLine,
        )
        assertEquals(
            "Còn 3 ngày: Rằm tháng Giêng",
            LockscreenText.build(day, UpcomingCandidate(3, 1, "Rằm tháng Giêng")).countdownLine,
        )
        assertEquals(
            "Lịch Âm Dương & Gia Lễ Cổ Truyền",
            LockscreenText.build(day, UpcomingCandidate(3, 0, "  ")).countdownLine,
        )
    }

    @Test
    fun pickNearest_prefersSoonestThenUserEntriesWithinWindow() {
        val candidates = listOf(
            UpcomingCandidate(10, 1, "Tết Trung Thu"),
            UpcomingCandidate(4, 1, "Quốc khánh"),
            UpcomingCandidate(4, 0, "Giỗ Bà"),
            UpcomingCandidate(90, 0, "Giỗ xa"),
        )
        val picked = LockscreenText.pickNearest(candidates)
        assertNotNull(picked)
        assertEquals(4, picked!!.days)
        assertEquals("Giỗ Bà", picked.title)

        assertNull(LockscreenText.pickNearest(candidates, maxDays = 3))
        assertNull(LockscreenText.pickNearest(listOf(UpcomingCandidate(-1, 0, "Hôm qua"))))
    }

    @Test
    fun build_respectsLockscreenOptions() {
        val day = provider.dayInfo(LocalDate.of(2023, 4, 1))
        val upcoming = UpcomingCandidate(2, 0, "Giỗ Ông")

        val noLunar = LockscreenText.build(day, upcoming, LockscreenOptions(showLunar = false))
        assertEquals("", noLunar.lunarLine)
        assertEquals("Còn 2 ngày: Giỗ Ông", noLunar.countdownLine)

        val noCountdown = LockscreenText.build(day, upcoming, LockscreenOptions(showCountdown = false))
        assertEquals("", noCountdown.countdownLine)
        assertEquals("Âm lịch: 11/02 (nhuận) · Ngày ${day.dayCanChi}", noCountdown.lunarLine)

        val noLeap = LockscreenText.build(day, upcoming, LockscreenOptions(showLeap = false))
        assertEquals("Âm lịch: 11/02 · Ngày ${day.dayCanChi}", noLeap.lunarLine)

        val allOff = LockscreenText.build(day, upcoming, LockscreenOptions(false, false, false))
        assertEquals("", allOff.lunarLine)
        assertEquals("", allOff.countdownLine)
        assertEquals("01/04", allOff.solarShort)
        assertEquals(day.weekday.uppercase(), allOff.weekday)
    }
}
