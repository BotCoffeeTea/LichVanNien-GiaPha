package com.lichvannien.giapha.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.LocalDate

class PrayerSuggestionTest {
    private val provider = DayInfoProvider()

    @Test
    fun everyDayOfAYearSuggestsAPrayerThatExists() {
        val ids = prayerIds()
        var date = LocalDate.of(2024, 1, 1)
        val end = LocalDate.of(2024, 12, 31)
        while (!date.isAfter(end)) {
            val (id, title) = PrayerSuggestion.forDay(provider.dayInfo(date))
            assertTrue("Missing prayer $id for $date", ids.contains(id))
            assertTrue(title.isNotBlank())
            date = date.plusDays(1)
        }
    }

    @Test
    fun tetSuggestsTetPrayer() {
        val info = provider.dayInfo(LocalDate.of(2024, 2, 10))
        assertEquals("tet-nguyen-dan", PrayerSuggestion.forDay(info).first)
    }

    private fun prayerIds(): Set<String> {
        val file = listOf(
            File("src/main/assets/prayers.json"),
            File("app/src/main/assets/prayers.json"),
        ).firstOrNull { it.exists() } ?: error("prayers.json not found")
        return Regex("\"id\"\\s*:\\s*\"([^\"]+)\"")
            .findAll(file.readText())
            .map { it.groupValues[1] }
            .toSet()
    }
}
