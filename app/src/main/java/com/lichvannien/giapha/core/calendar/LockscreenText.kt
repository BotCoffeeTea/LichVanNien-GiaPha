package com.lichvannien.giapha.core.calendar

/** Pure builders for the lock-screen calendar bar and its upcoming-day countdown. */
data class LockscreenOptions(
    val showLunar: Boolean = true,
    val showCountdown: Boolean = true,
    val showLeap: Boolean = true,
)

data class LockscreenTexts(
    val weekday: String,
    val solarShort: String,
    val lunarLine: String,
    val countdownLine: String,
)

data class UpcomingCandidate(
    val days: Int,
    val priority: Int,
    val title: String,
)

object LockscreenText {
    const val MAX_COUNTDOWN_DAYS = 60

    fun build(
        day: DayInfo,
        upcoming: UpcomingCandidate?,
        options: LockscreenOptions = LockscreenOptions(),
    ): LockscreenTexts {
        val lunar = day.lunar
        val leap = if (lunar.isLeapMonth && options.showLeap) " (nhuận)" else ""
        val lunarLine = if (!options.showLunar) "" else "Âm lịch: %02d/%02d%s · Ngày %s".format(
            lunar.day,
            lunar.month,
            leap,
            day.dayCanChi,
        )
        val countdown = when {
            !options.showCountdown -> ""
            upcoming == null || upcoming.title.isBlank() -> "Lịch Âm Dương & Gia Lễ Cổ Truyền"
            upcoming.days <= 0 -> "Hôm nay: ${upcoming.title}"
            else -> "Còn ${upcoming.days} ngày: ${upcoming.title}"
        }
        return LockscreenTexts(
            weekday = day.weekday.uppercase(),
            solarShort = "%02d/%02d".format(day.date.dayOfMonth, day.date.monthValue),
            lunarLine = lunarLine,
            countdownLine = countdown,
        )
    }

    /** Nearest user entry or holiday within [maxDays] (today included), preferring user entries. */
    fun pickNearest(
        candidates: List<UpcomingCandidate>,
        maxDays: Int = MAX_COUNTDOWN_DAYS,
    ): UpcomingCandidate? = candidates
        .filter { it.days in 0..maxDays && it.title.isNotBlank() }
        .minWithOrNull(compareBy({ it.days }, { it.priority }, { it.title }))
}
