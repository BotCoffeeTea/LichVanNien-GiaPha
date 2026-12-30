package com.lichvannien.giapha.ui.events

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.ui.components.ChoiceChipRow
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.Pill
import java.time.LocalDate

private enum class EventFilter(val label: String) {
    UPCOMING("Sắp tới"),
    ALL("Tất cả"),
    MEMORIAL("Ngày giỗ"),
}

@Composable
fun EventsScreen(
    viewModel: EventsViewModel,
    onOpenEvent: (String) -> Unit,
    onAdd: () -> Unit,
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(EventFilter.UPCOMING) }

    val pairs = remember(events) {
        events.map { it to viewModel.nextOccurrence(it) }
    }
    val filtered = remember(pairs, filter) {
        pairs.filter { (event, occurrence) ->
            when (filter) {
                EventFilter.UPCOMING -> occurrence != null
                EventFilter.ALL -> true
                EventFilter.MEMORIAL -> event.kind == EventKind.MEMORIAL
            }
        }.sortedWith(compareBy({ it.second == null }, { it.second }))
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Sự kiện",
                subtitle = "${events.count { it.enabled }} đang bật · ${events.size} tổng cộng",
                style = HeritageTopBarStyle.Red,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAdd,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Thêm sự kiện")
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            ChoiceChipRow(
                options = EventFilter.entries.toList(),
                selected = filter,
                label = { it.label },
                onSelect = { filter = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            if (filtered.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.Event,
                    title = if (events.isEmpty()) "Chưa có sự kiện" else "Không có sự kiện phù hợp",
                    body = if (events.isEmpty()) {
                        "Thêm ngày giỗ, sinh nhật hoặc việc cần nhắc. Bạn có thể nhắc trước nhiều ngày và chọn giờ."
                    } else {
                        "Thử đổi bộ lọc để xem các sự kiện khác."
                    },
                    actionLabel = if (events.isEmpty()) "Thêm sự kiện" else null,
                    onAction = if (events.isEmpty()) onAdd else null,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(filtered, key = { it.first.id }) { (event, occurrence) ->
                        EventCard(
                            event = event,
                            occurrence = occurrence,
                            onClick = { onOpenEvent(event.id) },
                            onToggle = { enabled -> viewModel.setEnabled(event, enabled) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EventCard(
    event: Event,
    occurrence: LocalDate?,
    onClick: () -> Unit,
    onToggle: (Boolean) -> Unit,
) {
    val kindColor = when (event.kind) {
        EventKind.MEMORIAL -> MaterialTheme.colorScheme.secondary
        EventKind.PERSONAL -> MaterialTheme.colorScheme.primary
        EventKind.OTHER -> MaterialTheme.colorScheme.tertiary
    }
    Surface(
        modifier = Modifier.fillMaxWidth().alpha(if (event.enabled) 1f else 0.58f),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.clickable(onClick = onClick).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (occurrence != null) {
                            Text(
                                text = occurrence.dayOfMonth.toString(),
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = "Thg ${occurrence.monthValue}",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        } else {
                            Text("—", style = MaterialTheme.typography.titleLarge)
                            Text("Đã qua", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = occurrence?.let(CalendarFormat::solar) ?: "Một lần",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (event.note.isNotBlank()) {
                        Text(
                            text = event.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Switch(checked = event.enabled, onCheckedChange = onToggle)
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Pill(event.kind.label, kindColor)
                Pill(event.calendarType.label, MaterialTheme.colorScheme.primary)
                Pill(event.repeatRule.label, MaterialTheme.colorScheme.secondary)
                Pill(event.reminderLabel, MaterialTheme.colorScheme.tertiary)
            }
        }
    }
}
