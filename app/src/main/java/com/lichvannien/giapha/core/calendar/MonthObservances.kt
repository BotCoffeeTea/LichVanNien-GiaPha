package com.lichvannien.giapha.core.calendar

import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import java.time.LocalDate
import java.time.YearMonth

enum class ObservanceKind(val label: String) {
    HOLIDAY("Ngày lễ"),
    EVENT("Sự kiện"),
    GI("Ngày giỗ"),
}

data class ObservanceItem(
    val title: String,
    val kind: ObservanceKind,
    val reminder: String? = null,
)

data class ObservanceDay(
    val date: LocalDate,
    val weekday: String,
    val lunarDay: Int,
    val lunarMonth: Int,
    val lunarLeap: Boolean,
    val dayCanChi: String,
    val items: List<ObservanceItem>,
)

data class MonthObservances(
    val month: YearMonth,
    val days: List<ObservanceDay>,
    val holidayCount: Int,
    val eventCount: Int,
    val giCount: Int,
) {
    val isEmpty: Boolean get() = days.isEmpty()
}

/** A lunar anniversary from Sổ Giỗ observed once a year on its lunar day and month. */
data class AnniversaryEntry(
    val title: String,
    val lunarDay: Int,
    val lunarMonth: Int,
    /** The Sự kiện id its reminder creates, so the list does not repeat a giỗ that already has one. */
    val reminderEventId: String? = null,
)

data class UpcomingAnniversary(
    val title: String,
    val date: LocalDate,
)

/** Builds the grouped monthly list of holidays, app events and Sổ Giỗ anniversaries. */
object MonthObservancesBuilder {
    fun build(
        month: YearMonth,
        holidays: Map<LocalDate, List<Holiday>>,
        events: List<Event>,
        anniversaries: List<AnniversaryEntry> = emptyList(),
        giReminderHour: String? = null,
    ): MonthObservances {
        val itemsByDate = sortedMapOf<LocalDate, MutableList<ObservanceItem>>()

        holidays.forEach { (date, list) ->
            if (YearMonth.from(date) != month) return@forEach
            list.forEach { holiday ->
                itemsByDate.getOrPut(date) { mutableListOf() }
                    .add(ObservanceItem(holiday.name, ObservanceKind.HOLIDAY))
            }
        }

        val enabledEvents = events.filter { it.enabled }
        val memorialKeysByDate = mutableMapOf<LocalDate, MutableSet<String>>()
        val reminderIdsByDate = mutableMapOf<LocalDate, MutableSet<String>>()
        if (enabledEvents.isNotEmpty()) {
            (1..month.lengthOfMonth()).forEach { day ->
                val date = LocalDate.of(month.year, month.monthValue, day)
                enabledEvents.forEach { event ->
                    if (EventSchedule.occursOn(event, date)) {
                        val kind = if (event.kind == EventKind.MEMORIAL) ObservanceKind.GI else ObservanceKind.EVENT
                        itemsByDate.getOrPut(date) { mutableListOf() }
                            .add(ObservanceItem(event.title, kind, event.reminderLabel))
                        reminderIdsByDate.getOrPut(date) { mutableSetOf() }.add(event.id)
                        if (event.kind == EventKind.MEMORIAL) {
                            memorialKeysByDate.getOrPut(date) { mutableSetOf() }.add(GiTitle.key(event.title))
                        }
                    }
                }
            }
        }

        val reminder = giReminderHour?.trim()?.takeIf { it.isNotBlank() }?.let { "Nhắc lúc $it" }
        anniversariesByDate(month, anniversaries).forEach { (date, list) ->
            val eventKeys = memorialKeysByDate[date].orEmpty()
            val eventIds = reminderIdsByDate[date].orEmpty()
            val entries = list.filterNot { entry ->
                GiTitle.key(entry.title) in eventKeys ||
                    entry.reminderEventId?.let { it in eventIds } == true
            }
            entries.forEach { entry ->
                itemsByDate.getOrPut(date) { mutableListOf() }
                    .add(
                        ObservanceItem(
                            title = entry.title.trim().ifBlank { "Ngày giỗ" },
                            kind = ObservanceKind.GI,
                            reminder = reminder,
                        ),
                    )
            }
        }

        val days = itemsByDate.map { (date, items) ->
            val lunar = LunarCalendar.solarToLunar(date)
            ObservanceDay(
                date = date,
                weekday = CalendarFormat.weekday(date),
                lunarDay = lunar.day,
                lunarMonth = lunar.month,
                lunarLeap = lunar.isLeapMonth,
                dayCanChi = LunarCalendar.dayCanChi(date),
                items = items.sortedWith(compareBy({ it.kind.ordinal }, { it.title })),
            )
        }
        return MonthObservances(
            month = month,
            days = days,
            holidayCount = days.sumOf { day -> day.items.count { it.kind == ObservanceKind.HOLIDAY } },
            eventCount = days.sumOf { day -> day.items.count { it.kind == ObservanceKind.EVENT } },
            giCount = days.sumOf { day -> day.items.count { it.kind == ObservanceKind.GI } },
        )
    }

    /** Next occurrence of each anniversary from [from] onward, sorted by date. */
    fun upcomingAnniversaries(
        entries: List<AnniversaryEntry>,
        from: LocalDate,
        events: List<Event> = emptyList(),
    ): List<UpcomingAnniversary> {
        val reminderDatesById = events
            .filter { it.enabled }
            .mapNotNull { event -> EventSchedule.nextOccurrence(event, from)?.let { date -> event.id to date } }
            .toMap()
        val memorialOccurrences = events
            .filter { it.enabled && it.kind == EventKind.MEMORIAL }
            .mapNotNull { event ->
                EventSchedule.nextOccurrence(event, from)?.let { date -> date to GiTitle.key(event.title) }
            }
            .toSet()
        if (entries.isEmpty()) return emptyList()
        val firstLunarYear = LunarCalendar.solarToLunar(from).year
        val years = firstLunarYear..(firstLunarYear + 2)
        return entries.mapNotNull { entry ->
            if (entry.lunarDay !in 1..30 || entry.lunarMonth !in 1..12) return@mapNotNull null
            val date = years.firstNotNullOfOrNull { year ->
                resolveAnnual(entry.lunarDay, entry.lunarMonth, year)?.takeIf { !it.isBefore(from) }
            } ?: return@mapNotNull null
            if ((date to GiTitle.key(entry.title)) in memorialOccurrences) return@mapNotNull null
            if (entry.reminderEventId?.let { reminderDatesById[it] == date } == true) return@mapNotNull null
            UpcomingAnniversary(entry.title.trim().ifBlank { "Ngày giỗ" }, date)
        }.sortedWith(compareBy({ it.date }, { it.title }))
    }

    private fun anniversariesByDate(
        month: YearMonth,
        entries: List<AnniversaryEntry>,
    ): Map<LocalDate, List<AnniversaryEntry>> {
        if (entries.isEmpty()) return emptyMap()
        val firstLunarYear = LunarCalendar.solarToLunar(month.atDay(1)).year
        val lastLunarYear = LunarCalendar.solarToLunar(month.atEndOfMonth()).year
        val years = (minOf(firstLunarYear, lastLunarYear) - 1)..(maxOf(firstLunarYear, lastLunarYear) + 1)
        val result = linkedMapOf<LocalDate, MutableList<AnniversaryEntry>>()
        entries.forEach { entry ->
            if (entry.lunarDay !in 1..30 || entry.lunarMonth !in 1..12) return@forEach
            val date = years.firstNotNullOfOrNull { year ->
                resolveAnnual(entry.lunarDay, entry.lunarMonth, year)
                    ?.takeIf { YearMonth.from(it) == month }
            } ?: return@forEach
            result.getOrPut(date) { mutableListOf() }.add(entry)
        }
        return result
    }

    private fun resolveAnnual(lunarDay: Int, lunarMonth: Int, lunarYear: Int): LocalDate? {
        val direct = runCatching {
            LunarCalendar.lunarToSolar(LunarDate(lunarYear, lunarMonth, lunarDay, false))
        }.getOrNull()
        if (direct != null) return direct
        if (lunarDay != 30) return null
        return runCatching {
            LunarCalendar.lunarToSolar(LunarDate(lunarYear, lunarMonth, 29, false))
        }.getOrNull()
    }
}
