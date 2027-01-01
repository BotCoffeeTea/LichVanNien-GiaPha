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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.events.EventMonthFilter
import com.lichvannien.giapha.data.model.CalendarType
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.data.model.RepeatRule
import com.lichvannien.giapha.ui.calendar.MonthYearPickerDialog
import com.lichvannien.giapha.ui.components.ChoiceChipRow
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.HeritageTextField
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.rememberToday
import com.lichvannien.giapha.ui.theme.Success
import com.lichvannien.giapha.ui.theme.Warning
import com.lichviet.offline.data.VietnameseSearch
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private enum class EventFilter(val label: String) {
    ALL("Tất cả"),
    UPCOMING("Sắp tới"),
    PAST("Đã qua"),
    LUNAR("Âm lịch"),
    SOLAR("Dương lịch"),
}

@Composable
fun EventsScreen(
    viewModel: EventsViewModel,
    onOpenEvent: (String) -> Unit,
    onAdd: () -> Unit,
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    val today = rememberToday()
    val currentMonth = YearMonth.from(today)
    var filter by remember { mutableStateOf(EventFilter.UPCOMING) }
    var monthFilter by remember { mutableStateOf<YearMonth?>(null) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val pairs = remember(events, today) {
        events.map { it to viewModel.nextOccurrence(it, today) }
    }
    val filtered = remember(pairs, filter, monthFilter, query) {
        pairs.filter { (event, occurrence) ->
            val matchesType = when (filter) {
                EventFilter.ALL -> true
                EventFilter.UPCOMING -> occurrence != null
                EventFilter.PAST -> occurrence == null
                EventFilter.LUNAR -> event.calendarType == CalendarType.LUNAR
                EventFilter.SOLAR -> event.calendarType == CalendarType.SOLAR
            }
            matchesType &&
                EventMonthFilter.matches(occurrence, monthFilter) &&
                VietnameseSearch.matchesAny(query, event.title, event.note)
        }.sortedWith(compareBy({ it.second == null }, { it.second }))
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LichTopBar(
                title = "Sự kiện & Nhắc nhở",
                subtitle = "${events.count { it.enabled }} đang bật · ${events.size} tổng cộng",
                style = HeritageTopBarStyle.Red,
                actions = {
                    IconButton(onClick = onAdd) {
                        Icon(Icons.Outlined.Add, contentDescription = "Thêm sự kiện")
                    }
                },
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
            HeritageTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = "Tìm sự kiện theo tên hoặc ghi chú…",
                leadingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = null)
                },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Khớp ${filtered.size}/${events.size} sự kiện",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                if (query.isNotBlank()) {
                    TextButton(onClick = { query = "" }) { Text("Xóa từ khóa") }
                }
            }
            ChoiceChipRow(
                options = EventFilter.entries.toList(),
                selected = filter,
                label = { it.label },
                onSelect = { filter = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )
            EventMonthFilterRow(
                currentMonth = currentMonth,
                selectedMonth = monthFilter,
                onSelectThisMonth = {
                    monthFilter = if (monthFilter == currentMonth) null else currentMonth
                },
                onPickMonth = { showMonthPicker = true },
                onClear = { monthFilter = null },
            )
            EventBackupButtons(
                service = viewModel.backupService,
                onMessage = { message -> scope.launch { snackbarHostState.showSnackbar(message) } },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
            if (filtered.isEmpty()) {
                val activeMonth = monthFilter
                if (activeMonth != null) {
                    val monthLabel = EventMonthFilter.label(activeMonth)
                    EmptyState(
                        icon = Icons.Outlined.Event,
                        title = "Không có sự kiện trong $monthLabel",
                        body = "Không có sự kiện nào rơi vào $monthLabel với bộ lọc đang chọn (kể cả sự kiện lặp hằng năm).",
                        actionLabel = "Xóa lọc tháng",
                        onAction = { monthFilter = null },
                    )
                } else {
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
                }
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
                    item {
                        Text(
                            text = "Chạm vào thẻ để xem chi tiết sự kiện",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }

    if (showMonthPicker) {
        MonthYearPickerDialog(
            initial = monthFilter ?: currentMonth,
            today = currentMonth,
            onDismiss = { showMonthPicker = false },
            onConfirm = { picked ->
                monthFilter = picked
                showMonthPicker = false
            },
        )
    }
}

@Composable
private fun EventMonthFilterRow(
    currentMonth: YearMonth,
    selectedMonth: YearMonth?,
    onSelectThisMonth: () -> Unit,
    onPickMonth: () -> Unit,
    onClear: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterChip(
            selected = selectedMonth == currentMonth,
            onClick = onSelectThisMonth,
            label = { Text("Tháng này") },
            shape = RoundedCornerShape(50),
            colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surface,
                labelColor = MaterialTheme.colorScheme.secondary,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = selectedMonth == currentMonth,
                borderColor = MaterialTheme.colorScheme.outline,
                selectedBorderColor = MaterialTheme.colorScheme.primary,
            ),
        )
        val customMonth = selectedMonth != null && selectedMonth != currentMonth
        FilterChip(
            selected = customMonth,
            onClick = onPickMonth,
            label = {
                Text(
                    selectedMonth?.let { "${EventMonthFilter.label(it)} ▾" } ?: "Chọn tháng ▾",
                )
            },
            shape = RoundedCornerShape(50),
            colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surface,
                labelColor = MaterialTheme.colorScheme.secondary,
                selectedContainerColor = MaterialTheme.colorScheme.primary,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
            border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = customMonth,
                borderColor = MaterialTheme.colorScheme.outline,
                selectedBorderColor = MaterialTheme.colorScheme.primary,
            ),
        )
        if (selectedMonth != null) {
            TextButton(onClick = onClear) { Text("Xóa lọc tháng") }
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
    val isPast = occurrence == null
    val badgeDate = occurrence ?: event.solarDate
    val lunarDate = event.lunarDate
    val isLunar = event.calendarType == CalendarType.LUNAR && lunarDate != null
    val kindColor = when (event.kind) {
        EventKind.PERSONAL -> MaterialTheme.colorScheme.primary
        EventKind.MEMORIAL -> Warning
        EventKind.OTHER -> MaterialTheme.colorScheme.tertiary
    }
    Surface(
        modifier = Modifier.fillMaxWidth().alpha(if (event.enabled) 1f else 0.58f),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.clickable(onClick = onClick).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (event.enabled && !isPast) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Column(
                        modifier = Modifier.width(56.dp).padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        when {
                            isLunar && lunarDate != null -> {
                                Text(
                                    text = "${lunarDate.day}/${lunarDate.month}",
                                    style = MaterialTheme.typography.headlineSmall,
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
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "THG ${badgeDate.monthValue}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontSize = 8.sp,
                                )
                            }
                            else -> Text("—", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isPast || !event.enabled) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = eventDateSummary(event, occurrence),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Switch(checked = event.enabled, onCheckedChange = onToggle)
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Pill(event.kind.label, kindColor)
                Pill(
                    event.calendarType.label,
                    if (event.calendarType == CalendarType.LUNAR) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.secondary,
                )
                Pill(event.repeatRule.label, Warning)
                Pill(event.reminderLabel, Success)
            }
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
    }
}

private fun eventDateSummary(event: Event, occurrence: LocalDate?): String {
    if (occurrence != null) {
        val days = ChronoUnit.DAYS.between(LocalDate.now(), occurrence)
        val lead = if (days <= 0L) "Hôm nay" else "Còn $days ngày"
        return "$lead · ${CalendarFormat.solar(occurrence)}"
    }
    val base = event.solarDate?.let(CalendarFormat::solar)
        ?: event.lunarDate?.let { "${it.day}/${it.month} âm lịch" }
        ?: "Chưa có ngày"
    return "Đã qua · $base"
}
