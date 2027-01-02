package com.lichvannien.giapha.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModernPrayerRendererTest {
    private fun prayer(id: String, subtitle: String = "Phụ đề") = ModernPrayer(
        id = id,
        daiSuMatch = "",
        title = "Bài khấn thử",
        subtitle = subtitle,
        categoryBadge = "Thử",
        bowRule = "3 lạy",
        incenseCount = "3 nén",
        offeringsBac = emptyList(),
        offeringsTrung = emptyList(),
        offeringsNam = emptyList(),
    )

    private fun params(
        ownerName: String = "Nguyễn Văn A",
        address: String = "Hà Nội",
        mien: String = "bac",
        role: String = "auto",
        spouseName: String = "",
        spouseYear: Int? = null,
        borrowing: Boolean = false,
        borrowedName: String = "",
        borrowedYear: Int? = null,
    ) = PrayerParams(
        ownerName = ownerName,
        ownerBirthYear = 1990,
        address = address,
        mien = mien,
        lunarDay = 15,
        lunarMonth = 8,
        lunarYear = 2026,
        solarDateStr = "20/09/2026",
        worshipperRole = role,
        spouseOrPartnerName = spouseName,
        spouseBirthYear = spouseYear,
        borrowedPersonName = borrowedName,
        borrowedPersonBirthYear = borrowedYear,
        isBorrowingAge = borrowing,
    )

    @Test
    fun render_dongTho_includesOwnerAddressAndRegionLine() {
        val bac = ModernPrayerRenderer.render(prayer("khan-dong-tho"), params(mien = "bac"))
        assertTrue(bac.contains("Tín chủ con là: Nguyễn Văn A"))
        assertTrue(bac.contains("Hiện ngụ tại địa chỉ: Hà Nội"))
        assertTrue(bac.contains("Ngài Bản cảnh Thành Hoàng Chư vị Đại Vương"))
        assertTrue(bac.contains("Bính Ngọ"))

        val trung = ModernPrayerRenderer.render(prayer("khan-dong-tho"), params(mien = "trung"))
        assertTrue(trung.contains("Ngài Bản xứ Thần linh Thổ địa"))

        val nam = ModernPrayerRenderer.render(prayer("khan-dong-tho"), params(mien = "nam"))
        assertTrue(nam.contains("Thổ Địa Phước Đức Chính Thần"))
    }

    @Test
    fun render_dongTho_borrowingAgeNamesTheBorrower() {
        val text = ModernPrayerRenderer.render(
            prayer("khan-dong-tho"),
            params(
                borrowing = true,
                borrowedName = "Trần Văn B",
                borrowedYear = 1980,
            ),
        )
        assertTrue(text.contains("Mượn tuổi"))
        assertTrue(text.contains("Trần Văn B"))
        assertTrue(text.contains("1980"))
    }

    @Test
    fun render_catNoc_usesBorrowerOrOwnerAndRegion() {
        val owner = ModernPrayerRenderer.render(prayer("khan-cat-noc"), params(mien = "trung"))
        assertTrue(owner.contains("Tín chủ con là: Nguyễn Văn A"))
        assertTrue(owner.contains("Ngài Bản xứ Thần linh Thổ địa"))

        val borrower = ModernPrayerRenderer.render(
            prayer("khan-cat-noc"),
            params(borrowing = true, borrowedName = "Trần Văn B", borrowedYear = 1980),
        )
        assertTrue(borrower.contains("Thượng lương (Mượn tuổi) là: Trần Văn B"))
        assertTrue(borrower.contains("đại diện cho gia chủ Nguyễn Văn A"))
    }

    @Test
    fun render_cuoiHoi_usesBrideAndGroomNames() {
        val text = ModernPrayerRenderer.render(
            prayer("khan-cuoi-hoi"),
            params(ownerName = "Chú Rể", spouseName = "Cô Dâu", spouseYear = 1995),
        )
        assertTrue(text.contains("Chú rể: Chú Rể"))
        assertTrue(text.contains("Cô dâu: Cô Dâu"))
        assertTrue(text.contains("1995"))
    }

    @Test
    fun render_cungGio_usesRoleAndHonorificForTheAncestor() {
        val text = ModernPrayerRenderer.render(
            prayer("khan-cung-gio"),
            params(role = "con-trai-gai", spouseName = "Ông Nguyễn Văn Tổ"),
        )
        assertTrue(text.contains("Hiếu tử (con) đứng lễ là: Nguyễn Văn A"))
        assertTrue(text.contains("Hương linh: Hiển Khảo Ông Nguyễn Văn Tổ"))
    }

    @Test
    fun render_blankOwnerAndAddressUseFillDots() {
        val text = ModernPrayerRenderer.render(
            prayer("khan-nhap-trach"),
            params(ownerName = " ", address = ""),
        )
        assertTrue(text.contains("................................"))
        assertFalse(text.contains("Nguyễn Văn A"))
    }

    @Test
    fun render_unknownPrayerFallsBackToSubtitle() {
        assertEquals("Phụ đề dự phòng", ModernPrayerRenderer.render(prayer("khong-co", "Phụ đề dự phòng"), params()))
    }

    @Test
    fun render_everyKnownPrayerProducesAFullTextWithoutRawPlaceholders() {
        val ids = listOf(
            "khan-dong-tho", "khan-cat-noc", "khan-nhap-trach", "khan-cuoi-hoi",
            "khan-khai-truong", "khan-ram-mung-1", "khan-giao-thua-tet", "khan-cung-gio",
            "khan-tien-thuong", "khan-mua-xe", "khan-ta-dat-mua-nha", "khan-xuat-hanh-nham-chuc",
            "khan-tao-mo-ta-mo", "khan-gio-dau-dai-tuong", "khan-than-tai-tho-dia",
            "khan-boc-bat-huong-bao-sai", "khan-cung-mu-day-thang", "khan-tat-nien-hoa-vang",
            "khan-le-tiet-trong-nam",
        )
        ids.forEach { id ->
            val text = ModernPrayerRenderer.render(prayer(id), params())
            assertTrue("$id produced a short text", text.length > 40)
            assertFalse("$id left a raw placeholder", text.contains("\${"))
        }
    }

    @Test
    fun honorificName_rewritesByRoleGenderAndAuto() {
        assertEquals("Nguyễn Văn A", ModernPrayerRenderer.honorificName("Nguyễn Văn A", "auto"))
        assertTrue(
            ModernPrayerRenderer.honorificName("Bà Trần Thị B", "con-trai-gai").startsWith("Hiển Tỷ"),
        )
        assertEquals(
            "Hiển Khảo (Hiển Tỷ) Nguyễn Văn A",
            ModernPrayerRenderer.honorificName("Nguyễn Văn A", "con-trai-gai"),
        )
        assertTrue(
            ModernPrayerRenderer.honorificName("Nguyễn Văn A", "chau-noi").startsWith("Hiển Tổ Khảo"),
        )
    }
}
