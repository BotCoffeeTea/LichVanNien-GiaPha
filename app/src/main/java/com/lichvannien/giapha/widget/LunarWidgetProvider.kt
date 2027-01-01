package com.lichvannien.giapha.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import com.lichvannien.giapha.MainActivity
import com.lichvannien.giapha.R
import com.lichvannien.giapha.core.calendar.AnniversaryEntry
import com.lichvannien.giapha.core.calendar.CalendarWidgetText
import com.lichvannien.giapha.core.calendar.DayInfoProvider
import com.lichvannien.giapha.core.calendar.UpcomingCandidate
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.EventBackup
import com.lichvannien.giapha.data.GioBookRepository
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.wallpaper.WallpaperRefreshRules
import org.json.JSONArray
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit

/**
 * 4×2 home-screen widget drawn with RemoteViews (no extra libraries): large solar day with
 * weekday, lunar date with day/month Can Chi and the nearest upcoming holiday, event or Sổ Giỗ
 * anniversary. Refreshed at the daily midnight alarm, on boot, time/timezone/date changes,
 * package replace and whenever the app's event or Sổ Giỗ data changes.
 */
class LunarWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { updateWidget(context.applicationContext, appWidgetManager, it) }
        scheduleMidnightIfNeeded(context)
    }

    override fun onEnabled(context: Context) {
        refreshAll(context)
    }

    override fun onDisabled(context: Context) {
        cancelMidnight(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_MIDNIGHT,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            -> refreshAll(context)
            else -> super.onReceive(context, intent)
        }
    }

    companion object {
        const val ACTION_MIDNIGHT = "com.lichvannien.giapha.action.WIDGET_MIDNIGHT"
        private const val REQUEST_MIDNIGHT = 7401

        fun updateAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(appContext, LunarWidgetProvider::class.java))
            ids.forEach { updateWidget(appContext, manager, it) }
        }

        fun refreshAll(context: Context) {
            updateAll(context)
            scheduleMidnightIfNeeded(context)
        }

        private fun scheduleMidnightIfNeeded(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(appContext, LunarWidgetProvider::class.java))
            if (ids.isEmpty()) {
                cancelMidnight(appContext)
                return
            }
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

        private fun cancelMidnight(context: Context) {
            val appContext = context.applicationContext
            appContext.getSystemService(AlarmManager::class.java)?.cancel(pendingIntent(appContext))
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

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val today = LocalDate.now()
            val provider = DayInfoProvider()
            val day = provider.dayInfo(today)
            val upcoming = CalendarWidgetText.nearest(gatherCandidates(context, today, provider))
            val texts = CalendarWidgetText.build(day, upcoming)

            val views = RemoteViews(context.packageName, R.layout.widget_lunar_calendar)
            views.setTextViewText(R.id.widget_weekday, texts.weekday)
            views.setTextViewText(R.id.widget_solar_day, texts.solarDay)
            views.setTextViewText(R.id.widget_lunar_line, texts.lunarLine)
            views.setTextViewText(R.id.widget_can_chi_line, texts.canChiLine)
            if (texts.upcomingLine != null) {
                views.setTextViewText(R.id.widget_upcoming_line, texts.upcomingLine)
                views.setViewVisibility(R.id.widget_upcoming_line, View.VISIBLE)
            } else {
                views.setViewVisibility(R.id.widget_upcoming_line, View.GONE)
            }
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pending = PendingIntent.getActivity(
                context,
                widgetId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, pending)
            manager.updateAppWidget(widgetId, views)
        }

        private fun gatherCandidates(
            context: Context,
            today: LocalDate,
            provider: DayInfoProvider,
        ): List<UpcomingCandidate> {
            val candidates = ArrayList<UpcomingCandidate>()
            for (event in loadEvents(context)) {
                val next = EventSchedule.nextOccurrence(event, today) ?: continue
                val days = ChronoUnit.DAYS.between(today, next).toInt()
                if (days >= 0) candidates.add(UpcomingCandidate(days, 0, event.title))
            }
            val gioEntries = GioBookRepository.read(context).items.map {
                AnniversaryEntry(it.title, it.lunarDay, it.lunarMonth)
            }
            if (gioEntries.isNotEmpty()) {
                candidates.addAll(CalendarWidgetText.anniversaryCandidates(gioEntries, today))
            }
            for (occurrence in provider.upcomingHolidays(today, 12)) {
                val days = ChronoUnit.DAYS.between(today, occurrence.date).toInt()
                if (days >= 0) candidates.add(UpcomingCandidate(days, 1, occurrence.holiday.name))
            }
            return candidates
        }

        private fun loadEvents(context: Context): List<Event> {
            val file = File(context.filesDir, "events.json")
            if (!file.exists()) return emptyList()
            return runCatching {
                val array = JSONArray(file.readText())
                (0 until array.length()).mapNotNull { index ->
                    array.optJSONObject(index)?.let { EventBackup.eventFromJson(it, strict = false) }
                }
            }.getOrDefault(emptyList())
        }
    }
}
