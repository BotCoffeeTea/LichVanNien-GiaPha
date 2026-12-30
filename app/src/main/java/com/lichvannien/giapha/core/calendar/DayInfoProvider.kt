package com.lichvannien.giapha.core.calendar

import java.time.LocalDate

data class DayInfo(
    val date: LocalDate,
    val lunar: LunarDate,
    val weekday: String,
    val dayCanChi: String,
    val monthCanChi: String,
    val yearCanChi: String,
    val solarTerm: String,
    val holidays: List<Holiday>,
    val auspiciousHours: List<AuspiciousHour>,
) {
    val lunarLabel: String
        get() = lunar.label()

    val hasMajorHoliday: Boolean
        get() = holidays.any { it.isMajor }
}

class DayInfoProvider(
    private val holidays: HolidayCatalog = HolidayCatalog(),
) {
    fun dayInfo(date: LocalDate): DayInfo {
        val lunar = LunarCalendar.solarToLunar(date)
        return DayInfo(
            date = date,
            lunar = lunar,
            weekday = CalendarFormat.weekday(date),
            dayCanChi = LunarCalendar.dayCanChi(date),
            monthCanChi = LunarCalendar.monthCanChi(lunar.month, lunar.year),
            yearCanChi = LunarCalendar.yearCanChi(lunar.year),
            solarTerm = LunarCalendar.solarTerm(date),
            holidays = holidays.holidaysOn(date),
            auspiciousHours = CalendarNames.auspiciousHours(LunarCalendar.dayBranchIndex(date)),
        )
    }

    fun holidaysInMonth(year: Int, month: Int) = holidays.holidaysInMonth(year, month)

    fun upcomingHolidays(from: LocalDate, count: Int = 6) = holidays.upcomingHolidays(from, count)
}
