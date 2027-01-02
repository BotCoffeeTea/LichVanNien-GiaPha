package com.lichvannien.giapha.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object LvColors {
    val red = Color(0xFF991B1B)
    val redDark = Color(0xFF7F1D1D)
    val redDeep = Color(0xFF5C1111)
    val gold = Color(0xFFD97706)
    val amber = Color(0xFFF59E0B)
    val amberLight = Color(0xFFFBBF24)
    val brown = Color(0xFF92400E)
    val brownDark = Color(0xFF78350F)
    val brownSoft = Color(0xFFC28E3A)
    val cream = Color(0xFFFEF3C7)
    val creamLight = Color(0xFFFFFBEB)
    val paper = Color(0xFFFFFDF7)
    val paper2 = Color(0xFFFAF3E3)
    val paper3 = Color(0xFFFDF8EC)
    val borderGold = Color(0xFFF59E0B)
    val text = Color(0xFF1C140D)
    val textSoft = Color(0xFF5C4028)
    val teal = Color(0xFF0F766E)
    val tealDark = Color(0xFF0D7A6D)
    val green = Color(0xFF15803D)
    val greenDark = Color(0xFF166534)
    val blue = Color(0xFF1D4ED8)
    val blueDark = Color(0xFF27539B)
    val pink = Color(0xFFBE185D)
    val rose = Color(0xFF9D174D)
    val slate = Color(0xFF475569)
    val white = Color(0xFFFFFFFF)
}

val SerifFont = FontFamily.Serif
val SansFont = FontFamily.SansSerif

@Composable
fun LichVietTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            primary = LvColors.red,
            onPrimary = LvColors.creamLight,
            secondary = LvColors.gold,
            onSecondary = LvColors.text,
            background = LvColors.paper,
            onBackground = LvColors.text,
            surface = LvColors.paper,
            onSurface = LvColors.text,
            surfaceVariant = LvColors.cream,
            onSurfaceVariant = LvColors.textSoft,
            outline = LvColors.borderGold
        ),
        typography = MaterialTheme.typography.copy(
            titleLarge = MaterialTheme.typography.titleLarge.copy(fontFamily = SerifFont, fontWeight = FontWeight.Bold),
            titleMedium = MaterialTheme.typography.titleMedium.copy(fontFamily = SerifFont, fontWeight = FontWeight.Bold),
            titleSmall = MaterialTheme.typography.titleSmall.copy(fontFamily = SerifFont, fontWeight = FontWeight.Bold),
            bodyLarge = MaterialTheme.typography.bodyLarge.copy(fontFamily = SansFont),
            bodyMedium = MaterialTheme.typography.bodyMedium.copy(fontFamily = SansFont),
            bodySmall = MaterialTheme.typography.bodySmall.copy(fontFamily = SansFont),
            labelLarge = MaterialTheme.typography.labelLarge.copy(fontFamily = SansFont, fontWeight = FontWeight.Bold),
            labelMedium = MaterialTheme.typography.labelMedium.copy(fontFamily = SansFont, fontWeight = FontWeight.SemiBold),
            labelSmall = MaterialTheme.typography.labelSmall.copy(fontFamily = SansFont)
        ),
        content = content
    )
}

@Composable
fun PaperBackground(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(LvColors.paper, LvColors.paper2)))
    ) {
        content()
    }
}

@Composable
fun AppHeader(title: String, subtitle: String, onBack: (() -> Unit)? = null, action: (@Composable () -> Unit)? = null) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(LvColors.red, LvColors.redDark)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFEF3C7))
                        .clickable(role = Role.Button) { onBack() }
                        .semantics(mergeDescendants = true) { contentDescription = "Quay lại" }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("⬅", color = LvColors.redDark, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
                Spacer(Modifier.width(10.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, color = Color(0xFFFEF08A), fontFamily = SerifFont, fontWeight = FontWeight.Black, fontSize = 19.sp)
                if (subtitle.isNotEmpty()) {
                    Text(subtitle, color = Color(0xFFFDE68A), fontSize = 11.sp, maxLines = 2)
                }
            }
            if (action != null) action()
        }
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    borderColor: Color = LvColors.borderGold,
    background: Color = LvColors.paper,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(background)
            .border(1.5.dp, borderColor, RoundedCornerShape(14.dp))
            .padding(14.dp),
        content = content
    )
}

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) Brush.verticalGradient(listOf(LvColors.amberLight, LvColors.gold)) else Brush.verticalGradient(listOf(Color(0xFFE5D5B5), Color(0xFFD6C29B))))
            .clickable(enabled = enabled, role = Role.Button) { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = LvColors.text, fontWeight = FontWeight.Black, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun RedButton(text: String, modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (enabled) Brush.verticalGradient(listOf(LvColors.red, LvColors.redDark)) else Brush.verticalGradient(listOf(Color(0xFFB9A9A9), Color(0xFF9A8A8A))))
            .border(1.5.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
            .clickable(enabled = enabled, role = Role.Button) { onClick() }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = Color(0xFFFEF08A), fontWeight = FontWeight.Black, fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun OutlineButton(text: String, modifier: Modifier = Modifier, color: Color = LvColors.brown, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(LvColors.creamLight)
            .border(1.5.dp, LvColors.borderGold, RoundedCornerShape(9.dp))
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 11.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun PillChip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) LvColors.red else LvColors.creamLight)
            .border(1.5.dp, if (selected) LvColors.red else LvColors.borderGold, RoundedCornerShape(50))
            .clickable(role = Role.Tab) { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(text, color = if (selected) Color(0xFFFEF08A) else LvColors.brown, fontWeight = FontWeight.Bold, fontSize = 12.sp)
    }
}

@Composable
fun SubTabs(labels: List<String>, activeIndex: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        labels.forEachIndexed { idx, label ->
            val active = idx == activeIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) Brush.verticalGradient(listOf(LvColors.red, LvColors.redDark)) else Brush.verticalGradient(listOf(LvColors.paper, LvColors.cream)))
                    .border(1.5.dp, if (active) LvColors.amber else LvColors.borderGold, RoundedCornerShape(10.dp))
                    .clickable(role = Role.Tab) { onSelect(idx) }
                    .padding(vertical = 9.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    color = if (active) Color(0xFFFEF08A) else LvColors.brown,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
fun Badge(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(text, color = fg, fontWeight = FontWeight.Bold, fontSize = 10.sp)
    }
}

@Composable
fun FieldLabel(text: String) {
    Text(text, color = LvColors.brown, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
}

@Composable
fun EmptyState(title: String, description: String, buttonText: String? = null, onButton: (() -> Unit)? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("🪷", fontSize = 38.sp)
        Spacer(Modifier.height(8.dp))
        Text(title, fontFamily = SerifFont, fontWeight = FontWeight.Black, color = LvColors.redDark, fontSize = 17.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(description, color = LvColors.textSoft, fontSize = 12.sp, textAlign = TextAlign.Center)
        if (buttonText != null && onButton != null) {
            Spacer(Modifier.height(12.dp))
            PrimaryButton(buttonText, onClick = onButton)
        }
    }
}
