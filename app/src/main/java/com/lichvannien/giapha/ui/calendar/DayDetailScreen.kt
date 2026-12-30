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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Star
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.calendar.AuspiciousHour
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.calendar.DayInfo
import com.lichvannien.giapha.core.calendar.Holiday
import com.lichvannien.giapha.core.events.EventSchedule
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.SectionCard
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
                title = "Chi tiết ngày",
                subtitle = "${CalendarFormat.weekday(date)} · ${CalendarFormat.solar(date)}",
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
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { selectedHoliday = holiday },
                        shape = MaterialTheme.shapes.extraLarge,
                        color = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.medium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ) {
                                Icon(
                                    Icons.Outlined.Star,
                                    contentDescription = null,
                                    modifier = Modifier.padding(10.dp).size(22.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = holiday.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                val sub = listOfNotNull(
                                    holiday.note.takeIf { it.isNotBlank() },
                                    "Ngày lễ lớn của Việt Nam".takeIf { holiday.isMajor },
                                ).joinToString(" · ").ifBlank { "Ngày lễ trong năm" }
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                                )
                            }
                            Text(
                                text = "Xem →",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                }
            }

            item {
                SectionCard {
                    Text("Lịch pháp", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.padding(top = 6.dp))
                    Text(
                        text = "Ngày ${info.dayCanChi} · Tháng ${info.monthCanChi}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Năm ${info.yearCanChi} · Tiết ${info.solarTerm}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Dữ liệu lịch được tính từ lõi âm lịch hiện có.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
            }

            item {
                SectionCard {
                    Text("Giờ hoàng đạo", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.padding(top = 8.dp))
                    info.auspiciousHours.chunked(3).forEach { trio ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            trio.forEach { hour ->
                                AuspiciousHourCard(hour, Modifier.weight(1f))
                            }
                            repeat(3 - trio.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                    Text(
                        text = "Giờ hắc đạo chưa có trong mô hình dữ liệu hiện tại.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }

            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Sự kiện trong ngày",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { onAddEvent(date) }) { Text("Thêm") }
                    }
                    if (dayEvents.isEmpty()) {
                        Text(
                            text = "Chưa có sự kiện nào trong ngày này.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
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
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenPrayer(prayer.first) },
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ) {
                            Icon(
                                Icons.Outlined.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.padding(10.dp).size(22.dp),
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Văn khấn gợi ý: ${prayer.second.removePrefix("Văn khấn ")}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Đọc văn khấn cổ truyền →",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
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
                        Text("‹ Ngày trước")
                    }
                    Button(
                        onClick = { date = date.plusDays(1) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Ngày sau ›")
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
    val heroTitle = info.holidays.firstOrNull()?.name ?: info.lunarLabel
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = "${info.weekday.uppercase()} · THÁNG ${info.date.monthValue}, ${info.date.year}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = info.date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.displayLarge,
                    fontSize = 58.sp,
                    lineHeight = 62.sp,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = heroTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontSize = 22.sp,
                        lineHeight = 28.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${info.lunar.day}/${info.lunar.month} âm lịch · Năm ${info.yearCanChi}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.tertiary,
                    )
                    if (info.hasMajorHoliday) {
                        Spacer(Modifier.padding(top = 4.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.11f),
                            contentColor = MaterialTheme.colorScheme.primary,
                        ) {
                            Text(
                                text = "Ngày lễ trọng đại",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuspiciousHourCard(
    hour: AuspiciousHour,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = hour.branch,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
            Text(
                text = CalendarFormat.hourRange(hour.startHour, hour.endHour),
                style = MaterialTheme.typography.bodySmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                textAlign = TextAlign.Center,
            )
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
        Text(
            text = "Sửa",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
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
        else -> "gia-tien-ngay-thuong" to "Văn khấn gia tiên ngày thường"
    }
}
