package com.lichvannien.giapha.ui.events

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.lichvannien.giapha.LichGiaApp
import com.lichvannien.giapha.core.calendar.LunarDate
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.RepeatRule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class EventEditorScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun viewModelAndApp(): Pair<EventsViewModel, LichGiaApp> {
        val app = ApplicationProvider.getApplicationContext<LichGiaApp>()
        val viewModel = EventsViewModel(
            eventRepository = app.container.eventRepository,
            reminderScheduler = app.container.reminderScheduler,
            app = app,
            gioBookRepository = app.container.gioBookRepository,
        )
        return viewModel to app
    }

    @Test
    fun newEventValidatesTitleAndCancels() {
        val (viewModel, app) = viewModelAndApp()
        runBlocking { app.container.eventRepository.refresh() }
        var backs = 0
        composeRule.setContent {
            MaterialTheme {
                EventEditorScreen(
                    eventId = null,
                    presetDate = LocalDate.of(2026, 1, 1),
                    viewModel = viewModel,
                    onBack = { backs++ },
                )
            }
        }
        composeRule.onNodeWithText("Thêm sự kiện").assertIsDisplayed()
        composeRule.onNodeWithText("Tạo nhắc hẹn mới").assertIsDisplayed()
        composeRule.onNodeWithText("Sự kiện").assertIsDisplayed()
        composeRule.onNodeWithText("Lưu sự kiện").performClick()
        composeRule.onNodeWithText("Nhập tên sự kiện.").assertIsDisplayed()
        composeRule.onNodeWithText("Hủy").performClick()
        assertEquals(1, backs)
    }

    @Test
    fun existingEventShowsEditTitleAndCancels() {
        val (viewModel, app) = viewModelAndApp()
        val eventId = "test-editor-event-${System.nanoTime()}"
        runBlocking {
            app.container.eventRepository.refresh()
            app.container.eventRepository.upsert(
                Event(
                    id = eventId,
                    title = "Giỗ Bà Nội",
                    calendarType = CalendarType.SOLAR,
                    solarDate = LocalDate.now().plusDays(3),
                    repeatRule = RepeatRule.ANNUAL,
                ),
            )
        }
        var backs = 0
        try {
            composeRule.setContent {
                MaterialTheme {
                    EventEditorScreen(
                        eventId = eventId,
                        presetDate = null,
                        viewModel = viewModel,
                        onBack = { backs++ },
                    )
                }
            }
            composeRule.onNodeWithText("Sửa sự kiện").assertIsDisplayed()
            composeRule.onNodeWithText("Lưu thay đổi").assertIsDisplayed()
            composeRule.onNodeWithText("Hủy").performClick()
            assertEquals(1, backs)
        } finally {
            runBlocking { app.container.eventRepository.delete(eventId) }
        }
    }

    @Test
    fun editingLeapMonthEventKeepsLeapFlagOnSave() {
        val (viewModel, app) = viewModelAndApp()
        val eventId = "test-editor-leap-${System.nanoTime()}"
        runBlocking {
            app.container.eventRepository.refresh()
            app.container.eventRepository.upsert(
                Event(
                    id = eventId,
                    title = "Giỗ tháng nhuận",
                    calendarType = CalendarType.LUNAR,
                    lunarDate = LunarDate(2023, 2, 15, isLeapMonth = true),
                    repeatRule = RepeatRule.NONE,
                ),
            )
        }
        var backs = 0
        try {
            composeRule.setContent {
                MaterialTheme {
                    EventEditorScreen(
                        eventId = eventId,
                        presetDate = null,
                        viewModel = viewModel,
                        onBack = { backs++ },
                    )
                }
            }
            composeRule.onNodeWithText("Sửa sự kiện").assertIsDisplayed()
            composeRule.onNodeWithText("Lưu thay đổi").performClick()
            composeRule.waitUntil(5_000) { backs == 1 }
            val saved = runBlocking { app.container.eventRepository.find(eventId) }
            assertTrue(saved?.lunarDate?.isLeapMonth == true)
            assertEquals(LunarDate(2023, 2, 15, isLeapMonth = true), saved?.lunarDate)
        } finally {
            runBlocking { app.container.eventRepository.delete(eventId) }
        }
    }

    @Test
    fun newLeapMonthEventCanBeCreatedWithToggle() {
        val (viewModel, app) = viewModelAndApp()
        val title = "Giỗ tháng nhuận ${System.nanoTime()}"
        runBlocking { app.container.eventRepository.refresh() }
        var backs = 0
        try {
            composeRule.setContent {
                MaterialTheme {
                    EventEditorScreen(
                        eventId = null,
                        presetDate = LocalDate.of(2023, 2, 1),
                        viewModel = viewModel,
                        onBack = { backs++ },
                    )
                }
            }
            composeRule.onNodeWithContentDescription("Tên sự kiện").performTextInput(title)
            composeRule.onNodeWithText("Âm lịch").performClick()
            composeRule.onNodeWithContentDescription("Ngày âm lịch").performTextReplacement("15")
            composeRule.onNodeWithContentDescription("Tháng âm lịch").performTextReplacement("2")
            composeRule.onNodeWithText("Tháng nhuận").performScrollTo().assertIsDisplayed()
            composeRule.onNodeWithContentDescription("Chọn tháng nhuận").performScrollTo().assertIsEnabled().performClick()
            composeRule.onNodeWithText("Lưu sự kiện").performClick()
            composeRule.waitUntil(5_000) { backs == 1 }
            val saved = viewModel.events.value.firstOrNull { it.title == title }
            assertEquals(LunarDate(2023, 2, 15, isLeapMonth = true), saved?.lunarDate)
        } finally {
            runBlocking {
                viewModel.events.value.filter { it.title == title }.forEach { app.container.eventRepository.delete(it.id) }
            }
        }
    }

    @Test
    fun missingEventShowsNotFoundMessage() {
        val (viewModel, app) = viewModelAndApp()
        runBlocking { app.container.eventRepository.refresh() }
        var backs = 0
        composeRule.setContent {
            MaterialTheme {
                EventEditorScreen(
                    eventId = "missing-editor-${System.nanoTime()}",
                    presetDate = null,
                    viewModel = viewModel,
                    onBack = { backs++ },
                )
            }
        }
        composeRule.onNodeWithText("Không tìm thấy sự kiện này.").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, backs)
    }
}
