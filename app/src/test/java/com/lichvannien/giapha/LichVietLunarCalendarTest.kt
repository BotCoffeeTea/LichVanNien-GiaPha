package com.lichvannien.giapha

import com.lichvannien.giapha.data.LunarCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LichVietLunarCalendarTest {
    @Test
    fun tet2024ConvertsBetweenSolarAndLunar() {
        val lunar = LunarCalendar.solarToLunar(10, 2, 2024)
        assertEquals(1, lunar.day)
        assertEquals(1, lunar.month)
        assertEquals(2024, lunar.year)

        val solar = LunarCalendar.lunarToSolar(1, 1, 2024)
        assertNotNull(solar)
        assertEquals(10, solar!!.day)
        assertEquals(2, solar.month)
        assertEquals(2024, solar.year)
    }

    @Test
    fun fullMoonOfSeventhMonth2024MatchesRoundTrip() {
        val solar = LunarCalendar.lunarToSolar(15, 7, 2024)
        assertNotNull(solar)
        val lunar = LunarCalendar.solarToLunar(solar!!.day, solar.month, solar.year)
        assertEquals(15, lunar.day)
        assertEquals(7, lunar.month)
        assertEquals(2024, lunar.year)
    }

    @Test
    fun impossibleLunarDateReturnsNull() {
        // Day 31 never exists in a lunar month; the converter must reject it rather than crash.
        assertNull(runCatching { LunarCalendar.lunarToSolar(31, 1, 2024) }.getOrNull())
    }
}
