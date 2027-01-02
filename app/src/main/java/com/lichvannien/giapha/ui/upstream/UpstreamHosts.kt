package com.lichvannien.giapha.ui.upstream

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.ui.AppHeader
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.giatien.GiaTienScreen
import com.lichvannien.giapha.ui.vankhan.VanKhanScreen

/**
 * Bridges the Văn Khấn and Gia Tiên suites imported from the Lịch Việt Offline sources into this
 * app's edge-to-edge navigation shell. The imported screens keep their own heritage styling.
 */

private val ProfileButtonShape = RoundedCornerShape(9.dp)

@Composable
private fun ProfileAction(onOpenProfile: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(ProfileButtonShape)
            .background(Color(0x33FFFFFF))
            .border(1.dp, Color(0xFFFBBF24), ProfileButtonShape)
            .clickable(role = Role.Button) { onOpenProfile() }
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Text("👤 Hồ sơ", color = Color(0xFFFEF08A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun UpstreamScreenContainer(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(LvColors.paper)) {
        Spacer(
            Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(LvColors.redDark),
        )
        content()
    }
}

@Composable
fun UpstreamVanKhanTab(
    vm: AppViewModel,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    onOpenModernPrayer: (String, String) -> Unit,
    onOpenClassical: (Int) -> Unit,
    onOpenGuide: (String, Int) -> Unit,
    onOpenProfile: () -> Unit,
) {
    UpstreamScreenContainer {
        AppHeader(
            title = "Văn Khấn & Gia Lễ",
            subtitle = "Sớ Khấn • 88 Văn Khấn Cổ • Phong Tục • Thọ Mai",
            action = { ProfileAction(onOpenProfile) },
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            VanKhanScreen(
                vm = vm,
                subTab = subTab,
                onSubTabChange = onSubTabChange,
                onOpenModernPrayer = onOpenModernPrayer,
                onOpenClassical = onOpenClassical,
                onOpenGuide = onOpenGuide,
            )
        }
    }
}

@Composable
fun UpstreamGiaTienTab(
    vm: AppViewModel,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    onOpenModernPrayer: (String, String) -> Unit,
    onOpenMemberDetail: (String) -> Unit,
    onOpenMemberForm: (String?, String?, String?, Boolean) -> Unit,
    onOpenTranh: () -> Unit,
    onOpenProfile: () -> Unit,
    onCreateGiReminder: (id: String, title: String, ancestorName: String?, lunarDay: Int, lunarMonth: Int, onResult: (String) -> Unit) -> Unit,
) {
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    UpstreamScreenContainer {
        AppHeader(
            title = "Sổ Gia Tiên & Lịch Giỗ Họ",
            subtitle = "Sổ Giỗ & Lễ Chạp • Cây Gia Phả & Vai Vế",
            action = { ProfileAction(onOpenProfile) },
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            GiaTienScreen(
                vm = vm,
                subTab = subTab,
                onSubTabChange = onSubTabChange,
                onOpenModernPrayer = onOpenModernPrayer,
                onOpenMemberDetail = onOpenMemberDetail,
                onOpenMemberForm = onOpenMemberForm,
                onOpenTranh = onOpenTranh,
                onOpenProfile = onOpenProfile,
                onCreateGiReminder = onCreateGiReminder,
                onRequestNotificationPermission = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                },
            )
        }
    }
}

@Composable
fun UpstreamDetailScreen(content: @Composable () -> Unit) {
    UpstreamScreenContainer {
        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            content()
        }
    }
}

@Composable
fun UpstreamMissing(title: String, message: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        AppHeader(title = title, subtitle = "", onBack = onBack)
        Box(Modifier.weight(1f).padding(16.dp)) {
            Text(message, color = LvColors.textSoft)
        }
    }
}
