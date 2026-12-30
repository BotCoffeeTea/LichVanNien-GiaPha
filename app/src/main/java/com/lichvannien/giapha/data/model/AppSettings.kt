package com.lichvannien.giapha.data.model

enum class ThemeMode(val label: String) {
    SYSTEM("Theo máy"),
    LIGHT("Sáng"),
    DARK("Tối"),
}

data class AppSettings(
    val autoWallpaper: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)
