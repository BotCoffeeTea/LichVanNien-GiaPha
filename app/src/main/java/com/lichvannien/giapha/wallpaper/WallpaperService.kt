package com.lichvannien.giapha.wallpaper

import android.Manifest
import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import com.lichvannien.giapha.core.calendar.DayInfoProvider
import com.lichvannien.giapha.core.calendar.TetCalendar
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.EventRepository
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

data class WallpaperResult(
    val bitmap: Bitmap,
    val savedUri: String?,
    val lockSet: Boolean,
    val message: String,
)

class WallpaperService(
    private val context: Context,
    private val eventRepository: EventRepository,
    private val dayInfoProvider: DayInfoProvider = DayInfoProvider(),
) {
    fun renderFor(
        date: LocalDate = LocalDate.now(),
        time: LocalTime = LocalTime.now(),
    ): Bitmap {
        val upcoming = eventRepository.events.value
            .mapNotNull { event ->
                EventSchedule.nextOccurrence(event, date)?.let { occurrence ->
                    WallpaperEvent(event.title, occurrence)
                }
            }
            .sortedBy(WallpaperEvent::date)
            .take(3)

        val template = context.assets.open(TEMPLATE_ASSET).use { input ->
            BitmapFactory.decodeStream(input)
                ?: error("Không thể đọc hình nền mẫu: $TEMPLATE_ASSET")
        }
        return try {
            val nextTet = TetCalendar.nextTet(date)
            val daysUntilTet = ChronoUnit.DAYS.between(date, nextTet)
            WallpaperRenderer.render(
                template = template,
                dayInfo = dayInfoProvider.dayInfo(date),
                upcomingEvents = upcoming,
                daysUntilTet = daysUntilTet,
                time = time,
            )
        } finally {
            template.recycle()
        }
    }

    fun saveToGallery(bitmap: Bitmap, date: LocalDate = LocalDate.now()): String? {
        val name = "lich_van_nien_$date.png"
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
                resolver.openOutputStream(uri)?.use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                } ?: error("Không thể mở tệp ảnh")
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
                        } ?: error("Không thể mở tệp ảnh")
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
                FileOutputStream(file).use {
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
                }
                file.absolutePath
            }
        }.getOrNull()
    }

    fun setLockScreen(bitmap: Bitmap): Boolean = runCatching {
        val manager = WallpaperManager.getInstance(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            manager.setBitmap(bitmap, null, true, WallpaperManager.FLAG_LOCK)
        } else {
            manager.setBitmap(bitmap)
        }
        true
    }.getOrDefault(false)

    fun generateAndSet(date: LocalDate = LocalDate.now()): WallpaperResult {
        val bitmap = renderFor(date)
        val savedUri = saveToGallery(bitmap, date)
        val lockSet = setLockScreen(bitmap)
        val message = when {
            lockSet -> "Đã đặt ảnh lịch làm màn hình khóa."
            savedUri != null -> "Thiết bị không cho đặt màn hình khóa. Ảnh đã được lưu."
            else -> "Không thể đặt màn hình khóa hoặc lưu ảnh trên thiết bị này."
        }
        return WallpaperResult(bitmap, savedUri, lockSet, message)
    }

    private companion object {
        const val TEMPLATE_ASSET = "wallpaper_template.webp"
    }
}
