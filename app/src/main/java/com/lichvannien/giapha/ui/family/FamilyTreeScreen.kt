package com.lichvannien.giapha.ui.family

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.core.family.FamilyTreeRules
import com.lichvannien.giapha.data.model.FamilyMember
import com.lichvannien.giapha.data.model.Gender
import com.lichvannien.giapha.ui.components.ChoiceChipRow
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.HeritageTextField
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.MemberAvatar
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.theme.InkBrown
import kotlinx.coroutines.launch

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
    openTreeRequest: Int = 0,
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
    val generationDepths = remember(members) { FamilyTreeRules.generationDepths(members) }
    val generationCount = remember(members) { FamilyTreeRules.generationCount(members) }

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

    LaunchedEffect(openTreeRequest) {
        if (openTreeRequest > 0 && members.isNotEmpty()) mode = FamilyViewMode.TREE
    }

    LaunchedEffect(focusTick) {
        if (focusTick > 0 && mode == FamilyViewMode.LIST) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val showSegments = loaded && members.isNotEmpty()
    val headerTitle: String
    val headerSubtitle: String
    when {
        !showSegments || mode == FamilyViewMode.OVERVIEW -> {
            headerTitle = "Gia phả dòng họ"
            headerSubtitle = if (!loaded || members.isEmpty()) {
                "Gìn giữ cội nguồn · Kết nối các thế hệ"
            } else {
                "KẾT NỐI CÁC THẾ HỆ"
            }
        }
        mode == FamilyViewMode.TREE -> {
            headerTitle = "Cây gia phả"
            headerSubtitle = "$generationCount thế hệ · ${members.size} thành viên"
        }
        else -> {
            headerTitle = "Thành viên dòng họ"
            headerSubtitle = "${members.size} thành viên · Tìm theo tên hoặc quê quán"
        }
    }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = headerTitle,
                subtitle = headerSubtitle,
                emblem = showSegments && mode == FamilyViewMode.OVERVIEW,
                actions = {
                    if (showSegments) {
                        IconButton(onClick = onAdd) {
                            Icon(Icons.Outlined.Add, contentDescription = "Thêm thành viên")
                        }
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (showSegments) {
                ChoiceChipRow(
                    options = FamilyViewMode.entries.toList(),
                    selected = mode,
                    label = { it.label },
                    onSelect = { mode = it },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            when {
                !loaded -> {
                    LoadingState("Đang đọc gia phả…")
                }
                members.isEmpty() -> {
                    FamilyEmptyState(onAdd = onAdd)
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
                        modifier = Modifier.weight(1f),
                    )
                }
                else -> {
                    val trailingIcon: (@Composable () -> Unit)? = if (query.isNotEmpty()) {
                        {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Outlined.Clear, contentDescription = "Xóa tìm kiếm")
                            }
                        }
                    } else {
                        null
                    }
                    HeritageTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .focusRequester(focusRequester),
                        placeholder = "Tìm thành viên, quê quán…",
                        leadingIcon = {
                            Icon(
                                Icons.Outlined.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp),
                            )
                        },
                        trailingIcon = trailingIcon,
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
                            Surface(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 10.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                FamilyTreeCanvas(
                                    members = members,
                                    onOpenMember = onOpenMember,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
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
                                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(filtered, key = { it.id }) { member ->
                                    MemberListCard(
                                        member = member,
                                        generation = generationDepths[member.id],
                                        onClick = { onOpenMember(member.id) },
                                    )
                                }
                                item {
                                    Text(
                                        text = "Hiển thị ${filtered.size} trong ${members.size} thành viên · Cuộn để xem thêm",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    )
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
private fun FamilyEmptyState(onAdd: () -> Unit) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        item { EmptyFamilyIllustration() }
        item {
            Text(
                text = "Gia phả chưa có ai",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Text(
                text = "Thêm ông bà, cha mẹ, con cháu để dựng cây gia phả.\nQuan hệ cha/mẹ và vợ/chồng sẽ tự nối.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkBrown,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Button(
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            ) {
                Text("Thêm thành viên đầu tiên")
            }
        }
        item {
            TextButton(
                onClick = { scope.launch { listState.animateScrollToItem(5) } },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Xem hướng dẫn sắp xếp quan hệ")
            }
        }
        item {
            SectionCard(
                modifier = Modifier.padding(top = 4.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = "Gợi ý bắt đầu",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(6.dp))
                listOf(
                    "1. Thêm cụ tổ hoặc người lớn tuổi nhất.",
                    "2. Thêm con cháu và chọn cha/mẹ tương ứng.",
                    "3. Cây gia phả sẽ tự sắp xếp theo thế hệ.",
                ).forEach { line ->
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkBrown,
                        modifier = Modifier.padding(vertical = 2.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyFamilyIllustration() {
    Canvas(
        modifier = Modifier.fillMaxWidth().height(176.dp).padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val main = InkBrown.copy(alpha = 0.75f)
        val soft = InkBrown.copy(alpha = 0.45f)
        drawCircle(
            color = soft,
            radius = w * 0.07f,
            center = Offset(w * 0.84f, h * 0.16f),
            style = stroke,
        )
        val hill = Path().apply {
            moveTo(w * 0.04f, h * 0.82f)
            cubicTo(w * 0.22f, h * 0.66f, w * 0.42f, h * 0.64f, w * 0.6f, h * 0.76f)
            cubicTo(w * 0.74f, h * 0.68f, w * 0.9f, h * 0.68f, w * 0.97f, h * 0.8f)
        }
        drawPath(hill, soft, style = stroke)
        val temple = Path().apply {
            moveTo(w * 0.28f, h * 0.74f)
            quadraticBezierTo(w * 0.48f, h * 0.46f, w * 0.68f, h * 0.74f)
            moveTo(w * 0.34f, h * 0.74f); lineTo(w * 0.34f, h * 0.94f)
            moveTo(w * 0.44f, h * 0.74f); lineTo(w * 0.44f, h * 0.94f)
            moveTo(w * 0.55f, h * 0.74f); lineTo(w * 0.55f, h * 0.94f)
            moveTo(w * 0.63f, h * 0.74f); lineTo(w * 0.63f, h * 0.94f)
            moveTo(w * 0.3f, h * 0.94f); lineTo(w * 0.68f, h * 0.94f)
            moveTo(w * 0.48f, h * 0.52f); lineTo(w * 0.48f, h * 0.66f)
            moveTo(w * 0.42f, h * 0.61f); lineTo(w * 0.48f, h * 0.67f); lineTo(w * 0.54f, h * 0.61f)
        }
        drawPath(temple, main, style = stroke)
        val trees = Path().apply {
            moveTo(w * 0.1f, h * 0.58f); quadraticBezierTo(w * 0.11f, h * 0.74f, w * 0.13f, h * 0.9f)
            moveTo(w * 0.13f, h * 0.66f); lineTo(w * 0.06f, h * 0.62f)
            moveTo(w * 0.13f, h * 0.72f); lineTo(w * 0.2f, h * 0.68f)
            moveTo(w * 0.88f, h * 0.56f); quadraticBezierTo(w * 0.87f, h * 0.74f, w * 0.85f, h * 0.9f)
            moveTo(w * 0.86f, h * 0.66f); lineTo(w * 0.79f, h * 0.62f)
            moveTo(w * 0.86f, h * 0.72f); lineTo(w * 0.93f, h * 0.68f)
        }
        drawPath(trees, soft, style = stroke)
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
    val scope = rememberCoroutineScope()
    var zoom by remember { mutableFloatStateOf(1f) }
    val lineColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
    val generationRows = remember(geometry) { geometry.placements.map { it.y }.distinct().sorted() }

    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val fitZoom = remember(geometry, maxWidth, maxHeight, density) {
            if (geometry.width <= 0f || geometry.height <= 0f) {
                1f
            } else {
                val viewportW = with(density) { maxWidth.toPx() }
                val viewportH = with(density) { maxHeight.toPx() }
                minOf(viewportW / geometry.width, viewportH / geometry.height, 1f).coerceAtLeast(0.35f)
            }
        }
        Box(Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(hScroll)
                    .verticalScroll(vScroll),
            ) {
                Box(Modifier.width((geometry.width * zoom).dp).height((geometry.height * zoom).dp)) {
                    Box(
                        modifier = Modifier
                            .width(geometry.width.dp)
                            .height(geometry.height.dp)
                            .graphicsLayer {
                                scaleX = zoom
                                scaleY = zoom
                                transformOrigin = TransformOrigin(0f, 0f)
                            },
                    ) {
                        Canvas(Modifier.matchParentSize()) {
                            val unit = 1.dp.toPx()
                            generationRows.forEach { y ->
                                val lineY = (y - 12f).coerceAtLeast(4f) * unit
                                drawLine(
                                    color = lineColor.copy(alpha = 0.3f),
                                    start = Offset(8f * unit, lineY),
                                    end = Offset((geometry.width - 8f) * unit, lineY),
                                    strokeWidth = 1.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f),
                                )
                            }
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
                        generationRows.forEachIndexed { index, y ->
                            Text(
                                text = "ĐỜI ${index + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.offset(
                                    x = 8.dp,
                                    y = (y - 28f).coerceAtLeast(0f).dp,
                                ),
                            )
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
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                ) {
                    Text(
                        text = "Kéo để di chuyển · Chạm để mở hồ sơ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    modifier = Modifier.clickable {
                        zoom = fitZoom
                        scope.launch {
                            hScroll.scrollTo(0)
                            vScroll.scrollTo(0)
                        }
                    },
                ) {
                    Text(
                        text = "Toàn cảnh",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
            Surface(
                modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column {
                    IconButton(onClick = { zoom = (zoom + 0.2f).coerceAtMost(2f) }) {
                        Icon(Icons.Outlined.Add, contentDescription = "Phóng to")
                    }
                    IconButton(onClick = { zoom = (zoom - 0.2f).coerceAtLeast(0.35f) }) {
                        Icon(Icons.Outlined.Remove, contentDescription = "Thu nhỏ")
                    }
                }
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
private fun MemberListCard(
    member: FamilyMember,
    generation: Int?,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MemberAvatar(member.initials, member.gender, size = 40)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = member.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = memberListMeta(member),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (generation != null) {
                    Spacer(Modifier.height(5.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.12f),
                        contentColor = MaterialTheme.colorScheme.secondary,
                    ) {
                        Text(
                            text = "Đời $generation" + if (member.isDeceased) " · đã mất" else "",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun memberListMeta(member: FamilyMember): String =
    if (member.isDeceased) {
        val years = "${member.birthDate?.year ?: "?"} – ${member.deathDate?.year ?: "?"}"
        if (member.hometown.isNotBlank()) "$years · ${member.hometown}" else years
    } else {
        listOfNotNull(
            member.birthDate?.let { "Sinh ${it.year}" },
            member.gender.label,
            member.hometown.takeIf { it.isNotBlank() },
        ).joinToString(" · ")
    }
