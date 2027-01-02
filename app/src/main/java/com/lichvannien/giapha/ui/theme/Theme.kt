package com.lichvannien.giapha.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.lichvannien.giapha.data.model.ThemeMode

val LocalDarkTheme = staticCompositionLocalOf { false }

private val LightColors = lightColorScheme(
    primary = CinnabarRed,
    onPrimary = LightPaper,
    primaryContainer = Color(0xFFF1D6D2),
    onPrimaryContainer = DeepRed,
    secondary = NavyBlue,
    onSecondary = LightPaper,
    secondaryContainer = Color(0xFFD5DCE6),
    onSecondaryContainer = DeepNavy,
    tertiary = InkBrown,
    onTertiary = LightPaper,
    tertiaryContainer = Color(0xFFE4D4B2),
    onTertiaryContainer = Color(0xFF3E2A10),
    background = HeritagePaper,
    onBackground = DeepNavy,
    surface = RicePaper,
    onSurface = DeepNavy,
    surfaceVariant = LightPaper,
    onSurfaceVariant = MutedText,
    outline = Divider,
    outlineVariant = Color(0x8CD3B887),
    error = CinnabarRed,
    onError = LightPaper,
    errorContainer = Color(0xFFF1D6D2),
    onErrorContainer = DeepRed,
    scrim = Color(0x73102239),
    surfaceTint = Color.Transparent,
)

private val DarkColors = darkColorScheme(
    primary = DarkCinnabar,
    onPrimary = DarkBackground,
    primaryContainer = Color(0xFF5A2A24),
    onPrimaryContainer = Color(0xFFFBD9D2),
    secondary = DarkNavyAccent,
    onSecondary = Color(0xFF101820),
    secondaryContainer = Color(0xFF26384D),
    onSecondaryContainer = Color(0xFFD6E3F5),
    tertiary = Color(0xFFC9A77A),
    onTertiary = Color(0xFF2A1C0C),
    tertiaryContainer = Color(0xFF4A3820),
    onTertiaryContainer = Color(0xFFF6E3BF),
    background = DarkBackground,
    onBackground = DarkPrimaryText,
    surface = DarkSurface,
    onSurface = DarkPrimaryText,
    surfaceVariant = DarkPaper,
    onSurfaceVariant = DarkSecondaryText,
    outline = DarkOutline,
    outlineVariant = DarkDivider,
    error = DarkError,
    onError = Color(0xFF2A0E0B),
    errorContainer = Color(0xFF5C231D),
    onErrorContainer = Color(0xFFFFDAD4),
    scrim = Color(0x8C171A1D),
    surfaceTint = Color.Transparent,
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun LichGiaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context.findActivity() ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(activity.window, view)
            // Headers are navy or cinnabar, so status bar content stays light.
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

internal fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}
