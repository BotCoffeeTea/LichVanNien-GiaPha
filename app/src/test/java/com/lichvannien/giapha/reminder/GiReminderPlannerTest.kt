package com.lichvannien.giapha.reminder

import com.lichvannien.giapha.data.AnniversaryItem
import com.lichvannien.giapha.data.LunarCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class GiReminderPlannerTest {
    private fun calendarOf(day: Int, month: Int, year: Int): Calendar = Calendar.getInstance().apply {
        clear()
        set(year, month - 1, day, 0, 0, 0)
    }

    private fun offset(calendar: Calendar, days: Int): Calendar =
        (calendar.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, days) }

    private val giDate = LunarCalendar.lunarToSolar(1, 1, 2026)!!

    private val item = AnniversaryItem(
        id = "gio-1",
        title = "Giỗ Ông",
        lunarDay = 1,
        lunarMonth = 1,
        deathYear = 2020,
    )

    @Test
    fun dayBeforeShowsCaoGioEvenWhenOneDayLeadIsSelected() {
        val dayBefore = offset(calendarOf(giDate.day, giDate.month, giDate.year), -1)
        val plan = GiReminderPlanner.plan(listOf(item), dayBefore, listOf(7, 3, 1, 0))

        assertEquals(1, plan.size)
        assertEquals("🕯️ Hôm nay lễ Cáo Giỗ (Tiên Thường): Giỗ Ông", plan.single().title)
        assertEquals(
            "Ngày mai là chính giỗ ${giDate.day}/${giDate.month}/${giDate.year} (Âm lịch 1/1).",
            plan.single().text,
        )
        assertEquals("gio-1".hashCode(), plan.single().notificationId)
    }

    @Test
    fun dayBeforeStillShowsCaoGioWhenOneDayLeadIsNotSelected() {
        val dayBefore = offset(calendarOf(giDate.day, giDate.month, giDate.year), -1)
        val plan = GiReminderPlanner.plan(listOf(item), dayBefore, listOf(0))

        assertEquals(1, plan.size)
        assertEquals("🕯️ Hôm nay lễ Cáo Giỗ (Tiên Thường): Giỗ Ông", plan.single().title)
    }

    @Test
    fun anniversaryDayShowsTodayMessageWithTheSameStableId() {
        val today = calendarOf(giDate.day, giDate.month, giDate.year)
        val plan = GiReminderPlanner.plan(listOf(item), today, listOf(7, 3, 1, 0))

        assertEquals(1, plan.size)
        assertEquals("🕯️ Hôm nay là ngày giỗ: Giỗ Ông", plan.single().title)
        assertEquals(
            "Ngày giỗ ${giDate.day}/${giDate.month}/${giDate.year} (Âm lịch 1/1)",
            plan.single().text,
        )
        assertEquals("gio-1".hashCode(), plan.single().notificationId)
    }

    @Test
    fun selectedLeadDayShowsCountdown() {
        val sevenDaysBefore = offset(calendarOf(giDate.day, giDate.month, giDate.year), -7)
        val plan = GiReminderPlanner.plan(listOf(item), sevenDaysBefore, listOf(7, 3, 1, 0))

        assertEquals(1, plan.size)
        assertEquals("⏳ Còn 7 ngày tới giỗ: Giỗ Ông", plan.single().title)
        assertEquals(
            "Ngày giỗ ${giDate.day}/${giDate.month}/${giDate.year} (Âm lịch 1/1)",
            plan.single().text,
        )
    }

    @Test
    fun unselectedLeadDayProducesNoNotification() {
        val twoDaysBefore = offset(calendarOf(giDate.day, giDate.month, giDate.year), -2)
        val plan = GiReminderPlanner.plan(listOf(item), twoDaysBefore, listOf(7, 3, 1, 0))

        assertTrue(plan.isEmpty())
    }
}
