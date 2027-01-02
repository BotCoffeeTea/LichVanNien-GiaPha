package com.lichvannien.giapha.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.data.model.ThemeMode
import com.lichvannien.giapha.data.model.WallpaperTemplate
import com.lichvannien.giapha.ui.components.ChoiceChipRow
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.events.EventBackupButtons
import com.lichvannien.giapha.ui.theme.DarkSuccess
import com.lichvannien.giapha.ui.theme.DarkWarning
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.Success
import com.lichvannien.giapha.ui.theme.Warning
import kotlinx.coroutines.launch

private val themeOrder = listOf(ThemeMode.LIGHT, ThemeMode.DARK, ThemeMode.SYSTEM)

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onBack: (() -> Unit)? = null,
    onOpenWallpaper: () -> Unit,
    onOpenTemplates: () -> Unit = {},
    onOpenAutoWallpaper: () -> Unit = {},
    onOpenAppearance: () -> Unit = {},
    onOpenPermissions: () -> Unit = {},
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var notificationsEnabled by remember { mutableStateOf(hasNotificationPermission(context)) }
    var exactAlarmAllowed by remember { mutableStateOf(canScheduleExact(context)) }
    var snackMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled = hasNotificationPermission(context)
                exactAlarmAllowed = canScheduleExact(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(snackMessage) {
        val message = snackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        snackMessage = null
    }

    val templateIndex = WallpaperTemplate.entries.indexOf(settings.wallpaperTemplate) + 1

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LichTopBar(
                title = "Cài đặt",
                subtitle = "Giao diện · Ảnh lịch · Quyền hệ thống",
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { SettingsLabel("GIAO DIỆN") }
            item {
                SectionCard {
                    Text("Chế độ hiển thị", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${settings.themeMode.label} · giữ nhận diện đỏ son và navy",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    ChoiceChipRow(
                        options = themeOrder,
                        selected = settings.themeMode,
                        label = { it.label },
                        onSelect = viewModel::setTheme,
                    )
                    Text(
                        text = "Xem trước & chọn giao diện →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onOpenAppearance).padding(top = 8.dp, bottom = 2.dp),
                    )
                }
            }

            item { SettingsLabel("ẢNH LỊCH") }
            item {
                SectionCard {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            viewModel.setAutoWallpaper(!settings.autoWallpaper) { message ->
                                snackMessage = message
                            }
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Tự động thay ảnh mỗi ngày", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tạo và đặt ảnh màn hình khóa khi sang ngày mới",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = settings.autoWallpaper,
                            onCheckedChange = { enabled ->
                                viewModel.setAutoWallpaper(enabled) { message -> snackMessage = message }
                            },
                        )
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            viewModel.setLockscreenCalendar(!settings.lockscreenCalendar) { message ->
                                snackMessage = message
                            }
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Lịch trên màn hình khóa", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Thanh lịch Âm Dương, Can Chi và đếm ngược lễ/giỗ, không cần đổi ảnh nền",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = settings.lockscreenCalendar,
                            onCheckedChange = { enabled ->
                                viewModel.setLockscreenCalendar(enabled) { message -> snackMessage = message }
                            },
                        )
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Mẫu ảnh", style = MaterialTheme.typography.titleMedium)
                            Text(
                                if (settings.wallpaperTemplate == WallpaperTemplate.CUSTOM) "Ảnh của tôi" else "${settings.wallpaperTemplate.label} · Mẫu $templateIndex/4",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "Đổi mẫu →",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable(onClick = onOpenTemplates).padding(6.dp),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "Xem trước ảnh lịch",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable(onClick = onOpenWallpaper).padding(vertical = 4.dp),
                        )
                        Text(
                            text = "Cài đặt tự động →",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clickable(onClick = onOpenAutoWallpaper).padding(vertical = 6.dp),
                        )
                    }
                }
            }

            item { SettingsLabel("THÔNG BÁO & QUYỀN") }
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Quyền thông báo", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Nhắc sự kiện, ngày giỗ, ảnh lịch và lịch màn hình khóa",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Pill(
                            text = if (notificationsEnabled) "Đang bật" else "Chưa cấp",
                            color = if (notificationsEnabled) okColor() else warnColor(),
                        )
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(vertical = 10.dp),
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Nhắc đúng giờ", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Quyền báo thức chính xác của Android",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Pill(
                            text = if (exactAlarmAllowed) "Đang bật" else "Chưa cho phép",
                            color = if (exactAlarmAllowed) okColor() else warnColor(),
                        )
                    }
                    Text(
                        text = "Quản lý thông báo và quyền →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onOpenPermissions).padding(top = 10.dp, bottom = 2.dp),
                    )
                }
            }

            item { SettingsLabel("DỮ LIỆU & THÔNG TIN") }
            item {
                SectionCard {
                    Text("Dữ liệu & thông tin", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Gia phả và sự kiện được lưu cục bộ trên thiết bị.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "Phiên bản 1.0.0 · Không tài khoản, không quảng cáo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        "Sổ Giỗ và Gia phả xuất/nhập JSON, CSV trong tab Gia phả; Sự kiện có thể xuất/nhập tệp JSON bên dưới.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    EventBackupButtons(
                        service = viewModel.backupService,
                        onMessage = { message -> snackMessage = message },
                    )
                }
            }
            item {
                Text(
                    text = "Chính sách quyền riêng tư: dữ liệu chỉ nằm trên thiết bị.",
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
private fun SettingsLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp),
    )
}

@Composable
private fun okColor(): Color = if (LocalDarkTheme.current) DarkSuccess else Success

@Composable
private fun warnColor(): Color = if (LocalDarkTheme.current) DarkWarning else Warning
