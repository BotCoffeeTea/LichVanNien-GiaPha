package com.lichvannien.giapha.core.calendar

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Pure builders for the 4×2 home-screen calendar widget. */
data class CalendarWidgetTexts(
    val weekday: String,
    val solarDay: String,
    val lunarLine: String,
    val canChiLine: String,
    val upcomingLine: String?,
)

object CalendarWidgetText {
    fun build(day: DayInfo, upcoming: UpcomingCandidate?): CalendarWidgetTexts {
        val lunar = day.lunar
        val leap = if (lunar.isLeapMonth) " (nhuận)" else ""
        val lunarLine = "Âm lịch: %02d/%02d%s".format(lunar.day, lunar.month, leap)
        val canChiLine = "Ngày ${day.dayCanChi} · Tháng ${day.monthCanChi}"
        val upcomingLine = when {
            upcoming == null || upcoming.title.isBlank() -> null
            upcoming.days <= 0 -> "Hôm nay: ${upcoming.title}"
            else -> "Còn ${upcoming.days} ngày: ${upcoming.title}"
        }
        return CalendarWidgetTexts(
            weekday = day.weekday.uppercase(),
            solarDay = day.date.dayOfMonth.toString(),
            lunarLine = lunarLine,
            canChiLine = canChiLine,
            upcomingLine = upcomingLine,
        )
    }

    /** Nearest upcoming user event or holiday (today included); null when there is none. */
    fun nearest(candidates: List<UpcomingCandidate>): UpcomingCandidate? = candidates
        .filter { it.days >= 0 && it.title.isNotBlank() }
        .minWithOrNull(compareBy({ it.days }, { it.priority }, { it.title }))

    /** Upcoming Sổ Giỗ anniversaries as widget candidates alongside events and holidays. */
    fun anniversaryCandidates(
        entries: List<AnniversaryEntry>,
        from: LocalDate,
    ): List<UpcomingCandidate> = MonthObservancesBuilder.upcomingAnniversaries(entries, from)
        .map { anniversary ->
            UpcomingCandidate(
                days = ChronoUnit.DAYS.between(from, anniversary.date).toInt(),
                priority = 0,
                title = anniversary.title,
            )
        }
}
