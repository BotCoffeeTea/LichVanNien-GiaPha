package com.lichvannien.giapha.core.events

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class EventMonthFilterTest {
    @Test
    fun noMonthSelected_keepsEveryOccurrence() {
        assertTrue(EventMonthFilter.matches(LocalDate.of(2026, 3, 10), null))
        assertTrue(EventMonthFilter.matches(null, null))
    }

    @Test
    fun selectedMonth_matchesOnlyOccurrencesInThatMonth() {
        val march = YearMonth.of(2026, 3)
        assertTrue(EventMonthFilter.matches(LocalDate.of(2026, 3, 1), march))
        assertTrue(EventMonthFilter.matches(LocalDate.of(2026, 3, 31), march))
        assertFalse(EventMonthFilter.matches(LocalDate.of(2026, 2, 28), march))
        assertFalse(EventMonthFilter.matches(LocalDate.of(2027, 3, 1), march))
        assertFalse(EventMonthFilter.matches(null, march))
    }

    @Test
    fun label_formatsMonthAndYear() {
        assertEquals("Tháng 3 · 2026", EventMonthFilter.label(YearMonth.of(2026, 3)))
        assertEquals("Tháng 12 · 2027", EventMonthFilter.label(YearMonth.of(2027, 12)))
    }
}
