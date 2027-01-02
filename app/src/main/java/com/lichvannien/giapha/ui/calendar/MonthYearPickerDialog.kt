package com.lichvannien.giapha.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lichvannien.giapha.core.calendar.LunarCalendar
import com.lichvannien.giapha.ui.theme.DeepNavy
import com.lichvannien.giapha.ui.theme.LightPaper
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.NavyBlue
import java.time.LocalDate
import java.time.YearMonth

internal const val CALENDAR_MIN_YEAR = 1900
internal const val CALENDAR_MAX_YEAR = 2100

@Composable
fun MonthYearPickerDialog(
    initial: YearMonth,
    today: YearMonth,
    onDismiss: () -> Unit,
    onConfirm: (YearMonth) -> Unit,
) {
    var year by remember { mutableIntStateOf(initial.year) }
    var month by remember { mutableIntStateOf(initial.monthValue) }
    val inRange = year in CALENDAR_MIN_YEAR..CALENDAR_MAX_YEAR
    val canChi = remember(year) {
        runCatching {
            val lunar = LunarCalendar.solarToLunar(LocalDate.of(year, 6, 15))
            LunarCalendar.yearCanChi(lunar.year)
        }.getOrDefault("")
    }
    val dark = LocalDarkTheme.current

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column {
                Surface(
                    color = if (dark) DeepNavy else NavyBlue,
                    contentColor = LightPaper,
                ) {
                    Text(
                        text = "Chọn tháng · năm",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                    )
                }
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        IconButton(onClick = { if (year > CALENDAR_MIN_YEAR) year -= 1 }) {
                            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Năm trước")
                        }
                        Text(
                            text = year.toString(),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        IconButton(onClick = { if (year < CALENDAR_MAX_YEAR) year += 1 }) {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "Năm sau")
                        }
                    }
                    if (canChi.isNotBlank()) {
                        Text(
                            text = "Năm $canChi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.padding(top = 6.dp))
                    if (!inRange) {
                        Text(
                            text = "Chọn năm trong khoảng $CALENDAR_MIN_YEAR–$CALENDAR_MAX_YEAR.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                    }
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val columns = if (maxWidth < 250.dp) 3 else 4
                        val months = (1..12).toList()
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            months.chunked(columns).forEach { rowMonths ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    rowMonths.forEach { m ->
                                        val selected = m == month
                                        Surface(
                                            modifier = Modifier.weight(1f).clickable { month = m },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurface,
                                            border = if (selected) null
                                            else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                        ) {
                                            Text(
                                                text = "Th $m",
                                                style = MaterialTheme.typography.labelLarge,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 10.dp),
                                            )
                                        }
                                    }
                                    repeat(columns - rowMonths.size) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.padding(top = 12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = {
                                year = today.year
                                month = today.monthValue
                            },
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Tháng này")
                        }
                        Button(
                            onClick = { onConfirm(YearMonth.of(year, month)) },
                            enabled = inRange,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Xác nhận")
                        }
                    }
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Hủy và quay lại lịch")
                    }
                    Text(
                        text = "Chọn tháng để xem lịch âm, ngày lễ và sự kiện",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    )
                }
            }
        }
    }
}
