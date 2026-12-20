package calculator.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import calculator.domain.ThemeMode

data class LordColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val displayBackground: Color,
    val keyDigit: Color,
    val keyFunction: Color,
    val keyOperator: Color,
    val keyAccent: Color,
    val onKeyAccent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val accent: Color,
    val error: Color
)

val DarkLordColors = LordColors(
    isDark = true,
    background = Color(0xFF0A0A0C),
    surface = Color(0xFF121216),
    displayBackground = Color(0xFF0E0E12),
    keyDigit = Color(0xFF1A1A20),
    keyFunction = Color(0xFF15151B),
    keyOperator = Color(0xFF22222A),
    keyAccent = Color(0xFFD4B26A),
    onKeyAccent = Color(0xFF14110A),
    textPrimary = Color(0xFFEDEDF2),
    textSecondary = Color(0xFF8A8A96),
    border = Color(0x26FFFFFF),
    accent = Color(0xFFD4B26A),
    error = Color(0xFFFF6B6B)
)

val LightLordColors = LordColors(
    isDark = false,
    background = Color(0xFFF4F3EF),
    surface = Color(0xFFFFFFFF),
    displayBackground = Color(0xFFFFFFFF),
    keyDigit = Color(0xFFFFFFFF),
    keyFunction = Color(0xFFEAE8E2),
    keyOperator = Color(0xFFE2DFD6),
    keyAccent = Color(0xFF9A7A2E),
    onKeyAccent = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF111114),
    textSecondary = Color(0xFF6B6B75),
    border = Color(0x1F000000),
    accent = Color(0xFF9A7A2E),
    error = Color(0xFFC62828)
)

val LocalLordColors = staticCompositionLocalOf { DarkLordColors }

object LordTheme {
    val colors: LordColors
        @Composable get() = LocalLordColors.current
}

@Composable
fun LordCalculatorTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val colors = if (dark) DarkLordColors else LightLordColors
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val scheme = base.copy(
        primary = colors.accent,
        onPrimary = colors.onKeyAccent,
        background = colors.background,
        onBackground = colors.textPrimary,
        surface = colors.surface,
        onSurface = colors.textPrimary,
        error = colors.error,
        surfaceVariant = colors.keyFunction,
        onSurfaceVariant = colors.textSecondary,
        outline = colors.border
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(LocalLordColors provides colors) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
