package com.lichvannien.giapha.ui.family

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountTree
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.data.model.FamilyMember
import com.lichvannien.giapha.data.model.Gender
import com.lichvannien.giapha.ui.components.ChoiceChipRow
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.MemberAvatar

private enum class FamilyViewMode(val label: String) {
    OVERVIEW("Tổng quan"),
    TREE("Cây gia phả"),
    LIST("Danh sách"),
}

private enum class MemberFilter(val label: String) {
    ALL("Tất cả"),
    MALE("Nam"),
    FEMALE("Nữ"),
    DECEASED("Đã mất"),
}

@Composable
fun FamilyTreeScreen(
    viewModel: FamilyViewModel,
    onOpenMember: (String) -> Unit,
    onAdd: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenEvent: (String) -> Unit,
) {
    val members by viewModel.members.collectAsStateWithLifecycle()
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val upcomingEvents = remember(events) { viewModel.upcomingEvents(3) }
    var query by rememberSaveable { mutableStateOf("") }
    var mode by rememberSaveable { mutableStateOf(FamilyViewMode.OVERVIEW) }
    var filter by rememberSaveable { mutableStateOf(MemberFilter.ALL) }
    var focusTick by remember { mutableIntStateOf(0) }
    val focusRequester = remember { FocusRequester() }
    val normalizedQuery = query.trim()

    val filtered = remember(members, normalizedQuery, filter) {
        members.filter { member ->
            val matchesQuery = normalizedQuery.isBlank() ||
                member.fullName.contains(normalizedQuery, ignoreCase = true) ||
                member.hometown.contains(normalizedQuery, ignoreCase = true)
            val matchesFilter = when (filter) {
                MemberFilter.ALL -> true
                MemberFilter.MALE -> member.gender == Gender.MALE
                MemberFilter.FEMALE -> member.gender == Gender.FEMALE
                MemberFilter.DECEASED -> member.isDeceased
            }
            matchesQuery && matchesFilter
        }.sortedWith(compareBy({ it.birthDate?.year ?: Int.MAX_VALUE }, { it.fullName }))
    }

    LaunchedEffect(focusTick) {
        if (focusTick > 0 && mode == FamilyViewMode.LIST) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Gia phả",
                subtitle = "${members.size} thành viên · ${members.count { it.isDeceased }} đã mất",
            )
        },
        floatingActionButton = {
            if (mode != FamilyViewMode.OVERVIEW && members.isNotEmpty()) {
                FloatingActionButton(
                    onClick = onAdd,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Thêm thành viên")
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            ChoiceChipRow(
                options = FamilyViewMode.entries.toList(),
                selected = mode,
                label = { it.label },
                onSelect = { mode = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            )

            when {
                !loaded -> {
                    LoadingState("Đang đọc gia phả…")
                }
                members.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Outlined.AccountTree,
                        title = "Gia phả chưa có ai",
                        body = "Thêm ông bà, cha mẹ, con cháu để dựng cây gia phả. Quan hệ cha/mẹ và vợ/chồng sẽ tự nối.",
                        actionLabel = "Thêm thành viên đầu tiên",
                        onAction = onAdd,
                    )
                }
                mode == FamilyViewMode.OVERVIEW -> {
                    FamilyOverview(
                        members = members,
                        loaded = loaded,
                        upcomingEvents = upcomingEvents,
                        onOpenTree = { mode = FamilyViewMode.TREE },
                        onOpenList = { focus ->
                            mode = FamilyViewMode.LIST
                            if (focus) focusTick += 1
                        },
                        onOpenEvents = onOpenEvents,
                        onOpenEvent = onOpenEvent,
                    )
                }
                else -> {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .focusRequester(focusRequester),
                        placeholder = { Text("Tìm thành viên, quê quán…") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { query = "" }) {
                                    Icon(Icons.Outlined.Clear, contentDescription = "Xóa tìm kiếm")
                                }
                            }
                        },
                        singleLine = true,
                    )
                    if (mode == FamilyViewMode.LIST) {
                        ChoiceChipRow(
                            options = MemberFilter.entries.toList(),
                            selected = filter,
                            label = { it.label },
                            onSelect = { filter = it },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        )
                    }
                    when {
                        mode == FamilyViewMode.TREE && normalizedQuery.isBlank() && filter == MemberFilter.ALL -> {
                            Text(
                                text = "Kéo ngang và dọc để xem các nhánh. Chạm vào thẻ để mở hồ sơ.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            )
                            FamilyTreeCanvas(
                                members = members,
                                onOpenMember = onOpenMember,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                        filtered.isEmpty() -> {
                            EmptyState(
                                icon = Icons.Outlined.SearchOff,
                                title = "Không tìm thấy thành viên",
                                body = "Thử tên khác, đổi bộ lọc hoặc xóa tìm kiếm.",
                                actionLabel = "Xóa tìm kiếm và bộ lọc",
                                onAction = {
                                    query = ""
                                    filter = MemberFilter.ALL
                                },
                            )
                        }
                        else -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(filtered, key = { it.id }) { member ->
                                    MemberListCard(member, onClick = { onOpenMember(member.id) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FamilyTreeCanvas(
    members: List<FamilyMember>,
    onOpenMember: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val geometry = remember(members) { FamilyTreeLayout.compute(members) }
    val byId = remember(members) { members.associateBy { it.id } }
    val hScroll = rememberScrollState()
    val vScroll = rememberScrollState()
    val lineColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)

    Box(modifier = modifier.horizontalScroll(hScroll).verticalScroll(vScroll)) {
        Box(Modifier.width(geometry.width.dp).height(geometry.height.dp)) {
            Canvas(Modifier.matchParentSize()) {
                val unit = 1.dp.toPx()
                geometry.lines.forEach { line ->
                    drawLine(
                        color = lineColor,
                        start = Offset(line.start.x * unit, line.start.y * unit),
                        end = Offset(line.end.x * unit, line.end.y * unit),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }
            geometry.placements.forEach { placement ->
                val spouseName = placement.member.spouseId?.let { byId[it]?.fullName }
                FamilyNodeCard(
                    member = placement.member,
                    spouseName = spouseName,
                    onClick = { onOpenMember(placement.member.id) },
                    modifier = Modifier
                        .offset(placement.x.dp, placement.y.dp)
                        .size(FamilyTreeLayout.NODE_WIDTH.dp, FamilyTreeLayout.NODE_HEIGHT.dp),
                )
            }
        }
    }
}

@Composable
private fun FamilyNodeCard(
    member: FamilyMember,
    spouseName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(Modifier.padding(horizontal = 9.dp, vertical = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MemberAvatar(member.initials, member.gender, size = 24)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (member.isDeceased) "${member.gender.label} · đã mất" else member.gender.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = member.fullName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 16.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = buildString {
                    member.birthDate?.let { append("Sinh ${it.year}") }
                    spouseName?.let {
                        if (isNotEmpty()) append(" · ")
                        append("Vợ/chồng: $it")
                    }
                }.ifBlank { member.hometown.ifBlank { "Chưa có thông tin" } },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MemberListCard(member: FamilyMember, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.clickable(onClick = onClick).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MemberAvatar(member.initials, member.gender, size = 44)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = member.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(
                        member.gender.label,
                        member.birthDate?.let { "Sinh ${it.year}" },
                        member.hometown.takeIf { it.isNotBlank() },
                        if (member.isDeceased) "Đã mất" else null,
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
