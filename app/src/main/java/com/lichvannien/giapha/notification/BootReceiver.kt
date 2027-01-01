package com.lichvannien.giapha.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lichvannien.giapha.LichGiaApp
import com.lichvannien.giapha.wallpaper.WallpaperWorkScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as LichGiaApp
        if (intent.action == Intent.ACTION_DATE_CHANGED) {
            WallpaperWorkScheduler.catchUpIfDue(context)
            return
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.reminderScheduler.rescheduleAll()
                val autoWallpaper = app.container.settingsRepository.settings.value.autoWallpaper
                WallpaperWorkScheduler.sync(context, autoWallpaper)
                if (autoWallpaper) WallpaperWorkScheduler.catchUpIfDue(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
