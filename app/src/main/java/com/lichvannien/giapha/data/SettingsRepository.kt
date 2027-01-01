package com.lichvannien.giapha.data

import android.content.Context
import com.lichvannien.giapha.data.model.AppSettings
import com.lichvannien.giapha.data.model.ThemeMode
import com.lichvannien.giapha.data.model.WallpaperAspect
import com.lichvannien.giapha.data.model.WallpaperStatus
import com.lichvannien.giapha.data.model.WallpaperTemplate
import com.lichvannien.giapha.wallpaper.DailyWallpaperWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val wallpaperPrefs = appContext.getSharedPreferences(DailyWallpaperWorker.PREFS, Context.MODE_PRIVATE)
    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()
    private val _wallpaperStatus = MutableStateFlow(readWallpaperStatus())
    val wallpaperStatus: StateFlow<WallpaperStatus> = _wallpaperStatus.asStateFlow()

    fun setAutoWallpaper(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_WALLPAPER, enabled).apply()
        _settings.value = _settings.value.copy(autoWallpaper = enabled)
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _settings.value = _settings.value.copy(themeMode = mode)
    }

    fun setWallpaperTemplate(template: WallpaperTemplate) {
        prefs.edit().putString(KEY_TEMPLATE, template.name).apply()
        _settings.value = _settings.value.copy(wallpaperTemplate = template)
    }

    fun setWallpaperAspect(aspect: WallpaperAspect) {
        prefs.edit().putString(KEY_ASPECT, aspect.name).apply()
        _settings.value = _settings.value.copy(wallpaperAspect = aspect)
    }

    fun setLockscreenCalendar(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCKSCREEN_CALENDAR, enabled).apply()
        _settings.value = _settings.value.copy(lockscreenCalendar = enabled)
    }

    fun setLockscreenOptions(showLunar: Boolean, showCountdown: Boolean, showLeap: Boolean) {
        prefs.edit()
            .putBoolean(KEY_LOCKSCREEN_SHOW_LUNAR, showLunar)
            .putBoolean(KEY_LOCKSCREEN_SHOW_COUNTDOWN, showCountdown)
            .putBoolean(KEY_LOCKSCREEN_SHOW_LEAP, showLeap)
            .apply()
        _settings.value = _settings.value.copy(
            lockscreenShowLunar = showLunar,
            lockscreenShowCountdown = showCountdown,
            lockscreenShowLeap = showLeap,
        )
    }

    /** Re-reads the daily wallpaper prefs written by DailyWallpaperWorker. */
    fun refreshWallpaperStatus() {
        _wallpaperStatus.value = readWallpaperStatus()
    }

    private fun readSettings(): AppSettings = AppSettings(
        autoWallpaper = prefs.getBoolean(KEY_AUTO_WALLPAPER, false),
        themeMode = runCatching { ThemeMode.valueOf(prefs.getString(KEY_THEME, null).orEmpty()) }
            .getOrDefault(ThemeMode.SYSTEM),
        wallpaperTemplate = runCatching {
            WallpaperTemplate.valueOf(prefs.getString(KEY_TEMPLATE, null).orEmpty())
        }.getOrDefault(WallpaperTemplate.GIAY_DO),
        wallpaperAspect = WallpaperAspect.fromName(prefs.getString(KEY_ASPECT, null)),
        lockscreenCalendar = prefs.getBoolean(KEY_LOCKSCREEN_CALENDAR, false),
        lockscreenShowLunar = prefs.getBoolean(KEY_LOCKSCREEN_SHOW_LUNAR, true),
        lockscreenShowCountdown = prefs.getBoolean(KEY_LOCKSCREEN_SHOW_COUNTDOWN, true),
        lockscreenShowLeap = prefs.getBoolean(KEY_LOCKSCREEN_SHOW_LEAP, true),
    )

    private fun readWallpaperStatus(): WallpaperStatus = WallpaperStatus(
        lastDate = wallpaperPrefs.getString(DailyWallpaperWorker.KEY_LAST_DATE, null),
        lastResult = wallpaperPrefs.getString(DailyWallpaperWorker.KEY_LAST_RESULT, null),
    )

    companion object {
        const val PREFS_NAME = "lich_gia_settings"
        const val KEY_AUTO_WALLPAPER = "auto_wallpaper"
        const val KEY_THEME = "theme_mode"
        const val KEY_TEMPLATE = "wallpaper_template"
        const val KEY_ASPECT = "wallpaper_aspect"
        const val KEY_LOCKSCREEN_CALENDAR = "lockscreen_calendar"
        const val KEY_LOCKSCREEN_SHOW_LUNAR = "lockscreen_show_lunar"
        const val KEY_LOCKSCREEN_SHOW_COUNTDOWN = "lockscreen_show_countdown"
        const val KEY_LOCKSCREEN_SHOW_LEAP = "lockscreen_show_leap"
    }
}
