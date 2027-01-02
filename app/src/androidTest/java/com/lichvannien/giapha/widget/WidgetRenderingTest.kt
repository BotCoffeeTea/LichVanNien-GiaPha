package com.lichvannien.giapha.widget

import android.content.Context
import android.text.format.DateFormat
import android.view.View
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextClock
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lichvannien.giapha.R
import com.lichvannien.giapha.core.calendar.AnniversaryEntry
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.core.widget.WidgetDataResolver
import com.lichvannien.giapha.core.widget.WidgetUiModel
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.RepeatRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDateTime

@RunWith(AndroidJUnit4::class)
class WidgetRenderingTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private fun model(): WidgetUiModel {
        val events = listOf(
            Event(
                id = "personal-widget",
                title = "Sinh nhật An",
                calendarType = CalendarType.SOLAR,
                solarDate = java.time.LocalDate.of(1990, 2, 20),
                repeatRule = RepeatRule.ANNUAL,
            ),
            Event(
                id = "memorial-widget",
                title = "Giỗ Ông Nội",
                kind = EventKind.MEMORIAL,
                calendarType = CalendarType.LUNAR,
                lunarDate = LunarDate(2020, 1, 1),
                repeatRule = RepeatRule.ANNUAL,
            ),
        )
        return WidgetDataResolver.build(
            LocalDateTime.of(2026, 2, 17, 13, 12),
            events,
            listOf(AnniversaryEntry("Giỗ Bà Nội", lunarDay = 3, lunarMonth = 5)),
        )
    }

    private fun applyAll(views: RemoteViews): View =
        views.apply(context, FrameLayout(context))

    private fun assertLiveClock(view: View) {
        val clock = view.findViewById<TextClock>(R.id.widget_clock)
        assertNotNull(clock)
        assertEquals("HH:mm", clock.format12Hour.toString())
        assertEquals("HH:mm", clock.format24Hour.toString())
        if (clock.text.isNotEmpty()) {
            val now = System.currentTimeMillis()
            val allowed = setOf(now - 60_000, now, now + 60_000)
                .map { DateFormat.format("HH:mm", it).toString() }
                .toSet()
            assertTrue("clock '${clock.text}' should match $allowed", clock.text.toString() in allowed)
        }
    }

    @Test
    fun renderersApplyTextColoursBackgroundsVisibilityAndClicks() {
        val value = model()
        val compactViews = RemoteViews(context.packageName, R.layout.widget_lunar_compact)
        WidgetRenderers.renderCompact(context, compactViews, value, 7)
        val compact = applyAll(compactViews)
        assertLiveClock(compact)
        assertEquals("Thứ Ba", compact.findViewById<TextView>(R.id.widget_weekday).text.toString())
        assertEquals("17", compact.findViewById<TextView>(R.id.widget_solar_day).text.toString())
        assertEquals("01", compact.findViewById<TextView>(R.id.widget_lunar_day).text.toString())
        assertTrue(compact.findViewById<View>(R.id.widget_root).hasOnClickListeners())
        assertTrue(compact.findViewById<View>(R.id.widget_day_panel).hasOnClickListeners())
        assertTrue(compact.findViewById<View>(R.id.widget_event_0).hasOnClickListeners())
        assertTrue(compact.findViewById<View>(R.id.widget_root).contentDescription.toString().contains("Thứ Ba"))

        val fullViews = RemoteViews(context.packageName, R.layout.widget_lunar_full)
        WidgetRenderers.renderFull(context, fullViews, value, 11)
        val full = applyAll(fullViews)
        assertLiveClock(full)
        assertEquals("17/02/2026", full.findViewById<TextView>(R.id.widget_solar_date).text.toString())
        assertEquals(value.dayCanChi, full.findViewById<TextView>(R.id.widget_day_can_chi).text.toString())
        val firstCell = value.monthGrid.weeks.first().first()
        assertEquals(
            "${firstCell.solarDay}\n${firstCell.lunarDay}",
            full.findViewById<TextView>(R.id.widget_cal_0).text.toString(),
        )
        assertEquals(
            value.events.first().title,
            full.findViewById<TextView>(R.id.widget_event_title_0).text.toString(),
        )
        assertEquals(
            value.events.first().category.label,
            full.findViewById<TextView>(R.id.widget_event_meta_0).text.toString(),
        )
        assertEquals(
            value.events.first().countdownLabel,
            full.findViewById<TextView>(R.id.widget_event_countdown_0).text.toString(),
        )
        assertTrue(full.findViewById<View>(R.id.widget_event_row_0).hasOnClickListeners())
        assertTrue(full.findViewById<View>(R.id.widget_can_chi_panel).hasOnClickListeners())
        assertTrue(full.findViewById<View>(R.id.widget_calendar_panel).hasOnClickListeners())
    }

    @Test
    fun compactEmptyStateHidesEventRowsAndA4x2AdaptsLunarCellText() {
        val empty = model().copy(events = emptyList())
        val compactViews = RemoteViews(context.packageName, R.layout.widget_lunar_compact)
        WidgetRenderers.renderCompact(context, compactViews, empty, 8)
        val compact = applyAll(compactViews)
        assertEquals(View.GONE, compact.findViewById<View>(R.id.widget_event_0).visibility)
        assertEquals(View.VISIBLE, compact.findViewById<View>(R.id.widget_event_empty).visibility)

        val value = model()
        val firstCell = value.monthGrid.weeks.first().first()
        val compactA = RemoteViews(context.packageName, R.layout.widget_lunar_calendar)
        WidgetRenderers.renderA4x2(context, compactA, value, 9, showLunarInCells = false)
        val a = applyAll(compactA)
        assertEquals(
            firstCell.solarDay.toString(),
            a.findViewById<TextView>(R.id.widget_cal_0).text.toString(),
        )
        assertNotNull(a.findViewById<View>(R.id.widget_can_chi_panel))

        val compactB = RemoteViews(context.packageName, R.layout.widget_lunar_month)
        WidgetRenderers.renderB4x2(context, compactB, value, 10, showLunarInCells = true)
        val b = applyAll(compactB)
        assertEquals(
            "${firstCell.solarDay}\n${firstCell.lunarDay}",
            b.findViewById<TextView>(R.id.widget_cal_0).text.toString(),
        )
        assertNotNull(b.findViewById<View>(R.id.widget_can_chi_panel))
    }
}
