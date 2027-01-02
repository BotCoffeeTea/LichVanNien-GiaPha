package com.lichvannien.giapha.ui.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.lichvannien.giapha.LichGiaApp
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsHeaderAndOpensAppearanceAndBack() {
        val app = ApplicationProvider.getApplicationContext<LichGiaApp>()
        val viewModel = SettingsViewModel(
            repository = app.container.settingsRepository,
            eventRepository = app.container.eventRepository,
            app = app,
        )
        var backs = 0
        var appearances = 0
        composeRule.setContent {
            MaterialTheme {
                SettingsScreen(
                    viewModel = viewModel,
                    onBack = { backs++ },
                    onOpenWallpaper = {},
                    onOpenAppearance = { appearances++ },
                )
            }
        }
        composeRule.onNodeWithText("Cài đặt").assertIsDisplayed()
        composeRule.onNodeWithText("Giao diện · Ảnh lịch · Quyền hệ thống").assertIsDisplayed()
        composeRule.onNodeWithText("Chế độ hiển thị").assertIsDisplayed()
        composeRule.onNodeWithText("Xem trước & chọn giao diện →").performClick()
        assertEquals(1, appearances)
        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, backs)
    }
}
