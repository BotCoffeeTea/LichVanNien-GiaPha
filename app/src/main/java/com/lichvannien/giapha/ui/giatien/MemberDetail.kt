package com.lichvannien.giapha.ui.giatien

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.Member
import com.lichvannien.giapha.ui.AppHeader
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont
import java.util.Calendar

@Composable
fun MemberDetailScreen(
    vm: AppViewModel,
    memberId: String,
    onBack: () -> Unit,
    onOpenPrayer: (String, String) -> Unit,
    onEdit: (String) -> Unit,
    onAddMember: (String?, String?) -> Unit,
    onOpenTranh: () -> Unit,
    onCreateGiReminder: (String, String, Int, Int, Int, (String) -> Unit) -> Unit,
    onCreateBirthdayReminder: (String, String, Int, Int, Int?, (String) -> Unit) -> Unit
) {
    val tree = vm.activeTree()
    val member = tree.members.firstOrNull { it.id == memberId }
    if (member == null) {
        Column(Modifier.fillMaxSize()) {
            AppHeader(title = "Hồ sơ thành viên", subtitle = "", onBack = onBack)
            Text("Không tìm thấy thành viên trong Cây Gia Phả hiện tại.", modifier = Modifier.padding(16.dp), color = LvColors.textSoft)
        }
        return
    }
    val viewer = tree.members.firstOrNull { it.id == tree.viewerMemberId }
    val region = vm.giaPhaStore.region
    val kin = GiaPhaHelpers.kinship(viewer, member, tree.members, region)
    val reverse = if (viewer != null && viewer.id != member.id) GiaPhaHelpers.kinship(member, viewer, tree.members, region) else null
    val age = GiaPhaHelpers.ageText(member.birthYear, member.deathYear, Calendar.getInstance().get(Calendar.YEAR))
    var showDelete by remember { mutableStateOf(false) }
    var showCountdown by remember { mutableStateOf<String?>(null) }
    var giReminderMessage by remember { mutableStateOf<String?>(null) }
    var giReminderSaving by remember { mutableStateOf(false) }
    var showGiLeadDialog by remember { mutableStateOf(false) }
    var giLeadDays by remember { mutableStateOf(0) }
    var birthdayReminderMessage by remember { mutableStateOf<String?>(null) }
    var birthdayReminderSaving by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        AppHeader(
            title = if (member.isDeceased) "HỒ SƠ BẬC TIÊN NHÂN" else "THÀNH VIÊN HIỆN TIỀN",
            subtitle = "${tree.clanTitle} • Đời ${member.generation} • ${member.branchName}",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            MemberProfileCard(member = member, age = age)
            Spacer(Modifier.height(10.dp))

            KinshipSectionCard(
                vm = vm,
                member = member,
                viewer = viewer,
                kin = kin,
                reverse = reverse,
                region = region,
            )
            Spacer(Modifier.height(10.dp))

            if (member.isDeceased && member.lunarDeathDay != null && member.lunarDeathMonth != null) {
                DeceasedReminderActions(
                    member = member,
                    onOpenPrayer = { onOpenPrayer("khan-cung-gio", GiaPhaHelpers.buildHonorificName(member)) },
                    onCountdown = {
                        val item = GiaPhaHelpers.buildAnniversaryFromMember(member, tree)
                        if (item != null) {
                            val occ = GiaPhaHelpers.resolveOccurrence(item, Calendar.getInstance())
                            if (occ != null) {
                                showCountdown = "Ngày giỗ tới: %02d/%02d/%d (còn %d ngày)\nCáo Giỗ (Tiên Thường): %02d/%02d/%d\nMốc: ${occ.milestone.fullLabel}".format(
                                    occ.solarDay, occ.solarMonth, occ.solarYear, occ.daysRemaining,
                                    occ.tienDay, occ.tienMonth, occ.tienYear
                                )
                            } else {
                                vm.showToast("Không tính được ngày giỗ cho mục này.")
                            }
                        }
                    },
                    onCreateGi = {
                        if (!giReminderSaving) {
                            giLeadDays = 0
                            showGiLeadDialog = true
                        }
                    },
                )
            }

            if (!member.isDeceased) {
                val birthDayValue = member.birthDay
                val birthMonthValue = member.birthMonth
                LivingMemberActions(
                    member = member,
                    showBirthdayReminder = birthDayValue != null && birthMonthValue != null,
                    onCreateBirthday = {
                        if (!birthdayReminderSaving && birthDayValue != null && birthMonthValue != null) {
                            birthdayReminderSaving = true
                            onCreateBirthdayReminder(
                                member.id,
                                member.fullName,
                                birthDayValue,
                                birthMonthValue,
                                member.birthYear
                            ) { message ->
                                birthdayReminderSaving = false
                                birthdayReminderMessage = message
                            }
                        }
                    },
                )
            }

            MemberAdminActions(
                member = member,
                onEdit = { onEdit(member.id) },
                onAddSpouse = { onAddMember(null, member.id) },
                onAddChild = { onAddMember(member.id, null) },
                onMoveUp = { vm.moveMemberOrder(member.id, "up") },
                onMoveDown = { vm.moveMemberOrder(member.id, "down") },
                onOpenTranh = onOpenTranh,
                onDelete = { showDelete = true },
            )
            Spacer(Modifier.height(20.dp))
        }
    }

    showCountdown?.let { msg ->
        MemberMessageDialog(title = "Đếm Ngược Giỗ", message = msg, onDismiss = { showCountdown = null })
    }

    if (showGiLeadDialog) {
        val day = member.lunarDeathDay
        val month = member.lunarDeathMonth
        GiLeadDialog(
            day = day,
            month = month,
            leadDays = giLeadDays,
            onLeadChange = { giLeadDays = it },
            onCreate = {
                if (day != null && month != null && !giReminderSaving) {
                    val lead = giLeadDays
                    showGiLeadDialog = false
                    giReminderSaving = true
                    onCreateGiReminder(member.id, member.fullName, day, month, lead) { message ->
                        giReminderSaving = false
                        giReminderMessage = message
                    }
                }
            },
            onDismiss = { showGiLeadDialog = false },
        )
    }

    giReminderMessage?.let { msg ->
        MemberMessageDialog(title = "Nhắc giỗ", message = msg, onDismiss = { giReminderMessage = null })
    }

    birthdayReminderMessage?.let { msg ->
        MemberMessageDialog(title = "Nhắc sinh nhật", message = msg, onDismiss = { birthdayReminderMessage = null })
    }

    if (showDelete) {
        val spouses = tree.members.filter { it.spouseOfId == member.id }
        val descendants = GiaPhaHelpers.descendantCount(tree.members, member.id)
        DeleteMemberConfirmDialog(
            member = member,
            spouses = spouses,
            descendants = descendants,
            onConfirm = { mode ->
                vm.deleteMember(member.id, mode)
                vm.showToast("Đã xóa thành viên khỏi Cây Gia Phả.")
                showDelete = false
                onBack()
            },
            onDismiss = { showDelete = false },
        )
    }
}

@Composable
private fun MemberProfileCard(member: Member, age: String) {
    SectionCard(background = LvColors.creamLight) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (member.isDeceased) LvColors.red else LvColors.teal)
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Text(if (member.isDeceased) "🪷 Tiên nhân" else "👤 Hiện tiền", color = LvColors.cream, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(LvColors.cream)
                    .border(1.dp, LvColors.amber, RoundedCornerShape(12.dp))
                    .padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Text("Đời ${member.generation} • ${if (member.generation == 1) "Thủy Tổ" else member.branchName}", color = LvColors.brownDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(member.fullName, fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 20.sp, color = LvColors.redDark)
        if (!member.roleBadge.isNullOrBlank()) {
            Text("Danh hiệu: ${member.roleBadge}", fontSize = 12.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        }
        val birth = listOfNotNull(
            member.birthDay?.let { "%02d".format(it) },
            member.birthMonth?.let { "%02d".format(it) },
            member.birthYear?.toString()
        ).joinToString("/")
        if (birth.isNotBlank()) Text("Sinh: $birth", fontSize = 12.sp, color = LvColors.textSoft)
        if (member.deathYear != null) Text("Mất năm: ${member.deathYear}", fontSize = 12.sp, color = LvColors.textSoft)
        if (age.isNotBlank()) Text("Tuổi: $age", fontSize = 12.sp, color = LvColors.brown)
        val ord = if (member.birthOrder == 1) "Con trưởng" else "Con thứ ${member.birthOrder}"
        Text("Thứ bậc: $ord", fontSize = 12.sp, color = LvColors.textSoft)
        if (member.isDeceased) {
            if (!member.huyName.isNullOrBlank()) Text("Tên Húy: ${member.huyName}", fontSize = 12.sp, color = LvColors.text)
            if (!member.thuyName.isNullOrBlank()) Text("Tên Thụy / Hiệu: ${member.thuyName}", fontSize = 12.sp, color = LvColors.text)
            if (member.lunarDeathDay != null && member.lunarDeathMonth != null) {
                Text("Ngày giỗ: ${member.lunarDeathDay}/${member.lunarDeathMonth} Âm lịch", fontSize = 12.sp, color = LvColors.red, fontWeight = FontWeight.Bold)
            }
            if (!member.graveLocation.isNullOrBlank()) Text("Phần mộ: ${member.graveLocation}", fontSize = 12.sp, color = LvColors.textSoft)
        } else {
            if (!member.residence.isNullOrBlank()) Text("Nơi ở: ${member.residence}", fontSize = 12.sp, color = LvColors.textSoft)
            if (!member.phone.isNullOrBlank()) Text("Điện thoại: ${member.phone}", fontSize = 12.sp, color = LvColors.textSoft)
            if (!member.zaloPhone.isNullOrBlank()) Text("Zalo: ${member.zaloPhone}", fontSize = 12.sp, color = LvColors.textSoft)
            if (!member.socialUrl.isNullOrBlank()) Text("MXH: ${member.socialUrl}", fontSize = 12.sp, color = LvColors.blue)
        }
        if (!member.note.isNullOrBlank()) Text("Ghi chú: ${member.note}", fontSize = 12.sp, color = LvColors.textSoft)
    }
}

@Composable
private fun KinshipSectionCard(
    vm: AppViewModel,
    member: Member,
    viewer: Member?,
    kin: GiaPhaHelpers.KinshipResult?,
    reverse: GiaPhaHelpers.KinshipResult?,
    region: String,
) {
    SectionCard {
        Text("🤝 Xưng hô theo vai vế", fontFamily = SerifFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LvColors.redDark)
        Spacer(Modifier.height(6.dp))
        if (kin != null && viewer != null) {
            Text("Bạn gọi người này: ${kin.callOther}", fontSize = 13.sp, color = LvColors.tealDark, fontWeight = FontWeight.Bold)
            Text("Bạn xưng là: ${kin.selfCall}", fontSize = 13.sp, color = LvColors.tealDark, fontWeight = FontWeight.Bold)
            reverse?.let { Text("⇄ Chiều ngược lại (người này gọi bạn): ${it.callOther}", fontSize = 12.sp, color = LvColors.textSoft) }
            Text("Đang xét theo góc nhìn của \"${viewer.fullName}\" — ${GiaPhaHelpers.regionLabels[region]}", fontSize = 10.sp, color = LvColors.textSoft)
        } else if (viewer?.id == member.id) {
            Text("Đây chính là bạn (Gia chủ đang chọn ở tab Cây Gia Phả).", fontSize = 12.sp, color = LvColors.textSoft)
        } else {
            Text("Chưa chọn thành viên đứng xem xưng hô. Hãy quay lại tab Cây Gia Phả và chọn \"Xem xưng hô theo vai của\" một thành viên hiện tiền.", fontSize = 12.sp, color = LvColors.textSoft)
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("bac", "trung", "nam").forEach { key ->
                val selected = region == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) LvColors.red else LvColors.creamLight)
                        .border(1.dp, if (selected) LvColors.red else LvColors.borderGold, RoundedCornerShape(50))
                        .clickable { vm.setRegion(key) }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(GiaPhaHelpers.regionLabels[key] ?: key, fontSize = 11.sp, color = if (selected) LvColors.cream else LvColors.brown, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun DeceasedReminderActions(
    member: Member,
    onOpenPrayer: () -> Unit,
    onCountdown: () -> Unit,
    onCreateGi: () -> Unit,
) {
    PrimaryButton("🙏 Mở Văn Khấn Cụ", modifier = Modifier.fillMaxWidth()) { onOpenPrayer() }
    Spacer(Modifier.height(6.dp))
    OutlineButton("⏳ Đếm Ngược Giỗ", modifier = Modifier.fillMaxWidth()) { onCountdown() }
    Spacer(Modifier.height(6.dp))
    OutlineButton("Tạo nhắc giỗ", modifier = Modifier.fillMaxWidth()) {
        if (member.lunarDeathDay != null && member.lunarDeathMonth != null) onCreateGi()
    }
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun LivingMemberActions(
    member: Member,
    showBirthdayReminder: Boolean,
    onCreateBirthday: () -> Unit,
) {
    val context = LocalContext.current
    if (showBirthdayReminder) {
        OutlineButton("Tạo nhắc sinh nhật", modifier = Modifier.fillMaxWidth()) { onCreateBirthday() }
        Spacer(Modifier.height(6.dp))
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        if (!member.phone.isNullOrBlank()) {
            OutlineButton("📞 Gọi Điện", modifier = Modifier.weight(1f)) {
                runCatching { context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${member.phone}"))) }
            }
        }
        val zalo = member.zaloPhone?.takeIf { it.isNotBlank() } ?: member.phone
        if (!zalo.isNullOrBlank()) {
            OutlineButton("💬 Nhắn Zalo", modifier = Modifier.weight(1f)) {
                runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://zalo.me/$zalo"))) }
            }
        }
    }
    Spacer(Modifier.height(6.dp))
    if (!member.socialUrl.isNullOrBlank()) {
        OutlineButton("🌐 Mở MXH", modifier = Modifier.fillMaxWidth()) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(member.socialUrl))) }
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
private fun MemberAdminActions(
    member: Member,
    onEdit: () -> Unit,
    onAddSpouse: () -> Unit,
    onAddChild: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onOpenTranh: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        OutlineButton("✏️ Chỉnh Sửa Hồ Sơ", modifier = Modifier.weight(1f)) { onEdit() }
        if (member.spouseOfId == null) {
            OutlineButton("＋ Vợ/Chồng", modifier = Modifier.weight(1f)) { onAddSpouse() }
            OutlineButton("＋ Con", modifier = Modifier.weight(1f)) { onAddChild() }
        }
    }
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        OutlineButton("⬆️ Đôn thứ bậc lên", modifier = Modifier.weight(1f)) { onMoveUp() }
        OutlineButton("⬇️ Xuống thứ bậc", modifier = Modifier.weight(1f)) { onMoveDown() }
    }
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        OutlineButton("🌳 Xem Tranh Phả Đồ", modifier = Modifier.weight(1f)) { onOpenTranh() }
        OutlineButton("🗑️ Xóa", modifier = Modifier.weight(1f), color = LvColors.red) { onDelete() }
    }
}

@Composable
private fun MemberMessageDialog(title: String, message: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
    )
}

@Composable
private fun GiLeadDialog(
    day: Int?,
    month: Int?,
    leadDays: Int,
    onLeadChange: (Int) -> Unit,
    onCreate: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tạo nhắc giỗ", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text(
                    "Chọn thời điểm nhắc cho ngày giỗ ${day ?: 0}/${month ?: 0} Âm lịch:",
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(6.dp))
                listOf(
                    0 to "Đúng ngày",
                    1 to "Trước 1 ngày",
                    3 to "Trước 3 ngày",
                    7 to "Trước 7 ngày"
                ).forEach { (days, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { onLeadChange(days) }.padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (leadDays == days) "◉" else "○", color = if (leadDays == days) LvColors.red else LvColors.textSoft)
                        Spacer(Modifier.width(6.dp))
                        Text(label, fontSize = 12.sp, fontWeight = if (leadDays == days) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onCreate) { Text("Tạo nhắc", color = LvColors.red, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}

@Composable
private fun DeleteMemberConfirmDialog(
    member: Member,
    spouses: List<Member>,
    descendants: Int,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var mode by remember { mutableStateOf("single") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Xác nhận xóa thành viên", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Chọn phương án xóa an toàn cho \"${member.fullName}\":", fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                listOf(
                    "single" to "Chỉ xóa riêng ${member.fullName}",
                    "with-spouses" to "Xóa kèm ${spouses.size} vợ/chồng",
                    "subtree" to "Xóa cả nhánh ($descendants con cháu)"
                ).forEach { (key, label) ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { mode = key }.padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(if (mode == key) "◉" else "○", color = if (mode == key) LvColors.red else LvColors.textSoft)
                        Spacer(Modifier.width(6.dp))
                        Text(label, fontSize = 12.sp, fontWeight = if (mode == key) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(mode) }) { Text("Xóa", color = LvColors.red, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } }
    )
}
