package com.lichvannien.giapha.ui.vankhan

import com.lichvannien.giapha.data.Profile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VankhanTextTest {
    @Test
    fun escapeHtml_escapesMarkupCharactersOnly() {
        assertEquals("A &amp; B &lt;c&gt; \"x\" 'y'", escapeHtml("A & B <c> \"x\" 'y'"))
    }

    @Test
    fun fillClassical_replacesOwnerAddressAndAncestorPlaceholders() {
        val profile = Profile(
            ownerName = "Nguyễn Văn A",
            address = "Hà Nội",
            ancestorName = "Cụ Tổ Nguyễn Văn Tổ"
        )
        val source = "Con tên là ……\nNgụ tại: ……\nHương linh cụ ……"
        val filled = fillClassical(source, profile)
        assertTrue(filled.contains("Con tên là Nguyễn Văn A"))
        assertTrue(filled.contains("Ngụ tại: Hà Nội"))
        assertTrue(filled.contains("Hương linh cụ Cụ Tổ Nguyễn Văn Tổ"))
        assertFalse(filled.contains("……"))
    }

    @Test
    fun fillClassical_leavesTextAloneWhenProfileIsBlank() {
        val source = "Con tên là ……\nNgụ tại: ……\nHương linh ……"
        assertEquals(source, fillClassical(source, Profile()))
    }
}
