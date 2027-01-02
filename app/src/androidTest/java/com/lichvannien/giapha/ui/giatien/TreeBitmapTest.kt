package com.lichvannien.giapha.ui.giatien

import android.graphics.Bitmap
import com.lichvannien.giapha.data.FamilyTree
import com.lichvannien.giapha.data.GiaPhaHelpers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TreeBitmapTest {
    @Test
    fun sampleTreeRendersOpaqueBitmap() {
        val tree = FamilyTree(
            clanTitle = "Gia Phả Thử",
            members = GiaPhaHelpers.buildSampleMembers().toMutableList(),
        )
        val bitmap = buildTreeBitmap(tree)
        assertTrue(bitmap.width > 0)
        assertTrue(bitmap.height > 0)
        assertEquals(Bitmap.Config.ARGB_8888, bitmap.config)
        assertTrue(bitmap.getPixel(bitmap.width / 2, bitmap.height / 2) != 0)
        bitmap.recycle()
    }

    @Test
    fun emptyTreeStillRenders() {
        val bitmap = buildTreeBitmap(FamilyTree(clanTitle = "Gia Phả Rỗng"))
        assertTrue(bitmap.width > 0)
        assertTrue(bitmap.height > 0)
        bitmap.recycle()
    }
}
