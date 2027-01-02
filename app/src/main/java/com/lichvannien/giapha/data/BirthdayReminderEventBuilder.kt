package com.lichvannien.giapha.data

import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.RepeatRule
import java.time.LocalDate

data class BirthdayReminderBuildResult(
    val event: Event,
    val existed: Boolean,
)

/** Builds (or updates) the host Sự kiện entry that reminds the family of a member's birthday. */
object BirthdayReminderEventBuilder {
    private const val ID_PREFIX = "birthday-reminder-"
    const val DEFAULT_REMINDER_HOUR = 8
    const val DEFAULT_REMINDER_MINUTE = 0

    fun build(
        memberId: String,
        memberName: String,
        birthDay: Int,
        birthMonth: Int,
        preferredYear: Int,
        existingEvents: List<Event>,
    ): BirthdayReminderBuildResult? {
        val name = memberName.trim().replace(Regex("\\s+"), " ")
        if (name.isEmpty()) return null
        if (birthDay !in 1..31 || birthMonth !in 1..12) return null
        val solarDate = validSolarDate(birthDay, birthMonth, preferredYear) ?: return null

        val title = "Sinh nhật $name"
        val stableId = "$ID_PREFIX$memberId"
        val existing = existingEvents.firstOrNull { it.id == stableId }
            ?: existingEvents.firstOrNull {
                it.calendarType == CalendarType.SOLAR &&
                    it.title.trim().equals(title, ignoreCase = true)
            }
            ?: existingEvents.firstOrNull { it.title.trim().equals(title, ignoreCase = true) }

        val event = Event(
            id = existing?.id ?: stableId,
            title = title,
            note = existing?.note ?: "",
            kind = EventKind.PERSONAL,
            calendarType = CalendarType.SOLAR,
            solarDate = solarDate,
            lunarDate = null,
            repeatRule = RepeatRule.ANNUAL,
            leadDays = existing?.leadDays ?: 0,
            reminderHour = DEFAULT_REMINDER_HOUR,
            reminderMinute = DEFAULT_REMINDER_MINUTE,
            enabled = true,
        )
        return BirthdayReminderBuildResult(event = event, existed = existing != null)
    }

    fun message(result: BirthdayReminderBuildResult): String {
        val event = result.event
        val date = event.solarDate
        val day = date?.dayOfMonth ?: 0
        val month = date?.monthValue ?: 0
        val time = "%02d:%02d".format(event.reminderHour, event.reminderMinute)
        return if (result.existed) {
            "Nhắc sinh nhật \"${event.title}\" đã tồn tại trong tab Sự kiện; đã cập nhật ngày $day/$month và giờ nhắc $time, không tạo trùng."
        } else {
            "Đã tạo nhắc sinh nhật \"${event.title}\" ($day/$month hằng năm, nhắc lúc $time) trong tab Sự kiện."
        }
    }

    private fun validSolarDate(day: Int, month: Int, preferredYear: Int): LocalDate? {
        for (offset in 0..400) {
            val year = preferredYear + offset
            if (year !in 1..9999) continue
            val date = runCatching { LocalDate.of(year, month, day) }.getOrNull()
            if (date != null) return date
        }
        return null
    }
}
