package com.lichvannien.giapha.wallpaper

import android.content.Context
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.util.AtomicFile
import java.io.*

data class PhotoLayout(val photo: Bitmap, val positions: Map<CalendarBlock, BlockPosition>)

object PhotoStore {
    private fun file(context: Context) = AtomicFile(File(context.noBackupFilesDir, "calendar-photo-v1"))

    @Synchronized fun load(context: Context): PhotoLayout? = try {
        DataInputStream(file(context).openRead().buffered()).use { input ->
            val positions = initialPositions().toMutableMap()
            repeat(input.readInt()) {
                val key = input.readUTF()
                val x = input.readInt()
                val y = input.readInt()
                CalendarBlock.entries.find { it.name == key }?.let { positions[it] = it.position(x, y) }
            }
            PhotoLayout(requireNotNull(BitmapFactory.decodeStream(input)), positions)
        }
    } catch (_: Exception) { null }

    @Synchronized fun save(context: Context, layout: PhotoLayout) {
        val target = file(context)
        val stream = target.startWrite()
        try {
            val data = DataOutputStream(stream.buffered())
            data.writeInt(layout.positions.size)
            layout.positions.forEach { (block, p) ->
                data.writeUTF(block.name)
                data.writeInt(p.x)
                data.writeInt(p.y)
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
