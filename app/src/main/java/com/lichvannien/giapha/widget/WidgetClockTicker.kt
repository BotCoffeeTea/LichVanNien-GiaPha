package com.lichvannien.giapha.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.lichvannien.giapha.core.widget.WidgetClockSchedule
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Inexact per-minute clock refresh while the device is awake. It only partially updates the clock
 * TextView and never loads events/Sổ Giỗ or uses an exact alarm.
 */
internal object WidgetClockTicker {
    const val ACTION_CLOCK_TICK = "com.lichvannien.giapha.action.WIDGET_CLOCK_TICK"
    private const val REQUEST_CLOCK_TICK = 7402
    private const val WINDOW_MILLIS = 5_000L

    fun scheduleNext(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext) ?: return
        if (!hasAnyWidget(appContext, manager)) {
            cancel(appContext)
            return
        }
        val alarmManager = appContext.getSystemService(AlarmManager::class.java) ?: return
        val triggerAt = WidgetClockSchedule.nextTrigger(LocalDateTime.now())
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        alarmManager.setWindow(
            AlarmManager.RTC,
            triggerAt,
            WINDOW_MILLIS,
            pendingIntent(appContext),
        )
    }

    fun cancel(context: Context) {
        val appContext = context.applicationContext
        appContext.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(appContext))
    }

    private fun hasAnyWidget(context: Context, manager: AppWidgetManager): Boolean =
        WidgetKind.entries.any { kind ->
            manager.getAppWidgetIds(ComponentName(context, kind.providerClass)).isNotEmpty()
        }

    private fun pendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, LunarWidgetProvider::class.java).setAction(ACTION_CLOCK_TICK)
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CLOCK_TICK,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
