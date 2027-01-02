package com.lichvannien.giapha.ui.giatien

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.ui.SubTabs

@Composable
fun GiaTienScreen(
    vm: AppViewModel,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    onOpenModernPrayer: (String, String) -> Unit,
    onOpenMemberDetail: (String) -> Unit,
    onOpenMemberForm: (String?, String?, String?, Boolean) -> Unit,
    onOpenTranh: () -> Unit,
    onOpenProfile: () -> Unit,
    onCreateGiReminder: (id: String, title: String, ancestorName: String?, lunarDay: Int, lunarMonth: Int, onResult: (String) -> Unit) -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        SubTabs(
            labels = listOf("📔 Sổ Giỗ & Lễ Chạp", "🌳 Cây Gia Phả & Vai Vế"),
            activeIndex = subTab,
            onSelect = onSubTabChange,
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (subTab == 0) {
                SoGioTab(vm, onOpenModernPrayer, onOpenProfile, onCreateGiReminder, onRequestNotificationPermission)
            } else {
                GiaPhaTab(vm, onOpenModernPrayer, onOpenMemberDetail, onOpenMemberForm, onOpenTranh)
            }
        }
    }
}
