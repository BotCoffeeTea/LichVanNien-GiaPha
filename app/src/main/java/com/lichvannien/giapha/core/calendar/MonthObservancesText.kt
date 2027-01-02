package com.lichvannien.giapha.core.calendar

import java.time.YearMonth

/** Plain-text renderer for sharing the "Lễ & Giỗ trong tháng" screen content. */
object MonthObservancesText {
    fun title(month: YearMonth): String = "Lễ & Giỗ tháng ${month.monthValue} · ${month.year}"

    fun build(observances: MonthObservances): String = buildString {
        appendLine("LỊCH VẠN NIÊN · LỄ & GIỖ TRONG THÁNG")
        appendLine(title(observances.month))
        appendLine(
            "Tóm tắt: ${observances.holidayCount} ngày lễ · " +
                "${observances.eventCount} sự kiện · ${observances.giCount} ngày giỗ",
        )
        if (observances.days.isEmpty()) {
            appendLine()
            appendLine("Tháng này chưa có ngày lễ hay sự kiện nào.")
            return@buildString
        }
        observances.days.forEach { day ->
            appendLine()
            val leap = if (day.lunarLeap) " nhuận" else ""
            appendLine("${CalendarFormat.solar(day.date)} · ${day.weekday}")
            appendLine("Âm lịch: ${day.lunarDay}/${day.lunarMonth}$leap · Ngày ${day.dayCanChi}")
            day.items.forEach { item ->
                val reminder = item.reminder?.trim()?.takeIf { it.isNotEmpty() }?.let { " · $it" } ?: ""
                appendLine("• ${item.title} — ${item.kind.label}$reminder")
            }
        }
    }.trimEnd()
}
