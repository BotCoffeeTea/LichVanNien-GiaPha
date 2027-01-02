package com.lichvannien.giapha.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle

/** Shared lifecycle for every calendar widget provider: rendering, refresh and resize triggers. */
abstract class BaseLunarWidgetProvider : AppWidgetProvider() {
    protected abstract val widgetKind: WidgetKind

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        WidgetUpdateManager.updateIds(context, appWidgetManager, widgetKind, appWidgetIds)
    }

    override fun onEnabled(context: Context) {
        WidgetUpdateManager.refreshAll(context)
    }

    override fun onDisabled(context: Context) {
        WidgetUpdateManager.onDisabled(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        WidgetUpdateManager.updateIds(
            context,
            appWidgetManager,
            widgetKind,
            intArrayOf(appWidgetId),
        )
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            WidgetClockTicker.ACTION_CLOCK_TICK -> WidgetUpdateManager.updateClock(context)
            LunarWidgetProvider.ACTION_MIDNIGHT,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            -> WidgetUpdateManager.refreshAll(context)
            else -> super.onReceive(context, intent)
        }
    }
}

/** 4×2 A: day and Can Chi on the left, mini month calendar on the right, up to three events. */
class LunarWidgetProvider : BaseLunarWidgetProvider() {
    override val widgetKind = WidgetKind.A4X2

    companion object {
        const val ACTION_MIDNIGHT = WidgetMidnightScheduler.ACTION_MIDNIGHT

        fun updateAll(context: Context) = WidgetUpdateManager.updateAll(context)

        fun refreshAll(context: Context) = WidgetUpdateManager.refreshAll(context)
    }
}

/** 2×2: clock, weekday, solar/lunar day columns and up to two events. */
class CompactWidgetProvider : BaseLunarWidgetProvider() {
    override val widgetKind = WidgetKind.COMPACT
}

/** 4×2 B: month-first calendar with day information and up to three events. */
class MonthWidgetProvider : BaseLunarWidgetProvider() {
    override val widgetKind = WidgetKind.B4X2
}

/** 4×4: full almanac with a lunar/solar month grid and categorized upcoming events. */
class FullWidgetProvider : BaseLunarWidgetProvider() {
    override val widgetKind = WidgetKind.FULL
}
