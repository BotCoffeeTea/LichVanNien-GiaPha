package com.lichvannien.giapha.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Normalizer

class VietnameseSearchTest {
    @Test
    fun normalize_removesVietnameseDiacriticsAndCase() {
        assertEquals("nguyen van an", VietnameseSearch.normalize("Nguyễn Văn An"))
        assertEquals("dang thi dao", VietnameseSearch.normalize("Đặng Thị Đào"))
        assertEquals("hoa binh 2026", VietnameseSearch.normalize("  Hoà Bình 2026  "))
        assertEquals("o o o u u", VietnameseSearch.normalize("Ồ Ở Ọ Ự Ừ"))
        assertEquals(
            "nguyen",
            VietnameseSearch.normalize(Normalizer.normalize("Nguyễn", Normalizer.Form.NFD)),
        )
    }

    @Test
    fun matches_ignoresCaseAndDiacriticsButKeepsRealMismatches() {
        assertTrue(VietnameseSearch.matches("nguyen van an", "Nguyễn Văn An"))
        assertTrue(VietnameseSearch.matches("NGUYEN", "Nguyễn Văn An"))
        assertTrue(VietnameseSearch.matches("dang thi dao", "Đặng Thị Đào"))
        assertTrue(VietnameseSearch.matches("van khan", "Văn Khấn Tại Chùa"))
        assertTrue(VietnameseSearch.matches("   ", "Bất kỳ"))
        assertTrue(VietnameseSearch.matches("", "Bất kỳ"))
        assertFalse(VietnameseSearch.matches("nguyen van binh", "Nguyễn Văn An"))
        assertFalse(VietnameseSearch.matches("le thi", "Nguyễn Văn An"))
    }

    @Test
    fun matchesAny_searchesTitleAndNoteWithoutDiacritics() {
        assertTrue(VietnameseSearch.matchesAny("gio ong", "Giỗ Ông", "Ghi chú"))
        assertTrue(VietnameseSearch.matchesAny("ghi chu gia dinh", "Giỗ Ông", "Ghi chú gia đình"))
        assertFalse(VietnameseSearch.matchesAny("sinh nhat", "Giỗ Ông", "Ghi chú"))
        assertTrue(VietnameseSearch.matchesAny("   ", "Giỗ Ông", "Ghi chú"))
    }
}
