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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.Font
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.nativeui_main_regular

internal val LightPalette = NativePalette(
    isDark = false,
    body = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    cardAlt = Color(0xFFFAFAFC),
    cardPressed = Color(0xFFF3F3F5),
    border = Color(0xFFE0E0E6),
    borderHover = Color(0xFF36AD6A),
    text = Color(0xFF333639),
    textMuted = Color(0xFF767C82),
    textDisabled = Color(0xFFC2C2C7),
    primary = Color(0xFF18A058),
    primaryHover = Color(0xFF36AD6A),
    primaryPressed = Color(0xFF0C7A43),
    primarySuppl = Color(0xFF36AD6A),
    info = Color(0xFF2080F0),
    success = Color(0xFF18A058),
    warning = Color(0xFFF0A020),
    error = Color(0xFFD03050),
    shadow = Color(0x1A000000),
)

internal val DarkPalette = NativePalette(
    isDark = true,
    body = Color(0xFF101014),
    card = Color(0xFF18181C),
    cardAlt = Color(0xFF24242A),
    cardPressed = Color(0x17FFFFFF),
    border = Color(0x3DFFFFFF),
    borderHover = Color(0xFF63E2B7),
    text = Color(0xFFD1D1D6),
    textMuted = Color(0xFF85858A),
    textDisabled = Color(0xFF616166),
    primary = Color(0xFF63E2B7),
    primaryHover = Color(0xFF7FE7C4),
    primaryPressed = Color(0xFF5ACEA7),
    primarySuppl = Color(0xFF2A947D),
    info = Color(0xFF70C0E8),
    success = Color(0xFF63E2B7),
    warning = Color(0xFFF2C97D),
    error = Color(0xFFE88080),
    shadow = Color(0x29000000),
)

internal val DefaultMetrics = NativeMetrics(
    radiusTiny = 2.dp,
    radiusSmall = 3.dp,
    radiusMedium = 4.dp,
    radiusLarge = 8.dp,
    heightTiny = 24.dp,
    heightSmall = 28.dp,
    heightMedium = 34.dp,
    heightLarge = 40.dp,
)

internal val DefaultMotion = NativeMotion(
    durationFast = 150,
    durationMid = 300,
)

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

private val LocalNativePalette = staticCompositionLocalOf { LightPalette }
private val LocalNativeMetrics = staticCompositionLocalOf { DefaultMetrics }
private val LocalNativeMotion = staticCompositionLocalOf { DefaultMotion }
private val LocalNativeSemantic = staticCompositionLocalOf { buildSemanticTokens(LightPalette) }

@Composable
fun NativeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkPalette else LightPalette
    val semantic = remember(palette) { buildSemanticTokens(palette) }
    val typography = rememberNativeTypography()
    val materialScheme = remember(palette, darkTheme) {
        if (darkTheme) {
            darkColorScheme(
                primary = palette.primary,
                background = palette.body,
                surface = palette.card,
                onBackground = palette.text,
                onSurface = palette.text,
            )
        } else {
            lightColorScheme(
                primary = palette.primary,
                background = palette.body,
                surface = palette.card,
                onBackground = palette.text,
                onSurface = palette.text,
            )
        }
    }

    CompositionLocalProvider(
        LocalNativePalette provides palette,
        LocalNativeMetrics provides DefaultMetrics,
        LocalNativeMotion provides DefaultMotion,
        LocalNativeSemantic provides semantic,
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = typography,
            content = content,
        )
    }
}

object NativeThemeDefaults {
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
}

