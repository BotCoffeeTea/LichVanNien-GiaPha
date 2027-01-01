package com.lichvannien.giapha.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.util.AtomicFile
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File

data class PhotoLayout(val photo: Bitmap, val styles: Map<WallpaperLine, LineStyle>)

/**
 * Saves the user's own photo together with the position, visibility, colour and size of every
 * calendar line. Kept in no-backup storage, never in the repo or the media library.
 */
object PhotoStore {
    private fun file(context: Context) = AtomicFile(File(context.noBackupFilesDir, "calendar-photo-v2"))
    private fun legacyFile(context: Context) = AtomicFile(File(context.noBackupFilesDir, "calendar-photo-v1"))

    @Synchronized fun load(context: Context): PhotoLayout? = loadCurrent(context) ?: loadLegacy(context)

    private fun loadCurrent(context: Context): PhotoLayout? = try {
        DataInputStream(file(context).openRead().buffered()).use { input ->
            val styles = defaultLineStyles().toMutableMap()
            repeat(input.readInt()) {
                val key = input.readUTF()
                val x = input.readInt()
                val y = input.readInt()
                val enabled = input.readBoolean()
                val color = input.readInt()
                val scale = input.readFloat()
                WallpaperLine.entries.find { it.name == key }?.let { line ->
                    styles[line] = LineStyle(x, y, enabled, color, scale).clamped()
                }
            }
            PhotoLayout(requireNotNull(BitmapFactory.decodeStream(input)), styles)
        }
    } catch (_: Exception) { null }

    /** Earlier builds stored seven grouped blocks; keep their photo and start from line defaults. */
    private fun loadLegacy(context: Context): PhotoLayout? = try {
        DataInputStream(legacyFile(context).openRead().buffered()).use { input ->
            repeat(input.readInt()) {
                input.readUTF()
                input.readInt()
                input.readInt()
            }
            PhotoLayout(requireNotNull(BitmapFactory.decodeStream(input)), defaultLineStyles())
        }
    } catch (_: Exception) { null }

    @Synchronized fun save(context: Context, layout: PhotoLayout) {
        val target = file(context)
        val stream = target.startWrite()
        try {
            val data = DataOutputStream(stream.buffered())
            val styles = defaultLineStyles() + layout.styles
            data.writeInt(WallpaperLine.entries.size)
            WallpaperLine.entries.forEach { line ->
                val style = styles.getValue(line).clamped()
                data.writeUTF(line.name)
                data.writeInt(style.x)
                data.writeInt(style.y)
                data.writeBoolean(style.enabled)
                data.writeInt(style.color)
                data.writeFloat(style.scale)
            }
            check(layout.photo.compress(Bitmap.CompressFormat.PNG, 100, data))
            data.flush()
            target.finishWrite(stream)
        } catch (e: Exception) {
            target.failWrite(stream)
            throw e
        }
    }

    fun importPhoto(context: Context, uri: Uri): Bitmap {
        val resolver = context.contentResolver
        val source = if (Build.VERSION.SDK_INT >= 28) {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val size = info.size
                val longest = maxOf(size.width, size.height)
                if (longest > 3200) decoder.setTargetSize(
                    (size.width * 3200L / longest).toInt().coerceAtLeast(1),
                    (size.height * 3200L / longest).toInt().coerceAtLeast(1),
                )
            }
        } else {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            options.inSampleSize = 1
            options.inJustDecodeBounds = false
            while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize > 4096) options.inSampleSize *= 2
            requireNotNull(resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) })
        }
        val photo = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
        val scale = maxOf(1080f / source.width, 2400f / source.height)
        Canvas(photo).apply {
            drawColor(Color.BLACK)
            translate(540f, 1200f)
            this.scale(scale, scale)
            drawBitmap(source, -source.width / 2f, -source.height / 2f, Paint(Paint.FILTER_BITMAP_FLAG))
        }
        source.recycle()
        return photo
    }
}
