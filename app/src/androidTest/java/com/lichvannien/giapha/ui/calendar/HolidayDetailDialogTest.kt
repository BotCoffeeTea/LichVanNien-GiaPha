package com.lichvannien.giapha.ui.calendar

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.lichvannien.giapha.core.calendar.DayInfoProvider
import com.lichvannien.giapha.core.calendar.Holiday
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class HolidayDetailDialogTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsHolidayInfoAndInvokesAddAndDismiss() {
        val info = DayInfoProvider().dayInfo(LocalDate.of(2026, 1, 1))
        val holiday = Holiday(name = "Tết Dương lịch", note = "Khởi đầu năm mới", isMajor = true)
        var dismissed = 0
        var added = 0
        composeRule.setContent {
            MaterialTheme {
                HolidayDetailDialog(
                    info = info,
                    holiday = holiday,
                    onDismiss = { dismissed++ },
                    onAddEvent = { added++ },
                )
            }
        }
        composeRule.onNodeWithText("Ngày lễ").assertIsDisplayed()
        composeRule.onNodeWithText("Tết Dương lịch").assertIsDisplayed()
        composeRule.onNodeWithText("Ngày lễ trọng đại").assertIsDisplayed()
        composeRule.onNodeWithText("Thông tin ngày lễ").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, dismissed)
        composeRule.onNodeWithText("Thêm").performScrollTo().performClick()
        assertEquals(1, added)
        composeRule.onNodeWithText("Quay lại lịch").performScrollTo().performClick()
        assertEquals(2, dismissed)
    }
}
