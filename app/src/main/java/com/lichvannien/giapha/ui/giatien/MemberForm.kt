package com.lichvannien.giapha.ui.giatien

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.Member
import com.lichvannien.giapha.data.Profile
import com.lichvannien.giapha.ui.AppHeader
import com.lichvannien.giapha.ui.FieldLabel
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PillChip
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont
import java.io.ByteArrayOutputStream

private class MemberFormState(
    existing: Member?,
    defaultBranch: String,
    defaultBirthOrder: Int,
    defaultSpouseOrder: Int,
    defaultMotherId: String,
) {
    var fullName by mutableStateOf(existing?.fullName ?: "")
    var gender by mutableStateOf(existing?.gender ?: "nam")
    var branchName by mutableStateOf(existing?.branchName ?: defaultBranch)
    var birthOrder by mutableStateOf((existing?.birthOrder ?: defaultBirthOrder).toString())
    var roleBadge by mutableStateOf(existing?.roleBadge ?: "")
    var spouseOrder by mutableStateOf((existing?.spouseOrder ?: defaultSpouseOrder).toString())
    var birthDay by mutableStateOf(existing?.birthDay?.toString() ?: "")
    var birthMonth by mutableStateOf(existing?.birthMonth?.toString() ?: "")
    var birthYear by mutableStateOf(existing?.birthYear?.toString() ?: "")
    var isDeceased by mutableStateOf(existing?.isDeceased ?: false)
    var deathYear by mutableStateOf(existing?.deathYear?.toString() ?: "")
    var huyName by mutableStateOf(existing?.huyName ?: "")
    var thuyName by mutableStateOf(existing?.thuyName ?: "")
    var lunarDeathDay by mutableStateOf(existing?.lunarDeathDay?.toString() ?: "")
    var lunarDeathMonth by mutableStateOf(existing?.lunarDeathMonth?.toString() ?: "")
    var graveLocation by mutableStateOf(existing?.graveLocation ?: "")
    var autoSync by mutableStateOf(existing?.autoSyncSoGio ?: true)
    var phone by mutableStateOf(existing?.phone ?: "")
    var zaloPhone by mutableStateOf(existing?.zaloPhone ?: "")
    var socialUrl by mutableStateOf(existing?.socialUrl ?: "")
    var residence by mutableStateOf(existing?.residence ?: "")
    var note by mutableStateOf(existing?.note ?: "")
    var avatarDataUrl by mutableStateOf(existing?.avatarDataUrl ?: "")
    var motherId by mutableStateOf(existing?.motherId ?: defaultMotherId)

    fun fillFromProfile(profile: Profile) {
        if (profile.ownerName.isNotBlank()) fullName = profile.ownerName
        if (profile.birthYear != null) birthYear = profile.birthYear.toString()
        if (profile.phone.isNotBlank()) phone = profile.phone
        if (profile.address.isNotBlank()) residence = profile.address
    }

    fun buildDraft(
        existing: Member?,
        parentId: String?,
        spouseOfId: String?,
        generation: Int,
        members: List<Member>,
    ): Member? {
        val cleanName = GiaPhaHelpers.normalizeName(fullName)
        if (cleanName.isEmpty()) return null
        val d = parseBoundedInt(birthDay, 1..31)
        val m = parseBoundedInt(birthMonth, 1..12)
        val y = parseBoundedInt(birthYear, 1000..2200)
        val deceased = isDeceased
        val dd = if (deceased) parseBoundedInt(lunarDeathDay, 1..30) else null
        val dm = if (deceased) parseBoundedInt(lunarDeathMonth, 1..12) else null
        return Member(
            id = existing?.id ?: "gp-${System.currentTimeMillis()}-${(1000..9999).random()}",
            fullName = cleanName,
            gender = gender,
            generation = generation,
            branchName = branchName.trim().ifEmpty { "Chi Nhất" },
            birthOrder = parsePositiveOrder(birthOrder),
            roleBadge = roleBadge.trim().ifEmpty { null },
            parentId = if (existing != null) existing.parentId else parentId,
            motherId = motherId.ifBlank { null },
            spouseOfId = if (existing != null) existing.spouseOfId else spouseOfId,
            spouseOrder = resolveSpouseOrder(existing, spouseOfId, spouseOrder, members),
            birthDay = d,
            birthMonth = m,
            birthYear = y,
            isDeceased = deceased,
            deathYear = if (deceased) deathYear.toIntOrNull() else null,
            huyName = if (deceased) huyName.trim().ifEmpty { null } else null,
            thuyName = if (deceased) thuyName.trim().ifEmpty { null } else null,
            lunarDeathDay = dd,
            lunarDeathMonth = dm,
            graveLocation = if (deceased) graveLocation.trim().ifEmpty { null } else null,
            autoSyncSoGio = deceased && dd != null && dm != null && autoSync,
            phone = if (!deceased) phone.trim().ifEmpty { null } else null,
            zaloPhone = if (!deceased) zaloPhone.trim().ifEmpty { null } else null,
            socialUrl = if (!deceased) socialUrl.trim().ifEmpty { null } else null,
            residence = if (!deceased) residence.trim().ifEmpty { null } else null,
            note = note.trim().ifEmpty { null },
            avatarDataUrl = avatarDataUrl.ifBlank { null },
        )
    }
}

@Composable
fun MemberFormScreen(
    vm: AppViewModel,
    memberId: String?,
    parentId: String?,
    spouseOfId: String?,
    addAncestor: Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val tree = vm.activeTree()
    val existing = tree.members.firstOrNull { it.id == memberId }
    val parent = tree.members.firstOrNull { it.id == parentId }
    val spouseOf = tree.members.firstOrNull { it.id == spouseOfId }

    if (addAncestor) {
        AncestorForm(vm, onBack)
        return
    }

    val defaultBranch = existing?.branchName ?: parent?.branchName ?: spouseOf?.branchName ?: "Chi Nhất"
    val generation = existing?.generation ?: when {
        parent != null -> parent.generation + 1
        spouseOf != null -> spouseOf.generation
        else -> 1
    }
    val siblings = if (parent != null || existing != null) {
        tree.members.filter { it.parentId == (parent?.id ?: existing?.parentId) && it.id != existing?.id && it.spouseOfId == null }
    } else emptyList()
    val defaultSpouseOrder = existing?.spouseOrder
        ?: (spouseOf?.let { GiaPhaHelpers.getSpouses(tree.members, it.id).size + 1 } ?: 1)
    val defaultMotherId = existing?.motherId
        ?: parent?.let { p -> GiaPhaHelpers.getSpouses(tree.members, p.id).firstOrNull()?.id }
        ?: ""

    val state = remember(memberId, parentId, spouseOfId) {
        MemberFormState(
            existing = existing,
            defaultBranch = defaultBranch,
            defaultBirthOrder = siblings.size + 1,
            defaultSpouseOrder = defaultSpouseOrder,
            defaultMotherId = defaultMotherId,
        )
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            val encoded = encodeAvatarData(context, uri)
            if (encoded != null) state.avatarDataUrl = encoded else vm.showToast("⚠️ Không đọc được ảnh đã chọn.")
        }
    }

    val branchSuggestions = (GiaPhaHelpers.branchNames(tree.members) + listOf("Chi Nhất", "Chi Nhì", "Chi Ba", "Chi Tư")).distinct()
    val parentSpouses = parent?.let { GiaPhaHelpers.getSpouses(tree.members, it.id) } ?: emptyList()
    val showSpouseOrder = spouseOfId != null || existing?.spouseOfId != null

    fun save() {
        val draft = state.buildDraft(existing, parentId, spouseOfId, generation, tree.members)
        if (draft == null) {
            vm.showToast("Vui lòng nhập Họ và tên thành viên.")
            return
        }
        if (existing != null) {
            vm.updateMember(existing.id) { old -> mergeMemberUpdate(old, draft) }
            vm.showToast("Đã cập nhật thông tin thành viên.")
        } else {
            vm.addMember(draft)
            vm.showToast("Đã thêm \"${draft.fullName}\" vào Cây Gia Phả.")
        }
        onBack()
    }

    Column(Modifier.fillMaxSize()) {
        AppHeader(
            title = when {
                existing != null -> "Sửa Hồ Sơ Thành Viên"
                spouseOfId != null -> "Thêm Vợ / Chồng"
                parentId != null -> "Thêm Con"
                else -> "Thêm Thành Viên"
            },
            subtitle = "Cây Gia Phả & Vai Vế • Đời $generation",
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            BasicInfoCard(
                state = state,
                branchSuggestions = branchSuggestions,
                parentSpouses = parentSpouses,
                showSpouseOrder = showSpouseOrder,
                onPickAvatar = { imagePicker.launch("image/*") },
                onFillProfile = {
                    state.fillFromProfile(vm.profile)
                    vm.showToast("Đã điền thông tin từ Hồ sơ Gia chủ.")
                },
            )
            Spacer(Modifier.height(10.dp))
            WorshipAndContactCard(state)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                PrimaryButton(
                    text = if (existing == null) "💾 Lưu Vào Cây Gia Phả" else "💾 Lưu Cập Nhật",
                    modifier = Modifier.weight(1f)
                ) { save() }
                OutlineButton("Hủy", modifier = Modifier.weight(1f)) { onBack() }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun BasicInfoCard(
    state: MemberFormState,
    branchSuggestions: List<String>,
    parentSpouses: List<Member>,
    showSpouseOrder: Boolean,
    onPickAvatar: () -> Unit,
    onFillProfile: () -> Unit,
) {
    SectionCard {
        Text("👤 Thông tin cơ bản", fontFamily = SerifFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LvColors.redDark)
        Spacer(Modifier.height(8.dp))
        FieldLabel("Họ và tên thường gọi *")
        OutlinedTextField(
            value = state.fullName,
            onValueChange = { state.fullName = it },
            placeholder = { Text("VD: Nguyễn Văn Bình") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(6.dp))
        OutlineButton("✨ Điền nhanh thông tin của Tôi cài sẵn trong Hồ sơ") { onFillProfile() }
        Spacer(Modifier.height(8.dp))
        FieldLabel("Giới tính")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PillChip("Nam", state.gender == "nam") { state.gender = "nam" }
            PillChip("Nữ", state.gender == "nu") { state.gender = "nu" }
        }
        Spacer(Modifier.height(8.dp))
        FieldLabel("Chi / Nhánh")
        OutlinedTextField(value = state.branchName, onValueChange = { state.branchName = it }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            branchSuggestions.forEach { b -> PillChip(b, state.branchName == b) { state.branchName = b } }
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                FieldLabel("Thứ bậc Anh/Chị/Em")
                OutlinedTextField(
                    value = state.birthOrder,
                    onValueChange = { state.birthOrder = it.filter { c -> c.isDigit() }.take(2) },
                    placeholder = { Text("1 = Con trưởng") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
            if (showSpouseOrder) {
                Column(Modifier.weight(1f)) {
                    FieldLabel("Thứ bậc Vợ (1=Bà Cả...)")
                    OutlinedTextField(
                        value = state.spouseOrder,
                        onValueChange = { state.spouseOrder = it.filter { c -> c.isDigit() }.take(2) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        }
        if (parentSpouses.size > 1) {
            Spacer(Modifier.height(8.dp))
            FieldLabel("Con của mẹ nào")
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                parentSpouses.forEach { sp ->
                    PillChip(sp.fullName, state.motherId == sp.id) { state.motherId = sp.id }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        FieldLabel("Ảnh đại diện")
        Row(verticalAlignment = Alignment.CenterVertically) {
            val avatarBitmap = remember(state.avatarDataUrl) { decodeAvatar(state.avatarDataUrl) }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(LvColors.cream)
                    .border(1.5.dp, LvColors.borderGold, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (avatarBitmap != null) {
                    Image(bitmap = avatarBitmap, contentDescription = "Ảnh đại diện xem trước", modifier = Modifier.size(64.dp))
                } else {
                    Text("🖼️", fontSize = 22.sp)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column {
                OutlineButton("Chọn ảnh đại diện") { onPickAvatar() }
                Spacer(Modifier.height(4.dp))
                if (state.avatarDataUrl.isNotBlank()) {
                    OutlineButton("Gỡ ảnh", color = LvColors.red) { state.avatarDataUrl = "" }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        FieldLabel("Danh hiệu trong Tộc (nếu có)")
        OutlinedTextField(
            value = state.roleBadge,
            onValueChange = { state.roleBadge = it },
            placeholder = { Text("VD: Trưởng Tộc, Trưởng Chi, Đích Tôn") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(Modifier.height(8.dp))
        FieldLabel("Ngày / Tháng / Năm sinh")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedTextField(
                value = state.birthDay,
                onValueChange = { state.birthDay = it.filter { c -> c.isDigit() }.take(2) },
                label = { Text("Ngày") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = state.birthMonth,
                onValueChange = { state.birthMonth = it.filter { c -> c.isDigit() }.take(2) },
                label = { Text("Tháng") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            OutlinedTextField(
                value = state.birthYear,
                onValueChange = { state.birthYear = it.filter { c -> c.isDigit() }.take(4) },
                label = { Text("Năm") },
                modifier = Modifier.weight(1.2f),
                singleLine = true
            )
        }
    }
}

@Composable
private fun WorshipAndContactCard(state: MemberFormState) {
    SectionCard {
        Text("🪷 Thông Tin Thờ Tự & Ngày Giỗ Âm Lịch", fontFamily = SerifFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LvColors.redDark)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = state.isDeceased, onCheckedChange = { state.isDeceased = it })
            Text("Bậc Tiên Nhân (Đã khuất — đồng bộ Ngày Giỗ nếu biết)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LvColors.brown)
        }
        if (state.isDeceased) {
            OutlinedTextField(value = state.huyName, onValueChange = { state.huyName = it }, label = { Text("Tên Húy (khấn giỗ)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = state.thuyName, onValueChange = { state.thuyName = it }, label = { Text("Tên Thụy / Hiệu / Pháp danh") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = state.lunarDeathDay,
                    onValueChange = { state.lunarDeathDay = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("Ngày Giỗ (ÂL 1–30)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = state.lunarDeathMonth,
                    onValueChange = { state.lunarDeathMonth = it.filter { c -> c.isDigit() }.take(2) },
                    label = { Text("Tháng Giỗ (ÂL 1–12)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = state.deathYear, onValueChange = { state.deathYear = it.filter { c -> c.isDigit() }.take(4) }, label = { Text("Năm mất") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = state.graveLocation, onValueChange = { state.graveLocation = it }, label = { Text("Vị trí phần mộ / Khu nghĩa trang") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = state.autoSync, onCheckedChange = { state.autoSync = it })
                Text("Tự động đưa Ngày Giỗ này sang tab \"Sổ Giỗ & Lễ Chạp\"", fontSize = 11.sp, color = LvColors.text)
            }
            if (state.lunarDeathDay.isBlank() || state.lunarDeathMonth.isBlank()) {
                Text("Chưa rõ ngày/tháng mất: Chỉ lưu trên Cây Gia Phả & Tranh Phả Đồ, không tạo lịch nhắc giỗ lẻ bên Sổ Giỗ.", fontSize = 10.sp, color = LvColors.textSoft)
            }
        } else {
            Text("💼 Thông Tin Liên Lạc & Kết Nối Thân Tộc", fontFamily = SerifFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = LvColors.redDark)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = state.phone, onValueChange = { state.phone = it }, label = { Text("Số điện thoại") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = state.zaloPhone, onValueChange = { state.zaloPhone = it }, label = { Text("Số Zalo (nếu khác SĐT)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = state.residence, onValueChange = { state.residence = it }, label = { Text("Nơi sinh sống / công tác") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(value = state.socialUrl, onValueChange = { state.socialUrl = it }, label = { Text("Liên kết MXH (Facebook...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(value = state.note, onValueChange = { state.note = it }, label = { Text("Ghi chú") }, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun AncestorForm(vm: AppViewModel, onBack: () -> Unit) {
    var fullName by remember { mutableStateOf("") }
    var spouseName by remember { mutableStateOf("") }
    var huyName by remember { mutableStateOf("") }
    var lunarDay by remember { mutableStateOf("") }
    var lunarMonth by remember { mutableStateOf("") }
    var deathYear by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize()) {
        AppHeader(title = "Thêm Tổ Tiên Đời Trên (+1 Đời)", subtitle = "Đôn toàn bộ con cháu lên +1 Đời", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            SectionCard {
                Text("🏛️ Lập Thủy Tổ Đời 1 mới", fontFamily = SerifFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LvColors.redDark)
                Spacer(Modifier.height(4.dp))
                Text("Khi bổ sung Cụ Tổ đời trên, toàn bộ thành viên hiện có sẽ được tự động đôn lên +1 Đời và giữ nguyên quan hệ cha con, vợ chồng.", fontSize = 11.sp, color = LvColors.textSoft)
                Spacer(Modifier.height(8.dp))
                FieldLabel("Họ tên Cụ Tổ Đời 1 mới *")
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                FieldLabel("Họ tên Vợ/Chồng của Cụ Tổ (tùy chọn)")
                OutlinedTextField(value = spouseName, onValueChange = { spouseName = it }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                FieldLabel("Tên Húy")
                OutlinedTextField(value = huyName, onValueChange = { huyName = it }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                FieldLabel("Ngày / Tháng mất Âm lịch")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = lunarDay,
                        onValueChange = { lunarDay = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Ngày") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = lunarMonth,
                        onValueChange = { lunarMonth = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Tháng") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Spacer(Modifier.height(8.dp))
                FieldLabel("Năm mất")
                OutlinedTextField(value = deathYear, onValueChange = { deathYear = it.filter { c -> c.isDigit() }.take(4) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(12.dp))
                PrimaryButton("⏫ Đôn Cả Họ Lên +1 Đời & Lưu Tổ Tiên", modifier = Modifier.fillMaxWidth()) {
                    if (GiaPhaHelpers.normalizeName(fullName).isEmpty()) {
                        vm.showToast("Vui lòng nhập Họ tên Cụ Tổ đời trên cần bổ sung.")
                    } else {
                        vm.addAncestorAbove(
                            fullName = fullName,
                            spouseName = spouseName,
                            huyName = huyName,
                            lunarDay = lunarDay.toIntOrNull()?.takeIf { it in 1..30 },
                            lunarMonth = lunarMonth.toIntOrNull()?.takeIf { it in 1..12 },
                            deathYear = deathYear.toIntOrNull()
                        )
                        vm.showToast("Đã lập \"${GiaPhaHelpers.normalizeName(fullName)}\" làm Thủy Tổ Đời 1 & tự động đôn toàn bộ con cháu lên +1 Đời!")
                        onBack()
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlineButton("Hủy", modifier = Modifier.fillMaxWidth()) { onBack() }
            }
        }
    }
}

private fun parseBoundedInt(raw: String, range: IntRange): Int? = raw.toIntOrNull()?.takeIf { it in range }

private fun parsePositiveOrder(raw: String): Int = (raw.toIntOrNull() ?: 1).coerceAtLeast(1)

private fun resolveSpouseOrder(
    existing: Member?,
    newSpouseOfId: String?,
    raw: String,
    members: List<Member>,
): Int? {
    if (existing != null) {
        return if (existing.spouseOfId != null) parsePositiveOrder(raw) else existing.spouseOrder
    }
    if (newSpouseOfId == null) return null
    val baseSpouses = GiaPhaHelpers.getSpouses(members, newSpouseOfId).size
    return (raw.toIntOrNull() ?: (baseSpouses + 1)).coerceAtLeast(1)
}

private fun mergeMemberUpdate(old: Member, draft: Member): Member = old.copy(
    fullName = draft.fullName,
    gender = draft.gender,
    branchName = draft.branchName,
    birthOrder = draft.birthOrder,
    roleBadge = draft.roleBadge,
    spouseOrder = draft.spouseOrder,
    birthDay = draft.birthDay,
    birthMonth = draft.birthMonth,
    birthYear = draft.birthYear,
    isDeceased = draft.isDeceased,
    deathYear = draft.deathYear,
    huyName = draft.huyName,
    thuyName = draft.thuyName,
    lunarDeathDay = draft.lunarDeathDay,
    lunarDeathMonth = draft.lunarDeathMonth,
    graveLocation = draft.graveLocation,
    autoSyncSoGio = draft.autoSyncSoGio,
    phone = draft.phone,
    zaloPhone = draft.zaloPhone,
    socialUrl = draft.socialUrl,
    residence = draft.residence,
    note = draft.note,
    avatarDataUrl = draft.avatarDataUrl,
    motherId = draft.motherId,
)

private fun encodeAvatarData(context: Context, uri: Uri): String? = runCatching {
    val input = context.contentResolver.openInputStream(uri) ?: return@runCatching null
    val bmp = input.use { BitmapFactory.decodeStream(it) } ?: return@runCatching null
    val maxSide = 360
    val scale = if (bmp.width > maxSide || bmp.height > maxSide) {
        maxSide.toFloat() / maxOf(bmp.width, bmp.height)
    } else {
        1f
    }
    val resized = if (scale < 1f) {
        Bitmap.createScaledBitmap(
            bmp,
            (bmp.width * scale).toInt().coerceAtLeast(1),
            (bmp.height * scale).toInt().coerceAtLeast(1),
            true,
        )
    } else {
        bmp
    }
    val out = ByteArrayOutputStream()
    resized.compress(Bitmap.CompressFormat.JPEG, 80, out)
    "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
}.getOrNull()
