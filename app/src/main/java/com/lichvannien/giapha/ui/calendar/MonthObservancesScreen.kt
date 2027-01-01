package com.lichvannien.giapha.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.R
import com.lichvannien.giapha.core.calendar.MonthObservances
import com.lichvannien.giapha.core.calendar.ObservanceDay
import com.lichvannien.giapha.core.calendar.ObservanceItem
import com.lichvannien.giapha.core.calendar.ObservanceKind
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.rememberToday
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private val earliestMonth = YearMonth.of(CALENDAR_MIN_YEAR, 1)
private val latestMonth = YearMonth.of(CALENDAR_MAX_YEAR, 12)

@Composable
fun MonthObservancesScreen(
    initialMonth: YearMonth,
    viewModel: CalendarViewModel,
    onBack: () -> Unit,
    onOpenDay: (LocalDate) -> Unit,
) {
    var selectedMonth by remember(initialMonth) { mutableStateOf(initialMonth) }
    val today = rememberToday()
    val currentMonth = YearMonth.from(today)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val events by viewModel.events.collectAsStateWithLifecycle()
    val gioBook by viewModel.gioBook.collectAsStateWithLifecycle()
    val observances = remember(selectedMonth, events, gioBook) {
        viewModel.observancesForMonth(selectedMonth)
    }

    LaunchedEffect(Unit) {
        viewModel.refresh()
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            LichTopBar(
                title = "Lễ & Giỗ trong tháng",
                onBack = onBack,
                style = HeritageTopBarStyle.Navy,
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            MonthNavigator(
                month = selectedMonth,
                isCurrentMonth = selectedMonth == currentMonth,
                canPrev = selectedMonth > earliestMonth,
                canNext = selectedMonth < latestMonth,
                onPrev = { selectedMonth = selectedMonth.minusMonths(1).coerceAtLeast(earliestMonth) },
                onNext = { selectedMonth = selectedMonth.plusMonths(1).coerceAtMost(latestMonth) },
                onThisMonth = { selectedMonth = currentMonth },
            )
            SummaryRow(observances)
            OutlinedButton(
                onClick = {
                    when (MonthObservancesShare.share(context, observances)) {
                        MonthObservancesShare.Outcome.NoReceiver -> scope.launch {
                            snackbarHostState.showSnackbar(
                                "Không có ứng dụng nào nhận văn bản chia sẻ trên thiết bị này.",
                            )
                        }
                        MonthObservancesShare.Outcome.Failed -> scope.launch {
                            snackbarHostState.showSnackbar(
                                "Không thể chia sẻ danh sách trên thiết bị này.",
                            )
                        }
                        MonthObservancesShare.Outcome.Opened -> Unit
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            ) {
                Text("Chia sẻ danh sách")
            }
            Spacer(Modifier.height(4.dp))
            if (observances.isEmpty) {
                EmptyMonth(onThisMonth = { selectedMonth = currentMonth })
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(observances.days, key = { it.date.toString() }) { day ->
                        ObservanceDayCard(day = day, onClick = { onOpenDay(day.date) })
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthNavigator(
    month: YearMonth,
    isCurrentMonth: Boolean,
    canPrev: Boolean,
    canNext: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onThisMonth: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp),
        shape = RoundedCornerShape(13.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPrev, enabled = canPrev) {
                Icon(Icons.Outlined.ChevronLeft, contentDescription = "Tháng trước")
            }
            Text(
                text = "Tháng ${month.monthValue} · ${month.year}",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onNext, enabled = canNext) {
                Icon(Icons.Outlined.ChevronRight, contentDescription = "Tháng sau")
            }
            Surface(
                modifier = Modifier.clickable(onClick = onThisMonth),
                shape = RoundedCornerShape(50),
                color = if (isCurrentMonth) MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f)
                else MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary,
            ) {
                Text(
                    text = "Tháng này",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun SummaryRow(observances: MonthObservances) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SummaryStat("Ngày lễ", observances.holidayCount, Modifier.weight(1f))
        SummaryStat("Sự kiện", observances.eventCount, Modifier.weight(1f))
        SummaryStat("Ngày giỗ", observances.giCount, Modifier.weight(1f))
    }
}

@Composable
private fun SummaryStat(label: String, count: Int, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EmptyMonth(onThisMonth: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Image(
            painter = painterResource(R.drawable.temple_village),
            contentDescription = null,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurfaceVariant),
            contentScale = ContentScale.Fit,
            modifier = Modifier.width(240.dp).height(146.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Tháng này chưa có ngày lễ hay sự kiện nào.",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onThisMonth) {
            Text("Về tháng này")
        }
    }
}

@Composable
private fun ObservanceDayCard(day: ObservanceDay, onClick: () -> Unit) {
    val hasHoliday = day.items.any { it.kind == ObservanceKind.HOLIDAY }
    val sealColor = if (hasHoliday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    val sealContent = if (hasHoliday) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondary
    val leap = if (day.lunarLeap) " nhuận" else ""

    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = sealColor,
                contentColor = sealContent,
                modifier = Modifier.width(58.dp),
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = day.date.dayOfMonth.toString(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 26.sp,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = shortWeekday(day.date.dayOfWeek),
                        style = MaterialTheme.typography.labelMedium,
                        fontSize = 10.sp,
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = "${day.weekday} · Âm lịch ${day.lunarDay}/${day.lunarMonth}$leap",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                Text(
                    text = "Ngày ${day.dayCanChi}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                day.items.forEachIndexed { index, item ->
                    ObservanceItemRow(item)
                    if (index != day.items.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 4.dp),
                        )
                    }
                }
                Text(
                    text = "Xem chi tiết ngày →",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
        }
    }
}

private fun shortWeekday(day: DayOfWeek): String = when (day) {
    DayOfWeek.MONDAY -> "T2"
    DayOfWeek.TUESDAY -> "T3"
    DayOfWeek.WEDNESDAY -> "T4"
    DayOfWeek.THURSDAY -> "T5"
    DayOfWeek.FRIDAY -> "T6"
    DayOfWeek.SATURDAY -> "T7"
    DayOfWeek.SUNDAY -> "CN"
}

@Composable
private fun ObservanceItemRow(item: ObservanceItem) {
    val labelColor = when (item.kind) {
        ObservanceKind.HOLIDAY -> MaterialTheme.colorScheme.primary
        ObservanceKind.EVENT -> MaterialTheme.colorScheme.secondary
        ObservanceKind.GI -> MaterialTheme.colorScheme.tertiary
    }
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            modifier = Modifier.padding(top = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Pill(text = item.kind.label, color = labelColor)
            if (!item.reminder.isNullOrBlank()) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = item.reminder,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
