package xyz.labmem.nativeui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.nativeui_main_regular

@Composable
private fun rememberNativeTypography(): Typography {
    val nativeMainFont = Font(Res.font.nativeui_main_regular, weight = FontWeight.Normal)
    return remember(nativeMainFont) {
        val nativeMainFontFamily = FontFamily(nativeMainFont)
        val base = Typography()
        Typography(
            displayLarge = base.displayLarge.copy(fontFamily = nativeMainFontFamily),
            displayMedium = base.displayMedium.copy(fontFamily = nativeMainFontFamily),
            displaySmall = base.displaySmall.copy(fontFamily = nativeMainFontFamily),
            headlineLarge = base.headlineLarge.copy(fontFamily = nativeMainFontFamily),
            headlineMedium = base.headlineMedium.copy(fontFamily = nativeMainFontFamily),
            headlineSmall = base.headlineSmall.copy(fontFamily = nativeMainFontFamily),
            titleLarge = base.titleLarge.copy(fontFamily = nativeMainFontFamily),
            titleMedium = base.titleMedium.copy(fontFamily = nativeMainFontFamily),
            titleSmall = base.titleSmall.copy(fontFamily = nativeMainFontFamily),
            bodyLarge = base.bodyLarge.copy(fontFamily = nativeMainFontFamily),
            bodyMedium = base.bodyMedium.copy(fontFamily = nativeMainFontFamily),
            bodySmall = base.bodySmall.copy(fontFamily = nativeMainFontFamily),
            labelLarge = base.labelLarge.copy(fontFamily = nativeMainFontFamily),
            labelMedium = base.labelMedium.copy(fontFamily = nativeMainFontFamily),
            labelSmall = base.labelSmall.copy(fontFamily = nativeMainFontFamily),
        )
    }
}

private val DefaultResolvedConfig = resolveNativeConfig(
    palette = LightPalette,
    metrics = DefaultMetrics,
    motion = DefaultMotion,
    themeOverrides = NativeThemeOverrides(),
    componentDefaults = NativeComponentDefaults(),
    locale = NativeLocale.zhCN(),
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

