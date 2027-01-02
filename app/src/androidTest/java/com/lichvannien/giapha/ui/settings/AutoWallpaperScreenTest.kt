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

class AutoWallpaperScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsScheduleHeaderAndBack() {
        val app = ApplicationProvider.getApplicationContext<LichGiaApp>()
        val viewModel = SettingsViewModel(
            repository = app.container.settingsRepository,
            eventRepository = app.container.eventRepository,
            app = app,
        )
        var backs = 0
        composeRule.setContent {
            MaterialTheme {
                AutoWallpaperScreen(
                    viewModel = viewModel,
                    onBack = { backs++ },
                    onOpenTemplates = {},
                    onOpenPreview = {},
                )
            }
        }
        composeRule.onNodeWithText("Tự động thay ảnh").assertIsDisplayed()
        composeRule.onNodeWithText("WorkManager · cập nhật khi sang ngày mới").assertIsDisplayed()
        composeRule.onNodeWithText("Tự động thay ảnh mỗi ngày").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, backs)
    }
}
