package com.lichvannien.giapha.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import java.time.LocalDate

class TetCalendarTest {
    @Test
    fun nextTetIsLunarNewYearAndNotBeforeRequestedDate() {
        val from = LocalDate.of(2026, 12, 31)
        val tet = TetCalendar.nextTet(from)
        val lunar = LunarCalendar.solarToLunar(tet)

        assertFalse(tet.isBefore(from))
        assertEquals(1, lunar.day)
        assertEquals(1, lunar.month)
        assertFalse(lunar.isLeapMonth)
    }

    @Test
    fun returnsSameDateWhenRequestedDateIsTet() {
        val tet = TetCalendar.nextTet(LocalDate.of(2026, 12, 31))
        assertEquals(tet, TetCalendar.nextTet(tet))
    }
}
