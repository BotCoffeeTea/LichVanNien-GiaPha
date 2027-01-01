package com.lichvannien.giapha.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WallpaperAspectTest {
    @Test
    fun default_isTheCurrent9By20Frame() {
        assertEquals(WallpaperAspect.RATIO_9_20, WallpaperAspect.DEFAULT)
        assertEquals(1080, WallpaperAspect.DEFAULT.width)
        assertEquals(2400, WallpaperAspect.DEFAULT.height)
        assertEquals("1080 × 2400 px", WallpaperAspect.DEFAULT.sizeLabel)
    }

    @Test
    fun options_haveTheirExpectedFramesAndOrientation() {
        assertEquals(1080, WallpaperAspect.RATIO_9_16.width)
        assertEquals(1920, WallpaperAspect.RATIO_9_16.height)
        assertFalse(WallpaperAspect.RATIO_9_16.isLandscape)

        assertEquals(2340, WallpaperAspect.RATIO_19_5_9.width)
        assertEquals(1080, WallpaperAspect.RATIO_19_5_9.height)
        assertTrue(WallpaperAspect.RATIO_19_5_9.isLandscape)
        assertEquals("19.5:9", WallpaperAspect.RATIO_19_5_9.label)

        assertEquals(2400, WallpaperAspect.RATIO_20_9.width)
        assertEquals(1080, WallpaperAspect.RATIO_20_9.height)
        assertTrue(WallpaperAspect.RATIO_20_9.isLandscape)
        assertEquals("20:9", WallpaperAspect.RATIO_20_9.label)
    }

    @Test
    fun fromName_fallsBackToDefaultForMissingOrUnknownValues() {
        assertEquals(WallpaperAspect.RATIO_9_16, WallpaperAspect.fromName("RATIO_9_16"))
        assertEquals(WallpaperAspect.DEFAULT, WallpaperAspect.fromName(null))
        assertEquals(WallpaperAspect.DEFAULT, WallpaperAspect.fromName("unknown"))
    }
}
