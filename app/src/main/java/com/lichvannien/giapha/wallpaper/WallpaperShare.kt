package com.lichvannien.giapha.wallpaper

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.core.content.FileProvider
import com.lichvannien.giapha.data.model.WallpaperAspect
import com.lichvannien.giapha.data.model.WallpaperTemplate
import java.io.File
import java.io.FileOutputStream
import java.time.LocalDate

/** Builds the PNG share intent for the wallpaper currently shown on the wallpaper screen. */
object WallpaperShare {
    const val MIME = "image/png"
    private const val EXPORTS_DIR = "exports"

    data class Prepared(val intent: Intent, val title: String)

    sealed interface Outcome {
        data object Opened : Outcome
        data object NoReceiver : Outcome
        data object Failed : Outcome
    }

    fun fileName(date: LocalDate, template: WallpaperTemplate, aspect: WallpaperAspect): String =
        "lich_van_nien_${date}_${template.name.lowercase()}_${aspect.width}x${aspect.height}.png"

    fun chooserTitle(template: WallpaperTemplate, aspect: WallpaperAspect): String =
        "Chia sẻ ảnh lịch ${template.label} (${aspect.label})"

    /** Writes the PNG to the app cache and prepares the send intent; safe to call off the main thread. */
    fun prepare(
        context: Context,
        bitmap: Bitmap,
        template: WallpaperTemplate,
        aspect: WallpaperAspect,
        date: LocalDate,
    ): Prepared? = runCatching {
        val dir = File(context.cacheDir, EXPORTS_DIR).apply { mkdirs() }
        val file = File(dir, fileName(date, template, aspect))
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(
            context,
            context.packageName + ".fileprovider",
            file,
        )
        val title = chooserTitle(template, aspect)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = MIME
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            clipData = ClipData.newUri(context.contentResolver, "Ảnh lịch", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        Prepared(send, title)
    }.getOrNull()

    /** Opens the Android share sheet for [prepared], reporting when no app can receive the PNG. */
    fun open(context: Context, prepared: Prepared): Outcome = try {
        val targets = context.packageManager.queryIntentActivities(
            prepared.intent,
            PackageManager.MATCH_DEFAULT_ONLY,
        )
        if (targets.isEmpty()) {
            Outcome.NoReceiver
        } else {
            val chooser = Intent.createChooser(prepared.intent, prepared.title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            Outcome.Opened
        }
    } catch (e: ActivityNotFoundException) {
        Outcome.NoReceiver
    } catch (e: Exception) {
        Outcome.Failed
    }
}
