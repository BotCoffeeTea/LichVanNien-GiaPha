package com.lichvannien.giapha.wallpaper

import com.lichvannien.giapha.data.model.WallpaperAspect
import com.lichvannien.giapha.data.model.WallpaperTemplate
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class WallpaperShareTest {
    @Test
    fun fileName_includesDateTemplateAndAspectSize() {
        assertEquals(
            "lich_van_nien_2026-02-17_giay_do_1080x2400.png",
            WallpaperShare.fileName(
                LocalDate.of(2026, 2, 17),
                WallpaperTemplate.GIAY_DO,
                WallpaperAspect.RATIO_9_20,
            ),
        )
        assertEquals(
            "lich_van_nien_2026-02-17_hoang_gia_2340x1080.png",
            WallpaperShare.fileName(
                LocalDate.of(2026, 2, 17),
                WallpaperTemplate.HOANG_GIA,
                WallpaperAspect.RATIO_19_5_9,
            ),
        )
    }

    @Test
    fun chooserTitle_namesCurrentTemplateAndAspect() {
        assertEquals(
            "Chia sẻ ảnh lịch Giấy dó – Sơn thủy (9:20)",
            WallpaperShare.chooserTitle(WallpaperTemplate.GIAY_DO, WallpaperAspect.RATIO_9_20),
        )
        assertEquals(
            "Chia sẻ ảnh lịch Tối giản cổ điển (20:9)",
            WallpaperShare.chooserTitle(WallpaperTemplate.TOI_GIAN, WallpaperAspect.RATIO_20_9),
        )
    }
}
