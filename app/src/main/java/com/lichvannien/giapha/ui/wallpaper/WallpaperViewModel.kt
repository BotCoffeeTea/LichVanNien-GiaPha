package com.lichvannien.giapha.ui.wallpaper

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.SettingsRepository
import com.lichvannien.giapha.core.calendar.LockscreenOptions
import com.lichvannien.giapha.core.calendar.LockscreenTexts
import com.lichvannien.giapha.data.model.WallpaperAspect
import com.lichvannien.giapha.data.model.WallpaperTemplate
import com.lichvannien.giapha.notification.LockscreenCalendar
import com.lichvannien.giapha.wallpaper.WallpaperService
import com.lichvannien.giapha.wallpaper.WallpaperShare
import com.lichvannien.giapha.wallpaper.WallpaperWorkScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

data class WallpaperUiState(
    val bitmap: Bitmap? = null,
    val isLoading: Boolean = true,
    val message: String? = null,
    val lastLockSet: Boolean? = null,
    val lastSaved: Boolean? = null,
)

class WallpaperViewModel(
    private val wallpaperService: WallpaperService,
    private val eventRepository: EventRepository,
    private val settingsRepository: SettingsRepository,
    private val app: Application,
) : ViewModel() {
    private val _state = MutableStateFlow(WallpaperUiState())
    val state: StateFlow<WallpaperUiState> = _state.asStateFlow()
    private val _lockscreenPreview = MutableStateFlow<LockscreenTexts?>(null)
    val lockscreenPreview: StateFlow<LockscreenTexts?> = _lockscreenPreview.asStateFlow()
    val settings = settingsRepository.settings
    val wallpaperStatus = settingsRepository.wallpaperStatus
    private var renderedTemplate: WallpaperTemplate? = null
    private var renderedAspect: WallpaperAspect? = null
    private var renderedDate: LocalDate? = null

    fun refreshStatus() {
        settingsRepository.refreshWallpaperStatus()
    }

    fun editorTexts() = wallpaperService.lines()

    fun usePhoto() {
        selectTemplate(WallpaperTemplate.CUSTOM)
        renderedTemplate = null
        renderedAspect = null
        renderedDate = null
        _state.value = WallpaperUiState()
    }

    fun refreshPreview() {
        val settings = settingsRepository.settings.value
        val template = settings.wallpaperTemplate
        val aspect = settings.wallpaperAspect
        val date = LocalDate.now()
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true)
            val bitmap = try {
                withContext(Dispatchers.IO) {
                    eventRepository.refresh()
                    wallpaperService.renderForTemplate(date, template, aspect.width, aspect.height)
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _state.value = WallpaperUiState(isLoading = false, message = "Không đọc được ảnh. Hãy chọn lại ảnh nền hoặc đổi mẫu.")
                return@launch
            }
            renderedTemplate = template
            renderedAspect = aspect
            renderedDate = date
            _state.value = WallpaperUiState(bitmap = bitmap, isLoading = false)
        }
    }

    /** Renders the preview only when missing, when the template, aspect or day changed. */
    fun ensurePreview(template: WallpaperTemplate) {
        val today = LocalDate.now()
        val aspect = settingsRepository.settings.value.wallpaperAspect
        if (
            _state.value.bitmap == null ||
            renderedTemplate != template ||
            renderedAspect != aspect ||
            renderedDate != today
        ) {
            refreshPreview()
        }
    }

    fun applyNow() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, message = null)
            val result = try {
                withContext(Dispatchers.IO) { wallpaperService.generateAndSet() }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                _state.value = WallpaperUiState(isLoading = false, message = "Không tạo được ảnh lịch. Hãy chọn lại ảnh nền.")
                return@launch
            }
            renderedTemplate = settingsRepository.settings.value.wallpaperTemplate
            renderedAspect = settingsRepository.settings.value.wallpaperAspect
            renderedDate = LocalDate.now()
            settingsRepository.refreshWallpaperStatus()
            _state.value = WallpaperUiState(
                bitmap = result.bitmap,
                isLoading = false,
                message = result.message,
                lastLockSet = result.lockSet,
                lastSaved = result.savedUri != null,
            )
            WallpaperWorkScheduler.sync(app, settingsRepository.settings.value.autoWallpaper)
        }
    }

    fun saveImage() {
        val bitmap = _state.value.bitmap ?: return
        viewModelScope.launch {
            val path = withContext(Dispatchers.IO) { wallpaperService.saveToGallery(bitmap) }
            _state.value = _state.value.copy(
                lastSaved = path != null,
                message = when {
                    path == null -> "Không thể lưu ảnh trên thiết bị này."
                    path.startsWith("content://") -> "Đã lưu ảnh vào thư viện."
                    else -> "Đã lưu ảnh."
                },
            )
        }
    }

    fun shareImage() {
        val bitmap = _state.value.bitmap ?: return
        val current = settingsRepository.settings.value
        val template = current.wallpaperTemplate
        val aspect = current.wallpaperAspect
        val date = LocalDate.now()
        viewModelScope.launch {
            val prepared = withContext(Dispatchers.IO) {
                WallpaperShare.prepare(app, bitmap, template, aspect, date)
            }
            val message = if (prepared == null) {
                "Không thể chia sẻ ảnh lịch trên thiết bị này. Ảnh lịch vẫn được giữ nguyên."
            } else {
                when (WallpaperShare.open(app, prepared)) {
                    WallpaperShare.Outcome.Opened -> "Đã mở bảng chia sẻ ảnh lịch."
                    WallpaperShare.Outcome.NoReceiver ->
                        "Không có ứng dụng nào nhận ảnh chia sẻ trên thiết bị này. Ảnh lịch vẫn được giữ nguyên."
                    WallpaperShare.Outcome.Failed ->
                        "Không thể chia sẻ ảnh lịch trên thiết bị này. Ảnh lịch vẫn được giữ nguyên."
                }
            }
            _state.value = _state.value.copy(message = message)
        }
    }

    fun setAutoWallpaper(enabled: Boolean) {
        settingsRepository.setAutoWallpaper(enabled)
        WallpaperWorkScheduler.sync(app, enabled)
        if (enabled) WallpaperWorkScheduler.enqueueNow(app)
        _state.value = _state.value.copy(
            message = if (enabled) "Ảnh lịch sẽ tự cập nhật mỗi ngày." else "Đã tắt tự cập nhật ảnh lịch.",
        )
    }

    fun setLockscreenCalendar(enabled: Boolean) {
        settingsRepository.setLockscreenCalendar(enabled)
        viewModelScope.launch {
            LockscreenCalendar.setEnabled(app, enabled)
            WallpaperWorkScheduler.syncDayAlarm(app)
            val message = when {
                !enabled -> "Đã tắt lịch trên màn hình khóa."
                LockscreenCalendar.canPost(app) -> "Đã bật lịch trên màn hình khóa."
                else -> "Đã bật, nhưng cần quyền thông báo để thanh lịch hiển thị."
            }
            _state.value = _state.value.copy(message = message)
        }
    }

    fun refreshLockscreenPreview() {
        val current = settingsRepository.settings.value
        val options = LockscreenOptions(
            showLunar = current.lockscreenShowLunar,
            showCountdown = current.lockscreenShowCountdown,
            showLeap = current.lockscreenShowLeap,
        )
        viewModelScope.launch {
            _lockscreenPreview.value = LockscreenCalendar.textsForToday(app, options)
        }
    }

    fun setLockscreenOptions(showLunar: Boolean, showCountdown: Boolean, showLeap: Boolean) {
        settingsRepository.setLockscreenOptions(showLunar, showCountdown, showLeap)
        viewModelScope.launch {
            val options = LockscreenOptions(showLunar, showCountdown, showLeap)
            _lockscreenPreview.value = LockscreenCalendar.textsForToday(app, options)
            LockscreenCalendar.refreshIfEnabled(app)
        }
    }

    fun selectTemplate(template: WallpaperTemplate) {
        settingsRepository.setWallpaperTemplate(template)
    }

    fun setWallpaperAspect(aspect: WallpaperAspect) {
        settingsRepository.setWallpaperAspect(aspect)
    }

    /** Renders a small preview for the template chooser off the main thread. */
    fun renderTemplatePreview(template: WallpaperTemplate, onReady: (Bitmap?) -> Unit) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.Default) {
                runCatching {
                    wallpaperService.renderTemplatePreview(template)
                }.getOrNull()
            }
            onReady(bitmap)
        }
    }

    fun clearMessage() {
        _state.value = _state.value.copy(message = null)
    }
}
