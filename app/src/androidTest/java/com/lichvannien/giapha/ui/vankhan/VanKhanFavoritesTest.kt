package com.lichvannien.giapha.ui.vankhan

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.ContentRepository
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class VanKhanFavoritesTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun starTogglesAndFavoritesChipFiltersTheModernList() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        ContentRepository.load(app)
        val vm = AppViewModel(app)
        vm.favoritePrayers.toList().forEach { vm.togglePrayerFavorite(it) }

        composeRule.setContent {
            MaterialTheme {
                VanKhanScreen(
                    vm = vm,
                    subTab = 0,
                    onSubTabChange = {},
                    onOpenModernPrayer = { _, _ -> },
                    onOpenClassical = {},
                    onOpenGuide = { _, _ -> },
                )
            }
        }
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithContentDescription("Yêu thích").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onAllNodesWithContentDescription("Yêu thích")[0].performClick()
        composeRule.waitForIdle()

        assertEquals(1, vm.favoritePrayers.size)
        val favoriteKey = vm.favoritePrayers.single()
        val favoriteId = favoriteKey.removePrefix("modern:")
        val favorite = ContentRepository.modernPrayers.first { it.id == favoriteId }
        val other = ContentRepository.modernPrayers.last { it.id != favoriteId }
        composeRule.onNodeWithContentDescription("Bỏ yêu thích").assertIsDisplayed()

        composeRule.onNodeWithText("Yêu thích (1)").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText(favorite.title).assertIsDisplayed()
        composeRule.onNodeWithText(other.title).assertDoesNotExist()
    }
}
