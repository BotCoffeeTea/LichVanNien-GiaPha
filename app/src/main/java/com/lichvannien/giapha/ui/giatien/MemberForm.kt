package com.lichvannien.giapha.ui.giatien

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.Image
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.Member
import com.lichvannien.giapha.ui.AppHeader
import com.lichvannien.giapha.ui.FieldLabel
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PillChip
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont
import java.io.ByteArrayOutputStream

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

    var fullName by remember(memberId, parentId, spouseOfId) { mutableStateOf(existing?.fullName ?: "") }
    var gender by remember(memberId) { mutableStateOf(existing?.gender ?: "nam") }
    var branchName by remember(memberId, parentId, spouseOfId) { mutableStateOf(defaultBranch) }
    var birthOrder by remember(memberId) { mutableStateOf((existing?.birthOrder ?: (siblings.size + 1)).toString()) }
    var roleBadge by remember(memberId) { mutableStateOf(existing?.roleBadge ?: "") }
    var spouseOrder by remember(memberId) {
        mutableStateOf(
            (existing?.spouseOrder ?: (spouseOf?.let { GiaPhaHelpers.getSpouses(tree.members, it.id).size + 1 } ?: 1)).toString()
        )
    }
    var birthDay by remember(memberId) { mutableStateOf(existing?.birthDay?.toString() ?: "") }
    var birthMonth by remember(memberId) { mutableStateOf(existing?.birthMonth?.toString() ?: "") }
    var birthYear by remember(memberId) { mutableStateOf(existing?.birthYear?.toString() ?: "") }
    var isDeceased by remember(memberId) { mutableStateOf(existing?.isDeceased ?: false) }
    var deathYear by remember(memberId) { mutableStateOf(existing?.deathYear?.toString() ?: "") }
    var huyName by remember(memberId) { mutableStateOf(existing?.huyName ?: "") }
    var thuyName by remember(memberId) { mutableStateOf(existing?.thuyName ?: "") }
    var lunarDeathDay by remember(memberId) { mutableStateOf(existing?.lunarDeathDay?.toString() ?: "") }
    var lunarDeathMonth by remember(memberId) { mutableStateOf(existing?.lunarDeathMonth?.toString() ?: "") }
    var graveLocation by remember(memberId) { mutableStateOf(existing?.graveLocation ?: "") }
    var autoSync by remember(memberId) { mutableStateOf(existing?.autoSyncSoGio ?: true) }
    var phone by remember(memberId) { mutableStateOf(existing?.phone ?: "") }
    var zaloPhone by remember(memberId) { mutableStateOf(existing?.zaloPhone ?: "") }
    var socialUrl by remember(memberId) { mutableStateOf(existing?.socialUrl ?: "") }
    var residence by remember(memberId) { mutableStateOf(existing?.residence ?: "") }
    var note by remember(memberId) { mutableStateOf(existing?.note ?: "") }
    var avatarDataUrl by remember(memberId) { mutableStateOf(existing?.avatarDataUrl ?: "") }
    var motherId by remember(memberId) { mutableStateOf(existing?.motherId ?: parent?.let { p -> GiaPhaHelpers.getSpouses(tree.members, p.id).firstOrNull()?.id } ?: "") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                val input = context.contentResolver.openInputStream(uri) ?: return@runCatching
                val bmp = BitmapFactory.decodeStream(input)
                input.close()
                val maxSide = 360
                val scale = if (bmp.width > maxSide || bmp.height > maxSide) {
                    maxSide.toFloat() / maxOf(bmp.width, bmp.height)
                } else 1f
                val resized = if (scale < 1f) {
                    Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt().coerceAtLeast(1), (bmp.height * scale).toInt().coerceAtLeast(1), true)
                } else bmp
                val out = ByteArrayOutputStream()
                resized.compress(Bitmap.CompressFormat.JPEG, 80, out)
                val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                avatarDataUrl = "data:image/jpeg;base64,$b64"
            }.onFailure {
                vm.showToast("⚠️ Không đọc được ảnh đã chọn.")
            }
        }
    }

    val branchSuggestions = (GiaPhaHelpers.branchNames(tree.members) + listOf("Chi Nhất", "Chi Nhì", "Chi Ba", "Chi Tư")).distinct()
    val parentSpouses = parent?.let { GiaPhaHelpers.getSpouses(tree.members, it.id) } ?: emptyList()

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
            SectionCard {
                Text("👤 Thông tin cơ bản", fontFamily = SerifFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LvColors.redDark)
                Spacer(Modifier.height(8.dp))
                FieldLabel("Họ và tên thường gọi *")
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    placeholder = { Text("VD: Nguyễn Văn Bình") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(6.dp))
                OutlineButton("✨ Điền nhanh thông tin của Tôi cài sẵn trong Hồ sơ") {
                    val p = vm.profile
                    if (p.ownerName.isNotBlank()) fullName = p.ownerName
                    if (p.birthYear != null) birthYear = p.birthYear.toString()
                    if (p.phone.isNotBlank()) phone = p.phone
                    if (p.address.isNotBlank()) residence = p.address
                    vm.showToast("Đã điền thông tin từ Hồ sơ Gia chủ.")
                }
                Spacer(Modifier.height(8.dp))
                FieldLabel("Giới tính")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PillChip("Nam", gender == "nam") { gender = "nam" }
                    PillChip("Nữ", gender == "nu") { gender = "nu" }
                }
                Spacer(Modifier.height(8.dp))
                FieldLabel("Chi / Nhánh")
                OutlinedTextField(value = branchName, onValueChange = { branchName = it }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    branchSuggestions.forEach { b -> PillChip(b, branchName == b) { branchName = b } }
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        FieldLabel("Thứ bậc Anh/Chị/Em")
                        OutlinedTextField(
                            value = birthOrder,
                            onValueChange = { birthOrder = it.filter { c -> c.isDigit() }.take(2) },
                            placeholder = { Text("1 = Con trưởng") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    if (spouseOfId != null || existing?.spouseOfId != null) {
                        Column(Modifier.weight(1f)) {
                            FieldLabel("Thứ bậc Vợ (1=Bà Cả...)")
                            OutlinedTextField(
                                value = spouseOrder,
                                onValueChange = { spouseOrder = it.filter { c -> c.isDigit() }.take(2) },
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
                            PillChip(sp.fullName, motherId == sp.id) { motherId = sp.id }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                FieldLabel("Ảnh đại diện")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val avatarBitmap = remember(avatarDataUrl) { decodeAvatar(avatarDataUrl) }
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
                        OutlineButton("Chọn ảnh đại diện") { imagePicker.launch("image/*") }
                        Spacer(Modifier.height(4.dp))
                        if (avatarDataUrl.isNotBlank()) {
                            OutlineButton("Gỡ ảnh", color = LvColors.red) { avatarDataUrl = "" }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                FieldLabel("Danh hiệu trong Tộc (nếu có)")
                OutlinedTextField(
                    value = roleBadge,
                    onValueChange = { roleBadge = it },
                    placeholder = { Text("VD: Trưởng Tộc, Trưởng Chi, Đích Tôn") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                FieldLabel("Ngày / Tháng / Năm sinh")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = birthDay,
                        onValueChange = { birthDay = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Ngày") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = birthMonth,
                        onValueChange = { birthMonth = it.filter { c -> c.isDigit() }.take(2) },
                        label = { Text("Tháng") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = birthYear,
                        onValueChange = { birthYear = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Năm") },
                        modifier = Modifier.weight(1.2f),
                        singleLine = true
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            SectionCard {
                Text("🪷 Thông Tin Thờ Tự & Ngày Giỗ Âm Lịch", fontFamily = SerifFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LvColors.redDark)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isDeceased, onCheckedChange = { isDeceased = it })
                    Text("Bậc Tiên Nhân (Đã khuất — đồng bộ Ngày Giỗ nếu biết)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = LvColors.brown)
                }
                if (isDeceased) {
                    OutlinedTextField(value = huyName, onValueChange = { huyName = it }, label = { Text("Tên Húy (khấn giỗ)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = thuyName, onValueChange = { thuyName = it }, label = { Text("Tên Thụy / Hiệu / Pháp danh") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(
                            value = lunarDeathDay,
                            onValueChange = { lunarDeathDay = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("Ngày Giỗ (ÂL 1–30)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = lunarDeathMonth,
                            onValueChange = { lunarDeathMonth = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("Tháng Giỗ (ÂL 1–12)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = deathYear, onValueChange = { deathYear = it.filter { c -> c.isDigit() }.take(4) }, label = { Text("Năm mất") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = graveLocation, onValueChange = { graveLocation = it }, label = { Text("Vị trí phần mộ / Khu nghĩa trang") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = autoSync, onCheckedChange = { autoSync = it })
                        Text("Tự động đưa Ngày Giỗ này sang tab \"Sổ Giỗ & Lễ Chạp\"", fontSize = 11.sp, color = LvColors.text)
                    }
                    if (lunarDeathDay.isBlank() || lunarDeathMonth.isBlank()) {
                        Text("Chưa rõ ngày/tháng mất: Chỉ lưu trên Cây Gia Phả & Tranh Phả Đồ, không tạo lịch nhắc giỗ lẻ bên Sổ Giỗ.", fontSize = 10.sp, color = LvColors.textSoft)
                    }
                } else {
                    Text("💼 Thông Tin Liên Lạc & Kết Nối Thân Tộc", fontFamily = SerifFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = LvColors.redDark)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Số điện thoại") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = zaloPhone, onValueChange = { zaloPhone = it }, label = { Text("Số Zalo (nếu khác SĐT)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = residence, onValueChange = { residence = it }, label = { Text("Nơi sinh sống / công tác") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = socialUrl, onValueChange = { socialUrl = it }, label = { Text("Liên kết MXH (Facebook...)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Ghi chú") }, modifier = Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                PrimaryButton(
                    text = if (existing == null) "💾 Lưu Vào Cây Gia Phả" else "💾 Lưu Cập Nhật",
                    modifier = Modifier.weight(1f)
                ) {
                    val cleanName = GiaPhaHelpers.normalizeName(fullName)
                    if (cleanName.isEmpty()) {
                        vm.showToast("Vui lòng nhập Họ và tên thành viên.")
                        return@PrimaryButton
                    }
                    val d = birthDay.toIntOrNull()?.takeIf { it in 1..31 }
                    val m = birthMonth.toIntOrNull()?.takeIf { it in 1..12 }
                    val y = birthYear.toIntOrNull()?.takeIf { it in 1000..2200 }
                    val dd = lunarDeathDay.toIntOrNull()?.takeIf { it in 1..30 }
                    val dm = lunarDeathMonth.toIntOrNull()?.takeIf { it in 1..12 }
                    val deceased = isDeceased
                    val order = (birthOrder.toIntOrNull() ?: 1).coerceAtLeast(1)
                    if (existing != null) {
                        vm.updateMember(existing.id) { old ->
                            old.copy(
                                fullName = cleanName,
                                gender = gender,
                                branchName = branchName.trim().ifEmpty { "Chi Nhất" },
                                birthOrder = order,
                                roleBadge = roleBadge.trim().ifEmpty { null },
                                spouseOrder = if (old.spouseOfId != null) (spouseOrder.toIntOrNull() ?: 1).coerceAtLeast(1) else old.spouseOrder,
                                birthDay = d,
                                birthMonth = m,
                                birthYear = y,
                                isDeceased = deceased,
                                deathYear = if (deceased) deathYear.toIntOrNull() else null,
                                huyName = if (deceased) huyName.trim().ifEmpty { null } else null,
                                thuyName = if (deceased) thuyName.trim().ifEmpty { null } else null,
                                lunarDeathDay = if (deceased) dd else null,
                                lunarDeathMonth = if (deceased) dm else null,
                                graveLocation = if (deceased) graveLocation.trim().ifEmpty { null } else null,
                                autoSyncSoGio = deceased && dd != null && dm != null && autoSync,
                                phone = if (!deceased) phone.trim().ifEmpty { null } else null,
                                zaloPhone = if (!deceased) zaloPhone.trim().ifEmpty { null } else null,
                                socialUrl = if (!deceased) socialUrl.trim().ifEmpty { null } else null,
                                residence = if (!deceased) residence.trim().ifEmpty { null } else null,
                                note = note.trim().ifEmpty { null },
                                avatarDataUrl = avatarDataUrl.ifBlank { null },
                                motherId = motherId.ifBlank { null }
                            )
                        }
                        vm.showToast("Đã cập nhật thông tin thành viên.")
                    } else {
                        val baseSpouses = spouseOfId?.let { GiaPhaHelpers.getSpouses(tree.members, it).size } ?: 0
                        val newMember = Member(
                            id = "gp-${System.currentTimeMillis()}-${(1000..9999).random()}",
                            fullName = cleanName,
                            gender = gender,
                            generation = generation,
                            branchName = branchName.trim().ifEmpty { "Chi Nhất" },
                            birthOrder = order,
                            roleBadge = roleBadge.trim().ifEmpty { null },
                            parentId = parentId,
                            motherId = motherId.ifBlank { null },
                            spouseOfId = spouseOfId,
                            spouseOrder = if (spouseOfId != null) (spouseOrder.toIntOrNull() ?: (baseSpouses + 1)).coerceAtLeast(1) else null,
                            isDeceased = deceased,
                            birthDay = d,
                            birthMonth = m,
                            birthYear = y,
                            deathYear = if (deceased) deathYear.toIntOrNull() else null,
                            huyName = if (deceased) huyName.trim().ifEmpty { null } else null,
                            thuyName = if (deceased) thuyName.trim().ifEmpty { null } else null,
                            lunarDeathDay = if (deceased) dd else null,
                            lunarDeathMonth = if (deceased) dm else null,
                            graveLocation = if (deceased) graveLocation.trim().ifEmpty { null } else null,
                            autoSyncSoGio = deceased && dd != null && dm != null && autoSync,
                            phone = if (!deceased) phone.trim().ifEmpty { null } else null,
                            zaloPhone = if (!deceased) zaloPhone.trim().ifEmpty { null } else null,
                            socialUrl = if (!deceased) socialUrl.trim().ifEmpty { null } else null,
                            residence = if (!deceased) residence.trim().ifEmpty { null } else null,
                            note = note.trim().ifEmpty { null },
                            avatarDataUrl = avatarDataUrl.ifBlank { null }
                        )
                        vm.addMember(newMember)
                        vm.showToast("Đã thêm \"$cleanName\" vào Cây Gia Phả.")
                    }
                    onBack()
                }
                OutlineButton("Hủy", modifier = Modifier.weight(1f)) { onBack() }
            }
            Spacer(Modifier.height(20.dp))
        }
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
