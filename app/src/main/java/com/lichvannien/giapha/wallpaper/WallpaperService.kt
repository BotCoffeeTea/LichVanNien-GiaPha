package com.lichvannien.giapha.wallpaper

import android.Manifest
import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import com.lichvannien.giapha.core.calendar.DayInfoProvider
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.SettingsRepository
import com.lichvannien.giapha.data.model.WallpaperTemplate
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

data class WallpaperResult(
    val bitmap: Bitmap,
    val savedUri: String?,
    val lockSet: Boolean,
    val message: String,
)

class WallpaperService(
    private val context: Context,
    private val eventRepository: EventRepository,
    private val settingsRepository: SettingsRepository,
    private val dayInfoProvider: DayInfoProvider = DayInfoProvider(),
) {
    fun renderFor(date: LocalDate = LocalDate.now()): Bitmap {
        val settings = settingsRepository.settings.value
        val aspect = settings.wallpaperAspect
        return renderForTemplate(date, settings.wallpaperTemplate, aspect.width, aspect.height)
    }

    fun lines(date: LocalDate = LocalDate.now()) = WallpaperRenderer.lines(dayInfoProvider.dayInfo(date), upcoming(date))

    private fun upcoming(today: LocalDate): List<WallpaperEvent> = eventRepository.events.value.mapNotNull { event ->
        EventSchedule.nextOccurrence(event, today)?.let { WallpaperEvent(event.title, it, event.kind) }
    }.sortedBy { it.date }.take(3)

    fun renderForTemplate(
        date: LocalDate = LocalDate.now(),
        template: WallpaperTemplate,
        width: Int = 1080,
        height: Int = 2400,
    ): Bitmap {
        val today = date
        val upcoming = upcoming(today)
        return WallpaperRenderer.render(
            context = context,
            dayInfo = dayInfoProvider.dayInfo(today),
            upcomingEvents = upcoming,
            template = template,
            width = width,
            height = height,
        )
    }

    /** Small 9:20 preview used by the template chooser (same ratio as the full wallpaper). */
    fun renderTemplatePreview(template: WallpaperTemplate, date: LocalDate = LocalDate.now()): Bitmap =
        renderForTemplate(date, template, width = 270, height = 600)

    fun saveToGallery(bitmap: Bitmap, date: LocalDate = LocalDate.now()): String? {
        val name = "lich_van_nien_${date}.png"
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, name)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Lịch Vạn Niên")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: return null
                resolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                uri.toString()
            } else {
                val hasWritePermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                ) == PackageManager.PERMISSION_GRANTED
                if (hasWritePermission) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, name)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        resolver.openOutputStream(uri)?.use {
                            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                        }
                        return uri.toString()
                    }
                }
                val baseDir = if (hasWritePermission) {
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
                } else {
                    context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
                }
                val dir = File(baseDir, "Lịch Vạn Niên").apply { mkdirs() }
                val file = File(dir, name)
                FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
                file.absolutePath
            }
        }.getOrNull()
    }

    fun setLockScreen(bitmap: Bitmap): Boolean {
        return runCatching {
            val manager = WallpaperManager.getInstance(context)
            manager.setBitmap(
                bitmap,
                null,
                true,
                WallpaperManager.FLAG_LOCK,
            )
            true
        }.getOrDefault(false)
    }

    fun generateAndSet(date: LocalDate = LocalDate.now()): WallpaperResult {
        val settings = settingsRepository.settings.value
        val template = settings.wallpaperTemplate
        val aspect = settings.wallpaperAspect
        val bitmap = renderForTemplate(date, template, aspect.width, aspect.height)
        val lockSet = setLockScreen(bitmap)
        val savedUri = if (template == WallpaperTemplate.CUSTOM) null
            else saveToGallery(bitmap, date)
        val message = when {
            lockSet -> "Đã đặt ảnh lịch làm màn hình khóa."
            template == WallpaperTemplate.CUSTOM -> "Không thể đặt màn hình khóa. Chọn Lưu ảnh vào thư viện để đặt thủ công."
            savedUri != null -> "Thiết bị không cho đặt màn hình khóa. Ảnh đã được lưu."
            else -> "Không thể đặt màn hình khóa hoặc lưu ảnh trên thiết bị này."
        }
        return WallpaperResult(bitmap, savedUri, lockSet, message)
    }
}
