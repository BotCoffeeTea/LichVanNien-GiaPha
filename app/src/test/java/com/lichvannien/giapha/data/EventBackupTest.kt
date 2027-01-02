package com.lichvannien.giapha.data

import com.lichvannien.giapha.data.model.Event
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.StringReader
import java.time.LocalDate

class EventBackupTest {
    private fun event(id: String, title: String, enabled: Boolean = true) = Event(
        id = id,
        title = title,
        solarDate = LocalDate.of(2026, 1, 1),
        enabled = enabled,
    )

    @Test
    fun merge_addsUpdatesAndSkipsDuplicateIds() {
        val existing = listOf(event("a", "A"), event("b", "B"))
        val incoming = listOf(
            event("b", "B mới"),
            event("c", "C"),
            event("c", "C trùng"),
        )
        val result = EventBackup.merge(existing, incoming, skippedInvalid = 2)

        assertEquals(listOf("a", "b", "c"), result.events.map { it.id })
        assertEquals("A", result.events[0].title)
        assertEquals("B mới", result.events[1].title)
        assertEquals("C", result.events[2].title)
        assertEquals(1, result.added)
        assertEquals(1, result.updated)
        assertEquals(3, result.skipped) // 2 invalid rows + 1 duplicate id in the file
    }

    @Test
    fun merge_keepsDisabledEventsAndFields() {
        val disabled = Event(
            id = "off",
            title = "Đã tắt",
            note = "ghi chú",
            enabled = false,
        )
        val result = EventBackup.merge(emptyList(), listOf(disabled))
        assertEquals(1, result.added)
        assertEquals(0, result.updated)
        assertEquals(0, result.skipped)
        assertFalse(result.events.single().enabled)
        assertEquals("ghi chú", result.events.single().note)
    }

    @Test
    fun merge_withNothingToImportLeavesListUntouched() {
        val existing = listOf(event("a", "A"))
        val result = EventBackup.merge(existing, emptyList(), skippedInvalid = 0)
        assertEquals(existing, result.events)
        assertEquals(0, result.added)
        assertEquals(0, result.updated)
        assertEquals(0, result.skipped)
    }

    @Test
    fun readLimited_readsDocumentsUpToTheLimit() {
        assertEquals("", EventBackup.readLimited(StringReader("")))
        val small = "{\"format\":\"LICH_GIA_EVENT_BACKUP_V1\"}"
        assertEquals(small, EventBackup.readLimited(StringReader(small)))
        val atLimit = "x".repeat(EventBackup.MAX_IMPORT_CHARS)
        assertEquals(EventBackup.MAX_IMPORT_CHARS, EventBackup.readLimited(StringReader(atLimit))?.length)
    }

    @Test
    fun readLimited_rejectsDocumentsOverTheLimit() {
        val over = "x".repeat(EventBackup.MAX_IMPORT_CHARS + 1)
        assertNull(EventBackup.readLimited(StringReader(over)))
    }
}
