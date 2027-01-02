package com.lichvannien.giapha.ui.wallpaper

import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.lichvannien.giapha.LichGiaApp
import com.lichvannien.giapha.data.model.WallpaperTemplate
import com.lichvannien.giapha.wallpaper.PhotoLayout
import com.lichvannien.giapha.wallpaper.PhotoStore
import com.lichvannien.giapha.wallpaper.defaultLineStyles
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

class WallpaperScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun app(): LichGiaApp = ApplicationProvider.getApplicationContext()

    private fun viewModel(app: LichGiaApp) = WallpaperViewModel(
        wallpaperService = app.container.wallpaperService,
        eventRepository = app.container.eventRepository,
        settingsRepository = app.container.settingsRepository,
        app = app,
    )

    private fun clearPhotoStore(app: LichGiaApp) {
        File(app.noBackupFilesDir, "calendar-photo-v2").delete()
        File(app.noBackupFilesDir, "calendar-photo-v1").delete()
    }

    private fun prepare(app: LichGiaApp) {
        clearPhotoStore(app)
        app.container.settingsRepository.setWallpaperTemplate(WallpaperTemplate.GIAY_DO)
    }

    @After
    fun cleanup() {
        val app = app()
        clearPhotoStore(app)
        app.container.settingsRepository.setWallpaperTemplate(WallpaperTemplate.GIAY_DO)
    }

    @Test
    fun showsPreviewAndOpensTemplatesAndBack() {
        val app = app()
        prepare(app)
        val viewModel = viewModel(app)
        var backs = 0
        var templates = 0
        composeRule.setContent {
            MaterialTheme {
                WallpaperScreen(
                    viewModel = viewModel,
                    onBack = { backs++ },
                    onOpenTemplates = { templates++ },
                )
            }
        }
        composeRule.onNodeWithText("Ảnh lịch màn hình khóa").assertIsDisplayed()
        composeRule.onNodeWithText("Xem trước theo tỷ lệ điện thoại").assertIsDisplayed()
        composeRule.waitUntil(30_000) { !viewModel.state.value.isLoading }
        composeRule.onNodeWithText("Thiết kế với ảnh của tôi").assertIsDisplayed()
        composeRule.onNodeWithText("Đổi mẫu ảnh →").performClick()
        assertEquals(1, templates)
        composeRule.onNodeWithContentDescription("Quay lại").performClick()
        assertEquals(1, backs)
    }

    @Test
    fun opensEditorEmptyStateAndLineListSheet() {
        val app = app()
        prepare(app)
        val viewModel = viewModel(app)
        composeRule.setContent {
            MaterialTheme {
                WallpaperScreen(viewModel = viewModel, onBack = {})
            }
        }
        composeRule.waitUntil(30_000) { !viewModel.state.value.isLoading }
        composeRule.onNodeWithText("Thiết kế với ảnh của tôi").performClick()
        composeRule.onNodeWithText("Thiết kế ảnh lịch").assertIsDisplayed()
        composeRule.onNodeWithText("Kéo từng dòng · bật/tắt, màu và cỡ chữ").assertIsDisplayed()
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText("Chọn một ảnh dọc để làm nền cho lịch.")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Chọn ảnh").assertIsDisplayed()
        composeRule.onNodeWithText("Danh sách dòng").performClick()
        composeRule.onNodeWithText("Bật/tắt từng dòng").assertIsDisplayed()
        composeRule.onNodeWithText("Thứ trong tuần").assertIsDisplayed()
    }

    @Test
    fun savesSeededPhotoLayoutAndClosesEditor() {
        val app = app()
        prepare(app)
        runBlocking {
            PhotoStore.save(
                app,
                PhotoLayout(
                    Bitmap.createBitmap(108, 240, Bitmap.Config.ARGB_8888),
                    defaultLineStyles(),
                ),
            )
        }
        val viewModel = viewModel(app)
        composeRule.setContent {
            MaterialTheme {
                WallpaperScreen(viewModel = viewModel, onBack = {})
            }
        }
        composeRule.waitUntil(30_000) { !viewModel.state.value.isLoading }
        composeRule.onNodeWithText("Thiết kế với ảnh của tôi").performClick()
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText("Đổi ảnh").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Lưu bố cục").performClick()
        composeRule.waitUntil(15_000) {
            composeRule.onAllNodesWithText("Ảnh lịch màn hình khóa").fetchSemanticsNodes().isNotEmpty()
        }
        assertEquals(
            WallpaperTemplate.CUSTOM,
            app.container.settingsRepository.settings.value.wallpaperTemplate,
        )
    }
}
