package com.lichvannien.giapha.data

import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.RepeatRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class BirthdayReminderEventBuilderTest {
    @Test
    fun build_createsAnnualSolarPersonalEventWithDefaultTime() {
        val result = BirthdayReminderEventBuilder.build(
            memberId = "sp-5",
            memberName = "Nguyễn Văn Bình",
            birthDay = 12,
            birthMonth = 4,
            preferredYear = 1970,
            existingEvents = emptyList(),
        )!!
        assertFalse(result.existed)
        val event = result.event
        assertEquals("birthday-reminder-sp-5", event.id)
        assertEquals("Sinh nhật Nguyễn Văn Bình", event.title)
        assertEquals(EventKind.PERSONAL, event.kind)
        assertEquals(CalendarType.SOLAR, event.calendarType)
        assertNull(event.lunarDate)
        assertEquals(LocalDate.of(1970, 4, 12), event.solarDate)
        assertEquals(RepeatRule.ANNUAL, event.repeatRule)
        assertEquals(8, event.reminderHour)
        assertEquals(0, event.reminderMinute)
        assertTrue(event.enabled)
        assertTrue(event.leadDays == 0)
    }

    @Test
    fun build_updatesExistingEventInsteadOfDuplicating() {
        val existing = Event(
            id = "manual-birthday",
            title = "Sinh nhật Bình",
            note = "Ghi chú cũ",
            kind = EventKind.OTHER,
            calendarType = CalendarType.LUNAR,
            lunarDate = com.lichvannien.giapha.core.calendar.LunarDate(2025, 1, 1, false),
            repeatRule = RepeatRule.NONE,
            leadDays = 3,
            reminderHour = 19,
            reminderMinute = 30,
            enabled = false,
        )
        val result = BirthdayReminderEventBuilder.build(
            memberId = "sp-5",
            memberName = "Bình",
            birthDay = 2,
            birthMonth = 5,
            preferredYear = 1970,
            existingEvents = listOf(existing),
        )!!
        assertTrue(result.existed)
        val event = result.event
        assertEquals("manual-birthday", event.id)
        assertEquals("Sinh nhật Bình", event.title)
        assertEquals("Ghi chú cũ", event.note)
        assertEquals(EventKind.PERSONAL, event.kind)
        assertEquals(CalendarType.SOLAR, event.calendarType)
        assertNull(event.lunarDate)
        assertEquals(LocalDate.of(1970, 5, 2), event.solarDate)
        assertEquals(RepeatRule.ANNUAL, event.repeatRule)
        assertEquals(3, event.leadDays)
        assertEquals(8, event.reminderHour)
        assertEquals(0, event.reminderMinute)
        assertTrue(event.enabled)

        val created = BirthdayReminderEventBuilder.build(
            memberId = "sp-1",
            memberName = "An",
            birthDay = 1,
            birthMonth = 1,
            preferredYear = 1980,
            existingEvents = emptyList(),
        )!!
        val second = BirthdayReminderEventBuilder.build(
            memberId = "sp-1",
            memberName = "An",
            birthDay = 1,
            birthMonth = 1,
            preferredYear = 1980,
            existingEvents = listOf(created.event),
        )!!
        assertTrue(second.existed)
        assertEquals("birthday-reminder-sp-1", second.event.id)
    }

    @Test
    fun build_matchesStableIdWhenMemberNameChanged() {
        val old = Event(
            id = "birthday-reminder-sp-1",
            title = "Sinh nhật Tên Cũ",
            calendarType = CalendarType.SOLAR,
            solarDate = LocalDate.of(2000, 1, 1),
            repeatRule = RepeatRule.ANNUAL,
        )
        val result = BirthdayReminderEventBuilder.build(
            memberId = "sp-1",
            memberName = "Tên Mới",
            birthDay = 3,
            birthMonth = 7,
            preferredYear = 1990,
            existingEvents = listOf(old),
        )!!
        assertTrue(result.existed)
        assertEquals("birthday-reminder-sp-1", result.event.id)
        assertEquals("Sinh nhật Tên Mới", result.event.title)
        assertEquals(LocalDate.of(1990, 7, 3), result.event.solarDate)
    }

    @Test
    fun build_choosesValidLeapAnchorYearForFebruary29() {
        val result = BirthdayReminderEventBuilder.build(
            memberId = "sp-29",
            memberName = "Cụ Tổ",
            birthDay = 29,
            birthMonth = 2,
            preferredYear = 2025,
            existingEvents = emptyList(),
        )!!
        val date = result.event.solarDate!!
        assertEquals(2, date.monthValue)
        assertEquals(29, date.dayOfMonth)
        assertTrue(date.year > 2025)
        assertEquals(29, result.event.solarDate?.dayOfMonth)
    }

    @Test
    fun build_rejectsMissingNameOrInvalidBirthDate() {
        assertNull(
            BirthdayReminderEventBuilder.build(
                "sp-1", "   ", 1, 1, 1990, emptyList(),
            ),
        )
        assertNull(
            BirthdayReminderEventBuilder.build(
                "sp-1", "A", 0, 1, 1990, emptyList(),
            ),
        )
        assertNull(
            BirthdayReminderEventBuilder.build(
                "sp-1", "A", 1, 13, 1990, emptyList(),
            ),
        )
        assertNull(
            BirthdayReminderEventBuilder.build(
                "sp-1", "A", 31, 4, 1990, emptyList(),
            ),
        )
    }

    @Test
    fun message_reportsCreatedAndExistingClearly() {
        val created = BirthdayReminderEventBuilder.build(
            memberId = "sp-5",
            memberName = "Nguyễn Văn Bình",
            birthDay = 12,
            birthMonth = 4,
            preferredYear = 1970,
            existingEvents = emptyList(),
        )!!
        val createdMessage = BirthdayReminderEventBuilder.message(created)
        assertTrue(createdMessage.contains("Đã tạo nhắc sinh nhật"))
        assertTrue(createdMessage.contains("Sinh nhật Nguyễn Văn Bình"))
        assertTrue(createdMessage.contains("12/4"))

        val updated = BirthdayReminderEventBuilder.build(
            memberId = "sp-5",
            memberName = "Nguyễn Văn Bình",
            birthDay = 12,
            birthMonth = 4,
            preferredYear = 1970,
            existingEvents = listOf(created.event),
        )!!
        assertTrue(updated.existed)
        val updatedMessage = BirthdayReminderEventBuilder.message(updated)
        assertTrue(updatedMessage.contains("đã tồn tại"))
        assertTrue(updatedMessage.contains("không tạo trùng"))
    }
}
