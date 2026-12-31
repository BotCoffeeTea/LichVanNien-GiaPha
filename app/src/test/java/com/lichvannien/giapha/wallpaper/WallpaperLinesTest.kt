package com.lichvannien.giapha.wallpaper

import com.lichvannien.giapha.core.calendar.DayInfoProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WallpaperLinesTest {
    private val dayInfo = DayInfoProvider()

    @Test
    fun lines_coverEveryWallpaperLine() {
        val lines = WallpaperRenderer.lines(dayInfo.dayInfo(LocalDate.of(2026, 2, 10)), emptyList())
        assertEquals(WallpaperLine.entries.toSet(), lines.keys)
    }

    @Test
    fun lines_carryBothSolarAndLunarDatesAndHours() {
        val lines = WallpaperRenderer.lines(dayInfo.dayInfo(LocalDate.of(2026, 2, 17)), emptyList())
        assertEquals("17", lines[WallpaperLine.SOLAR_DAY])
        assertEquals("Tháng 2 · 2026", lines[WallpaperLine.SOLAR_MONTH])
        assertEquals("1", lines[WallpaperLine.LUNAR_DAY])
        assertEquals("Tháng 1 · 2026", lines[WallpaperLine.LUNAR_MONTH])
        assertNotNull(lines[WallpaperLine.WEEKDAY])
        assertTrue(lines[WallpaperLine.HOURS_1].orEmpty().contains("h"))
        assertTrue(lines[WallpaperLine.HOURS_2].orEmpty().contains("h"))
        assertEquals("Dương lịch", lines[WallpaperLine.SOLAR_LABEL])
        assertEquals("Âm lịch", lines[WallpaperLine.LUNAR_LABEL])
        assertTrue(lines[WallpaperLine.STEMS_DAY].orEmpty().startsWith("Ngày "))
        assertTrue(lines[WallpaperLine.STEMS_MONTH].orEmpty().startsWith("Tháng "))
        assertTrue(lines[WallpaperLine.STEMS_YEAR].orEmpty().startsWith("Năm "))
        assertTrue(lines[WallpaperLine.STEMS_TERM].orEmpty().startsWith("Tiết "))
    }

    @Test
    fun leapMonth_isShownAsNhuanInLunarMonthLine() {
        val lines = WallpaperRenderer.lines(dayInfo.dayInfo(LocalDate.of(2023, 4, 1)), emptyList())
        assertEquals("Tháng 2 nhuận · 2023", lines[WallpaperLine.LUNAR_MONTH])
    }

    @Test
    fun events_fillUpToThreeLinesAndDefaultToNoEvent() {
        val today = LocalDate.of(2026, 2, 17)
        val withoutEvents = WallpaperRenderer.lines(dayInfo.dayInfo(today), emptyList())
        assertEquals("Sự kiện sắp tới", withoutEvents[WallpaperLine.EVENTS_TITLE])
        assertEquals("Chưa có sự kiện", withoutEvents[WallpaperLine.EVENT_1])
        assertNull(withoutEvents[WallpaperLine.EVENT_2])
        assertNull(withoutEvents[WallpaperLine.EVENT_3])

        val longTitle = "Lễ giỗ tổ dòng họ Nguyễn Văn tại từ đường chi nhất thành phố Hà Nội"
        val events = listOf(
            WallpaperEvent("Giỗ Ông", LocalDate.of(2026, 2, 20)),
            WallpaperEvent(longTitle, LocalDate.of(2026, 2, 17)),
            WallpaperEvent("Họp họ", LocalDate.of(2026, 3, 1)),
            WallpaperEvent("Không hiển thị", LocalDate.of(2026, 4, 1)),
        )
        val lines = WallpaperRenderer.lines(dayInfo.dayInfo(today), events)
        assertEquals("Giỗ Ông · 3 ngày", lines[WallpaperLine.EVENT_1])
        assertEquals("${longTitle.take(48)} · 0 ngày", lines[WallpaperLine.EVENT_2])
        assertEquals("Họp họ · 12 ngày", lines[WallpaperLine.EVENT_3])
    }

    @Test
    fun tetLine_greetsOnTetAndCountsDownBeforeIt() {
        assertEquals(
            "CHÚC MỪNG NĂM MỚI",
            WallpaperRenderer.lines(dayInfo.dayInfo(LocalDate.of(2026, 2, 17)), emptyList())[WallpaperLine.TET],
        )
        assertEquals(
            "Còn 16 ngày nữa tới Tết Nguyên Đán",
            WallpaperRenderer.lines(dayInfo.dayInfo(LocalDate.of(2026, 2, 1)), emptyList())[WallpaperLine.TET],
        )
    }

    @Test
    fun defaultLineStyles_coverEveryLineAndClampingKeepsLinesOnScreen() {
        val styles = defaultLineStyles()
        assertEquals(WallpaperLine.entries.toSet(), styles.keys)
        assertTrue(styles.values.all { it.enabled && it.scale == 1f })

        val clamped = LineStyle(x = -40, y = 5000, enabled = false, scale = 9f).clamped()
        assertEquals(0, clamped.x)
        assertEquals(2400, clamped.y)
        assertEquals(2f, clamped.scale, 0.0001f)
        assertEquals(0.4f, LineStyle(0, 0, scale = 0f).clamped().scale, 0.0001f)
    }
}
