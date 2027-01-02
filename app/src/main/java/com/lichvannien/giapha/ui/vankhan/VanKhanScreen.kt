package com.lichvannien.giapha.ui.vankhan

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.ContentRepository
import com.lichvannien.giapha.data.ModernPrayer
import com.lichvannien.giapha.data.PrayerFavorites
import com.lichvannien.giapha.data.PrayerParams
import com.lichvannien.giapha.ui.Badge
import com.lichvannien.giapha.ui.EmptyState
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PillChip
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont
import java.util.Calendar

private val VAN_KHAN_TABS = listOf(
    "Sớ Khấn & In A4",
    "88 Văn Khấn Cổ",
    "Phong Tục",
    "Cách Thờ",
    "Thọ Mai Lễ",
    "Mẹo Vặt"
)
private val GUIDE_GROUP_IDS = listOf("", "", "phong-tuc", "cach-tho", "tho-mai", "meo-vat")

@Composable
fun VanKhanScreen(
    vm: AppViewModel,
    subTab: Int,
    onSubTabChange: (Int) -> Unit,
    onOpenModernPrayer: (String, String) -> Unit,
    onOpenClassical: (Int) -> Unit,
    onOpenGuide: (String, Int) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VAN_KHAN_TABS.forEachIndexed { idx, label ->
                PillChip(text = label, selected = idx == subTab, onClick = { onSubTabChange(idx) })
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (subTab) {
                0 -> ModernPrayerList(vm, onOpenModernPrayer)
                1 -> ClassicalListScreen(vm, onOpenClassical)
                else -> {
                    val group = ContentRepository.guideGroups.firstOrNull { it.id == GUIDE_GROUP_IDS.getOrNull(subTab) }
                    if (group != null) {
                        GuideGroupTab(group.id, group.title, group.icon, onOpenGuide)
                    } else {
                        EmptyState("Chưa có nội dung", "Nội dung hướng dẫn sẽ được cập nhật.")
                    }
                }
            }
        }
    }
}

@Composable
private fun ModernPrayerList(vm: AppViewModel, onOpen: (String, String) -> Unit) {
    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    val favorites = vm.favoritePrayers
    val favoriteCount = ContentRepository.modernPrayers.count {
        PrayerFavorites.modernKey(it.id) in favorites
    }
    val prayers = PrayerFavorites.filterModern(
        prayers = ContentRepository.modernPrayers,
        query = query,
        favoritesOnly = favoritesOnly,
        favorites = favorites,
    )
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionCard(background = LvColors.creamLight) {
                Text("📿 Sớ Khấn & In A4", fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 18.sp, color = LvColors.redDark)
                Spacer(Modifier.height(4.dp))
                Text(
                    "19 bài văn khấn hiện đại theo chuẩn Thọ Mai Gia Lễ. Điền tên gia chủ, địa chỉ, ngày hành lễ và vai vế — ứng dụng tự soạn toàn văn, gợi ý lễ vật theo 3 miền Bắc – Trung – Nam và in khổ A4.",
                    fontSize = 12.sp, color = LvColors.textSoft
                )
                Spacer(Modifier.height(8.dp))
                Text("Tất cả dữ liệu nằm trên máy, không cần kết nối mạng.", fontSize = 11.sp, color = LvColors.greenDark, fontWeight = FontWeight.Bold)
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Tìm bài văn khấn...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PillChip("Tất cả", !favoritesOnly) { favoritesOnly = false }
                PillChip("Yêu thích ($favoriteCount)", favoritesOnly) { favoritesOnly = !favoritesOnly }
            }
        }
        items(prayers, key = { it.id }) { prayer ->
            ModernPrayerCard(
                prayer = prayer,
                isFavorite = PrayerFavorites.modernKey(prayer.id) in favorites,
                onToggleFavorite = { vm.togglePrayerFavorite(PrayerFavorites.modernKey(prayer.id)) },
                onClick = {
                    val prefill = if (prayer.id == "khan-cung-gio" || prayer.id == "khan-tien-thuong") {
                        ContentRepository.modernPrayers.firstOrNull { it.id == prayer.id }?.title?.let { "" } ?: ""
                    } else ""
                    onOpen(prayer.id, prefill)
                },
            )
        }
        if (prayers.isEmpty()) {
            item {
                EmptyState(
                    "Không tìm thấy bài phù hợp",
                    if (favoritesOnly) "Thử bỏ lọc Yêu thích hoặc đổi từ khóa khác." else "Thử từ khóa khác."
                )
            }
        }
    }
}

@Composable
private fun ModernPrayerCard(
    prayer: ModernPrayer,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.verticalGradient(listOf(LvColors.paper, LvColors.paper3)))
            .border(1.5.dp, LvColors.borderGold, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Badge(prayer.categoryBadge, LvColors.red, Color(0xFFFEF3C7))
            Spacer(Modifier.weight(1f))
            FavoriteStar(isFavorite, onToggleFavorite)
            Spacer(Modifier.width(4.dp))
            Text("›", color = LvColors.red, fontSize = 22.sp, fontWeight = FontWeight.Black)
        }
        Spacer(Modifier.height(8.dp))
        Text(prayer.title, fontFamily = SerifFont, fontWeight = FontWeight.Black, color = LvColors.redDark, fontSize = 16.sp)
        Spacer(Modifier.height(4.dp))
        Text(prayer.subtitle, color = LvColors.textSoft, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlineButton("Soạn & In A4", onClick = onClick)
        }
    }
}

@Composable
private fun FavoriteStar(isFavorite: Boolean, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(role = Role.Button) { onToggle() }
            .semantics(mergeDescendants = true) {
                contentDescription = if (isFavorite) "Bỏ yêu thích" else "Yêu thích"
                stateDescription = if (isFavorite) "Đã yêu thích" else "Chưa yêu thích"
            }
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = if (isFavorite) "★" else "☆",
            color = if (isFavorite) LvColors.red else LvColors.textSoft,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ClassicalListScreen(vm: AppViewModel, onOpen: (Int) -> Unit) {
    var query by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("all") }
    var favoritesOnly by remember { mutableStateOf(false) }
    val all = ContentRepository.classicalPrayers
    val categories = remember { all.map { it.category }.distinct() }
    val favorites = vm.favoritePrayers
    val favoriteCount = all.count { PrayerFavorites.classicalKey(it.id) in favorites }
    val filtered = PrayerFavorites.filterClassical(
        prayers = all,
        query = query,
        category = category,
        favoritesOnly = favoritesOnly,
        favorites = favorites,
    )
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Tìm trong 88 bài văn khấn cổ...") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PillChip("Tất cả (${all.size})", category == "all") { category = "all" }
                PillChip("Yêu thích ($favoriteCount)", favoritesOnly) { favoritesOnly = !favoritesOnly }
                categories.forEach { cat ->
                    PillChip(cat, category == cat) { category = cat }
                }
            }
            Spacer(Modifier.height(4.dp))
            Text("Hiển thị ${filtered.size} / ${all.size} bài", fontSize = 11.sp, color = LvColors.textSoft)
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 12.dp, end = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.id }) { prayer ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(LvColors.paper)
                        .border(1.2.dp, LvColors.borderGold, RoundedCornerShape(12.dp))
                        .clickable { onOpen(prayer.id) }
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(prayer.category, fontSize = 10.sp, color = LvColors.brown, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        FavoriteStar(
                            isFavorite = PrayerFavorites.classicalKey(prayer.id) in favorites,
                            onToggle = { vm.togglePrayerFavorite(PrayerFavorites.classicalKey(prayer.id)) },
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(prayer.title, fontFamily = SerifFont, fontWeight = FontWeight.Black, color = LvColors.redDark, fontSize = 14.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(prayer.intro.take(120).replace("\n", " "), fontSize = 11.sp, color = LvColors.textSoft, maxLines = 2)
                }
            }
            if (filtered.isEmpty()) {
                item {
                    EmptyState(
                        "Không tìm thấy bài phù hợp",
                        if (favoritesOnly) "Thử bỏ lọc Yêu thích hoặc chọn nhóm, từ khóa khác." else "Thử từ khóa khác hoặc chọn nhóm khác."
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideGroupTab(groupId: String, title: String, icon: String, onOpen: (String, Int) -> Unit) {
    val group = ContentRepository.guideGroups.firstOrNull { it.id == groupId } ?: return
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            SectionCard(background = LvColors.creamLight) {
                Text("$icon $title", fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 18.sp, color = LvColors.redDark)
                Spacer(Modifier.height(4.dp))
                Text("Tài liệu tham khảo ngoại tuyến về phong tục thờ cúng, cách bài trí bàn thờ và nghi lễ truyền thống Việt Nam.", fontSize = 12.sp, color = LvColors.textSoft)
            }
        }
        items(group.articles.size) { idx ->
            val article = group.articles[idx]
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(LvColors.paper)
                    .border(1.2.dp, LvColors.borderGold, RoundedCornerShape(12.dp))
                    .clickable { onOpen(group.id, idx) }
                    .padding(12.dp)
            ) {
                Text(article.title, fontFamily = SerifFont, fontWeight = FontWeight.Bold, color = LvColors.redDark, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text(article.body.take(130).replace("\n", " "), fontSize = 11.sp, color = LvColors.textSoft, maxLines = 3)
            }
        }
    }
}
