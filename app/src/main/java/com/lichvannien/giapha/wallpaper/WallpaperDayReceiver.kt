package com.lichvannien.giapha.wallpaper

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import com.lichvannien.giapha.LichGiaApp
import com.lichvannien.giapha.notification.LockscreenCalendar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Fires at [WallpaperRefreshRules.REFRESH_TIME] every day. Rendering runs directly in this
 * receiver (with goAsync) instead of waiting for a deferred WorkManager job, so the lock screen
 * shows the new date before the user wakes up. WorkManager stays as a backup path. The same
 * alarm also refreshes the lock-screen calendar notification when it is enabled.
 */
class WallpaperDayReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ACTION_DAY_REFRESH) return
        val app = context.applicationContext as? LichGiaApp ?: return
        WallpaperWorkScheduler.syncDayAlarm(app)
        val settings = app.container.settingsRepository.settings.value
        val autoWallpaper = settings.autoWallpaper
        val lockscreenCalendar = settings.lockscreenCalendar
        if (!autoWallpaper && !lockscreenCalendar) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (autoWallpaper) {
                    val outcome = DailyWallpaperUpdater.run(app, force = false)
                    if (outcome == DailyWallpaperOutcome.RETRY) {
                        WallpaperWorkScheduler.enqueueNow(app)
                    }
                }
                if (lockscreenCalendar) LockscreenCalendar.update(app)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_DAY_REFRESH = "com.lichvannien.giapha.action.WALLPAPER_DAY_REFRESH"
    }
}

/** Schedules and cancels the daily midnight alarm. */
internal object WallpaperDayAlarm {
    private const val REQUEST_CODE = 7301

    fun schedule(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return
        val triggerAt = WallpaperRefreshRules.nextRefreshAt(LocalDateTime.now())
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val pending = pendingIntent(appContext)
        val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (canExact) {
            runCatching {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }.onFailure {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun cancel(context: Context) {
        val appContext = context.applicationContext
        appContext.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(appContext))
    }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, WallpaperDayReceiver::class.java)
            .setAction(WallpaperDayReceiver.ACTION_DAY_REFRESH)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
