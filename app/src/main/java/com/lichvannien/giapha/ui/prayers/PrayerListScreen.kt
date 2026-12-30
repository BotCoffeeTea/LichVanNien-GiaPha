package com.lichvannien.giapha.ui.prayers

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.lichvannien.giapha.data.model.Prayer
import com.lichvannien.giapha.ui.components.ChoiceChipRow
import com.lichvannien.giapha.ui.components.EmptyState
import com.lichvannien.giapha.ui.components.ErrorState
import com.lichvannien.giapha.ui.components.HeritageTopBarStyle
import com.lichvannien.giapha.ui.components.LichTopBar
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.Pill
import com.lichvannien.giapha.ui.theme.InkBrown

@Composable
fun PrayerListScreen(
    viewModel: PrayerViewModel,
    onOpenPrayer: (String) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Tất cả") }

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

    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            LichTopBar(
                title = "Văn khấn",
                subtitle = if (state.prayers.isEmpty()) null else "${state.prayers.size} bài",
                style = HeritageTopBarStyle.Paper,
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading -> LoadingState()
                state.error != null -> ErrorState(state.error!!, onRetry = viewModel::reload)
                else -> {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        placeholder = { Text("Tìm bài văn khấn…") },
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
                    ChoiceChipRow(
                        options = categories,
                        selected = category,
                        label = { it },
                        onSelect = { category = it },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                    if (filtered.isEmpty()) {
                        EmptyState(
                            icon = Icons.Outlined.SearchOff,
                            title = "Không có bài phù hợp",
                            body = if (query.isBlank()) "Chọn dịp khác để xem thêm." else "Thử từ khóa khác hoặc xóa tìm kiếm.",
                            actionLabel = if (query.isNotBlank()) "Xóa tìm kiếm" else null,
                            onAction = if (query.isNotBlank()) ({ query = "" }) else null,
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(filtered, key = { it.id }) { prayer ->
                                PrayerRow(prayer, onClick = { onOpenPrayer(prayer.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrayerRow(prayer: Prayer, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            ) {
                Icon(
                    Icons.Outlined.MenuBook,
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(prayer.occasion, InkBrown)
                    Spacer(Modifier.weight(1f))
                }
                Text(
                    text = prayer.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = prayer.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
