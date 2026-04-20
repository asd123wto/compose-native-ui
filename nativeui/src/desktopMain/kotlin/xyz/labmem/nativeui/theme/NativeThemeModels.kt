package xyz.labmem.nativeui.theme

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
    val radiusLarge: Dp,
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
    val border: Color,
    val borderHover: Color,
    val borderDisabled: Color,
    val background: Color,
    val backgroundHover: Color,
    val backgroundDisabled: Color,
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
data class NativeDropdownTokens(
    val menuBackground: Color,
    val menuBorder: Color,
    val optionHover: Color,
    val optionText: Color,
    val optionTextActive: Color,
    val optionTextChildActive: Color,
    val optionTextDisabled: Color,
    val groupText: Color,
    val divider: Color,
    val chevron: Color,
    val invertedMenuBackground: Color,
    val invertedMenuBorder: Color,
    val invertedOptionHover: Color,
    val invertedOptionText: Color,
    val invertedOptionTextActive: Color,
    val invertedOptionTextChildActive: Color,
    val invertedOptionTextDisabled: Color,
    val invertedGroupText: Color,
    val invertedDivider: Color,
    val invertedChevron: Color,
)

@Immutable
data class NativeMenuTokens(
    val background: Color,
    val border: Color,
    val itemHover: Color,
    val itemActive: Color,
    val itemText: Color,
    val itemTextActive: Color,
    val itemTextDisabled: Color,
    val groupText: Color,
    val divider: Color,
    val expandIcon: Color,
    val invertedBackground: Color,
    val invertedBorder: Color,
    val invertedItemHover: Color,
    val invertedItemActive: Color,
    val invertedItemText: Color,
    val invertedItemTextActive: Color,
    val invertedItemTextDisabled: Color,
    val invertedGroupText: Color,
    val invertedDivider: Color,
    val invertedExpandIcon: Color,
)

@Immutable
data class NativeSwitchTokens(
    val rail: NativeInteractionColors,
    val railActive: NativeInteractionColors,
    val railDisabled: Color,
    val railBorder: Color,
    val railBorderActive: Color,
    val railBorderDisabled: Color,
    val focusRing: Color,
    val button: Color,
    val buttonBorder: Color,
    val buttonDisabled: Color,
    val buttonIcon: Color,
    val loading: Color,
    val text: Color,
    val textActive: Color,
    val textDisabled: Color,
)

@Immutable
data class NativeSliderTokens(
    val rail: NativeInteractionColors,
    val railDisabled: Color,
    val fill: NativeInteractionColors,
    val fillDisabled: Color,
    val thumbBackground: Color,
    val thumbBorder: NativeInteractionColors,
    val thumbDisabledBackground: Color,
    val thumbDisabledBorder: Color,
    val focusRing: Color,
    val tooltipBackground: Color,
    val tooltipBorder: Color,
    val tooltipText: Color,
    val mark: Color,
    val markActive: Color,
    val markDisabled: Color,
    val markText: Color,
    val markTextActive: Color,
    val markTextDisabled: Color,
)

@Immutable
data class NativeCheckboxTokens(
    val box: NativeInteractionColors,
    val boxChecked: NativeInteractionColors,
    val boxDisabled: Color,
    val border: NativeInteractionColors,
    val borderChecked: NativeInteractionColors,
    val borderDisabled: Color,
    val focusRing: Color,
    val mark: Color,
    val markDisabled: Color,
    val label: Color,
    val labelDisabled: Color,
)

@Immutable
data class NativeRadioTokens(
    val dotBackground: NativeInteractionColors,
    val dotBackgroundChecked: NativeInteractionColors,
    val dotBorder: NativeInteractionColors,
    val dotBorderChecked: NativeInteractionColors,
    val dotBackgroundDisabled: Color,
    val dotBorderDisabled: Color,
    val dotInner: Color,
    val dotInnerDisabled: Color,
    val focusRing: Color,
    val label: Color,
    val labelDisabled: Color,
    val buttonBackground: NativeInteractionColors,
    val buttonBackgroundChecked: NativeInteractionColors,
    val buttonBorder: NativeInteractionColors,
    val buttonBorderChecked: NativeInteractionColors,
    val buttonText: NativeInteractionColors,
    val buttonTextChecked: NativeInteractionColors,
    val buttonBackgroundDisabled: Color,
    val buttonBorderDisabled: Color,
    val buttonTextDisabled: Color,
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
data class NativeSplitTokens(
    val resizeTriggerColor: Color,
    val resizeTriggerColorHover: Color,
)

@Immutable
data class NativeTreeTokens(
    val nodeHover: Color,
    val nodePressed: Color,
    val nodeActive: Color,
    val arrow: Color,
    val text: Color,
    val textDisabled: Color,
    val loading: Color,
    val dropMark: Color,
    val line: Color,
)

@Immutable
data class NativeSemanticTokens(
    val button: NativeButtonTokens,
    val input: NativeInputTokens,
    val select: NativeSelectTokens,
    val dropdown: NativeDropdownTokens,
    val menu: NativeMenuTokens,
    val switch: NativeSwitchTokens,
    val slider: NativeSliderTokens,
    val checkbox: NativeCheckboxTokens,
    val radio: NativeRadioTokens,
    val tabs: NativeTabsTokens,
    val message: NativeMessageTokens,
    val notification: NativeNotificationTokens,
    val dialog: NativeDialogTokens,
    val split: NativeSplitTokens,
    val tree: NativeTreeTokens,
)

