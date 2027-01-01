package com.lichvannien.giapha

import android.app.Application
import com.lichvannien.giapha.notification.LockscreenCalendar
import com.lichvannien.giapha.notification.NotificationChannels
import com.lichvannien.giapha.wallpaper.WallpaperWorkScheduler
import com.lichvannien.giapha.widget.LunarWidgetProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LichGiaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationChannels.create(this)
        scheduleDailyIfNeeded()
        LunarWidgetProvider.refreshAll(this)
    }

    private fun scheduleDailyIfNeeded() {
        val settings = container.settingsRepository.settings.value
        if (settings.autoWallpaper) {
            WallpaperWorkScheduler.sync(this, true)
            WallpaperWorkScheduler.catchUpIfDue(this)
        } else {
            WallpaperWorkScheduler.syncDayAlarm(this)
        }
        if (settings.lockscreenCalendar) {
            container.scope.launch(Dispatchers.IO) { LockscreenCalendar.refreshIfEnabled(this@LichGiaApp) }
        }
    }
}
