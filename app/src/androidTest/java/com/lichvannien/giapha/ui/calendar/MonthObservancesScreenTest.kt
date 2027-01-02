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
import java.time.YearMonth

class MonthObservancesScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsMonthSummaryAndNavigatesMonths() {
        val app = ApplicationProvider.getApplicationContext<LichGiaApp>()
        val vm = CalendarViewModel(
            dayInfoProvider = app.container.dayInfoProvider,
            eventRepository = app.container.eventRepository,
            gioBookRepository = app.container.gioBookRepository,
        )
        var backs = 0
        composeRule.setContent {
            MaterialTheme {
                MonthObservancesScreen(
                    initialMonth = YearMonth.of(2026, 5),
                    viewModel = vm,
                    onBack = { backs++ },
                    onOpenDay = {},
                )
            }
        }
        composeRule.onNodeWithText("Lễ & Giỗ trong tháng").assertIsDisplayed()
        composeRule.onNodeWithText("Tháng 5 · 2026").assertIsDisplayed()
        composeRule.onNodeWithText("Chia sẻ danh sách").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithText("Ngày lễ").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("Sự kiện").fetchSemanticsNodes().isNotEmpty())
        assertTrue(composeRule.onAllNodesWithText("Ngày giỗ").fetchSemanticsNodes().isNotEmpty())
        composeRule.onNodeWithContentDescription("Tháng sau").performClick()
        composeRule.onNodeWithText("Tháng 6 · 2026").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Tháng trước").performClick()
        composeRule.onNodeWithText("Tháng 5 · 2026").assertIsDisplayed()
        composeRule.onNodeWithText("Tháng này").performClick()
        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, backs)
    }
}
