package com.lichvannien.giapha.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class HolidayCatalogTest {
    private val catalog = HolidayCatalog()

    @Test
    fun nationalDay_isListed() {
        val names = catalog.holidaysOn(LocalDate.of(2025, 9, 2)).map { it.name }
        assertTrue(names.contains("Quốc khánh Việt Nam"))
    }

    @Test
    fun tet2024_containsTetNguyenDan() {
        val names = catalog.holidaysOn(LocalDate.of(2024, 2, 10)).map { it.name }
        assertTrue(names.contains("Tết Nguyên Đán"))
    }

    @Test
    fun hungKingsDay2024_matchesLunarDate() {
        val names = catalog.holidaysOn(LocalDate.of(2024, 4, 18)).map { it.name }
        assertTrue(names.contains("Giỗ Tổ Hùng Vương"))
    }

    @Test
    fun upcomingHolidays_areSortedAndFutureOrToday() {
        val from = LocalDate.of(2025, 8, 20)
        val upcoming = catalog.upcomingHolidays(from, 4)
        assertEquals(4, upcoming.size)
        assertTrue(upcoming.all { !it.date.isBefore(from) })
        assertEquals(upcoming.map { it.date }.sorted(), upcoming.map { it.date })
    }
}
