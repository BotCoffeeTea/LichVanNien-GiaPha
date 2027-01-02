package com.lichvannien.giapha.core.calendar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class GiTitleTest {
    @Test
    fun key_treatsGiỗPrefixSpacingAndCaseAlike() {
        assertEquals("ông nội", GiTitle.key("Giỗ Ông Nội"))
        assertEquals("ông nội", GiTitle.key("  ngày   giỗ ÔNG NỘI "))
        assertEquals("họ nguyễn", GiTitle.key("Lễ giỗ họ Nguyễn"))
        assertEquals("ông nội", GiTitle.key("Giỗ Ông Nội", "Ông Nội"))
        assertEquals(
            "hiển khảo nguyễn văn an",
            GiTitle.key("Giỗ Ông Nội", "Hiển Khảo Nguyễn Văn An"),
        )
    }

    @Test
    fun key_keepsDifferentNamesApart() {
        val first = GiTitle.key("Giỗ Ông Nội")
        val second = GiTitle.key("Giỗ Bà Cụ")
        assertEquals("bà cụ", second)
        assertNotEquals(first, second)
    }
}
