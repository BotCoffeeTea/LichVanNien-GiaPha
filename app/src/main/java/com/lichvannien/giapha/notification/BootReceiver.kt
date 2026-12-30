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
            if (app.container.settingsRepository.settings.value.autoWallpaper) {
                WallpaperWorkScheduler.enqueueNow(context)
            }
            return
        }
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                app.container.reminderScheduler.rescheduleAll()
                WallpaperWorkScheduler.sync(context, app.container.settingsRepository.settings.value.autoWallpaper)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
