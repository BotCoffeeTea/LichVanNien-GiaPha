package com.lichvannien.giapha.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.StringReader

class TextInputLimitTest {
    @Test
    fun readLimited_acceptsExactLimitAndRejectsOneCharacterMore() {
        val exact = "x".repeat(16_384)
        assertEquals(exact, TextInputLimit.readLimited(StringReader(exact), exact.length))
        assertNull(TextInputLimit.readLimited(StringReader(exact + "y"), exact.length))
    }

    @Test
    fun readLimited_handlesEmptyAndInvalidLimits() {
        assertEquals("", TextInputLimit.readLimited(StringReader(""), 1))
        assertNull(TextInputLimit.readLimited(StringReader("abc"), -1))
        assertNull(TextInputLimit.readLimited(StringReader("abc"), 2))
    }
}
