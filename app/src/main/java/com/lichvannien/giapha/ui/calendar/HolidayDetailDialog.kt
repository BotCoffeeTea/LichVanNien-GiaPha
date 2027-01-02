package com.lichvannien.giapha.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.calendar.DayInfo
import com.lichvannien.giapha.core.calendar.Holiday
import com.lichvannien.giapha.ui.components.HeritageSeal
import com.lichvannien.giapha.ui.components.InfoRow
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.theme.AntiquePaper
import com.lichvannien.giapha.ui.theme.CinnabarRed
import com.lichvannien.giapha.ui.theme.DarkTopRed
import com.lichvannien.giapha.ui.theme.DeepNavy
import com.lichvannien.giapha.ui.theme.LightPaper
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.NavyBlue

@Composable
fun HolidayDetailDialog(
    info: DayInfo,
    holiday: Holiday,
    onDismiss: () -> Unit,
    onAddEvent: () -> Unit,
) {
    val dark = LocalDarkTheme.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp).heightIn(max = 640.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Surface(
                    color = if (dark) DarkTopRed else CinnabarRed,
                    contentColor = LightPaper,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Quay lại")
                        }
                        Text(
                            text = "Ngày lễ",
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SectionCard {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HeritageSeal(size = 56.dp)
                            if (holiday.isMajor) {
                                Pill("Ngày lễ trọng đại", MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                text = holiday.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${CalendarFormat.solar(info.date)} · ${info.weekday}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    SectionCard {
                        Text("Thông tin ngày lễ", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.padding(top = 4.dp))
                        InfoRow("Dương lịch", "${info.weekday}, ${CalendarFormat.solar(info.date)}")
                        InfoRow("Âm lịch", CalendarFormat.lunarLong(info.lunar, info.yearCanChi))
                        InfoRow("Ghi chú", holiday.note.ifBlank { "Chưa có ghi chú." })
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(vertical = 6.dp),
                        )
                        InfoRow("Can Chi", "Ngày ${info.dayCanChi} · Tiết ${info.solarTerm}")
                    }
                    SectionCard {
                        Text("Nội dung văn hóa", style = MaterialTheme.typography.headlineSmall)
                        Spacer(Modifier.padding(top = 4.dp))
                        Text(
                            text = if (holiday.note.isNotBlank()) {
                                holiday.note
                            } else {
                                "Dữ liệu chi tiết đang được bổ sung từ nguồn có kiểm chứng."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Ứng dụng chỉ hiển thị dữ liệu ngày lễ hiện có trong bộ lịch, không thêm nội dung chưa kiểm chứng.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                    Surface(
                        color = if (dark) DeepNavy else NavyBlue,
                        contentColor = LightPaper,
                        shape = MaterialTheme.shapes.extraLarge,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Sự kiện liên quan",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = LightPaper,
                                )
                                Text(
                                    text = "Thêm việc cần nhắc cho ngày này",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AntiquePaper,
                                )
                            }
                            Button(
                                onClick = onAddEvent,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (dark) DarkTopRed else CinnabarRed,
                                    contentColor = LightPaper,
                                ),
                            ) { Text("Thêm") }
                        }
                    }
                    TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                        Text("Quay lại lịch")
                    }
                }
            }
        }
    }
}
