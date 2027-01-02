package com.lichvannien.giapha.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.lichvannien.giapha.wallpaper.WallpaperRefreshRules
import java.time.LocalDateTime
import java.time.ZoneId

/** Schedules one daily date-change refresh for all widget instances without an exact alarm. */
internal object WidgetMidnightScheduler {
    const val ACTION_MIDNIGHT = "com.lichvannien.giapha.action.WIDGET_MIDNIGHT"
    private const val REQUEST_MIDNIGHT = 7401

    fun scheduleIfNeeded(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext) ?: return
        if (!hasAnyWidget(appContext, manager)) {
            cancel(appContext)
            return
        }
        val alarmManager = appContext.getSystemService(android.app.AlarmManager::class.java) ?: return
        val triggerAt = WallpaperRefreshRules.nextRefreshAt(LocalDateTime.now())
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        alarmManager.setAndAllowWhileIdle(
            android.app.AlarmManager.RTC_WAKEUP,
            triggerAt,
            pendingIntent(appContext),
        )
    }

    fun cancel(context: Context) {
        val appContext = context.applicationContext
        appContext.getSystemService(android.app.AlarmManager::class.java)?.cancel(pendingIntent(appContext))
    }

    private fun hasAnyWidget(context: Context, manager: AppWidgetManager): Boolean =
        WidgetKind.entries.any { kind ->
            manager.getAppWidgetIds(ComponentName(context, kind.providerClass)).isNotEmpty()
        }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, LunarWidgetProvider::class.java).setAction(ACTION_MIDNIGHT)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_MIDNIGHT,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
