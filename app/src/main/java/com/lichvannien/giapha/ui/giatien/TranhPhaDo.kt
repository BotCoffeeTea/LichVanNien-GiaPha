package com.lichvannien.giapha.ui.giatien

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.AppViewModel
import com.lichvannien.giapha.data.FamilyTree
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.Member
import com.lichvannien.giapha.ui.AppHeader
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.PrimaryButton
import com.lichvannien.giapha.ui.SectionCard
import com.lichvannien.giapha.ui.SerifFont
import com.lichvannien.giapha.util.BitmapBudget
import com.lichvannien.giapha.util.ExportUtils

@Composable
fun TranhPhaDoScreen(vm: AppViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val tree = vm.activeTree()
    val bitmap = remember(tree.members.size, tree.clanTitle, tree.members.joinToString { it.id + it.fullName + it.branchName + it.generation }) {
        buildTreeBitmap(tree)
    }
    var pendingSave by remember { mutableStateOf<Bitmap?>(null) }
    val saveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        val bmp = pendingSave
        if (uri != null && bmp != null) {
            val ok = runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                } == true
            }.getOrDefault(false)
            vm.showToast(if (ok) "💾 Đã lưu Tranh Phả Đồ Ultra-HD (.png)!" else "⚠️ Không ghi được ảnh Tranh Phả Đồ.")
        }
        pendingSave = null
    }

    Column(Modifier.fillMaxSize()) {
        AppHeader(title = "Tranh Phả Đồ Ultra-HD", subtitle = tree.clanTitle, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            SectionCard(background = LvColors.creamLight) {
                Text("🖼️ ${tree.clanTitle}", fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 17.sp, color = LvColors.redDark)
                Spacer(Modifier.height(4.dp))
                Text("${tree.members.size} thành viên • ${GiaPhaHelpers.branchNames(tree.members).size} Chi/Nhánh • Kích thước ảnh ${bitmap.width} × ${bitmap.height} px", fontSize = 11.sp, color = LvColors.textSoft)
                Spacer(Modifier.height(4.dp))
                Text("Tranh được vẽ hoàn toàn trên máy theo tôn ti Đời × Chi, không cần mạng.", fontSize = 10.sp, color = LvColors.greenDark)
            }
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            ) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Tranh Phả Đồ",
                    modifier = Modifier.padding(4.dp)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                PrimaryButton("💾 Lưu .PNG Ultra-HD", modifier = Modifier.weight(1f)) {
                    pendingSave = bitmap
                    val stamp = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
                    saveLauncher.launch("Tranh-Pha-Do-UltraHD-$stamp.png")
                }
                OutlineButton("📤 Gửi ảnh", modifier = Modifier.weight(1f)) {
                    ExportUtils.sharePng(context, "Tranh-Pha-Do-${System.currentTimeMillis()}.png", bitmap, tree.clanTitle)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlineButton("🖨️ Xuất File PDF / In Khổ Lớn A3–A4", modifier = Modifier.fillMaxWidth()) {
                val baos = java.io.ByteArrayOutputStream()
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, baos)
                val base64 = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                val landscape = bitmap.width >= bitmap.height
                val html = """<!doctype html><html lang="vi"><head><meta charset="utf-8"><title>${escapeTitle(tree.clanTitle)} - Tranh Phả Đồ</title>
<style>
@page { size: ${if (landscape) "A3 landscape" else "A3 portrait"}; margin: 8mm; }
body { margin: 0; padding: 8px; background: #FDF8EC; font-family: "Noto Serif", Georgia, serif; text-align: center; }
img { display: block; width: 100%; max-height: 98vh; object-fit: contain; margin: 0 auto; border: 2px solid #991B1B; }
@media print { body { padding: 0; background: #fff; } img { border: none; } }
</style></head><body><img src="data:image/png;base64,$base64" alt="Tranh Phả Đồ" /></body></html>"""
                ExportUtils.printHtml(context, tree.clanTitle + " - Tranh Phả Đồ", html)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

private fun escapeTitle(text: String): String =
    text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

fun buildTreeBitmap(tree: FamilyTree): Bitmap {
    val members = tree.members
    val branches = GiaPhaHelpers.branchNames(members).ifEmpty { listOf("Thủy Tổ") }
    val allBranches = (listOf("Thủy Tổ") + branches).distinct()
    val maxGen = (members.maxOfOrNull { it.generation } ?: 1).coerceAtLeast(1)
    val cellW = 300
    val cellH = 190
    val marginX = 90
    val marginTop = 260
    val marginBottom = 180
    val width = (marginX * 2 + maxGen * cellW).coerceAtLeast(1400)
    val maxRows = branches.maxOfOrNull { b -> members.count { it.branchName == b || (b == "Thủy Tổ" && it.generation == 1) } } ?: 1
    val height = marginTop + maxRows.coerceAtLeast(1) * cellH + marginBottom

    val logicalW = width.coerceAtLeast(1200)
    val logicalH = height.coerceAtLeast(1400)
    val scale = BitmapBudget.fitScale(logicalW, logicalH)
    val bitmap = Bitmap.createBitmap(
        (logicalW * scale).toInt().coerceAtLeast(1),
        (logicalH * scale).toInt().coerceAtLeast(1),
        Bitmap.Config.ARGB_8888
    )
    val canvas = Canvas(bitmap)
    canvas.scale(bitmap.width / logicalW.toFloat(), bitmap.height / logicalH.toFloat())
    val w = logicalW.toFloat()
    val h = logicalH.toFloat()

    drawTreeBackground(canvas, w, h)

    // Tiêu đề
    drawTreeHeader(canvas, tree, w, maxGen)

    // Cột theo Đời
    drawGenerationHeaders(canvas, maxGen, marginX, cellW, marginTop)

    // Vị trí từng thành viên
    val positions = layoutTreePositions(members, marginX, cellW, marginTop, cellH)
    val byId = positions.associateBy { it.member.id }

    // Đường nối
    drawTreeConnections(canvas, positions, byId, cellW)

    // Vẽ thẻ thành viên
    drawMemberCards(canvas, positions, cellW)

    // Chân trang
    drawTreeFooter(canvas, w, h)
    return bitmap
}

private val treeRoman = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")

private data class TreePos(val member: Member, val x: Float, val y: Float)

private fun drawTreeBackground(canvas: Canvas, w: Float, h: Float) {
    val bgPaint = Paint().apply {
        shader = LinearGradient(
            0f, 0f, 0f, h,
            intArrayOf(0xFFFFFDF6.toInt(), 0xFFFDF7E7.toInt(), 0xFFF6EAD0.toInt()),
            null, Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRect(0f, 0f, w, h, bgPaint)

    // Hoa văn nền
    val patternPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = 0x1FB45309
    }
    val cx = w / 2f
    val cy = h / 2f
    for (r in listOf(180f, 300f, 440f, 600f)) canvas.drawCircle(cx, cy, r, patternPaint)
    for (i in 0 until 16) {
        val angle = i * Math.PI / 8
        canvas.drawLine(
            cx + Math.cos(angle).toFloat() * 100, cy + Math.sin(angle).toFloat() * 100,
            cx + Math.cos(angle).toFloat() * 620, cy + Math.sin(angle).toFloat() * 620, patternPaint
        )
    }

    val outerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 12f; color = 0xFF7F1D1D.toInt() }
    canvas.drawRect(28f, 28f, w - 28f, h - 28f, outerBorder)
    val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 4f; color = 0xFFD97706.toInt() }
    canvas.drawRect(46f, 46f, w - 46f, h - 46f, innerBorder)
}

private fun drawTreeHeader(canvas: Canvas, tree: FamilyTree, w: Float, maxGen: Int) {
    val headerPaint = Paint().apply {
        shader = LinearGradient(
            80f, 70f, w - 80f, 190f,
            intArrayOf(0xFF5C0808.toInt(), 0xFF8B1E1E.toInt(), 0xFF5C0808.toInt()),
            null, Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRoundRect(RectF(80f, 76f, w - 80f, 196f), 20f, 20f, headerPaint)
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textSize = 48f
        color = 0xFFFEF08A.toInt()
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText(tree.clanTitle.uppercase(), w / 2f, 148f, titlePaint)
    val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        textSize = 25f
        color = 0xFFFDE68A.toInt()
        textAlign = Paint.Align.CENTER
    }
    val sub = listOfNotNull(
        tree.ancestralHallLocation.takeIf { it.isNotBlank() }?.let { "Từ đường: $it" },
        tree.patriarchName.takeIf { it.isNotBlank() }?.let { "Người quản sổ: $it" }
    ).joinToString(" • ")
    canvas.drawText(
        sub.ifBlank { "Gia phả dòng họ – Tôn ti trưởng thứ, Đời I → Đời $maxGen" },
        w / 2f, 238f, subtitlePaint
    )
}

private fun drawGenerationHeaders(canvas: Canvas, maxGen: Int, marginX: Int, cellW: Int, marginTop: Int) {
    val genPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textSize = 24f
        color = 0xFF92400E.toInt()
        textAlign = Paint.Align.CENTER
    }
    for (g in 1..maxGen) {
        val x = marginX + (g - 1) * cellW + cellW / 2f
        canvas.drawText("ĐỜI ${treeRoman.getOrElse(g - 1) { g.toString() }}", x, marginTop - 22f, genPaint)
    }
}

private fun layoutTreePositions(
    members: List<Member>,
    marginX: Int,
    cellW: Int,
    marginTop: Int,
    cellH: Int,
): List<TreePos> {
    val positions = ArrayList<TreePos>()
    val rowCounter = HashMap<String, Int>()
    for (m in members.sortedWith(compareBy({ it.generation }, { it.birthYear ?: 9999 }, { it.birthOrder }))) {
        val branchKey = if (m.generation == 1) "Thủy Tổ" else m.branchName
        val row = rowCounter.getOrPut(branchKey) { 0 }
        rowCounter[branchKey] = row + 1
        val x = (marginX + (m.generation - 1) * cellW + 20).toFloat()
        val y = (marginTop + row * cellH).toFloat()
        positions.add(TreePos(m, x, y))
    }
    return positions
}

private fun drawTreeConnections(canvas: Canvas, positions: List<TreePos>, byId: Map<String, TreePos>, cellW: Int) {
    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = 0x99B45309.toInt()
    }
    for (pos in positions) {
        val parentId = pos.member.parentId
        val parent = parentId?.let { byId[it] }
        if (parent != null) {
            val startX = parent.x + cellW - 40
            val startY = parent.y + 76f
            val endX = pos.x + 40
            val endY = pos.y + 76f
            val midX = (startX + endX) / 2f
            val path = android.graphics.Path()
            path.moveTo(startX, startY)
            path.lineTo(midX, startY)
            path.lineTo(midX, endY)
            path.lineTo(endX, endY)
            canvas.drawPath(path, linePaint)
        }
        val spouse = pos.member.spouseOfId?.let { byId[it] }
        if (spouse != null) {
            val y = pos.y + 140f
            canvas.drawLine(spouse.x + cellW - 40, spouse.y + 130f, spouse.x + cellW - 40, y, linePaint)
            canvas.drawLine(spouse.x + cellW - 40, y, pos.x + cellW / 2f, y, linePaint)
        }
    }
}

private fun drawMemberCards(canvas: Canvas, positions: List<TreePos>, cellW: Int) {
    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        textSize = 22f
        color = 0xFF1C140D.toInt()
        textAlign = Paint.Align.CENTER
    }
    val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        textSize = 17f
        color = 0xFF5C4028.toInt()
        textAlign = Paint.Align.CENTER
    }
    for (pos in positions) {
        val m = pos.member
        val boxW = cellW - 56f
        val boxH = 140f
        val rect = RectF(pos.x, pos.y, pos.x + boxW, pos.y + boxH)
        val bg = when {
            m.gender == "nu" && m.isDeceased -> 0xFFFFE4E6.toInt()
            m.isDeceased -> 0xFFFFEDD5.toInt()
            m.gender == "nu" -> 0xFFFCE7F3.toInt()
            else -> 0xFFE0F2FE.toInt()
        }
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bg }
        canvas.drawRoundRect(rect, 16f, 16f, cardPaint)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = if (m.isDeceased) 0xFF991B1B.toInt() else 0xFF0F766E.toInt()
        }
        canvas.drawRoundRect(rect, 16f, 16f, borderPaint)
        val headerRect = RectF(pos.x, pos.y, pos.x + boxW, pos.y + 34f)
        val headerFill = if (m.isDeceased) 0xFF7F1D1D.toInt() else 0xFF0F766E.toInt()
        canvas.drawRoundRect(headerRect, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = headerFill })
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textSize = 15f
            color = 0xFFFEF08A.toInt()
            textAlign = Paint.Align.CENTER
        }
        val badgeText = buildString {
            append("Đời ${treeRoman.getOrElse(m.generation - 1) { m.generation.toString() }}")
            if (m.generation == 1) append(" • Thủy Tổ") else append(" • ${m.branchName}")
        }
        canvas.drawText(badgeText, pos.x + boxW / 2f, pos.y + 24f, badgePaint)
        val nameLines = wrapText(m.fullName, namePaint, boxW - 20f)
        canvas.drawText(nameLines.firstOrNull() ?: m.fullName, pos.x + boxW / 2f, pos.y + 64f, namePaint)
        val status = if (m.isDeceased) "Tiên nhân" else "Hiện tiền"
        canvas.drawText(status + (if (m.roleBadge != null) " • ${m.roleBadge}" else ""), pos.x + boxW / 2f, pos.y + 90f, smallPaint)
        val years = listOfNotNull(m.birthYear?.let { "Sinh $it" }, m.deathYear?.let { "Mất $it" }).joinToString(" – ")
        canvas.drawText(years.ifBlank { "Chưa rõ năm sinh" }, pos.x + boxW / 2f, pos.y + 114f, smallPaint)
        if (m.isDeceased && m.lunarDeathDay != null && m.lunarDeathMonth != null) {
            canvas.drawText("Giỗ ${m.lunarDeathDay}/${m.lunarDeathMonth} ÂL", pos.x + boxW / 2f, pos.y + 136f, smallPaint)
        }
    }
}

private fun drawTreeFooter(canvas: Canvas, w: Float, h: Float) {
    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        textSize = 24f
        color = 0xFF92400E.toInt()
        textAlign = Paint.Align.CENTER
    }
    canvas.drawText("✦ Uống nước nhớ nguồn – Con cháu đời đời ghi nhớ công đức Tổ tiên ✦", w / 2f, h - 80f, footerPaint)
}

private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
    val lines = ArrayList<String>()
    var remaining = text
    while (remaining.isNotEmpty()) {
        val count = paint.breakText(remaining, true, maxWidth, null)
        if (count <= 0) break
        lines.add(remaining.substring(0, count))
        remaining = remaining.substring(count)
    }
    return lines
}
