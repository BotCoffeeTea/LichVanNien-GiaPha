package com.lichvannien.giapha.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppHeaderTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun legacyBackButtonAnnouncesItsAction() {
        var clicks = 0
        composeRule.setContent {
            AppHeader(title = "Hồ sơ thành viên", subtitle = "", onBack = { clicks++ })
        }
        composeRule.onNodeWithText("Hồ sơ thành viên").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, clicks)
    }
}
