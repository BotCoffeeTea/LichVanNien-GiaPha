package com.lichvannien.giapha

import android.app.Application
import com.lichvannien.giapha.notification.NotificationChannels
import com.lichvannien.giapha.wallpaper.DailyWallpaperWorker
import com.lichvannien.giapha.wallpaper.WallpaperWorkScheduler
import java.time.LocalDate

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
        val prefs = getSharedPreferences(DailyWallpaperWorker.PREFS, MODE_PRIVATE)
        if (prefs.getString(DailyWallpaperWorker.KEY_LAST_DATE, null) != LocalDate.now().toString()) {
            WallpaperWorkScheduler.enqueueNow(this)
        }
    }
}
