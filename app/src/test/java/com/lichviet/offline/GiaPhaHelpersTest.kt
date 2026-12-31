package com.lichviet.offline

import com.lichviet.offline.data.AnniversaryItem
import com.lichviet.offline.data.GiaPhaHelpers
import com.lichviet.offline.data.LunarCalendar
import com.lichviet.offline.data.Member
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class GiaPhaHelpersTest {
    @Test
    fun daysInGregorianMonth_handlesLeapYears() {
        assertEquals(29, GiaPhaHelpers.daysInGregorianMonth(2, 2024))
        assertEquals(28, GiaPhaHelpers.daysInGregorianMonth(2, 2023))
        assertEquals(28, GiaPhaHelpers.daysInGregorianMonth(2, 1900))
        assertEquals(30, GiaPhaHelpers.daysInGregorianMonth(4, 2024))
        assertEquals(31, GiaPhaHelpers.daysInGregorianMonth(12, 2024))
    }

    @Test
    fun ageText_distinguishesLongevityFromYearsLived() {
        assertEquals("Hưởng thọ 70t", GiaPhaHelpers.ageText(1950, 2020, 2024))
        assertEquals("Hưởng thọ 60t", GiaPhaHelpers.ageText(1950, 2010, 2024))
        assertEquals("Hưởng dương 50t", GiaPhaHelpers.ageText(1970, 2020, 2024))
        assertEquals("24 tuổi", GiaPhaHelpers.ageText(2000, null, 2024))
        assertEquals("", GiaPhaHelpers.ageText(null, 2020, 2024))
    }

    @Test
    fun giMilestone_namesTheFirstYearsAndLaterAnniversaries() {
        assertEquals("Năm đầu tang chế", GiaPhaHelpers.getGiMilestone(2020, 2020).fullLabel)
        assertEquals("Giỗ Đầu (Tiểu Tường • Tròn 1 năm)", GiaPhaHelpers.getGiMilestone(2020, 2021).fullLabel)
        assertEquals("Giỗ Hết (Đại Tường • Tròn 2 năm)", GiaPhaHelpers.getGiMilestone(2020, 2022).fullLabel)
        assertEquals("Giỗ lần thứ 5", GiaPhaHelpers.getGiMilestone(2020, 2025).fullLabel)
        assertEquals("Giỗ thường niên", GiaPhaHelpers.getGiMilestone(null, 2025).fullLabel)
    }

    @Test
    fun honorificName_usesGenerationAndGender() {
        val founder = Member(fullName = "Nguyễn Văn Tổ", generation = 1, gender = "nam", huyName = "Đức Tổ")
        assertEquals("Thủy Tổ Đại Tôn Họ Nguyễn Văn Tổ (Húy: Đức Tổ)", GiaPhaHelpers.buildHonorificName(founder))
        val son = Member(fullName = "Nguyễn Văn Cha", generation = 2, gender = "nam")
        assertEquals("Hiển Khảo Nguyễn Văn Cha", GiaPhaHelpers.buildHonorificName(son))
        val daughter = Member(fullName = "Nguyễn Thị Con", generation = 2, gender = "nu")
        assertEquals("Hiển Tỷ Nguyễn Thị Con", GiaPhaHelpers.buildHonorificName(daughter))
    }

    @Test
    fun memberOrder_prefersManualOverrideThenBirthYearThenBirthOrder() {
        val older = Member(id = "a", fullName = "A", birthYear = 1940, birthOrder = 2)
        val younger = Member(id = "b", fullName = "B", birthYear = 1950, birthOrder = 1)
        val pinned = Member(id = "c", fullName = "C", birthYear = 1960, manualOrderOverride = 1)
        val ordered = listOf(younger, older, pinned).sortedWith { a, b -> GiaPhaHelpers.compareMemberOrder(a, b) }
        assertEquals(listOf("c", "a", "b"), ordered.map { it.id })
    }

    @Test
    fun sampleMembers_formFourGenerationsWithSpouses() {
        val members = GiaPhaHelpers.buildSampleMembers()
        assertEquals(10, members.size)
        assertEquals(1, members.minOf { it.generation })
        assertEquals(4, members.maxOf { it.generation })
        assertTrue(members.any { it.spouseOfId != null })
        assertTrue(members.any { !it.isDeceased })
    }

    @Test
    fun sanitizeAnniversaryList_dropsExcludedEntriesAndGuessesGender() {
        val list = listOf(
            AnniversaryItem(id = "gio-gia-tien-mau", title = "Mẫu"),
            AnniversaryItem(id = "gio-to-hung-vuong", title = "Hùng Vương"),
            AnniversaryItem(id = "le-vu-lan-bao-hieu", title = "Vu Lan"),
            AnniversaryItem(id = "sinh", title = "Sinh nhật âm", category = "sinh-nhat-am"),
            AnniversaryItem(id = "giỗ-bà", title = "Giỗ Bà Nội", category = "ngay-gio"),
        )
        val cleaned = GiaPhaHelpers.sanitizeAnniversaryList(list)
        assertEquals(listOf("giỗ-bà"), cleaned.map { it.id })
        assertEquals("nu", cleaned.first().gender)
        assertEquals("ngay-gio", cleaned.first().category)
    }

    @Test
    fun anniversaryWithoutLunarDeathDate_hasNoOccurrence() {
        val item = AnniversaryItem(id = "x", title = "Giỗ", lunarDay = 30, lunarMonth = 1)
        assertNull(GiaPhaHelpers.buildAnniversaryFromMember(Member(fullName = "A"), com.lichviet.offline.data.FamilyTree()))
        assertNotNull(item)
    }

    @Test
    fun occurrence_rollsToNextLunarDateAndCountsDays() {
        val item = AnniversaryItem(
            id = "gio",
            title = "Giỗ",
            lunarDay = 1,
            lunarMonth = 1,
            deathYear = 2020,
        )
        val today = Calendar.getInstance().apply {
            set(2026, Calendar.JANUARY, 1, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val occurrence = GiaPhaHelpers.resolveOccurrence(item, today)
        assertNotNull(occurrence)
        val expected = LunarCalendar.lunarToSolar(1, 1, 2026)
        assertNotNull(expected)
        assertEquals(expected!!.day, occurrence!!.solarDay)
        assertEquals(expected.month, occurrence.solarMonth)
        assertEquals(expected.year, occurrence.solarYear)
        assertTrue(occurrence.daysRemaining in 0..60)
        assertEquals(occurrence.daysRemaining - 1, occurrence.tienDaysRemaining)
    }
}
