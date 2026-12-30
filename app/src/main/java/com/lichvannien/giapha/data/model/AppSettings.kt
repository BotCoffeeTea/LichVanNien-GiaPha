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
    GIAY_DO("Giấy dó cổ điển", "Vàng sáng · Navy · Dấu son"),
    HOANG_GIA("Hoàng gia Việt", "Vàng đậm · Viền cổ · Trang trọng"),
    DONG_SON("Đông Sơn", "Trống đồng · Đỏ son · Vàng giấy"),
    TOI_GIAN("Tối giản cổ điển", "Giấy nhàu · Ngày lớn · Ít họa tiết"),
}

data class AppSettings(
    val autoWallpaper: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val wallpaperTemplate: WallpaperTemplate = WallpaperTemplate.GIAY_DO,
)

data class WallpaperStatus(
    val lastDate: String? = null,
    val lastResult: String? = null,
)
