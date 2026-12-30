package com.lichvannien.giapha.ui.calendar

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Wallpaper
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.calendar.DayInfo
import com.lichvannien.giapha.core.calendar.HolidayOccurrence
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.components.SectionTitle
import com.lichvannien.giapha.ui.theme.AntiquePaper
import com.lichvannien.giapha.ui.theme.CinnabarRed
import com.lichvannien.giapha.ui.theme.DeepNavy
import com.lichvannien.giapha.ui.theme.LightPaper
import com.lichvannien.giapha.ui.theme.NavyBlue
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarHomeScreen(
    viewModel: CalendarViewModel,
    onOpenDay: (LocalDate) -> Unit,
    onOpenWallpaper: () -> Unit,
    onOpenPrayers: () -> Unit,
    onAddEvent: (LocalDate) -> Unit,
    onOpenEvents: () -> Unit,
) {
    var today by remember { mutableStateOf(LocalDate.now()) }
    var selectedMonth by remember { mutableStateOf(YearMonth.from(today)) }
    var showMonthPicker by remember { mutableStateOf(false) }
    val events by viewModel.events.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refresh()
        today = LocalDate.now()
    }

    val todayInfo = remember(today) { viewModel.dayInfo(today) }
    val holidays = remember(selectedMonth) { viewModel.holidaysForMonth(selectedMonth) }
    val eventDates = remember(selectedMonth, events) { viewModel.eventDatesInMonth(selectedMonth) }
    val upcoming = remember(today, events) { viewModel.upcomingEvents(4, today) }
    val upcomingHolidays = remember(today) { viewModel.upcomingHolidays(today, 3) }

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
                        Icon(Icons.Outlined.Wallpaper, contentDescription = "Ảnh lịch màn hình khóa")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { TodayHeroCard(todayInfo, onClick = { onOpenDay(today) }) }
            item {
                QuickActions(
                    onOpenWallpaper = onOpenWallpaper,
                    onOpenPrayers = onOpenPrayers,
                    onAddEvent = { onAddEvent(today) },
                    onOpenEvents = onOpenEvents,
                )
            }
            item {
                SectionCard {
                    MonthHeader(
                        month = selectedMonth,
                        onPrevious = { selectedMonth = selectedMonth.minusMonths(1) },
                        onNext = { selectedMonth = selectedMonth.plusMonths(1) },
                        onToday = { selectedMonth = YearMonth.from(today) },
                        onOpenPicker = { showMonthPicker = true },
                    )
                    MonthGrid(
                        month = selectedMonth,
                        today = today,
                        highlightDate = today,
                        holidays = holidays,
                        eventDates = eventDates,
                        onSelect = onOpenDay,
                    )
                }
            }
            item {
                SectionTitle(
                    text = "Sắp tới",
                    trailing = {
                        if (upcoming.isNotEmpty()) {
                            TextButton(onClick = onOpenEvents) { Text("Tất cả") }
                        }
                    },
                )
            }
            item {
                if (upcoming.isEmpty()) {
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
                        upcoming.forEachIndexed { index, item ->
                            UpcomingEventRow(item, onClick = { onOpenDay(item.date) })
                            if (index != upcoming.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }
            if (upcomingHolidays.isNotEmpty()) {
                item { SectionTitle(text = "Ngày lễ gần") }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(upcomingHolidays, key = { "${it.date}-${it.holiday.name}" }) { holiday ->
                            HolidayCard(holiday, onClick = { onOpenDay(holiday.date) })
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
private fun TodayHeroCard(info: DayInfo, onClick: () -> Unit) {
    val shape = MaterialTheme.shapes.extraLarge
    Surface(
        modifier = Modifier.fillMaxWidth().clip(shape).clickable(onClick = onClick),
        shape = shape,
        color = DeepNavy,
    ) {
        Box(
            Modifier
                .background(Brush.linearGradient(listOf(NavyBlue, DeepNavy)))
                .drawBehind {
                    drawCircle(
                        color = AntiquePaper.copy(alpha = 0.10f),
                        radius = size.minDimension * 0.55f,
                        center = Offset(size.width * 0.92f, size.height * 0.05f),
                    )
                    drawCircle(
                        color = CinnabarRed.copy(alpha = 0.16f),
                        radius = size.minDimension * 0.42f,
                        center = Offset(size.width * 0.05f, size.height * 1.0f),
                    )
                }
                .padding(18.dp),
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "HÔM NAY",
                        style = MaterialTheme.typography.labelMedium,
                        color = AntiquePaper,
                        letterSpacing = 1.4.sp,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = info.weekday,
                        style = MaterialTheme.typography.bodySmall,
                        color = AntiquePaper.copy(alpha = 0.9f),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = info.date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        color = LightPaper,
                        fontSize = 70.sp,
                        lineHeight = 72.sp,
                    )
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = "${info.lunar.day}/${info.lunar.month} âm${if (info.lunar.isLeapMonth) " nhuận" else ""}",
                            style = MaterialTheme.typography.headlineSmall,
                            color = LightPaper,
                        )
                        Text(
                            text = "Tháng ${info.date.monthValue} · ${info.date.year}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LightPaper.copy(alpha = 0.78f),
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Ngày ${info.dayCanChi}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightPaper.copy(alpha = 0.95f),
                        )
                        Text(
                            text = "Tiết ${info.solarTerm} · ${info.monthCanChi}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LightPaper.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (info.holidays.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Surface(
                        color = CinnabarRed,
                        contentColor = LightPaper,
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = info.holidays.joinToString(" · ") { it.name },
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Xem chi tiết ngày",
                        style = MaterialTheme.typography.labelLarge,
                        color = LightPaper.copy(alpha = 0.9f),
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = LightPaper.copy(alpha = 0.9f),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "Giờ tốt: ${info.auspiciousHours.take(3).joinToString(" · ") { it.branch }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LightPaper.copy(alpha = 0.72f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickActions(
    onOpenWallpaper: () -> Unit,
    onOpenPrayers: () -> Unit,
    onAddEvent: () -> Unit,
    onOpenEvents: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        QuickAction("Ảnh khóa", Icons.Outlined.Lock, onOpenWallpaper, Modifier.weight(1f))
        QuickAction("Văn khấn", Icons.Outlined.MenuBook, onOpenPrayers, Modifier.weight(1f))
        QuickAction("Thêm nhắc", Icons.Outlined.Add, onAddEvent, Modifier.weight(1f))
        QuickAction("Sự kiện", Icons.Outlined.Event, onOpenEvents, Modifier.weight(1f))
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun MonthHeader(
    month: YearMonth,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    onOpenPicker: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Tháng trước")
        }
        Text(
            text = "Tháng ${month.monthValue} · ${month.year}",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f).clickable(onClick = onOpenPicker),
            textAlign = TextAlign.Center,
        )
        IconButton(onClick = onNext) {
            Icon(Icons.Outlined.ChevronRight, contentDescription = "Tháng sau")
        }
        TextButton(onClick = onToday) { Text("Hôm nay") }
    }
}

@Composable
private fun UpcomingEventRow(item: UpcomingEvent, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.width(48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = item.date.dayOfMonth.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "Thg ${item.date.monthValue}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = item.event.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${CalendarFormat.solar(item.date)} · ${item.event.reminderLabel}",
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

@Composable
private fun HolidayCard(holiday: HolidayOccurrence, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.width(172.dp).clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Pill("Ngày lễ")
            Text(
                text = holiday.holiday.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = CalendarFormat.solar(holiday.date),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
