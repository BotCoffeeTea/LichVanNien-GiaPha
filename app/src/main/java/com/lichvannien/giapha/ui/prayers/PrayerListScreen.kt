package com.lichvannien.giapha.ui.prayers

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lichvannien.giapha.data.model.Prayer
import com.lichvannien.giapha.ui.components.ChoiceChipRow
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.ErrorState
import com.lichvannien.giapha.ui.components.HeritageTextField
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.components.SectionCard
import kotlinx.coroutines.launch

@Composable
fun PrayerListScreen(
    viewModel: PrayerViewModel,
    onOpenPrayer: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Tất cả") }
    val searchFocus = remember { FocusRequester() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val categories = remember(state.prayers) {
        listOf("Tất cả") + state.prayers.map { it.occasion }.distinct().sorted()
    }
    val filtered = remember(state.prayers, query, category) {
        state.prayers.filter { prayer ->
            val matchCategory = category == "Tất cả" || prayer.occasion == category
            val matchQuery = query.isBlank() ||
                prayer.title.contains(query, ignoreCase = true) ||
                prayer.occasion.contains(query, ignoreCase = true) ||
                prayer.summary.contains(query, ignoreCase = true)
            matchCategory && matchQuery
        }
    }
    val grouped = remember(filtered) { filtered.groupBy { it.occasion }.toSortedMap() }

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Văn khấn cổ truyền",
                subtitle = "THƯ VIỆN GIA ĐÌNH VIỆT",
                style = HeritageTopBarStyle.Paper,
                emblem = true,
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            if (!state.isLoading && state.error == null) {
                                runCatching { listState.animateScrollToItem(0) }
                            }
                            runCatching { searchFocus.requestFocus() }
                        }
                    }) {
                        Icon(Icons.Outlined.Search, contentDescription = "Tìm kiếm văn khấn")
                    }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> LoadingState()
                state.error != null -> ErrorState(state.error!!, onRetry = viewModel::reload)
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
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        state = listState,
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            HeritageTextField(
                                value = query,
                                onValueChange = { query = it },
                                modifier = Modifier.focusRequester(searchFocus),
                                placeholder = "Tìm bài văn khấn, dịp cúng…",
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
                        }
                        item {
                            ChoiceChipRow(
                                options = categories,
                                selected = category,
                                label = { option ->
                                    if (option == "Tất cả") "Tất cả (${state.prayers.size})" else option
                                },
                                onSelect = { category = it },
                            )
                        }
                        if (query.isBlank()) {
                            val groupEntries = grouped.entries.toList()
                            items(groupEntries.chunked(2)) { rowGroups ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    rowGroups.forEachIndexed { index, entry ->
                                        PrayerCategoryCard(
                                            name = entry.key,
                                            prayers = entry.value,
                                            selected = category == entry.key,
                                            onClick = {
                                                category = if (category == entry.key) "Tất cả" else entry.key
                                            },
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (rowGroups.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                            item {
                                Text(
                                    text = "Bài văn khấn",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    EmptyState(
                                        icon = Icons.Outlined.SearchOff,
                                        title = "Không có bài phù hợp",
                                        body = "Chọn dịp khác để xem thêm.",
                                    )
                                }
                            } else {
                                items(filtered, key = { it.id }) { prayer ->
                                    PrayerRow(
                                        prayer = prayer,
                                        keyword = null,
                                        onClick = { onOpenPrayer(prayer.id) },
                                    )
                                }
                            }
                        } else {
                            item {
                                Text(
                                    text = "${filtered.size} bài phù hợp · Tìm trong tiêu đề, dịp và mô tả",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (filtered.isEmpty()) {
                                item {
                                    SectionCard {
                                        Text(
                                            text = "TRẠNG THÁI KHÔNG CÓ KẾT QUẢ",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            ) {
                                                Icon(
                                                    Icons.Outlined.SearchOff,
                                                    contentDescription = null,
                                                    modifier = Modifier.padding(12.dp).size(26.dp),
                                                )
                                            }
                                            Text(
                                                text = "Không có bài phù hợp",
                                                style = MaterialTheme.typography.headlineSmall,
                                            )
                                            Text(
                                                text = "Thử từ khóa khác hoặc xóa tìm kiếm.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            TextButton(onClick = { query = "" }) { Text("Xóa tìm kiếm") }
                                        }
                                    }
                                }
                            } else {
                                items(filtered, key = { it.id }) { prayer ->
                                    PrayerRow(
                                        prayer = prayer,
                                        keyword = query.trim(),
                                        onClick = { onOpenPrayer(prayer.id) },
                                    )
                                }
                            }
                            item {
                                Text(
                                    text = "Tìm kiếm không thay đổi nội dung gốc của thư viện.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerCategoryCard(
    name: String,
    prayers: List<Prayer>,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sample = prayers.take(2).joinToString(", ") { it.title.removePrefix("Văn khấn ") }
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            if (selected) 2.dp else 1.dp,
            if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(
                    Icons.Outlined.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.padding(9.dp).size(20.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (sample.isBlank()) "${prayers.size} bài" else "${prayers.size} bài · $sample",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun PrayerRow(
    prayer: Prayer,
    keyword: String?,
    onClick: () -> Unit,
) {
    val badgeText = if (prayer.title.startsWith("Văn khấn")) {
        "VK"
    } else {
        prayer.title.trim().firstOrNull()?.uppercase() ?: "V"
    }
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
            modifier = Modifier.size(38.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.headlineSmall,
                    fontSize = 15.sp,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = prayer.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${prayer.occasion} · ${prayer.summary}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (keyword != null) {
                Spacer(Modifier.padding(top = 4.dp))
                Pill("Từ khóa: $keyword", MaterialTheme.colorScheme.primary)
            }
        }
    }
}
