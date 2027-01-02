package com.lichvannien.giapha.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LichTopBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun backButtonIsLabelledAndInvokesBack() {
        var backClicks = 0
        composeRule.setContent {
            MaterialTheme {
                LichTopBar(title = "Lễ & Giỗ trong tháng", onBack = { backClicks++ })
            }
        }
        composeRule.onNodeWithText("Lễ & Giỗ trong tháng").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Quay lại").assertIsDisplayed().performClick()
        assertEquals(1, backClicks)
    }

    @Test
    fun withoutBackThereIsNoBackButton() {
        composeRule.setContent {
            MaterialTheme { LichTopBar(title = "Lịch") }
        }
        composeRule.onNodeWithText("Lịch").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Quay lại").assertDoesNotExist()
    }
}
