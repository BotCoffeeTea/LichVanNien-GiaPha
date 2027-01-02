package com.lichvannien.giapha.core.calendar

import java.time.DayOfWeek
import java.time.LocalDate

data class LunarDate(
    val year: Int,
    val month: Int,
    val day: Int,
    val isLeapMonth: Boolean = false,
) {
    fun label(): String = buildString {
        append(day)
        append('/')
        append(month)
        if (isLeapMonth) append(" nhuận")
        append(" âm")
    }
}

data class AuspiciousHour(
    val branch: String,
    val startHour: Int,
    val endHour: Int,
)

object CalendarNames {
    val can = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    val chi = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")

    val weekdays = mapOf(
        DayOfWeek.MONDAY to "Thứ Hai",
        DayOfWeek.TUESDAY to "Thứ Ba",
        DayOfWeek.WEDNESDAY to "Thứ Tư",
        DayOfWeek.THURSDAY to "Thứ Năm",
        DayOfWeek.FRIDAY to "Thứ Sáu",
        DayOfWeek.SATURDAY to "Thứ Bảy",
        DayOfWeek.SUNDAY to "Chủ Nhật",
    )

    val solarTerms = listOf(
        "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ",
        "Tiểu mãn", "Mang chủng", "Hạ chí", "Tiểu thử",
        "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
        "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông",
        "Tiểu tuyết", "Đại tuyết", "Đông chí", "Tiểu hàn",
        "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập",
    )

    /** Table of auspicious branches, indexed by the day branch (0 = Tý). */
    private val auspiciousByDayBranch = listOf(
        listOf(0, 1, 3, 6, 8, 9),
        listOf(2, 3, 5, 8, 10, 11),
        listOf(0, 1, 4, 5, 7, 10),
        listOf(0, 2, 3, 6, 7, 9),
        listOf(2, 4, 5, 8, 9, 11),
        listOf(1, 4, 6, 7, 10, 11),
        listOf(0, 1, 3, 6, 8, 9),
        listOf(2, 3, 5, 8, 10, 11),
        listOf(0, 1, 4, 5, 7, 10),
        listOf(0, 2, 3, 6, 7, 9),
        listOf(2, 4, 5, 8, 9, 11),
        listOf(1, 4, 6, 7, 10, 11),
    )

    fun auspiciousHours(dayBranchIndex: Int): List<AuspiciousHour> =
        auspiciousByDayBranch[dayBranchIndex].map { index ->
            val start = if (index == 0) 23 else index * 2 - 1
            AuspiciousHour(chi[index], start, (start + 2) % 24)
        }

    private val lunarMonthNames = listOf(
        "Giêng", "Hai", "Ba", "Tư", "Năm", "Sáu",
        "Bảy", "Tám", "Chín", "Mười", "Mười một", "Mười hai",
    )

    /** Vietnamese lunar month name, e.g. 1 -> "Giêng", 2 -> "Hai". */
    fun lunarMonthName(month: Int, isLeap: Boolean = false): String {
        val name = lunarMonthNames.getOrNull(month - 1) ?: "tháng $month"
        return if (isLeap) "$name nhuận" else name
    }
}

object CalendarFormat {
    fun solar(date: LocalDate): String =
        "${date.dayOfMonth}/${date.monthValue}/${date.year}"

    fun solarLong(date: LocalDate): String =
        "${CalendarNames.weekdays[date.dayOfWeek]}, ${date.dayOfMonth} tháng ${date.monthValue}, ${date.year}"

    fun weekday(date: LocalDate): String = CalendarNames.weekdays.getValue(date.dayOfWeek)

    fun dayLabel(lunar: LunarDate): String = when {
        lunar.day == 1 -> "Mùng 1"
        lunar.day == 15 -> "Rằm"
        else -> "Ngày ${lunar.day}"
    }

    fun hour(hour: Int, minute: Int): String =
        "%02d:%02d".format(hour, minute)

    /** Long lunar date, e.g. "Mùng 1 tháng Giêng, năm Giáp Thìn". */
    fun lunarLong(lunar: LunarDate, yearCanChi: String): String =
        "${dayLabel(lunar)} tháng ${CalendarNames.lunarMonthName(lunar.month, lunar.isLeapMonth)}, năm $yearCanChi"

    fun hourRange(start: Int, end: Int): String {
        val from = "%02d:00".format(start)
        val to = if (end == 0) "00:00" else "%02d:00".format(end)
        return "$from – $to"
    }
}
