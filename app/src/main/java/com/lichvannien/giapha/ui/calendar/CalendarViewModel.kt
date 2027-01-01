package com.lichvannien.giapha.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichvannien.giapha.core.calendar.AnniversaryEntry
import com.lichvannien.giapha.core.calendar.DayInfo
import com.lichvannien.giapha.core.calendar.DayInfoProvider
import com.lichvannien.giapha.core.calendar.Holiday
import com.lichvannien.giapha.core.calendar.MonthObservances
import com.lichvannien.giapha.core.calendar.MonthObservancesBuilder
import com.lichvannien.giapha.core.calendar.UpcomingAnniversary
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.EventRepository
import com.lichvannien.giapha.data.GiReminderEventBuilder
import com.lichvannien.giapha.data.GioBookData
import com.lichvannien.giapha.data.GioBookRepository
import com.lichvannien.giapha.data.model.Event
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

data class UpcomingEvent(val event: Event, val date: LocalDate)

class CalendarViewModel(
    private val dayInfoProvider: DayInfoProvider,
    private val eventRepository: EventRepository,
    private val gioBookRepository: GioBookRepository,
) : ViewModel() {
    val events: StateFlow<List<Event>> = eventRepository.events
    val gioBook: StateFlow<GioBookData> = gioBookRepository.data

    init {
        viewModelScope.launch { gioBookRepository.refresh() }
    }

    fun dayInfo(date: LocalDate): DayInfo = dayInfoProvider.dayInfo(date)

    fun holidaysForMonth(month: YearMonth): Map<LocalDate, List<Holiday>> =
        dayInfoProvider.holidaysInMonth(month.year, month.monthValue)

    fun upcomingEvents(limit: Int = 4, from: LocalDate = LocalDate.now()): List<UpcomingEvent> =
        eventRepository.events.value
            .filter { it.enabled }
            .mapNotNull { event ->
                EventSchedule.nextOccurrence(event, from)?.let { UpcomingEvent(event, it) }
            }
            .sortedBy { it.date }
            .take(limit)

    fun upcomingHolidays(from: LocalDate = LocalDate.now(), limit: Int = 3) =
        dayInfoProvider.upcomingHolidays(from, limit)

    fun eventDatesInMonth(month: YearMonth): Set<LocalDate> {
        val enabled = eventRepository.events.value.filter { it.enabled }
        if (enabled.isEmpty()) return emptySet()
        return (1..month.lengthOfMonth()).map { day ->
            LocalDate.of(month.year, month.monthValue, day)
        }.filterTo(mutableSetOf()) { date ->
            enabled.any { EventSchedule.occursOn(it, date) }
        }
    }

    fun observancesForMonth(month: YearMonth): MonthObservances {
        val gio = gioBookRepository.data.value
        return MonthObservancesBuilder.build(
            month = month,
            holidays = dayInfoProvider.holidaysInMonth(month.year, month.monthValue),
            events = eventRepository.events.value,
            anniversaries = gioEntries(),
            giReminderHour = gio.reminderHour,
        )
    }

    fun upcomingAnniversaries(from: LocalDate = LocalDate.now()): List<UpcomingAnniversary> =
        MonthObservancesBuilder.upcomingAnniversaries(
            entries = gioEntries(),
            from = from,
            events = eventRepository.events.value,
        )

    private fun gioEntries(): List<AnniversaryEntry> =
        gioBookRepository.data.value.items.map {
            AnniversaryEntry(
                title = it.title,
                lunarDay = it.lunarDay,
                lunarMonth = it.lunarMonth,
                reminderEventId = GiReminderEventBuilder.bookReminderEventId(it.id),
            )
        }

    fun refresh() {
        viewModelScope.launch {
            eventRepository.refresh()
            gioBookRepository.refresh()
        }
    }
}
