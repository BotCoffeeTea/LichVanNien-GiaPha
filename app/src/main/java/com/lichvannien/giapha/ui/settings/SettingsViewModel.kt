package com.lichvannien.giapha.ui.settings

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.SettingsRepository
import com.lichvannien.giapha.data.model.AppSettings
import com.lichvannien.giapha.data.model.ThemeMode
import com.lichvannien.giapha.data.model.WallpaperStatus
import com.lichvannien.giapha.data.model.WallpaperTemplate
import com.lichvannien.giapha.notification.LockscreenCalendar
import com.lichvannien.giapha.ui.events.EventBackupService
import com.lichvannien.giapha.wallpaper.WallpaperWorkScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SettingsRepository,
    eventRepository: EventRepository,
    private val app: Application,
) : ViewModel() {
    val settings: StateFlow<AppSettings> = repository.settings
    val wallpaperStatus: StateFlow<WallpaperStatus> = repository.wallpaperStatus
    val backupService: EventBackupService = EventBackupService(eventRepository, app)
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
            _workStatus.value = WallpaperWorkScheduler.workStatus(app)
        }
    }

    fun runWallpaperNow(onResult: (String) -> Unit) {
        val previousStamp = WallpaperWorkScheduler.lastRunStamp(app)
        WallpaperWorkScheduler.enqueueNow(app, force = true)
        onResult("Đã yêu cầu cập nhật ảnh lịch hôm nay.")
        viewModelScope.launch {
            WallpaperWorkScheduler.awaitRunFinished(app, previousStamp)
            repository.refreshWallpaperStatus()
            _workStatus.value = WallpaperWorkScheduler.workStatus(app)
        }
    }

    fun setAutoWallpaper(enabled: Boolean, onResult: (String) -> Unit) {
        repository.setAutoWallpaper(enabled)
        WallpaperWorkScheduler.sync(app, enabled)
        if (enabled) {
            WallpaperWorkScheduler.enqueueNow(app)
            onResult("Đã bật tự đổi ảnh lịch mỗi ngày.")
        } else {
            onResult("Đã tắt tự đổi ảnh lịch.")
        }
        refreshWallpaperStatus()
    }

    fun setLockscreenCalendar(enabled: Boolean, onResult: (String) -> Unit) {
        repository.setLockscreenCalendar(enabled)
        viewModelScope.launch {
            LockscreenCalendar.setEnabled(app, enabled)
            WallpaperWorkScheduler.syncDayAlarm(app)
            onResult(
                when {
                    !enabled -> "Đã tắt lịch trên màn hình khóa."
                    LockscreenCalendar.canPost(app) -> "Đã bật lịch trên màn hình khóa."
                    else -> "Đã bật, nhưng cần quyền thông báo để thanh lịch hiển thị."
                },
            )
        }
    }
}
