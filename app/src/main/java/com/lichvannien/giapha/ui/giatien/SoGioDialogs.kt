package com.lichvannien.giapha.ui.giatien

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.data.AnniversaryItem
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont

@Composable
internal fun GiReminderResultDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tạo nhắc giỗ", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
    )
}

@Composable
internal fun DeleteGiDialog(
    target: AnniversaryItem,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("⚠️ Xác Nhận Xóa Ngày Giỗ", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = { Text("Bạn có chắc muốn xóa \"${target.title}\" khỏi Sổ Gia Tiên? Hành động này không thể hoàn tác.") },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Xóa", color = LvColors.red, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } },
    )
}

@Composable
internal fun GiLabelPickerDialog(
    labels: List<String>,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đổi nhãn hiển thị trên máy", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.height(300.dp).verticalScroll(rememberScrollState())) {
                labels.forEach { label ->
                    val st = labelStyle(label)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(LvColors.paper)
                            .border(1.dp, st.border, RoundedCornerShape(8.dp))
                            .clickable { onPick(label) }
                            .padding(10.dp),
                    ) {
                        Text("${st.icon} $label", fontWeight = FontWeight.Bold, color = st.bg, fontSize = 13.sp)
                        Text(st.subDesc, fontSize = 10.sp, color = LvColors.textSoft)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
    )
}

@Composable
internal fun GiImportBackupDialog(
    onMerge: () -> Unit,
    onReplace: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nhập tệp Sổ Giỗ", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = { Text("Bạn muốn gộp tệp này vào Sổ Giỗ hiện tại hay thay thế toàn bộ Sổ Giỗ đang có?") },
        confirmButton = {
            TextButton(onClick = onMerge) { Text("Gộp dữ liệu", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onReplace) { Text("Thay thế", color = LvColors.red) }
                TextButton(onClick = onDismiss) { Text("Hủy") }
            }
        },
    )
}

@Composable
internal fun GiNotifyHourDialog(
    currentHour: String,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val hours = listOf("05:00", "06:00", "07:00", "12:00", "18:00", "19:00")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn giờ nhắc", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                hours.forEach { hour ->
                    Text(
                        hour + if (hour == currentHour) "  ✓" else "",
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPick(hour) }
                            .padding(10.dp),
                        fontWeight = if (hour == currentHour) FontWeight.Black else FontWeight.Normal,
                        color = LvColors.redDark,
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
    )
}

@Composable
internal fun GiNotifySettingsCard(
    notifyDays: List<Int>,
    notifyHour: String,
    onToggleDay: (Int) -> Unit,
    onOpenHourDialog: () -> Unit,
) {
    SectionCard {
        Text("⏰ Chọn thời điểm tự động nhắc trước Ngày Giỗ:", fontFamily = SerifFont, fontWeight = FontWeight.Bold, color = LvColors.redDark, fontSize = 14.sp)
        Spacer(Modifier.height(6.dp))
        val dayOptions = listOf(7 to "Trước 7 ngày (1 tuần)", 3 to "Trước 3 ngày (Sắm lễ)", 1 to "Trước 1 ngày (Tiên Thường)", 0 to "Đúng sáng Ngày Giỗ")
        dayOptions.forEach { (day, label) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleDay(day) }
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = notifyDays.contains(day),
                    onCheckedChange = null,
                )
                Text(label, fontSize = 12.sp, color = LvColors.text)
            }
        }
        Spacer(Modifier.height(6.dp))
        OutlineButton("🕗 Giờ nhắc hằng ngày: $notifyHour ▾", onClick = onOpenHourDialog)
        Spacer(Modifier.height(4.dp))
        Text("Thông báo được tạo hoàn toàn trên máy, không cần mạng. Nên cho phép quyền Thông báo để nhắc giỗ hoạt động.", fontSize = 10.sp, color = LvColors.textSoft)
    }
}

@Composable
internal fun GiBackupCard(
    onSaveJson: () -> Unit,
    onOpenJson: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    SectionCard {
        Text("💾 Sao Lưu Tệp Sổ Giỗ (.json) Về Máy", fontFamily = SerifFont, fontWeight = FontWeight.Bold, color = LvColors.redDark, fontSize = 14.sp)
        Spacer(Modifier.height(4.dp))
        Text("Tệp sao lưu gồm hồ sơ gia chủ, nhãn tùy chỉnh và toàn bộ ngày giỗ. Có thể gửi qua Zalo hoặc lưu vào Ứng dụng Tệp.", fontSize = 11.sp, color = LvColors.textSoft)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlineButton("⬇️ Lưu Tệp Sổ (.json)", modifier = Modifier.weight(1f), onClick = onSaveJson)
            OutlineButton("⬆️ Mở Tệp Sổ (.json)", modifier = Modifier.weight(1f), onClick = onOpenJson)
        }
        Spacer(Modifier.height(8.dp))
        OutlineButton("👤 Sửa Hồ sơ Gia chủ (tên, địa chỉ, năm sinh)", modifier = Modifier.fillMaxWidth(), onClick = onOpenProfile)
    }
}
