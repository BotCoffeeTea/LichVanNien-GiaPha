package com.lichvannien.giapha

import android.app.Application
import com.lichvannien.giapha.notification.NotificationChannels
import com.lichvannien.giapha.wallpaper.WallpaperWorkScheduler

class LichGiaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationChannels.create(this)
        scheduleWallpaperIfNeeded()
    }

    private fun scheduleWallpaperIfNeeded() {
        if (!container.settingsRepository.settings.value.autoWallpaper) return
        WallpaperWorkScheduler.sync(this, true)
        WallpaperWorkScheduler.catchUpIfDue(this)
    }
}
