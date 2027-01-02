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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.GuideArticle
import com.lichvannien.giapha.data.GuideGroup
import com.lichvannien.giapha.ui.AppHeader
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont
import com.lichvannien.giapha.util.ExportUtils
import java.util.Locale

@Composable
fun GuideDetailScreen(vm: AppViewModel, group: GuideGroup, article: GuideArticle, onBack: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        AppHeader(title = group.title, subtitle = article.title, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            SectionCard {
                Text(article.title, fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 18.sp, color = LvColors.redDark)
                Spacer(Modifier.height(10.dp))
                Text(article.body, fontFamily = FontFamily.Serif, fontSize = 14.sp, lineHeight = 22.sp, color = LvColors.text)
                Spacer(Modifier.height(10.dp))
                Text("Nguồn: Tài liệu phong tục – Thọ Mai Gia Lễ (bản ngoại tuyến).", fontSize = 10.sp, color = LvColors.textSoft)
            }
            Spacer(Modifier.height(10.dp))
            PrimaryButton("🖨️ In bài viết (A4)", modifier = Modifier.fillMaxWidth()) {
                val html = ExportUtils.buildPrintHtml(
                    article.title,
                    "<h1>${escapeHtml(article.title)}</h1><p class='meta'>${escapeHtml(group.title)}</p>" +
                        "<div class='body-text'>${escapeHtml(article.body)}</div>"
                )
                ExportUtils.printHtml(context, article.title, html)
            }
            Spacer(Modifier.height(8.dp))
            OutlineButton("📤 Chia sẻ bài viết", modifier = Modifier.fillMaxWidth()) {
                ExportUtils.shareText(context, article.title, "${article.title}\n\n${article.body}\n\n— Lịch Việt & Gia Lễ Cổ Truyền")
            }
        }
    }
}

fun escapeHtml(text: String): String {
    return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
