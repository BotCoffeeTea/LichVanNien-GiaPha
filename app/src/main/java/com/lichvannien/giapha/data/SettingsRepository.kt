package com.lichvannien.giapha.data

import android.content.Context
import com.lichvannien.giapha.data.model.AppSettings
import com.lichvannien.giapha.data.model.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences("lich_gia_settings", Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(read())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setAutoWallpaper(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_WALLPAPER, enabled).apply()
        _settings.value = _settings.value.copy(autoWallpaper = enabled)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    private fun read(): AppSettings = AppSettings(
        autoWallpaper = prefs.getBoolean(KEY_AUTO_WALLPAPER, false),
        themeMode = runCatching { ThemeMode.valueOf(prefs.getString(KEY_THEME, null).orEmpty()) }
            .getOrDefault(ThemeMode.SYSTEM),
    )

    private companion object {
        const val KEY_AUTO_WALLPAPER = "auto_wallpaper"
        const val KEY_THEME = "theme_mode"
    }
}
