package com.lichvannien.giapha.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.data.model.ThemeMode
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.theme.CinnabarRed
import com.lichvannien.giapha.ui.theme.DarkBackground
import com.lichvannien.giapha.ui.theme.DarkCinnabar
import com.lichvannien.giapha.ui.theme.DarkNavyAccent
import com.lichvannien.giapha.ui.theme.HeritagePaper
import com.lichvannien.giapha.ui.theme.NavyBlue

@Composable
fun AppearanceScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Giao diện",
                subtitle = "Sáng · Tối · Theo hệ thống",
                onBack = onBack,
                style = HeritageTopBarStyle.Navy,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(ThemeMode.entries.size) { index ->
                val mode = ThemeMode.entries[index]
                ThemeOptionCard(
                    mode = mode,
                    selected = settings.themeMode == mode,
                    onClick = { viewModel.setTheme(mode) },
                )
            }
            item {
                SectionCard {
                    Text("Nguyên tắc chế độ tối", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "• Nền than ấm, không dùng đen tuyệt đối.\n" +
                            "• Đỏ son dịu hơn để giữ vai trò hành động chính.\n" +
                            "• Navy chuyển sang xanh sáng hơn cho icon và liên kết.\n" +
                            "• Thẻ dùng giấy tối, đường viền dịu; texture giấy phủ rất nhẹ.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            item {
                Text(
                    text = "Lựa chọn được lưu ngay và áp dụng cho toàn ứng dụng.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    mode: ThemeMode,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = onClick)
            Column(Modifier.weight(1f)) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = when (mode) {
                        ThemeMode.SYSTEM -> "Theo cài đặt Sáng/Tối của thiết bị."
                        ThemeMode.LIGHT -> "Giấy dó sáng, đỏ son và navy cổ điển."
                        ThemeMode.DARK -> "Nền than ấm, giấy tối, đỏ son dịu."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (selected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Đang dùng",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            Spacer(Modifier.width(10.dp))
            ThemePreview()
        }
    }
}

@Composable
private fun ThemePreview() {
    Row(
        modifier = Modifier.size(width = 74.dp, height = 44.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier.weight(1f).fillMaxSize()
                .background(HeritagePaper, RoundedCornerShape(6.dp))
                .padding(5.dp),
        ) {
            Box(Modifier.size(6.dp).background(CinnabarRed, CircleShape))
            Box(
                Modifier.align(Alignment.BottomStart).size(width = 22.dp, height = 4.dp)
                    .background(NavyBlue, RoundedCornerShape(2.dp)),
            )
        }
        Box(
            modifier = Modifier.weight(1f).fillMaxSize()
                .background(DarkBackground, RoundedCornerShape(6.dp))
                .padding(5.dp),
        ) {
            Box(Modifier.size(6.dp).background(DarkCinnabar, CircleShape))
            Box(
                Modifier.align(Alignment.BottomStart).size(width = 22.dp, height = 4.dp)
                    .background(DarkNavyAccent, RoundedCornerShape(2.dp)),
            )
        }
    }
}
