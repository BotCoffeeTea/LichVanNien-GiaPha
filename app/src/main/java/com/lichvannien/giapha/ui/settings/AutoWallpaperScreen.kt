package com.lichvannien.giapha.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.clickable
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.DisposableEffect
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.SectionCard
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

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.refreshWallpaperStatus()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) { viewModel.refreshWallpaperStatus() }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LichTopBar(
                title = "Tự động thay ảnh",
                subtitle = "Đặt ảnh mới mỗi ngày",
                onBack = onBack,
                style = HeritageTopBarStyle.Navy,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SectionCard {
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
                                "Tạo và đặt ảnh màn hình khóa mới khi sang ngày mới.",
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
                    Spacer(Modifier.padding(top = 4.dp))
                    ScheduleRow("Thời điểm", "Khi sang ngày mới (00:00)")
                    ScheduleRow("Mẫu ảnh", settings.wallpaperTemplate.label, onTap = onOpenTemplates)
                    ScheduleRow("Trạng thái WorkManager", workStatus ?: "Đang kiểm tra…")
                    ScheduleRow(
                        "Lần cập nhật gần nhất",
                        status.lastDate?.let { raw ->
                            runCatching { LocalDate.parse(raw) }.getOrNull()
                                ?.let { "%02d/%02d/%04d".format(it.dayOfMonth, it.monthValue, it.year) }
                                ?: raw
                        } ?: "Chưa có lần cập nhật",
                    )
                    ScheduleRow("Kết quả gần nhất", status.lastResult ?: "Chưa có")
                    Text(
                        text = "Trạng thái WorkManager và lần cập nhật được đọc trực tiếp từ hệ thống, không hiển thị giá trị giả.",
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
                        OutlinedButton(onClick = onOpenTemplates, modifier = Modifier.weight(1f)) {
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
                    Text("Khi thiết bị hạn chế", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Xiaomi / Redmi / POCO (Android 13): bật Tự khởi động cho ứng dụng, đặt Tiết kiệm pin là Không hạn chế và cho phép thông báo để ảnh lịch được cập nhật đều mỗi ngày.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ScheduleRow(label: String, value: String, onTap: (() -> Unit)? = null) {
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
        if (onTap != null) {
            TextButton(onClick = onTap) { Text(value) }
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
