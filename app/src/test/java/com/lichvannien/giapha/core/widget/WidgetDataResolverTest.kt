package com.lichvannien.giapha.core.widget

import com.lichvannien.giapha.core.calendar.AnniversaryEntry
import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.GiReminderEventBuilder
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.RepeatRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class WidgetDataResolverTest {
    @Test
    fun build_formatsDayLunarCanChiSolarTermAndMonthGrid() {
        val now = LocalDateTime.of(2026, 2, 17, 13, 12)
        val model = WidgetDataResolver.build(now, emptyList(), emptyList())

        assertEquals("13:12", model.clock)
        assertEquals("Thứ Ba", model.weekday)
        assertEquals("17", model.solarDay)
        assertEquals("Tháng 02", model.solarMonthLabel)
        assertEquals("2026", model.solarYearLabel)
        assertEquals("17/02/2026", model.solarFull)
        assertEquals("01", model.lunarDay)
        assertEquals("Tháng 01", model.lunarMonthLabel)
        assertEquals("Bính Ngọ", model.lunarYearLabel)
        assertEquals("Âm lịch: 01/01 · Bính Ngọ", model.lunarDateLine)
        assertEquals("Ngày Nhâm Tuất, Tháng Canh Dần", model.canChiLine)
        assertTrue(model.solarTermLine.startsWith("Tiết khí: "))
        assertEquals("THÁNG 02/2026", model.monthGrid.title)
        assertEquals(listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN"), model.monthGrid.weekdays)
    }

    @Test
    fun monthGrid_startsMondayAndCoversEveryDayWithLunarDay() {
        val model = WidgetDataResolver.build(
            LocalDateTime.of(2026, 3, 1, 8, 0),
            emptyList(),
            emptyList(),
        )
        val weeks = model.monthGrid.weeks
        assertTrue(weeks.size in 4..6)
        assertTrue(weeks.all { it.size == 7 })
        assertEquals(LocalDate.of(2026, 2, 23), weeks.first().first().date)
        assertFalse(weeks.first().first().inCurrentMonth)
        val today = weeks.flatten().single { it.isToday }
        assertEquals(LocalDate.of(2026, 3, 1), today.date)
        assertEquals(1, today.solarDay)
        val lunarToday = LunarCalendar.solarToLunar(LocalDate.of(2026, 3, 1))
        assertEquals(lunarToday.day, today.lunarDay)
        val marchLast = weeks.flatten().single { it.date == LocalDate.of(2026, 3, 31) }
        assertTrue(marchLast.inCurrentMonth)
    }

    @Test
    fun monthGrid_usesFourRowsWhenShortMonthStartsOnMonday() {
        val model = WidgetDataResolver.build(
            LocalDateTime.of(2021, 2, 1, 8, 0),
            emptyList(),
            emptyList(),
        )
        val weeks = model.monthGrid.weeks
        assertEquals(4, weeks.size)
        assertEquals(LocalDate.of(2021, 2, 1), weeks.first().first().date)
        assertEquals(LocalDate.of(2021, 2, 28), weeks.last().last().date)
    }

    @Test
    fun events_mergeHolidayPersonalAndMemorialWithCategoriesAndSorting() {
        val today = LocalDate.of(2026, 2, 11)
        val events = listOf(
            Event(
                id = "personal",
                title = "Sinh nhật An",
                calendarType = CalendarType.SOLAR,
                solarDate = LocalDate.of(1990, 2, 12),
                repeatRule = RepeatRule.ANNUAL,
            ),
            Event(
                id = "memorial",
                title = "Giỗ Ông",
                kind = EventKind.MEMORIAL,
                calendarType = CalendarType.LUNAR,
                lunarDate = LunarDate(2020, 1, 1),
                repeatRule = RepeatRule.ANNUAL,
            ),
            Event(
                id = "disabled",
                title = "Đã tắt",
                solarDate = LocalDate.of(2026, 2, 10),
                enabled = false,
            ),
            Event(
                id = "past",
                title = "Một lần đã qua",
                solarDate = LocalDate.of(2026, 1, 1),
                repeatRule = RepeatRule.NONE,
            ),
        )
        val model = WidgetDataResolver.build(
            today.atTime(9, 30),
            events,
            emptyList(),
        )
        assertEquals(3, model.events.size)
        assertTrue(model.events.none { it.title == "Đã tắt" })
        assertTrue(model.events.none { it.title == "Một lần đã qua" })
        assertEquals(WidgetCategory.PERSONAL, model.events.first { it.title == "Sinh nhật An" }.category)
        assertEquals("personal", model.events.first { it.title == "Sinh nhật An" }.eventId)
        assertEquals(WidgetCategory.FAMILY, model.events.first { it.title == "Giỗ Ông" }.category)
        assertEquals(WidgetCategory.VIETNAM, model.events.first { it.title == "Tết Nguyên Đán" }.category)
    }

    @Test
    fun events_capAtThreeAndIgnoreLunarDay30FallbackIsHandledByCore() {
        val today = LocalDate.of(2024, 2, 20)
        val events = (1..5).map { index ->
            Event(
                id = "e$index",
                title = "Sự kiện $index",
                solarDate = LocalDate.of(2024, 4, index),
                repeatRule = RepeatRule.NONE,
            )
        }
        val fallbackDay = LunarCalendar.lunarToSolar(LunarDate(2024, 1, 29))
        val anniversary = AnniversaryEntry("Giỗ ngày 30", lunarDay = 30, lunarMonth = 1)
        val model = WidgetDataResolver.build(
            today.atTime(10, 0),
            events,
            listOf(anniversary),
        )
        assertEquals(3, model.events.size)
        assertTrue(model.events.any { it.title == "Giỗ ngày 30" && it.date == fallbackDay })
        assertEquals(WidgetCategory.FAMILY, model.events.first { it.title == "Giỗ ngày 30" }.category)
    }

    @Test
    fun soGioThatBecameReminderEventIsNotRepeated() {
        val today = LocalDateTime.of(2026, 2, 10, 8, 0)
        val from = today.toLocalDate()
        val reminderId = GiReminderEventBuilder.bookReminderEventId("gt-1")
        val lunarDay = 1
        val lunarMonth = 1
        val lunarYear = LunarCalendar.solarToLunar(from).year
        val event = Event(
            id = reminderId,
            title = "Giỗ Ông Nội",
            kind = EventKind.MEMORIAL,
            calendarType = CalendarType.LUNAR,
            lunarDate = LunarDate(lunarYear, lunarMonth, lunarDay),
            repeatRule = RepeatRule.ANNUAL,
            enabled = true,
        )
        val entry = AnniversaryEntry(
            title = "Giỗ Ông Nội",
            lunarDay = lunarDay,
            lunarMonth = lunarMonth,
            reminderEventId = reminderId,
        )
        val model = WidgetDataResolver.build(today, listOf(event), listOf(entry))
        val matches = model.events.filter { it.title == "Giỗ Ông Nội" }
        assertEquals(1, matches.size)
        assertEquals(reminderId, matches.single().eventId)
    }
}
