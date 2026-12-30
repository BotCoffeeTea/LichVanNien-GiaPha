package com.lichvannien.giapha.ui.family

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lichvannien.giapha.core.calendar.CalendarFormat
import com.lichvannien.giapha.core.family.FamilyTreeRules
import com.lichvannien.giapha.data.model.Event
import com.lichvannien.giapha.data.model.FamilyMember
import com.lichvannien.giapha.ui.components.HeritageSeal
import com.lichvannien.giapha.ui.components.LoadingState
import com.lichvannien.giapha.ui.components.SectionCard
import com.lichvannien.giapha.ui.theme.AntiquePaper
import com.lichvannien.giapha.ui.theme.CinnabarRed
import com.lichvannien.giapha.ui.theme.DeepNavy
import com.lichvannien.giapha.ui.theme.LightPaper
import com.lichvannien.giapha.ui.theme.NavyBlue
import java.time.LocalDate
import java.time.temporal.ChronoUnit

@Composable
fun FamilyOverview(
    members: List<FamilyMember>,
    loaded: Boolean,
    upcomingEvents: List<Pair<Event, LocalDate>>,
    onOpenTree: () -> Unit,
    onOpenList: (focusSearch: Boolean) -> Unit,
    onOpenEvents: () -> Unit,
    onOpenEvent: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!loaded) {
        LoadingState("Đang đọc gia phả…", modifier)
        return
    }
    val depths = FamilyTreeRules.generationDepths(members)
    val generationCount = depths.values.maxOrNull() ?: 0
    val byGeneration = depths.entries
        .groupBy({ it.value }, { members.firstOrNull { m -> m.id == it.key } })
        .mapValues { entry -> entry.value.filterNotNull() }
        .toSortedMap()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            SectionCard(color = MaterialTheme.colorScheme.surfaceVariant) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HeritageSeal(size = 52.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Gia phả gia đình",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Gìn giữ cội nguồn · Kết nối mai sau",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatBlock(value = members.size.toString(), label = "thành viên")
                        StatDivider()
                        StatBlock(value = generationCount.toString(), label = "thế hệ")
                        StatDivider()
                        StatBlock(
                            value = members.count { it.isDeceased }.toString(),
                            label = "đã mất",
                        )
                    }
                }
            }
        }
        item {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Cây gia phả",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onOpenTree) { Text("Mở toàn cảnh →") }
                }
                if (byGeneration.isEmpty()) {
                    Text(
                        text = "Chưa có thành viên để dựng cây.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    byGeneration.entries.take(4).forEachIndexed { index, entry ->
                        if (index > 0) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(vertical = 6.dp),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = if (entry.key == 1) CinnabarRed else NavyBlue,
                                contentColor = LightPaper,
                            ) {
                                Text(
                                    text = "Đời ${entry.key}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = entry.value.joinToString(", ") { it.fullName },
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${entry.value.size} người",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    if (byGeneration.size > 4) {
                        Text(
                            text = "Còn ${byGeneration.size - 4} đời nữa trong cây.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
        }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onOpenTree, modifier = Modifier.fillMaxWidth()) {
                    Text("Xem cây gia phả")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = { onOpenList(false) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                        ),
                    ) {
                        Text("Danh sách")
                    }
                    OutlinedButton(
                        onClick = { onOpenList(true) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Tìm thành viên")
                    }
                }
            }
        }
        item {
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Sự kiện gia đình sắp tới",
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                    )
                    if (upcomingEvents.isNotEmpty()) {
                        TextButton(onClick = onOpenEvents) { Text("Xem tất cả →") }
                    }
                }
                if (upcomingEvents.isEmpty()) {
                    Text(
                        text = "Chưa có sự kiện nào sắp tới.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val today = LocalDate.now()
                    upcomingEvents.forEach { (event, date) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenEvent(event.id) }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = MaterialTheme.shapes.small,
                                color = DeepNavy,
                                contentColor = LightPaper,
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = "THG ${date.monthValue}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AntiquePaper,
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = event.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val days = ChronoUnit.DAYS.between(today, date)
                                Text(
                                    text = "${CalendarFormat.solar(date)} · " +
                                        if (days <= 0) "Hôm nay" else "Còn $days ngày",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun RowScope.StatBlock(value: String, label: String) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun StatDivider() {
    Box(
        Modifier
            .width(1.dp)
            .height(36.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}
