package com.lichvannien.giapha.wallpaper

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class WallpaperRefreshRulesTest {
    @Test
    fun nextRefresh_isOneMinuteAfterMidnightTomorrowWhenEvening() {
        val now = LocalDateTime.of(2026, 2, 17, 23, 30)
        assertEquals(LocalDateTime.of(2026, 2, 18, 0, 1), WallpaperRefreshRules.nextRefreshAt(now))
    }

    @Test
    fun nextRefresh_isTodayShortlyAfterMidnight() {
        assertEquals(
            LocalDateTime.of(2026, 2, 18, 0, 1),
            WallpaperRefreshRules.nextRefreshAt(LocalDateTime.of(2026, 2, 18, 0, 0)),
        )
        assertEquals(
            LocalDateTime.of(2026, 2, 18, 0, 1),
            WallpaperRefreshRules.nextRefreshAt(LocalDateTime.of(2026, 2, 18, 0, 0, 30)),
        )
    }

    @Test
    fun nextRefresh_skipsToTomorrowAtOrAfterRefreshTime() {
        assertEquals(
            LocalDateTime.of(2026, 2, 19, 0, 1),
            WallpaperRefreshRules.nextRefreshAt(LocalDateTime.of(2026, 2, 18, 0, 1)),
        )
        assertEquals(
            LocalDateTime.of(2026, 2, 19, 0, 1),
            WallpaperRefreshRules.nextRefreshAt(LocalDateTime.of(2026, 2, 18, 12, 0)),
        )
    }

    @Test
    fun refreshIsDue_whenNoRunOrOlderDate() {
        val today = LocalDate.of(2026, 2, 18)
        assertTrue(WallpaperRefreshRules.isDue(null, today))
        assertTrue(WallpaperRefreshRules.isDue("2026-02-17", today))
        assertFalse(WallpaperRefreshRules.isDue("2026-02-18", today))
    }
}
