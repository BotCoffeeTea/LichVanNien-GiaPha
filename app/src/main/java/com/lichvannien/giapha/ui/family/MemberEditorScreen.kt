package com.lichvannien.giapha.ui.family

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.components.SectionTitle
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
                subtitle = existing?.fullName,
                onBack = onBack,
                actions = { TextButton(onClick = { submit() }) { Text("Lưu") } },
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                SectionCard {
                    FormLabel("Họ và tên")
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it; errorMessage = null },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ví dụ: Nguyễn Văn An") },
                        singleLine = true,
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
                }
            }

            item {
                SectionCard {
                    SectionTitle("Thông tin cuộc đời")
                    Spacer(Modifier.height(10.dp))
                    FormLabel("Ngày sinh")
                    DateField("Chọn ngày sinh", birthEpoch.takeUnless { it == NO_DATE }?.let { LocalDate.ofEpochDay(it) }) {
                        birthEpoch = it.toEpochDay()
                    }
                    if (birthEpoch != NO_DATE) {
                        TextButton(onClick = { birthEpoch = NO_DATE }) { Text("Xóa ngày sinh") }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { hasDeath = !hasDeath },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text("Đã mất", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Bật để ghi nhận ngày mất và ngày giỗ.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(checked = hasDeath, onCheckedChange = { hasDeath = it })
                    }
                    if (hasDeath) {
                        Spacer(Modifier.height(8.dp))
                        DateField("Chọn ngày mất", deathEpoch.takeUnless { it == NO_DATE }?.let { LocalDate.ofEpochDay(it) }) {
                            deathEpoch = it.toEpochDay()
                        }
                        if (deathEpoch != NO_DATE) {
                            TextButton(onClick = { deathEpoch = NO_DATE }) { Text("Xóa ngày mất") }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FormLabel("Quê quán")
                    OutlinedTextField(
                        value = hometown,
                        onValueChange = { hometown = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Ví dụ: Nam Định") },
                        singleLine = true,
                    )
                }
            }

            item {
                SectionCard {
                    SectionTitle("Quan hệ")
                    Spacer(Modifier.height(10.dp))
                    FormLabel("Cha")
                    MemberPicker(
                        label = "Chọn cha",
                        selectedId = fatherId,
                        options = parentCandidates,
                        onSelect = { fatherId = it; errorMessage = null },
                    )
                    Spacer(Modifier.height(10.dp))
                    FormLabel("Mẹ")
                    MemberPicker(
                        label = "Chọn mẹ",
                        selectedId = motherId,
                        options = parentCandidates.filter { it.id != fatherId },
                        onSelect = { motherId = it; errorMessage = null },
                    )
                    Spacer(Modifier.height(10.dp))
                    FormLabel("Vợ/chồng")
                    MemberPicker(
                        label = "Chọn vợ/chồng",
                        selectedId = spouseId,
                        options = spouseCandidates,
                        onSelect = { spouseId = it },
                    )
                    Text(
                        text = "Quan hệ vợ/chồng được ghi nhận hai chiều. Cha hoặc mẹ được dùng để dựng cây.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }

            item {
                SectionCard {
                    FormLabel("Ghi chú")
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Công việc, tính cách, kỷ niệm gia đình…") },
                        minLines = 3,
                    )
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormError(errorMessage)
                    Button(onClick = { submit() }, modifier = Modifier.fillMaxWidth()) {
                        Text("Lưu thành viên")
                    }
                    if (existing != null) {
                        OutlinedButton(
                            onClick = { showDelete = true },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Xóa thành viên", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showDelete && existing != null) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Xóa thành viên?") },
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
private fun MemberPicker(
    label: String,
    selectedId: String,
    options: List<FamilyMember>,
    onSelect: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selected = options.firstOrNull { it.id == selectedId }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = selected?.fullName ?: if (selectedId.isBlank()) label else "Không còn trong gia phả",
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            androidx.compose.material3.Icon(
                Icons.Outlined.ArrowDropDown,
                contentDescription = null,
            )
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
