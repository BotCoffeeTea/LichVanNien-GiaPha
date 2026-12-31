package com.lichvannien.giapha.core.calendar

import java.time.LocalDate

/** Lunar New Year date utilities for the Vietnamese lunar calendar. */
object TetCalendar {
    /**
     * Returns the next Lunar New Year's Day on or after [from].
     * The date is resolved by the app's existing lunar-to-solar conversion.
     */
    fun nextTet(from: LocalDate): LocalDate {
        val lunarYear = LunarCalendar.solarToLunar(from).year
        return (lunarYear..lunarYear + 2)
            .asSequence()
            .mapNotNull { year ->
                runCatching {
                    LunarCalendar.lunarToSolar(LunarDate(year, 1, 1, false))
                }.getOrNull()
            }
            .firstOrNull { !it.isBefore(from) }
            ?: error("Không tìm được ngày Tết tiếp theo từ $from")
    }
}
