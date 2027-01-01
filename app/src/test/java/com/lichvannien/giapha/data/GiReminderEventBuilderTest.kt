package com.lichvannien.giapha.data

import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.RepeatRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GiReminderEventBuilderTest {
    @Test
    fun build_createsAnnualLunarMemorialEventWithRequestedTime() {
        val result = GiReminderEventBuilder.build(
            memberId = "sp-1",
            memberName = "Nguyễn Văn Tổ",
            lunarDay = 12,
            lunarMonth = 8,
            reminderHour = "06:30",
            existingEvents = emptyList(),
            preferredLunarYear = 2026,
        )!!
        assertFalse(result.existed)
        val event = result.event
        assertEquals("gi-reminder-sp-1", event.id)
        assertEquals("Giỗ Nguyễn Văn Tổ", event.title)
        assertEquals(EventKind.MEMORIAL, event.kind)
        assertEquals(CalendarType.LUNAR, event.calendarType)
        assertEquals(RepeatRule.ANNUAL, event.repeatRule)
        assertNull(event.solarDate)
        assertEquals(12, event.lunarDate?.day)
        assertEquals(8, event.lunarDate?.month)
        assertEquals(2026, event.lunarDate?.year)
        assertEquals(6, event.reminderHour)
        assertEquals(30, event.reminderMinute)
        assertTrue(event.enabled)
    }

    @Test
    fun build_updatesExistingEventInsteadOfDuplicating() {
        val existing = Event(
            id = "manual-id",
            title = "Giỗ Bà Nội",
            note = "Ghi chú cũ",
            kind = EventKind.PERSONAL,
            calendarType = CalendarType.SOLAR,
            solarDate = LocalDate.of(2026, 1, 1),
            repeatRule = RepeatRule.NONE,
            leadDays = 2,
            reminderHour = 9,
            reminderMinute = 15,
            enabled = false,
        )
        val result = GiReminderEventBuilder.build(
            memberId = "sp-x",
            memberName = "Bà Nội",
            lunarDay = 15,
            lunarMonth = 3,
            reminderHour = "06:00",
            existingEvents = listOf(existing),
            preferredLunarYear = 2026,
            leadDays = 3,
        )!!
        assertTrue(result.existed)
        val event = result.event
        assertEquals("manual-id", event.id)
        assertEquals("Giỗ Bà Nội", event.title)
        assertEquals("Ghi chú cũ", event.note)
        assertEquals(EventKind.MEMORIAL, event.kind)
        assertEquals(CalendarType.LUNAR, event.calendarType)
        assertNull(event.solarDate)
        assertEquals(RepeatRule.ANNUAL, event.repeatRule)
        assertEquals(3, event.leadDays)
        assertEquals(15, event.lunarDate?.day)
        assertEquals(3, event.lunarDate?.month)
        assertEquals(6, event.reminderHour)
        assertEquals(0, event.reminderMinute)
        assertTrue(event.enabled)

        val second = GiReminderEventBuilder.build(
            memberId = "sp-1",
            memberName = "Nguyễn Văn Tổ",
            lunarDay = 12,
            lunarMonth = 8,
            reminderHour = "08:00",
            existingEvents = listOf(
                GiReminderEventBuilder.build(
                    memberId = "sp-1",
                    memberName = "Nguyễn Văn Tổ",
                    lunarDay = 12,
                    lunarMonth = 8,
                    reminderHour = "08:00",
                    existingEvents = emptyList(),
                    preferredLunarYear = 2026,
                )!!.event,
            ),
            preferredLunarYear = 2026,
        )
        assertTrue(second!!.existed)
        assertEquals("gi-reminder-sp-1", second.event.id)
    }

    @Test
    fun build_matchesStableIdWhenMemberNameChanged() {
        val old = Event(
            id = "gi-reminder-sp-1",
            title = "Giỗ Tên Cũ",
            calendarType = CalendarType.LUNAR,
            lunarDate = LunarDate(2025, 8, 12, false),
            repeatRule = RepeatRule.ANNUAL,
        )
        val result = GiReminderEventBuilder.build(
            memberId = "sp-1",
            memberName = "Tên Mới",
            lunarDay = 12,
            lunarMonth = 8,
            reminderHour = "06:00",
            existingEvents = listOf(old),
            preferredLunarYear = 2026,
        )
        assertTrue(result!!.existed)
        assertEquals("gi-reminder-sp-1", result.event.id)
        assertEquals("Giỗ Tên Mới", result.event.title)
    }

    @Test
    fun build_choosesValidAnchorYearForDay30InShortLunarMonth() {
        var shortMonth = 0
        var invalidYear = 0
        outer@ for (year in 2024..2030) {
            for (month in 1..12) {
                if (!LunarCalendar.isValidLunarDate(30, month, year)) {
                    shortMonth = month
                    invalidYear = year
                    break@outer
                }
            }
        }
        assertTrue(shortMonth in 1..12)
        val result = GiReminderEventBuilder.build(
            memberId = "sp-30",
            memberName = "Cụ Tổ",
            lunarDay = 30,
            lunarMonth = shortMonth,
            reminderHour = "06:00",
            existingEvents = emptyList(),
            preferredLunarYear = invalidYear,
        )
        assertNotNull(result)
        val lunar = result!!.event.lunarDate!!
        assertEquals(30, lunar.day)
        assertEquals(shortMonth, lunar.month)
        assertTrue(LunarCalendar.isValidLunarDate(lunar.day, lunar.month, lunar.year))
    }

    @Test
    fun build_rejectsMissingNameOrInvalidLunarDate() {
        assertNull(
            GiReminderEventBuilder.build(
                memberId = "sp-1", memberName = "   ", lunarDay = 1, lunarMonth = 1,
                reminderHour = "06:00", existingEvents = emptyList(), preferredLunarYear = 2026,
            ),
        )
        assertNull(
            GiReminderEventBuilder.build(
                memberId = "sp-1", memberName = "A", lunarDay = 0, lunarMonth = 1,
                reminderHour = "06:00", existingEvents = emptyList(), preferredLunarYear = 2026,
            ),
        )
        assertNull(
            GiReminderEventBuilder.build(
                memberId = "sp-1", memberName = "A", lunarDay = 1, lunarMonth = 13,
                reminderHour = "06:00", existingEvents = emptyList(), preferredLunarYear = 2026,
            ),
        )
    }

    @Test
    fun build_appliesChosenLeadDaysAndUpdatesExistingEvent() {
        val created = GiReminderEventBuilder.build(
            memberId = "sp-1", memberName = "Nguyễn Văn Tổ", lunarDay = 12, lunarMonth = 8,
            reminderHour = "06:30", existingEvents = emptyList(), preferredLunarYear = 2026,
            leadDays = 0,
        )!!
        assertEquals(0, created.event.leadDays)

        listOf(1, 3, 7).forEach { lead ->
            val updated = GiReminderEventBuilder.build(
                memberId = "sp-1", memberName = "Nguyễn Văn Tổ", lunarDay = 12, lunarMonth = 8,
                reminderHour = "06:30", existingEvents = listOf(created.event), preferredLunarYear = 2026,
                leadDays = lead,
            )!!
            assertTrue(updated.existed)
            assertEquals("gi-reminder-sp-1", updated.event.id)
            assertEquals(lead, updated.event.leadDays)
        }

        assertEquals(
            0,
            GiReminderEventBuilder.build(
                memberId = "sp-1", memberName = "Nguyễn Văn Tổ", lunarDay = 12, lunarMonth = 8,
                reminderHour = "06:30", existingEvents = emptyList(), preferredLunarYear = 2026,
                leadDays = -4,
            )!!.event.leadDays,
        )
        assertEquals(
            365,
            GiReminderEventBuilder.build(
                memberId = "sp-1", memberName = "Nguyễn Văn Tổ", lunarDay = 12, lunarMonth = 8,
                reminderHour = "06:30", existingEvents = emptyList(), preferredLunarYear = 2026,
                leadDays = 999,
            )!!.event.leadDays,
        )
    }

    @Test
    fun buildForBook_createsAnnualReminderOnTheEntrysLunarDay() {
        val result = GiReminderEventBuilder.buildForBook(
            entryId = "gt-1720",
            entryTitle = "Giỗ Ông Nội",
            ancestorName = null,
            lunarDay = 15,
            lunarMonth = 7,
            reminderHour = "06:00",
            existingEvents = emptyList(),
            preferredLunarYear = 2026,
        )!!
        assertFalse(result.existed)
        val event = result.event
        assertEquals("gi-reminder-so-gio-gt-1720", event.id)
        assertEquals("Giỗ Ông Nội", event.title)
        assertEquals(EventKind.MEMORIAL, event.kind)
        assertEquals(CalendarType.LUNAR, event.calendarType)
        assertEquals(RepeatRule.ANNUAL, event.repeatRule)
        assertEquals(0, event.leadDays)
        assertEquals(15, event.lunarDate?.day)
        assertEquals(7, event.lunarDate?.month)
        assertEquals(6, event.reminderHour)
        assertEquals(0, event.reminderMinute)
        assertTrue(event.enabled)
    }

    @Test
    fun bookReminderEventId_matchesTheEventCreatedForABookEntry() {
        val expected = "gi-reminder-so-gio-gt-1720"
        assertEquals(expected, GiReminderEventBuilder.bookReminderEventId("gt-1720"))
        assertEquals(expected, GiReminderEventBuilder.bookReminderEventId("  gt-1720  "))
        val created = GiReminderEventBuilder.buildForBook(
            entryId = "gt-1720",
            entryTitle = "Giỗ Ông Nội",
            ancestorName = null,
            lunarDay = 15,
            lunarMonth = 7,
            reminderHour = "06:00",
            existingEvents = emptyList(),
            preferredLunarYear = 2026,
        )!!
        assertEquals(expected, created.event.id)
    }

    @Test
    fun buildForBook_keepsTheExistingRemindersLeadDays() {
        val existing = Event(
            id = "gi-reminder-so-gio-gt-1720",
            title = "Giỗ Ông Nội",
            calendarType = CalendarType.LUNAR,
            lunarDate = LunarDate(2025, 7, 15, false),
            repeatRule = RepeatRule.ANNUAL,
            leadDays = 3,
        )
        val updated = GiReminderEventBuilder.buildForBook(
            entryId = "gt-1720",
            entryTitle = "Giỗ Ông Nội",
            ancestorName = null,
            lunarDay = 15,
            lunarMonth = 7,
            reminderHour = "06:00",
            existingEvents = listOf(existing),
            preferredLunarYear = 2026,
        )!!
        assertTrue(updated.existed)
        assertEquals("gi-reminder-so-gio-gt-1720", updated.event.id)
        assertEquals(3, updated.event.leadDays)
    }

    @Test
    fun buildForBook_usesHonourNameOnceAndUpdatesTheSameEvent() {
        val created = GiReminderEventBuilder.buildForBook(
            entryId = "gt-55",
            entryTitle = "Giỗ Cụ Tổ",
            ancestorName = "Hiển Tổ Nguyễn Văn Tổ",
            lunarDay = 12,
            lunarMonth = 8,
            reminderHour = "06:00",
            existingEvents = emptyList(),
            preferredLunarYear = 2026,
        )!!
        assertFalse(created.existed)
        assertEquals("Giỗ Hiển Tổ Nguyễn Văn Tổ", created.event.title)

        val again = GiReminderEventBuilder.buildForBook(
            entryId = "gt-55",
            entryTitle = "Giỗ Cụ Tổ",
            ancestorName = "Hiển Tổ Nguyễn Văn Tổ",
            lunarDay = 12,
            lunarMonth = 8,
            reminderHour = "06:00",
            existingEvents = listOf(created.event),
            preferredLunarYear = 2026,
        )!!
        assertTrue(again.existed)
        assertEquals("gi-reminder-so-gio-gt-55", again.event.id)
        assertEquals(created.event.title, again.event.title)
        assertTrue(GiReminderEventBuilder.message(again).contains("không tạo trùng"))
    }

    @Test
    fun buildForBook_rejectsBlankEntryIdOrInvalidLunarDate() {
        assertNull(
            GiReminderEventBuilder.buildForBook(
                entryId = "  ", entryTitle = "Giỗ Ông Nội", ancestorName = null,
                lunarDay = 1, lunarMonth = 1, reminderHour = "06:00",
                existingEvents = emptyList(), preferredLunarYear = 2026,
            ),
        )
        assertNull(
            GiReminderEventBuilder.buildForBook(
                entryId = "gt-1", entryTitle = "Giỗ Ông Nội", ancestorName = null,
                lunarDay = 31, lunarMonth = 1, reminderHour = "06:00",
                existingEvents = emptyList(), preferredLunarYear = 2026,
            ),
        )
    }

    @Test
    fun bookDisplayName_stripsTheMourningPrefixWithoutDoubling() {
        assertEquals("Ông Nội", GiReminderEventBuilder.bookDisplayName("Giỗ Ông Nội", null))
        assertEquals("ông nội", GiReminderEventBuilder.bookDisplayName("  giỗ   ông   nội  ", null))
        assertEquals("Cụ Tổ", GiReminderEventBuilder.bookDisplayName("Ngày Giỗ Cụ Tổ", null))
        assertEquals("họ Nguyễn", GiReminderEventBuilder.bookDisplayName("Lễ giỗ họ Nguyễn", null))
        assertEquals("Hiển Khảo Nguyễn Văn An", GiReminderEventBuilder.bookDisplayName("Giỗ Ông Nội", "Hiển Khảo Nguyễn Văn An"))
        assertEquals("Giỗ", GiReminderEventBuilder.bookDisplayName("Giỗ", null))
    }

    @Test
    fun parseReminderTime_handlesValidAndInvalidValues() {
        assertEquals(6 to 30, GiReminderEventBuilder.parseReminderTime("06:30"))
        assertEquals(23 to 59, GiReminderEventBuilder.parseReminderTime("23:59"))
        assertEquals(8 to 0, GiReminderEventBuilder.parseReminderTime("bad"))
        assertEquals(8 to 0, GiReminderEventBuilder.parseReminderTime("25:00"))
    }

    @Test
    fun message_reportsCreatedAndExistingClearly() {
        val created = GiReminderEventBuilder.build(
            memberId = "sp-1", memberName = "Nguyễn Văn Tổ", lunarDay = 12, lunarMonth = 8,
            reminderHour = "06:30", existingEvents = emptyList(), preferredLunarYear = 2026,
        )!!
        val createdMessage = GiReminderEventBuilder.message(created)
        assertTrue(createdMessage.contains("Đã tạo nhắc giỗ"))
        assertTrue(createdMessage.contains("Giỗ Nguyễn Văn Tổ"))
        assertTrue(createdMessage.contains("nhắc đúng ngày lúc 06:30"))

        val updated = GiReminderEventBuilder.build(
            memberId = "sp-1", memberName = "Nguyễn Văn Tổ", lunarDay = 12, lunarMonth = 8,
            reminderHour = "06:30", existingEvents = listOf(created.event), preferredLunarYear = 2026,
            leadDays = 7,
        )!!
        assertTrue(updated.existed)
        val updatedMessage = GiReminderEventBuilder.message(updated)
        assertTrue(updatedMessage.contains("đã tồn tại"))
        assertTrue(updatedMessage.contains("không tạo trùng"))
        assertTrue(updatedMessage.contains("nhắc trước 7 ngày lúc 06:30"))
    }
}
