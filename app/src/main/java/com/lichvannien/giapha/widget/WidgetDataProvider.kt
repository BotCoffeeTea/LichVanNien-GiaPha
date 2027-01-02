package com.lichvannien.giapha.widget

import android.content.Context
import com.lichvannien.giapha.core.calendar.AnniversaryEntry
import com.lichvannien.giapha.core.calendar.DayInfoProvider
import com.lichvannien.giapha.core.widget.WidgetDataResolver
import com.lichvannien.giapha.core.widget.WidgetUiModel
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.GiReminderEventBuilder
import com.lichvannien.giapha.data.GioBookRepository
import java.time.Clock
import java.time.LocalDateTime

/** Loads the shared calendar, event and Sổ Giỗ data for every widget variant. */
class WidgetDataProvider(
    private val clock: Clock? = null,
    private val dayInfoProvider: DayInfoProvider = DayInfoProvider(),
) {
    fun load(context: Context): WidgetUiModel {
        val events = runCatching { EventRepository.readStored(context) }.getOrDefault(emptyList())
        val entries = runCatching { readAnniversaries(context) }.getOrDefault(emptyList())
        val now = clock?.let { LocalDateTime.now(it) } ?: LocalDateTime.now()
        return runCatching {
            WidgetDataResolver.build(now, events, entries, dayInfoProvider)
        }.getOrElse {
            WidgetDataResolver.build(now, emptyList(), emptyList(), dayInfoProvider)
        }
    }

    private fun readAnniversaries(context: Context): List<AnniversaryEntry> =
        GioBookRepository.read(context).items.map { item ->
            AnniversaryEntry(
                title = item.title,
                lunarDay = item.lunarDay,
                lunarMonth = item.lunarMonth,
                reminderEventId = GiReminderEventBuilder.bookReminderEventId(item.id),
            )
        }
}
