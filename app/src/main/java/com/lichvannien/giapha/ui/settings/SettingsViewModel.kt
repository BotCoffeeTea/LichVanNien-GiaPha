package com.lichvannien.giapha.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import com.lichvannien.giapha.data.SettingsRepository
import com.lichvannien.giapha.data.model.AppSettings
import com.lichvannien.giapha.data.model.ThemeMode
import com.lichvannien.giapha.wallpaper.WallpaperWorkScheduler
import kotlinx.coroutines.flow.StateFlow

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val context: Context,
) : ViewModel() {
    val settings: StateFlow<AppSettings> = repository.settings

    fun setTheme(mode: ThemeMode) {
        repository.setThemeMode(mode)
    }

    fun setAutoWallpaper(enabled: Boolean, onResult: (String) -> Unit) {
        repository.setAutoWallpaper(enabled)
        WallpaperWorkScheduler.sync(context, enabled)
        if (enabled) {
            WallpaperWorkScheduler.enqueueNow(context)
            onResult("Đã bật tự đổi ảnh lịch mỗi ngày.")
        } else {
            WallpaperWorkScheduler.enqueueNow(context)
            onResult("Đã tắt tự đổi ảnh lịch.")
        }
    }
}
