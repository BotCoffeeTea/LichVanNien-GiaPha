package com.lichvannien.giapha.widget

import android.content.Context
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.view.View
import android.widget.RemoteViews
import com.lichvannien.giapha.R
import com.lichvannien.giapha.core.widget.WidgetEventItem
import com.lichvannien.giapha.core.widget.WidgetMonthCell
import com.lichvannien.giapha.core.widget.WidgetUiModel
import java.time.YearMonth

/** Presentation-only RemoteViews bindings for the four widget layouts. */
internal object WidgetRenderers {
    private val calendarRows = intArrayOf(
        R.id.widget_cal_row_0,
        R.id.widget_cal_row_1,
        R.id.widget_cal_row_2,
        R.id.widget_cal_row_3,
        R.id.widget_cal_row_4,
        R.id.widget_cal_row_5,
    )
    private val calendarCells = intArrayOf(
        R.id.widget_cal_0, R.id.widget_cal_1, R.id.widget_cal_2, R.id.widget_cal_3,
        R.id.widget_cal_4, R.id.widget_cal_5, R.id.widget_cal_6, R.id.widget_cal_7,
        R.id.widget_cal_8, R.id.widget_cal_9, R.id.widget_cal_10, R.id.widget_cal_11,
        R.id.widget_cal_12, R.id.widget_cal_13, R.id.widget_cal_14, R.id.widget_cal_15,
        R.id.widget_cal_16, R.id.widget_cal_17, R.id.widget_cal_18, R.id.widget_cal_19,
        R.id.widget_cal_20, R.id.widget_cal_21, R.id.widget_cal_22, R.id.widget_cal_23,
        R.id.widget_cal_24, R.id.widget_cal_25, R.id.widget_cal_26, R.id.widget_cal_27,
        R.id.widget_cal_28, R.id.widget_cal_29, R.id.widget_cal_30, R.id.widget_cal_31,
        R.id.widget_cal_32, R.id.widget_cal_33, R.id.widget_cal_34, R.id.widget_cal_35,
        R.id.widget_cal_36, R.id.widget_cal_37, R.id.widget_cal_38, R.id.widget_cal_39,
        R.id.widget_cal_40, R.id.widget_cal_41,
    )
    private val compactEventIds = intArrayOf(R.id.widget_event_0, R.id.widget_event_1)
    private val simpleEventIds = intArrayOf(
        R.id.widget_event_0,
        R.id.widget_event_1,
        R.id.widget_event_2,
    )
    private val fullRowIds = intArrayOf(
        R.id.widget_event_row_0,
        R.id.widget_event_row_1,
        R.id.widget_event_row_2,
    )
    private val fullDateIds = intArrayOf(
        R.id.widget_event_date_0,
        R.id.widget_event_date_1,
        R.id.widget_event_date_2,
    )
    private val fullTitleIds = intArrayOf(
        R.id.widget_event_title_0,
        R.id.widget_event_title_1,
        R.id.widget_event_title_2,
    )
    private val fullMetaIds = intArrayOf(
        R.id.widget_event_meta_0,
        R.id.widget_event_meta_1,
        R.id.widget_event_meta_2,
    )
    private val fullCountdownIds = intArrayOf(
        R.id.widget_event_countdown_0,
        R.id.widget_event_countdown_1,
        R.id.widget_event_countdown_2,
    )

    fun renderCompact(
        context: Context,
        views: RemoteViews,
        model: WidgetUiModel,
        widgetId: Int,
    ) {
        views.setTextViewText(R.id.widget_clock, model.clock)
        views.setTextViewText(R.id.widget_weekday, model.weekday)
        views.setTextViewText(R.id.widget_solar_day, model.solarDay)
        views.setTextViewText(R.id.widget_solar_month, model.solarMonthLabel)
        views.setTextViewText(R.id.widget_solar_year, model.solarYearLabel)
        views.setTextViewText(R.id.widget_lunar_day, model.lunarDay)
        views.setTextViewText(R.id.widget_lunar_month, model.lunarMonthLabel)
        views.setTextViewText(R.id.widget_lunar_year, model.lunarYearLabel)
        bindSimpleEvents(context, views, model, widgetId, model.events.take(2), compactEventIds)
        bindRootAndDay(context, views, model, widgetId, eventLimit = 2)
    }

    fun renderA4x2(
        context: Context,
        views: RemoteViews,
        model: WidgetUiModel,
        widgetId: Int,
        showLunarInCells: Boolean,
    ) {
        views.setTextViewText(R.id.widget_clock, model.clock)
        views.setTextViewText(R.id.widget_weekday, model.weekday)
        views.setTextViewText(R.id.widget_solar_day, model.solarDay)
        views.setTextViewText(R.id.widget_solar_month, model.solarMonthLabel)
        views.setTextViewText(R.id.widget_solar_year, model.solarYearLabel)
        views.setTextViewText(R.id.widget_lunar_day, model.lunarDay)
        views.setTextViewText(R.id.widget_lunar_month, model.lunarMonthLabel)
        views.setTextViewText(R.id.widget_lunar_year, model.lunarYearLabel)
        views.setTextViewText(R.id.widget_day_can_chi, model.dayCanChi)
        views.setTextViewText(R.id.widget_month_can_chi, model.monthCanChi)
        views.setTextViewText(R.id.widget_solar_term_line, model.solarTermLine)
        bindCalendar(context, views, model, widgetId, showLunarInCells)
        bindSimpleEvents(context, views, model, widgetId, model.events.take(3), simpleEventIds)
        bindRootAndDay(context, views, model, widgetId, eventLimit = 3)
        bindCanChiPanel(context, views, model, widgetId)
    }

    fun renderB4x2(
        context: Context,
        views: RemoteViews,
        model: WidgetUiModel,
        widgetId: Int,
        showLunarInCells: Boolean,
    ) {
        views.setTextViewText(R.id.widget_clock, model.clock)
        views.setTextViewText(R.id.widget_weekday, model.weekday)
        views.setTextViewText(R.id.widget_solar_date, model.solarFull)
        views.setTextViewText(R.id.widget_lunar_date, model.lunarDateLine)
        views.setTextViewText(R.id.widget_can_chi_line, model.canChiLine)
        views.setTextViewText(R.id.widget_solar_term_line, model.solarTermLine)
        bindCalendar(context, views, model, widgetId, showLunarInCells)
        bindSimpleEvents(context, views, model, widgetId, model.events.take(3), simpleEventIds)
        bindRootAndDay(context, views, model, widgetId, eventLimit = 3)
        bindCanChiPanel(context, views, model, widgetId)
    }

    fun renderFull(
        context: Context,
        views: RemoteViews,
        model: WidgetUiModel,
        widgetId: Int,
    ) {
        views.setTextViewText(R.id.widget_clock, model.clock)
        views.setTextViewText(R.id.widget_weekday, model.weekday)
        views.setTextViewText(R.id.widget_solar_date, model.solarFull)
        views.setTextViewText(R.id.widget_lunar_date, model.lunarDateLine)
        views.setTextViewText(R.id.widget_day_can_chi, model.dayCanChi)
        views.setTextViewText(R.id.widget_month_can_chi, model.monthCanChi)
        views.setTextViewText(R.id.widget_year_can_chi, model.yearCanChi)
        views.setTextViewText(R.id.widget_solar_term_line, model.solarTermLine)
        bindCalendar(context, views, model, widgetId, showLunarInCells = true)
        bindFullEvents(context, views, model, widgetId)
        bindRootAndDay(context, views, model, widgetId, eventLimit = 3)
        bindCanChiPanel(context, views, model, widgetId)
    }

    private fun bindCanChiPanel(
        context: Context,
        views: RemoteViews,
        model: WidgetUiModel,
        widgetId: Int,
    ) {
        views.setOnClickPendingIntent(
            R.id.widget_can_chi_panel,
            WidgetIntents.day(context, widgetId, model.today),
        )
        views.setContentDescription(
            R.id.widget_can_chi_panel,
            "Can Chi và tiết khí, mở chi tiết ngày ${model.solarFull}",
        )
    }

    private fun bindRootAndDay(
        context: Context,
        views: RemoteViews,
        model: WidgetUiModel,
        widgetId: Int,
        eventLimit: Int,
    ) {
        views.setOnClickPendingIntent(R.id.widget_root, WidgetIntents.calendar(context, widgetId))
        views.setContentDescription(R.id.widget_root, rootDescription(model, eventLimit))
        views.setOnClickPendingIntent(R.id.widget_day_panel, WidgetIntents.day(context, widgetId, model.today))
        views.setContentDescription(R.id.widget_day_panel, "Xem chi tiết ngày ${model.solarFull}")
    }

    private fun bindSimpleEvents(
        context: Context,
        views: RemoteViews,
        model: WidgetUiModel,
        widgetId: Int,
        events: List<WidgetEventItem>,
        ids: IntArray,
    ) {
        ids.forEachIndexed { index, id ->
            val event = events.getOrNull(index)
            if (event == null) {
                views.setViewVisibility(id, View.GONE)
            } else {
                views.setViewVisibility(id, View.VISIBLE)
                views.setTextViewText(id, "${event.dateLabel}  ${event.title}")
                views.setContentDescription(id, eventDescription(event))
                views.setOnClickPendingIntent(id, WidgetIntents.event(context, widgetId, index, event))
            }
        }
        views.setViewVisibility(
            R.id.widget_event_empty,
            if (model.events.isEmpty()) View.VISIBLE else View.GONE,
        )
    }

    private fun bindFullEvents(
        context: Context,
        views: RemoteViews,
        model: WidgetUiModel,
        widgetId: Int,
    ) {
        val events = model.events.take(3)
        fullRowIds.forEachIndexed { index, rowId ->
            val event = events.getOrNull(index)
            if (event == null) {
                views.setViewVisibility(rowId, View.GONE)
            } else {
                views.setViewVisibility(rowId, View.VISIBLE)
                views.setTextViewText(fullDateIds[index], event.dateLabel)
                views.setTextViewText(fullTitleIds[index], event.title)
                views.setTextViewText(fullMetaIds[index], event.category.label)
                views.setTextViewText(fullCountdownIds[index], event.countdownLabel)
                views.setContentDescription(rowId, eventDescription(event))
                views.setOnClickPendingIntent(rowId, WidgetIntents.event(context, widgetId, index, event))
            }
        }
        views.setViewVisibility(
            R.id.widget_event_empty,
            if (events.isEmpty()) View.VISIBLE else View.GONE,
        )
    }

    private fun bindCalendar(
        context: Context,
        views: RemoteViews,
        model: WidgetUiModel,
        widgetId: Int,
        showLunarInCells: Boolean,
    ) {
        val grid = model.monthGrid
        views.setTextViewText(R.id.widget_month_title, grid.title)
        calendarRows.forEachIndexed { rowIndex, rowId ->
            val week = grid.weeks.getOrNull(rowIndex)
            if (week == null) {
                views.setViewVisibility(rowId, View.GONE)
            } else {
                views.setViewVisibility(rowId, View.VISIBLE)
                week.forEachIndexed { columnIndex, cell ->
                    bindCalendarCell(context, views, calendarCells[rowIndex * 7 + columnIndex], cell, showLunarInCells)
                }
            }
        }
        views.setOnClickPendingIntent(
            R.id.widget_calendar_panel,
            WidgetIntents.month(context, widgetId, YearMonth.from(model.today)),
        )
        views.setContentDescription(
            R.id.widget_calendar_panel,
            "Lịch tháng ${grid.month.monthValue}/${grid.month.year}, mở danh sách lễ và giỗ",
        )
    }

    private fun bindCalendarCell(
        context: Context,
        views: RemoteViews,
        cellId: Int,
        cell: WidgetMonthCell,
        showLunarInCells: Boolean,
    ) {
        val solarColor = when {
            cell.isToday -> context.getColor(R.color.widget_today_text)
            cell.inCurrentMonth -> context.getColor(R.color.widget_on_surface)
            else -> context.getColor(R.color.widget_meta)
        }
        val lunarColor = if (cell.isToday) {
            context.getColor(R.color.widget_today_text)
        } else {
            context.getColor(R.color.widget_meta)
        }
        views.setInt(cellId, "setTextColor", solarColor)
        views.setTextViewText(
            cellId,
            if (showLunarInCells) cellTextWithLunar(cell, lunarColor) else cell.solarDay.toString(),
        )
        views.setInt(
            cellId,
            "setBackgroundResource",
            if (cell.isToday) R.drawable.widget_calendar_today else android.R.color.transparent,
        )
        views.setContentDescription(cellId, cellDescription(cell))
    }

    private fun cellTextWithLunar(cell: WidgetMonthCell, lunarColor: Int): CharSequence {
        val text = SpannableStringBuilder()
        text.append(cell.solarDay.toString())
        text.append('\n')
        val start = text.length
        text.append(cell.lunarDay.toString())
        text.setSpan(RelativeSizeSpan(0.72f), start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        text.setSpan(ForegroundColorSpan(lunarColor), start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return text
    }

    private fun cellDescription(cell: WidgetMonthCell): String {
        val prefix = if (cell.isToday) "Hôm nay, " else ""
        return "$prefix${cell.date.dayOfMonth}/${cell.date.monthValue}, âm lịch ${cell.lunarDay}"
    }

    private fun eventDescription(event: WidgetEventItem): String =
        "${event.title}, ${event.dateLabel}, ${event.category.label}, ${event.countdownLabel}"

    private fun rootDescription(model: WidgetUiModel, eventLimit: Int): String {
        val summary = model.events.take(eventLimit).joinToString("; ") { "${it.title}, ${it.dateLabel}" }
        val eventsText = if (summary.isEmpty()) "Chưa có sự kiện sắp tới" else "Sự kiện sắp tới: $summary"
        return "${model.weekday}, ngày ${model.solarFull}. ${model.lunarDateLine}. " +
            "${model.canChiLine}. ${model.solarTermLine}. $eventsText"
    }
}
