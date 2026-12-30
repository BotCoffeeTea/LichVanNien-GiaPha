package com.lichvannien.giapha.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.core.calendar.CalendarNames
import com.lichvannien.giapha.core.calendar.Holiday
import com.lichvannien.giapha.core.calendar.LunarCalendar
import java.time.LocalDate
import java.time.YearMonth

private data class MonthCell(
    val date: LocalDate?,
    val lunarDay: Int = 0,
    val hasHoliday: Boolean = false,
    val hasEvent: Boolean = false,
)

@Composable
fun MonthGrid(
    month: YearMonth,
    today: LocalDate,
    highlightDate: LocalDate?,
    holidays: Map<LocalDate, List<Holiday>>,
    eventDates: Set<LocalDate>,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val leading = month.atDay(1).dayOfWeek.value - 1
    val cells = remember(month, holidays, eventDates) {
        List(42) { index ->
            val day = index - leading + 1
            if (day in 1..month.lengthOfMonth()) {
                val date = LocalDate.of(month.year, month.monthValue, day)
                MonthCell(
                    date = date,
                    lunarDay = LunarCalendar.solarToLunar(date).day,
                    hasHoliday = holidays[date]?.isNotEmpty() == true,
                    hasEvent = date in eventDates,
                )
            } else {
                MonthCell(date = null)
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        cells.chunked(7).forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                week.forEach { cell ->
                    val date = cell.date
                    if (date == null) {
                        Spacer(Modifier.weight(1f).height(56.dp))
                    } else {
                        DayCell(
                            cell = cell,
                            isToday = date == today,
                            isHighlighted = date == highlightDate,
                            onClick = { onSelect(date) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    cell: MonthCell,
    isToday: Boolean,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val date = cell.date ?: return
    val background = when {
        isHighlighted -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.primaryContainer
        else -> Color.Transparent
    }
    val foreground = when {
        isHighlighted -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val lunarColor = when {
        isHighlighted -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        isToday -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val lunarLabel = when (cell.lunarDay) {
        1 -> "1/â"
        15 -> "Rằm"
        else -> cell.lunarDay.toString()
    }
    Column(
        modifier = modifier
            .height(56.dp)
            .padding(2.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "Ngày ${date.dayOfMonth} tháng ${date.monthValue}, âm lịch ${cell.lunarDay}"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isToday || isHighlighted) FontWeight.SemiBold else FontWeight.Normal,
            color = foreground,
            fontSize = 15.sp,
            lineHeight = 18.sp,
        )
        Text(
            text = lunarLabel,
            style = MaterialTheme.typography.bodySmall,
            color = lunarColor,
            fontSize = 10.sp,
            lineHeight = 12.sp,
        )
        Row(
            modifier = Modifier.height(5.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (cell.hasHoliday) {
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isHighlighted) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.secondary),
                )
            }
            if (cell.hasEvent) {
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(if (isHighlighted) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.tertiary),
                )
            }
        }
    }
}
