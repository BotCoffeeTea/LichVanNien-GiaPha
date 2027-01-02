package com.lichvannien.giapha.ui.calendar

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.lichvannien.giapha.LichGiaApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class DayDetailScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsDayHeroAndBackButton() {
        val app = ApplicationProvider.getApplicationContext<LichGiaApp>()
        val vm = CalendarViewModel(
            dayInfoProvider = app.container.dayInfoProvider,
            eventRepository = app.container.eventRepository,
            gioBookRepository = app.container.gioBookRepository,
        )
        var backs = 0
        composeRule.setContent {
            MaterialTheme {
                DayDetailScreen(
                    initialDate = LocalDate.of(2026, 1, 1),
                    viewModel = vm,
                    onBack = { backs++ },
                    onAddEvent = {},
                    onEditEvent = {},
                    onOpenPrayer = {},
                )
            }
        }
        composeRule.onNodeWithText("Chi tiết ngày").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Tết Dương lịch").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, backs)
    }

    @Test
    fun opensHolidayDialogFromHolidayCard() {
        val app = ApplicationProvider.getApplicationContext<LichGiaApp>()
        val vm = CalendarViewModel(
            dayInfoProvider = app.container.dayInfoProvider,
            eventRepository = app.container.eventRepository,
            gioBookRepository = app.container.gioBookRepository,
        )
        composeRule.setContent {
            MaterialTheme {
                DayDetailScreen(
                    initialDate = LocalDate.of(2026, 1, 1),
                    viewModel = vm,
                    onBack = {},
                    onAddEvent = {},
                    onEditEvent = {},
                    onOpenPrayer = {},
                )
            }
        }
        composeRule.onNodeWithText("Xem →").performClick()
        composeRule.onNodeWithText("Thông tin ngày lễ").assertIsDisplayed()
    }
}
