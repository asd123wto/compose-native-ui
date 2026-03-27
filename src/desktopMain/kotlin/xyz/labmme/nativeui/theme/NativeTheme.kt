package xyz.labmme.nativeui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font as ResourceFont
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class NativeMotion(
    val durationFast: Int,
    val durationMid: Int,
)

@Immutable
data class NativeMetrics(
    val radiusTiny: Dp,
    val radiusSmall: Dp,
    val radiusMedium: Dp,
    val heightTiny: Dp,
    val heightSmall: Dp,
    val heightMedium: Dp,
    val heightLarge: Dp,
)

@Immutable
data class NativePalette(
    val isDark: Boolean,
    val body: Color,
    val card: Color,
    val cardAlt: Color,
    val cardPressed: Color,
    val border: Color,
    val borderHover: Color,
    val text: Color,
    val textMuted: Color,
    val textDisabled: Color,
    val primary: Color,
    val primaryHover: Color,
    val primaryPressed: Color,
    val primarySuppl: Color,
    val info: Color,
    val success: Color,
    val warning: Color,
    val error: Color,
    val shadow: Color,
)

@Immutable
data class NativeInteractionColors(
    val rest: Color,
    val hover: Color,
    val pressed: Color,
)

@Immutable
data class NativeButtonToneTokens(
    val accent: Color,
    val accentHover: Color,
    val accentPressed: Color,
    val onSolid: Color,
    val ripple: Color,
    val shadow: Color,
)

@Immutable
data class NativeButtonTokens(
    val defaultTone: NativeButtonToneTokens,
    val primaryTone: NativeButtonToneTokens,
    val infoTone: NativeButtonToneTokens,
    val successTone: NativeButtonToneTokens,
    val warningTone: NativeButtonToneTokens,
    val errorTone: NativeButtonToneTokens,
    val defaultSolidBackground: NativeInteractionColors,
    val defaultSolidBorder: NativeInteractionColors,
    val defaultSolidText: NativeInteractionColors,
    val disabledSolidBackground: Color,
    val disabledSubtleBackground: Color,
    val disabledText: Color,
    val overlayDefaultHoverAlpha: Float,
    val overlayDefaultPressedAlpha: Float,
    val overlayAccentHoverAlpha: Float,
    val overlayAccentPressedAlpha: Float,
    val rippleDefaultStartAlpha: Float,
    val rippleDefaultHoldAlpha: Float,
    val rippleAccentStartAlpha: Float,
    val rippleAccentHoldAlpha: Float,
)

@Immutable
data class NativeInputTokens(
    val hoverOutline: Color,
    val focusRing: Color,
    val clearBackground: NativeInteractionColors,
    val clearIcon: NativeInteractionColors,
)

@Immutable
data class NativeTabsTokens(
    val lineHoverIndicator: Color,
    val lineSelectedIndicator: Color,
    val segmentTrackBackground: Color,
    val segmentTrackBorder: Color,
    val segmentPillBackground: Color,
    val segmentPillBorder: Color,
    val segmentActiveText: Color,
    val segmentHoverBackground: Color,
)

@Immutable
data class NativeMessageTypeTokens(
    val border: Color,
    val background: Color,
    val iconBackground: Color,
    val icon: Color,
)

@Immutable
data class NativeMessageTokens(
    val info: NativeMessageTypeTokens,
    val success: NativeMessageTypeTokens,
    val warning: NativeMessageTypeTokens,
    val error: NativeMessageTypeTokens,
    val closeIcon: Color,
    val closeIconHover: Color,
)

@Immutable
data class NativeNotificationTypeTokens(
    val border: Color,
    val background: Color,
    val iconBackground: Color,
    val icon: Color,
)

@Immutable
data class NativeNotificationTokens(
    val default: NativeNotificationTypeTokens,
    val info: NativeNotificationTypeTokens,
    val success: NativeNotificationTypeTokens,
    val warning: NativeNotificationTypeTokens,
    val error: NativeNotificationTypeTokens,
    val closeIcon: Color,
    val closeIconHover: Color,
)

@Immutable
data class NativeDialogTokens(
    val mask: Color,
    val panelBackground: Color,
    val panelBorder: Color,
    val panelShadow: Color,
    val closeBackgroundHover: Color,
    val closeBorderHover: Color,
    val closeIcon: Color,
    val closeIconHover: Color,
)

@Immutable
data class NativeSemanticTokens(
    val button: NativeButtonTokens,
    val input: NativeInputTokens,
    val tabs: NativeTabsTokens,
    val message: NativeMessageTokens,
    val notification: NativeNotificationTokens,
    val dialog: NativeDialogTokens,
)

private val LightPalette = NativePalette(
    isDark = false,
    body = Color(0xFFF6F6F8),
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
    shadow = Color(0x14000000),
)

private val DarkPalette = NativePalette(
    isDark = true,
    body = Color(0xFF101014),
    card = Color(0xFF181C23),
    cardAlt = Color(0xFF222833),
    cardPressed = Color(0xFF2A3240),
    border = Color(0xFF343D4C),
    borderHover = Color(0xFF63E2B7),
    text = Color(0xFFEDF2F7),
    textMuted = Color(0xFFADB7C4),
    textDisabled = Color(0xFF707B89),
    primary = Color(0xFF63E2B7),
    primaryHover = Color(0xFF7FE7C4),
    primaryPressed = Color(0xFF4DCB9F),
    primarySuppl = Color(0xFF7FE7C4),
    info = Color(0xFF70C0FF),
    success = Color(0xFF63E2B7),
    warning = Color(0xFFF2C97D),
    error = Color(0xFFEF8A9E),
    shadow = Color(0x5A000000),
)

private val DefaultMetrics = NativeMetrics(
    radiusTiny = 2.dp,
    radiusSmall = 3.dp,
    radiusMedium = 4.dp,
    heightTiny = 24.dp,
    heightSmall = 28.dp,
    heightMedium = 34.dp,
    heightLarge = 40.dp,
)

private val DefaultMotion = NativeMotion(
    durationFast = 150,
    durationMid = 300,
)

private val NativeMainFontFamily = FontFamily(
    ResourceFont("font/AlibabaPuHuiTi-3-55-RegularL3.ttf", weight = FontWeight.Normal),
    ResourceFont("font/AlibabaPuHuiTi-3-55-RegularL3.ttf", weight = FontWeight.Medium),
    ResourceFont("font/AlibabaPuHuiTi-3-55-RegularL3.ttf", weight = FontWeight.Bold),
)

private fun buildNativeTypography(): Typography {
    val base = Typography()
    return Typography(
        displayLarge = base.displayLarge.copy(fontFamily = NativeMainFontFamily),
        displayMedium = base.displayMedium.copy(fontFamily = NativeMainFontFamily),
        displaySmall = base.displaySmall.copy(fontFamily = NativeMainFontFamily),
        headlineLarge = base.headlineLarge.copy(fontFamily = NativeMainFontFamily),
        headlineMedium = base.headlineMedium.copy(fontFamily = NativeMainFontFamily),
        headlineSmall = base.headlineSmall.copy(fontFamily = NativeMainFontFamily),
        titleLarge = base.titleLarge.copy(fontFamily = NativeMainFontFamily),
        titleMedium = base.titleMedium.copy(fontFamily = NativeMainFontFamily),
        titleSmall = base.titleSmall.copy(fontFamily = NativeMainFontFamily),
        bodyLarge = base.bodyLarge.copy(fontFamily = NativeMainFontFamily),
        bodyMedium = base.bodyMedium.copy(fontFamily = NativeMainFontFamily),
        bodySmall = base.bodySmall.copy(fontFamily = NativeMainFontFamily),
        labelLarge = base.labelLarge.copy(fontFamily = NativeMainFontFamily),
        labelMedium = base.labelMedium.copy(fontFamily = NativeMainFontFamily),
        labelSmall = base.labelSmall.copy(fontFamily = NativeMainFontFamily),
    )
}

private val NativeTypography = buildNativeTypography()

private fun buildButtonToneTokens(
    accent: Color,
    accentHover: Color,
    accentPressed: Color,
    onSolid: Color,
    palette: NativePalette,
): NativeButtonToneTokens {
    return NativeButtonToneTokens(
        accent = accent,
        accentHover = accentHover,
        accentPressed = accentPressed,
        onSolid = onSolid,
        ripple = onSolid,
        shadow = accent.copy(alpha = if (palette.isDark) 0.36f else 0.24f),
    )
}

private fun buildButtonTokens(palette: NativePalette): NativeButtonTokens {
    return NativeButtonTokens(
        defaultTone = buildButtonToneTokens(
            accent = palette.primary,
            accentHover = palette.primaryHover,
            accentPressed = palette.primaryPressed,
            onSolid = palette.primary,
            palette = palette,
        ),
        primaryTone = buildButtonToneTokens(
            accent = palette.primary,
            accentHover = palette.primaryHover,
            accentPressed = palette.primaryPressed,
            onSolid = Color.White,
            palette = palette,
        ),
        infoTone = buildButtonToneTokens(
            accent = palette.info,
            accentHover = palette.info.copy(alpha = 0.92f),
            accentPressed = palette.info.copy(alpha = 0.84f),
            onSolid = Color.White,
            palette = palette,
        ),
        successTone = buildButtonToneTokens(
            accent = palette.success,
            accentHover = palette.success.copy(alpha = 0.92f),
            accentPressed = palette.success.copy(alpha = 0.84f),
            onSolid = Color.White,
            palette = palette,
        ),
        warningTone = buildButtonToneTokens(
            accent = palette.warning,
            accentHover = palette.warning.copy(alpha = 0.92f),
            accentPressed = palette.warning.copy(alpha = 0.84f),
            onSolid = Color.White,
            palette = palette,
        ),
        errorTone = buildButtonToneTokens(
            accent = palette.error,
            accentHover = palette.error.copy(alpha = 0.92f),
            accentPressed = palette.error.copy(alpha = 0.84f),
            onSolid = Color.White,
            palette = palette,
        ),
        defaultSolidBackground = NativeInteractionColors(
            rest = palette.card,
            hover = palette.card,
            pressed = palette.cardPressed,
        ),
        defaultSolidBorder = NativeInteractionColors(
            rest = palette.border,
            hover = palette.primaryHover,
            pressed = palette.border,
        ),
        defaultSolidText = NativeInteractionColors(
            rest = palette.text,
            hover = palette.primaryHover,
            pressed = palette.primaryPressed,
        ),
        disabledSolidBackground = palette.cardPressed,
        disabledSubtleBackground = palette.cardAlt,
        disabledText = palette.textDisabled,
        overlayDefaultHoverAlpha = 0.08f,
        overlayDefaultPressedAlpha = 0.18f,
        overlayAccentHoverAlpha = 0.08f,
        overlayAccentPressedAlpha = 0.18f,
        rippleDefaultStartAlpha = 0.22f,
        rippleDefaultHoldAlpha = 0.12f,
        rippleAccentStartAlpha = 0.24f,
        rippleAccentHoldAlpha = 0.14f,
    )
}

private fun buildInputTokens(palette: NativePalette): NativeInputTokens {
    return NativeInputTokens(
        hoverOutline = palette.primaryHover.copy(alpha = if (palette.isDark) 0.46f else 0.34f),
        focusRing = palette.primary.copy(alpha = if (palette.isDark) 0.24f else 0.18f),
        clearBackground = NativeInteractionColors(
            rest = palette.border,
            hover = palette.textMuted,
            pressed = palette.text,
        ),
        clearIcon = NativeInteractionColors(
            rest = Color.White,
            hover = Color.White,
            pressed = Color.White,
        ),
    )
}

private fun buildTabsTokens(palette: NativePalette): NativeTabsTokens {
    return NativeTabsTokens(
        lineHoverIndicator = if (palette.isDark) {
            palette.primaryHover.copy(alpha = 0.72f)
        } else {
            palette.primaryHover.copy(alpha = 0.5f)
        },
        lineSelectedIndicator = palette.primary,
        segmentTrackBackground = palette.cardAlt,
        segmentTrackBorder = palette.border,
        segmentPillBackground = if (palette.isDark) {
            palette.primary.copy(alpha = 0.26f)
        } else {
            palette.primary.copy(alpha = 0.12f)
        },
        segmentPillBorder = if (palette.isDark) {
            palette.primary.copy(alpha = 0.58f)
        } else {
            palette.border
        },
        segmentActiveText = if (palette.isDark) palette.text else palette.primaryPressed,
        segmentHoverBackground = if (palette.isDark) {
            palette.primary.copy(alpha = 0.14f)
        } else {
            palette.primary.copy(alpha = 0.06f)
        },
    )
}

private fun buildMessageTypeTokens(palette: NativePalette, accent: Color): NativeMessageTypeTokens {
    return NativeMessageTypeTokens(
        border = accent.copy(alpha = if (palette.isDark) 0.82f else 0.56f),
        background = if (palette.isDark) Color(0xFF48484E) else Color(0xFFFFFFFF),
        iconBackground = accent.copy(alpha = if (palette.isDark) 0.42f else 0.26f),
        icon = accent,
    )
}

private fun buildMessageTokens(palette: NativePalette): NativeMessageTokens {
    return NativeMessageTokens(
        info = buildMessageTypeTokens(palette, palette.info),
        success = buildMessageTypeTokens(palette, palette.success),
        warning = buildMessageTypeTokens(palette, palette.warning),
        error = buildMessageTypeTokens(palette, palette.error),
        closeIcon = palette.textMuted,
        closeIconHover = palette.text,
    )
}

private fun buildNotificationTypeTokens(
    palette: NativePalette,
    accent: Color?,
): NativeNotificationTypeTokens {
    val cardBackground = if (palette.isDark) Color(0xFF2A2E36) else Color(0xFFFFFFFF)
    return if (accent == null) {
        NativeNotificationTypeTokens(
            border = palette.border,
            background = cardBackground,
            iconBackground = palette.cardAlt,
            icon = palette.textMuted,
        )
    } else {
        NativeNotificationTypeTokens(
            border = accent.copy(alpha = if (palette.isDark) 0.74f else 0.52f),
            background = cardBackground,
            iconBackground = accent.copy(alpha = if (palette.isDark) 0.28f else 0.18f),
            icon = accent,
        )
    }
}

private fun buildNotificationTokens(palette: NativePalette): NativeNotificationTokens {
    return NativeNotificationTokens(
        default = buildNotificationTypeTokens(palette, accent = null),
        info = buildNotificationTypeTokens(palette, accent = palette.info),
        success = buildNotificationTypeTokens(palette, accent = palette.success),
        warning = buildNotificationTypeTokens(palette, accent = palette.warning),
        error = buildNotificationTypeTokens(palette, accent = palette.error),
        closeIcon = palette.textMuted,
        closeIconHover = palette.text,
    )
}

private fun buildDialogTokens(palette: NativePalette): NativeDialogTokens {
    return NativeDialogTokens(
        mask = if (palette.isDark) Color(0xB3000000) else Color(0x66000000),
        panelBackground = palette.card,
        panelBorder = palette.border,
        panelShadow = palette.shadow,
        closeBackgroundHover = palette.cardAlt,
        closeBorderHover = if (palette.isDark) {
            palette.borderHover.copy(alpha = 0.46f)
        } else {
            palette.borderHover.copy(alpha = 0.26f)
        },
        closeIcon = palette.textMuted,
        closeIconHover = palette.text,
    )
}

private fun buildSemanticTokens(palette: NativePalette): NativeSemanticTokens {
    return NativeSemanticTokens(
        button = buildButtonTokens(palette),
        input = buildInputTokens(palette),
        tabs = buildTabsTokens(palette),
        message = buildMessageTokens(palette),
        notification = buildNotificationTokens(palette),
        dialog = buildDialogTokens(palette),
    )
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
    val semantic = buildSemanticTokens(palette)
    val materialScheme = if (darkTheme) {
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

    CompositionLocalProvider(
        LocalNativePalette provides palette,
        LocalNativeMetrics provides DefaultMetrics,
        LocalNativeMotion provides DefaultMotion,
        LocalNativeSemantic provides semantic,
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = NativeTypography,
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
