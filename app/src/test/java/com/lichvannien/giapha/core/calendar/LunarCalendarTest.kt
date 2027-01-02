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

    @Test
    fun leapMonthOf_findsOnlyYearsWithLeapMonth() {
        assertEquals(2, LunarCalendar.leapMonthOf(2023))
        assertEquals(null, LunarCalendar.leapMonthOf(2024))
        assertEquals(4, LunarCalendar.leapMonthOf(2020))
        assertEquals(null, LunarCalendar.leapMonthOf(1700))
    }

    @Test
    fun solarTerm_isShownOnTheDateContainingItsInstant() {
        assertEquals("Đại hàn", LunarCalendar.solarTerm(LocalDate.of(2024, 2, 3)))
        assertEquals("Lập xuân", LunarCalendar.solarTerm(LocalDate.of(2024, 2, 4)))
        assertEquals("Xuân phân", LunarCalendar.solarTerm(LocalDate.of(2024, 3, 20)))
        assertEquals("Hạ chí", LunarCalendar.solarTerm(LocalDate.of(2024, 6, 21)))
        assertEquals("Thu phân", LunarCalendar.solarTerm(LocalDate.of(2024, 9, 22)))
        assertEquals("Đông chí", LunarCalendar.solarTerm(LocalDate.of(2024, 12, 21)))
    }

    @Test
    fun solarTerm_matchesImportedPrayerCalendarForEveryDayOf2024() {
        var date = LocalDate.of(2024, 1, 1)
        while (date.year == 2024) {
            assertEquals(
                "Mismatch on $date",
                com.lichvannien.giapha.data.LunarCalendar.tietKhiForDate(
                    date.dayOfMonth,
                    date.monthValue,
                    date.year,
                ),
                LunarCalendar.solarTerm(date),
            )
            date = date.plusDays(1)
        }
    }
}
