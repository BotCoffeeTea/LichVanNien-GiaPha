package com.lichvannien.giapha.ui.giatien

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.BranchDelegate
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.Member
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.SerifFont

@Composable
internal fun ClanMetaDialog(
    initialTitle: String,
    initialHall: String,
    initialPatriarch: String,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember { mutableStateOf(initialTitle) }
    var hall by remember { mutableStateOf(initialHall) }
    var patriarch by remember { mutableStateOf(initialPatriarch) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Thông tin dòng họ", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Tên dòng họ / Tên Họ") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = hall, onValueChange = { hall = it }, label = { Text("Từ đường / Địa chỉ nhà thờ họ") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = patriarch, onValueChange = { patriarch = it }, label = { Text("Người quản sổ / Trưởng tộc") }, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(title, hall, patriarch)
                onDismiss()
            }) { Text("Lưu", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}

@Composable
internal fun CustomizeDialog(
    clanName: String,
    onBackupJson: () -> Unit,
    onRestoreJson: () -> Unit,
    onExportCsv: () -> Unit,
    onImportCsv: () -> Unit,
    onClearTree: () -> Unit,
    onSampleTree: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tuỳ Chỉnh Gia Phả", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                val actions = listOf(
                    "💾 Sao Lưu .JSON (Kèm Ảnh)" to onBackupJson,
                    "📂 Khôi Phục .JSON (Kèm Ảnh)" to onRestoreJson,
                    "📊 Lưu File Excel (.CSV)" to onExportCsv,
                    "📥 Nhập File Excel (.CSV)" to onImportCsv,
                    "🆕 Tạo Mới $clanName" to onClearTree,
                    "🌳 Nạp Lại Cây Gia Phả Mẫu 4 Đời" to onSampleTree,
                )
                actions.forEach { (label, action) ->
                    Text(
                        label,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDismiss()
                                action()
                            }
                            .padding(vertical = 10.dp),
                        fontWeight = FontWeight.Bold,
                        color = LvColors.redDark,
                        fontSize = 13.sp
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } }
    )
}

@Composable
internal fun DelegateDialog(
    vm: AppViewModel,
    members: List<Member>,
    delegates: List<BranchDelegate>,
    onDismiss: () -> Unit,
) {
    var delegateName by remember { mutableStateOf("") }
    var branchRootId by remember { mutableStateOf("") }
    var branchLabel by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Phân Quyền Đại Diện Chi", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Cấp mã ủy quyền lưu trên máy cho người quản lý một Chi/Ngành. Người nhận mã có thể dùng mã này khi nhập liệu thủ công.", fontSize = 11.sp, color = LvColors.textSoft)
                Spacer(Modifier.height(8.dp))
                members.filter { it.generation >= 2 && it.spouseOfId == null }.take(12).forEach { m ->
                    val selected = branchRootId == m.id
                    Text(
                        "• ${m.fullName} (${m.branchName})" + (if (selected) " ✓" else ""),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                branchRootId = m.id
                                branchLabel = m.branchName
                            }
                            .padding(vertical = 5.dp),
                        fontSize = 12.sp,
                        color = if (selected) LvColors.red else LvColors.text,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
                OutlinedTextField(value = delegateName, onValueChange = { delegateName = it }, label = { Text("Tên người đại diện") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = branchLabel, onValueChange = { branchLabel = it }, label = { Text("Tên Chi / Nhánh") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(6.dp))
                PrimaryButton("🔑 Cấp Mã Phân Quyền Chi Này", modifier = Modifier.fillMaxWidth()) {
                    if (branchRootId.isBlank() || delegateName.isBlank()) {
                        vm.showToast("Vui lòng chọn gốc Chi và nhập tên người đại diện.")
                    } else {
                        val d = vm.grantDelegate(delegateName, branchRootId, branchLabel.ifBlank { "Chi" })
                        vm.showToast("🔑 Đã cấp Mã Ủy Quyền \"${d.delegateCode}\" cho ${d.delegateName} quản lý \"${d.branchLabel}\"!")
                        delegateName = ""
                    }
                }
                if (delegates.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text("Danh sách mã ủy quyền", fontWeight = FontWeight.Bold, color = LvColors.brown, fontSize = 12.sp)
                    delegates.forEach { d ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("${d.delegateCode} • ${d.delegateName}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (d.active) LvColors.greenDark else LvColors.slate)
                                Text("Nhánh: ${d.branchLabel} • ${if (d.active) "Đang hiệu lực" else "Đã thu hồi"}", fontSize = 10.sp, color = LvColors.textSoft)
                            }
                            if (d.active) {
                                OutlineButton("Thu Hồi") {
                                    vm.revokeDelegate(d.delegateCode)
                                    vm.showToast("Đã thu hồi quyền Đại diện Chi của mã \"${d.delegateCode}\".")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } }
    )
}

@Composable
internal fun DeleteMemberDialog(
    target: Member,
    members: List<Member>,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var mode by remember(target.id) { mutableStateOf("single") }
    val spouses = target.spouseOfId?.let { emptyList() } ?: members.filter { it.spouseOfId == target.id }
    val descendants = GiaPhaHelpers.descendantCount(members, target.id)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Xóa thành viên khỏi Cây Gia Phả", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Chọn phương án xóa an toàn cho \"${target.fullName}\":", fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                listOf(
                    "single" to "Chỉ xóa riêng ${target.fullName}",
                    "with-spouses" to "Xóa kèm ${spouses.size} vợ/chồng",
                    "subtree" to "Xóa cả nhánh ($descendants con cháu)"
                ).forEach { (key, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { mode = key }
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (mode == key) "◉" else "○", color = if (mode == key) LvColors.red else LvColors.textSoft, fontSize = 14.sp)
                        Spacer(Modifier.width(6.dp))
                        Text(label, fontSize = 12.sp, fontWeight = if (mode == key) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onDelete(mode)
                onDismiss()
            }) { Text("Xóa", color = LvColors.red, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}
