package com.lichvannien.giapha.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.theme.DarkError
import com.lichvannien.giapha.ui.theme.DarkSuccess
import com.lichvannien.giapha.ui.theme.DarkWarning
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.Success
import com.lichvannien.giapha.ui.theme.Warning
import kotlinx.coroutines.launch
import java.time.LocalDate

@Composable
fun AutoWallpaperScreen(
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpenTemplates: () -> Unit,
    onOpenPreview: () -> Unit,
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val status by viewModel.wallpaperStatus.collectAsStateWithLifecycle()
    val workStatus by viewModel.workStatus.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val dark = LocalDarkTheme.current
    val okColor = if (dark) DarkSuccess else Success
    val warnColor = if (dark) DarkWarning else Warning
    val errColor = if (dark) DarkError else MaterialTheme.colorScheme.error

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshWallpaperStatus()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) { viewModel.refreshWallpaperStatus() }

    val workLabel = workStatus ?: "Đang kiểm tra…"
    val workColor = when (workLabel) {
        "Đã lên lịch", "Đang chạy", "Đã chạy" -> okColor
        "Chưa lên lịch", "Tạm chờ điều kiện", "Đang kiểm tra…" -> warnColor
        "Lỗi" -> errColor
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val resultText = status.lastResult ?: "Chưa có"
    val resultColor = when {
        resultText.startsWith("Đã đặt ảnh lịch") -> okColor
        resultText.contains("Ảnh đã được lưu") -> warnColor
        resultText.startsWith("Không thể") -> errColor
        else -> MaterialTheme.colorScheme.onSurface
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LichTopBar(
                title = "Tự động thay ảnh",
                subtitle = "WorkManager · cập nhật khi sang ngày mới",
                onBack = onBack,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SectionCard(color = MaterialTheme.colorScheme.surfaceVariant) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            viewModel.setAutoWallpaper(!settings.autoWallpaper) { message ->
                                scope.launch { snackbarHostState.showSnackbar(message) }
                            }
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Tự động thay ảnh mỗi ngày", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                "Ảnh mới được tạo và đặt khi bước sang ngày mới.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (settings.autoWallpaper) {
                                    "Đang bật · sẽ chạy nền, không cần mở ứng dụng."
                                } else {
                                    "Đang tắt · chỉ tạo ảnh khi bạn yêu cầu."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = settings.autoWallpaper,
                            onCheckedChange = { enabled ->
                                viewModel.setAutoWallpaper(enabled) { message ->
                                    scope.launch { snackbarHostState.showSnackbar(message) }
                                }
                            },
                        )
                    }
                }
            }
            item {
                SectionCard {
                    Text("Lịch trình hiện tại", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.padding(top = 6.dp))
                    ScheduleTextRow("Thời điểm cập nhật", "Khi sang ngày mới")
                    ScheduleTapRow("Mẫu ảnh", settings.wallpaperTemplate.label, onTap = onOpenTemplates)
                    SchedulePillRow("Trạng thái WorkManager", workLabel, workColor)
                    ScheduleTextRow(
                        "Lần cập nhật gần nhất",
                        status.lastDate?.let { raw ->
                            runCatching { LocalDate.parse(raw) }.getOrNull()
                                ?.let { "%02d/%02d/%04d".format(it.dayOfMonth, it.monthValue, it.year) }
                                ?: raw
                        } ?: "Chưa có lần cập nhật",
                    )
                    ScheduleTextRow("Kết quả gần nhất", resultText, resultColor)
                    Text(
                        text = "Trạng thái WorkManager cần được đọc thật từ WorkManager.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            viewModel.runWallpaperNow { message ->
                                scope.launch { snackbarHostState.showSnackbar(message) }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Chạy cập nhật ngay")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = onOpenTemplates,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            ),
                        ) {
                            Text("Đổi mẫu ảnh")
                        }
                        OutlinedButton(onClick = onOpenPreview, modifier = Modifier.weight(1f)) {
                            Text("Xem trước ảnh")
                        }
                    }
                }
            }
            item {
                SectionCard {
                    Text("Hướng dẫn khi thiết bị hạn chế", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "• Xiaomi / Redmi / POCO: bật Tự khởi động và tắt tối ưu pin cho ứng dụng nếu ảnh không tự cập nhật sau nửa đêm.\n" +
                            "• Nếu thiết bị chặn đặt màn hình khóa, ảnh vẫn được lưu vào thư viện và ứng dụng sẽ thông báo rõ.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "Không hiển thị “thành công” nếu thao tác Android thực tế chưa xong.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Logic WorkManager hiện tại không bị thay đổi bởi thiết kế này.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleTextRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = valueColor ?: MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.4f),
        )
    }
}

@Composable
private fun ScheduleTapRow(label: String, value: String, onTap: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Surface(
            modifier = Modifier.clickable(onClick = onTap),
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(value, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.width(4.dp))
                Text("→", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun SchedulePillRow(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Pill(value, color)
    }
}
