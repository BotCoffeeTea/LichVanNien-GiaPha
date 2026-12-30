package com.lichvannien.giapha.ui.family

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.data.model.FamilyMember
import com.lichvannien.giapha.data.model.Gender
import com.lichvannien.giapha.ui.components.ChoiceChipRow
import com.lichvannien.giapha.ui.components.DateField
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.FormError
import com.lichvannien.giapha.ui.components.FormLabel
import com.lichvannien.giapha.ui.components.HeritageTextField
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.theme.InkBrown
import java.time.LocalDate

private const val NO_DATE = Long.MIN_VALUE

@Composable
fun MemberEditorScreen(
    memberId: String?,
    viewModel: FamilyViewModel,
    onBack: () -> Unit,
) {
    val members by viewModel.members.collectAsStateWithLifecycle()
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    val existing = remember(memberId, members) { memberId?.let { id -> members.firstOrNull { it.id == id } } }

    if (memberId != null && existing == null) {
        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = { LichTopBar("Thành viên", onBack = onBack) },
        ) { padding ->
            if (loaded) {
                EmptyState(
                    title = "Không tìm thấy thành viên",
                    body = "Thành viên này có thể đã bị xóa.",
                    actionLabel = "Quay lại",
                    onAction = onBack,
                    modifier = Modifier.padding(padding),
                )
            } else {
                LoadingState(modifier = Modifier.padding(padding))
            }
        }
        return
    }

    var fullName by rememberSaveable(existing?.id) { mutableStateOf(existing?.fullName.orEmpty()) }
    var gender by rememberSaveable(existing?.id) { mutableStateOf(existing?.gender ?: Gender.OTHER) }
    var birthEpoch by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.birthDate?.toEpochDay() ?: NO_DATE)
    }
    var hasDeath by rememberSaveable(existing?.id) { mutableStateOf(existing?.deathDate != null) }
    var deathEpoch by rememberSaveable(existing?.id) {
        mutableStateOf(existing?.deathDate?.toEpochDay() ?: NO_DATE)
    }
    var hometown by rememberSaveable(existing?.id) { mutableStateOf(existing?.hometown.orEmpty()) }
    var notes by rememberSaveable(existing?.id) { mutableStateOf(existing?.notes.orEmpty()) }
    var fatherId by rememberSaveable(existing?.id) { mutableStateOf(existing?.fatherId.orEmpty()) }
    var motherId by rememberSaveable(existing?.id) { mutableStateOf(existing?.motherId.orEmpty()) }
    var spouseId by rememberSaveable(existing?.id) { mutableStateOf(existing?.spouseId.orEmpty()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDelete by remember { mutableStateOf(false) }

    val childId = existing?.id.orEmpty()
    val parentCandidates = remember(childId, members) {
        members.filter { candidate ->
            candidate.id != childId &&
                (childId.isBlank() || viewModel.canBeParent(members, childId, candidate.id))
        }
    }
    val spouseCandidates = remember(childId, members) {
        members.filter { it.id != childId }
    }

    fun submit() {
        errorMessage = null
        val name = fullName.trim()
        if (name.isBlank()) {
            errorMessage = "Nhập họ tên thành viên."
            return
        }
        val birthDate = if (birthEpoch == NO_DATE) null else LocalDate.ofEpochDay(birthEpoch)
        val deathDate = if (hasDeath && deathEpoch != NO_DATE) LocalDate.ofEpochDay(deathEpoch) else null
        if (hasDeath && deathDate == null) {
            errorMessage = "Chọn ngày mất hoặc tắt trạng thái đã mất."
            return
        }
        if (birthDate != null && deathDate != null && deathDate.isBefore(birthDate)) {
            errorMessage = "Ngày mất không thể trước ngày sinh."
            return
        }
        if (fatherId.isNotBlank() && fatherId == motherId) {
            errorMessage = "Cha và mẹ không thể là cùng một người."
            return
        }
        if (spouseId.isNotBlank()) {
            if (spouseId == fatherId || spouseId == motherId) {
                errorMessage = "Vợ/chồng không thể đồng thời là cha hoặc mẹ."
                return
            }
            if (childId.isNotBlank() && !viewModel.canBeSpouse(members, childId, spouseId)) {
                errorMessage = "Vợ/chồng không thể đồng thời là cha, mẹ hoặc con của cùng một người."
                return
            }
        }
        if (childId.isNotBlank()) {
            listOf(fatherId, motherId).filter { it.isNotBlank() }.forEach { parent ->
                if (!viewModel.canBeParent(members, childId, parent)) {
                    errorMessage = "Quan hệ cha/mẹ tạo vòng lặp trong cây gia phả."
                    return
                }
            }
        }
        val member = FamilyMember(
            id = existing?.id.orEmpty(),
            fullName = name,
            gender = gender,
            birthDate = birthDate,
            deathDate = deathDate,
            hometown = hometown.trim(),
            notes = notes.trim(),
            fatherId = fatherId.ifBlank { null },
            motherId = motherId.ifBlank { null },
            spouseId = spouseId.ifBlank { null },
        )
        viewModel.save(member, onBack)
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = if (existing == null) "Thêm thành viên" else "Sửa thành viên",
                subtitle = existing?.fullName ?: "Ghi thông tin cơ bản để dựng gia phả",
                onBack = onBack,
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp,
            ) {
                Column(
                    modifier = Modifier
                        .imePadding()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    FormError(errorMessage)
                    if (!errorMessage.isNullOrBlank()) Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("Hủy")
                        }
                        Button(
                            onClick = { submit() },
                            modifier = Modifier.weight(2f),
                        ) {
                            Text(if (existing == null) "Lưu thành viên" else "Lưu thay đổi")
                        }
                    }
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SectionCard {
                    Text("Thông tin cơ bản", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(10.dp))
                    FormLabel("Họ và tên")
                    HeritageTextField(
                        value = fullName,
                        onValueChange = { fullName = it; errorMessage = null },
                        placeholder = "Ví dụ: Nguyễn Văn An",
                        isError = errorMessage?.contains("họ tên") == true,
                    )
                    Spacer(Modifier.height(12.dp))
                    FormLabel("Giới tính")
                    ChoiceChipRow(
                        options = Gender.entries.toList(),
                        selected = gender,
                        label = { it.label },
                        onSelect = { gender = it },
                    )
                    Spacer(Modifier.height(12.dp))
                    FormLabel("Quê quán")
                    HeritageTextField(
                        value = hometown,
                        onValueChange = { hometown = it },
                        placeholder = "Ví dụ: Nam Định",
                    )
                }
            }

            item {
                SectionCard {
                    Text("Ngày tháng", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DateField(
                            label = "Chọn ngày sinh",
                            date = birthEpoch.takeUnless { it == NO_DATE }?.let { LocalDate.ofEpochDay(it) },
                            modifier = Modifier.weight(1f),
                        ) { birthEpoch = it.toEpochDay() }
                        Spacer(Modifier.width(10.dp))
                        Surface(
                            modifier = Modifier.clickable { hasDeath = !hasDeath },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 10.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Đã mất",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Switch(checked = hasDeath, onCheckedChange = { hasDeath = it })
                            }
                        }
                    }
                    if (birthEpoch != NO_DATE) {
                        TextButton(onClick = { birthEpoch = NO_DATE }) { Text("Xóa ngày sinh") }
                    }
                    if (hasDeath) {
                        Spacer(Modifier.height(6.dp))
                        DateField(
                            label = "Chọn ngày mất",
                            date = deathEpoch.takeUnless { it == NO_DATE }?.let { LocalDate.ofEpochDay(it) },
                        ) { deathEpoch = it.toEpochDay() }
                        if (deathEpoch != NO_DATE) {
                            TextButton(onClick = { deathEpoch = NO_DATE }) { Text("Xóa ngày mất") }
                        }
                    }
                    Text(
                        text = "Ngày âm được tính tự động khi xem chi tiết thành viên.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                    Text(
                        text = if (existing == null) {
                            "Mô hình hiện tại chỉ lưu ngày sinh/mất dương lịch."
                        } else {
                            "Chỉ trường người dùng sửa mới bị thay đổi."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                SectionCard {
                    Text("Quan hệ gia đình", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(10.dp))
                    RelationPickerRow(
                        label = "Cha",
                        selectedId = fatherId,
                        placeholder = "Chọn cha",
                        options = parentCandidates,
                        onSelect = { fatherId = it; errorMessage = null },
                    )
                    Spacer(Modifier.height(8.dp))
                    RelationPickerRow(
                        label = "Mẹ",
                        selectedId = motherId,
                        placeholder = "Chọn mẹ",
                        options = parentCandidates.filter { it.id != fatherId },
                        onSelect = { motherId = it; errorMessage = null },
                    )
                    Spacer(Modifier.height(8.dp))
                    RelationPickerRow(
                        label = "Vợ/chồng",
                        selectedId = spouseId,
                        placeholder = "Chọn vợ/chồng",
                        options = spouseCandidates,
                        onSelect = { spouseId = it },
                    )
                    Text(
                        text = if (existing == null) {
                            "Quan hệ vợ/chồng được ghi nhận hai chiều."
                        } else {
                            "Kiểm tra quan hệ cha/mẹ và vợ/chồng trước khi lưu."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            item {
                SectionCard {
                    Text("Ghi chú", style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(10.dp))
                    HeritageTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        placeholder = "Công việc, tính cách, kỷ niệm gia đình…",
                        singleLine = false,
                        minLines = 3,
                    )
                }
            }

            if (existing == null) {
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.09f),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp)) {
                            Text(
                                text = "Lưu ý dữ liệu",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Chưa hỗ trợ ảnh chân dung, danh xưng và đời thứ trong model hiện tại.",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkBrown,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
            } else {
                item {
                    TextButton(
                        onClick = { showDelete = true },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Xóa thành viên", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    if (showDelete && existing != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Xóa thành viên?", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "Thông tin của \"${existing.fullName}\" sẽ bị xóa. Quan hệ cha/mẹ/vợ chồng tới thành viên này cũng được gỡ bỏ.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDelete = false
                        viewModel.delete(existing.id, onBack)
                    },
                ) { Text("Xóa", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDelete = false }) { Text("Giữ lại") }
            },
        )
    }
}

@Composable
private fun RelationPickerRow(
    label: String,
    selectedId: String,
    placeholder: String,
    options: List<FamilyMember>,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(72.dp),
        )
        MemberPicker(
            label = placeholder,
            selectedId = selectedId,
            options = options,
            onSelect = onSelect,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MemberPicker(
    label: String,
    selectedId: String,
    options: List<FamilyMember>,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = options.firstOrNull { it.id == selectedId }
    Box(modifier) {
        Surface(
            modifier = Modifier.fillMaxWidth().clickable { expanded = true },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = when {
                        selected != null -> buildString {
                            append(selected.fullName)
                            selected.birthDate?.let { append(" · ${it.year}") }
                        }
                        selectedId.isBlank() -> label
                        else -> "Không còn trong gia phả"
                    },
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected != null) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    Icons.Outlined.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.heightIn(max = 300.dp),
        ) {
            DropdownMenuItem(
                text = { Text("Không chọn") },
                onClick = {
                    expanded = false
                    onSelect("")
                },
            )
            options.forEach { member ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = buildString {
                                append(member.fullName)
                                member.birthDate?.let { append(" · ${it.year}") }
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    onClick = {
                        expanded = false
                        onSelect(member.id)
                    },
                )
            }
        }
    }
}
