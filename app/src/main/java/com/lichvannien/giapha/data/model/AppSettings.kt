package com.lichvannien.giapha.data.model

enum class ThemeMode(val label: String) {
    SYSTEM("Theo hệ thống"),
    LIGHT("Sáng"),
    DARK("Tối"),
}

enum class WallpaperTemplate(
    val label: String,
    val description: String,
) {
    GIAY_DO("Giấy dó – Sơn thủy", "Giấy dó nhàu · Mây cổ · Mai đỏ · Chùa Việt"),
    HOANG_GIA("Hoàng gia Việt", "Ấn son · Hoa mai · Viền cung đình · Sơn thủy"),
    DONG_SON("Đông Sơn", "Họa tiết trống đồng · Đỏ son · Vàng cổ"),
    TOI_GIAN("Tối giản cổ điển", "Mặt trời son · Mây cổ · Sen và cổng làng"),
    CUSTOM("Ảnh của tôi", "Ảnh riêng và bố cục đã lưu"),
}

data class AppSettings(
    val autoWallpaper: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val wallpaperTemplate: WallpaperTemplate = WallpaperTemplate.GIAY_DO,
    val wallpaperAspect: WallpaperAspect = WallpaperAspect.RATIO_9_20,
    val lockscreenCalendar: Boolean = false,
    val lockscreenShowLunar: Boolean = true,
    val lockscreenShowCountdown: Boolean = true,
    val lockscreenShowLeap: Boolean = true,
)

data class WallpaperStatus(
    val lastDate: String? = null,
    val lastResult: String? = null,
)
