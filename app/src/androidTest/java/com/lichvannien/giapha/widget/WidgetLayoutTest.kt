package com.lichvannien.giapha.widget

import android.content.Context
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextClock
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lichvannien.giapha.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WidgetLayoutTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun allWidgetLayoutsInflateThroughRemoteViews() {
        val layouts = listOf(
            R.layout.widget_lunar_compact,
            R.layout.widget_lunar_calendar,
            R.layout.widget_lunar_month,
            R.layout.widget_lunar_full,
        )
        layouts.forEach { layout ->
            val parent = FrameLayout(context)
            val inflated = RemoteViews(context.packageName, layout).apply(context, parent)
            val layoutName = context.resources.getResourceEntryName(layout)
            assertNotNull("Missing root in $layoutName", inflated.findViewById(R.id.widget_root))
            assertNotNull("Missing events panel in $layoutName", inflated.findViewById(R.id.widget_events_panel))
            val clock = inflated.findViewById<TextClock>(R.id.widget_clock)
            assertNotNull("Missing live TextClock in $layoutName", clock)
            assertEquals("HH:mm", clock.format12Hour.toString())
            assertEquals("HH:mm", clock.format24Hour.toString())
        }
    }

    @Test
    fun everyCalendarLayoutHasAllMonthRowsAndCells() {
        val calendarIds = intArrayOf(
            R.id.widget_cal_row_0, R.id.widget_cal_row_1, R.id.widget_cal_row_2,
            R.id.widget_cal_row_3, R.id.widget_cal_row_4, R.id.widget_cal_row_5,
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
        val layouts = listOf(
            R.layout.widget_lunar_calendar,
            R.layout.widget_lunar_month,
            R.layout.widget_lunar_full,
        )
        layouts.forEach { layout ->
            val parent = FrameLayout(context)
            val inflated = RemoteViews(context.packageName, layout).apply(context, parent)
            val layoutName = context.resources.getResourceEntryName(layout)
            calendarIds.forEach { id ->
                val name = context.resources.getResourceEntryName(id)
                assertNotNull("Missing $name in layout $layoutName", inflated.findViewById(id))
            }
        }
    }

    @Test
    fun fullLayoutHasCategorizedEventRowsAndTapTargets() {
        val parent = FrameLayout(context)
        val inflated = RemoteViews(context.packageName, R.layout.widget_lunar_full).apply(context, parent)
        val ids = intArrayOf(
            R.id.widget_day_panel,
            R.id.widget_can_chi_panel,
            R.id.widget_calendar_panel,
            R.id.widget_event_row_0, R.id.widget_event_row_1, R.id.widget_event_row_2,
            R.id.widget_event_date_0, R.id.widget_event_date_1, R.id.widget_event_date_2,
            R.id.widget_event_title_0, R.id.widget_event_title_1, R.id.widget_event_title_2,
            R.id.widget_event_meta_0, R.id.widget_event_meta_1, R.id.widget_event_meta_2,
            R.id.widget_event_countdown_0, R.id.widget_event_countdown_1, R.id.widget_event_countdown_2,
            R.id.widget_event_empty,
        )
        ids.forEach { id ->
            val name = context.resources.getResourceEntryName(id)
            assertNotNull("Missing $name in full widget", inflated.findViewById(id))
        }
    }
}
