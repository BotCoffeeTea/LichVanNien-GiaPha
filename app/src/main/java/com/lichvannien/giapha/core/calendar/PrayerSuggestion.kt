package com.lichvannien.giapha.core.calendar

/**
 * Picks the bundled prayer that fits a day. Every id returned here must exist in
 * app/src/main/assets/prayers.json.
 */
object PrayerSuggestion {
    fun forDay(info: DayInfo): Pair<String, String> {
        val lunar = info.lunar
        return when {
            lunar.month == 1 && lunar.day == 1 -> "tet-nguyen-dan" to "Văn khấn Tết Nguyên Đán"
            lunar.day == 1 -> "mung-mot" to "Văn khấn mùng 1 đầu tháng"
            lunar.month == 1 && lunar.day == 15 -> "ram-thang-gieng" to "Văn khấn Rằm tháng Giêng"
            lunar.month == 7 && lunar.day == 15 -> "vu-lan" to "Văn khấn Lễ Vu Lan"
            lunar.day == 15 -> "ram" to "Văn khấn ngày Rằm"
            lunar.month == 12 && lunar.day == 23 -> "ong-cong-ong-tao" to "Văn khấn Ông Công – Ông Táo"
            else -> "gia-tien-thuong-ngay" to "Văn khấn gia tiên ngày thường"
        }
    }
}
