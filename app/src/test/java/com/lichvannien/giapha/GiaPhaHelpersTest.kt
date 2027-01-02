package com.lichvannien.giapha

import com.lichvannien.giapha.data.AnniversaryItem
import com.lichvannien.giapha.data.FamilyTree
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.GiaPhaStore
import com.lichvannien.giapha.data.LunarCalendar
import com.lichvannien.giapha.data.Member
import com.lichvannien.giapha.data.Profile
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
        assertNull(GiaPhaHelpers.buildAnniversaryFromMember(Member(fullName = "A"), com.lichvannien.giapha.data.FamilyTree()))
        assertNotNull(item)
    }

    @Test
    fun csvRoundTrip_preservesMemberFieldsAndQuotedText() {
        val source = listOf(
            Member(
                id = "m-1",
                fullName = "Nguyễn Văn \"Tổ\", Con",
                gender = "nam",
                generation = 2,
                branchName = "Chi Nhất",
                birthOrder = 3,
                parentId = "m-0",
                motherId = "m-0w",
                spouseOfId = null,
                spouseOrder = 1,
                isDeceased = true,
                birthDay = 12,
                birthMonth = 4,
                birthYear = 1938,
                deathYear = 2010,
                huyName = "Đức Tổ",
                thuyName = "Thụy Hiệu",
                lunarDeathDay = 20,
                lunarDeathMonth = 10,
                graveLocation = "Nghĩa trang quê; lô 2",
                phone = "0900000000",
                zaloPhone = "0900000001",
                residence = "Hà Nội",
                socialUrl = "https://example.com/a?x=1&y=2",
                roleBadge = "Trưởng Chi",
                note = "Dòng 1\nDòng 2"
            ),
            Member(id = "m-2", fullName = "Nguyễn Thị B", gender = "nu", generation = 3, branchName = "Chi Nhì")
        )

        val csv = GiaPhaHelpers.buildCsv(source)
        assertTrue(csv.startsWith(GiaPhaHelpers.csvColumns.joinToString(",")))
        val parsed = GiaPhaHelpers.parseCsv(csv)

        assertEquals(2, parsed.size)
        val a = parsed[0]
        assertEquals("m-1", a.id)
        assertEquals("Nguyễn Văn \"Tổ\", Con", a.fullName)
        assertEquals("nam", a.gender)
        assertEquals(2, a.generation)
        assertEquals("Chi Nhất", a.branchName)
        assertEquals(3, a.birthOrder)
        assertEquals("m-0", a.parentId)
        assertEquals("m-0w", a.motherId)
        assertEquals(1, a.spouseOrder)
        assertTrue(a.isDeceased)
        assertEquals(12, a.birthDay)
        assertEquals(4, a.birthMonth)
        assertEquals(1938, a.birthYear)
        assertEquals(2010, a.deathYear)
        assertEquals("Đức Tổ", a.huyName)
        assertEquals("Thụy Hiệu", a.thuyName)
        assertEquals(20, a.lunarDeathDay)
        assertEquals(10, a.lunarDeathMonth)
        assertEquals("Nghĩa trang quê; lô 2", a.graveLocation)
        assertEquals("0900000000", a.phone)
        assertEquals("0900000001", a.zaloPhone)
        assertEquals("Hà Nội", a.residence)
        assertEquals("https://example.com/a?x=1&y=2", a.socialUrl)
        assertEquals("Trưởng Chi", a.roleBadge)
        assertEquals("Dòng 1\nDòng 2", a.note)
        assertEquals("nu", parsed[1].gender)
    }

    @Test
    fun archiveJson_roundTripsFamilyTree() {
        val store = GiaPhaStore(
            region = "nam",
            noiToc = FamilyTree(
                clanSide = "noi-toc",
                clanTitle = "Họ Nguyễn",
                members = mutableListOf(
                    Member(id = "gp-1", fullName = "Nguyễn Văn A", generation = 2, lunarDeathDay = 12, lunarDeathMonth = 8),
                ),
            ),
        )
        val parsed = GiaPhaHelpers.parseArchiveJson(GiaPhaHelpers.buildArchiveJson(store))
        assertEquals("nam", parsed?.region)
        assertEquals("Họ Nguyễn", parsed?.noiToc?.clanTitle)
        assertEquals("Nguyễn Văn A", parsed?.noiToc?.members?.single()?.fullName)
        assertEquals(12, parsed?.noiToc?.members?.single()?.lunarDeathDay)
        assertEquals(null, GiaPhaHelpers.parseArchiveJson("{\"format\":\"OTHER\"}"))
    }

    @Test
    fun soGioBackupJson_roundTripsItemsAndLabels() {
        val items = listOf(
            AnniversaryItem(
                id = "gt-1",
                title = "Giỗ Ông Nội",
                bookLabel = "Bên Nội",
                lunarDay = 10,
                lunarMonth = 3,
                deathYear = 2010,
            ),
        )
        val raw = GiaPhaHelpers.buildSoGioBackupJson(items, listOf("Nhà thờ họ"), Profile(ownerName = "Nguyễn Văn A"))
        val parsed = GiaPhaHelpers.parseSoGioBackup(raw)
        assertEquals(1, parsed?.items?.size)
        assertEquals("Giỗ Ông Nội", parsed?.items?.single()?.title)
        assertEquals(10, parsed?.items?.single()?.lunarDay)
        assertEquals(3, parsed?.items?.single()?.lunarMonth)
        assertEquals(listOf("Nhà thờ họ"), parsed?.customLabels)
        assertEquals(null, GiaPhaHelpers.parseSoGioBackup("not json"))
    }

    @Test
    fun parseCsv_acceptsSemicolonSeparatorAndBom() {
        val csv = "\uFEFFid;fullName;gender;generation\nm-9;Trần Văn C;nam;1\n"
        val parsed = GiaPhaHelpers.parseCsv(csv)
        assertEquals(1, parsed.size)
        assertEquals("m-9", parsed[0].id)
        assertEquals("Trần Văn C", parsed[0].fullName)
        assertEquals("nam", parsed[0].gender)
        assertEquals(1, parsed[0].generation)
    }

    @Test
    fun filterMembers_byGenerationAndBirthYearRange() {
        val sample = GiaPhaHelpers.buildSampleMembers()

        val gen2 = GiaPhaHelpers.filterMembers(
            members = sample,
            query = "",
            kind = "all",
            branchFilter = "all",
            generations = setOf(2),
            birthYearFrom = null,
            birthYearTo = null,
        )
        assertEquals(listOf("sp-2", "sp-2-w", "sp-3", "sp-4"), gen2.map { it.id })

        val fromOnly = GiaPhaHelpers.filterMembers(
            members = sample,
            query = "",
            kind = "all",
            branchFilter = "all",
            generations = emptySet(),
            birthYearFrom = 1970,
            birthYearTo = null,
        )
        assertEquals(listOf("sp-5", "sp-6", "sp-7", "sp-8"), fromOnly.map { it.id })

        val toOnly = GiaPhaHelpers.filterMembers(
            members = sample,
            query = "",
            kind = "all",
            branchFilter = "all",
            generations = emptySet(),
            birthYearFrom = null,
            birthYearTo = 1915,
        )
        assertEquals(listOf("sp-1", "sp-1-w"), toOnly.map { it.id })

        val range = GiaPhaHelpers.filterMembers(
            members = sample,
            query = "",
            kind = "all",
            branchFilter = "all",
            generations = emptySet(),
            birthYearFrom = 1938,
            birthYearTo = 1942,
        )
        assertEquals(listOf("sp-2", "sp-2-w", "sp-3"), range.map { it.id })
    }

    @Test
    fun filterMembers_combinesQueryKindBranchGenerationAndBirthYear() {
        val sample = GiaPhaHelpers.buildSampleMembers()
        val matched = GiaPhaHelpers.filterMembers(
            members = sample,
            query = "Nguyễn",
            kind = "living",
            branchFilter = "Chi Nhất",
            generations = setOf(3),
            birthYearFrom = 1970,
            birthYearTo = 1972,
        )
        assertEquals(listOf("sp-5"), matched.map { it.id })

        val founderBranch = GiaPhaHelpers.filterMembers(
            members = sample,
            query = "",
            kind = "all",
            branchFilter = "Thủy Tổ",
            generations = emptySet(),
            birthYearFrom = null,
            birthYearTo = null,
        )
        assertEquals(listOf("sp-1", "sp-1-w"), founderBranch.map { it.id })

        val unknownYear = Member(id = "x", fullName = "Chưa rõ năm", birthYear = null)
        assertTrue(
            GiaPhaHelpers.filterMembers(
                listOf(unknownYear), "", "all", "all", emptySet(), null, null,
            ).isNotEmpty(),
        )
        assertTrue(
            GiaPhaHelpers.filterMembers(
                listOf(unknownYear), "", "all", "all", emptySet(), 1900, null,
            ).isEmpty(),
        )
    }

    @Test
    fun filterMembers_queryMatchesVietnameseWithoutDiacritics() {
        val sample = GiaPhaHelpers.buildSampleMembers()
        val matched = GiaPhaHelpers.filterMembers(
            members = sample,
            query = "nguyen van binh",
            kind = "all",
            branchFilter = "all",
            generations = emptySet(),
            birthYearFrom = null,
            birthYearTo = null,
        )
        assertEquals(listOf("sp-5"), matched.map { it.id })

        val noAccent = GiaPhaHelpers.filterMembers(
            members = sample,
            query = "nguyen thi lan",
            kind = "all",
            branchFilter = "all",
            generations = emptySet(),
            birthYearFrom = null,
            birthYearTo = null,
        )
        assertEquals(listOf("sp-8"), noAccent.map { it.id })
    }

    @Test
    fun generationRoman_coversGenerationsIThroughXII() {
        assertEquals("I", GiaPhaHelpers.generationRoman(1))
        assertEquals("XII", GiaPhaHelpers.generationRoman(12))
        assertEquals("13", GiaPhaHelpers.generationRoman(13))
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
