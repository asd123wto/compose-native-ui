package xyz.labmem.compose.nativeui.theme

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color

@Composable
private fun rememberNativeTypography(): Typography {
    // Naive UI 依赖浏览器/系统字体栈，不内置 CJK 字体。
    // Compose 侧保持同样策略，避免主包和安装包被完整字体显著撑大。
    return remember { Typography() }
}

private val DefaultResolvedConfig = resolveNativeConfig(
    palette = LightPalette,
    metrics = DefaultMetrics,
    motion = DefaultMotion,
    themeOverrides = NativeThemeOverrides(),
    componentDefaults = NativeComponentDefaults(),
    locale = NativeLocale.zhCN(),
    codeHighlighter = null,
)

// Theme values change together, but not every descendant reads every value. Dynamic
// locals let Compose invalidate only the consumers of each value during a theme switch.
private val LocalNativeResolvedConfig = compositionLocalOf { DefaultResolvedConfig }
private val LocalNativePalette = compositionLocalOf { LightPalette }
private val LocalNativeMetrics = compositionLocalOf { DefaultMetrics }
private val LocalNativeMotion = compositionLocalOf { DefaultMotion }
private val LocalNativeSemantic = compositionLocalOf { buildSemanticTokens(LightPalette) }
private val LocalNativeComponentDefaults = compositionLocalOf { NativeComponentDefaults() }
private val LocalNativeLocale = compositionLocalOf { NativeLocale.zhCN() }
private val LocalNativeThemeChange = compositionLocalOf { false }

@Composable
private fun ProvideNativeTheme(
    resolved: NativeResolvedConfig,
    content: @Composable () -> Unit,
) {
    var lastPalette by remember { mutableStateOf<NativePalette?>(null) }
    val paletteChanged = lastPalette != null && lastPalette != resolved.palette
    SideEffect { lastPalette = resolved.palette }
    val typography = rememberNativeTypography()
    val materialScheme = remember(resolved.palette) {
        if (resolved.palette.isDark) {
            darkColorScheme(
                primary = resolved.palette.primary,
                background = resolved.palette.body,
                surface = resolved.palette.card,
                onBackground = resolved.palette.text,
                onSurface = resolved.palette.text,
            )
        } else {
            lightColorScheme(
                primary = resolved.palette.primary,
                background = resolved.palette.body,
                surface = resolved.palette.card,
                onBackground = resolved.palette.text,
                onSurface = resolved.palette.text,
            )
        }
    }

    CompositionLocalProvider(
        LocalNativeResolvedConfig provides resolved,
        LocalNativePalette provides resolved.palette,
        LocalNativeMetrics provides resolved.metrics,
        LocalNativeMotion provides resolved.motion,
        LocalNativeSemantic provides resolved.semantic,
        LocalNativeComponentDefaults provides resolved.componentDefaults,
        LocalNativeLocale provides resolved.locale,
        LocalNativeThemeChange provides paletteChanged,
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = typography,
            content = content,
        )
    }
}

@Composable
fun NativeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    config: NativeConfig = NativeConfig(),
    content: @Composable () -> Unit,
) {
    val resolved = remember(darkTheme, config) {
        resolveNativeConfig(
            palette = config.palette ?: if (darkTheme) DarkPalette else LightPalette,
            metrics = config.metrics ?: DefaultMetrics,
            motion = config.motion ?: DefaultMotion,
            themeOverrides = config.themeOverrides ?: NativeThemeOverrides(),
            componentDefaults = config.componentDefaults ?: NativeComponentDefaults(),
            locale = config.locale ?: NativeLocale.zhCN(),
            codeHighlighter = config.codeHighlighter,
        )
    }
    ProvideNativeTheme(resolved = resolved, content = content)
}

@Composable
fun NativeConfigProvider(
    config: NativeConfig,
    content: @Composable () -> Unit,
) {
    val parent = LocalNativeResolvedConfig.current
    val resolved = remember(parent, config) { parent.merge(config) }
    ProvideNativeTheme(resolved = resolved, content = content)
}

/**
 * @author ltty
 */
object NativeThemeDefaults {
    /** True only in the composition that applies a new palette. */
    val isThemeChange: Boolean
        @Composable
        @ReadOnlyComposable
        get() = LocalNativeThemeChange.current
    val config: NativeResolvedConfig
        @Composable
        @ReadOnlyComposable
        get() = LocalNativeResolvedConfig.current

    val palette: NativePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalNativePalette.current

    val metrics: NativeMetrics
        @Composable
        @ReadOnlyComposable
        get() = LocalNativeMetrics.current

    val motion: NativeMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalNativeMotion.current

    val semantic: NativeSemanticTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalNativeSemantic.current

    val componentDefaults: NativeComponentDefaults
        @Composable
        @ReadOnlyComposable
        get() = LocalNativeComponentDefaults.current

    val locale: NativeLocale
        @Composable
        @ReadOnlyComposable
        get() = LocalNativeLocale.current
}

@Composable
internal fun nativeThemeColorAnimationSpec(
    durationMillis: Int,
    easing: Easing,
): FiniteAnimationSpec<Color> = if (NativeThemeDefaults.isThemeChange) {
    snap()
} else {
    tween(durationMillis = durationMillis, easing = easing)
}
