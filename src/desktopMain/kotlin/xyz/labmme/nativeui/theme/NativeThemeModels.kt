package xyz.labmme.nativeui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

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
data class NativeSelectTokens(
    val menuBackground: Color,
    val menuBorder: Color,
    val optionHover: Color,
    val optionSelectedBackground: Color,
    val optionSelectedText: Color,
    val optionDisabledText: Color,
    val tagBackground: Color,
    val tagBorder: Color,
    val tagText: Color,
    val groupText: Color,
    val emptyText: Color,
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
    val select: NativeSelectTokens,
    val tabs: NativeTabsTokens,
    val message: NativeMessageTokens,
    val notification: NativeNotificationTokens,
    val dialog: NativeDialogTokens,
)
