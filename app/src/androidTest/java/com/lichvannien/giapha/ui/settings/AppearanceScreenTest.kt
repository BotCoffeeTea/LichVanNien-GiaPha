package com.lichvannien.giapha.ui.settings

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.lichvannien.giapha.LichGiaApp
import com.lichvannien.giapha.data.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppearanceScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun selectsThemeAndInvokesBack() {
        val app = ApplicationProvider.getApplicationContext<LichGiaApp>()
        val repository = app.container.settingsRepository
        val original = repository.settings.value.themeMode
        val viewModel = SettingsViewModel(
            repository = repository,
            eventRepository = app.container.eventRepository,
            app = app,
        )
        var backs = 0
        try {
            composeRule.setContent {
                MaterialTheme {
                    AppearanceScreen(viewModel = viewModel, onBack = { backs++ })
                }
            }
            composeRule.onNodeWithText("Giao diện").assertIsDisplayed()
            composeRule.onNodeWithText("Chọn chế độ hiển thị phù hợp").assertIsDisplayed()
            composeRule.onNodeWithText("Sáng").assertIsDisplayed()
            composeRule.onNodeWithText("Tối").assertIsDisplayed()
            composeRule.onNodeWithText("Theo hệ thống").assertIsDisplayed()
            composeRule.onNodeWithText("Tối").performClick()
            assertEquals(ThemeMode.DARK, repository.settings.value.themeMode)
            composeRule.onNodeWithContentDescription("Quay lại").performClick()
            assertEquals(1, backs)
        } finally {
            repository.setThemeMode(original)
        }
    }
}
