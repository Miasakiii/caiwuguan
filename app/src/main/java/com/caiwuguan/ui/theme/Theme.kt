package com.caiwuguan.ui.theme

import android.app.Activity
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

// ============================================================
// 财务官 — Apple-inspired Theme
// ============================================================

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    error = Error,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = Background,
    onBackground = OnBackground,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    outline = Outline,
    outlineVariant = OutlineVariant,
    // 弹窗、日期选择器、菜单等 Material3 组件用的是 surfaceContainer* 色阶；
    // 不定义的话会落回默认的紫灰色阶，和这套中性灰不搭。
    surfaceDim = Hairline,
    surfaceBright = CanvasWhite,
    surfaceContainerLowest = CanvasWhite,
    surfaceContainerLow = Color(0xFFF7F7FA),
    surfaceContainer = CanvasParchment,
    surfaceContainerHigh = Color(0xFFECECEF),
    surfaceContainerHighest = Hairline,
    // 不要按主色给高层级表面染色，保持中性灰
    surfaceTint = Color.Transparent,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceDim = SurfaceBlack,
    surfaceBright = Color(0xFF3A3A3C),
    surfaceContainerLowest = SurfaceBlack,
    surfaceContainerLow = Color(0xFF141416),
    surfaceContainer = SurfaceTileDark1,
    surfaceContainerHigh = Color(0xFF26262A),
    surfaceContainerHighest = Color(0xFF303034),
    surfaceTint = Color.Transparent,
)

// ============================================================
// Spacing Tokens —— 8px 基础节奏（Apple 的间距语法）
// ============================================================
object AppSpacing {
    val xxs: Dp = 4.dp
    val xs:  Dp = 8.dp
    val sm:  Dp = 12.dp
    val md:  Dp = 16.dp     // Apple 用 17，Android 用 16 更合拍
    val lg:  Dp = 24.dp
    val xl:  Dp = 32.dp
    val xxl: Dp = 48.dp
    val section: Dp = 64.dp // 区块上下 padding（移动端相对 Apple 的 80 收紧）
}

// CompositionLocal 让 spacing 可被 Composable 拿到
val LocalAppSpacing = staticCompositionLocalOf { AppSpacing }

// ============================================================
// Theme Composable
// ============================================================
@Composable
fun CaiwuguanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = generateSequence(view.context) { (it as? ContextWrapper)?.baseContext }
                .filterIsInstance<Activity>()
                .firstOrNull()
            if (activity != null) {
                val window = activity.window
                val insetsController = WindowCompat.getInsetsController(window, view)
                // 状态栏与导航栏透明沉浸，图标随深浅色自适应
                @Suppress("DEPRECATION")
                window.statusBarColor = Color.Transparent.toArgb()
                insetsController.isAppearanceLightStatusBars = !darkTheme
                @Suppress("DEPRECATION")
                window.navigationBarColor = Color.Transparent.toArgb()
                insetsController.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppleShapes,
        content = content
    )
}
