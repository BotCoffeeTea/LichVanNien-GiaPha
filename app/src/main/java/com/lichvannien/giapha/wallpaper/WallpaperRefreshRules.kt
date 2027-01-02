package com.lichvannien.giapha.wallpaper

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/** Pure rules for the daily lock-screen refresh, kept free of Android types for unit tests. */
object WallpaperRefreshRules {
    /** Local time of the daily refresh, one minute after midnight so the date has already changed. */
    val REFRESH_TIME: LocalTime = LocalTime.of(0, 1)

    /** Next refresh instant strictly after [now]: today's [REFRESH_TIME] if still ahead, else tomorrow's. */
    fun nextRefreshAt(now: LocalDateTime): LocalDateTime {
        val todayTarget = LocalDateTime.of(now.toLocalDate(), REFRESH_TIME)
        return if (todayTarget.isAfter(now)) todayTarget else todayTarget.plusDays(1)
    }

    /** True when the wallpaper has not yet been rendered for [today]. */
    fun isDue(lastDate: String?, today: LocalDate): Boolean = lastDate != today.toString()
}
