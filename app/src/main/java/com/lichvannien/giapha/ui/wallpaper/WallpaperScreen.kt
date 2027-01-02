package com.lichvannien.giapha.ui.wallpaper

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.data.model.WallpaperAspect
import com.lichvannien.giapha.data.model.WallpaperTemplate
import com.lichvannien.giapha.ui.components.ChoiceChipRow
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.components.rememberToday
import com.lichvannien.giapha.ui.theme.DarkBackground
import com.lichvannien.giapha.ui.theme.DarkError
import com.lichvannien.giapha.ui.theme.DarkSuccess
import com.lichvannien.giapha.ui.theme.DarkSurface
import com.lichvannien.giapha.ui.theme.DarkWarning
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.Success
import com.lichvannien.giapha.ui.theme.Warning
import java.time.LocalDate

@Composable
fun WallpaperScreen(
    viewModel: WallpaperViewModel,
    onBack: () -> Unit,
    onOpenTemplates: () -> Unit = {},
    onOpenAutoSettings: () -> Unit = {},
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val wallpaperStatus by viewModel.wallpaperStatus.collectAsStateWithLifecycle()
    val lockscreenPreview by viewModel.lockscreenPreview.collectAsStateWithLifecycle()
    val today = rememberToday()
    val snackbarHostState = remember { SnackbarHostState() }
    val dark = LocalDarkTheme.current
    val okColor = if (dark) DarkSuccess else Success
    val warnColor = if (dark) DarkWarning else Warning
    val errColor = if (dark) DarkError else MaterialTheme.colorScheme.error
    val templateIndex = WallpaperTemplate.entries.indexOf(settings.wallpaperTemplate) + 1
    val aspect = settings.wallpaperAspect

    val personal = settings.wallpaperTemplate == WallpaperTemplate.CUSTOM
    val caption = if (personal) aspect.sizeLabel else "Mẫu $templateIndex/4 · ${aspect.sizeLabel}"
    var editing by androidx.compose.runtime.saveable.rememberSaveable { androidx.compose.runtime.mutableStateOf(false) }
    if (editing) {
        PhotoEditor(viewModel) { editing = false }
        return
    }
    LaunchedEffect(settings.wallpaperTemplate, settings.wallpaperAspect, today) {
        viewModel.ensurePreview(settings.wallpaperTemplate)
    }
    LaunchedEffect(
        settings.lockscreenShowLunar,
        settings.lockscreenShowCountdown,
        settings.lockscreenShowLeap,
        today,
    ) {
        viewModel.refreshLockscreenPreview()
    }
    LaunchedEffect(Unit) {
        viewModel.refreshStatus()
    }
    LaunchedEffect(state.message) {
        val message = state.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    val statusLabel: String
    val statusColor: Color
    when {
        state.lastLockSet == true -> {
            statusLabel = "Đã đặt khóa"
            statusColor = okColor
        }
        state.lastLockSet == false && state.lastSaved == true -> {
            statusLabel = "Đã lưu ảnh · cần đặt tay"
            statusColor = warnColor
        }
        state.lastLockSet == false && state.lastSaved == false -> {
            statusLabel = "Thất bại"
            statusColor = errColor
        }
        wallpaperStatus.lastResult?.startsWith("Đã đặt ảnh lịch") == true -> {
            statusLabel = "Đã đặt khóa"
            statusColor = okColor
        }
        wallpaperStatus.lastResult?.contains("Ảnh đã được lưu") == true -> {
            statusLabel = "Đã lưu ảnh"
            statusColor = warnColor
        }
        wallpaperStatus.lastResult?.startsWith("Không thể") == true -> {
            statusLabel = "Thất bại"
            statusColor = errColor
        }
        else -> {
            statusLabel = "Chưa có thao tác"
            statusColor = MaterialTheme.colorScheme.onSurfaceVariant
        }
    }
    val lastUpdate = wallpaperStatus.lastDate?.let { raw ->
        runCatching { LocalDate.parse(raw) }.getOrNull()?.let(CalendarFormat::solar) ?: raw
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LichTopBar(
                title = "Ảnh lịch màn hình khóa",
                subtitle = "Xem trước theo tỷ lệ điện thoại",
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = if (dark) DarkSurface else DarkBackground,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Box(
                            modifier = Modifier.padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (state.isLoading && state.bitmap == null) {
                                LoadingState(label = "Đang tạo ảnh lịch…")
                            } else {
                                state.bitmap?.let { bitmap ->
                                    val ratio = aspect.width.toFloat() / aspect.height.toFloat()
                                    val previewModifier = if (aspect.isLandscape) {
                                        Modifier.width(320.dp).aspectRatio(ratio)
                                    } else {
                                        Modifier.height(400.dp).aspectRatio(ratio)
                                    }
                                    Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = "Xem trước ảnh lịch hôm nay",
                                        contentScale = ContentScale.Fit,
                                        modifier = previewModifier
                                            .clip(RoundedCornerShape(20.dp)),
                                    )
                                }
                            }
                        }
                    }
                }
                if (state.isLoading) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = settings.wallpaperTemplate.label,
                        style = MaterialTheme.typography.headlineSmall,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = caption,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = if (personal) "Khi đổi ngày, ảnh nền, màu và vị trí từng dòng vẫn giữ nguyên." else "Vùng an toàn cho đồng hồ khóa được giữ trống ở phía trên.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    OutlinedButton(onClick = { editing = true }, enabled = !state.isLoading) {
                        Text(if (personal) "Chỉnh ảnh và từng dòng" else "Thiết kế với ảnh của tôi")
                    }
                    TextButton(onClick = onOpenTemplates, enabled = !state.isLoading) { Text("Đổi mẫu ảnh →") }
                }
            }
            item {
                SectionCard {
                    Text("Tỷ lệ ảnh lịch", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    ChoiceChipRow(
                        options = WallpaperAspect.entries.toList(),
                        selected = aspect,
                        label = { it.label },
                        onSelect = viewModel::setWallpaperAspect,
                    )
                    Text(
                        text = "Kích thước thật: ${aspect.sizeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                    Text(
                        text = "Ảnh được vẽ đúng khung tỷ lệ đã chọn, giữ nguyên tỷ lệ nền, ấn son và chữ. Lựa chọn được lưu cho lần sau.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = viewModel::applyNow,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Đặt làm màn hình khóa")
                    }
                    OutlinedButton(
                        onClick = viewModel::saveImage,
                        enabled = state.bitmap != null && !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Lưu ảnh vào thư viện")
                    }
                    OutlinedButton(
                        onClick = viewModel::shareImage,
                        enabled = state.bitmap != null && !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Chia sẻ ảnh")
                    }
                }
            }
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Trạng thái hiện tại", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "${settings.wallpaperTemplate.label} · $caption",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Pill(statusLabel, statusColor)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Cập nhật gần nhất",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = lastUpdate ?: "Chưa có lần cập nhật",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                        Text(
                            text = "Kết quả gần nhất",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = wallpaperStatus.lastResult ?: "Chưa có",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(2f),
                        )
                    }
                    Text(
                        text = "Ảnh đã lưu vào thư viện hay chưa sẽ hiển thị đúng theo kết quả thao tác Android thực tế.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            viewModel.setAutoWallpaper(!settings.autoWallpaper)
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Tự động đổi ảnh mỗi ngày", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Ảnh mới được tạo và đặt khi sang ngày mới.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = settings.autoWallpaper,
                            onCheckedChange = viewModel::setAutoWallpaper,
                        )
                    }
                    Text(
                        text = "Cài đặt tự động thay ảnh →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onOpenAutoSettings).padding(top = 8.dp, bottom = 2.dp),
                    )
                }
            }
            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            viewModel.setLockscreenCalendar(!settings.lockscreenCalendar)
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Lịch trên màn hình khóa", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Thanh lịch Âm Dương, Can Chi và đếm ngược lễ/giỗ hiển thị công khai trên màn hình khóa, không cần đổi ảnh nền.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = settings.lockscreenCalendar,
                            onCheckedChange = viewModel::setLockscreenCalendar,
                        )
                    }
                    Text(
                        text = if (settings.lockscreenCalendar) {
                            "Đang bật · tự cập nhật khi sang ngày mới, không tốn pin."
                        } else {
                            "Bật để hiển thị lịch ngay trên màn hình khóa mà không đổi ảnh nền."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Xem trước thanh lịch hôm nay",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(6.dp))
                    val preview = lockscreenPreview
                    if (preview != null) {
                        LockscreenBarPreview(texts = preview)
                    } else {
                        Text(
                            text = "Đang chuẩn bị bản xem trước…",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LockscreenOptionRow(
                        label = "Dòng Âm lịch",
                        checked = settings.lockscreenShowLunar,
                        onCheckedChange = { value ->
                            viewModel.setLockscreenOptions(
                                value,
                                settings.lockscreenShowCountdown,
                                settings.lockscreenShowLeap,
                            )
                        },
                    )
                    LockscreenOptionRow(
                        label = "Dòng đếm ngược",
                        checked = settings.lockscreenShowCountdown,
                        onCheckedChange = { value ->
                            viewModel.setLockscreenOptions(
                                settings.lockscreenShowLunar,
                                value,
                                settings.lockscreenShowLeap,
                            )
                        },
                    )
                    LockscreenOptionRow(
                        label = "Dấu (nhuận)",
                        checked = settings.lockscreenShowLeap,
                        onCheckedChange = { value ->
                            viewModel.setLockscreenOptions(
                                settings.lockscreenShowLunar,
                                settings.lockscreenShowCountdown,
                                value,
                            )
                        },
                    )
                    Text(
                        text = "Ấn đỏ Thứ và ngày Dương luôn hiển thị. Lựa chọn được lưu và giữ nguyên qua các lần cập nhật ban đêm.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }
            item {
                SectionCard {
                    Text("Trạng thái thao tác", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    OperationLegend(
                        symbol = "✓",
                        bg = okColor,
                        text = "Thành công: đã đặt màn hình khóa",
                        highlight = statusLabel == "Đã đặt khóa",
                    )
                    OperationLegend(
                        symbol = "!",
                        bg = warnColor,
                        text = "Thiết bị chặn đặt khóa: đã lưu ảnh, cần đặt thủ công",
                        highlight = statusLabel.startsWith("Đã lưu ảnh"),
                    )
                    OperationLegend(
                        symbol = "×",
                        bg = errColor,
                        text = "Thất bại: chưa lưu được ảnh hoặc chưa đặt được khóa",
                        highlight = statusLabel == "Thất bại",
                    )
                }
            }
            item {
                SectionCard {
                    Text("Ghi chú kỹ thuật", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Màn hình này chỉ hiển thị dữ liệu thật từ WallpaperService, MediaStore và WallpaperManager. Không báo thành công trước khi thao tác hệ thống hoàn tất.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Text(
                        text = "Lần cập nhật đọc từ SharedPreferences “daily_wallpaper”.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            item {
                Text(
                    text = if (personal) "Ảnh riêng chỉ được lưu vào thư viện khi bạn chọn lưu ảnh." else "Một số thiết bị không cho đặt riêng màn hình khóa; khi đó ảnh vẫn được lưu.",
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
private fun OperationLegend(
    symbol: String,
    bg: Color,
    text: String,
    highlight: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(18.dp).background(bg, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = symbol,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (highlight) FontWeight.SemiBold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun LockscreenOptionRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
