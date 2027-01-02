package com.lichvannien.giapha.ui.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PermissionsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsPermissionSectionsAndBack() {
        var backs = 0
        composeRule.setContent {
            MaterialTheme {
                PermissionsScreen(onBack = { backs++ }, onOpenEvents = {})
            }
        }
        composeRule.onNodeWithText("Thông báo & quyền").assertIsDisplayed()
        composeRule.onNodeWithText("Android 13 · trạng thái thật từ hệ thống").assertIsDisplayed()
        composeRule.onNodeWithText("Quyền thông báo").assertIsDisplayed()
        composeRule.onNodeWithText("Cần cho nhắc sự kiện, ngày giỗ và thông báo ảnh lịch.").assertIsDisplayed()
        composeRule.onNodeWithText("Báo thức chính xác").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, backs)
    }
}
