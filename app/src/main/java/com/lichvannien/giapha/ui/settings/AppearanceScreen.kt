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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.data.model.ThemeMode
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.theme.DarkBackground
import com.lichvannien.giapha.ui.theme.DarkPrimaryText
import com.lichvannien.giapha.ui.theme.DarkSecondaryText
import com.lichvannien.giapha.ui.theme.DarkSurface
import com.lichvannien.giapha.ui.theme.DeepNavy
import com.lichvannien.giapha.ui.theme.HeritagePaper
import com.lichvannien.giapha.ui.theme.MutedText

private val themeOrder = listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM)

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
                subtitle = "Chọn chế độ hiển thị phù hợp",
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(themeOrder.size) { index ->
                val mode = themeOrder[index]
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
                        text = "Đỏ son và navy được điều chỉnh độ sáng để giữ nhận diện.\n" +
                            "Chữ chính #F0E6D4, chữ phụ #C0B39D trên nền #171A1D.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            item {
                Text(
                    text = "Lựa chọn được áp dụng ngay và lưu trong SharedPreferences.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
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
            ModePreview(mode)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = when (mode) {
                        ThemeMode.LIGHT -> "Giấy vàng cổ · chữ navy · đỏ son\nPhù hợp ban ngày và ngoài trời."
                        ThemeMode.DARK -> "Nền than · giấy tối · đỏ son dịu\nKhông dùng đen tuyệt đối."
                        ThemeMode.SYSTEM -> "Tự chuyển theo cài đặt Android" +
                            if (selected) "\nĐang chọn" else ""
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (mode == ThemeMode.SYSTEM && selected) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            RadioButton(selected = selected, onClick = onClick)
        }
    }
}

@Composable
private fun ModePreview(mode: ThemeMode) {
    val shape = RoundedCornerShape(8.dp)
    val dayStyle = MaterialTheme.typography.headlineSmall.copy(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 20.sp,
    )
    val monthStyle = MaterialTheme.typography.labelMedium.copy(fontSize = 7.sp, lineHeight = 9.sp)
    when (mode) {
        ThemeMode.LIGHT -> Row(
            modifier = Modifier.width(92.dp).height(38.dp).clip(shape).background(HeritagePaper).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("10", style = dayStyle, color = DeepNavy)
            Spacer(Modifier.width(4.dp))
            Text("Tháng 2", style = monthStyle, color = MutedText)
        }
        ThemeMode.DARK -> Row(
            modifier = Modifier.width(92.dp).height(38.dp).clip(shape).background(DarkSurface).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("10", style = dayStyle, color = DarkPrimaryText)
            Spacer(Modifier.width(4.dp))
            Text("Tháng 2", style = monthStyle, color = DarkSecondaryText)
        }
        ThemeMode.SYSTEM -> Row(
            modifier = Modifier.width(92.dp).height(38.dp).clip(shape),
        ) {
            Box(
                modifier = Modifier.weight(1f).height(38.dp).background(HeritagePaper),
                contentAlignment = Alignment.Center,
            ) {
                Text("10", style = dayStyle, color = DeepNavy)
            }
            Box(
                modifier = Modifier.weight(1f).height(38.dp).background(DarkSurface),
                contentAlignment = Alignment.Center,
            ) {
                Text("10", style = dayStyle, color = DarkPrimaryText)
            }
        }
    }
}
