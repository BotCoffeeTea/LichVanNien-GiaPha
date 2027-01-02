package com.lichvannien.giapha.ui.giatien

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.LichGiaApp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test

class MemberFormScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun addChildFormShowsTitleAndCancels() {
        val app = ApplicationProvider.getApplicationContext<LichGiaApp>()
        val viewModel = AppViewModel(app)
        viewModel.resetToSampleTree()
        var backs = 0
        composeRule.setContent {
            MaterialTheme {
                MemberFormScreen(
                    vm = viewModel,
                    memberId = null,
                    parentId = "sp-1",
                    spouseOfId = null,
                    addAncestor = false,
                    onBack = { backs++ },
                )
            }
        }
        composeRule.onNodeWithText("Thêm Con").assertIsDisplayed()
        composeRule.onNodeWithText("Cây Gia Phả & Vai Vế • Đời 2").assertIsDisplayed()
        composeRule.onNodeWithText("👤 Thông tin cơ bản").assertIsDisplayed()
        composeRule.onNodeWithText("Hủy").performScrollTo().performClick()
        assertEquals(1, backs)
    }

    @Test
    fun editMemberSavesExistingRecordAndCallsBack() {
        val app = ApplicationProvider.getApplicationContext<LichGiaApp>()
        val viewModel = AppViewModel(app)
        viewModel.resetToSampleTree()
        var backs = 0
        try {
            composeRule.setContent {
                MaterialTheme {
                    MemberFormScreen(
                        vm = viewModel,
                        memberId = "sp-1",
                        parentId = null,
                        spouseOfId = null,
                        addAncestor = false,
                        onBack = { backs++ },
                    )
                }
            }
            composeRule.onNodeWithText("Sửa Hồ Sơ Thành Viên").assertIsDisplayed()
            composeRule.onNodeWithText("Nguyễn Văn Tổ").assertIsDisplayed()
            composeRule.onNodeWithText("💾 Lưu Cập Nhật").performScrollTo().performClick()
            assertEquals(1, backs)
            val saved = viewModel.activeTree().members.firstOrNull { it.id == "sp-1" }
            assertNotNull(saved)
            assertEquals("Nguyễn Văn Tổ", saved?.fullName)
        } finally {
            viewModel.resetToSampleTree()
        }
    }
}
