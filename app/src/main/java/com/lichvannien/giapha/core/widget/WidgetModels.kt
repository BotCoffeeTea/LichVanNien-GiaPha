package com.lichvannien.giapha.core.widget

import java.time.LocalDate
import java.time.YearMonth

enum class WidgetCategory(val label: String) {
    VIETNAM("Việt Nam"),
    FAMILY("Gia đình"),
    PERSONAL("Cá nhân"),
}

data class WidgetEventItem(
    val title: String,
    val date: LocalDate,
    val daysRemaining: Int,
    val category: WidgetCategory,
    val eventId: String? = null,
) {
    val dateLabel: String
        get() = "%02d/%02d".format(date.dayOfMonth, date.monthValue)

    val countdownLabel: String
        get() = if (daysRemaining <= 0) "Hôm nay" else "Còn $daysRemaining ngày"
}

data class WidgetMonthCell(
    val date: LocalDate,
    val solarDay: Int,
    val lunarDay: Int,
    val inCurrentMonth: Boolean,
    val isToday: Boolean,
)

data class WidgetMonthGrid(
    val month: YearMonth,
    val title: String,
    val weekdays: List<String>,
    val weeks: List<List<WidgetMonthCell>>,
)

data class WidgetUiModel(
    val today: LocalDate,
    val clock: String,
    val weekday: String,
    val solarDay: String,
    val solarMonthLabel: String,
    val solarYearLabel: String,
    val solarFull: String,
    val lunarDay: String,
    val lunarMonthLabel: String,
    val lunarYearLabel: String,
    val lunarDateLine: String,
    val dayCanChi: String,
    val monthCanChi: String,
    val yearCanChi: String,
    val canChiLine: String,
    val solarTerm: String,
    val solarTermLine: String,
    val monthGrid: WidgetMonthGrid,
    val events: List<WidgetEventItem>,
)
