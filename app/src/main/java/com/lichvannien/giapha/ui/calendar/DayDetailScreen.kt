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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.calendar.DayInfo
import com.lichvannien.giapha.core.calendar.Holiday
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.components.SectionTitle
import java.time.LocalDate

@Composable
fun DayDetailScreen(
    initialDate: LocalDate,
    viewModel: CalendarViewModel,
    onBack: () -> Unit,
    onAddEvent: (LocalDate) -> Unit,
    onEditEvent: (String) -> Unit,
    onOpenPrayer: (String) -> Unit,
) {
    var date by remember(initialDate) { mutableStateOf(initialDate) }
    var selectedHoliday by remember { mutableStateOf<Holiday?>(null) }
    val events by viewModel.events.collectAsStateWithLifecycle()
    val info = remember(date) { viewModel.dayInfo(date) }
    val dayEvents = remember(date, events) {
        events.filter { it.enabled && EventSchedule.occursOn(it, date) }
    }
    val prayer = remember(date) { suggestPrayer(info) }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = CalendarFormat.solar(date),
                subtitle = CalendarFormat.weekday(date),
                onBack = onBack,
                style = HeritageTopBarStyle.Red,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { DayHero(info) }

            info.holidays.forEach { holiday ->
                item {
                    SectionCard {
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { selectedHoliday = holiday },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Pill("Ngày lễ", MaterialTheme.colorScheme.secondary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = holiday.name,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                            Icon(
                                Icons.Outlined.ChevronRight,
                                contentDescription = "Xem chi tiết ngày lễ",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (holiday.note.isNotBlank()) {
                            Text(
                                text = holiday.note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                    }
                }
            }

            item {
                SectionCard {
                    SectionTitle("Giờ hoàng đạo")
                    Spacer(Modifier.size(8.dp))
                    info.auspiciousHours.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { hour ->
                                AuspiciousHourCard(hour, Modifier.weight(1f))
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            item {
                SectionTitle(
                    text = "Sự kiện trong ngày",
                    trailing = {
                        TextButton(onClick = { onAddEvent(date) }) { Text("Thêm") }
                    },
                )
            }
            item {
                if (dayEvents.isEmpty()) {
                    SectionCard {
                        Text(
                            text = "Chưa có sự kiện nào trong ngày này.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    SectionCard {
                        dayEvents.forEachIndexed { index, event ->
                            DayEventRow(event, onClick = { onEditEvent(event.id) })
                            if (index != dayEvents.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }

            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ) {
                            Icon(
                                Icons.Outlined.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.padding(10.dp).size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Văn khấn gợi ý", style = MaterialTheme.typography.titleMedium)
                            Text(
                                prayer.second,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.size(10.dp))
                    OutlinedButton(
                        onClick = { onOpenPrayer(prayer.first) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Đọc văn khấn")
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { date = date.minusDays(1) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.ChevronLeft, contentDescription = null)
                        Spacer(Modifier.width(4.dp))
                        Text("Ngày trước")
                    }
                    Button(
                        onClick = { date = date.plusDays(1) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Ngày sau")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                    }
                }
            }
        }
    }

    selectedHoliday?.let { holiday ->
        HolidayDetailDialog(
            info = info,
            holiday = holiday,
            onDismiss = { selectedHoliday = null },
            onAddEvent = {
                selectedHoliday = null
                onAddEvent(date)
            },
        )
    }
}

@Composable
private fun DayHero(info: DayInfo) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = info.weekday,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.weight(1f),
                )
                Pill(
                    text = "${info.lunar.day}/${info.lunar.month} âm${if (info.lunar.isLeapMonth) " nhuận" else ""}",
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = info.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 68.sp,
                    lineHeight = 70.sp,
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Tháng ${info.date.monthValue} · ${info.date.year}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Ngày ${info.dayCanChi}",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = "Tháng ${info.monthCanChi} · Năm ${info.yearCanChi}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Tiết ${info.solarTerm}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun AuspiciousHourCard(
    hour: com.lichvannien.giapha.core.calendar.AuspiciousHour,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                Icons.Outlined.Schedule,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(7.dp))
            Column {
                Text(hour.branch, style = MaterialTheme.typography.labelLarge)
                Text(
                    CalendarFormat.hourRange(hour.startHour, hour.endHour),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun DayEventRow(event: Event, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = event.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${event.kind.label} · ${event.reminderLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(
            Icons.Outlined.Event,
            contentDescription = "Sửa sự kiện",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun suggestPrayer(info: DayInfo): Pair<String, String> {
    val lunar = info.lunar
    return when {
        lunar.month == 1 && lunar.day == 1 -> "tet-nguyen-dan" to "Văn khấn Tết Nguyên Đán"
        lunar.day == 1 -> "mung-mot" to "Văn khấn mùng 1 đầu tháng"
        lunar.month == 1 && lunar.day == 15 -> "ram-thang-gieng" to "Văn khấn Rằm tháng Giêng"
        lunar.month == 7 && lunar.day == 15 -> "vu-lan" to "Văn khấn Lễ Vu Lan"
        lunar.day == 15 -> "ram" to "Văn khấn ngày Rằm"
        lunar.month == 12 && lunar.day == 23 -> "ong-cong-ong-tao" to "Văn khấn Ông Công – Ông Táo"
        else -> "gia-tien-thuong-ngay" to "Văn khấn gia tiên ngày thường"
    }
}
