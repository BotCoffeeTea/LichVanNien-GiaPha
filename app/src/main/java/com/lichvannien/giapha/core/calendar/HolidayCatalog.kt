package com.lichvannien.giapha.core.calendar

import java.time.LocalDate
import java.time.MonthDay

data class Holiday(
    val name: String,
    val note: String = "",
    val isMajor: Boolean = false,
)

data class HolidayOccurrence(
    val date: LocalDate,
    val holiday: Holiday,
)

class HolidayCatalog {
    private data class LunarHoliday(val day: Int, val month: Int, val holiday: Holiday)

    private val solarHolidays: Map<MonthDay, Holiday> = mapOf(
        MonthDay.of(1, 1) to Holiday("Tết Dương lịch", "Khởi đầu năm mới", true),
        MonthDay.of(2, 3) to Holiday("Ngày thành lập Đảng"),
        MonthDay.of(3, 8) to Holiday("Quốc tế Phụ nữ"),
        MonthDay.of(4, 30) to Holiday("Ngày Giải phóng miền Nam", "Kỷ niệm 30/4", true),
        MonthDay.of(5, 1) to Holiday("Quốc tế Lao động", "", true),
        MonthDay.of(5, 19) to Holiday("Sinh nhật Chủ tịch Hồ Chí Minh"),
        MonthDay.of(6, 1) to Holiday("Quốc tế Thiếu nhi"),
        MonthDay.of(7, 27) to Holiday("Ngày Thương binh – Liệt sĩ"),
        MonthDay.of(9, 2) to Holiday("Quốc khánh Việt Nam", "Kỷ niệm 2/9", true),
        MonthDay.of(10, 20) to Holiday("Ngày Phụ nữ Việt Nam"),
        MonthDay.of(11, 20) to Holiday("Ngày Nhà giáo Việt Nam"),
        MonthDay.of(12, 22) to Holiday("Ngày thành lập Quân đội nhân dân"),
        MonthDay.of(12, 24) to Holiday("Giáng sinh"),
    )

    private val lunarHolidays = listOf(
        LunarHoliday(1, 1, Holiday("Tết Nguyên Đán", "Mùng 1 Tết", true)),
        LunarHoliday(15, 1, Holiday("Rằm tháng Giêng", "Tết Nguyên tiêu", true)),
        LunarHoliday(3, 3, Holiday("Tết Hàn Thực", "Bánh trôi, bánh chay")),
        LunarHoliday(10, 3, Holiday("Giỗ Tổ Hùng Vương", "Mùng 10 tháng 3 âm lịch", true)),
        LunarHoliday(5, 5, Holiday("Tết Đoan Ngọ", "Diệt sâu bọ")),
        LunarHoliday(15, 7, Holiday("Lễ Vu Lan", "Báo hiếu cha mẹ", true)),
        LunarHoliday(15, 8, Holiday("Tết Trung Thu", "Tết đoàn viên")),
        LunarHoliday(9, 9, Holiday("Tết Trùng Cửu")),
        LunarHoliday(23, 12, Holiday("Ông Công – Ông Táo", "Tiễn Táo quân về trời", true)),
    )

    fun holidaysOn(date: LocalDate): List<Holiday> {
        val result = mutableListOf<Holiday>()
        solarHolidays[MonthDay.from(date)]?.let(result::add)
        val lunar = LunarCalendar.solarToLunar(date)
        if (!lunar.isLeapMonth) {
            lunarHolidays.firstOrNull { it.day == lunar.day && it.month == lunar.month }
                ?.let { result.add(it.holiday) }
        }
        return result
    }

    fun holidaysInMonth(year: Int, month: Int): Map<LocalDate, List<Holiday>> {
        val first = LocalDate.of(year, month, 1)
        val days = first.lengthOfMonth()
        return (1..days).map { day ->
            LocalDate.of(year, month, day)
        }.mapNotNull { date ->
            holidaysOn(date).takeIf { it.isNotEmpty() }?.let { date to it }
        }.toMap()
    }

    fun upcomingHolidays(from: LocalDate, count: Int = 6): List<HolidayOccurrence> {
        val result = mutableListOf<HolidayOccurrence>()
        var date = from
        while (result.size < count && date <= from.plusYears(2)) {
            holidaysOn(date).forEach { result.add(HolidayOccurrence(date, it)) }
            date = date.plusDays(1)
        }
        return result.take(count)
    }
}
