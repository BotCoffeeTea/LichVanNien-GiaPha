package com.lichvannien.giapha.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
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

@Composable
fun PermissionsScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val dark = LocalDarkTheme.current
    val okColor = if (dark) DarkSuccess else Success
    val warnColor = if (dark) DarkWarning else Warning
    val errColor = if (dark) DarkError else MaterialTheme.colorScheme.error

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
                subtitle = "Điều khiển quyền hệ thống",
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Quyền thông báo", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Cần để nhắc giỗ, sinh nhật và thông báo ảnh lịch.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Pill(
                            text = if (notificationsEnabled) "Đã cấp" else "Chưa cấp",
                            color = if (notificationsEnabled) okColor else warnColor,
                        )
                    }
                    Spacer(Modifier.padding(top = 6.dp))
                    Text(
                        text = "Trạng thái quyền được đọc trực tiếp từ Android và cập nhật khi bạn quay lại màn hình.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.padding(top = 10.dp))
                    Button(onClick = { requestNotification() }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (notificationsEnabled) "Mở cài đặt thông báo" else "Yêu cầu quyền thông báo")
                    }
                    if (notificationsEnabled) {
                        OutlinedButton(
                            onClick = { if (!openNotificationSettings(context)) showManualHint() },
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        ) {
                            Text("Mở cài đặt thông báo")
                        }
                    }
                }
            }
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Báo thức chính xác", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "Giúp nhắc đúng giờ đã hẹn; thiếu quyền có thể trễ vài phút.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Pill(
                            text = if (exactAlarmAllowed) "Đã cấp" else "Chưa cấp",
                            color = if (exactAlarmAllowed) okColor else warnColor,
                        )
                    }
                    if (!exactAlarmAllowed) {
                        Spacer(Modifier.padding(top = 10.dp))
                        Button(
                            onClick = { if (!openExactAlarmSettings(context)) showManualHint() },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Cho phép báo thức chính xác")
                        }
                        Text(
                            text = "Trên Android 13, mở Cài đặt > Ứng dụng > Lịch Vạn Niên > Báo thức và nhắc nhở.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
            item {
                SectionCard {
                    Text("Nhắc sự kiện & ngày giỗ", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "Bật/tắt nhắc theo từng sự kiện trong tab Sự kiện. Mô hình hiện tại chưa có công tắc chung theo loại sự kiện.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            item {
                SectionCard {
                    Text("Bốn trạng thái quyền", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.padding(top = 6.dp))
                    PermissionLegend(warnColor, "Chưa yêu cầu", "Bạn chưa bấm cấp quyền lần nào.")
                    PermissionLegend(errColor, "Đã từ chối", "Bạn đã từ chối hoặc tắt trong cài đặt hệ thống.")
                    PermissionLegend(okColor, "Đã cấp", "Ứng dụng đang có quyền hoạt động.")
                    PermissionLegend(warnColor, "Bị hệ thống hạn chế", "Hệ thống hoặc hãng đang tạm hoãn thông báo/báo thức.")
                }
            }
            item {
                SectionCard {
                    Text("Lưu ý cho Xiaomi / Redmi / POCO (Android 13)", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = "• Bật Tự khởi động cho ứng dụng.\n" +
                            "• Đặt Tiết kiệm pin là Không hạn chế.\n" +
                            "• Cho phép thông báo và báo thức chính xác.\n" +
                            "• Nếu nhắc không kêu, kiểm tra mục Thông báo > Lịch Vạn Niên trong cài đặt máy.",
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
private fun PermissionLegend(dotColor: Color, title: String, detail: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(10.dp).background(dotColor, CircleShape))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
