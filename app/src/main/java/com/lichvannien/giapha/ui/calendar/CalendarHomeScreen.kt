package com.lichvannien.giapha.ui.calendar

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.HolidayOccurrence
import com.lichvannien.giapha.data.model.EventKind
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.SectionCard
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private data class UpcomingRow(
    val date: LocalDate,
    val title: String,
    val label: String,
    val isHoliday: Boolean,
)

private val earliestMonth = YearMonth.of(CALENDAR_MIN_YEAR, 1)
private val latestMonth = YearMonth.of(CALENDAR_MAX_YEAR, 12)

@Composable
fun CalendarHomeScreen(
    viewModel: CalendarViewModel,
    onOpenDay: (LocalDate) -> Unit,
    onOpenMonthObservances: (YearMonth) -> Unit,
    onOpenWallpaper: () -> Unit,
    onOpenPrayers: () -> Unit,
    onAddEvent: (LocalDate) -> Unit,
    onOpenEvents: () -> Unit,
) {
    var today by remember { mutableStateOf(LocalDate.now()) }
    var selectedMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var showMonthPicker by remember { mutableStateOf(false) }
    val events by viewModel.events.collectAsStateWithLifecycle()
    val gioBook by viewModel.gioBook.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        viewModel.refresh()
        today = LocalDate.now()
    }

    // Keeps "today", the highlighted day and the open month correct when the app stays alive
    // across midnight and the user returns to this screen later.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refresh()
                val now = LocalDate.now()
                if (now != today) {
                    if (selectedMonth == YearMonth.from(today)) selectedMonth = YearMonth.from(now)
                    today = now
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val todayInfo = remember(today) { viewModel.dayInfo(today) }
    val holidays = remember(selectedMonth) { viewModel.holidaysForMonth(selectedMonth) }
    val eventDates = remember(selectedMonth, events) { viewModel.eventDatesInMonth(selectedMonth) }
    val upcoming = remember(today, events) { viewModel.upcomingEvents(4, today) }
    val upcomingHolidays = remember(today) { viewModel.upcomingHolidays(today, 3) }
    val upcomingAnniversaries = remember(today, gioBook, events) { viewModel.upcomingAnniversaries(today) }
    val upcomingRows = remember(today, upcoming, upcomingHolidays, upcomingAnniversaries) {
        val rows = mutableListOf<UpcomingRow>()
        upcoming.forEach { item ->
            val label = if (item.event.kind == EventKind.MEMORIAL) "Ngày giỗ" else "Sự kiện"
            rows += UpcomingRow(item.date, item.event.title, label, false)
        }
        upcomingHolidays.forEach { (date, holiday) ->
            rows += UpcomingRow(date, holiday.name, "Ngày lễ", true)
        }
        upcomingAnniversaries.forEach { item ->
            rows += UpcomingRow(item.date, item.title, "Ngày giỗ", false)
        }
        rows.sortedBy { it.date }.take(4)
    }
    val selectedTitle = todayInfo.holidays.firstOrNull()?.name
        ?: "${todayInfo.lunar.day}/${todayInfo.lunar.month} âm lịch"

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Lịch Vạn Niên",
                subtitle = "GÌN GIỮ TRUYỀN THỐNG",
                style = HeritageTopBarStyle.Navy,
                emblem = true,
                actions = {
                    IconButton(onClick = onOpenWallpaper) {
                        Icon(Icons.Outlined.PhotoCamera, contentDescription = "Ảnh lịch màn hình khóa")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = {
                            selectedMonth = selectedMonth.minusMonths(1).coerceAtLeast(earliestMonth)
                        }) {
                            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Tháng trước")
                        }
                        Text(
                            text = "Tháng ${selectedMonth.monthValue} · ${selectedMonth.year}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showMonthPicker = true }
                                .padding(vertical = 8.dp),
                        )
                        IconButton(onClick = {
                            selectedMonth = selectedMonth.plusMonths(1).coerceAtMost(latestMonth)
                        }) {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "Tháng sau")
                        }
                        Surface(
                            modifier = Modifier.clickable { selectedMonth = YearMonth.from(today) },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ) {
                            Text(
                                text = "Hôm nay",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                }
            }
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenMonthObservances(selectedMonth) },
                    shape = RoundedCornerShape(13.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Outlined.Event,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Lễ & Giỗ trong tháng ${selectedMonth.monthValue}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Xem ngày lễ, sự kiện và ngày giỗ trong tháng",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            Icons.Outlined.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    MonthGrid(
                        month = selectedMonth,
                        today = today,
                        highlightDate = today,
                        holidays = holidays,
                        eventDates = eventDates,
                        onSelect = onOpenDay,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                    )
                }
            }
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenDay(today) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            text = "NGÀY ĐANG CHỌN",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.padding(top = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = today.dayOfMonth.toString(),
                                style = MaterialTheme.typography.displayLarge,
                                fontSize = 58.sp,
                                lineHeight = 62.sp,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = selectedTitle,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${todayInfo.weekday} · Tháng ${today.monthValue}, ${today.year}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary,
                                )
                                Text(
                                    text = "Ngày ${todayInfo.dayCanChi} · Tiết ${todayInfo.solarTerm}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary,
                                )
                            }
                        }
                        if (todayInfo.auspiciousHours.isNotEmpty()) {
                            Text(
                                text = "Giờ hoàng đạo: " +
                                    todayInfo.auspiciousHours.joinToString(" · ") { it.branch },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        Text(
                            text = "Xem chi tiết ngày  →",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Sắp tới",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f),
                    )
                    if (upcomingRows.isNotEmpty()) {
                        Text(
                            text = "Tất cả",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable(onClick = onOpenEvents).padding(6.dp),
                        )
                    }
                }
            }
            item {
                if (upcomingRows.isEmpty()) {
                    SectionCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Chưa có sự kiện nào", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Thêm giỗ, sinh nhật hoặc việc cần nhắc.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TextButton(onClick = { onAddEvent(today) }) { Text("Thêm") }
                        }
                    }
                } else {
                    SectionCard {
                        upcomingRows.forEachIndexed { index, row ->
                            UpcomingRowItem(row, today, onClick = { onOpenDay(row.date) })
                            if (index != upcomingRows.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMonthPicker) {
        MonthYearPickerDialog(
            initial = selectedMonth,
            today = YearMonth.from(today),
            onDismiss = { showMonthPicker = false },
            onConfirm = { chosen ->
                selectedMonth = chosen
                showMonthPicker = false
            },
        )
    }
}

@Composable
private fun UpcomingRowItem(row: UpcomingRow, today: LocalDate, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (row.isHoliday) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.secondary,
            contentColor = if (row.isHoliday) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSecondary,
        ) {
            Column(
                modifier = Modifier.width(46.dp).padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = row.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "THG ${row.date.monthValue}",
                    style = MaterialTheme.typography.labelMedium,
                    fontSize = 8.sp,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = row.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            val days = ChronoUnit.DAYS.between(today, row.date)
            val dayText = when {
                days <= 0L -> "Hôm nay"
                else -> "Còn $days ngày"
            }
            Text(
                text = "$dayText · ${row.label}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
