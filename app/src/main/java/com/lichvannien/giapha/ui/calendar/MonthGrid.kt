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
import androidx.compose.foundation.shape.CircleShape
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
import com.lichvannien.giapha.core.calendar.Holiday
import com.lichvannien.giapha.core.calendar.LunarCalendar
import java.time.DayOfWeek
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
            listOf("T2", "T3", "T4", "T5", "T6", "T7", "CN").forEachIndexed { index, label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (index == 6) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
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
                        Spacer(Modifier.weight(1f).height(58.dp))
                    } else {
                        DayCell(
                            cell = cell,
                            isToday = date == today,
                            isHighlighted = date == highlightDate,
                            isSunday = date.dayOfWeek == DayOfWeek.SUNDAY,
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
    isSunday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val date = cell.date ?: return
    val solarColor = when {
        isHighlighted -> MaterialTheme.colorScheme.onPrimary
        isSunday -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }
    val lunarLabel = when (cell.lunarDay) {
        1 -> "1/1"
        15 -> "Rằm"
        else -> cell.lunarDay.toString()
    }
    val lunarColor = when {
        isHighlighted -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
        cell.lunarDay == 1 || cell.lunarDay == 15 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = modifier
            .height(58.dp)
            .clickable(onClick = onClick)
            .semantics {
                contentDescription = "Ngày ${date.dayOfMonth} tháng ${date.monthValue}, âm lịch ${cell.lunarDay}"
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .then(
                    when {
                        isHighlighted -> Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                        isToday -> Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                        else -> Modifier
                    },
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isToday || isHighlighted) FontWeight.Bold else FontWeight.Normal,
                color = if (isToday && !isHighlighted) MaterialTheme.colorScheme.onPrimaryContainer else solarColor,
                fontSize = 15.sp,
                lineHeight = 18.sp,
            )
        }
        Text(
            text = lunarLabel,
            style = MaterialTheme.typography.bodySmall,
            color = lunarColor,
            fontSize = 10.sp,
            lineHeight = 12.sp,
        )
    }
}
