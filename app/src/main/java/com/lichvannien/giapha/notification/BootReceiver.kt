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
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (intent.action != Intent.ACTION_DATE_CHANGED) {
                    app.container.reminderScheduler.rescheduleAll()
                }
                val settings = app.container.settingsRepository.settings.value
                WallpaperWorkScheduler.sync(context, settings.autoWallpaper)
                if (settings.autoWallpaper) WallpaperWorkScheduler.catchUpIfDue(context)
                if (settings.lockscreenCalendar) LockscreenCalendar.refreshIfEnabled(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
