package com.lichvannien.giapha.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.theme.DarkError
import com.lichvannien.giapha.ui.theme.DarkSuccess
import com.lichvannien.giapha.ui.theme.DarkWarning
import com.lichvannien.giapha.ui.theme.Divider
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.Success
import com.lichvannien.giapha.ui.theme.Warning
import kotlinx.coroutines.launch

@Composable
fun PermissionsScreen(
    onBack: () -> Unit,
    onOpenEvents: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val dark = LocalDarkTheme.current
    val okColor = if (dark) DarkSuccess else Success
    val warnColor = if (dark) DarkWarning else Warning
    val errColor = if (dark) DarkError else MaterialTheme.colorScheme.primary

    var notificationsEnabled by remember { mutableStateOf(hasNotificationPermission(context)) }
    var exactAlarmAllowed by remember { mutableStateOf(canScheduleExact(context)) }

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

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationsEnabled = granted && hasNotificationPermission(context)
        if (!notificationsEnabled) {
            scope.launch {
                snackbarHostState.showSnackbar(
                    "Quyền thông báo chưa được cấp. Có thể bật lại trong Cài đặt hệ thống.",
                )
            }
        }
    }

    fun showManualHint() {
        scope.launch {
            snackbarHostState.showSnackbar(
                "Không mở được cài đặt hệ thống. Hãy mở Cài đặt > Ứng dụng > Lịch Vạn Niên thủ công.",
            )
        }
    }

    fun requestNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationsEnabled) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else if (!openNotificationSettings(context)) {
            showManualHint()
        }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LichTopBar(
                title = "Thông báo & quyền",
                subtitle = "Android 13 · trạng thái thật từ hệ thống",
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
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Quyền thông báo", style = MaterialTheme.typography.headlineSmall)
                        }
                        Pill(
                            text = if (notificationsEnabled) "Đã cấp" else "Chưa cấp",
                            color = if (notificationsEnabled) okColor else warnColor,
                        )
                    }
                    Text(
                        text = "Cần cho nhắc sự kiện, ngày giỗ và thông báo ảnh lịch.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Text(
                        text = "Trạng thái được đọc lại mỗi lần mở màn hình.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = { requestNotification() },
                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    ) {
                        Text(if (notificationsEnabled) "Mở cài đặt thông báo" else "Cấp quyền thông báo")
                    }
                    Text(
                        text = "Nếu chưa cấp, nút sẽ đổi thành “Cấp quyền thông báo”.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Báo thức chính xác", style = MaterialTheme.typography.headlineSmall)
                        }
                        Pill(
                            text = if (exactAlarmAllowed) "Đã cấp" else "Chưa cho phép",
                            color = if (exactAlarmAllowed) okColor else warnColor,
                        )
                    }
                    Text(
                        text = "Nếu chưa cấp, nhắc có thể trễ vài phút do tiết kiệm pin.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Text(
                        text = "Mở màn hình hệ thống để cấp quyền “Báo thức & nhắc nhở”.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!exactAlarmAllowed) {
                        Button(
                            onClick = { if (!openExactAlarmSettings(context)) showManualHint() },
                            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                        ) {
                            Text("Cho phép báo thức")
                        }
                        Text(
                            text = "Sau khi trở lại màn hình, trạng thái sẽ tự cập nhật.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
            item {
                SectionCard {
                    Text("Nhắc sự kiện & ngày giỗ", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Bật/tắt theo từng sự kiện trong tab Sự kiện.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Text(
                        text = "Chưa có công tắc chung theo loại trong mô hình hiện tại.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Mở tab Sự kiện →",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onOpenEvents).padding(top = 8.dp, bottom = 2.dp),
                    )
                }
            }
            item {
                SectionCard {
                    Text("Bốn trạng thái quyền", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.padding(top = 6.dp))
                    LegendLine(Divider, "Chưa yêu cầu")
                    LegendLine(warnColor, "Đã từ chối · gợi ý mở cài đặt hệ thống")
                    LegendLine(okColor, "Đã cấp · hiển thị trạng thái đang bật")
                    LegendLine(errColor, "Bị hệ thống hạn chế · giải thích và mở cài đặt")
                    Text(
                        text = "Không hiển thị đã cấp khi hệ thống thực tế chưa cấp.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            item {
                Text(
                    text = "Xiaomi / Redmi / POCO: bật Tự khởi động để nhắc sau reboot.",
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
private fun LegendLine(dotColor: Color, text: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).background(dotColor, CircleShape))
        Spacer(Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
