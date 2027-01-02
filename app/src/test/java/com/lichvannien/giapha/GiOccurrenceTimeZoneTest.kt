package com.lichvannien.giapha

import com.lichvannien.giapha.data.AnniversaryItem
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.LunarCalendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class GiOccurrenceTimeZoneTest {
    @Test
    fun occurrenceCountsCalendarDaysAcrossDstSpringForward() {
        val originalZone = TimeZone.getDefault()
        try {
            TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
            // 2026-03-08 is the US spring-forward day (23-hour day); the giỗ on 2026-03-09 is
            // tomorrow in calendar days even though less than 24 hours away.
            val lunar = LunarCalendar.solarToLunar(9, 3, 2026)
            val item = AnniversaryItem(
                id = "gio-dst",
                title = "Giỗ DST",
                lunarDay = lunar.day,
                lunarMonth = lunar.month,
                deathYear = 2020,
            )
            val today = Calendar.getInstance().apply {
                clear()
                set(2026, Calendar.MARCH, 8, 0, 0, 0)
            }
            val occurrence = GiaPhaHelpers.resolveOccurrence(item, today)
            assertNotNull(occurrence)
            assertEquals(9, occurrence!!.solarDay)
            assertEquals(3, occurrence.solarMonth)
            assertEquals(2026, occurrence.solarYear)
            assertEquals(1, occurrence.daysRemaining)
            assertEquals(8, occurrence.tienDay)
            assertEquals(3, occurrence.tienMonth)
            assertEquals(0, occurrence.tienDaysRemaining)
        } finally {
            TimeZone.setDefault(originalZone)
        }
    }
}
