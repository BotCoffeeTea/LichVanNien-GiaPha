package com.lichvannien.giapha.ui.vankhan

import android.app.Application
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.ClassicalPrayer
import com.lichvannien.giapha.data.Profile
import org.junit.Rule
import org.junit.Test

class ClassicalPrayerFillTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun fillWithProfileInsertsOwnerAndAddressAndRestoresOriginal() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = AppViewModel(app)
        vm.saveProfile(Profile(ownerName = "Nguyễn Văn A", address = "Hà Nội"))
        val prayer = ClassicalPrayer(
            id = 9001,
            category = "Thử",
            title = "Bài khấn thử",
            file = "",
            intro = "",
            sections = emptyList(),
            fullText = "Con tên là ……\nNgụ tại: ……",
        )
        composeRule.setContent {
            MaterialTheme {
                ClassicalDetailScreen(vm = vm, prayer = prayer, onBack = {})
            }
        }
        composeRule.onNodeWithText("Con tên là ……", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("✨ Điền theo Hồ sơ").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Nguyễn Văn A", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Hà Nội", substring = true).assertIsDisplayed()

        composeRule.onNodeWithText("↩️ Xem nguyên bản").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Nguyễn Văn A", substring = true).assertDoesNotExist()
        composeRule.onNodeWithText("Con tên là ……", substring = true).assertIsDisplayed()
    }
}
