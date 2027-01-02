package com.lichvannien.giapha

import com.lichvannien.giapha.util.BitmapBudget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BitmapBudgetTest {
    @Test
    fun smallBitmapsKeepTheirFullSize() {
        assertEquals(1f, BitmapBudget.fitScale(1080, 1920), 0.0001f)
        assertEquals(1f, BitmapBudget.fitScale(1200, 1400), 0.0001f)
    }

    @Test
    fun veryLargeBitmapsAreScaledDownToThePixelBudget() {
        val scale = BitmapBudget.fitScale(4000, 8000)
        assertTrue(scale < 1f)
        val pixels = (4000 * scale).toLong() * (8000 * scale).toLong()
        assertTrue(pixels <= BitmapBudget.MAX_PIXELS.toLong() + 1_000L)
    }

    @Test
    fun longSideNeverExceedsTheSideCap() {
        val scale = BitmapBudget.fitScale(1080, 40_000)
        val longSide = 40_000 * scale
        assertTrue(longSide <= BitmapBudget.MAX_SIDE + 1f)
        assertTrue(scale >= 0.05f)
    }

    @Test
    fun invalidDimensionsFallBackToFullSize() {
        assertEquals(1f, BitmapBudget.fitScale(0, 100), 0.0001f)
        assertEquals(1f, BitmapBudget.fitScale(100, -5), 0.0001f)
    }
}
