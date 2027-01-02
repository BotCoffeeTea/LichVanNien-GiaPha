package com.lichvannien.giapha.ui.giatien

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.BranchDelegate
import com.lichvannien.giapha.data.FamilyTree
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.Member
import com.lichvannien.giapha.data.TextInputLimit
import com.lichvannien.giapha.ui.EmptyState
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PillChip
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.RedButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

@Composable
fun GiaPhaTab(
    vm: AppViewModel,
    onOpenModernPrayer: (String, String) -> Unit,
    onOpenMemberDetail: (String) -> Unit,
    onOpenMemberForm: (String?, String?, String?, Boolean) -> Unit,
    onOpenTranh: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = vm.giaPhaStore
    val tree = vm.activeTree()
    val members = tree.members
    val viewer = members.firstOrNull { it.id == tree.viewerMemberId }
    val region = store.region

    var query by remember { mutableStateOf("") }
    var filterKind by remember { mutableStateOf("all") }
    var branchFilter by remember { mutableStateOf("all") }
    var selectedGenerations by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var birthFrom by remember { mutableStateOf("") }
    var birthTo by remember { mutableStateOf("") }
    val clearAllFilters = {
        query = ""
        filterKind = "all"
        branchFilter = "all"
        selectedGenerations = emptySet()
        birthFrom = ""
        birthTo = ""
    }
    val collapsedBranches = remember { mutableStateMapOf<String, Boolean>() }
    var showClanMeta by remember { mutableStateOf(false) }
    var showCustomize by remember { mutableStateOf(false) }
    var showDelegate by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Member?>(null) }
    var pendingArchiveContent by remember { mutableStateOf("") }
    var pendingCsvContent by remember { mutableStateOf("") }
    var pendingCsvName by remember { mutableStateOf("") }

    val saveArchiveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(pendingArchiveContent.toByteArray(Charsets.UTF_8))
                    true
                } ?: false
            }.getOrDefault(false)
            vm.showToast(if (ok) "💾 Đã lưu gói Sao lưu Gia Phả (.JSON kèm ảnh)!" else "⚠️ Không ghi được tệp sao lưu Gia Phả.")
        }
    }
    val openArchiveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val parsed = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                            val raw = TextInputLimit.readLimited(reader, TextInputLimit.GIA_PHA_ARCHIVE)
                            raw?.takeIf { it.isNotBlank() }?.let { GiaPhaHelpers.parseArchiveJson(it) }
                        }
                    }.getOrNull()
                }
                if (!vm.applyGiaPhaArchive(parsed)) {
                    vm.showToast(
                        "⚠️ Tệp JSON không đúng định dạng, quá lớn (giới hạn ${TextInputLimit.GIA_PHA_ARCHIVE} ký tự) " +
                            "hoặc không đọc được Sao lưu Gia Phả Lịch Việt.",
                    )
                } else {
                    vm.showToast("✅ Đã khôi phục trọn gói Gia Phả kèm ảnh!")
                }
            }
        }
    }
    val saveCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(pendingCsvContent.toByteArray(Charsets.UTF_8))
                    true
                } ?: false
            }.getOrDefault(false)
            vm.showToast(
                if (ok) "✅ Đã xuất bảng Excel Gia Phả (${members.size} thành viên): $pendingCsvName"
                else "⚠️ Không ghi được tệp CSV Gia Phả."
            )
        }
    }
    val openCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val members = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                            val raw = TextInputLimit.readLimited(reader, TextInputLimit.GIA_PHA_CSV)
                            raw?.takeIf { it.isNotBlank() }?.let { GiaPhaHelpers.parseCsv(it) }
                        }
                    }.getOrNull()
                }
                if (members == null) {
                    vm.showToast(
                        "⚠️ Không đọc được tệp CSV hoặc tệp quá lớn (giới hạn ${TextInputLimit.GIA_PHA_CSV} ký tự).",
                    )
                } else {
                    val count = vm.importCsvMembers(members)
                    if (count == 0) vm.showToast("File CSV chưa đúng cấu trúc hoặc không có dòng thành viên nào.")
                    else vm.showToast("✅ Đã nạp & tự động sắp xếp tôn ti $count thành viên từ Excel (.CSV)!")
                }
            }
        }
    }

    val branchNames = GiaPhaHelpers.branchNames(members)
    val filtered = GiaPhaHelpers.filterMembers(
        members = members,
        query = query,
        kind = filterKind,
        branchFilter = branchFilter,
        generations = selectedGenerations,
        birthYearFrom = birthFrom.toIntOrNull(),
        birthYearTo = birthTo.toIntOrNull()
    )
    val hasActiveFilters = query.isNotBlank() || filterKind != "all" || branchFilter != "all" ||
        selectedGenerations.isNotEmpty() || birthFrom.isNotBlank() || birthTo.isNotBlank()
    val grouped = filtered.groupBy { m -> if (m.generation == 1 && m.parentId == null) "Thủy Tổ" else m.branchName }
    val groupOrder = (listOf("Thủy Tổ") + branchNames + grouped.keys).distinct().filter { grouped.containsKey(it) }
    val (livingCount, deceasedCount) = GiaPhaHelpers.countKinds(members)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            ClanSwitchRow(
                activeClan = store.activeClan,
                noiCount = store.noiToc.members.size,
                ngoaiCount = store.ngoaiToc.members.size,
                onSwitchClan = { vm.switchClan(it) },
                onRename = { showClanMeta = true },
            )
        }

        item {
            ClanHeaderCard(
                tree = tree,
                livingCount = livingCount,
                deceasedCount = deceasedCount,
                noiToc = store.activeClan == "noi-toc",
                onClearTree = {
                    vm.clearTree(if (store.activeClan == "noi-toc") "Gia Phả Nội Tộc" else "Gia Phả Ngoại Tộc")
                },
                onResetSample = { vm.resetToSampleTree() },
            )
        }

        item {
            ViewerRegionCard(
                viewer = viewer,
                members = members,
                region = region,
                onSelectViewer = { vm.setViewerMember(it) },
                onSelectRegion = { vm.setRegion(it) },
            )
        }

        item {
            GiaPhaActionRow(
                onAddMember = { onOpenMemberForm(null, null, null, false) },
                onOpenTranh = onOpenTranh,
                onCustomize = { showCustomize = true },
            )
        }

        item {
            GiaPhaViewModeRow(
                currentMode = vm.giaPhaViewMode,
                onModeChange = { vm.updateGiaPhaViewMode(it) },
            )
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Tìm tên, tên húy, vai vế (Chú, Bác...), nơi ở, SĐT...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            MemberKindBranchFilterRow(
                members = members,
                livingCount = livingCount,
                deceasedCount = deceasedCount,
                branchNames = branchNames,
                filterKind = filterKind,
                branchFilter = branchFilter,
                onKindChange = { filterKind = it },
                onBranchChange = { branchFilter = it },
            )
        }

        item {
            GenerationFilterRow(
                selectedGenerations = selectedGenerations,
                onChange = { selectedGenerations = it },
            )
        }

        item {
            BirthYearFilterRow(
                birthFrom = birthFrom,
                birthTo = birthTo,
                onBirthFromChange = { birthFrom = it },
                onBirthToChange = { birthTo = it },
            )
        }

        item {
            FilterSummaryRow(
                shownCount = filtered.size,
                totalCount = members.size,
                hasActiveFilters = hasActiveFilters,
                onClear = { clearAllFilters() },
            )
        }

        if (members.isEmpty()) {
            item {
                EmptyState(
                    title = "Chưa có thành viên nào trong Cây Gia Phả",
                    description = "Thêm Thủy Tổ hoặc thành viên đầu tiên, hoặc nạp Cây Gia Phả Mẫu 4 Đời để xem cách sắp xếp tôn ti và xưng hô.",
                    buttonText = "＋ Thêm Thành Viên Đầu Tiên",
                    onButton = { onOpenMemberForm(null, null, null, false) }
                )
            }
        } else if (filtered.isEmpty()) {
            item {
                EmptyState(
                    title = "Chưa có thành viên nào khớp bộ lọc",
                    description = "Thử xóa từ khóa tìm kiếm hoặc chọn bộ lọc khác.",
                    buttonText = "Xóa mọi bộ lọc",
                    onButton = { clearAllFilters() }
                )
            }
        }

        when (vm.giaPhaViewMode) {
            "map-tree" -> item {
                if (filtered.isNotEmpty()) TreeMapView(tree.copy(members = filtered.toMutableList())) { id -> onOpenMemberDetail(id) }
            }
            "by-gen" -> item {
                if (filtered.isNotEmpty()) ByGenView(tree.copy(members = filtered.toMutableList())) { id -> onOpenMemberDetail(id) }
            }
            "directory" -> item {
                if (filtered.isNotEmpty()) DirectoryView(tree.copy(members = filtered.toMutableList())) { id -> onOpenMemberDetail(id) }
            }
            else -> {
                groupOrder.forEach { branch ->
                    val list = grouped[branch].orEmpty().sortedWith { a, b -> GiaPhaHelpers.compareMemberOrder(a, b) }
                    val collapsed = collapsedBranches[branch] == true
                    item(key = "branch-$branch") {
                        BranchHeaderRow(
                            branch = branch,
                            count = list.size,
                            collapsed = collapsed,
                            onToggle = { collapsedBranches[branch] = !collapsed },
                        )
                    }
                    if (!collapsed) {
                        items(list, key = { it.id }) { member ->
                            MemberCard(
                                member = member,
                                tree = tree,
                                viewer = viewer,
                                region = region,
                                onOpenDetail = { onOpenMemberDetail(member.id) },
                                onAddSpouse = { onOpenMemberForm(null, null, member.id, false) },
                                onAddChild = { onOpenMemberForm(null, member.id, null, false) },
                                onEdit = { onOpenMemberForm(member.id, null, null, false) },
                                onDelete = { deleteTarget = member },
                                onOpenPrayer = { onOpenModernPrayer("khan-cung-gio", GiaPhaHelpers.buildHonorificName(member)) },
                                onAddAncestor = { onOpenMemberForm(null, null, null, true) }
                            )
                        }
                    }
                }
            }
        }

        item {
            GiaPhaShareCard(
                onDelegate = { showDelegate = true },
                onOpenTranh = onOpenTranh,
            )
        }
    }

    if (showClanMeta) {
        ClanMetaDialog(
            initialTitle = tree.clanTitle,
            initialHall = tree.ancestralHallLocation,
            initialPatriarch = tree.patriarchName,
            onSave = { title, hall, patriarch ->
                vm.updateClanMeta(title, hall, patriarch)
                vm.showToast("Đã cập nhật thông tin dòng họ.")
            },
            onDismiss = { showClanMeta = false },
        )
    }

    if (showCustomize) {
        CustomizeDialog(
            clanName = if (store.activeClan == "noi-toc") "Nội Tộc" else "Ngoại Tộc",
            onBackupJson = {
                pendingArchiveContent = GiaPhaHelpers.buildArchiveJson(vm.giaPhaStore)
                val stamp = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                saveArchiveLauncher.launch("Sao-Luu-Gia-Pha-Kem-Anh-$stamp.json")
            },
            onRestoreJson = {
                openArchiveLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
            },
            onExportCsv = {
                pendingCsvContent = GiaPhaHelpers.buildCsv(members)
                val safeTitle = tree.clanTitle.replace(Regex("[^A-Za-z0-9]+"), "-").trim('-').ifBlank { "dong-ho" }
                val stamp = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                pendingCsvName = "Gia-Pha-$safeTitle-$stamp.csv"
                saveCsvLauncher.launch(pendingCsvName)
            },
            onImportCsv = {
                openCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*"))
            },
            onClearTree = {
                val clanName = if (store.activeClan == "noi-toc") "Nội Tộc" else "Ngoại Tộc"
                vm.clearTree(if (store.activeClan == "noi-toc") "Gia Phả Nội Tộc" else "Gia Phả Ngoại Tộc")
                vm.showToast("Đã tạo mới $clanName.")
            },
            onSampleTree = {
                vm.resetToSampleTree()
                vm.showToast("Đã nạp lại Cây Gia Phả Mẫu 4 Đời chuẩn Tôn Ti (3 Chi).")
            },
            onDismiss = { showCustomize = false },
        )
    }

    if (showDelegate) {
        DelegateDialog(
            vm = vm,
            members = members,
            delegates = tree.branchDelegates,
            onDismiss = { showDelegate = false },
        )
    }

    deleteTarget?.let { target ->
        DeleteMemberDialog(
            target = target,
            members = members,
            onDelete = { mode ->
                vm.deleteMember(target.id, mode)
                vm.showToast("Đã xóa thành viên khỏi Cây Gia Phả.")
            },
            onDismiss = { deleteTarget = null },
        )
    }
}




@Composable
private fun ClanSwitchRow(
    activeClan: String,
    noiCount: Int,
    ngoaiCount: Int,
    onSwitchClan: (String) -> Unit,
    onRename: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PillChip("Nội Tộc ($noiCount)", activeClan == "noi-toc") { onSwitchClan("noi-toc") }
        PillChip("Ngoại Tộc ($ngoaiCount)", activeClan == "ngoai-toc") { onSwitchClan("ngoai-toc") }
        OutlineButton("✏️ Đổi tên Họ") { onRename() }
    }
}

@Composable
private fun ClanHeaderCard(
    tree: FamilyTree,
    livingCount: Int,
    deceasedCount: Int,
    noiToc: Boolean,
    onClearTree: () -> Unit,
    onResetSample: () -> Unit,
) {
    SectionCard(background = LvColors.creamLight) {
        Text("🏮 ${tree.clanTitle}", fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 17.sp, color = LvColors.redDark)
        if (tree.ancestralHallLocation.isNotBlank()) {
            Text("Từ đường: ${tree.ancestralHallLocation}", fontSize = 11.sp, color = LvColors.textSoft)
        }
        if (tree.patriarchName.isNotBlank()) {
            Text("Người quản sổ / Trưởng tộc: ${tree.patriarchName}", fontSize = 11.sp, color = LvColors.textSoft)
        }
        Spacer(Modifier.height(4.dp))
        Text("💾 Lưu trên máy • Ngoại tuyến • ${tree.members.size} thành viên ($livingCount hiện tiền, $deceasedCount tiên nhân)", fontSize = 11.sp, color = LvColors.greenDark, fontWeight = FontWeight.Bold)
        if (tree.isSampleDemo) {
            Spacer(Modifier.height(6.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(9.dp))
                    .background(LvColors.cream)
                    .border(1.dp, LvColors.amber, RoundedCornerShape(9.dp))
                    .padding(8.dp)
            ) {
                Text("Đang hiển thị Cây Mẫu 4 Đời (3 Chi) xếp chuẩn tôn ti trưởng thứ.", fontSize = 11.sp, color = LvColors.brownDark, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                OutlineButton("Xóa Cây Mẫu & Lập ${if (noiToc) "Nội Tộc" else "Ngoại Tộc"}") { onClearTree() }
            }
        } else if (tree.members.isEmpty()) {
            Spacer(Modifier.height(6.dp))
            OutlineButton("🌳 Nạp Cây Gia Phả Mẫu 4 Đời") { onResetSample() }
        }
    }
}

@Composable
private fun ViewerRegionCard(
    viewer: Member?,
    members: List<Member>,
    region: String,
    onSelectViewer: (String?) -> Unit,
    onSelectRegion: (String) -> Unit,
) {
    SectionCard {
        Text("🧭 Xem xưng hô theo vai của:", fontSize = 11.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PillChip("Chưa chọn", viewer == null) { onSelectViewer(null) }
            members.filter { !it.isDeceased }.take(12).forEach { m ->
                PillChip(m.fullName, viewer?.id == m.id) { onSelectViewer(m.id) }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("bac", "trung", "nam").forEach { key ->
                PillChip(GiaPhaHelpers.regionShortLabels[key] ?: key, region == key) { onSelectRegion(key) }
            }
        }
        Text(
            if (viewer != null) "Đang xem xưng hô từ góc nhìn của \"${viewer.fullName}\" (${GiaPhaHelpers.regionLabels[region]})."
            else "Chọn một thành viên hiện tiền để xem cách gọi chuẩn theo 3 miền Bắc – Trung – Nam.",
            fontSize = 10.sp, color = LvColors.textSoft
        )
    }
}

@Composable
private fun GiaPhaActionRow(
    onAddMember: () -> Unit,
    onOpenTranh: () -> Unit,
    onCustomize: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
        RedButton("＋ Thêm Thành Viên", modifier = Modifier.weight(1.2f)) { onAddMember() }
        OutlineButton("Xuất Tranh", modifier = Modifier.weight(1f)) { onOpenTranh() }
        OutlineButton("Tuỳ Chỉnh", modifier = Modifier.weight(1f)) { onCustomize() }
    }
}

@Composable
private fun GiaPhaViewModeRow(
    currentMode: String,
    onModeChange: (String) -> Unit,
) {
    Column {
        Text("Chế độ xem", fontSize = 10.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            listOf(
                "branch-tree" to "🌿 Cội Nhánh",
                "map-tree" to "🌳 Dạng Cây",
                "by-gen" to "📶 Theo Đời",
                "directory" to "📇 Danh Bạ"
            ).forEach { (mode, label) ->
                PillChip(label, currentMode == mode) { onModeChange(mode) }
            }
        }
    }
}

@Composable
private fun MemberKindBranchFilterRow(
    members: List<Member>,
    livingCount: Int,
    deceasedCount: Int,
    branchNames: List<String>,
    filterKind: String,
    branchFilter: String,
    onKindChange: (String) -> Unit,
    onBranchChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        PillChip("Tất cả (${members.size})", filterKind == "all") { onKindChange("all") }
        PillChip("Hiện tiền ($livingCount)", filterKind == "living") { onKindChange("living") }
        PillChip("Tiên nhân ($deceasedCount)", filterKind == "deceased") { onKindChange("deceased") }
        PillChip("Mọi Chi (${branchNames.size})", branchFilter == "all") { onBranchChange("all") }
        (listOf("Thủy Tổ") + branchNames).distinct().forEach { b ->
            PillChip(b, branchFilter == b) { onBranchChange(b) }
        }
    }
}

@Composable
private fun GenerationFilterRow(
    selectedGenerations: Set<Int>,
    onChange: (Set<Int>) -> Unit,
) {
    Column {
        Text("Lọc theo đời (chọn một hoặc nhiều)", fontSize = 10.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            PillChip("Tất cả", selectedGenerations.isEmpty()) { onChange(emptySet()) }
            (1..12).forEach { gen ->
                val selected = gen in selectedGenerations
                PillChip(GiaPhaHelpers.generationRoman(gen), selected) {
                    onChange(if (selected) selectedGenerations - gen else selectedGenerations + gen)
                }
            }
        }
    }
}

@Composable
private fun BirthYearFilterRow(
    birthFrom: String,
    birthTo: String,
    onBirthFromChange: (String) -> Unit,
    onBirthToChange: (String) -> Unit,
) {
    Column {
        Text("Lọc theo khoảng năm sinh (bỏ trống để bỏ qua)", fontSize = 10.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = birthFrom,
                onValueChange = { input -> onBirthFromChange(input.filter { it.isDigit() }.take(4)) },
                label = { Text("Từ năm sinh") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = birthTo,
                onValueChange = { input -> onBirthToChange(input.filter { it.isDigit() }.take(4)) },
                label = { Text("Đến năm sinh") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        }
    }
}

@Composable
private fun FilterSummaryRow(
    shownCount: Int,
    totalCount: Int,
    hasActiveFilters: Boolean,
    onClear: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            "Hiển thị $shownCount/$totalCount thành viên",
            fontSize = 11.sp,
            color = LvColors.brownDark,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        if (hasActiveFilters) {
            OutlineButton("Xóa mọi bộ lọc") { onClear() }
        }
    }
}

@Composable
private fun BranchHeaderRow(
    branch: String,
    count: Int,
    collapsed: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(LvColors.cream)
            .border(1.dp, LvColors.borderGold, RoundedCornerShape(10.dp))
            .clickable { onToggle() }
            .padding(9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            if (branch == "Thủy Tổ") "🏛️ $branch ($count)" else "🌿 $branch ($count)",
            fontFamily = SerifFont, fontWeight = FontWeight.Black, color = LvColors.redDark, fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        Text(if (collapsed) "Mở nhánh ▾" else "Thu gọn ▴", fontSize = 11.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun GiaPhaShareCard(
    onDelegate: () -> Unit,
    onOpenTranh: () -> Unit,
) {
    SectionCard {
        Text("🤝 Chia sẻ & Phân quyền Chi (ngoại tuyến)", fontFamily = SerifFont, fontWeight = FontWeight.Bold, color = LvColors.redDark, fontSize = 14.sp)
        Spacer(Modifier.height(4.dp))
        Text("Cây Gia Phả lưu hoàn toàn trên máy. Dùng Sao lưu .JSON để gửi con cháu, hoặc xuất Excel .CSV để mở bằng bảng tính.", fontSize = 11.sp, color = LvColors.textSoft)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
            OutlineButton("🔑 Phân Quyền Đại Diện Chi", modifier = Modifier.weight(1f)) { onDelegate() }
            OutlineButton("🌳 Xuất Tranh Phả Đồ", modifier = Modifier.weight(1f)) { onOpenTranh() }
        }
    }
}
