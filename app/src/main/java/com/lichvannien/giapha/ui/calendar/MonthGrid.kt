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
import com.lichvannien.giapha.ui.theme.DarkWarning
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.Warning
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

private data class MonthCell(
    val date: LocalDate,
    val inMonth: Boolean,
    val lunarDay: Int,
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
        val weeks = (leading + month.lengthOfMonth() + 6) / 7
        val first = month.atDay(1).minusDays(leading.toLong())
        List(weeks * 7) { index ->
            val date = first.plusDays(index.toLong())
            val inMonth = YearMonth.from(date) == month
            MonthCell(
                date = date,
                inMonth = inMonth,
                lunarDay = LunarCalendar.solarToLunar(date).day,
                hasHoliday = inMonth && holidays[date]?.isNotEmpty() == true,
                hasEvent = inMonth && date in eventDates,
            )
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
                    DayCell(
                        cell = cell,
                        isToday = cell.inMonth && date == today,
                        isHighlighted = cell.inMonth && date == highlightDate,
                        isSunday = date.dayOfWeek == DayOfWeek.SUNDAY,
                        onClick = { onSelect(date) },
                        modifier = Modifier.weight(1f),
                    )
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
    val date = cell.date
    val markerColor = if (LocalDarkTheme.current) DarkWarning else Warning
    val marked = cell.inMonth && (cell.hasHoliday || cell.hasEvent)
    val dimColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
    val solarColor = when {
        !cell.inMonth -> dimColor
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
        !cell.inMonth -> dimColor
        isHighlighted -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
        cell.lunarDay == 1 || cell.lunarDay == 15 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Column(
        modifier = modifier
            .height(58.dp)
            .then(
                if (cell.inMonth) Modifier.clickable(onClick = onClick) else Modifier,
            )
            .semantics {
                contentDescription = "Ngày ${date.dayOfMonth} tháng ${date.monthValue}, " +
                    "âm lịch ${cell.lunarDay}" +
                    if (marked) ", có sự kiện hoặc ngày lễ" else ""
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
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(4.dp)
                .clip(CircleShape)
                .background(if (marked) markerColor else Color.Transparent),
        )
    }
}
