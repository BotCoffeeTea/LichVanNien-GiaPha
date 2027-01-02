package com.lichvannien.giapha.widget

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.lichvannien.giapha.MainActivity
import com.lichvannien.giapha.core.widget.WidgetEventItem
import java.time.LocalDate
import java.time.YearMonth

/** Unique PendingIntents per widget instance and action so instances never overwrite each other. */
internal object WidgetIntents {
    fun calendar(context: Context, widgetId: Int): PendingIntent =
        activity(context, widgetId, "calendar", mapOf(MainActivity.EXTRA_OPEN_CALENDAR to true))

    fun day(context: Context, widgetId: Int, date: LocalDate): PendingIntent =
        activity(
            context,
            widgetId,
            "day-$date",
            mapOf(MainActivity.EXTRA_OPEN_DATE to date.toString()),
        )

    fun month(context: Context, widgetId: Int, month: YearMonth): PendingIntent =
        activity(
            context,
            widgetId,
            "month-$month",
            mapOf(MainActivity.EXTRA_OPEN_MONTH to month.toString()),
        )

    fun event(context: Context, widgetId: Int, index: Int, event: WidgetEventItem): PendingIntent {
        val eventId = event.eventId.orEmpty()
        val extras = if (eventId.isNotBlank()) {
            mapOf(MainActivity.EXTRA_EVENT_ID to eventId)
        } else {
            mapOf(MainActivity.EXTRA_OPEN_DATE to event.date.toString())
        }
        return activity(context, widgetId, "event-$index", extras)
    }

    private fun activity(
        context: Context,
        widgetId: Int,
        actionKey: String,
        extras: Map<String, Any>,
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP
            data = Uri.parse("lichgia://widget/$widgetId/$actionKey")
            extras.forEach { (key, value) ->
                when (value) {
                    is Boolean -> putExtra(key, value)
                    is String -> putExtra(key, value)
                }
            }
        }
        return PendingIntent.getActivity(
            context,
            widgetId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
