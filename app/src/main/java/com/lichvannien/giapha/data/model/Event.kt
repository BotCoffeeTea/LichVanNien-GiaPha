package com.lichvannien.giapha.data.model

import com.lichvannien.giapha.core.calendar.LunarDate
import java.time.LocalDate

enum class CalendarType(val label: String) {
    SOLAR("Dương lịch"),
    LUNAR("Âm lịch"),
}

enum class RepeatRule(val label: String) {
    NONE("Một lần"),
    ANNUAL("Hằng năm"),
}

enum class EventKind(val label: String) {
    PERSONAL("Cá nhân"),
    MEMORIAL("Ngày giỗ"),
    OTHER("Khác"),
}

data class Event(
    val id: String,
    val title: String,
    val note: String = "",
    val kind: EventKind = EventKind.PERSONAL,
    val calendarType: CalendarType = CalendarType.SOLAR,
    val solarDate: LocalDate? = null,
    val lunarDate: LunarDate? = null,
    val repeatRule: RepeatRule = RepeatRule.ANNUAL,
    val leadDays: Int = 0,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val enabled: Boolean = true,
) {
    val reminderLabel: String
        get() = buildString {
            if (leadDays > 0) append("Trước $leadDays ngày")
            else append("Đúng ngày")
            append(" · ")
            append("%02d:%02d".format(reminderHour, reminderMinute))
        }
}
