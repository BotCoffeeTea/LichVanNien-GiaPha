package com.lichvannien.giapha.core.calendar

import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Vietnamese lunar calendar conversion, timezone Asia/Ho_Chi_Minh (UTC+7).
 * The astronomical routines follow the public-domain algorithm by Ho Ngoc Duc,
 * based on Jean Meeus, "Astronomical Algorithms", 1998.
 */
object LunarCalendar {
    private const val TIME_ZONE = 7.0
    private const val SYNODIC_MONTH = 29.530588853

    fun solarToLunar(date: LocalDate): LunarDate =
        solarToLunar(date.dayOfMonth, date.monthValue, date.year)

    fun solarToLunar(day: Int, month: Int, year: Int): LunarDate {
        val dayNumber = jdFromDate(day, month, year)
        val k = floor((dayNumber - 2415021.076998695) / SYNODIC_MONTH).toInt()
        var monthStart = newMoonDay(k + 1)
        if (monthStart > dayNumber) monthStart = newMoonDay(k)

        var a11 = lunarMonth11(year)
        var b11 = a11
        val lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = year
            a11 = lunarMonth11(year - 1)
        } else {
            lunarYear = year + 1
            b11 = lunarMonth11(year + 1)
        }

        val lunarDay = (dayNumber - monthStart + 1).toInt()
        val diff = ((monthStart - a11) / 29).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365) {
            val leapMonthDiff = leapMonthOffset(a11)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) lunarLeap = true
            }
        }
        if (lunarMonth > 12) lunarMonth -= 12
        return LunarDate(
            year = if (lunarMonth >= 11 && diff < 4) lunarYear - 1 else lunarYear,
            month = lunarMonth,
            day = lunarDay,
            isLeapMonth = lunarLeap,
        )
    }

    fun lunarToSolar(lunar: LunarDate): LocalDate {
        val lunarYear = lunar.year
        val a11 = if (lunar.month < 11) lunarMonth11(lunarYear - 1) else lunarMonth11(lunarYear)
        val b11 = if (lunar.month < 11) lunarMonth11(lunarYear) else lunarMonth11(lunarYear + 1)
        val k = floor(0.5 + (a11 - 2415021.076998695) / SYNODIC_MONTH).toInt()
        var off = lunar.month - 11
        if (off < 0) off += 12
        if (b11 - a11 > 365) {
            val leapOff = leapMonthOffset(a11)
            var leapMonth = leapOff - 2
            if (leapMonth < 0) leapMonth += 12
            require(!(lunar.isLeapMonth && lunar.month != leapMonth)) {
                "Tháng ${lunar.month} năm ${lunar.year} không nhuận"
            }
            if (lunar.isLeapMonth || off >= leapOff) off += 1
        }
        val monthStart = newMoonDay(k + off)
        val dayNumber = monthStart + lunar.day - 1
        val (dd, mm, yy) = jdToDate(dayNumber)
        val solar = LocalDate.of(yy, mm, dd)
        val check = solarToLunar(solar)
        require(check == lunar) {
            "Ngày ${lunar.day}/${lunar.month}/${lunar.year} không hợp lệ"
        }
        return solar
    }

    fun dayCanChi(date: LocalDate): String {
        val jd = jdFromDate(date.dayOfMonth, date.monthValue, date.year)
        val canIndex = positiveMod(jd + 9, 10)
        val chiIndex = positiveMod(jd + 1, 12)
        return "${CalendarNames.can[canIndex]} ${CalendarNames.chi[chiIndex]}"
    }

    fun yearCanChi(lunarYear: Int): String {
        val canIndex = positiveMod(lunarYear + 6, 10)
        val chiIndex = positiveMod(lunarYear + 8, 12)
        return "${CalendarNames.can[canIndex]} ${CalendarNames.chi[chiIndex]}"
    }

    fun monthCanChi(lunarMonth: Int, lunarYear: Int): String {
        val yearCanIndex = positiveMod(lunarYear + 6, 10)
        val canIndex = positiveMod(yearCanIndex * 2 + lunarMonth + 1, 10)
        val chiIndex = positiveMod(lunarMonth + 1, 12)
        return "${CalendarNames.can[canIndex]} ${CalendarNames.chi[chiIndex]}"
    }

    fun dayBranchIndex(date: LocalDate): Int {
        val jd = jdFromDate(date.dayOfMonth, date.monthValue, date.year)
        return positiveMod(jd + 1, 12)
    }

    fun solarTerm(date: LocalDate): String {
        val jd = jdFromDate(date.dayOfMonth, date.monthValue, date.year)
        // Sample at the end of the local civil day so a term is shown on the date that contains
        // its exact instant, matching Vietnamese almanacs and the imported prayer renderer.
        val angle = sunLongitudeRadians(jd + 0.5 - TIME_ZONE / 24.0) * 180.0 / PI
        val index = positiveMod(floor(angle / 15.0).toInt(), 24)
        return CalendarNames.solarTerms[index]
    }

    fun isValidLunarDate(day: Int, month: Int, year: Int, isLeap: Boolean = false): Boolean {
        if (day !in 1..30 || month !in 1..12 || year !in 1800..2300) return false
        return runCatching { lunarToSolar(LunarDate(year, month, day, isLeap)) }.isSuccess
    }

    /** The leap month of [year] in 1..12, or null when that lunar year has no leap month. */
    fun leapMonthOf(year: Int): Int? {
        if (year !in 1800..2300) return null
        for (month in 1..12) {
            if (isValidLunarDate(1, month, year, isLeap = true)) return month
        }
        return null
    }

    private fun positiveMod(value: Long, modulus: Int): Int {
        val mod = value % modulus
        return (if (mod < 0) mod + modulus else mod).toInt()
    }

    private fun positiveMod(value: Int, modulus: Int): Int {
        val mod = value % modulus
        return if (mod < 0) mod + modulus else mod
    }

    private fun jdFromDate(dd: Int, mm: Int, yy: Int): Long {
        val a = (14 - mm) / 12
        val y = yy + 4800 - a
        val m = mm + 12 * a - 3
        var jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) jd = dd + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        return jd.toLong()
    }

    private fun jdToDate(jd: Long): Triple<Int, Int, Int> {
        val b: Int
        val c: Int
        if (jd > 2299160) {
            val a = (jd + 32044).toInt()
            b = (4 * a + 3) / 146097
            c = a - b * 146097 / 4
        } else {
            b = 0
            c = (jd + 32082).toInt()
        }
        val d = (4 * c + 3) / 1461
        val e = c - 1461 * d / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + m / 10
        return Triple(day, month, year)
    }

    private fun newMoonDay(k: Int): Long =
        floor(newMoon(k) + 0.5 + TIME_ZONE / 24.0).toLong()

    private fun newMoon(k: Int): Double {
        val t = k.toDouble() / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)

        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mPrime = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3

        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2 * m * dr)
        c1 = c1 - 0.4068 * sin(mPrime * dr) + 0.0161 * sin(2 * mPrime * dr)
        c1 -= 0.0004 * sin(3 * mPrime * dr)
        c1 += 0.0104 * sin(2 * f * dr) - 0.0051 * sin((m + mPrime) * dr)
        c1 = c1 - 0.0074 * sin((m - mPrime) * dr) + 0.0004 * sin((2 * f + m) * dr)
        c1 -= 0.0004 * sin((2 * f - m) * dr) + 0.0006 * sin((2 * f + mPrime) * dr)
        c1 += 0.0010 * sin((2 * f - mPrime) * dr) + 0.0005 * sin((2 * mPrime + m) * dr)

        val deltaT = if (t < -11) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return jd + c1 - deltaT
    }

    /** Sun longitude in radians, normalized to [0, 2π). */
    private fun sunLongitudeRadians(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(m * dr)
        dl += (0.019993 - 0.000101 * t) * sin(2 * m * dr) + 0.000290 * sin(3 * m * dr)
        val l = (l0 + dl) * dr
        return l - 2 * PI * floor(l / (2 * PI))
    }

    /** 12-sector solar longitude, 0 is the first major term after the March equinox. */
    private fun sunSector(jd: Double): Int =
        floor(sunLongitudeRadians(jd - 0.5 - TIME_ZONE / 24.0) / PI * 6.0).toInt()

    private fun lunarMonth11(year: Int): Long {
        val off = jdFromDate(31, 12, year) - 2415021
        val k = floor(off.toDouble() / SYNODIC_MONTH).toInt()
        var nm = newMoonDay(k)
        if (sunSector(nm.toDouble()) >= 9) nm = newMoonDay(k - 1)
        return nm
    }

    private fun leapMonthOffset(a11: Long): Int {
        val k = floor(0.5 + (a11 - 2415021.076998695) / SYNODIC_MONTH).toInt()
        var i = 1
        var arc = sunSector(newMoonDay(k + i).toDouble())
        var last = 0
        do {
            last = arc
            i += 1
            arc = sunSector(newMoonDay(k + i).toDouble())
        } while (arc != last && i < 14)
        return i - 1
    }
}
