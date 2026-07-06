package xyz.labmem.compose.nativeui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*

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

private val LocalNativeResolvedConfig = staticCompositionLocalOf { DefaultResolvedConfig }
private val LocalNativePalette = staticCompositionLocalOf { LightPalette }
private val LocalNativeMetrics = staticCompositionLocalOf { DefaultMetrics }
private val LocalNativeMotion = staticCompositionLocalOf { DefaultMotion }
private val LocalNativeSemantic = staticCompositionLocalOf { buildSemanticTokens(LightPalette) }
private val LocalNativeComponentDefaults = staticCompositionLocalOf { NativeComponentDefaults() }
private val LocalNativeLocale = staticCompositionLocalOf { NativeLocale.zhCN() }

@Composable
private fun ProvideNativeTheme(
    resolved: NativeResolvedConfig,
    content: @Composable () -> Unit,
) {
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
