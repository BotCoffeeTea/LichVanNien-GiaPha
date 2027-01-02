package com.lichvannien.giapha.core.widget

import com.lichvannien.giapha.core.calendar.AnniversaryEntry
import com.lichvannien.giapha.core.calendar.DayInfoProvider
import com.lichvannien.giapha.core.calendar.HolidayOccurrence
import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.MonthObservancesBuilder
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private data class EventCandidate(
    val date: LocalDate,
    val priority: Int,
    val item: WidgetEventItem,
)

/** Single immutable model and resolver shared by every home-screen widget size. */
object WidgetDataResolver {
    private const val MAX_EVENTS = 3
    private const val UPCOMING_HOLIDAY_LIMIT = 24
    private val weekdayHeaders = listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN")

    fun build(
        now: LocalDateTime,
        events: List<Event>,
        anniversaries: List<AnniversaryEntry>,
        dayInfoProvider: DayInfoProvider = DayInfoProvider(),
    ): WidgetUiModel {
        val today = now.toLocalDate()
        val day = dayInfoProvider.dayInfo(today)
        val lunar = day.lunar
        val solarMonth = "%02d".format(today.monthValue)
        val solarFull = "%02d/%02d/%d".format(today.dayOfMonth, today.monthValue, today.year)
        val lunarMonthLabel = buildString {
            append("Tháng %02d".format(lunar.month))
            if (lunar.isLeapMonth) append(" nhuận")
        }
        val lunarYearLabel = LunarCalendar.yearCanChi(lunar.year)
        val lunarDateLine = buildString {
            append("%02d/%02d".format(lunar.day, lunar.month))
            if (lunar.isLeapMonth) append(" nhuận")
            append(" · ")
            append(lunarYearLabel)
        }
        return WidgetUiModel(
            today = today,
            clock = "%02d:%02d".format(now.hour, now.minute),
            weekday = day.weekday,
            solarDay = "%02d".format(today.dayOfMonth),
            solarMonthLabel = "Tháng $solarMonth",
            solarYearLabel = today.year.toString(),
            solarFull = solarFull,
            lunarDay = "%02d".format(lunar.day),
            lunarMonthLabel = lunarMonthLabel,
            lunarYearLabel = lunarYearLabel,
            lunarDateLine = "Âm lịch: $lunarDateLine",
            dayCanChi = "Ngày ${day.dayCanChi}",
            monthCanChi = "Tháng ${day.monthCanChi}",
            yearCanChi = "Năm ${day.yearCanChi}",
            canChiLine = "Ngày ${day.dayCanChi}, Tháng ${day.monthCanChi}",
            solarTerm = day.solarTerm,
            solarTermLine = "Tiết khí: ${day.solarTerm}",
            monthGrid = buildMonthGrid(today, YearMonth.from(today)),
            events = resolveEvents(today, events, anniversaries, dayInfoProvider),
        )
    }

    private fun resolveEvents(
        today: LocalDate,
        events: List<Event>,
        anniversaries: List<AnniversaryEntry>,
        dayInfoProvider: DayInfoProvider,
    ): List<WidgetEventItem> {
        val candidates = ArrayList<EventCandidate>()
        addHolidayCandidates(today, dayInfoProvider, candidates)
        addEventCandidates(today, events, candidates)
        addAnniversaryCandidates(today, events, anniversaries, candidates)
        return candidates
            .sortedWith(compareBy({ it.date }, { it.priority }, { it.item.title }))
            .map { it.item }
            .take(MAX_EVENTS)
    }

    private fun addHolidayCandidates(
        today: LocalDate,
        dayInfoProvider: DayInfoProvider,
        candidates: MutableList<EventCandidate>,
    ) {
        dayInfoProvider.upcomingHolidays(today, UPCOMING_HOLIDAY_LIMIT)
            .map { occurrence -> holidayCandidate(today, occurrence) }
            .filterNotNull()
            .forEach(candidates::add)
    }

    private fun holidayCandidate(today: LocalDate, occurrence: HolidayOccurrence): EventCandidate? {
        if (occurrence.holiday.name.isBlank() || occurrence.date.isBefore(today)) return null
        val item = WidgetEventItem(
            title = occurrence.holiday.name,
            date = occurrence.date,
            daysRemaining = ChronoUnit.DAYS.between(today, occurrence.date).toInt(),
            category = WidgetCategory.VIETNAM,
        )
        return EventCandidate(occurrence.date, priority = 1, item = item)
    }

    private fun addEventCandidates(
        today: LocalDate,
        events: List<Event>,
        candidates: MutableList<EventCandidate>,
    ) {
        events.filter { it.enabled }.forEach { event ->
            val next = EventSchedule.nextOccurrence(event, today) ?: return@forEach
            if (next.isBefore(today)) return@forEach
            val category = if (event.kind == EventKind.MEMORIAL) {
                WidgetCategory.FAMILY
            } else {
                WidgetCategory.PERSONAL
            }
            val item = WidgetEventItem(
                title = event.title.trim().ifBlank { "Sự kiện" },
                date = next,
                daysRemaining = ChronoUnit.DAYS.between(today, next).toInt(),
                category = category,
                eventId = event.id,
            )
            candidates.add(EventCandidate(next, priority = 0, item = item))
        }
    }

    private fun addAnniversaryCandidates(
        today: LocalDate,
        events: List<Event>,
        anniversaries: List<AnniversaryEntry>,
        candidates: MutableList<EventCandidate>,
    ) {
        MonthObservancesBuilder.upcomingAnniversaries(anniversaries, today, events)
            .forEach { anniversary ->
                if (anniversary.date.isBefore(today)) return@forEach
                val item = WidgetEventItem(
                    title = anniversary.title.trim().ifBlank { "Ngày giỗ" },
                    date = anniversary.date,
                    daysRemaining = ChronoUnit.DAYS.between(today, anniversary.date).toInt(),
                    category = WidgetCategory.FAMILY,
                )
                candidates.add(EventCandidate(anniversary.date, priority = 0, item = item))
            }
    }

    private fun buildMonthGrid(today: LocalDate, month: YearMonth): WidgetMonthGrid {
        val first = month.atDay(1)
        val last = month.atEndOfMonth()
        val gridStart = first.minusDays((first.dayOfWeek.value - 1).toLong())
        val gridEnd = last.plusDays((7 - last.dayOfWeek.value).toLong())
        val cells = ArrayList<WidgetMonthCell>()
        var date = gridStart
        while (!date.isAfter(gridEnd)) {
            cells.add(
                WidgetMonthCell(
                    date = date,
                    solarDay = date.dayOfMonth,
                    lunarDay = LunarCalendar.solarToLunar(date).day,
                    inCurrentMonth = YearMonth.from(date) == month,
                    isToday = date == today,
                ),
            )
            date = date.plusDays(1)
        }
        return WidgetMonthGrid(
            month = month,
            title = "THÁNG %02d/%d".format(month.monthValue, month.year),
            weekdays = weekdayHeaders,
            weeks = cells.chunked(7),
        )
    }
}
