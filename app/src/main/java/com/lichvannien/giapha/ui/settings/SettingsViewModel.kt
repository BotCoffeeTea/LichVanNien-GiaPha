package com.lichvannien.giapha.ui.settings

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichvannien.giapha.data.SettingsRepository
import com.lichvannien.giapha.data.model.AppSettings
import com.lichvannien.giapha.data.model.ThemeMode
import com.lichvannien.giapha.data.model.WallpaperStatus
import com.lichvannien.giapha.data.model.WallpaperTemplate
import com.lichvannien.giapha.wallpaper.WallpaperWorkScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val context: Context,
) : ViewModel() {
    val settings: StateFlow<AppSettings> = repository.settings
    val wallpaperStatus: StateFlow<WallpaperStatus> = repository.wallpaperStatus
    private val _workStatus = MutableStateFlow<String?>(null)
    val workStatus: StateFlow<String?> = _workStatus.asStateFlow()

    fun setTheme(mode: ThemeMode) {
        repository.setThemeMode(mode)
    }

    fun setWallpaperTemplate(template: WallpaperTemplate) {
        repository.setWallpaperTemplate(template)
    }

    fun refreshWallpaperStatus() {
        repository.refreshWallpaperStatus()
        _workStatus.value = null
        viewModelScope.launch {
            _workStatus.value = WallpaperWorkScheduler.workStatus(context)
        }
    }

    fun runWallpaperNow(onResult: (String) -> Unit) {
        val previousStamp = WallpaperWorkScheduler.lastRunStamp(context)
        WallpaperWorkScheduler.enqueueNow(context, force = true)
        onResult("Đã yêu cầu cập nhật ảnh lịch hôm nay.")
        viewModelScope.launch {
            WallpaperWorkScheduler.awaitRunFinished(context, previousStamp)
            repository.refreshWallpaperStatus()
            _workStatus.value = WallpaperWorkScheduler.workStatus(context)
        }
    }

    fun setAutoWallpaper(enabled: Boolean, onResult: (String) -> Unit) {
        repository.setAutoWallpaper(enabled)
        WallpaperWorkScheduler.sync(context, enabled)
        if (enabled) {
            WallpaperWorkScheduler.enqueueNow(context)
            onResult("Đã bật tự đổi ảnh lịch mỗi ngày.")
        } else {
            onResult("Đã tắt tự đổi ảnh lịch.")
        }
        refreshWallpaperStatus()
    }
}
