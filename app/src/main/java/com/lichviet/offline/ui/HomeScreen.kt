package com.lichviet.offline.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichviet.offline.AppViewModel
import com.lichviet.offline.ui.giatien.GiaTienScreen
import com.lichviet.offline.ui.vankhan.VanKhanScreen

@Composable
fun HomeScreen(
    vm: AppViewModel,
    mainTab: Int,
    onMainTabChange: (Int) -> Unit,
    vanKhanSubTab: Int,
    onVanKhanSubTabChange: (Int) -> Unit,
    giaTienSubTab: Int,
    onGiaTienSubTabChange: (Int) -> Unit,
    onOpenModernPrayer: (String, String) -> Unit,
    onOpenClassical: (Int) -> Unit,
    onOpenGuide: (String, Int) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenMemberDetail: (String) -> Unit,
    onOpenMemberForm: (String?, String?, String?, Boolean) -> Unit,
    onOpenTranh: () -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(LvColors.paper)) {
        AppHeader(
            title = if (mainTab == 0) "Văn Khấn & Gia Lễ" else "Sổ Gia Tiên & Lịch Giỗ Họ",
            subtitle = if (mainTab == 0) "Sớ Khấn • 88 Văn Khấn Cổ • Phong Tục • Thọ Mai" else "Sổ Giỗ & Lễ Chạp • Cây Gia Phả & Vai Vế",
            action = {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(0x33FFFFFF))
                        .border(1.dp, Color(0xFFFBBF24), RoundedCornerShape(9.dp))
                        .clickable(role = Role.Button) { onOpenProfile() }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text("👤 Hồ sơ", color = Color(0xFFFEF08A), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        )

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (mainTab == 0) {
                VanKhanScreen(
                    vm = vm,
                    subTab = vanKhanSubTab,
                    onSubTabChange = onVanKhanSubTabChange,
                    onOpenModernPrayer = onOpenModernPrayer,
                    onOpenClassical = onOpenClassical,
                    onOpenGuide = onOpenGuide
                )
            } else {
                GiaTienScreen(
                    vm = vm,
                    subTab = giaTienSubTab,
                    onSubTabChange = onGiaTienSubTabChange,
                    onOpenModernPrayer = onOpenModernPrayer,
                    onOpenMemberDetail = onOpenMemberDetail,
                    onOpenMemberForm = onOpenMemberForm,
                    onOpenTranh = onOpenTranh,
                    onOpenProfile = onOpenProfile,
                    onRequestNotificationPermission = onRequestNotificationPermission
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(LvColors.redDark, Color(0xFF5C1111))))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            BottomTab("📿", "Văn Khấn", mainTab == 0, Modifier.weight(1f)) { onMainTabChange(0) }
            BottomTab("🏮", "Gia Tiên", mainTab == 1, Modifier.weight(1f)) { onMainTabChange(1) }
        }
    }
}

@Composable
private fun BottomTab(icon: String, label: String, active: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) Brush.verticalGradient(listOf(LvColors.amberLight, LvColors.gold)) else Brush.verticalGradient(listOf(Color(0xFF6B1A1A), Color(0xFF4A1010))))
            .border(1.5.dp, if (active) Color(0xFFFEF08A) else Color(0xFFB45309), RoundedCornerShape(10.dp))
            .clickable(role = Role.Tab) { onClick() }
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(icon, fontSize = 16.sp)
        Spacer(Modifier.width(7.dp))
        Text(
            label,
            color = if (active) LvColors.text else Color(0xFFFDE68A),
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}
