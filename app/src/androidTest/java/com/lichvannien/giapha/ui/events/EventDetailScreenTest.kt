package com.lichvannien.giapha.ui.events

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.lichvannien.giapha.LichGiaApp
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.RepeatRule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class EventDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun viewModelAndApp(): Pair<EventsViewModel, LichGiaApp> {
        val app = ApplicationProvider.getApplicationContext<LichGiaApp>()
        val vm = EventsViewModel(
            eventRepository = app.container.eventRepository,
            reminderScheduler = app.container.reminderScheduler,
            app = app,
            gioBookRepository = app.container.gioBookRepository,
        )
        return vm to app
    }

    @Test
    fun showsEventAndInvokesBackAndEdit() {
        val (vm, app) = viewModelAndApp()
        val eventId = "test-event-detail-${System.nanoTime()}"
        runBlocking {
            app.container.eventRepository.refresh()
            app.container.eventRepository.upsert(
                Event(
                    id = eventId,
                    title = "Giỗ Ông Nội",
                    note = "Mâm cỗ",
                    calendarType = CalendarType.SOLAR,
                    solarDate = LocalDate.now().plusDays(2),
                    repeatRule = RepeatRule.ANNUAL,
                ),
            )
        }
        var backs = 0
        var edits = 0
        composeRule.setContent {
            MaterialTheme {
                EventDetailScreen(
                    eventId = eventId,
                    viewModel = vm,
                    onBack = { backs++ },
                    onEdit = { edits++ },
                )
            }
        }
        composeRule.onNodeWithText("Chi tiết sự kiện").assertIsDisplayed()
        composeRule.onNodeWithText("Giỗ Ông Nội").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Sửa sự kiện").performClick()
        assertEquals(1, edits)
        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, backs)
        runBlocking { app.container.eventRepository.delete(eventId) }
    }

    @Test
    fun missingEventShowsEmptyStateAndBackAction() {
        val (vm, app) = viewModelAndApp()
        runBlocking { app.container.eventRepository.refresh() }
        val missingId = "missing-event-id-${System.nanoTime()}"
        var backs = 0
        composeRule.setContent {
            MaterialTheme {
                EventDetailScreen(
                    eventId = missingId,
                    viewModel = vm,
                    onBack = { backs++ },
                    onEdit = {},
                )
            }
        }
        composeRule.onNodeWithText("Không tìm thấy sự kiện").assertIsDisplayed()
        composeRule.onNodeWithText("Sự kiện này có thể đã bị xóa.").assertIsDisplayed()
        composeRule.onNodeWithText("Quay lại").performClick()
        assertEquals(1, backs)
    }
}
