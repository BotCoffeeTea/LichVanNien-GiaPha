package com.lichvannien.giapha.ui.giatien

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.AnniversaryItem
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.LunarCalendar
import com.lichvannien.giapha.data.VietnameseSearch
import com.lichvannien.giapha.reminder.ReminderScheduler
import com.lichvannien.giapha.ui.Badge
import com.lichvannien.giapha.ui.EmptyState
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PillChip
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont
import com.lichvannien.giapha.util.ExportUtils
import java.util.Calendar

data class LabelStyle(val icon: String, val bg: Color, val fg: Color, val border: Color, val subDesc: String)

fun labelStyle(label: String): LabelStyle = when (label) {
    "Bên Nội" -> LabelStyle("🏛️", Color(0xFF991B1B), Color(0xFFFEF3C7), Color(0xFFF59E0B), "Lịch giỗ & lễ chạp họ Nội")
    "Bên Ngoại" -> LabelStyle("🌸", Color(0xFFB45309), Color(0xFFFFFBEB), Color(0xFFFBBF24), "Lịch giỗ & lễ chạp họ Ngoại")
    "Sổ Cá Nhân" -> LabelStyle("🏠", Color(0xFF166534), Color(0xFFECFDF5), Color(0xFF34D399), "Ngày giỗ gia đình / cá nhân riêng")
    else -> LabelStyle("🏷️", Color(0xFF1E3A8A), Color(0xFFEFF6FF), Color(0xFF60A5FA), "Nhóm nhãn \"$label\"")
}

@Composable
fun SoGioTab(
    vm: AppViewModel,
    onOpenModernPrayer: (String, String) -> Unit,
    onOpenProfile: () -> Unit,
    onCreateGiReminder: (id: String, title: String, ancestorName: String?, lunarDay: Int, lunarMonth: Int, onResult: (String) -> Unit) -> Unit,
    onRequestNotificationPermission: () -> Unit
) {
    val context = LocalContext.current
    var activeLabel by remember { mutableStateOf("all") }
    var query by remember { mutableStateOf("") }
    var showForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<AnniversaryItem?>(null) }
    var deleteTarget by remember { mutableStateOf<AnniversaryItem?>(null) }
    var labelTarget by remember { mutableStateOf<AnniversaryItem?>(null) }
    var pendingBackupRaw by remember { mutableStateOf<String?>(null) }
    var pendingBackupContent by remember { mutableStateOf("") }
    var showHourDialog by remember { mutableStateOf(false) }
    var reminderResult by remember { mutableStateOf<String?>(null) }

    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(pendingBackupContent.toByteArray(Charsets.UTF_8))
                    out.write("\n".toByteArray(Charsets.UTF_8))
                    true
                } ?: false
            }.getOrDefault(false)
            vm.showToast(if (ok) "💾 Đã lưu tệp Sổ Giỗ (.json) vào máy!" else "⚠️ Không ghi được tệp Sổ Giỗ. Hãy thử lưu ở thư mục khác.")
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val raw = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
            if (raw.isNullOrBlank()) {
                vm.showToast("⚠️ Không đọc được tệp đã chọn.")
            } else {
                pendingBackupRaw = raw
            }
        }
    }

    val allLabels = remember(vm.customLabels.toList()) { GiaPhaHelpers.getAllBookLabels(vm.customLabels) }
    val today = Calendar.getInstance()
    val occurrences = vm.items.associateWith { GiaPhaHelpers.resolveOccurrence(it, today) }
    val nearest = occurrences.entries.filter { it.value != null }.minByOrNull { it.value!!.daysRemaining }
    val filteredItems = vm.items.filter { item ->
        (activeLabel == "all" || item.resolveBookLabel().equals(activeLabel, true)) &&
            VietnameseSearch.matchesAny(query, item.title, item.note)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE8F5E9))
                    .border(1.dp, Color(0xFF81C784), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Text("💾 Lưu an toàn trên máy • Không cần mạng • Không dùng tài khoản", fontSize = 11.sp, color = LvColors.greenDark, fontWeight = FontWeight.Bold)
                Text("Mọi dữ liệu Sổ Giỗ và Gia Phả được lưu nội bộ trên thiết bị này.", fontSize = 10.sp, color = LvColors.textSoft)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                StatBox("Tổng số lễ giỗ", vm.items.size.toString(), Modifier.weight(1f))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LvColors.paper)
                        .border(1.5.dp, LvColors.borderGold, RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    Text("Gần nhất", fontSize = 10.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
                    if (nearest != null) {
                        val occ = nearest.value!!
                        Text(nearest.key.title, fontSize = 11.sp, color = LvColors.redDark, fontWeight = FontWeight.Bold, maxLines = 2)
                        Text(
                            if (occ.daysRemaining == 0) "Hôm nay!" else "Còn ${occ.daysRemaining} ngày",
                            fontSize = 11.sp, color = if (occ.daysRemaining == 0) LvColors.red else LvColors.greenDark, fontWeight = FontWeight.Black
                        )
                    } else {
                        Text("Chưa có", fontSize = 11.sp, color = LvColors.textSoft)
                        Text("Hãy ghi ngày giỗ đầu tiên", fontSize = 9.sp, color = LvColors.textSoft)
                    }
                }
            }
        }

        item {
            PrimaryButton(
                text = if (showForm && editingItem == null) "✕ Đóng Biểu Mẫu Ghi Sổ" else "＋ Ghi Thêm Ngày Giỗ / Lễ Họ Tộc",
                modifier = Modifier.fillMaxWidth()
            ) {
                if (showForm && editingItem == null) {
                    showForm = false
                } else {
                    editingItem = null
                    showForm = true
                }
            }
        }

        if (showForm) {
            item {
                SoGioFormCard(vm, editingItem) {
                    showForm = false
                    editingItem = null
                }
            }
        }

        item {
            Column(Modifier.fillMaxWidth()) {
                Text("Lọc theo nhãn Sổ Giỗ", fontSize = 10.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PillChip("Tất cả (${vm.items.size})", activeLabel == "all") { activeLabel = "all" }
                    allLabels.forEach { label ->
                        val count = vm.items.count { it.resolveBookLabel().equals(label, true) }
                        PillChip("${labelStyle(label).icon} $label ($count)", activeLabel == label) { activeLabel = label }
                    }
                }
            }
        }

        item {
            Column(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Tìm theo tên hoặc ghi chú...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Khớp ${filteredItems.size}/${vm.items.size} ngày giỗ",
                        fontSize = 11.sp,
                        color = LvColors.textSoft,
                        modifier = Modifier.weight(1f)
                    )
                    if (query.isNotBlank()) {
                        OutlineButton("Xóa từ khóa") { query = "" }
                    }
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Kiểu xem: ${if (vm.anniversaryViewMode == "full") "Đầy đủ" else "Thu gọn"}",
                    fontSize = 11.sp, color = LvColors.brown, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f)
                )
                OutlineButton(if (vm.anniversaryViewMode == "full") "🔽 Thu gọn" else "🔼 Đầy đủ") {
                    vm.setViewMode(if (vm.anniversaryViewMode == "full") "compact" else "full")
                }
            }
        }

        if (filteredItems.isEmpty()) {
            item {
                val searching = query.isNotBlank()
                EmptyState(
                    title = when {
                        vm.items.isEmpty() -> "Sổ Giỗ Gia Tiên của gia đình đang trống"
                        searching -> "Không tìm thấy ngày giỗ khớp \"$query\""
                        else -> "Chưa có ngày giỗ nào thuộc nhóm «$activeLabel»"
                    },
                    description = if (searching && vm.items.isNotEmpty()) {
                        "Thử từ khóa khác hoặc xóa từ khóa để xem toàn bộ Sổ Giỗ."
                    } else {
                        "Ghi lại ngày giỗ Âm lịch, năm mất và danh hiệu Hương linh để ứng dụng tự tính ngày Dương lịch, nhắc trước 7/3/1 ngày và soạn sẵn văn khấn."
                    },
                    buttonText = if (searching && vm.items.isNotEmpty()) "Xóa từ khóa" else "＋ Ghi Ngày Giỗ Đầu Tiên",
                    onButton = if (searching && vm.items.isNotEmpty()) {
                        { query = "" }
                    } else {
                        {
                            editingItem = null
                            showForm = true
                        }
                    }
                )
            }
        }

        items(filteredItems, key = { it.id }) { item ->
            val occ = GiaPhaHelpers.resolveOccurrence(item, today)
            SoGioItemCard(
                item = item,
                occ = occ,
                compact = vm.anniversaryViewMode == "compact",
                onOpenPrayer = { prayerId ->
                    onOpenModernPrayer(prayerId, item.ancestorName?.takeIf { it.isNotBlank() } ?: item.title)
                },
                onEdit = {
                    editingItem = item
                    showForm = true
                },
                onCreateReminder = {
                    onCreateGiReminder(item.id, item.title, item.ancestorName, item.lunarDay, item.lunarMonth) { message ->
                        reminderResult = message
                    }
                },
                onDelete = { deleteTarget = item },
                onChangeLabel = { labelTarget = item },
                onShare = {
                    ExportUtils.shareText(
                        context,
                        "Báo ngày giỗ: ${item.title}",
                        buildGiShareText(item, occ),
                    )
                }
            )
        }

        item {
            GiNotifySettingsCard(
                notifyDays = vm.notifyDays,
                notifyHour = vm.notifyHour,
                onToggleDay = { day ->
                    val next = if (vm.notifyDays.contains(day)) vm.notifyDays - day else (vm.notifyDays + day).sortedDescending()
                    val safe = if (next.isEmpty()) listOf(0) else next
                    vm.setNotifyPrefs(safe, vm.notifyHour)
                    ReminderScheduler.schedule(context, vm.notifyHour)
                    onRequestNotificationPermission()
                },
                onOpenHourDialog = { showHourDialog = true },
            )
        }

        item {
            GiBackupCard(
                onSaveJson = {
                    pendingBackupContent = GiaPhaHelpers.buildSoGioBackupJson(vm.items.toList(), vm.customLabels.toList(), vm.profile)
                    val stamp = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                    createBackupLauncher.launch("So-Gia-Tien-Lich-Viet-$stamp.json")
                },
                onOpenJson = { openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                onOpenProfile = onOpenProfile,
            )
        }
    }

    reminderResult?.let { message ->
        GiReminderResultDialog(message = message, onDismiss = { reminderResult = null })
    }

    deleteTarget?.let { target ->
        DeleteGiDialog(
            target = target,
            onConfirm = {
                vm.deleteItem(target.id)
                vm.showToast("🗑️ Đã xóa \"${target.title}\" khỏi Sổ Gia Tiên.")
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }

    labelTarget?.let { target ->
        GiLabelPickerDialog(
            labels = allLabels,
            onPick = { label ->
                vm.changeItemLabel(target.id, label)
                vm.showToast("✅ Đã chuyển nhãn hiển thị sang «$label»!")
                labelTarget = null
            },
            onDismiss = { labelTarget = null },
        )
    }

    pendingBackupRaw?.let { raw ->
        GiImportBackupDialog(
            onMerge = {
                vm.showToast(vm.importSoGioBackup(raw, merge = true))
                pendingBackupRaw = null
            },
            onReplace = {
                vm.showToast(vm.importSoGioBackup(raw, merge = false))
                pendingBackupRaw = null
            },
            onDismiss = { pendingBackupRaw = null },
        )
    }

    if (showHourDialog) {
        GiNotifyHourDialog(
            currentHour = vm.notifyHour,
            onPick = { hour ->
                vm.setNotifyPrefs(vm.notifyDays, hour)
                ReminderScheduler.schedule(context, hour)
                onRequestNotificationPermission()
                showHourDialog = false
            },
            onDismiss = { showHourDialog = false },
        )
    }
}

private fun buildGiShareText(
    item: AnniversaryItem,
    occ: com.lichvannien.giapha.data.AnniversaryOccurrence?,
): String = buildString {
    append("🕯️ THÔNG BÁO NGÀY GIỖ GIA TIÊN\n")
    append("• Lễ: ${item.title}\n")
    append("• Ngày Giỗ Chính: Ngày ${item.lunarDay} tháng ${item.lunarMonth} Âm lịch\n")
    if (occ != null) {
        append("• Dương lịch năm nay: %02d/%02d/%d\n".format(occ.solarDay, occ.solarMonth, occ.solarYear))
        append("• Lễ Cáo Giỗ (trước 1 ngày): %02d/%02d/%d\n".format(occ.tienDay, occ.tienMonth, occ.tienYear))
    }
    if (!item.ancestorName.isNullOrBlank()) append("• Hương linh: ${item.ancestorName}\n")
    if (item.note.isNotBlank()) append("• Ghi chú gia đình: ${item.note}\n")
    append("🙏 Mở bài Văn Khấn Giỗ Chính / Cáo Giỗ trong mục Văn Khấn của ứng dụng.")
}

@Composable
private fun GiReminderResultDialog(message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tạo nhắc giỗ", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
    )
}

@Composable
private fun DeleteGiDialog(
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
private fun GiLabelPickerDialog(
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
private fun GiImportBackupDialog(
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
private fun GiNotifyHourDialog(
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
private fun GiNotifySettingsCard(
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
private fun GiBackupCard(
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

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(LvColors.paper)
            .border(1.5.dp, LvColors.borderGold, RoundedCornerShape(12.dp))
            .padding(8.dp)
    ) {
        Text(label, fontSize = 10.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        Text(value, fontFamily = SerifFont, fontSize = 22.sp, color = LvColors.redDark, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun SoGioItemCard(
    item: AnniversaryItem,
    occ: com.lichvannien.giapha.data.AnniversaryOccurrence?,
    compact: Boolean,
    onOpenPrayer: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onChangeLabel: () -> Unit,
    onCreateReminder: () -> Unit,
    onShare: () -> Unit
) {
    val label = item.resolveBookLabel()
    val st = labelStyle(label)
    var expanded by remember(item.id) { mutableStateOf(!compact) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LvColors.paper)
            .border(1.5.dp, st.border, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(st.bg)
                    .clickable { onChangeLabel() }
                    .padding(horizontal = 9.dp, vertical = 4.dp)
            ) {
                Text("${st.icon} $label", color = st.fg, fontWeight = FontWeight.Bold, fontSize = 10.sp)
            }
            Spacer(Modifier.weight(1f))
            if (occ != null) {
                val countText = when {
                    occ.daysRemaining == 0 -> "🕯️ Hôm nay Ngày Giỗ Chính!"
                    occ.daysRemaining == 1 -> "🔔 Ngày mai Giỗ (Hôm nay Cáo Giỗ)"
                    else -> "⏳ Còn ${occ.daysRemaining} ngày"
                }
                Badge(
                    countText,
                    bg = if (occ.daysRemaining <= 1) LvColors.red else LvColors.cream,
                    fg = if (occ.daysRemaining <= 1) LvColors.cream else LvColors.redDark
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(item.title, fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 16.sp, color = LvColors.redDark)
        if (compact && !expanded) {
            Spacer(Modifier.height(4.dp))
            Text("Âm lịch ${item.lunarDay}/${item.lunarMonth} • Bấm để xem chi tiết", fontSize = 11.sp, color = LvColors.textSoft)
            Spacer(Modifier.height(6.dp))
            OutlineButton("Xem chi tiết") { expanded = true }
        } else {
            Spacer(Modifier.height(6.dp))
            if (occ != null) {
                Badge(occ.milestone.fullLabel, LvColors.teal, Color.White)
                Spacer(Modifier.height(5.dp))
            }
            Text("Âm lịch: %02d/%02d ÂL".format(item.lunarDay, item.lunarMonth), fontSize = 12.sp, color = LvColors.text, fontWeight = FontWeight.Bold)
            if (occ != null) {
                Text("Dương lịch: %02d/%02d/%d (DL)".format(occ.solarDay, occ.solarMonth, occ.solarYear), fontSize = 12.sp, color = LvColors.greenDark)
                Text("Lễ Cáo Giỗ (trước 1 ngày): %02d/%02d/%d".format(occ.tienDay, occ.tienMonth, occ.tienYear), fontSize = 11.sp, color = LvColors.brown)
            }
            if (item.deathYear != null) Text("Mất năm ${item.deathYear}", fontSize = 11.sp, color = LvColors.textSoft)
            if (!item.ancestorName.isNullOrBlank()) Text("Hương linh: ${item.ancestorName}", fontSize = 11.sp, color = LvColors.textSoft)
            if (item.note.isNotBlank()) Text("Ghi chú: ${item.note}", fontSize = 11.sp, color = LvColors.textSoft)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlineButton("🙏 Văn Khấn Giỗ Chính", modifier = Modifier.weight(1f)) { onOpenPrayer("khan-cung-gio") }
                OutlineButton("🕯️ Cáo Giỗ", modifier = Modifier.weight(1f)) { onOpenPrayer("khan-tien-thuong") }
            }
            Spacer(Modifier.height(6.dp))
            OutlineButton("🔔 Tạo nhắc", modifier = Modifier.fillMaxWidth()) { onCreateReminder() }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlineButton("📤 Gửi", modifier = Modifier.weight(1f)) { onShare() }
                OutlineButton("✏️ Sửa", modifier = Modifier.weight(1f)) { onEdit() }
                OutlineButton("🗑️ Xóa", modifier = Modifier.weight(1f), color = LvColors.red) { onDelete() }
            }
            if (compact) {
                Spacer(Modifier.height(4.dp))
                OutlineButton("Thu gọn") { expanded = false }
            }
        }
    }
}

@Composable
private fun SoGioFormCard(vm: AppViewModel, editing: AnniversaryItem?, onDone: () -> Unit) {
    val allLabels = GiaPhaHelpers.getAllBookLabels(vm.customLabels)
    var label by remember(editing?.id) { mutableStateOf(editing?.resolveBookLabel() ?: "Bên Nội") }
    var newLabel by remember { mutableStateOf("") }
    var title by remember(editing?.id) { mutableStateOf(editing?.title ?: "") }
    var category by remember(editing?.id) { mutableStateOf(editing?.category ?: "ngay-gio") }
    var lunarDay by remember(editing?.id) { mutableStateOf((editing?.lunarDay ?: 1).toString()) }
    var lunarMonth by remember(editing?.id) { mutableStateOf((editing?.lunarMonth ?: 1).toString()) }
    var deathYear by remember(editing?.id) { mutableStateOf(editing?.deathYear?.toString() ?: "") }
    var solarDeathDate by remember(editing?.id) { mutableStateOf(editing?.solarDeathDate ?: "") }
    var ancestorName by remember(editing?.id) { mutableStateOf(editing?.ancestorName ?: "") }
    var gender by remember(editing?.id) { mutableStateOf(editing?.gender ?: "chung") }
    var note by remember(editing?.id) { mutableStateOf(editing?.note ?: "") }
    val context = LocalContext.current

    SectionCard(borderColor = LvColors.red) {
        Text(
            if (editing == null) "📔 Ghi Ngày Giỗ Mới" else "✏️ Sửa Ngày Giỗ",
            fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 16.sp, color = LvColors.redDark
        )
        Spacer(Modifier.height(8.dp))

        Text("1) Nhãn Sổ Giỗ", fontSize = 11.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            allLabels.forEach { lbl ->
                val st = labelStyle(lbl)
                PillChip("${st.icon} $lbl", label == lbl) { label = lbl }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newLabel,
                onValueChange = { newLabel = it },
                label = { Text("Thêm nhãn mới (VD: Họ Ngoại, Nhà Chồng)") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Spacer(Modifier.width(6.dp))
            OutlineButton("＋ Thêm") {
                val l = vm.addCustomLabel(newLabel)
                if (l.isNotEmpty()) {
                    label = l
                    newLabel = ""
                    vm.showToast("✅ Đã thêm nhãn «$l».")
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        Text("2) Tên ngày giỗ / lễ họ tộc *", fontSize = 11.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            placeholder = { Text("Ví dụ: Giỗ Ông Nội, Giỗ Tổ Họ Nguyễn...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
            GiaPhaHelpers.categoryLabels.forEach { (key, lbl) ->
                PillChip(lbl, category == key) { category = key }
            }
        }
        Spacer(Modifier.height(10.dp))

        Text("3) Ngày mất Âm lịch & quy đổi Dương → Âm", fontSize = 11.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = lunarDay,
                onValueChange = { lunarDay = it.filter { c -> c.isDigit() }.take(2) },
                label = { Text("Ngày (1–30)") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = lunarMonth,
                onValueChange = { lunarMonth = it.filter { c -> c.isDigit() }.take(2) },
                label = { Text("Tháng (1–12)") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = deathYear,
                onValueChange = { deathYear = it.filter { c -> c.isDigit() }.take(4) },
                label = { Text("Năm mất (nếu có)") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlineButton("📅 Chọn ngày mất Dương lịch", modifier = Modifier.weight(1f)) {
                val cal = Calendar.getInstance()
                if (deathYear.toIntOrNull() != null) cal.set(Calendar.YEAR, deathYear.toIntOrNull()!!)
                android.app.DatePickerDialog(
                    context,
                    { _, y, m, d ->
                        val l = LunarCalendar.solarToLunar(d, m + 1, y)
                        lunarDay = l.day.toString()
                        lunarMonth = l.month.toString()
                        deathYear = y.toString()
                        solarDeathDate = "%02d/%02d/%d".format(d, m + 1, y)
                        vm.showToast("✅ Đã quy đổi: ${l.day}/${l.month} Âm lịch (năm $y)")
                    },
                    cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
                ).show()
            }
        }
        if (solarDeathDate.isNotBlank()) {
            Spacer(Modifier.height(4.dp))
            Text("Ngày mất Dương lịch: $solarDeathDate", fontSize = 11.sp, color = LvColors.greenDark)
        }
        Spacer(Modifier.height(10.dp))

        Text("4) Danh hiệu & Họ tên Hương linh", fontSize = 11.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        OutlinedTextField(
            value = ancestorName,
            onValueChange = { ancestorName = it },
            placeholder = { Text("Ví dụ: Hiển Khảo Nguyễn Văn An") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            PillChip("Nam", gender == "nam") { gender = "nam" }
            PillChip("Nữ", gender == "nu") { gender = "nu" }
            PillChip("Chung", gender == "chung") { gender = "chung" }
        }
        Spacer(Modifier.height(8.dp))
        Text("5) Ghi chú gia tộc", fontSize = 11.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        OutlinedTextField(value = note, onValueChange = { note = it }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            PrimaryButton(
                text = if (editing == null) "💾 Lưu Vào Sổ Gia Tiên" else "💾 Lưu Cập Nhật Ngày Giỗ",
                modifier = Modifier.weight(1f)
            ) {
                val cleanTitle = GiaPhaHelpers.normalizeName(title)
                if (cleanTitle.isEmpty()) {
                    vm.showToast("⚠️ Vui lòng nhập Tên ngày giỗ (Ví dụ: Giỗ Ông Nội, Giỗ Tổ Họ Nguyễn...).")
                    return@PrimaryButton
                }
                val day = (lunarDay.toIntOrNull() ?: 1).coerceIn(1, 30)
                val month = (lunarMonth.toIntOrNull() ?: 1).coerceIn(1, 12)
                val ancestor = GiaPhaHelpers.normalizeName(ancestorName).ifEmpty { cleanTitle }
                if (editing == null) {
                    val item = AnniversaryItem(
                        id = "gt-${System.currentTimeMillis()}",
                        title = cleanTitle,
                        category = category,
                        bookLabel = label,
                        gender = gender,
                        lunarDay = day,
                        lunarMonth = month,
                        deathYear = deathYear.toIntOrNull()?.takeIf { it >= 1800 },
                        solarDeathDate = solarDeathDate.ifBlank { null },
                        ancestorName = ancestor,
                        note = note.trim()
                    )
                    vm.addItem(item)
                    vm.showToast("✅ Đã ghi \"$cleanTitle\" ($day/$month Âm lịch) vào Sổ Gia Tiên!")
                } else {
                    val updated = editing.copy(
                        title = cleanTitle,
                        category = category,
                        bookLabel = label,
                        gender = gender,
                        lunarDay = day,
                        lunarMonth = month,
                        deathYear = deathYear.toIntOrNull()?.takeIf { it >= 1800 },
                        solarDeathDate = solarDeathDate.ifBlank { null },
                        ancestorName = ancestor,
                        note = note.trim()
                    )
                    vm.updateItem(updated)
                    vm.showToast("✅ Đã cập nhật thông tin Ngày Giỗ.")
                }
                onDone()
            }
            OutlineButton("Hủy", modifier = Modifier.weight(1f)) { onDone() }
        }
    }
}
