package xyz.labmem.compose.nativeui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.components.NativeCodeHighlightColors

/**
 * @author ltty
 */
@Immutable
data class NativeMotion(
    val durationFast: Int,
    val durationMid: Int,
    val durationSlow: Int,
)

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
@Immutable
data class NativeInteractionColors(
    val rest: Color,
    val hover: Color,
    val pressed: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeButtonToneTokens(
    val accent: Color,
    val accentHover: Color,
    val accentPressed: Color,
    val onSolid: Color,
    val ripple: Color,
    val shadow: Color,
)

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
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
    val fontSizeTiny: TextUnit,
    val fontSizeSmall: TextUnit,
    val fontSizeMedium: TextUnit,
    val fontSizeLarge: TextUnit,
    val menuFontSizeTiny: TextUnit,
    val menuFontSizeSmall: TextUnit,
    val menuFontSizeMedium: TextUnit,
    val menuFontSizeLarge: TextUnit,
    val paddingSingleStart: Dp,
    val paddingSingleEnd: Dp,
    val paddingMultipleStart: Dp,
    val paddingMultipleEnd: Dp,
    val paddingMultipleTop: Dp,
    val paddingMultipleBottom: Dp,
    val suffixRight: Dp,
    val suffixReservedWidth: Dp,
    val arrowSize: Dp,
    val clearSize: Dp,
    val menuVerticalPadding: Dp,
    val menuOptionHorizontalPadding: Dp,
    val menuOptionCheckExtraWidth: Dp,
    val menuOptionBackgroundInset: Dp,
    val menuMaxOptionCount: Float,
    val loadingSize: Dp,
    val loadingPaddingHorizontal: Dp,
    val loadingPaddingVertical: Dp,
    val headerActionPaddingHorizontal: Dp,
    val headerActionPaddingVertical: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTagTypeTokens(
    val color: Color,
    val colorBordered: Color,
    val border: Color,
    val text: Color,
    val closeIcon: Color,
    val closeIconHover: Color,
    val closeIconPressed: Color,
    val closeColorHover: Color,
    val closeColorPressed: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTagTokens(
    val default: NativeTagTypeTokens,
    val primary: NativeTagTypeTokens,
    val info: NativeTagTypeTokens,
    val success: NativeTagTypeTokens,
    val warning: NativeTagTypeTokens,
    val error: NativeTagTypeTokens,
    val checkableText: NativeInteractionColors,
    val checkedText: Color,
    val checkableBackground: NativeInteractionColors,
    val checkedBackground: NativeInteractionColors,
    val disabledOpacity: Float,
    val borderRadius: Dp,
    val closeBorderRadius: Dp,
    val fontWeightStrong: Int,
    val heightTiny: Dp,
    val heightSmall: Dp,
    val heightMedium: Dp,
    val heightLarge: Dp,
    val fontSizeTiny: TextUnit,
    val fontSizeSmall: TextUnit,
    val fontSizeMedium: TextUnit,
    val fontSizeLarge: TextUnit,
    val closeSizeTiny: Dp,
    val closeSizeSmall: Dp,
    val closeSizeMedium: Dp,
    val closeSizeLarge: Dp,
    val closeIconSizeTiny: Dp,
    val closeIconSizeSmall: Dp,
    val closeIconSizeMedium: Dp,
    val closeIconSizeLarge: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDropdownTokens(
    val menuBackground: Color,
    val menuBorder: Color,
    val optionHover: Color,
    val optionActive: Color,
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
    val invertedOptionActive: Color,
    val invertedOptionText: Color,
    val invertedOptionTextActive: Color,
    val invertedOptionTextChildActive: Color,
    val invertedOptionTextDisabled: Color,
    val invertedGroupText: Color,
    val invertedDivider: Color,
    val invertedChevron: Color,
)

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
@Immutable
data class NativeSliderTokens(
    val rail: NativeInteractionColors,
    val railDisabled: Color,
    val fill: NativeInteractionColors,
    val fillDisabled: Color,
    val disabledOpacity: Float,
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

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
@Immutable
data class NativeRateTokens(
    val itemColor: Color,
    val itemColorActive: Color,
    val itemSizeSmall: Dp,
    val itemSizeMedium: Dp,
    val itemSizeLarge: Dp,
)

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
@Immutable
data class NativeMessageTypeTokens(
    val border: Color,
    val background: Color,
    val iconBackground: Color,
    val icon: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeMessageTokens(
    val info: NativeMessageTypeTokens,
    val success: NativeMessageTypeTokens,
    val warning: NativeMessageTypeTokens,
    val error: NativeMessageTypeTokens,
    val closeIcon: Color,
    val closeIconHover: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeNotificationTypeTokens(
    val border: Color,
    val background: Color,
    val iconBackground: Color,
    val icon: Color,
)

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
@Immutable
data class NativeModalTokens(
    val maskColor: Color,
    val color: Color,
    val textColor: Color,
    val boxShadow: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDrawerTokens(
    val maskColor: Color,
    val color: Color,
    val textColor: Color,
    val titleTextColor: Color,
    val boxShadow: Color,
    val dividerColor: Color,
    val closeIconColor: Color,
    val closeIconColorHover: Color,
    val closeIconColorPressed: Color,
    val closeColorHover: Color,
    val closeColorPressed: Color,
    val resizableTriggerColorHover: Color,
    val borderRadius: Dp,
    val bodyPaddingVertical: Dp,
    val bodyPaddingHorizontal: Dp,
    val headerPaddingVertical: Dp,
    val headerPaddingHorizontal: Dp,
    val footerPaddingVertical: Dp,
    val footerPaddingHorizontal: Dp,
    val titleFontSize: TextUnit,
    val titleFontWeight: Int,
    val closeSize: Dp,
    val closeIconSize: Dp,
    val closeBorderRadius: Dp,
    val lineHeight: Float,
)

/**
 * @author ltty
 */
@Immutable
data class NativePopoverTokens(
    val color: Color,
    val textColor: Color,
    val dividerColor: Color,
    val boxShadow: Color,
    val borderRadius: Dp,
    val fontSize: TextUnit,
    val paddingHorizontal: Dp,
    val paddingVertical: Dp,
    val space: Dp,
    val spaceArrow: Dp,
    val arrowHeight: Dp,
    val arrowOffset: Dp,
    val arrowOffsetVertical: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTooltipTokens(
    val color: Color,
    val textColor: Color,
    val boxShadow: Color,
    val borderRadius: Dp,
    val fontSize: TextUnit,
    val lineHeight: TextUnit,
    val paddingHorizontal: Dp,
    val paddingVertical: Dp,
    val space: Dp,
    val spaceArrow: Dp,
    val arrowHeight: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativePopconfirmTokens(
    val fontSize: TextUnit,
    val iconSize: Dp,
    val iconColor: Color,
    val iconMarginEnd: Dp,
    val actionMarginTop: Dp,
    val actionButtonGap: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeSplitTokens(
    val resizeTriggerColor: Color,
    val resizeTriggerColorHover: Color,
)

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
@Immutable
data class NativeTransferTokens(
    val border: Color,
    val divider: Color,
    val listBackground: Color,
    val headerText: Color,
    val headerTextDisabled: Color,
    val headerExtraText: Color,
    val headerExtraTextDisabled: Color,
    val itemText: Color,
    val itemTextDisabled: Color,
    val itemHover: Color,
    val closeBackgroundHover: Color,
    val closeBackgroundPressed: Color,
    val closeIcon: Color,
    val closeIconHover: Color,
    val closeIconPressed: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeUploadTokens(
    val draggerBackground: Color,
    val draggerBorder: Color,
    val draggerBorderHover: Color,
    val itemHover: Color,
    val itemHoverError: Color,
    val itemText: Color,
    val itemTextError: Color,
    val itemTextSuccess: Color,
    val itemIcon: Color,
    val imageCardBorder: Color,
    val imageCardBorderError: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeScrollbarTokens(
    val width: Dp,
    val height: Dp,
    val borderRadius: Dp,
    val color: Color,
    val colorHover: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeCardTokens(
    val color: Color,
    val colorEmbedded: Color,
    val colorTarget: Color,
    val textColor: Color,
    val titleTextColor: Color,
    val borderColor: Color,
    val actionColor: Color,
    val boxShadow: Color,
    val closeIconColor: Color,
    val closeIconColorHover: Color,
    val closeIconColorPressed: Color,
    val closeColorHover: Color,
    val closeColorPressed: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeSkeletonTokens(
    val color: Color,
    val colorEnd: Color,
    val borderRadius: Dp,
    val heightSmall: Dp,
    val heightMedium: Dp,
    val heightLarge: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeCarouselTokens(
    val dotColor: Color,
    val dotColorActive: Color,
    val dotColorFocus: Color,
    val dotSize: Dp,
    val dotLineWidth: Dp,
    val dotLineWidthActive: Dp,
    val arrowColor: Color,
    val arrowBackground: Color,
    val arrowBackgroundHover: Color,
    val arrowSize: Dp,
    val arrowIconSize: Dp,
    val arrowBorderRadius: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeGradientTextToneTokens(
    val colorStart: Color,
    val colorEnd: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeGradientTextTokens(
    val fontWeight: Int,
    val rotateDegrees: Float,
    val primaryTone: NativeGradientTextToneTokens,
    val infoTone: NativeGradientTextToneTokens,
    val successTone: NativeGradientTextToneTokens,
    val warningTone: NativeGradientTextToneTokens,
    val errorTone: NativeGradientTextToneTokens,
)

/**
 * @author ltty
 */
@Immutable
data class NativeHighlightTokens(
    val markColor: Color,
    val markTextColor: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativePageHeaderTokens(
    val textColor: Color,
    val titleTextColor: Color,
    val subtitleTextColor: Color,
    val backColor: Color,
    val backColorHover: Color,
    val backColorPressed: Color,
    val fontSize: TextUnit,
    val titleFontSize: TextUnit,
    val subtitleFontSize: TextUnit,
    val backFontSize: TextUnit,
    val titleFontWeight: Int,
    val lineHeightRatio: Float,
    val backSize: Dp,
    val headerMarginBottom: Dp,
    val sectionMarginTop: Dp,
    val backMarginEnd: Dp,
    val avatarMarginEnd: Dp,
    val titleMarginEnd: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeWatermarkTokens(
    val fontColor: Color,
    val fontFamily: FontFamily?,
)

/**
 * @author ltty
 */
@Immutable
data class NativeBackTopTokens(
    val color: Color,
    val textColor: Color,
    val iconColor: Color,
    val iconColorHover: Color,
    val iconColorPressed: Color,
    val width: Dp,
    val height: Dp,
    val borderRadius: Dp,
    val iconSize: Dp,
    val fontSize: TextUnit,
    val shadowBlur: Dp,
    val shadowBlurHover: Dp,
    val shadowColor: Color,
    val shadowColorHover: Color,
    val shadowColorPressed: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeFloatButtonTokens(
    val color: Color,
    val colorHover: Color,
    val colorPressed: Color,
    val colorPrimary: Color,
    val colorPrimaryHover: Color,
    val colorPrimaryPressed: Color,
    val textColor: Color,
    val textColorPrimary: Color,
    val groupColor: Color,
    val groupButtonBorderColor: Color,
    val borderRadiusSquare: Dp,
    val fontSize: TextUnit,
    val descriptionFontSize: TextUnit,
    val descriptionLineHeight: TextUnit,
    val width: Dp,
    val height: Dp,
    val bodyPaddingHorizontal: Dp,
    val bodyPaddingVertical: Dp,
    val bodyGap: Dp,
    val menuGap: Dp,
    val menuHiddenOffset: Dp,
    val shadowElevation: Dp,
    val shadowElevationHover: Dp,
    val shadowColor: Color,
    val shadowColorHover: Color,
    val shadowColorPressed: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeBreadcrumbTokens(
    val itemTextColor: Color,
    val itemTextColorHover: Color,
    val itemTextColorPressed: Color,
    val itemTextColorActive: Color,
    val separatorColor: Color,
    val itemColorHover: Color,
    val itemColorPressed: Color,
    val fontSize: TextUnit,
    val fontWeightActive: Int,
    val itemLineHeightRatio: Float,
    val itemBorderRadius: Dp,
    val itemPadding: Dp,
    val separatorMarginHorizontal: Dp,
    val iconSize: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeAnchorTokens(
    val railColor: Color,
    val railColorActive: Color,
    val linkColor: Color,
    val linkTextColor: Color,
    val linkTextColorHover: Color,
    val linkTextColorPressed: Color,
    val linkTextColorActive: Color,
    val linkFontSize: TextUnit,
    val linkLineHeightRatio: Float,
    val linkPaddingStart: Dp,
    val titlePaddingEnd: Dp,
    val railWidth: Dp,
    val linkBorderRadius: Dp,
    val blockPaddingHorizontal: Dp,
    val blockPaddingVertical: Dp,
    val blockItemGap: Dp,
    val nestedItemGap: Dp,
    val activeBackgroundRadius: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeAvatarTokens(
    val color: Color,
    val colorModal: Color,
    val colorPopover: Color,
    val textColor: Color,
    val borderColor: Color,
    val borderWidth: Dp,
    val borderRadius: Dp,
    val fontSize: TextUnit,
    val heightSmall: Dp,
    val heightMedium: Dp,
    val heightLarge: Dp,
    val groupGap: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDividerTokens(
    val color: Color,
    val textColor: Color,
    val fontWeight: Int,
    val fontSize: TextUnit,
    val lineWidth: Dp,
    val horizontalMarginTop: Dp,
    val horizontalMarginBottom: Dp,
    val titleMarginHorizontal: Dp,
    val titleSideLineWidth: Dp,
    val verticalHeight: Dp,
    val verticalMarginHorizontal: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeThingTokens(
    val textColor: Color,
    val titleTextColor: Color,
    val titleFontWeight: Int,
    val fontSize: TextUnit,
    val titleFontSize: TextUnit,
    val avatarMarginEnd: Dp,
    val avatarMarginTop: Dp,
    val headerToDescriptionGap: Dp,
    val sectionMarginTop: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDescriptionsTokens(
    val titleTextColor: Color,
    val thTextColor: Color,
    val tdTextColor: Color,
    val thColor: Color,
    val tdColor: Color,
    val borderColor: Color,
    val borderRadius: Dp,
    val thFontWeight: Int,
    val borderedThFontWeight: Int,
    val fontSizeSmall: TextUnit,
    val fontSizeMedium: TextUnit,
    val fontSizeLarge: TextUnit,
    val titleFontSize: TextUnit,
    val lineHeight: TextUnit,
    val headerMarginBottom: Dp,
    val separatorMarginStart: Dp,
    val separatorMarginEnd: Dp,
    val inlineLabelMarginEnd: Dp,
    val paddingSmall: Dp,
    val paddingMedium: Dp,
    val paddingLarge: Dp,
    val contentPaddingBottomSmall: Dp,
    val contentPaddingBottomMedium: Dp,
    val contentPaddingBottomLarge: Dp,
    val borderedPaddingVerticalSmall: Dp,
    val borderedPaddingHorizontalSmall: Dp,
    val borderedPaddingVerticalMedium: Dp,
    val borderedPaddingHorizontalMedium: Dp,
    val borderedPaddingVerticalLarge: Dp,
    val borderedPaddingHorizontalLarge: Dp,
    val borderWidth: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeStatisticTokens(
    val labelTextColor: Color,
    val valueTextColor: Color,
    val valuePrefixTextColor: Color,
    val valueSuffixTextColor: Color,
    val labelFontSize: TextUnit,
    val valueFontSize: TextUnit,
    val labelFontWeight: Int,
    val valueFontWeight: Int,
    val valueMarginTop: Dp,
    val prefixMarginEnd: Dp,
    val suffixMarginStart: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTimelineToneTokens(
    val circleBorder: Color,
    val iconColor: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTimelineTokens(
    val defaultTone: NativeTimelineToneTokens,
    val successTone: NativeTimelineToneTokens,
    val errorTone: NativeTimelineToneTokens,
    val warningTone: NativeTimelineToneTokens,
    val infoTone: NativeTimelineToneTokens,
    val titleTextColor: Color,
    val contentTextColor: Color,
    val metaTextColor: Color,
    val lineColor: Color,
    val titleFontWeight: Int,
    val contentFontSize: TextUnit,
    val titleFontSizeMedium: TextUnit,
    val titleFontSizeLarge: TextUnit,
    val iconSizeMedium: Dp,
    val iconSizeLarge: Dp,
    val titleMarginTopMedium: Dp,
    val titleMarginTopLarge: Dp,
    val titleMarginBottom: Dp,
    val lineWidth: Dp,
    val timelineGap: Dp,
    val metaMarginTop: Dp,
    val itemMarginBottom: Dp,
    val horizontalItemPaddingEnd: Dp,
    val horizontalContentGap: Dp,
    val dashedInterval: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeStepsStatusTokens(
    val indicatorTextColor: Color,
    val indicatorBorderColor: Color,
    val indicatorColor: Color,
    val splitorColor: Color,
    val headerTextColor: Color,
    val descriptionTextColor: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeStepsTokens(
    val process: NativeStepsStatusTokens,
    val finish: NativeStepsStatusTokens,
    val error: NativeStepsStatusTokens,
    val wait: NativeStepsStatusTokens,
    val stepHeaderFontWeight: Int,
    val stepHeaderFontSizeSmall: TextUnit,
    val stepHeaderFontSizeMedium: TextUnit,
    val indicatorIndexFontSizeSmall: TextUnit,
    val indicatorIndexFontSizeMedium: TextUnit,
    val indicatorSizeSmall: Dp,
    val indicatorSizeMedium: Dp,
    val indicatorIconSizeSmall: Dp,
    val indicatorIconSizeMedium: Dp,
    val indicatorBorderWidth: Dp,
    val splitorWidth: Dp,
    val splitorMarginHorizontal: Dp,
    val contentMarginLeft: Dp,
    val descriptionMarginTop: Dp,
    val verticalDescriptionMarginTop: Dp,
    val verticalItemMarginBottom: Dp,
    val verticalSplitorOvershoot: Dp,
    val descriptionFontSize: TextUnit,
    val descriptionLineHeight: TextUnit,
)

/**
 * @author ltty
 */
@Immutable
data class NativeLoadingBarTokens(
    val loadingColor: Color,
    val errorColor: Color,
    val height: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeCodeTokens(
    val textColor: Color,
    val fontSize: TextUnit,
    val fontWeightStrong: Int,
    val lineNumberTextColor: Color,
    val mono3: Color,
    val hue1: Color,
    val hue2: Color,
    val hue3: Color,
    val hue4: Color,
    val hue5: Color,
    val hue52: Color,
    val hue6: Color,
    val hue62: Color,
) {
    fun toHighlightColors(): NativeCodeHighlightColors = NativeCodeHighlightColors(
        text = textColor,
        comment = mono3,
        keyword = hue3,
        section = hue5,
        literal = hue1,
        string = hue4,
        builtIn = hue62,
        number = hue6,
        title = hue2,
    )
}

/**
 * @author ltty
 */
@Immutable
data class NativeLogTokens(
    val loaderFontSize: TextUnit,
    val loaderTextColor: Color,
    val loaderColor: Color,
    val loaderBorderColor: Color,
    val loaderBorderWidth: Dp,
    val loaderHeight: Dp,
    val loadingColor: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeQRCodeTokens(
    val borderRadius: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeCalendarTokens(
    val textColor: Color,
    val titleTextColor: Color,
    val dayTextColor: Color,
    val borderColor: Color,
    val borderRadius: Dp,
    val titleFontSize: TextUnit,
    val titleFontWeight: Int,
    val fontSize: TextUnit,
    val lineHeight: TextUnit,
    val dateColorCurrent: Color,
    val dateTextColorCurrent: Color,
    val cellColor: Color,
    val cellColorHover: Color,
    val barColor: Color,
    val height: Dp,
    val headerPaddingBottom: Dp,
    val cellPadding: Dp,
    val selectedBarHeight: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativePaginationTokens(
    val itemTextColor: Color,
    val itemTextColorHover: Color,
    val itemTextColorPressed: Color,
    val itemTextColorActive: Color,
    val itemTextColorDisabled: Color,
    val itemColor: Color,
    val itemColorHover: Color,
    val itemColorPressed: Color,
    val itemColorActive: Color,
    val itemColorActiveHover: Color,
    val itemColorDisabled: Color,
    val itemBorderColor: Color,
    val itemBorderColorHover: Color,
    val itemBorderColorPressed: Color,
    val itemBorderColorActive: Color,
    val itemBorderColorDisabled: Color,
    val buttonIconColor: Color,
    val buttonIconColorHover: Color,
    val buttonIconColorPressed: Color,
    val buttonColor: Color,
    val buttonColorHover: Color,
    val buttonColorPressed: Color,
    val buttonBorderColor: Color,
    val buttonBorderColorHover: Color,
    val buttonBorderColorPressed: Color,
    val itemBorderRadius: Dp,
    val itemSizeSmall: Dp,
    val itemSizeMedium: Dp,
    val itemSizeLarge: Dp,
    val itemFontSizeSmall: TextUnit,
    val itemFontSizeMedium: TextUnit,
    val itemFontSizeLarge: TextUnit,
    val itemPaddingHorizontal: Dp,
    val itemMargin: Dp,
    val buttonIconSizeSmall: Dp,
    val buttonIconSizeMedium: Dp,
    val buttonIconSizeLarge: Dp,
    val inputWidth: Dp,
    val selectWidth: Dp,
    val jumperTextColor: Color,
    val jumperTextColorDisabled: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTableTokens(
    val borderColor: Color,
    val borderRadius: Dp,
    val tdColor: Color,
    val tdColorStriped: Color,
    val tdTextColor: Color,
    val thColor: Color,
    val thTextColor: Color,
    val thFontWeight: Int,
    val fontSizeSmall: TextUnit,
    val fontSizeMedium: TextUnit,
    val fontSizeLarge: TextUnit,
    val lineHeight: TextUnit,
    val thPaddingSmall: Dp,
    val thPaddingMedium: Dp,
    val thPaddingLarge: Dp,
    val tdPaddingSmall: Dp,
    val tdPaddingMedium: Dp,
    val tdPaddingLarge: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeDataTableTokens(
    val borderColor: Color,
    val borderRadius: Dp,
    val thColor: Color,
    val thColorHover: Color,
    val thColorSorting: Color,
    val thTextColor: Color,
    val thFontWeight: Int,
    val thIconColor: Color,
    val thIconColorActive: Color,
    val tdColor: Color,
    val tdColorHover: Color,
    val tdColorStriped: Color,
    val tdColorSorting: Color,
    val tdTextColor: Color,
    val summaryColor: Color,
    val fixedColumnShadow: Color,
    val fontSizeSmall: TextUnit,
    val fontSizeMedium: TextUnit,
    val fontSizeLarge: TextUnit,
    val lineHeight: TextUnit,
    val thPaddingSmall: Dp,
    val thPaddingMedium: Dp,
    val thPaddingLarge: Dp,
    val tdPaddingSmall: Dp,
    val tdPaddingMedium: Dp,
    val tdPaddingLarge: Dp,
    val rowHeightSmall: Dp,
    val rowHeightMedium: Dp,
    val rowHeightLarge: Dp,
    val sorterSize: Dp,
    val filterSize: Dp,
    val emptyPadding: Dp,
    val paginationMarginTop: Dp,
    val actionPaddingHorizontal: Dp,
    val actionPaddingVertical: Dp,
    val loadingColor: Color,
    val loadingSize: Dp,
    val opacityLoading: Float,
)

/**
 * @author ltty
 */
@Immutable
data class NativeCollapseTokens(
    val textColor: Color,
    val dividerColor: Color,
    val titleTextColor: Color,
    val titleTextColorDisabled: Color,
    val arrowColor: Color,
    val arrowColorDisabled: Color,
    val fontSize: TextUnit,
    val titleFontSize: TextUnit,
    val titleFontWeight: Int,
    val itemMarginTop: Dp,
    val titlePaddingTop: Dp,
    val contentPaddingTop: Dp,
    val nestedIndent: Dp,
    val arrowSize: Dp,
    val arrowGap: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeListTokens(
    val textColor: Color,
    val color: Color,
    val colorHover: Color,
    val borderColor: Color,
    val borderRadius: Dp,
    val fontSize: TextUnit,
    val itemPaddingVertical: Dp,
    val itemPaddingHorizontal: Dp,
    val headerFooterPaddingVertical: Dp,
    val prefixMarginEnd: Dp,
    val suffixMarginStart: Dp,
    val dividerWidth: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeBadgeTokens(
    val color: Color,
    val colorInfo: Color,
    val colorSuccess: Color,
    val colorError: Color,
    val colorWarning: Color,
    val textColor: Color,
    val fontSize: TextUnit,
    val height: Dp,
    val dotSize: Dp,
    val paddingHorizontal: Dp,
    val borderRadius: Dp,
    val waveSpread: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeResultTokens(
    val textColor: Color,
    val titleTextColor: Color,
    val titleFontWeight: Int,
    val lineHeight: TextUnit,
    val iconColorInfo: Color,
    val iconColorSuccess: Color,
    val iconColorWarning: Color,
    val iconColorError: Color,
    val titleFontSizeSmall: TextUnit,
    val titleFontSizeMedium: TextUnit,
    val titleFontSizeLarge: TextUnit,
    val titleFontSizeHuge: TextUnit,
    val fontSizeSmall: TextUnit,
    val fontSizeMedium: TextUnit,
    val fontSizeLarge: TextUnit,
    val fontSizeHuge: TextUnit,
    val iconSizeSmall: Dp,
    val iconSizeMedium: Dp,
    val iconSizeLarge: Dp,
    val iconSizeHuge: Dp,
    val titleMarginTop: Dp,
    val descriptionMarginTop: Dp,
    val contentMarginTop: Dp,
    val footerMarginTop: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeProgressTokens(
    val fontSize: TextUnit,
    val fontSizeCircle: TextUnit,
    val lineInsideFontSize: TextUnit,
    val fontWeightCircle: Int,
    val railColor: Color,
    val railHeight: Dp,
    val lineInsideHeight: Dp,
    val lineBorderRadius: Dp,
    val lineInsideBorderRadius: Dp,
    val lineIndicatorGap: Dp,
    val lineInsideIndicatorPaddingHorizontal: Dp,
    val lineOuterTextWidth: Dp,
    val lineOuterTextPaddingStart: Dp,
    val lineOuterIconWidth: Dp,
    val circleSize: Dp,
    val multipleCircleSize: Dp,
    val iconSizeCircle: Dp,
    val iconSizeLine: Dp,
    val iconColor: Color,
    val iconColorInfo: Color,
    val iconColorSuccess: Color,
    val iconColorWarning: Color,
    val iconColorError: Color,
    val fillColor: Color,
    val fillColorInfo: Color,
    val fillColorSuccess: Color,
    val fillColorWarning: Color,
    val fillColorError: Color,
    val textColorCircle: Color,
    val textColorLineInner: Color,
    val textColorLineOuter: Color,
    val lineProcessingFrom: Color,
    val lineProcessingTo: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeAlertToneTokens(
    val color: Color,
    val borderColor: Color,
    val iconColor: Color,
    val titleTextColor: Color,
    val contentTextColor: Color,
    val closeIconColor: Color,
    val closeIconColorHover: Color,
    val closeIconColorPressed: Color,
    val closeColorHover: Color,
    val closeColorPressed: Color,
)

/**
 * @author ltty
 */
@Immutable
data class NativeAlertTokens(
    val defaultTone: NativeAlertToneTokens,
    val infoTone: NativeAlertToneTokens,
    val successTone: NativeAlertToneTokens,
    val warningTone: NativeAlertToneTokens,
    val errorTone: NativeAlertToneTokens,
    val fontSize: TextUnit,
    val lineHeight: TextUnit,
    val titleFontSize: TextUnit,
    val titleLineHeight: TextUnit,
    val titleFontWeight: Int,
    val borderRadius: Dp,
    val padding: Dp,
    val titleContentGap: Dp,
    val iconSize: Dp,
    val iconMarginStart: Dp,
    val iconMarginTop: Dp,
    val iconMarginEnd: Dp,
    val closeSize: Dp,
    val closeIconSize: Dp,
    val closeMarginTop: Dp,
    val closeMarginEnd: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTypographyTokens(
    val textColor: Color,
    val textColorDepth1: Color,
    val textColorDepth2: Color,
    val textColorDepth3: Color,
    val textColorPrimary: Color,
    val textColorInfo: Color,
    val textColorSuccess: Color,
    val textColorWarning: Color,
    val textColorError: Color,
    val codeTextColor: Color,
    val codeBackground: Color,
    val codeBorder: Color,
    val codeBorderRadius: Dp,
    val linkTextColor: Color,
    val paragraphFontSize: TextUnit,
    val paragraphLineHeight: TextUnit,
    val paragraphMarginTop: Dp,
    val paragraphMarginBottom: Dp,
    val headingTextColor: Color,
    val headingFontWeight: Int,
    val headingFontSize1: TextUnit,
    val headingFontSize2: TextUnit,
    val headingFontSize3: TextUnit,
    val headingFontSize4: TextUnit,
    val headingFontSize5: TextUnit,
    val headingFontSize6: TextUnit,
    val headingMarginTop1: Dp,
    val headingMarginTop2: Dp,
    val headingMarginTop3: Dp,
    val headingMarginTop4: Dp,
    val headingMarginTop5: Dp,
    val headingMarginTop6: Dp,
    val headingMarginBottom1: Dp,
    val headingMarginBottom2: Dp,
    val headingMarginBottom3: Dp,
    val headingMarginBottom4: Dp,
    val headingMarginBottom5: Dp,
    val headingMarginBottom6: Dp,
    val headingPrefixWidth1: Dp,
    val headingPrefixWidth2: Dp,
    val headingPrefixWidth3: Dp,
    val headingPrefixWidth4: Dp,
    val headingPrefixWidth5: Dp,
    val headingPrefixWidth6: Dp,
    val headingBarWidth1: Dp,
    val headingBarWidth2: Dp,
    val headingBarWidth3: Dp,
    val headingBarWidth4: Dp,
    val headingBarWidth5: Dp,
    val headingBarWidth6: Dp,
    val blockquoteTextColor: Color,
    val blockquotePrefixColor: Color,
    val blockquoteFontSize: TextUnit,
    val blockquoteLineHeight: TextUnit,
    val listTextColor: Color,
    val listFontSize: TextUnit,
    val listLineHeight: TextUnit,
    val listItemMarginTop: Dp,
    val listPaddingStart: Dp,
    val hrColor: Color,
    val strongFontWeight: Int,
)

/**
 * @author ltty
 */
@Immutable
data class NativeHeatmapTokens(
    val textColor: Color,
    val borderColor: Color,
    val minimumColor: Color,
    val activeColors: List<Color>,
    val loadingColorStart: Color,
    val loadingColorEnd: Color,
    val fontWeight: Int,
    val fontSizeSmall: TextUnit,
    val fontSizeMedium: TextUnit,
    val fontSizeLarge: TextUnit,
    val rectSizeSmall: Dp,
    val rectSizeMedium: Dp,
    val rectSizeLarge: Dp,
    val borderRadiusSmall: Dp,
    val borderRadiusMedium: Dp,
    val borderRadiusLarge: Dp,
    val xGapSmall: Dp,
    val xGapMedium: Dp,
    val xGapLarge: Dp,
    val yGapSmall: Dp,
    val yGapMedium: Dp,
    val yGapLarge: Dp,
    val weekLabelWidth: Dp,
    val weekLabelPaddingEnd: Dp,
    val monthLabelHeight: Dp,
    val monthLabelPaddingBottom: Dp,
    val footerMarginStart: Dp,
    val footerMarginTop: Dp,
    val indicatorGap: Dp,
)

/**
 * @author ltty
 */
@Immutable
data class NativeSemanticTokens(
    val button: NativeButtonTokens,
    val input: NativeInputTokens,
    val select: NativeSelectTokens,
    val tag: NativeTagTokens,
    val dropdown: NativeDropdownTokens,
    val menu: NativeMenuTokens,
    val switch: NativeSwitchTokens,
    val slider: NativeSliderTokens,
    val checkbox: NativeCheckboxTokens,
    val radio: NativeRadioTokens,
    val rate: NativeRateTokens,
    val tabs: NativeTabsTokens,
    val message: NativeMessageTokens,
    val notification: NativeNotificationTokens,
    val dialog: NativeDialogTokens,
    val modal: NativeModalTokens,
    val drawer: NativeDrawerTokens,
    val popover: NativePopoverTokens,
    val tooltip: NativeTooltipTokens,
    val popconfirm: NativePopconfirmTokens,
    val split: NativeSplitTokens,
    val tree: NativeTreeTokens,
    val transfer: NativeTransferTokens,
    val upload: NativeUploadTokens,
    val scrollbar: NativeScrollbarTokens,
    val card: NativeCardTokens,
    val skeleton: NativeSkeletonTokens,
    val carousel: NativeCarouselTokens,
    val gradientText: NativeGradientTextTokens,
    val highlight: NativeHighlightTokens,
    val pageHeader: NativePageHeaderTokens,
    val watermark: NativeWatermarkTokens,
    val backTop: NativeBackTopTokens,
    val floatButton: NativeFloatButtonTokens,
    val breadcrumb: NativeBreadcrumbTokens,
    val anchor: NativeAnchorTokens,
    val avatar: NativeAvatarTokens,
    val divider: NativeDividerTokens,
    val thing: NativeThingTokens,
    val descriptions: NativeDescriptionsTokens,
    val statistic: NativeStatisticTokens,
    val timeline: NativeTimelineTokens,
    val steps: NativeStepsTokens,
    val loadingBar: NativeLoadingBarTokens,
    val code: NativeCodeTokens,
    val log: NativeLogTokens,
    val qrCode: NativeQRCodeTokens,
    val calendar: NativeCalendarTokens,
    val pagination: NativePaginationTokens,
    val table: NativeTableTokens,
    val dataTable: NativeDataTableTokens,
    val collapse: NativeCollapseTokens,
    val list: NativeListTokens,
    val badge: NativeBadgeTokens,
    val result: NativeResultTokens,
    val progress: NativeProgressTokens,
    val alert: NativeAlertTokens,
    val typography: NativeTypographyTokens,
    val heatmap: NativeHeatmapTokens,
)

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

/** 内置浅色 palette，对应 Naive UI 的 lightTheme 语义。 */
val NativeLightPalette: NativePalette = LightPalette

/** 内置深色 palette，对应 Naive UI 的 darkTheme 语义。 */
val NativeDarkPalette: NativePalette = DarkPalette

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
    durationSlow = 1600,
)
