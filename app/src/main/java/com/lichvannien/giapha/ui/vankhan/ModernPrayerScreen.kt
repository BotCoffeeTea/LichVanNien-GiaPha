package com.lichvannien.giapha.ui.vankhan

import android.app.DatePickerDialog
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.LunarCalendar
import com.lichvannien.giapha.data.ModernPrayer
import com.lichvannien.giapha.data.ModernPrayerRenderer
import com.lichvannien.giapha.data.PrayerParams
import com.lichvannien.giapha.ui.AppHeader
import com.lichvannien.giapha.ui.Badge
import com.lichvannien.giapha.ui.FieldLabel
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PillChip
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont
import com.lichvannien.giapha.util.BitmapBudget
import com.lichvannien.giapha.util.ExportUtils
import java.util.Calendar

@Composable
fun ModernPrayerScreen(vm: AppViewModel, prayer: ModernPrayer, ancestor: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val profile = vm.profile

    val defaultAncestor = remember(ancestor) {
        if (ancestor.isNotBlank()) ancestor
        else if (prayer.id in listOf("khan-cung-gio", "khan-tien-thuong", "khan-gio-dau-dai-tuong", "khan-tao-mo-ta-mo")) profile.ancestorName
        else ""
    }

    var ownerName by remember { mutableStateOf(profile.ownerName) }
    var ownerBirthYear by remember { mutableStateOf((profile.birthYear ?: 1991).toString()) }
    var address by remember { mutableStateOf(profile.address) }
    var mien by remember { mutableStateOf(profile.mien.ifBlank { "bac" }) }
    var selectedDate by remember { mutableStateOf(Calendar.getInstance()) }
    var roleValue by remember { mutableStateOf("auto") }
    var spouseName by remember { mutableStateOf(defaultAncestor) }
    var spouseBirthYear by remember { mutableStateOf("") }
    var borrowing by remember { mutableStateOf(false) }
    var borrowedName by remember { mutableStateOf("") }
    var borrowedYear by remember { mutableStateOf("") }
    var showRoleDialog by remember { mutableStateOf(false) }

    val lunar = remember(selectedDate.timeInMillis) {
        LunarCalendar.solarToLunar(
            selectedDate.get(Calendar.DAY_OF_MONTH),
            selectedDate.get(Calendar.MONTH) + 1,
            selectedDate.get(Calendar.YEAR)
        )
    }
    val solarStr = remember(selectedDate.timeInMillis) {
        "%02d/%02d/%d".format(
            selectedDate.get(Calendar.DAY_OF_MONTH),
            selectedDate.get(Calendar.MONTH) + 1,
            selectedDate.get(Calendar.YEAR)
        )
    }

    val params = PrayerParams(
        ownerName = ownerName.trim(),
        ownerBirthYear = ownerBirthYear.toIntOrNull() ?: 1991,
        address = address.trim(),
        mien = mien,
        lunarDay = lunar.day,
        lunarMonth = lunar.month,
        lunarYear = lunar.year,
        lunarLeap = lunar.leap,
        solarDateStr = solarStr,
        worshipperRole = roleValue,
        spouseOrPartnerName = spouseName.trim(),
        spouseBirthYear = spouseBirthYear.toIntOrNull(),
        borrowedPersonName = borrowedName.trim(),
        borrowedPersonBirthYear = borrowedYear.toIntOrNull(),
        isBorrowingAge = borrowing
    )
    val body = remember(params, prayer.id) { ModernPrayerRenderer.render(prayer, params) }
    val roleLabel = ModernPrayerRenderer.roles.firstOrNull { it.value == roleValue }?.triggerLabel ?: "Tín chủ con"

    Column(Modifier.fillMaxSize()) {
        AppHeader(title = prayer.title, subtitle = prayer.categoryBadge, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            SectionCard(background = LvColors.creamLight) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Badge(prayer.categoryBadge, LvColors.red, LvColors.cream)
                    Spacer(Modifier.weight(1f))
                    Text("Ngoại tuyến", fontSize = 10.sp, color = LvColors.greenDark, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Text(prayer.title, fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 18.sp, color = LvColors.redDark)
                Spacer(Modifier.height(5.dp))
                Text(prayer.subtitle, fontSize = 12.sp, color = LvColors.textSoft)
                Spacer(Modifier.height(8.dp))
                Text("🪔 ${prayer.incenseCount}", fontSize = 12.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text("🙇 ${prayer.bowRule}", fontSize = 12.sp, color = LvColors.brown)
            }
            Spacer(Modifier.height(10.dp))

            SectionCard {
                Text("📝 Thông tin hành lễ", fontFamily = SerifFont, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = LvColors.redDark)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Tín chủ con là (Họ tên)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = ownerBirthYear, onValueChange = { ownerBirthYear = it.filter { c -> c.isDigit() }.take(4) }, label = { Text("Năm sinh (Dương lịch)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Địa chỉ (Ngụ tại)") }, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                FieldLabel("Vùng miền (lễ vật & Thổ Công)")
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PillChip("Miền Bắc", mien == "bac") { mien = "bac" }
                    PillChip("Miền Trung", mien == "trung") { mien = "trung" }
                    PillChip("Miền Nam", mien == "nam") { mien = "nam" }
                }
                Spacer(Modifier.height(10.dp))
                FieldLabel("Ngày hành lễ (Dương lịch)")
                OutlineButton("📅 $solarStr — Âm lịch ${lunar.day}/${lunar.month}${if (lunar.leap) " (Nhuận)" else ""} • ${LunarCalendar.canChiYear(lunar.year)}") {
                    DatePickerDialog(
                        context,
                        { _, y, m, d ->
                            selectedDate = Calendar.getInstance().apply { set(y, m, d) }
                        },
                        selectedDate.get(Calendar.YEAR),
                        selectedDate.get(Calendar.MONTH),
                        selectedDate.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }
                Spacer(Modifier.height(10.dp))
                FieldLabel("Vai vế người đứng khấn")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(LvColors.creamLight)
                        .border(1.5.dp, LvColors.borderGold, RoundedCornerShape(9.dp))
                        .clickable { showRoleDialog = true }
                        .padding(10.dp)
                ) {
                    Text("$roleLabel ▾", color = LvColors.brown, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                val selectedRole = ModernPrayerRenderer.roles.firstOrNull { it.value == roleValue }
                if (selectedRole != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(selectedRole.subLabel, fontSize = 10.sp, color = LvColors.textSoft)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = spouseName,
                    onValueChange = { spouseName = it },
                    label = { Text(if (prayer.id == "khan-cuoi-hoi") "Họ tên Cô dâu" else "Hương linh được cúng / Vợ-Chồng (nếu có)") },
                    modifier = Modifier.fillMaxWidth()
                )
                if (prayer.id == "khan-cuoi-hoi" || spouseName.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = spouseBirthYear, onValueChange = { spouseBirthYear = it.filter { c -> c.isDigit() }.take(4) }, label = { Text("Năm sinh của người đi cùng / Hương linh (nếu có)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
                if (prayer.id == "khan-dong-tho" || prayer.id == "khan-cat-noc") {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = borrowing, onCheckedChange = { borrowing = it })
                        Text("Mượn tuổi người khác đứng lễ", fontSize = 12.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
                    }
                    if (borrowing) {
                        OutlinedTextField(value = borrowedName, onValueChange = { borrowedName = it }, label = { Text("Họ tên người mượn tuổi") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = borrowedYear, onValueChange = { borrowedYear = it.filter { c -> c.isDigit() }.take(4) }, label = { Text("Năm sinh người mượn tuổi") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            SectionCard(background = Color(0xFFFFFBEB)) {
                Text("🍱 Sắm lễ vật theo vùng miền (${when (mien) { "trung" -> "Miền Trung"; "nam" -> "Miền Nam"; else -> "Miền Bắc" }})", fontFamily = SerifFont, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = LvColors.redDark)
                Spacer(Modifier.height(6.dp))
                prayer.offeringsFor(mien).forEach { item ->
                    Text("• $item", fontSize = 12.sp, color = LvColors.text, lineHeight = 19.sp)
                    Spacer(Modifier.height(3.dp))
                }
                Spacer(Modifier.height(4.dp))
                Text("🪔 ${prayer.incenseCount}", fontSize = 12.sp, color = LvColors.brown, fontWeight = FontWeight.Bold)
                Text("🙇 ${prayer.bowRule}", fontSize = 12.sp, color = LvColors.brown)
            }
            Spacer(Modifier.height(10.dp))

            SectionCard(borderColor = LvColors.red) {
                Text("🙏 Toàn văn bài khấn", fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 16.sp, color = LvColors.redDark)
                Spacer(Modifier.height(4.dp))
                Text("Đã điền tự động theo thông tin bên trên. Bạn có thể cuộn đọc hoặc in ra khổ A4.", fontSize = 10.sp, color = LvColors.textSoft)
                Spacer(Modifier.height(8.dp))
                Text(body, fontFamily = FontFamily.Serif, fontSize = 14.sp, lineHeight = 23.sp, color = LvColors.text)
            }
            Spacer(Modifier.height(12.dp))

            RowButtons(
                left = {
                    PrimaryButton("🖨️ In A4", modifier = Modifier.fillMaxWidth()) {
                        val offeringsHtml = prayer.offeringsFor(mien).joinToString("") { "<li>${escapeHtml(it)}</li>" }
                        val html = ExportUtils.buildPrintHtml(
                            prayer.title,
                            "<h1>${escapeHtml(prayer.title)}</h1>" +
                                "<p class='meta'>${escapeHtml(prayer.categoryBadge)} — Dương lịch $solarStr • Âm lịch ${lunar.day}/${lunar.month}${if (lunar.leap) " (Nhuận)" else ""} (${escapeHtml(LunarCalendar.canChiYear(lunar.year))})</p>" +
                                "<div class='box'><b>1. Sắm lễ vật &amp; nghi thức:</b><ul>$offeringsHtml</ul><p>🪔 ${escapeHtml(prayer.incenseCount)}<br>🙇 ${escapeHtml(prayer.bowRule)}</p></div>" +
                                "<h2>2. Toàn văn bài khấn</h2><div class='body-text'>${escapeHtml(body)}</div>" +
                                "<div class='footer'>Tâm thành lễ khiết – Cầu chúc Gia Đạo Bình An, Vạn Sự Cát Tường</div>"
                        )
                        ExportUtils.printHtml(context, prayer.title, html)
                    }
                },
                right = {
                    OutlineButton("📤 Chia sẻ", modifier = Modifier.fillMaxWidth()) {
                        val text = buildString {
                            append("📿 ${prayer.title}\n")
                            append("Dương lịch: $solarStr | Âm lịch: ${lunar.day}/${lunar.month} (${LunarCalendar.canChiYear(lunar.year)})\n\n")
                            append("🍱 Lễ vật:\n")
                            prayer.offeringsFor(mien).forEach { append("• $it\n") }
                            append("\n🪔 ${prayer.incenseCount}\n🙇 ${prayer.bowRule}\n\n")
                            append(body)
                            append("\n\n— Lịch Việt & Gia Lễ Cổ Truyền (ngoại tuyến)")
                        }
                        ExportUtils.shareText(context, prayer.title, text)
                    }
                }
            )
            Spacer(Modifier.height(8.dp))
            RowButtons(
                left = {
                    OutlineButton("📋 Sao chép", modifier = Modifier.fillMaxWidth()) {
                        clipboard.setText(AnnotatedString(body))
                        vm.showToast("📋 Đã sao chép toàn văn bài khấn.")
                    }
                },
                right = {
                    OutlineButton("🖼️ Ảnh thiệp", modifier = Modifier.fillMaxWidth()) {
                        val bitmap = buildPrayerCardBitmap(prayer, body, params, mien, lunar.day, lunar.month, lunar.year)
                        ExportUtils.sharePng(context, "thiep-van-khan-${prayer.id}.png", bitmap, prayer.title)
                    }
                }
            )
            Spacer(Modifier.height(20.dp))
        }
    }

    if (showRoleDialog) {
        AlertDialog(
            onDismissRequest = { showRoleDialog = false },
            title = { Text("Chọn vai vế người đứng khấn", fontFamily = SerifFont, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier
                        .height(360.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    ModernPrayerRenderer.roles.forEach { role ->
                        val selected = role.value == roleValue
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) LvColors.cream else LvColors.paper)
                                .border(1.dp, if (selected) LvColors.red else LvColors.borderGold, RoundedCornerShape(8.dp))
                                .clickable {
                                    roleValue = role.value
                                    showRoleDialog = false
                                }
                                .padding(10.dp)
                        ) {
                            Text(role.triggerLabel, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = LvColors.redDark)
                            Text(role.subLabel, fontSize = 10.sp, color = LvColors.textSoft)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRoleDialog = false }) { Text("Đóng") }
            }
        )
    }
}

private fun buildPrayerCardBitmap(
    prayer: ModernPrayer,
    body: String,
    params: PrayerParams,
    mien: String,
    lunarDay: Int,
    lunarMonth: Int,
    lunarYear: Int
): Bitmap {
    val width = 1080
    val margin = 70f
    val contentWidth = width - margin * 2
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textSize = 42f
        color = 0xFF7F1D1D.toInt()
    }
    val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        textSize = 24f
        color = 0xFF5C4028.toInt()
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        textSize = 28f
        color = 0xFF1C140D.toInt()
    }
    val headingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textSize = 30f
        color = 0xFF991B1B.toInt()
    }

    fun wrap(text: String, paint: Paint, maxWidth: Float): List<String> {
        val lines = ArrayList<String>()
        for (paragraph in text.split("\n")) {
            if (paragraph.isBlank()) {
                lines.add("")
                continue
            }
            var remaining = paragraph
            while (remaining.isNotEmpty()) {
                val count = paint.breakText(remaining, true, maxWidth, null)
                if (count <= 0) break
                lines.add(remaining.substring(0, count))
                remaining = remaining.substring(count)
            }
        }
        return lines
    }

    val titleLines = wrap(prayer.title, titlePaint, contentWidth)
    val offeringsText = prayer.offeringsFor(mien).joinToString("\n") { "• $it" }
    val offeringsLines = wrap(offeringsText + "\n🪔 ${prayer.incenseCount}\n🙇 ${prayer.bowRule}", metaPaint, contentWidth - 24f)
    val bodyLines = wrap(body, bodyPaint, contentWidth)
    val headerHeight = 190f
    val titleHeight = titleLines.size * 56f + 20f
    val offeringsHeight = offeringsLines.size * 36f + 100f
    val bodyHeight = bodyLines.size * 42f + 100f
    val footerHeight = 140f
    val height = (headerHeight + titleHeight + offeringsHeight + bodyHeight + footerHeight + 100f).toInt()

    val scale = BitmapBudget.fitScale(width, height)
    val outW = (width * scale).toInt().coerceAtLeast(1)
    val outH = (height * scale).toInt().coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.scale(outW / width.toFloat(), outH / height.toFloat())
    val bgPaint = Paint().apply {
        shader = LinearGradient(0f, 0f, 0f, height.toFloat(), intArrayOf(0xFFFFFDF7.toInt(), 0xFFFDF7E7.toInt(), 0xFFF9EED2.toInt()), null, Shader.TileMode.CLAMP)
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 8f; color = 0xFF7F1D1D.toInt() }
    canvas.drawRect(22f, 22f, width - 22f, height - 22f, borderPaint)
    val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = 0xFFD97706.toInt() }
    canvas.drawRect(38f, 38f, width - 38f, height - 38f, innerBorder)

    var y = 70f
    val headerPaint = Paint().apply {
        shader = LinearGradient(40f, 50f, (width - 40).toFloat(), 180f, intArrayOf(0xFF5C0808.toInt(), 0xFF8B1E1E.toInt(), 0xFF5C0808.toInt()), null, Shader.TileMode.CLAMP)
    }
    canvas.drawRoundRect(RectF(50f, y, width - 50f, y + 124f), 18f, 18f, headerPaint)
    val headerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textSize = 26f
        color = 0xFFFEF08A.toInt()
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("❖ THIỆP VĂN KHẤN GIA LỄ CỔ TRUYỀN ❖", width / 2f, y + 52f, headerTextPaint)
    val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 21f
        color = 0xFFFDE68A.toInt()
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(
        "Dương lịch: ${params.solarDateStr} | Âm lịch: $lunarDay/$lunarMonth (${LunarCalendar.canChiYear(lunarYear)})",
        width / 2f, y + 92f, subHeaderPaint
    )
    y += headerHeight

    titlePaint.textAlign = Paint.Align.CENTER
    for (line in titleLines) {
        canvas.drawText(line, width / 2f, y, titlePaint)
        y += 56f
    }
    y += 20f

    val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xCCFEF3C7.toInt() }
    canvas.drawRoundRect(RectF(margin, y, width - margin, y + offeringsHeight - 30f), 16f, 16f, boxPaint)
    canvas.drawText("1. Sắm lễ vật & phép tắc hành lễ:", margin + 24f, y + 42f, headingPaint)
    y += 72f
    metaPaint.textAlign = Paint.Align.LEFT
    for (line in offeringsLines) {
        canvas.drawText(line, margin + 24f, y, metaPaint)
        y += 36f
    }
    y += 30f

    canvas.drawText("2. Toàn văn bài khấn chuẩn cổ truyền:", margin, y, headingPaint)
    y += 44f
    bodyPaint.textAlign = Paint.Align.LEFT
    for (line in bodyLines) {
        if (line.isBlank()) {
            y += 22f
            continue
        }
        canvas.drawText(line, margin, y, bodyPaint)
        y += 42f
    }

    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        textSize = 22f
        color = 0xFF92400E.toInt()
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("✦ Tâm thành lễ khiết – Cầu chúc Gia Đạo Bình An, Vạn Sự Cát Tường ✦", width / 2f, height - 60f, footerPaint)
    return bitmap
}
