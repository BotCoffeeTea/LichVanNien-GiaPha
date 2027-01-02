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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.RepeatRule
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.InfoRow
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.components.rememberToday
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
    val today = rememberToday()
    val event = remember(events, eventId) { events.firstOrNull { it.id == eventId } }
    val next = remember(event, today) { event?.let { viewModel.nextOccurrence(it, today) } }
    val dark = LocalDarkTheme.current
    val okColor = if (dark) DarkSuccess else Success
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Chi tiết sự kiện",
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
            !loaded -> LoadingState(modifier = Modifier.padding(padding), label = "Đang tải sự kiện…")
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
                    EventHero(event, next, okColor, dark)
                }
                item {
                    SectionCard {
                        Text("Thông tin nhắc nhở", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.padding(top = 6.dp))
                        InfoRow("Ngày diễn ra", occurrenceLabel(event))
                        InfoRow("Lịch", event.calendarType.label)
                        InfoRow(
                            "Nhắc trước",
                            if (event.leadDays > 0) "${event.leadDays} ngày" else "Đúng ngày",
                        )
                        InfoRow("Giờ nhắc", "%02d:%02d".format(event.reminderHour, event.reminderMinute))
                        InfoRow("Ghi chú", event.note.ifBlank { "Không có" })
                        InfoRow("Múi giờ", "Theo thiết bị")
                    }
                }
                item {
                    SectionCard {
                        Text("Lưu ý dữ liệu", style = MaterialTheme.typography.headlineSmall)
                        Text(
                            text = "Mô hình sự kiện hiện có ngày, chu kỳ lặp, nhắc trước, giờ nhắc và ghi chú; chưa có trường “giờ diễn ra” riêng.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
                item {
                    Button(
                        onClick = { onEdit(event.id) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Chỉnh sửa sự kiện")
                    }
                }
                item {
                    Column(Modifier.fillMaxWidth()) {
                        TextButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Xóa sự kiện", color = MaterialTheme.colorScheme.primary)
                        }
                        Text(
                            text = "Xóa sẽ hỏi xác nhận trước khi thực hiện.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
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
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Giữ lại") }
            },
        )
    }
}

@Composable
private fun EventHero(event: Event, next: java.time.LocalDate?, okColor: androidx.compose.ui.graphics.Color, dark: Boolean) {
    val badgeDate = next ?: event.solarDate
    val lunarDate = event.lunarDate
    SectionCard(color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Column(
                    modifier = Modifier.width(64.dp).padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    when {
                        event.calendarType == CalendarType.LUNAR && lunarDate != null -> {
                            Text(
                                text = "${lunarDate.day}/${lunarDate.month}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                            Text(
                                text = "ÂM LỊCH",
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 8.sp,
                            )
                        }
                        badgeDate != null -> {
                            Text(
                                text = badgeDate.dayOfMonth.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "THÁNG ${badgeDate.monthValue}",
                                style = MaterialTheme.typography.labelMedium,
                                fontSize = 8.sp,
                            )
                        }
                        else -> Text("—", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = listOf(event.kind.label, event.calendarType.label, event.repeatRule.label)
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.padding(top = 6.dp))
                Pill(
                    text = if (event.enabled) "Đang bật" else "Đang tắt",
                    color = if (event.enabled) okColor else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (event.note.isNotBlank()) {
            Text(
                text = event.note,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
        Text(
            text = if (event.repeatRule == RepeatRule.ANNUAL) {
                "Sự kiện lặp lại vào ngày ${shortDate(event)} hằng năm."
            } else {
                "Sự kiện diễn ra một lần."
            },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

private fun shortDate(event: Event): String {
    event.solarDate?.let { return "%02d/%02d".format(it.dayOfMonth, it.monthValue) }
    event.lunarDate?.let { return "${it.day}/${it.month} âm" }
    return "—"
}

private fun occurrenceLabel(event: Event): String {
    val base = shortDate(event)
    return when {
        base == "—" -> "Chưa đặt ngày"
        event.repeatRule == RepeatRule.ANNUAL -> "$base hằng năm"
        else -> "$base một lần"
    }
}
