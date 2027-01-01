package com.lichvannien.giapha.data

import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.RepeatRule

data class GiReminderBuildResult(
    val event: Event,
    val existed: Boolean,
)

/** Builds (or updates) the host Sự kiện entry that reminds the family of a member's giỗ. */
object GiReminderEventBuilder {
    private const val ID_PREFIX = "gi-reminder-"
    private const val BOOK_ID_PREFIX = "so-gio-"
    private const val FALLBACK_HOUR = 8
    private const val FALLBACK_MINUTE = 0
    private const val MAX_LEAD_DAYS = 365

    fun build(
        memberId: String,
        memberName: String,
        lunarDay: Int,
        lunarMonth: Int,
        reminderHour: String,
        existingEvents: List<Event>,
        preferredLunarYear: Int,
        leadDays: Int = 0,
    ): GiReminderBuildResult? = buildReminder(
        stableId = "$ID_PREFIX$memberId",
        name = memberName.trim().replace(Regex("\\s+"), " "),
        lunarDay = lunarDay,
        lunarMonth = lunarMonth,
        reminderHour = reminderHour,
        existingEvents = existingEvents,
        preferredLunarYear = preferredLunarYear,
        leadDays = leadDays,
    )

    /**
     * Builds (or updates) the annual lunar reminder of one Sổ Giỗ entry, reminded on its own
     * day/month; it only creates or updates the host Sự kiện and never writes the Sổ Giỗ data.
     */
    fun buildForBook(
        entryId: String,
        entryTitle: String,
        ancestorName: String?,
        lunarDay: Int,
        lunarMonth: Int,
        reminderHour: String,
        existingEvents: List<Event>,
        preferredLunarYear: Int,
    ): GiReminderBuildResult? {
        if (entryId.isBlank()) return null
        return buildReminder(
            stableId = bookReminderEventId(entryId),
            name = bookDisplayName(entryTitle, ancestorName),
            lunarDay = lunarDay,
            lunarMonth = lunarMonth,
            reminderHour = reminderHour,
            existingEvents = existingEvents,
            preferredLunarYear = preferredLunarYear,
            leadDays = null,
        )
    }

    /** The Sự kiện id that a Sổ Giỗ entry's "Tạo nhắc" creates or updates; the calendar uses it to avoid repeating a giỗ. */
    fun bookReminderEventId(entryId: String): String = "$ID_PREFIX$BOOK_ID_PREFIX${entryId.trim()}"

    /** The Sổ Giỗ name after "Giỗ": the honour name when recorded, else the book title without its own giỗ words. */
    fun bookDisplayName(entryTitle: String, ancestorName: String?): String {
        val source = ancestorName?.trim()?.takeIf { it.isNotEmpty() } ?: entryTitle
        val flattened = source.trim().replace(Regex("\\s+"), " ")
        return stripMemorialPrefix(flattened).ifEmpty { flattened }
    }

    private fun buildReminder(
        stableId: String,
        name: String,
        lunarDay: Int,
        lunarMonth: Int,
        reminderHour: String,
        existingEvents: List<Event>,
        preferredLunarYear: Int,
        /** Chosen lead; null keeps the existing event's lead, defaulting to đúng ngày when there is none. */
        leadDays: Int?,
    ): GiReminderBuildResult? {
        if (name.isEmpty()) return null
        if (lunarDay !in 1..30 || lunarMonth !in 1..12) return null

        val title = "Giỗ $name"
        val existing = existingEvents.firstOrNull { it.id == stableId }
            ?: existingEvents.firstOrNull {
                it.calendarType == CalendarType.LUNAR &&
                    it.title.trim().equals(title, ignoreCase = true)
            }
            ?: existingEvents.firstOrNull { it.title.trim().equals(title, ignoreCase = true) }

        val (hour, minute) = parseReminderTime(reminderHour)
        val lunarYear = validLunarYear(lunarDay, lunarMonth, preferredLunarYear)
        val resolvedLeadDays = leadDays ?: existing?.leadDays ?: 0
        val event = Event(
            id = existing?.id ?: stableId,
            title = title,
            note = existing?.note ?: "",
            kind = EventKind.MEMORIAL,
            calendarType = CalendarType.LUNAR,
            solarDate = null,
            lunarDate = LunarDate(lunarYear, lunarMonth, lunarDay, false),
            repeatRule = RepeatRule.ANNUAL,
            leadDays = resolvedLeadDays.coerceIn(0, MAX_LEAD_DAYS),
            reminderHour = hour,
            reminderMinute = minute,
            enabled = true,
        )
        return GiReminderBuildResult(event = event, existed = existing != null)
    }

    fun parseReminderTime(raw: String): Pair<Int, Int> {
        val parts = raw.trim().split(":")
        val hour = parts.getOrNull(0)?.toIntOrNull()
        val minute = parts.getOrNull(1)?.toIntOrNull() ?: 0
        if (hour == null || hour !in 0..23 || minute !in 0..59) return FALLBACK_HOUR to FALLBACK_MINUTE
        return hour to minute
    }

    fun message(result: GiReminderBuildResult): String {
        val event = result.event
        val day = event.lunarDate?.day ?: 0
        val month = event.lunarDate?.month ?: 0
        val time = "%02d:%02d".format(event.reminderHour, event.reminderMinute)
        val whenText = if (event.leadDays > 0) "nhắc trước ${event.leadDays} ngày lúc $time" else "nhắc đúng ngày lúc $time"
        return if (result.existed) {
            "Nhắc giỗ \"${event.title}\" đã tồn tại trong tab Sự kiện; đã cập nhật ngày $day/$month Âm lịch, $whenText, không tạo trùng."
        } else {
            "Đã tạo nhắc giỗ \"${event.title}\" ($day/$month Âm lịch, $whenText) trong tab Sự kiện."
        }
    }

    /** Drops leading "Lễ giỗ", "Ngày giỗ", "Giỗ", "Lễ" or "Ngày" words so a book title is not prefixed twice. */
    private fun stripMemorialPrefix(value: String): String {
        var name = value.trim()
        val prefixes = listOf("lễ giỗ", "ngày giỗ", "giỗ", "lễ", "ngày")
        var stripped = true
        while (stripped && name.isNotEmpty()) {
            stripped = false
            for (prefix in prefixes) {
                if (!name.regionMatches(0, prefix, 0, prefix.length, ignoreCase = true)) continue
                val rest = name.substring(prefix.length)
                if (rest.isNotEmpty() && !rest.first().isWhitespace()) continue
                name = rest.trim()
                stripped = true
                break
            }
        }
        return name
    }

    private fun validLunarYear(lunarDay: Int, lunarMonth: Int, preferredYear: Int): Int {
        if (LunarCalendar.isValidLunarDate(lunarDay, lunarMonth, preferredYear)) return preferredYear
        for (offset in 1..60) {
            val candidate = preferredYear + offset
            if (LunarCalendar.isValidLunarDate(lunarDay, lunarMonth, candidate)) return candidate
        }
        return preferredYear
    }
}
