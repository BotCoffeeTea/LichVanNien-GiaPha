package com.lichvannien.giapha.ui.vankhan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.ClassicalPrayer
import com.lichvannien.giapha.data.Profile
import com.lichvannien.giapha.ui.AppHeader
import com.lichvannien.giapha.ui.Badge
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont
import com.lichvannien.giapha.util.ExportUtils

@Composable
fun ClassicalDetailScreen(vm: AppViewModel, prayer: ClassicalPrayer, onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var filled by remember { mutableStateOf(false) }
    val displayText = if (filled) fillClassical(prayer.fullText, vm.profile) else prayer.fullText

    Column(Modifier.fillMaxSize()) {
        AppHeader(title = prayer.title, subtitle = prayer.category, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            SectionCard(background = LvColors.creamLight) {
                Badge(prayer.category, LvColors.red, LvColors.cream)
                Spacer(Modifier.height(8.dp))
                Text(prayer.title, fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 18.sp, color = LvColors.redDark)
                Spacer(Modifier.height(6.dp))
                Text(
                    if (filled) "Đã điền thông tin Gia chủ vào các chỗ trống (dấu …). Bạn có thể bấm lại để xem nguyên bản." else "Bài văn khấn cổ truyền. Bấm “Điền theo Hồ sơ” để tự điền tên, địa chỉ, hương linh vào chỗ trống.",
                    fontSize = 11.sp, color = LvColors.textSoft
                )
            }
            Spacer(Modifier.height(10.dp))
            if (prayer.intro.isNotBlank()) {
                SectionCard {
                    Text("📖 Ý nghĩa & chuẩn bị", fontFamily = SerifFont, fontWeight = FontWeight.Bold, color = LvColors.redDark, fontSize = 14.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(prayer.intro, fontFamily = FontFamily.Serif, fontSize = 13.sp, lineHeight = 21.sp, color = LvColors.text)
                }
                Spacer(Modifier.height(10.dp))
            }
            SectionCard {
                Text("🙏 Toàn văn bài khấn", fontFamily = SerifFont, fontWeight = FontWeight.Bold, color = LvColors.redDark, fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Text(displayText, fontFamily = FontFamily.Serif, fontSize = 14.sp, lineHeight = 23.sp, color = LvColors.text)
            }
            Spacer(Modifier.height(12.dp))
            RowButtons(
                left = {
                    OutlineButton(if (filled) "↩️ Xem nguyên bản" else "✨ Điền theo Hồ sơ", modifier = Modifier.fillMaxWidth()) {
                        filled = !filled
                    }
                },
                right = {
                    OutlineButton("📋 Sao chép", modifier = Modifier.fillMaxWidth()) {
                        clipboard.setText(AnnotatedString(displayText))
                        vm.showToast("📋 Đã sao chép bài văn khấn.")
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            PrimaryButton("🖨️ In khổ A4", modifier = Modifier.fillMaxWidth()) {
                val html = ExportUtils.buildPrintHtml(
                    prayer.title,
                    "<h1>${escapeHtml(prayer.title)}</h1><p class='meta'>${escapeHtml(prayer.category)} — Lịch Việt &amp; Gia Lễ Cổ Truyền</p>" +
                        "<div class='body-text'>${escapeHtml(displayText)}</div>"
                )
                ExportUtils.printHtml(context, prayer.title, html)
            }
            Spacer(Modifier.height(8.dp))
            OutlineButton("📤 Chia sẻ bài khấn", modifier = Modifier.fillMaxWidth()) {
                ExportUtils.shareText(context, prayer.title, "${prayer.title}\n\n$displayText\n\n— Lịch Việt & Gia Lễ Cổ Truyền")
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun RowButtons(left: @Composable () -> Unit, right: @Composable () -> Unit) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)
    ) {
        androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { left() }
        androidx.compose.foundation.layout.Box(Modifier.weight(1f)) { right() }
    }
}

fun fillClassical(text: String, profile: Profile): String {
    var result = text
    if (profile.ownerName.isNotBlank()) {
        val name = profile.ownerName
        result = Regex("(Tín chủ\\s*(?:\\([^)]*\\))?\\s*con\\s*(?:là)?\\s*:?\\s*)(?:[…\\.]\\s*){2,}", RegexOption.IGNORE_CASE)
            .replace(result) { m -> m.groupValues[1] + "$name " }
        result = Regex("(Con tên là\\s*:?\\s*)(?:[…\\.]\\s*){2,}", RegexOption.IGNORE_CASE)
            .replace(result) { m -> m.groupValues[1] + "$name " }
    }
    if (profile.address.isNotBlank()) {
        val addr = profile.address
        result = Regex("(Ngụ tại\\s*:\\s*)(?:[…\\.]\\s*){2,}", RegexOption.IGNORE_CASE)
            .replace(result) { m -> m.groupValues[1] + "$addr " }
    }
    if (profile.ancestorName.isNotBlank()) {
        val ancestor = profile.ancestorName
        result = Regex("(Hương linh\\s*(?:cụ)?\\s*[:]?\\s*)(?:[…\\.]\\s*){2,}", RegexOption.IGNORE_CASE)
            .replace(result) { m -> m.groupValues[1] + "$ancestor " }
    }
    return result
}
