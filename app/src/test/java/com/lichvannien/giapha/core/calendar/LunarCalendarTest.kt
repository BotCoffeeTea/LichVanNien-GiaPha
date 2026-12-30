package com.lichvannien.giapha.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class LunarCalendarTest {
    @Test
    fun solarToLunar_tet2024_isFirstDayOfFirstLunarMonth() {
        val lunar = LunarCalendar.solarToLunar(LocalDate.of(2024, 2, 10))
        assertEquals(LunarDate(2024, 1, 1), lunar)
    }

    @Test
    fun solarToLunar_beforeTet2024_isStillYearOfCat() {
        val lunar = LunarCalendar.solarToLunar(LocalDate.of(2024, 2, 9))
        assertEquals(2023, lunar.year)
        assertEquals(12, lunar.month)
        assertEquals(30, lunar.day)
    }

    @Test
    fun solarToLunar_leapMonth2023_isRecognized() {
        val lunar = LunarCalendar.solarToLunar(LocalDate.of(2023, 4, 1))
        assertEquals(2023, lunar.year)
        assertEquals(2, lunar.month)
        assertEquals(11, lunar.day)
        assertTrue(lunar.isLeapMonth)
    }

    @Test
    fun lunarToSolar_roundTripsKnownDates() {
        val dates = listOf(
            LocalDate.of(2024, 2, 10),
            LocalDate.of(2024, 9, 2),
            LocalDate.of(2025, 1, 29),
            LocalDate.of(2025, 10, 1),
            LocalDate.of(2026, 2, 17),
        )
        dates.forEach { date ->
            val lunar = LunarCalendar.solarToLunar(date)
            assertEquals(date, LunarCalendar.lunarToSolar(lunar))
        }
    }

    @Test
    fun lunarToSolar_rejectsImpossibleDay() {
        assertFalse(LunarCalendar.isValidLunarDate(31, 1, 2024))
        assertFalse(LunarCalendar.isValidLunarDate(30, 1, 2024))
        assertTrue(LunarCalendar.isValidLunarDate(30, 2, 2024))
    }

    @Test
    fun dayCanChi_isStableForKnownDate() {
        assertEquals("Giáp Thìn", LunarCalendar.dayCanChi(LocalDate.of(2024, 2, 10)))
    }

    @Test
    fun yearCanChi_2024_isGiapThin() {
        assertEquals("Giáp Thìn", LunarCalendar.yearCanChi(2024))
    }
}
