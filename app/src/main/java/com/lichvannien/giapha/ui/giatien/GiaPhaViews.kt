package com.lichvannien.giapha.ui.giatien

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.giapha.data.FamilyTree
import com.lichvannien.giapha.data.GiaPhaHelpers
import com.lichvannien.giapha.data.LunarCalendar
import com.lichvannien.giapha.data.Member
import com.lichvannien.giapha.ui.Badge
import com.lichvannien.giapha.ui.LvColors
import com.lichvannien.giapha.ui.OutlineButton
import com.lichvannien.giapha.ui.SerifFont
import java.util.Calendar

fun decodeAvatar(dataUrl: String?): ImageBitmap? {
    if (dataUrl.isNullOrBlank()) return null
    return try {
        val base64 = dataUrl.substringAfter(",", dataUrl)
        val bytes = Base64.decode(base64, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    } catch (e: Exception) {
        null
    }
}

@Composable
fun MemberCard(
    member: Member,
    tree: FamilyTree,
    viewer: Member?,
    region: String,
    onOpenDetail: () -> Unit,
    onAddSpouse: () -> Unit,
    onAddChild: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenPrayer: () -> Unit,
    onAddAncestor: () -> Unit
) {
    val isRoot = member.generation == 1 && member.parentId == null && member.spouseOfId == null
    val headerColors = when {
        viewer?.id == member.id -> listOf(Color(0xFF92400E), Color(0xFFD97706), Color(0xFFB45309))
        member.isDeceased && member.gender == "nu" -> listOf(Color(0xFF9D174D), Color(0xFFBE185D))
        member.isDeceased -> listOf(Color(0xFF991B1B), Color(0xFF1E3A8A))
        member.gender == "nu" -> listOf(Color(0xFFBE185D), Color(0xFFDB2777))
        else -> listOf(Color(0xFF27539B), Color(0xFF1D4ED8))
    }
    val kin = if (viewer != null && viewer.id != member.id) GiaPhaHelpers.kinship(viewer, member, tree.members, region) else null
    val age = GiaPhaHelpers.ageText(member.birthYear, member.deathYear, Calendar.getInstance().get(Calendar.YEAR))
    val avatar = remember(member.avatarDataUrl) { decodeAvatar(member.avatarDataUrl) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(LvColors.paper)
            .border(1.5.dp, LvColors.borderGold, RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(headerColors))
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(if (member.isDeceased) "🪷" else "👤", fontSize = 14.sp)
            Spacer(Modifier.width(6.dp))
            Text(
                "Đời ${"I".repeat(member.generation.coerceAtMost(3))}${if (member.generation > 3) " (${member.generation})" else ""} • ${if (member.generation == 1) "Thủy Tổ" else member.branchName}",
                color = Color(0xFFFEF08A), fontSize = 10.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.weight(1f))
            if (viewer?.id == member.id) Text("Gia chủ (Tôi)", color = Color(0xFFFEF08A), fontSize = 10.sp, fontWeight = FontWeight.Black)
        }
        Row(Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(if (member.isDeceased) RoundedCornerShape(10.dp) else CircleShape)
                    .background(if (member.isDeceased) LvColors.cream else Color(0xFFE0F2FE))
                    .border(2.dp, if (member.isDeceased) LvColors.amber else LvColors.teal, if (member.isDeceased) RoundedCornerShape(10.dp) else CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (avatar != null) {
                    Image(bitmap = avatar, contentDescription = "Ảnh đại diện của ${member.fullName}", modifier = Modifier.size(66.dp))
                } else {
                    val initials = member.fullName.trim().split(" ").filter { it.isNotBlank() }.takeLast(2).joinToString("") { it.first().uppercase() }
                    Text(initials.ifBlank { "?" }, fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 20.sp, color = if (member.isDeceased) LvColors.redDark else LvColors.teal)
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(member.fullName, fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 15.sp, color = LvColors.redDark)
                val years = listOfNotNull(member.birthYear?.let { "Sinh $it" }, member.deathYear?.let { "Mất $it" }).joinToString(" • ")
                if (years.isNotBlank()) Text("$years${if (age.isNotBlank()) " • $age" else ""}", fontSize = 10.sp, color = LvColors.textSoft)
                if (member.isDeceased && member.lunarDeathDay != null && member.lunarDeathMonth != null) {
                    Text("Giỗ: ${member.lunarDeathDay}/${member.lunarDeathMonth} ÂL", fontSize = 11.sp, color = LvColors.red, fontWeight = FontWeight.Bold)
                }
                if (member.roleBadge != null) Text("Danh hiệu: ${member.roleBadge}", fontSize = 10.sp, color = LvColors.brown)
                if (member.huyName != null) Text("Húy: ${member.huyName}", fontSize = 10.sp, color = LvColors.textSoft)
                if (kin != null) Text("Gọi: ${kin.callOther} • Xưng: ${kin.selfCall}", fontSize = 10.sp, color = LvColors.tealDark, fontWeight = FontWeight.Bold)
                if (!member.residence.isNullOrBlank()) Text("Nơi ở: ${member.residence}", fontSize = 10.sp, color = LvColors.textSoft)
            }
        }
        Column(Modifier.padding(start = 10.dp, end = 10.dp, bottom = 10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                OutlineButton("Hồ sơ", modifier = Modifier.weight(1f)) { onOpenDetail() }
                if (member.spouseOfId == null) {
                    OutlineButton("＋ Vợ/Chồng", modifier = Modifier.weight(1f)) { onAddSpouse() }
                    OutlineButton("＋ Con", modifier = Modifier.weight(1f)) { onAddChild() }
                }
            }
            Spacer(Modifier.height(5.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                if (member.isDeceased && member.lunarDeathDay != null && member.lunarDeathMonth != null) {
                    OutlineButton("🙏 Văn khấn", modifier = Modifier.weight(1f)) { onOpenPrayer() }
                }
                if (isRoot) {
                    OutlineButton("＋ Tổ Tiên Đời Trên", modifier = Modifier.weight(1f)) { onAddAncestor() }
                }
                OutlineButton("✏️ Sửa", modifier = Modifier.weight(1f)) { onEdit() }
                OutlineButton("🗑️ Xóa", modifier = Modifier.weight(1f), color = LvColors.red) { onDelete() }
            }
        }
    }
}

@Composable
fun TreeMapView(
    tree: FamilyTree,
    onOpenMember: (String) -> Unit
) {
    val members = tree.members
    if (members.isEmpty()) return
    var zoom by remember { mutableFloatStateOf(1f) }
    val branches = GiaPhaHelpers.branchNames(members).ifEmpty { listOf("Thủy Tổ") }
    val allBranches = (listOf("Thủy Tổ") + branches).distinct()
    val maxGen = members.maxOfOrNull { it.generation } ?: 1
    val baseCellW = 250f
    val baseCellH = 160f
    val marginX = 50f
    val marginTop = 70f
    val width = marginX * 2 + maxGen * baseCellW
    val maxRows = allBranches.maxOfOrNull { b -> members.count { it.branchName == b || (b == "Thủy Tổ" && it.generation == 1) } } ?: 1
    val height = marginTop + maxRows.coerceAtLeast(1) * baseCellH + 60f
    val density = LocalDensity.current
    val scaledW = width * zoom
    val scaledH = height * zoom

    data class Node(val member: Member, val x: Float, val y: Float, val w: Float, val h: Float)
    val nodes = remember(tree.members.size, tree.members.joinToString { it.id + it.fullName + it.generation + it.branchName }, zoom) {
        val list = ArrayList<Node>()
        val rowCounter = HashMap<String, Int>()
        for (m in members.sortedWith(compareBy({ it.generation }, { it.birthYear ?: 9999 }, { it.birthOrder }))) {
            val branchKey = if (m.generation == 1) "Thủy Tổ" else m.branchName
            val row = rowCounter.getOrPut(branchKey) { 0 }
            rowCounter[branchKey] = row + 1
            val x = (marginX + (m.generation - 1) * baseCellW + 10) * zoom
            val y = (marginTop + row * baseCellH) * zoom
            list.add(Node(m, x, y, (baseCellW - 36) * zoom, 112f * zoom))
        }
        list
    }
    val byId = nodes.associateBy { it.member.id }

    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Toàn cảnh sơ đồ phả hệ", fontSize = 11.sp, color = LvColors.brown, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            OutlineButton("−") { zoom = (zoom - 0.2f).coerceAtLeast(0.6f) }
            Spacer(Modifier.width(4.dp))
            OutlineButton("＋") { zoom = (zoom + 0.2f).coerceAtMost(2.0f) }
            Spacer(Modifier.width(4.dp))
            OutlineButton("100%") { zoom = 1f }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
                .horizontalScroll(rememberScrollState())
                .verticalScroll(rememberScrollState())
        ) {
            Canvas(
                modifier = Modifier
                    .size(with(density) { scaledW.toDp() }, with(density) { scaledH.toDp() })
                    .background(LvColors.paper3)
                    .pointerInput(nodes) {
                        detectTapGestures { offset ->
                            val hit = nodes.firstOrNull { n ->
                                offset.x >= n.x && offset.x <= n.x + n.w && offset.y >= n.y && offset.y <= n.y + n.h
                            }
                            if (hit != null) onOpenMember(hit.member.id)
                        }
                    }
            ) {
                val paint = Paint().apply { isAntiAlias = true }
                // generation headers
                paint.textSize = 20f * zoom
                paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                paint.color = 0xFF92400E.toInt()
                paint.textAlign = Paint.Align.CENTER
                val roman = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")
                for (g in 1..maxGen) {
                    val x = (marginX + (g - 1) * baseCellW + baseCellW / 2f) * zoom
                    drawContext.canvas.nativeCanvas.drawText("ĐỜI ${roman.getOrElse(g - 1) { g.toString() }}", x, 34f * zoom, paint)
                }
                // connectors
                val lineColor = Color(0x99B45309)
                for (n in nodes) {
                    n.member.parentId?.let { pid ->
                        byId[pid]?.let { p ->
                            val sx = p.x + p.w
                            val sy = p.y + p.h / 2f
                            val ex = n.x
                            val ey = n.y + n.h / 2f
                            val midX = (sx + ex) / 2f
                            val path = Path().apply {
                                moveTo(sx, sy)
                                lineTo(midX, sy)
                                lineTo(midX, ey)
                                lineTo(ex, ey)
                            }
                            drawPath(path, lineColor, style = Stroke(width = 2.5f * zoom))
                        }
                    }
                }
                // nodes
                for (n in nodes) {
                    val m = n.member
                    val fill = when {
                        m.isDeceased && m.gender == "nu" -> Color(0xFFFFE4E6)
                        m.isDeceased -> Color(0xFFFFEDD5)
                        m.gender == "nu" -> Color(0xFFFCE7F3)
                        else -> Color(0xFFE0F2FE)
                    }
                    drawRoundRect(color = fill, topLeft = Offset(n.x, n.y), size = Size(n.w, n.h), cornerRadius = CornerRadius(12f * zoom, 12f * zoom))
                    drawRoundRect(
                        color = if (m.isDeceased) Color(0xFF991B1B) else Color(0xFF0F766E),
                        topLeft = Offset(n.x, n.y), size = Size(n.w, n.h),
                        cornerRadius = CornerRadius(12f * zoom, 12f * zoom),
                        style = Stroke(width = 2.4f * zoom)
                    )
                    paint.textAlign = Paint.Align.CENTER
                    paint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                    paint.textSize = 17f * zoom
                    paint.color = 0xFF7F1D1D.toInt()
                    drawContext.canvas.nativeCanvas.drawText(
                        m.fullName.take(20), n.x + n.w / 2f, n.y + 34f * zoom, paint
                    )
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    paint.textSize = 13f * zoom
                    paint.color = 0xFF5C4028.toInt()
                    val sub = buildString {
                        append(if (m.isDeceased) "Tiên nhân" else "Hiện tiền")
                        if (m.birthYear != null) append(" • ${m.birthYear}")
                        if (m.deathYear != null) append("–${m.deathYear}")
                    }
                    drawContext.canvas.nativeCanvas.drawText(sub, n.x + n.w / 2f, n.y + 60f * zoom, paint)
                    if (m.lunarDeathDay != null && m.lunarDeathMonth != null) {
                        drawContext.canvas.nativeCanvas.drawText(
                            "Giỗ ${m.lunarDeathDay}/${m.lunarDeathMonth} ÂL",
                            n.x + n.w / 2f, n.y + 84f * zoom, paint
                        )
                    }
                }
            }
        }
        Text("Bấm vào một ô để mở hồ sơ thành viên. Dùng nút − / ＋ để thu phóng sơ đồ.", fontSize = 10.sp, color = LvColors.textSoft, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
    }
}

@Composable
fun ByGenView(tree: FamilyTree, onOpenMember: (String) -> Unit) {
    val maxGen = tree.members.maxOfOrNull { it.generation } ?: 0
    if (maxGen == 0) return
    val roman = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (gen in 1..maxGen) {
                val members = tree.members.filter { it.generation == gen }.sortedWith { a, b -> GiaPhaHelpers.compareMemberOrder(a, b) }
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(LvColors.creamLight)
                        .border(1.dp, LvColors.borderGold, RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        "ĐỜI ${roman.getOrElse(gen - 1) { gen.toString() }} (${members.size})",
                        fontFamily = SerifFont, fontWeight = FontWeight.Black, color = LvColors.redDark, fontSize = 13.sp
                    )
                    Spacer(Modifier.height(6.dp))
                    members.forEach { m ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(LvColors.paper)
                                .border(1.dp, if (m.isDeceased) LvColors.red else LvColors.teal, RoundedCornerShape(9.dp))
                                .clickable { onOpenMember(m.id) }
                                .padding(8.dp)
                        ) {
                            Text(m.fullName, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = LvColors.text)
                            Text(
                                "${if (m.isDeceased) "Tiên nhân" else "Hiện tiền"} • ${m.branchName}" +
                                    (m.birthYear?.let { " • ${it}" } ?: ""),
                                fontSize = 10.sp, color = LvColors.textSoft
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DirectoryView(tree: FamilyTree, onOpenMember: (String) -> Unit) {
    val context = LocalContext.current
    val members = tree.members.sortedWith(compareBy({ it.generation }, { it.birthYear ?: 9999 }, { it.birthOrder }))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        members.forEach { m ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(LvColors.paper)
                    .border(1.dp, LvColors.borderGold, RoundedCornerShape(10.dp))
                    .clickable { onOpenMember(m.id) }
                    .padding(9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(if (m.isDeceased) LvColors.cream else Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        m.fullName.trim().split(" ").lastOrNull()?.take(1)?.uppercase() ?: "?",
                        fontWeight = FontWeight.Black, color = if (m.isDeceased) LvColors.redDark else LvColors.teal, fontSize = 15.sp
                    )
                }
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(m.fullName, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = LvColors.text)
                    val info = buildString {
                        append("Đời ${m.generation} • ${m.branchName}")
                        if (m.birthYear != null) append(" • Sinh ${m.birthYear}")
                        if (m.deathYear != null) append(" • Mất ${m.deathYear}")
                    }
                    Text(info, fontSize = 10.sp, color = LvColors.textSoft)
                    if (!m.phone.isNullOrBlank()) Text("📞 ${m.phone}", fontSize = 10.sp, color = LvColors.tealDark)
                    else if (!m.residence.isNullOrBlank()) Text("🏠 ${m.residence}", fontSize = 10.sp, color = LvColors.textSoft)
                }
                if (!m.phone.isNullOrBlank()) {
                    OutlineButton("Gọi") {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${m.phone}"))
                        runCatching { context.startActivity(intent) }
                    }
                }
            }
        }
    }
}
