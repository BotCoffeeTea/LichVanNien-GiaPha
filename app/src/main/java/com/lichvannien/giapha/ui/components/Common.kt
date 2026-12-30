package com.lichvannien.giapha.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.lichvannien.giapha.data.model.Gender
import com.lichvannien.giapha.ui.theme.AntiquePaper
import com.lichvannien.giapha.ui.theme.CinnabarRed
import com.lichvannien.giapha.ui.theme.DarkOutline
import com.lichvannien.giapha.ui.theme.DarkSecondaryText
import com.lichvannien.giapha.ui.theme.DarkSurface
import com.lichvannien.giapha.ui.theme.DarkTopRed
import com.lichvannien.giapha.ui.theme.DeepNavy
import com.lichvannien.giapha.ui.theme.LightPaper
import com.lichvannien.giapha.ui.theme.LocalDarkTheme
import com.lichvannien.giapha.ui.theme.MutedText
import com.lichvannien.giapha.ui.theme.NavyBlue
import com.lichvannien.giapha.ui.theme.findActivity
import kotlin.math.cos
import kotlin.math.sin

/** Header variants defined in design/04_COLOR_TOKENS.md (topBar tokens). */
enum class HeritageTopBarStyle { Navy, Red, Paper }

@Composable
fun LichTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {},
    style: HeritageTopBarStyle = HeritageTopBarStyle.Navy,
    emblem: Boolean = false,
) {
    val dark = LocalDarkTheme.current
    val container = when (style) {
        HeritageTopBarStyle.Navy -> if (dark) DeepNavy else NavyBlue
        HeritageTopBarStyle.Red -> if (dark) DarkTopRed else CinnabarRed
        HeritageTopBarStyle.Paper -> if (dark) DarkSurface else LightPaper
    }
    val content = if (style == HeritageTopBarStyle.Paper && !dark) DeepNavy else LightPaper
    val subtitleColor = when {
        style != HeritageTopBarStyle.Paper -> if (dark) DarkSecondaryText else AntiquePaper
        dark -> DarkSecondaryText
        else -> MutedText
    }
    val borderColor = if (dark) DarkOutline else AntiquePaper

    val view = LocalView.current
    SideEffect {
        if (!view.isInEditMode) {
            val activity = view.context.findActivity() ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = style == HeritageTopBarStyle.Paper && !dark
        }
    }

    Surface(color = container, contentColor = content) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .heightIn(min = 60.dp)
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Outlined.ArrowBack, contentDescription = "Quay lại")
                    }
                } else {
                    Spacer(Modifier.width(10.dp))
                }
                if (emblem) {
                    HeritageSeal(size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                }
                Column(
                    modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = subtitleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) { actions() }
                Spacer(Modifier.width(4.dp))
            }
            HorizontalDivider(thickness = 2.dp, color = borderColor.copy(alpha = 0.75f))
        }
    }
}

/** Red seal with an eight-petal lotus-star motif (brand emblem used in headers). */
@Composable
fun HeritageSeal(
    size: Dp,
    modifier: Modifier = Modifier,
    background: Color = CinnabarRed,
    foreground: Color = LightPaper,
) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        drawRoundRect(
            color = background,
            cornerRadius = CornerRadius(s * 0.24f, s * 0.24f),
        )
        drawCircle(
            color = foreground.copy(alpha = 0.55f),
            radius = s * 0.32f,
            style = Stroke(width = s * 0.045f),
        )
        val outer = s * 0.22f
        val path = Path()
        for (i in 0 until 16) {
            val radius = if (i % 2 == 0) outer else outer * 0.42f
            val angle = Math.toRadians(i * 22.5 - 90.0)
            val x = center.x + (radius * cos(angle)).toFloat()
            val y = center.y + (radius * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, color = foreground)
    }
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = color,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
fun Pill(
    text: String,
    color: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.14f),
        contentColor = color,
        shape = RoundedCornerShape(50),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun EmptyState(
    title: String,
    body: String,
    icon: ImageVector = Icons.Outlined.SearchOff,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.padding(14.dp).size(28.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(4.dp))
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}

@Composable
fun LoadingState(label: String = "Đang tải…", modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        CircularProgressIndicator(strokeWidth = 2.dp)
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ErrorState(message: String, onRetry: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
        if (onRetry != null) {
            Button(onClick = onRetry) { Text("Thử lại") }
        }
    }
}

@Composable
fun ScreenWidth(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp)) { content() }
    }
}

@Composable
fun MemberAvatar(
    initials: String,
    gender: Gender,
    size: Int = 42,
    modifier: Modifier = Modifier,
) {
    val color = when (gender) {
        Gender.MALE -> MaterialTheme.colorScheme.secondary
        Gender.FEMALE -> MaterialTheme.colorScheme.primary
        Gender.OTHER -> MaterialTheme.colorScheme.tertiary
    }
    Surface(
        modifier = modifier
            .size(size.dp)
            .semantics {
                role = Role.Image
                contentDescription = "Ảnh đại diện chữ cái $initials"
            },
        shape = CircleShape,
        color = color.copy(alpha = 0.16f),
        contentColor = color,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = initials,
                fontSize = (size / 3).sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 88.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
    }
}
