package com.lichvannien.giapha.core.events

import java.time.LocalDate
import java.time.YearMonth

/** Month filter used by the events list: an occurrence must fall in the chosen month. */
object EventMonthFilter {
    fun matches(occurrence: LocalDate?, month: YearMonth?): Boolean =
        month == null || (occurrence != null && YearMonth.from(occurrence) == month)

    fun label(month: YearMonth): String = "Tháng ${month.monthValue} · ${month.year}"
}
