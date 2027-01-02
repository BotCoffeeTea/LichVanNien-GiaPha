package com.lichvannien.giapha.data

/**
 * Âm lịch Việt Nam (múi giờ +7) theo thuật toán Hoàng Ngọc Đức.
 * Thuần Kotlin, không phụ thuộc mạng hay JavaScript.
 */
object LunarCalendar {
    private const val TZ = 7.0
    private const val PI = Math.PI

    val CAN = arrayOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    val CHI = arrayOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    private val NAP_AM = arrayOf(
        "Hải Trung Kim", "Lư Trung Hỏa", "Đại Lâm Mộc", "Lộ Bàng Thổ", "Kiếm Phong Kim",
        "Sơn Đầu Hỏa", "Giản Hạ Thủy", "Thành Đầu Thổ", "Bạch Lạp Kim", "Dương Liễu Mộc",
        "Tuyền Trung Thủy", "Ốc Thượng Thổ", "Tích Lịch Hỏa", "Tùng Bách Mộc", "Trường Lưu Thủy",
        "Sa Trung Kim", "Sơn Hạ Hỏa", "Bình Địa Mộc", "Bích Thượng Thổ", "Kim Bạch Kim",
        "Phú Đăng Hỏa", "Thiên Hà Thủy", "Đại Dịch Thổ", "Thoa Xuyến Kim", "Tang Đố Mộc",
        "Đại Khê Thủy", "Sa Trung Thổ", "Thiên Thượng Hỏa", "Thạch Lựu Mộc", "Đại Hải Thủy"
    )
    val TIET_KHI = arrayOf(
        "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
        "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
        "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
        "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập"
    )

    data class LunarDate(val day: Int, val month: Int, val year: Int, val leap: Boolean = false)
    data class SolarDate(val day: Int, val month: Int, val year: Int)

    fun jdFromDate(dd: Int, mm: Int, yy: Int): Int {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        return dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
    }

    fun jdToDate(jdn: Int): SolarDate {
        val a = jdn + 32044
        val b = (4 * a + 3) / 146097
        val c = a - 146097 * b / 4
        val d = (4 * c + 3) / 1461
        val e = c - 1461 * d / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + m / 10
        return SolarDate(day, month, year)
    }

    private fun newMoon(k: Int): Double {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * Math.sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * Math.sin(m * dr) + 0.0021 * Math.sin(2 * dr * m)
        c1 -= 0.4068 * Math.sin(mpr * dr) + 0.0161 * Math.sin(dr * 2 * mpr)
        c1 -= 0.0004 * Math.sin(dr * 3 * mpr)
        c1 += 0.0104 * Math.sin(dr * 2 * f) - 0.0051 * Math.sin(dr * (m + mpr))
        c1 -= 0.0074 * Math.sin(dr * (m - mpr)) + 0.0004 * Math.sin(dr * (2 * f + m))
        c1 -= 0.0004 * Math.sin(dr * (2 * f - m)) - 0.0006 * Math.sin(dr * (2 * f + mpr))
        c1 += 0.0010 * Math.sin(dr * (2 * f - mpr)) + 0.0005 * Math.sin(dr * (2 * mpr + m))
        val deltat = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return jd1 + c1 - deltat
    }

    private fun sunLongitude(jdn: Double): Double {
        val t = (jdn - 2451545.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * Math.sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * Math.sin(dr * 2 * m) + 0.000290 * Math.sin(dr * 3 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2 * Math.floor(l / (PI * 2))
        return l
    }

    private fun getNewMoonDay(k: Int): Int {
        return Math.floor(newMoon(k) + 0.5 + TZ / 24.0).toInt()
    }

    private fun getSunLongitude(dayNumber: Int): Int {
        return Math.floor(sunLongitude(dayNumber - 0.5 - TZ / 24) / PI * 6).toInt()
    }

    private fun getLunarMonth11(yy: Int): Int {
        val off = jdFromDate(31, 12, yy) - 2415021
        val k = Math.floor(off / 29.530588853).toInt()
        var nm = getNewMoonDay(k)
        val sunLong = getSunLongitude(nm)
        if (sunLong >= 9) nm = getNewMoonDay(k - 1)
        return nm
    }

    private fun getLeapMonthOffset(a11: Int): Int {
        val k = Math.floor((a11 - 2415021.076998695) / 29.530588853 + 0.5).toInt()
        var last = 0
        var i = 1
        var arc = getSunLongitude(getNewMoonDay(k + i))
        do {
            last = arc
            i++
            arc = getSunLongitude(getNewMoonDay(k + i))
        } while (arc != last && i < 14)
        return i - 1
    }

    fun solarToLunar(dd: Int, mm: Int, yy: Int): LunarDate {
        val dayNumber = jdFromDate(dd, mm, yy)
        val k = Math.floor((dayNumber - 2415021.076998695) / 29.530588853).toInt()
        var monthStart = getNewMoonDay(k + 1)
        if (monthStart > dayNumber) monthStart = getNewMoonDay(k)
        var a11 = getLunarMonth11(yy)
        var b11 = a11
        val lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1)
        }
        val lunarDay = dayNumber - monthStart + 1
        val diff = Math.floor(((monthStart - a11) / 29.0)).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = getLeapMonthOffset(a11)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) lunarLeap = true
            }
        }
        var ly = lunarYear
        if (lunarMonth > 12) lunarMonth -= 12
        if (lunarMonth >= 11 && diff < 4) ly -= 1
        return LunarDate(lunarDay, lunarMonth, ly, lunarLeap)
    }

    fun lunarToSolar(lunarDay: Int, lunarMonth: Int, lunarYear: Int, leap: Boolean = false): SolarDate? {
        if (lunarMonth < 1 || lunarMonth > 12 || lunarDay < 1 || lunarDay > 30) return null
        val a11: Int
        val b11: Int
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1)
            b11 = getLunarMonth11(lunarYear)
        } else {
            a11 = getLunarMonth11(lunarYear)
            b11 = getLunarMonth11(lunarYear + 1)
        }
        val k = Math.floor(0.5 + (a11 - 2415021.076998695) / 29.530588853).toInt()
        var off = lunarMonth - 11
        if (off < 0) off += 12
        if (b11 - a11 > 365) {
            val leapOff = getLeapMonthOffset(a11)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) leapMonth += 12
            if (leap && lunarMonth != leapMonth) return null
            if (leap || off >= leapOff) off += 1
        }
        val monthStart = getNewMoonDay(k + off)
        val res = jdToDate(monthStart + lunarDay - 1)
        // Kiểm tra ngày có tồn tại trong tháng âm lịch không
        val check = solarToLunar(res.day, res.month, res.year)
        if (check.day != lunarDay || check.month != lunarMonth) return null
        return res
    }

    fun canChiYear(year: Int): String {
        val can = CAN[(year - 4) % 10 + if ((year - 4) % 10 < 0) 10 else 0]
        val chi = CHI[(year - 4) % 12 + if ((year - 4) % 12 < 0) 12 else 0]
        return "$can $chi"
    }

    fun napAm(year: Int): String {
        val idx = ((year - 4) % 60 + 60) % 60
        return NAP_AM[idx / 2]
    }

    fun napAmElement(year: Int): String {
        val name = napAm(year)
        return when {
            name.endsWith("Kim") -> "Kim"
            name.endsWith("Hỏa") -> "Hỏa"
            name.endsWith("Mộc") -> "Mộc"
            name.endsWith("Thổ") -> "Thổ"
            name.endsWith("Thủy") -> "Thủy"
            else -> ""
        }
    }

    fun dayCanChi(lunarDay: Int, lunarMonth: Int, lunarYear: Int, leap: Boolean = false): String {
        val solar = lunarToSolar(lunarDay, lunarMonth, lunarYear, leap) ?: return ""
        val jd = jdFromDate(solar.day, solar.month, solar.year)
        val can = CAN[(jd + 9) % 10]
        val chi = CHI[(jd + 1) % 12]
        return "$can $chi"
    }

    fun monthCanChi(lunarMonth: Int, lunarYear: Int): String {
        val can = CAN[((lunarYear * 12 + lunarMonth + 3) % 10 + 10) % 10]
        val chi = CHI[(lunarMonth + 1) % 12]
        return "$can $chi"
    }

    /** Góc mặt trời (radian) theo đúng công thức E(i, h) của core-lunar, dùng cho tiết khí. */
    private fun sunLongitudeForTietKhi(dayNumber: Int): Double {
        val t = (dayNumber + 1 - 2451545.5 - TZ / 24.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val c = 357.5291 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val e = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var o = (1.914600 - 0.004817 * t - 0.000014 * t2) * Math.sin(dr * c)
        o += (0.019993 - 0.000101 * t) * Math.sin(dr * 2 * c) + 0.000290 * Math.sin(dr * 3 * c)
        var g = e + o
        g *= dr
        g -= PI * 2 * Math.floor(g / (PI * 2))
        if (g < 0) g += PI * 2
        return g
    }

    fun tietKhiForDate(solarDay: Int, solarMonth: Int, solarYear: Int): String {
        val jdn = jdFromDate(solarDay, solarMonth, solarYear)
        val sunLong = sunLongitudeForTietKhi(jdn)
        val idx = (Math.floor(sunLong / (PI * 2) * 24).toInt() % 24 + 24) % 24
        return TIET_KHI[idx]
    }

    fun ageCanChi(birthYear: Int): String {
        val can = CAN[((birthYear - 4) % 10 + 10) % 10]
        val chi = CHI[((birthYear - 4) % 12 + 12) % 12]
        return "$can $chi"
    }

    fun formatSolar(d: SolarDate): String {
        return "%02d/%02d/%d".format(d.day, d.month, d.year)
    }
}
