package com.lichvannien.giapha.ui.events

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.InfoRow
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.theme.DarkSuccess
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.Success

@Composable
fun EventDetailScreen(
    eventId: String,
    viewModel: EventsViewModel,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    val event = remember(events, eventId) { events.firstOrNull { it.id == eventId } }
    val next = remember(event) { event?.let { viewModel.nextOccurrence(it) } }
    val dark = LocalDarkTheme.current
    val okColor = if (dark) DarkSuccess else Success
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Chi tiết sự kiện",
                subtitle = event?.kind?.label,
                onBack = onBack,
                style = HeritageTopBarStyle.Red,
                actions = {
                    if (event != null) {
                        IconButton(onClick = { onEdit(event.id) }) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Sửa sự kiện")
                        }
                    }
                },
            )
        },
    ) { padding ->
        when {
            !loaded -> LoadingState("Đang tải sự kiện…", Modifier.padding(padding))
            event == null -> EmptyState(
                title = "Không tìm thấy sự kiện",
                body = "Sự kiện này có thể đã bị xóa.",
                actionLabel = "Quay lại",
                onAction = onBack,
                modifier = Modifier.padding(padding),
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    SectionCard(color = MaterialTheme.colorScheme.surfaceVariant) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val badgeDate = next ?: event.solarDate
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    if (badgeDate != null) {
                                        Text(
                                            text = badgeDate.dayOfMonth.toString(),
                                            style = MaterialTheme.typography.titleLarge,
                                        )
                                        Text(
                                            text = "THG ${badgeDate.monthValue}",
                                            style = MaterialTheme.typography.bodySmall,
                                        )
                                    } else {
                                        Text("—", style = MaterialTheme.typography.titleLarge)
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = next?.let { "Lần tới: ${CalendarFormat.solar(it)}" } ?: "Một lần · đã qua",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(Modifier.padding(top = 6.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Pill(event.kind.label, MaterialTheme.colorScheme.secondary)
                                    Pill(
                                        text = if (event.enabled) "Đang bật" else "Đang tắt",
                                        color = if (event.enabled) okColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    SectionCard {
                        Text("Thông tin nhắc nhở", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.padding(top = 4.dp))
                        InfoRow("Loại sự kiện", event.kind.label)
                        InfoRow("Lịch", event.calendarType.label)
                        InfoRow(
                            "Ngày",
                            event.solarDate?.let(CalendarFormat::solar)
                                ?: event.lunarDate?.let {
                                    "${it.day}/${it.month} âm${if (it.isLeapMonth) " nhuận" else ""}"
                                }
                                ?: "Chưa đặt ngày",
                        )
                        InfoRow("Lặp lại", event.repeatRule.label)
                        InfoRow("Nhắc trước", if (event.leadDays > 0) "Trước ${event.leadDays} ngày" else "Đúng ngày")
                        InfoRow("Giờ nhắc", "%02d:%02d".format(event.reminderHour, event.reminderMinute))
                        InfoRow("Trạng thái", if (event.enabled) "Đang bật" else "Đang tắt")
                    }
                }
                if (event.note.isNotBlank()) {
                    item {
                        SectionCard {
                            Text("Ghi chú", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = event.note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                }
                item {
                    SectionCard {
                        Text(
                            text = "Mô hình dữ liệu hiện tại chưa có trường “giờ diễn ra”; giờ hiển thị là giờ nhắc.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onEdit(event.id) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Chỉnh sửa sự kiện")
                        }
                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Xóa sự kiện")
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm && event != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Xóa sự kiện?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = "“${event.title}” và nhắc nhở của sự kiện sẽ bị xóa.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        viewModel.delete(event.id) { onBack() }
                    },
                ) {
                    Text("Xóa", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Hủy") }
            },
        )
    }
}
