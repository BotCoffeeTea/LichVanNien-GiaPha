package com.lichvannien.giapha.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.widget.RemoteViews
import com.lichvannien.giapha.R
import com.lichvannien.giapha.core.widget.WidgetClockSchedule
import com.lichvannien.giapha.core.widget.WidgetUiModel
import java.time.LocalDateTime

enum class WidgetKind(
    val layoutId: Int,
    val providerClass: Class<out BaseLunarWidgetProvider>,
    val lunarCellMinHeightDp: Int,
) {
    COMPACT(R.layout.widget_lunar_compact, CompactWidgetProvider::class.java, Int.MAX_VALUE),
    A4X2(R.layout.widget_lunar_calendar, LunarWidgetProvider::class.java, 150),
    B4X2(R.layout.widget_lunar_month, MonthWidgetProvider::class.java, 185),
    FULL(R.layout.widget_lunar_full, FullWidgetProvider::class.java, 0),
}

/** Updates every widget variant from the same model and keeps the daily refresh scheduled. */
internal object WidgetUpdateManager {
    private val provider = WidgetDataProvider()

    fun updateAll(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext) ?: return
        val targets = WidgetKind.entries.mapNotNull { kind ->
            val ids = manager.getAppWidgetIds(ComponentName(appContext, kind.providerClass))
            if (ids.isEmpty()) null else kind to ids
        }
        if (targets.isEmpty()) {
            WidgetMidnightScheduler.scheduleIfNeeded(appContext)
            WidgetClockTicker.scheduleNext(appContext)
            return
        }
        val model = provider.load(appContext)
        targets.forEach { (kind, ids) ->
            ids.forEach { widgetId -> updateWidget(appContext, manager, kind, widgetId, model) }
        }
        WidgetMidnightScheduler.scheduleIfNeeded(appContext)
        WidgetClockTicker.scheduleNext(appContext)
    }

    fun refreshAll(context: Context) {
        updateAll(context)
    }

    fun updateClock(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext) ?: return
        val clock = WidgetClockSchedule.formatClock(LocalDateTime.now())
        var found = false
        WidgetKind.entries.forEach { kind ->
            val ids = manager.getAppWidgetIds(ComponentName(appContext, kind.providerClass))
            if (ids.isEmpty()) return@forEach
            found = true
            val partial = RemoteViews(appContext.packageName, kind.layoutId)
            partial.setTextViewText(R.id.widget_clock, clock)
            ids.forEach { widgetId -> manager.partiallyUpdateAppWidget(widgetId, partial) }
        }
        if (found) {
            WidgetClockTicker.scheduleNext(appContext)
        } else {
            WidgetClockTicker.cancel(appContext)
        }
    }

    fun updateIds(
        context: Context,
        manager: AppWidgetManager,
        kind: WidgetKind,
        widgetIds: IntArray,
    ) {
        if (widgetIds.isEmpty()) return
        val appContext = context.applicationContext
        val model = provider.load(appContext)
        widgetIds.forEach { widgetId -> updateWidget(appContext, manager, kind, widgetId, model) }
        WidgetMidnightScheduler.scheduleIfNeeded(appContext)
        WidgetClockTicker.scheduleNext(appContext)
    }

    fun onDisabled(context: Context) {
        WidgetMidnightScheduler.scheduleIfNeeded(context.applicationContext)
        WidgetClockTicker.scheduleNext(context.applicationContext)
    }

    private fun updateWidget(
        context: Context,
        manager: AppWidgetManager,
        kind: WidgetKind,
        widgetId: Int,
        model: WidgetUiModel,
    ) {
        val views = RemoteViews(context.packageName, kind.layoutId)
        val options = manager.getAppWidgetOptions(widgetId)
        val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
        val showLunar = heightDp <= 0 || heightDp >= kind.lunarCellMinHeightDp
        when (kind) {
            WidgetKind.COMPACT -> WidgetRenderers.renderCompact(context, views, model, widgetId)
            WidgetKind.A4X2 -> WidgetRenderers.renderA4x2(context, views, model, widgetId, showLunar)
            WidgetKind.B4X2 -> WidgetRenderers.renderB4x2(context, views, model, widgetId, showLunar)
            WidgetKind.FULL -> WidgetRenderers.renderFull(context, views, model, widgetId)
        }
        manager.updateAppWidget(widgetId, views)
    }
}
