package xyz.labmem.compose.nativeui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

internal fun buildButtonToneTokens(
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
        ripple = accent,
        shadow = accent.copy(alpha = if (palette.isDark) 0.36f else 0.24f),
    )
}

internal fun buildButtonTokens(palette: NativePalette): NativeButtonTokens {
    val buttonBaseColor = if (palette.isDark) Color.Black else Color.White
    val infoHover = if (palette.isDark) Color(0xFF8ACBEC) else Color(0xFF4098FC)
    val infoPressed = if (palette.isDark) Color(0xFF66AFD3) else Color(0xFF1060C9)
    val warningHover = if (palette.isDark) Color(0xFFF5D599) else Color(0xFFFFB040)
    val warningPressed = if (palette.isDark) Color(0xFFE6C260) else Color(0xFFC97C10)
    val errorHover = if (palette.isDark) Color(0xFFE98B8B) else Color(0xFFDE576D)
    val errorPressed = if (palette.isDark) Color(0xFFE57272) else Color(0xFFAB1F3F)
    val defaultSecondaryBackground = if (palette.isDark) {
        NativeInteractionColors(
            rest = Color(0x14FFFFFF),
            hover = Color(0x1FFFFFFF),
            pressed = Color(0x14FFFFFF),
        )
    } else {
        NativeInteractionColors(
            rest = Color(0x0D2E3338),
            hover = Color(0x172E3338),
            pressed = Color(0x212E3338),
        )
    }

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
            onSolid = buttonBaseColor,
            palette = palette,
        ),
        infoTone = buildButtonToneTokens(
            accent = palette.info,
            accentHover = infoHover,
            accentPressed = infoPressed,
            onSolid = buttonBaseColor,
            palette = palette,
        ),
        successTone = buildButtonToneTokens(
            accent = palette.success,
            accentHover = palette.primaryHover,
            accentPressed = palette.primaryPressed,
            onSolid = buttonBaseColor,
            palette = palette,
        ),
        warningTone = buildButtonToneTokens(
            accent = palette.warning,
            accentHover = warningHover,
            accentPressed = warningPressed,
            onSolid = buttonBaseColor,
            palette = palette,
        ),
        errorTone = buildButtonToneTokens(
            accent = palette.error,
            accentHover = errorHover,
            accentPressed = errorPressed,
            onSolid = buttonBaseColor,
            palette = palette,
        ),
        defaultSolidBackground = defaultSecondaryBackground,
        defaultSolidBorder = NativeInteractionColors(
            rest = palette.border,
            hover = palette.primaryHover,
            pressed = palette.primaryPressed,
        ),
        defaultSolidText = NativeInteractionColors(
            rest = palette.text,
            hover = palette.primaryHover,
            pressed = palette.primaryPressed,
        ),
        disabledSolidBackground = if (palette.isDark) Color(0x14FFFFFF) else Color(0x0D2E3338),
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

internal fun buildInputTokens(palette: NativePalette): NativeInputTokens {
    val borderRest = if (palette.isDark) Color.Transparent else palette.border
    val borderDisabled = if (palette.isDark) Color.Transparent else palette.border
    val background = if (palette.isDark) Color(0x1AFFFFFF) else Color(0xFFFFFFFF)
    val backgroundHover = if (palette.isDark) Color(0x24FFFFFF) else Color(0xFFFFFFFF)
    val backgroundDisabled = if (palette.isDark) Color(0x0FFFFFFF) else Color(0xFFFAFAFC)

    return NativeInputTokens(
        border = borderRest,
        borderHover = palette.primaryHover,
        borderDisabled = borderDisabled,
        background = background,
        backgroundHover = backgroundHover,
        backgroundDisabled = backgroundDisabled,
        hoverOutline = palette.primaryHover.copy(alpha = if (palette.isDark) 0.56f else 0.32f),
        focusRing = palette.primary.copy(alpha = if (palette.isDark) 0.30f else 0.20f),
        clearBackground = NativeInteractionColors(
            rest = if (palette.isDark) Color(0xFF616166) else Color(0xFFC0C4CC),
            hover = if (palette.isDark) Color(0xFF7A7A80) else Color(0xFF909399),
            pressed = if (palette.isDark) Color(0xFF4F4F55) else Color(0xFF606266),
        ),
        clearIcon = NativeInteractionColors(
            rest = Color.White,
            hover = Color.White,
            pressed = Color.White,
        ),
    )
}

internal fun buildSelectTokens(palette: NativePalette): NativeSelectTokens {
    return NativeSelectTokens(
        menuBackground = if (palette.isDark) Color(0xFF48484E) else Color(0xFFFFFFFF),
        menuBorder = palette.border,
        optionHover = if (palette.isDark) {
            Color(0x17FFFFFF)
        } else {
            palette.cardPressed
        },
        optionSelectedBackground = if (palette.isDark) {
            Color(0x1FFFFFFF)
        } else {
            palette.primary.copy(alpha = 0.14f)
        },
        optionSelectedText = if (palette.isDark) palette.text else palette.primaryPressed,
        optionDisabledText = palette.textDisabled,
        tagBackground = if (palette.isDark) Color(0xFF333336) else Color(0xFFEEEEEE),
        tagBorder = palette.border,
        tagText = palette.text,
        groupText = palette.textMuted,
        emptyText = palette.textMuted,
        fontSizeTiny = 12.sp,
        fontSizeSmall = 14.sp,
        fontSizeMedium = 14.sp,
        fontSizeLarge = 15.sp,
        menuFontSizeTiny = 12.sp,
        menuFontSizeSmall = 14.sp,
        menuFontSizeMedium = 14.sp,
        menuFontSizeLarge = 15.sp,
        paddingSingleStart = 12.dp,
        paddingSingleEnd = 26.dp,
        paddingMultipleStart = 12.dp,
        paddingMultipleEnd = 26.dp,
        paddingMultipleTop = 3.dp,
        paddingMultipleBottom = 0.dp,
        suffixRight = 10.dp,
        suffixReservedWidth = 26.dp,
        arrowSize = 16.dp,
        clearSize = 16.dp,
        menuVerticalPadding = 4.dp,
        menuOptionHorizontalPadding = 12.dp,
        menuOptionCheckExtraWidth = 20.dp,
        menuOptionBackgroundInset = 4.dp,
        menuMaxOptionCount = 7.6f,
        loadingSize = 18.dp,
        loadingPaddingHorizontal = 32.dp,
        loadingPaddingVertical = 12.dp,
        headerActionPaddingHorizontal = 12.dp,
        headerActionPaddingVertical = 8.dp,
    )
}

private fun nativeTagToneTokens(
    color: Color,
    colorBordered: Color,
    border: Color,
    text: Color,
    closeIcon: Color,
    closeIconHover: Color,
    closeIconPressed: Color,
    closeColorHover: Color,
    closeColorPressed: Color,
): NativeTagTypeTokens {
    return NativeTagTypeTokens(
        color = color,
        colorBordered = colorBordered,
        border = border,
        text = text,
        closeIcon = closeIcon,
        closeIconHover = closeIconHover,
        closeIconPressed = closeIconPressed,
        closeColorHover = closeColorHover,
        closeColorPressed = closeColorPressed,
    )
}

internal fun buildTagTokens(palette: NativePalette): NativeTagTokens {
    val baseColor = if (palette.isDark) Color.Black else Color.White
    val defaultCloseIcon = if (palette.isDark) Color.White.copy(alpha = 0.52f) else Color(0xFF595959)
    val defaultCloseIconHover = if (palette.isDark) Color.White.copy(alpha = 0.72f) else Color(0xFF262626)
    val defaultCloseIconPressed = if (palette.isDark) Color.White.copy(alpha = 0.52f) else Color(0xFF595959)
    val closeColorHover = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.09f)
    val closeColorPressed = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.13f)
    fun typed(
        tone: Color,
        colorAlpha: Float,
        colorBorderedAlpha: Float,
        borderAlpha: Float,
        closeColorHoverAlpha: Float = 0.12f,
        closeColorPressedAlpha: Float = 0.18f,
        closeIconColor: Color = tone,
    ): NativeTagTypeTokens {
        return nativeTagToneTokens(
            color = tone.copy(alpha = colorAlpha),
            colorBordered = if (palette.isDark) Color.Transparent else tone.copy(alpha = colorBorderedAlpha),
            border = tone.copy(alpha = borderAlpha),
            text = tone,
            closeIcon = closeIconColor,
            closeIconHover = closeIconColor,
            closeIconPressed = closeIconColor,
            closeColorHover = tone.copy(alpha = closeColorHoverAlpha),
            closeColorPressed = tone.copy(alpha = closeColorPressedAlpha),
        )
    }
    val typedAlpha = if (palette.isDark) 0.16f else 0.12f
    val warningAlpha = if (palette.isDark) 0.16f else 0.15f
    return NativeTagTokens(
        default = nativeTagToneTokens(
            color = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFEEEEEE),
            colorBordered = if (palette.isDark) Color.Transparent else Color(0xFFFAFAFC),
            border = palette.border,
            text = palette.text,
            closeIcon = defaultCloseIcon,
            closeIconHover = defaultCloseIconHover,
            closeIconPressed = defaultCloseIconPressed,
            closeColorHover = closeColorHover,
            closeColorPressed = closeColorPressed,
        ),
        primary = typed(
            tone = palette.primary,
            colorAlpha = typedAlpha,
            colorBorderedAlpha = if (palette.isDark) 0f else 0.10f,
            borderAlpha = 0.30f,
            closeIconColor = if (palette.isDark) palette.primary.copy(alpha = 0.70f) else palette.primary,
            closeColorHoverAlpha = if (palette.isDark) 0.16f else 0.12f,
            closeColorPressedAlpha = if (palette.isDark) 0.12f else 0.18f,
        ),
        info = typed(
            tone = palette.info,
            colorAlpha = typedAlpha,
            colorBorderedAlpha = if (palette.isDark) 0f else 0.10f,
            borderAlpha = 0.30f,
            closeIconColor = if (palette.isDark) palette.info.copy(alpha = 0.70f) else palette.info,
            closeColorHoverAlpha = if (palette.isDark) 0.16f else 0.12f,
            closeColorPressedAlpha = if (palette.isDark) 0.12f else 0.18f,
        ),
        success = typed(
            tone = palette.success,
            colorAlpha = typedAlpha,
            colorBorderedAlpha = if (palette.isDark) 0f else 0.10f,
            borderAlpha = 0.30f,
            closeIconColor = if (palette.isDark) palette.success.copy(alpha = 0.70f) else palette.success,
            closeColorHoverAlpha = if (palette.isDark) 0.16f else 0.12f,
            closeColorPressedAlpha = if (palette.isDark) 0.12f else 0.18f,
        ),
        warning = typed(
            tone = palette.warning,
            colorAlpha = warningAlpha,
            colorBorderedAlpha = if (palette.isDark) 0f else 0.12f,
            borderAlpha = if (palette.isDark) 0.30f else 0.35f,
            closeIconColor = if (palette.isDark) palette.warning.copy(alpha = 0.70f) else palette.warning,
            closeColorHoverAlpha = if (palette.isDark) 0.16f else 0.12f,
            closeColorPressedAlpha = if (palette.isDark) 0.11f else 0.18f,
        ),
        error = typed(
            tone = palette.error,
            colorAlpha = if (palette.isDark) 0.16f else 0.10f,
            colorBorderedAlpha = if (palette.isDark) 0f else 0.08f,
            borderAlpha = if (palette.isDark) 0.30f else 0.23f,
            closeIconColor = if (palette.isDark) palette.error.copy(alpha = 0.70f) else palette.error,
            closeColorHoverAlpha = if (palette.isDark) 0.16f else 0.12f,
            closeColorPressedAlpha = if (palette.isDark) 0.12f else 0.18f,
        ),
        checkableText = NativeInteractionColors(
            rest = palette.text,
            hover = palette.text,
            pressed = palette.text,
        ),
        checkedText = baseColor,
        checkableBackground = NativeInteractionColors(
            rest = Color.Transparent,
            hover = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color(0x172E3338),
            pressed = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0x212E3338),
        ),
        checkedBackground = NativeInteractionColors(
            rest = palette.primary,
            hover = palette.primaryHover,
            pressed = palette.primaryPressed,
        ),
        disabledOpacity = if (palette.isDark) 0.38f else 0.5f,
        borderRadius = 3.dp,
        closeBorderRadius = 3.dp,
        fontWeightStrong = 600,
        heightTiny = 16.dp,
        heightSmall = 22.dp,
        heightMedium = 28.dp,
        heightLarge = 34.dp,
        fontSizeTiny = 12.sp,
        fontSizeSmall = 12.sp,
        fontSizeMedium = 14.sp,
        fontSizeLarge = 14.sp,
        closeSizeTiny = 16.dp,
        closeSizeSmall = 16.dp,
        closeSizeMedium = 18.dp,
        closeSizeLarge = 18.dp,
        closeIconSizeTiny = 12.dp,
        closeIconSizeSmall = 12.dp,
        closeIconSizeMedium = 14.dp,
        closeIconSizeLarge = 14.dp,
    )
}

internal fun buildDropdownTokens(palette: NativePalette): NativeDropdownTokens {
    return NativeDropdownTokens(
        menuBackground = if (palette.isDark) Color(0xFF48484E) else Color(0xFFFFFFFF),
        menuBorder = palette.border,
        optionHover = if (palette.isDark) Color(0x1AFFFFFF) else palette.cardPressed,
        optionActive = if (palette.isDark) palette.primary.copy(alpha = 0.16f) else palette.primary.copy(alpha = 0.10f),
        optionText = palette.text,
        optionTextActive = if (palette.isDark) Color(0xFFFFFFFF) else palette.primaryPressed,
        optionTextChildActive = if (palette.isDark) Color(0xFFECECF1) else palette.primaryPressed,
        optionTextDisabled = palette.textDisabled,
        groupText = palette.textMuted,
        divider = if (palette.isDark) Color(0x2BFFFFFF) else palette.border,
        chevron = palette.textMuted,
        invertedMenuBackground = Color(0xFF1D1D22),
        invertedMenuBorder = Color(0x2BFFFFFF),
        invertedOptionHover = Color(0x26FFFFFF),
        invertedOptionActive = palette.primary.copy(alpha = 0.24f),
        invertedOptionText = Color(0xFFECECF1),
        invertedOptionTextActive = Color(0xFFFFFFFF),
        invertedOptionTextChildActive = Color(0xFFECECF1),
        invertedOptionTextDisabled = Color(0xFF888890),
        invertedGroupText = Color(0xFFADADB5),
        invertedDivider = Color(0x2BFFFFFF),
        invertedChevron = Color(0xFFB9BAC2),
    )
}

internal fun buildMenuTokens(palette: NativePalette): NativeMenuTokens {
    return NativeMenuTokens(
        background = Color.Transparent,
        border = Color.Transparent,
        itemHover = if (palette.isDark) Color(0x1AFFFFFF) else palette.cardPressed,
        itemActive = if (palette.isDark) palette.primary.copy(alpha = 0.15f) else palette.primary.copy(alpha = 0.10f),
        itemText = palette.text,
        itemTextActive = palette.primary,
        itemTextDisabled = palette.textDisabled,
        groupText = palette.textMuted,
        divider = if (palette.isDark) Color(0x2BFFFFFF) else palette.border,
        expandIcon = palette.textMuted,
        invertedBackground = Color(0xFF1D1D22),
        invertedBorder = Color(0x2BFFFFFF),
        invertedItemHover = Color(0x26FFFFFF),
        invertedItemActive = if (palette.isDark) palette.primarySuppl else palette.primary,
        invertedItemText = Color(0xFFBBBBBB),
        invertedItemTextActive = Color(0xFFFFFFFF),
        invertedItemTextDisabled = Color(0xFFBBBBBB),
        invertedGroupText = Color(0xFFAAAAAA),
        invertedDivider = Color(0x2BFFFFFF),
        invertedExpandIcon = Color(0xFFBBBBBB),
    )
}

internal fun buildTabsTokens(palette: NativePalette): NativeTabsTokens {
    return NativeTabsTokens(
        lineHoverIndicator = if (palette.isDark) {
            palette.primaryHover.copy(alpha = 0.74f)
        } else {
            palette.primaryHover.copy(alpha = 0.62f)
        },
        lineSelectedIndicator = palette.primary,
        segmentTrackBackground = if (palette.isDark) Color(0x1AFFFFFF) else Color(0xFFF7F7FA),
        segmentTrackBorder = if (palette.isDark) Color(0x17FFFFFF) else Color(0xFFEFEFF5),
        segmentPillBackground = if (palette.isDark) Color(0x1AFFFFFF) else Color(0xFFFFFFFF),
        segmentPillBorder = if (palette.isDark) {
            Color(0x2BFFFFFF)
        } else {
            Color(0xFFE0E0E6)
        },
        segmentActiveText = palette.text,
        segmentHoverBackground = if (palette.isDark) {
            Color(0x14FFFFFF)
        } else {
            Color(0x0D2E3338)
        },
    )
}

internal fun buildSwitchTokens(palette: NativePalette): NativeSwitchTokens {
    return NativeSwitchTokens(
        rail = NativeInteractionColors(
            rest = if (palette.isDark) Color(0x33FFFFFF) else Color(0x24000000),
            hover = if (palette.isDark) Color(0x33FFFFFF) else Color(0x24000000),
            pressed = if (palette.isDark) Color(0x33FFFFFF) else Color(0x24000000),
        ),
        railActive = NativeInteractionColors(
            rest = if (palette.isDark) palette.primarySuppl else palette.primary,
            hover = if (palette.isDark) palette.primarySuppl else palette.primary,
            pressed = if (palette.isDark) palette.primarySuppl else palette.primary,
        ),
        railDisabled = if (palette.isDark) Color(0x33FFFFFF) else Color(0x24000000),
        railBorder = Color.Transparent,
        railBorderActive = Color.Transparent,
        railBorderDisabled = Color.Transparent,
        focusRing = palette.primary.copy(alpha = if (palette.isDark) 0.30f else 0.20f),
        button = Color(0xFFFFFFFF),
        buttonBorder = if (palette.isDark) Color(0x29000000) else Color(0x22000000),
        buttonDisabled = Color(0xFFFFFFFF),
        buttonIcon = if (palette.isDark) palette.card else palette.textMuted,
        loading = if (palette.isDark) palette.primarySuppl else palette.primary,
        text = if (palette.isDark) palette.text else Color.White,
        textActive = Color(0xFFFFFFFF),
        textDisabled = palette.textDisabled,
    )
}

internal fun buildCheckboxTokens(palette: NativePalette): NativeCheckboxTokens {
    return NativeCheckboxTokens(
        box = NativeInteractionColors(
            rest = if (palette.isDark) Color.Transparent else palette.card,
            hover = if (palette.isDark) Color.Transparent else palette.card,
            pressed = if (palette.isDark) Color.Transparent else palette.card,
        ),
        boxChecked = NativeInteractionColors(
            rest = palette.primary,
            hover = palette.primary,
            pressed = palette.primary,
        ),
        boxDisabled = if (palette.isDark) Color(0x0FFFFFFF) else Color(0xFFFAFAFC),
        border = NativeInteractionColors(
            rest = palette.border,
            hover = palette.primary,
            pressed = palette.primary,
        ),
        borderChecked = NativeInteractionColors(
            rest = palette.primary,
            hover = palette.primary,
            pressed = palette.primary,
        ),
        borderDisabled = palette.border,
        focusRing = palette.primary.copy(alpha = 0.30f),
        mark = if (palette.isDark) palette.card else Color.White,
        markDisabled = palette.textDisabled,
        label = palette.text,
        labelDisabled = palette.textDisabled,
    )
}

internal fun buildRadioTokens(palette: NativePalette): NativeRadioTokens {
    val buttonBackground = if (palette.isDark) {
        NativeInteractionColors(
            rest = Color.Transparent,
            hover = Color.Transparent,
            pressed = Color.Transparent,
        )
    } else {
        NativeInteractionColors(
            rest = Color(0xFFFFFFFF),
            hover = Color(0xFFFFFFFF),
            pressed = Color(0xFFFFFFFF),
        )
    }
    val buttonBackgroundChecked = if (palette.isDark) palette.primary else buttonBackground.rest
    val buttonBorderRest = if (palette.isDark) Color.White.copy(alpha = 0.10f) else palette.border
    val buttonBorderHover = if (palette.isDark) palette.primary else palette.border
    val buttonTextChecked = if (palette.isDark) Color.Black else palette.primary
    val dotBackground = if (palette.isDark) Color.Transparent else palette.card
    return NativeRadioTokens(
        dotBackground = NativeInteractionColors(
            rest = dotBackground,
            hover = dotBackground,
            pressed = dotBackground,
        ),
        dotBackgroundChecked = NativeInteractionColors(
            rest = dotBackground,
            hover = dotBackground,
            pressed = dotBackground,
        ),
        dotBorder = NativeInteractionColors(
            rest = palette.border,
            hover = palette.primary,
            pressed = palette.primary,
        ),
        dotBorderChecked = NativeInteractionColors(
            rest = palette.primary,
            hover = palette.primary,
            pressed = palette.primary,
        ),
        dotBackgroundDisabled = if (palette.isDark) Color(0x0FFFFFFF) else Color(0xFFFAFAFC),
        dotBorderDisabled = palette.border,
        dotInner = palette.primary,
        dotInnerDisabled = palette.border,
        focusRing = palette.primary.copy(alpha = if (palette.isDark) 0.30f else 0.20f),
        label = palette.text,
        labelDisabled = palette.textDisabled,
        buttonBackground = buttonBackground,
        buttonBackgroundChecked = NativeInteractionColors(
            rest = buttonBackgroundChecked,
            hover = buttonBackgroundChecked,
            pressed = buttonBackgroundChecked,
        ),
        buttonBorder = NativeInteractionColors(
            rest = buttonBorderRest,
            hover = buttonBorderHover,
            pressed = buttonBorderHover,
        ),
        buttonBorderChecked = NativeInteractionColors(
            rest = palette.primary,
            hover = palette.primary,
            pressed = palette.primary,
        ),
        buttonText = NativeInteractionColors(
            rest = palette.text,
            hover = palette.primary,
            pressed = palette.primary,
        ),
        buttonTextChecked = NativeInteractionColors(
            rest = buttonTextChecked,
            hover = buttonTextChecked,
            pressed = buttonTextChecked,
        ),
        buttonBackgroundDisabled = if (palette.isDark) Color(0x0FFFFFFF) else Color(0xFFF5F5F7),
        buttonBorderDisabled = buttonBorderRest,
        buttonTextDisabled = palette.textDisabled,
    )
}

internal fun buildRateTokens(palette: NativePalette): NativeRateTokens {
    return NativeRateTokens(
        itemColor = if (palette.isDark) Color(0x33FFFFFF) else Color(0x24000000),
        itemColorActive = if (palette.isDark) Color(0xFFCCAA33) else Color(0xFFFFCC33),
        itemSizeSmall = 16.dp,
        itemSizeMedium = 20.dp,
        itemSizeLarge = 24.dp,
    )
}

internal fun buildSliderTokens(palette: NativePalette): NativeSliderTokens {
    return NativeSliderTokens(
        rail = NativeInteractionColors(
            rest = if (palette.isDark) Color(0x24FFFFFF) else Color(0x14000000),
            hover = if (palette.isDark) Color(0x24FFFFFF) else Color(0x14000000),
            pressed = if (palette.isDark) Color(0x1FFFFFFF) else Color(0x18000000),
        ),
        railDisabled = if (palette.isDark) Color(0x14FFFFFF) else Color(0x12000000),
        fill = NativeInteractionColors(
            rest = if (palette.isDark) palette.primarySuppl else palette.primary,
            hover = if (palette.isDark) palette.primarySuppl else palette.primary,
            pressed = palette.primaryPressed,
        ),
        fillDisabled = if (palette.isDark) palette.primarySuppl.copy(alpha = 0.42f) else palette.primary.copy(alpha = 0.36f),
        disabledOpacity = if (palette.isDark) 0.38f else 0.5f,
        thumbBackground = Color(0xFFFFFFFF),
        thumbBorder = NativeInteractionColors(
            rest = if (palette.isDark) Color(0x24FFFFFF) else Color(0x24000000),
            hover = if (palette.isDark) Color(0x24FFFFFF) else Color(0x24000000),
            pressed = if (palette.isDark) Color(0x38FFFFFF) else Color(0x38000000),
        ),
        thumbDisabledBackground = if (palette.isDark) Color(0xFFD6D6DB) else Color(0xFFF4F5F7),
        thumbDisabledBorder = palette.border,
        focusRing = palette.primary.copy(alpha = if (palette.isDark) 0.30f else 0.22f),
        tooltipBackground = if (palette.isDark) Color(0xFF48484E) else Color(0xFF1F1F23),
        tooltipBorder = if (palette.isDark) Color(0x2BFFFFFF) else Color.Transparent,
        tooltipText = Color.White,
        mark = if (palette.isDark) Color(0x52FFFFFF) else Color(0x33000000),
        markActive = if (palette.isDark) palette.primaryHover else palette.primary,
        markDisabled = palette.textDisabled,
        markText = palette.textMuted,
        markTextActive = if (palette.isDark) palette.text else palette.primaryPressed,
        markTextDisabled = palette.textDisabled,
    )
}

internal fun buildMessageTypeTokens(palette: NativePalette, accent: Color): NativeMessageTypeTokens {
    return NativeMessageTypeTokens(
        border = accent.copy(alpha = if (palette.isDark) 0.64f else 0.42f),
        background = if (palette.isDark) Color(0xFF48484E) else Color(0xFFFFFFFF),
        iconBackground = accent.copy(alpha = if (palette.isDark) 0.34f else 0.20f),
        icon = accent,
    )
}

internal fun buildMessageTokens(palette: NativePalette): NativeMessageTokens {
    return NativeMessageTokens(
        info = buildMessageTypeTokens(palette, palette.info),
        success = buildMessageTypeTokens(palette, palette.success),
        warning = buildMessageTypeTokens(palette, palette.warning),
        error = buildMessageTypeTokens(palette, palette.error),
        closeIcon = palette.textMuted,
        closeIconHover = palette.text,
    )
}

internal fun buildNotificationTypeTokens(
    palette: NativePalette,
    accent: Color?,
): NativeNotificationTypeTokens {
    val cardBackground = if (palette.isDark) Color(0xFF48484E) else Color(0xFFFFFFFF)
    return if (accent == null) {
        NativeNotificationTypeTokens(
            border = palette.border,
            background = cardBackground,
            iconBackground = if (palette.isDark) Color(0x1AFFFFFF) else Color(0xFFF3F3F5),
            icon = palette.textMuted,
        )
    } else {
        NativeNotificationTypeTokens(
            border = accent.copy(alpha = if (palette.isDark) 0.56f else 0.40f),
            background = cardBackground,
            iconBackground = accent.copy(alpha = if (palette.isDark) 0.24f else 0.16f),
            icon = accent,
        )
    }
}

internal fun buildNotificationTokens(palette: NativePalette): NativeNotificationTokens {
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

internal fun buildDialogTokens(palette: NativePalette): NativeDialogTokens {
    return NativeDialogTokens(
        mask = if (palette.isDark) Color(0x99000000) else Color(0x66000000),
        panelBackground = if (palette.isDark) Color(0xFF2C2C32) else Color(0xFFFFFFFF),
        panelBorder = if (palette.isDark) Color(0x17FFFFFF) else Color(0xFFEFEFF5),
        panelShadow = palette.shadow,
        closeBackgroundHover = if (palette.isDark) Color(0x1FFFFFFF) else Color(0x17000000),
        closeBorderHover = Color.Transparent,
        closeIcon = palette.textMuted,
        closeIconHover = palette.text,
    )
}

internal fun buildModalTokens(palette: NativePalette): NativeModalTokens {
    return NativeModalTokens(
        maskColor = Color.Black.copy(alpha = 0.40f),
        color = if (palette.isDark) Color(0xFF2C2C32) else Color.White,
        textColor = palette.text,
        boxShadow = palette.shadow,
    )
}

internal fun buildDrawerTokens(palette: NativePalette): NativeDrawerTokens {
    return NativeDrawerTokens(
        maskColor = Color.Black.copy(alpha = 0.30f),
        color = if (palette.isDark) Color(0xFF2C2C32) else Color.White,
        textColor = palette.textMuted,
        titleTextColor = palette.text,
        boxShadow = palette.shadow,
        dividerColor = palette.border,
        closeIconColor = palette.textMuted,
        closeIconColorHover = palette.text,
        closeIconColorPressed = palette.text,
        closeColorHover = if (palette.isDark) Color(0x1FFFFFFF) else Color(0x17000000),
        closeColorPressed = if (palette.isDark) Color(0x2EFFFFFF) else Color(0x26000000),
        resizableTriggerColorHover = palette.primaryHover,
        borderRadius = 3.dp,
        bodyPaddingVertical = 16.dp,
        bodyPaddingHorizontal = 24.dp,
        headerPaddingVertical = 16.dp,
        headerPaddingHorizontal = 24.dp,
        footerPaddingVertical = 16.dp,
        footerPaddingHorizontal = 24.dp,
        titleFontSize = 18.sp,
        titleFontWeight = 600,
        closeSize = 22.dp,
        closeIconSize = 18.dp,
        closeBorderRadius = 3.dp,
        lineHeight = 1.6f,
    )
}

internal fun buildPopoverTokens(palette: NativePalette): NativePopoverTokens {
    return NativePopoverTokens(
        color = if (palette.isDark) Color(0xFF48484E) else Color(0xFFFFFFFF),
        textColor = palette.textMuted,
        dividerColor = if (palette.isDark) Color(0x2BFFFFFF) else Color(0xFFEFEFF5),
        boxShadow = Color.Black,
        borderRadius = 3.dp,
        fontSize = 14.sp,
        paddingHorizontal = 14.dp,
        paddingVertical = 8.dp,
        space = 6.dp,
        spaceArrow = 10.dp,
        arrowHeight = 6.dp,
        arrowOffset = 10.dp,
        arrowOffsetVertical = 10.dp,
    )
}

internal fun buildTooltipTokens(palette: NativePalette): NativeTooltipTokens {
    return NativeTooltipTokens(
        color = if (palette.isDark) Color(0xFF48484E) else Color(0xFF262626),
        textColor = if (palette.isDark) palette.textMuted else Color.White,
        boxShadow = Color.Black,
        borderRadius = 3.dp,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        paddingHorizontal = 14.dp,
        paddingVertical = 8.dp,
        space = 6.dp,
        spaceArrow = 10.dp,
        arrowHeight = 6.dp,
    )
}

internal fun buildPopconfirmTokens(palette: NativePalette): NativePopconfirmTokens {
    return NativePopconfirmTokens(
        fontSize = 14.sp,
        iconSize = 22.dp,
        iconColor = palette.warning,
        iconMarginEnd = 8.dp,
        actionMarginTop = 8.dp,
        actionButtonGap = 8.dp,
    )
}

internal fun buildSplitTokens(palette: NativePalette): NativeSplitTokens {
    return NativeSplitTokens(
        resizeTriggerColor = if (palette.isDark) {
            palette.border.copy(alpha = 0.72f)
        } else {
            palette.border.copy(alpha = 0.9f)
        },
        resizeTriggerColorHover = if (palette.isDark) {
            palette.primaryHover.copy(alpha = 0.92f)
        } else {
            palette.primaryHover
        },
    )
}

internal fun buildTreeTokens(palette: NativePalette): NativeTreeTokens {
    return NativeTreeTokens(
        nodeHover = if (palette.isDark) Color(0x14FFFFFF) else Color(0xFFF3F3F5),
        nodePressed = if (palette.isDark) Color(0x1AFFFFFF) else Color(0xFFECECF1),
        nodeActive = if (palette.isDark) palette.primarySuppl.copy(alpha = 0.18f) else palette.primary.copy(alpha = 0.10f),
        arrow = palette.textMuted,
        text = palette.text,
        textDisabled = palette.textDisabled,
        loading = palette.primary,
        dropMark = palette.primary,
        line = palette.border,
    )
}

internal fun buildTransferTokens(palette: NativePalette): NativeTransferTokens {
    val closeIcon = if (palette.isDark) Color.White.copy(alpha = 0.52f) else Color(0xFF595959)
    val closeIconHover = if (palette.isDark) Color.White.copy(alpha = 0.72f) else Color(0xFF262626)
    return NativeTransferTokens(
        border = if (palette.isDark) Color.Transparent else palette.border,
        divider = palette.border,
        listBackground = if (palette.isDark) Color(0x1AFFFFFF) else palette.card,
        headerText = palette.text,
        headerTextDisabled = palette.textDisabled,
        headerExtraText = palette.textMuted,
        headerExtraTextDisabled = palette.textDisabled,
        itemText = palette.text,
        itemTextDisabled = palette.textDisabled,
        itemHover = if (palette.isDark) Color(0x17FFFFFF) else palette.cardPressed,
        closeBackgroundHover = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.09f),
        closeBackgroundPressed = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.13f),
        closeIcon = closeIcon,
        closeIconHover = closeIconHover,
        closeIconPressed = closeIcon,
    )
}

internal fun buildUploadTokens(palette: NativePalette): NativeUploadTokens {
    return NativeUploadTokens(
        draggerBackground = palette.cardAlt,
        draggerBorder = palette.border,
        draggerBorderHover = palette.primary,
        itemHover = palette.cardPressed,
        itemHoverError = palette.error.copy(alpha = if (palette.isDark) 0.12f else 0.06f),
        itemText = palette.textMuted,
        itemTextError = palette.error,
        itemTextSuccess = palette.success,
        itemIcon = palette.textMuted,
        imageCardBorder = palette.border,
        imageCardBorderError = palette.error,
    )
}

internal fun buildScrollbarTokens(palette: NativePalette): NativeScrollbarTokens {
    return NativeScrollbarTokens(
        width = 5.dp,
        height = 5.dp,
        borderRadius = 5.dp,
        color = if (palette.isDark) Color(0x66FFFFFF) else Color(0x40000000),
        colorHover = if (palette.isDark) Color(0x80FFFFFF) else Color(0x66000000),
    )
}

internal fun buildCardTokens(palette: NativePalette): NativeCardTokens {
    return NativeCardTokens(
        color = palette.card,
        colorEmbedded = if (palette.isDark) palette.card else palette.cardAlt,
        colorTarget = palette.primary,
        textColor = palette.textMuted,
        titleTextColor = palette.text,
        borderColor = palette.border,
        actionColor = palette.cardAlt,
        boxShadow = if (palette.isDark) Color.Black.copy(alpha = 0.36f) else Color.Black.copy(alpha = 0.13f),
        closeIconColor = palette.textMuted,
        closeIconColorHover = palette.text,
        closeIconColorPressed = palette.text,
        closeColorHover = if (palette.isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.06f),
        closeColorPressed = if (palette.isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.10f),
    )
}

internal fun buildSkeletonTokens(palette: NativePalette): NativeSkeletonTokens {
    return NativeSkeletonTokens(
        color = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color(0xFFEEEEEE),
        colorEnd = if (palette.isDark) Color.White.copy(alpha = 0.18f) else Color(0xFFDDDDDD),
        borderRadius = 3.dp,
        heightSmall = 28.dp,
        heightMedium = 34.dp,
        heightLarge = 40.dp,
    )
}

internal fun buildCarouselTokens(palette: NativePalette): NativeCarouselTokens {
    return NativeCarouselTokens(
        dotColor = Color.White.copy(alpha = 0.30f),
        dotColorActive = Color.White,
        dotColorFocus = Color.White.copy(alpha = 0.50f),
        dotSize = 8.dp,
        dotLineWidth = 16.dp,
        dotLineWidthActive = 24.dp,
        arrowColor = Color(0xFFEEEEEE),
        arrowBackground = Color.White.copy(alpha = 0.20f),
        arrowBackgroundHover = Color.White.copy(alpha = 0.30f),
        arrowSize = 28.dp,
        arrowIconSize = 18.dp,
        arrowBorderRadius = 8.dp,
    )
}

private fun gradientTextTone(palette: NativePalette, accent: Color, darkEnd: Color? = null): NativeGradientTextToneTokens {
    return if (palette.isDark) {
        NativeGradientTextToneTokens(
            colorStart = accent,
            colorEnd = darkEnd ?: accent.copy(alpha = 0.64f).compositeOver(palette.card),
        )
    } else {
        NativeGradientTextToneTokens(
            colorStart = accent.copy(alpha = 0.6f),
            colorEnd = accent,
        )
    }
}

internal fun buildGradientTextTokens(palette: NativePalette): NativeGradientTextTokens {
    return NativeGradientTextTokens(
        fontWeight = 500,
        rotateDegrees = 252f,
        primaryTone = gradientTextTone(palette, palette.primary, darkEnd = palette.primarySuppl),
        infoTone = gradientTextTone(palette, palette.info),
        successTone = gradientTextTone(palette, palette.success, darkEnd = palette.primarySuppl),
        warningTone = gradientTextTone(palette, palette.warning),
        errorTone = gradientTextTone(palette, palette.error),
    )
}

internal fun buildHighlightTokens(palette: NativePalette): NativeHighlightTokens {
    return if (palette.isDark) {
        NativeHighlightTokens(
            markColor = Color(0xFFFFD666),
            markTextColor = Color(0xFF1F1F1F),
        )
    } else {
        NativeHighlightTokens(
            markColor = Color(0xFFFFFF00),
            markTextColor = Color(0xFF1F1F1F),
        )
    }
}

internal fun buildPageHeaderTokens(palette: NativePalette): NativePageHeaderTokens {
    return NativePageHeaderTokens(
        textColor = palette.text,
        titleTextColor = palette.text,
        subtitleTextColor = palette.textMuted,
        backColor = palette.text,
        backColorHover = palette.primaryHover,
        backColorPressed = palette.primaryPressed,
        fontSize = 14.sp,
        titleFontSize = 18.sp,
        subtitleFontSize = 14.sp,
        backFontSize = 22.sp,
        titleFontWeight = 500,
        lineHeightRatio = 1.5f,
        backSize = 22.dp,
        headerMarginBottom = 20.dp,
        sectionMarginTop = 20.dp,
        backMarginEnd = 16.dp,
        avatarMarginEnd = 12.dp,
        titleMarginEnd = 16.dp,
    )
}

internal fun buildWatermarkTokens(palette: NativePalette): NativeWatermarkTokens {
    return NativeWatermarkTokens(
        fontColor = Color(0xFF808080).copy(alpha = 0.30f),
        fontFamily = null,
    )
}

internal fun buildBackTopTokens(palette: NativePalette): NativeBackTopTokens {
    val popoverColor = if (palette.isDark) Color(0xFF48484E) else palette.card
    return NativeBackTopTokens(
        color = popoverColor,
        textColor = palette.text,
        iconColor = palette.text,
        iconColorHover = palette.primaryHover,
        iconColorPressed = palette.primaryPressed,
        width = 44.dp,
        height = 44.dp,
        borderRadius = 22.dp,
        iconSize = 26.dp,
        fontSize = 14.sp,
        shadowBlur = 6.dp,
        shadowBlurHover = 8.dp,
        shadowColor = Color.Black.copy(alpha = 0.18f),
        shadowColorHover = Color.Black.copy(alpha = 0.24f),
        shadowColorPressed = Color.Black.copy(alpha = 0.24f),
    )
}

internal fun buildFloatButtonTokens(palette: NativePalette): NativeFloatButtonTokens {
    val popoverColor = if (palette.isDark) Color(0xFF48484E) else palette.card
    val buttonOverlayHover = if (palette.isDark) {
        Color.White.copy(alpha = 0.12f)
    } else {
        Color(0x172E3338)
    }
    val buttonOverlayPressed = if (palette.isDark) {
        Color.White.copy(alpha = 0.08f)
    } else {
        Color(0x212E3338)
    }
    return NativeFloatButtonTokens(
        color = popoverColor,
        colorHover = buttonOverlayHover,
        colorPressed = buttonOverlayPressed,
        colorPrimary = palette.primary,
        colorPrimaryHover = palette.primaryHover,
        colorPrimaryPressed = palette.primaryPressed,
        textColor = palette.text,
        textColorPrimary = if (palette.isDark) palette.body else Color.White,
        groupColor = popoverColor,
        groupButtonBorderColor = palette.border,
        borderRadiusSquare = 4.dp,
        fontSize = 18.sp,
        descriptionFontSize = 12.sp,
        descriptionLineHeight = 14.sp,
        width = 40.dp,
        height = 40.dp,
        bodyPaddingHorizontal = 4.dp,
        bodyPaddingVertical = 2.dp,
        bodyGap = 2.dp,
        menuGap = 16.dp,
        menuHiddenOffset = 8.dp,
        shadowElevation = 4.dp,
        shadowElevationHover = 6.dp,
        shadowColor = Color.Black.copy(alpha = if (palette.isDark) 0.12f else 0.16f),
        shadowColorHover = Color.Black.copy(alpha = if (palette.isDark) 0.18f else 0.24f),
        shadowColorPressed = Color.Black.copy(alpha = if (palette.isDark) 0.18f else 0.24f),
    )
}

internal fun buildBreadcrumbTokens(palette: NativePalette): NativeBreadcrumbTokens {
    return NativeBreadcrumbTokens(
        itemTextColor = palette.textMuted,
        itemTextColorHover = palette.text,
        itemTextColorPressed = palette.text,
        itemTextColorActive = palette.text,
        separatorColor = palette.textMuted,
        itemColorHover = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color(0x172E3338),
        itemColorPressed = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0x212E3338),
        fontSize = 14.sp,
        fontWeightActive = 400,
        itemLineHeightRatio = 1.25f,
        itemBorderRadius = 3.dp,
        itemPadding = 4.dp,
        separatorMarginHorizontal = 8.dp,
        iconSize = 18.dp,
    )
}

internal fun buildAnchorTokens(palette: NativePalette): NativeAnchorTokens {
    return NativeAnchorTokens(
        railColor = if (palette.isDark) Color.White.copy(alpha = 0.12f) else palette.border,
        railColorActive = palette.primary,
        linkColor = palette.primary.copy(alpha = 0.15f),
        linkTextColor = palette.textMuted,
        linkTextColorHover = palette.primaryHover,
        linkTextColorPressed = palette.primaryPressed,
        linkTextColorActive = palette.primary,
        linkFontSize = 13.sp,
        linkLineHeightRatio = 1.5f,
        linkPaddingStart = 16.dp,
        titlePaddingEnd = 16.dp,
        railWidth = 4.dp,
        linkBorderRadius = 3.dp,
        blockPaddingHorizontal = 8.dp,
        blockPaddingVertical = 2.dp,
        blockItemGap = 4.dp,
        nestedItemGap = 6.5.dp,
        activeBackgroundRadius = 10.5.dp,
    )
}

internal fun buildAvatarTokens(palette: NativePalette): NativeAvatarTokens {
    return NativeAvatarTokens(
        color = if (palette.isDark) Color.White.copy(alpha = 0.18f) else Color(0xFFE0E0E6),
        colorModal = if (palette.isDark) Color.White.copy(alpha = 0.18f) else Color(0xFFE0E0E6),
        colorPopover = if (palette.isDark) Color.White.copy(alpha = 0.18f) else Color(0xFFE0E0E6),
        textColor = Color.White,
        borderColor = palette.card,
        borderWidth = 2.dp,
        borderRadius = 3.dp,
        fontSize = 14.sp,
        heightSmall = 28.dp,
        heightMedium = 34.dp,
        heightLarge = 40.dp,
        groupGap = (-12).dp,
    )
}

internal fun buildDividerTokens(palette: NativePalette): NativeDividerTokens {
    return NativeDividerTokens(
        color = palette.border,
        textColor = palette.text,
        fontWeight = 600,
        fontSize = 16.sp,
        lineWidth = 1.dp,
        horizontalMarginTop = 24.dp,
        horizontalMarginBottom = 24.dp,
        titleMarginHorizontal = 12.dp,
        titleSideLineWidth = 28.dp,
        verticalHeight = 16.dp,
        verticalMarginHorizontal = 8.dp,
    )
}

internal fun buildThingTokens(palette: NativePalette): NativeThingTokens {
    return NativeThingTokens(
        textColor = palette.textMuted,
        titleTextColor = palette.text,
        titleFontWeight = 600,
        fontSize = 14.sp,
        titleFontSize = 16.sp,
        avatarMarginEnd = 12.dp,
        avatarMarginTop = 2.dp,
        headerToDescriptionGap = 4.dp,
        sectionMarginTop = 12.dp,
    )
}

internal fun buildDescriptionsTokens(palette: NativePalette): NativeDescriptionsTokens {
    return NativeDescriptionsTokens(
        titleTextColor = palette.text,
        thTextColor = palette.text,
        tdTextColor = palette.text,
        thColor = if (palette.isDark) {
            Color.White.copy(alpha = 0.06f).compositeOver(palette.card)
        } else {
            palette.cardAlt
        },
        tdColor = palette.card,
        borderColor = palette.border,
        borderRadius = 3.dp,
        thFontWeight = 600,
        borderedThFontWeight = 400,
        fontSizeSmall = 14.sp,
        fontSizeMedium = 14.sp,
        fontSizeLarge = 15.sp,
        titleFontSize = 18.sp,
        lineHeight = 1.6.em,
        headerMarginBottom = 16.dp,
        separatorMarginStart = 2.dp,
        separatorMarginEnd = 8.dp,
        inlineLabelMarginEnd = 14.dp,
        paddingSmall = 0.dp,
        paddingMedium = 0.dp,
        paddingLarge = 0.dp,
        contentPaddingBottomSmall = 8.dp,
        contentPaddingBottomMedium = 12.dp,
        contentPaddingBottomLarge = 16.dp,
        borderedPaddingVerticalSmall = 8.dp,
        borderedPaddingHorizontalSmall = 12.dp,
        borderedPaddingVerticalMedium = 12.dp,
        borderedPaddingHorizontalMedium = 16.dp,
        borderedPaddingVerticalLarge = 16.dp,
        borderedPaddingHorizontalLarge = 24.dp,
        borderWidth = 1.dp,
    )
}

internal fun buildStatisticTokens(palette: NativePalette): NativeStatisticTokens {
    return NativeStatisticTokens(
        labelTextColor = palette.textDisabled,
        valueTextColor = palette.textMuted,
        valuePrefixTextColor = palette.textMuted,
        valueSuffixTextColor = palette.textMuted,
        labelFontSize = 14.sp,
        valueFontSize = 24.sp,
        labelFontWeight = 400,
        valueFontWeight = 400,
        valueMarginTop = 4.dp,
        prefixMarginEnd = 4.dp,
        suffixMarginStart = 4.dp,
    )
}

private fun timelineTone(color: Color): NativeTimelineToneTokens {
    return NativeTimelineToneTokens(
        circleBorder = color,
        iconColor = color,
    )
}

internal fun buildTimelineTokens(palette: NativePalette): NativeTimelineTokens {
    return NativeTimelineTokens(
        defaultTone = timelineTone(palette.textDisabled),
        successTone = timelineTone(palette.success),
        errorTone = timelineTone(palette.error),
        warningTone = timelineTone(palette.warning),
        infoTone = timelineTone(palette.info),
        titleTextColor = palette.text,
        contentTextColor = palette.textMuted,
        metaTextColor = palette.textDisabled,
        lineColor = palette.border,
        titleFontWeight = 600,
        contentFontSize = 14.sp,
        titleFontSizeMedium = 14.sp,
        titleFontSizeLarge = 16.sp,
        iconSizeMedium = 14.dp,
        iconSizeLarge = 14.dp,
        titleMarginTopMedium = 0.dp,
        titleMarginTopLarge = (-2).dp,
        titleMarginBottom = 6.dp,
        lineWidth = 2.dp,
        timelineGap = 12.dp,
        metaMarginTop = 6.dp,
        itemMarginBottom = 20.dp,
        horizontalItemPaddingEnd = 40.dp,
        horizontalContentGap = 12.dp,
        dashedInterval = 10.dp,
    )
}

private fun stepsStatusTokens(
    indicatorTextColor: Color,
    indicatorBorderColor: Color,
    indicatorColor: Color,
    splitorColor: Color,
    headerTextColor: Color,
    descriptionTextColor: Color,
): NativeStepsStatusTokens {
    return NativeStepsStatusTokens(
        indicatorTextColor = indicatorTextColor,
        indicatorBorderColor = indicatorBorderColor,
        indicatorColor = indicatorColor,
        splitorColor = splitorColor,
        headerTextColor = headerTextColor,
        descriptionTextColor = descriptionTextColor,
    )
}

internal fun buildStepsTokens(palette: NativePalette): NativeStepsTokens {
    return NativeStepsTokens(
        process = stepsStatusTokens(
            indicatorTextColor = palette.card,
            indicatorBorderColor = palette.primary,
            indicatorColor = palette.primary,
            splitorColor = palette.textDisabled,
            headerTextColor = palette.text,
            descriptionTextColor = palette.textMuted,
        ),
        finish = stepsStatusTokens(
            indicatorTextColor = palette.primary,
            indicatorBorderColor = palette.primary,
            indicatorColor = Color.Transparent,
            splitorColor = palette.primary,
            headerTextColor = palette.textDisabled,
            descriptionTextColor = palette.textDisabled,
        ),
        error = stepsStatusTokens(
            indicatorTextColor = palette.error,
            indicatorBorderColor = palette.error,
            indicatorColor = Color.Transparent,
            splitorColor = palette.textDisabled,
            headerTextColor = palette.error,
            descriptionTextColor = palette.error,
        ),
        wait = stepsStatusTokens(
            indicatorTextColor = palette.textDisabled,
            indicatorBorderColor = palette.textDisabled,
            indicatorColor = Color.Transparent,
            splitorColor = palette.textDisabled,
            headerTextColor = palette.textDisabled,
            descriptionTextColor = palette.textDisabled,
        ),
        stepHeaderFontWeight = 600,
        stepHeaderFontSizeSmall = 14.sp,
        stepHeaderFontSizeMedium = 16.sp,
        indicatorIndexFontSizeSmall = 14.sp,
        indicatorIndexFontSizeMedium = 16.sp,
        indicatorSizeSmall = 22.dp,
        indicatorSizeMedium = 28.dp,
        indicatorIconSizeSmall = 14.dp,
        indicatorIconSizeMedium = 18.dp,
        indicatorBorderWidth = 1.dp,
        splitorWidth = 1.dp,
        splitorMarginHorizontal = 12.dp,
        contentMarginLeft = 9.dp,
        descriptionMarginTop = 12.dp,
        verticalDescriptionMarginTop = 8.dp,
        verticalItemMarginBottom = 16.dp,
        verticalSplitorOvershoot = 8.dp,
        descriptionFontSize = 14.sp,
        descriptionLineHeight = 22.sp,
    )
}

internal fun buildLoadingBarTokens(palette: NativePalette): NativeLoadingBarTokens {
    return NativeLoadingBarTokens(
        loadingColor = palette.primary,
        errorColor = if (palette.isDark) Color.Red else palette.error,
        height = 2.dp,
    )
}

internal fun buildCodeTokens(palette: NativePalette): NativeCodeTokens {
    return if (palette.isDark) {
        NativeCodeTokens(
            textColor = Color(0xFFD4D4D8),
            fontSize = 14.sp,
            fontWeightStrong = 600,
            lineNumberTextColor = Color(0xFF7A7A82),
            mono3 = Color(0xFF8B949E),
            hue1 = Color(0xFF56B6C2),
            hue2 = Color(0xFF61AEEE),
            hue3 = Color(0xFFC678DD),
            hue4 = Color(0xFF98C379),
            hue5 = Color(0xFFE06C75),
            hue52 = Color(0xFFBE5046),
            hue6 = Color(0xFFD19A66),
            hue62 = Color(0xFFE6C07B),
        )
    } else {
        NativeCodeTokens(
            textColor = palette.textMuted,
            fontSize = 14.sp,
            fontWeightStrong = 600,
            lineNumberTextColor = palette.textDisabled,
            mono3 = Color(0xFFA0A1A7),
            hue1 = Color(0xFF0184BB),
            hue2 = Color(0xFF4078F2),
            hue3 = Color(0xFFA626A4),
            hue4 = Color(0xFF50A14F),
            hue5 = Color(0xFFE45649),
            hue52 = Color(0xFFC91243),
            hue6 = Color(0xFF986801),
            hue62 = Color(0xFFC18401),
        )
    }
}

internal fun buildLogTokens(palette: NativePalette): NativeLogTokens {
    return NativeLogTokens(
        loaderFontSize = 14.sp,
        loaderTextColor = palette.textMuted,
        loaderColor = if (palette.isDark) palette.cardAlt else palette.card,
        loaderBorderColor = if (palette.isDark) Color.Transparent else palette.border,
        loaderBorderWidth = 1.dp,
        loaderHeight = 34.dp,
        loadingColor = palette.primary,
    )
}

internal fun buildQRCodeTokens(palette: NativePalette): NativeQRCodeTokens {
    return NativeQRCodeTokens(
        borderRadius = 3.dp,
    )
}

internal fun buildCalendarTokens(palette: NativePalette): NativeCalendarTokens {
    val hoverOverlay = if (palette.isDark) Color.White.copy(alpha = 0.10f) else Color.Black.copy(alpha = 0.04f)
    return NativeCalendarTokens(
        textColor = palette.text,
        titleTextColor = palette.text,
        dayTextColor = palette.textDisabled,
        borderColor = if (palette.isDark) Color(0x24FFFFFF) else Color(0xFFE0E0E6),
        borderRadius = 3.dp,
        titleFontSize = 22.sp,
        titleFontWeight = 600,
        fontSize = 14.sp,
        lineHeight = 1.6.em,
        dateColorCurrent = palette.primary,
        dateTextColorCurrent = if (palette.isDark) Color(0xFF101014) else Color.White,
        cellColor = palette.card,
        cellColorHover = hoverOverlay.compositeOver(palette.card),
        barColor = palette.primary,
        height = 720.dp,
        headerPaddingBottom = 18.dp,
        cellPadding = 10.dp,
        selectedBarHeight = 3.dp,
    )
}

internal fun buildPaginationTokens(palette: NativePalette): NativePaginationTokens {
    return NativePaginationTokens(
        itemTextColor = palette.textMuted,
        itemTextColorHover = palette.primaryHover,
        itemTextColorPressed = palette.primaryPressed,
        itemTextColorActive = palette.primary,
        itemTextColorDisabled = palette.textDisabled,
        itemColor = Color.Transparent,
        itemColorHover = Color.Transparent,
        itemColorPressed = Color.Transparent,
        itemColorActive = Color.Transparent,
        itemColorActiveHover = Color.Transparent,
        itemColorDisabled = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFFAFAFC),
        itemBorderColor = Color.Transparent,
        itemBorderColorHover = Color.Transparent,
        itemBorderColorPressed = Color.Transparent,
        itemBorderColorActive = palette.primary,
        itemBorderColorDisabled = palette.border,
        buttonIconColor = palette.textMuted,
        buttonIconColorHover = palette.textMuted,
        buttonIconColorPressed = palette.textMuted,
        buttonColor = Color.Transparent,
        buttonColorHover = Color.Transparent,
        buttonColorPressed = Color.Transparent,
        buttonBorderColor = palette.border,
        buttonBorderColorHover = palette.border,
        buttonBorderColorPressed = palette.border,
        itemBorderRadius = 3.dp,
        itemSizeSmall = 24.dp,
        itemSizeMedium = 28.dp,
        itemSizeLarge = 34.dp,
        itemFontSizeSmall = 12.sp,
        itemFontSizeMedium = 14.sp,
        itemFontSizeLarge = 14.sp,
        itemPaddingHorizontal = 4.dp,
        itemMargin = 8.dp,
        buttonIconSizeSmall = 14.dp,
        buttonIconSizeMedium = 16.dp,
        buttonIconSizeLarge = 18.dp,
        inputWidth = 60.dp,
        selectWidth = 112.dp,
        jumperTextColor = palette.textMuted,
        jumperTextColorDisabled = palette.textDisabled,
    )
}

internal fun buildTableTokens(palette: NativePalette): NativeTableTokens {
    val tableHeaderOverlay = if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFFAFAFC)
    val stripedOverlay = if (palette.isDark) Color.White.copy(alpha = 0.04f) else Color(0xFFFAFAFC)
    return NativeTableTokens(
        borderColor = if (palette.isDark) Color(0x24FFFFFF) else Color(0xFFE0E0E6),
        borderRadius = 3.dp,
        tdColor = palette.card,
        tdColorStriped = stripedOverlay.compositeOver(palette.card),
        tdTextColor = palette.text,
        thColor = tableHeaderOverlay.compositeOver(palette.card),
        thTextColor = palette.text,
        thFontWeight = 600,
        fontSizeSmall = 14.sp,
        fontSizeMedium = 14.sp,
        fontSizeLarge = 15.sp,
        lineHeight = 1.6.em,
        thPaddingSmall = 6.dp,
        thPaddingMedium = 12.dp,
        thPaddingLarge = 12.dp,
        tdPaddingSmall = 6.dp,
        tdPaddingMedium = 12.dp,
        tdPaddingLarge = 12.dp,
    )
}

internal fun buildDataTableTokens(palette: NativePalette): NativeDataTableTokens {
    val hoverOverlay = if (palette.isDark) Color.White.copy(alpha = 0.09f) else Color(0xFFF3F3F5)
    val stripedOverlay = if (palette.isDark) Color.White.copy(alpha = 0.04f) else Color(0xFFFAFAFC)
    val sortingOverlay = if (palette.isDark) Color.White.copy(alpha = 0.06f) else Color(0xFFF8F8FA)
    val thColor = if (palette.isDark) Color.White.copy(alpha = 0.06f).compositeOver(palette.card) else Color(0xFFFAFAFC)
    return NativeDataTableTokens(
        borderColor = if (palette.isDark) Color(0x24FFFFFF) else Color(0xFFE0E0E6),
        borderRadius = 3.dp,
        thColor = thColor,
        thColorHover = if (palette.isDark) Color.White.copy(alpha = 0.10f).compositeOver(palette.card) else Color(0xFFF3F3F5),
        thColorSorting = sortingOverlay.compositeOver(palette.card),
        thTextColor = palette.text,
        thFontWeight = 500,
        thIconColor = palette.textMuted,
        thIconColorActive = palette.primary,
        tdColor = palette.card,
        tdColorHover = hoverOverlay.compositeOver(palette.card),
        tdColorStriped = stripedOverlay.compositeOver(palette.card),
        tdColorSorting = sortingOverlay.compositeOver(palette.card),
        tdTextColor = palette.textMuted,
        summaryColor = thColor,
        fixedColumnShadow = Color.Black.copy(alpha = if (palette.isDark) 0.36f else 0.18f),
        fontSizeSmall = 14.sp,
        fontSizeMedium = 14.sp,
        fontSizeLarge = 15.sp,
        lineHeight = 1.6.em,
        thPaddingSmall = 8.dp,
        thPaddingMedium = 12.dp,
        thPaddingLarge = 12.dp,
        tdPaddingSmall = 8.dp,
        tdPaddingMedium = 12.dp,
        tdPaddingLarge = 12.dp,
        rowHeightSmall = 38.dp,
        rowHeightMedium = 46.dp,
        rowHeightLarge = 50.dp,
        sorterSize = 15.dp,
        filterSize = 15.dp,
        emptyPadding = 48.dp,
        paginationMarginTop = 12.dp,
        actionPaddingHorizontal = 12.dp,
        actionPaddingVertical = 8.dp,
        loadingColor = palette.primary,
        loadingSize = 18.dp,
        opacityLoading = if (palette.isDark) 0.38f else 0.5f,
    )
}

internal fun buildCollapseTokens(palette: NativePalette): NativeCollapseTokens {
    return NativeCollapseTokens(
        textColor = palette.textMuted,
        dividerColor = palette.border,
        titleTextColor = palette.text,
        titleTextColorDisabled = palette.textDisabled,
        arrowColor = palette.textMuted,
        arrowColorDisabled = palette.textDisabled,
        fontSize = 14.sp,
        titleFontSize = 14.sp,
        titleFontWeight = 400,
        itemMarginTop = 16.dp,
        titlePaddingTop = 16.dp,
        contentPaddingTop = 16.dp,
        nestedIndent = 32.dp,
        arrowSize = 18.dp,
        arrowGap = 4.dp,
    )
}

internal fun buildListTokens(palette: NativePalette): NativeListTokens {
    return NativeListTokens(
        textColor = palette.textMuted,
        color = palette.card,
        colorHover = if (palette.isDark) {
            Color.White.copy(alpha = 0.09f).compositeOver(palette.card)
        } else {
            Color(0xFFF3F3F5)
        },
        borderColor = palette.border,
        borderRadius = 3.dp,
        fontSize = 14.sp,
        itemPaddingVertical = 12.dp,
        itemPaddingHorizontal = 20.dp,
        headerFooterPaddingVertical = 12.dp,
        prefixMarginEnd = 20.dp,
        suffixMarginStart = 20.dp,
        dividerWidth = 1.dp,
    )
}

internal fun buildTypographyTokens(palette: NativePalette): NativeTypographyTokens {
    return NativeTypographyTokens(
        textColor = palette.textMuted,
        textColorDepth1 = palette.text,
        textColorDepth2 = palette.textMuted,
        textColorDepth3 = palette.textDisabled,
        textColorPrimary = palette.primary,
        textColorInfo = palette.info,
        textColorSuccess = palette.success,
        textColorWarning = palette.warning,
        textColorError = palette.error,
        codeTextColor = palette.textMuted,
        codeBackground = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color(0xFFF4F4F8),
        codeBorder = Color.Transparent,
        codeBorderRadius = 3.dp,
        linkTextColor = palette.primary,
        paragraphFontSize = 14.sp,
        paragraphLineHeight = 1.6.em,
        paragraphMarginTop = 16.dp,
        paragraphMarginBottom = 16.dp,
        headingTextColor = palette.text,
        headingFontWeight = 600,
        headingFontSize1 = 30.sp,
        headingFontSize2 = 22.sp,
        headingFontSize3 = 18.sp,
        headingFontSize4 = 16.sp,
        headingFontSize5 = 16.sp,
        headingFontSize6 = 16.sp,
        headingMarginTop1 = 28.dp,
        headingMarginTop2 = 28.dp,
        headingMarginTop3 = 28.dp,
        headingMarginTop4 = 28.dp,
        headingMarginTop5 = 28.dp,
        headingMarginTop6 = 28.dp,
        headingMarginBottom1 = 20.dp,
        headingMarginBottom2 = 20.dp,
        headingMarginBottom3 = 20.dp,
        headingMarginBottom4 = 18.dp,
        headingMarginBottom5 = 18.dp,
        headingMarginBottom6 = 18.dp,
        headingPrefixWidth1 = 16.dp,
        headingPrefixWidth2 = 16.dp,
        headingPrefixWidth3 = 12.dp,
        headingPrefixWidth4 = 12.dp,
        headingPrefixWidth5 = 12.dp,
        headingPrefixWidth6 = 12.dp,
        headingBarWidth1 = 4.dp,
        headingBarWidth2 = 4.dp,
        headingBarWidth3 = 3.dp,
        headingBarWidth4 = 3.dp,
        headingBarWidth5 = 3.dp,
        headingBarWidth6 = 3.dp,
        blockquoteTextColor = palette.textMuted,
        blockquotePrefixColor = palette.border,
        blockquoteFontSize = 14.sp,
        blockquoteLineHeight = 1.6.em,
        listTextColor = palette.textMuted,
        listFontSize = 14.sp,
        listLineHeight = 1.6.em,
        listItemMarginTop = 4.dp,
        listPaddingStart = 28.dp,
        hrColor = palette.border,
        strongFontWeight = 600,
    )
}

internal fun buildBadgeTokens(palette: NativePalette): NativeBadgeTokens {
    return NativeBadgeTokens(
        color = palette.error,
        colorInfo = palette.info,
        colorSuccess = palette.success,
        colorError = palette.error,
        colorWarning = palette.warning,
        textColor = Color.White,
        fontSize = 12.sp,
        height = 18.dp,
        dotSize = 8.dp,
        paddingHorizontal = 6.dp,
        borderRadius = 9.dp,
        waveSpread = 4.5.dp,
    )
}

internal fun buildResultTokens(palette: NativePalette): NativeResultTokens {
    return NativeResultTokens(
        textColor = palette.text,
        titleTextColor = if (palette.isDark) Color(0xFFE5EAF3) else Color(0xFF1F2225),
        titleFontWeight = 500,
        lineHeight = 1.6.em,
        iconColorInfo = palette.info,
        iconColorSuccess = palette.success,
        iconColorWarning = palette.warning,
        iconColorError = palette.error,
        titleFontSizeSmall = 26.sp,
        titleFontSizeMedium = 32.sp,
        titleFontSizeLarge = 40.sp,
        titleFontSizeHuge = 48.sp,
        fontSizeSmall = 14.sp,
        fontSizeMedium = 14.sp,
        fontSizeLarge = 15.sp,
        fontSizeHuge = 16.sp,
        iconSizeSmall = 64.dp,
        iconSizeMedium = 80.dp,
        iconSizeLarge = 100.dp,
        iconSizeHuge = 125.dp,
        titleMarginTop = 16.dp,
        descriptionMarginTop = 4.dp,
        contentMarginTop = 24.dp,
        footerMarginTop = 24.dp,
    )
}

internal fun buildProgressTokens(palette: NativePalette): NativeProgressTokens {
    val railColor = if (palette.isDark) Color.White.copy(alpha = 0.16f) else Color(0xFFE0E0E6)
    val lineTextInner = if (palette.isDark) Color.Black else Color.White
    return NativeProgressTokens(
        fontSize = 14.sp,
        fontSizeCircle = 28.sp,
        lineInsideFontSize = 12.sp,
        fontWeightCircle = 400,
        railColor = railColor,
        railHeight = 8.dp,
        lineInsideHeight = 16.dp,
        lineBorderRadius = 5.dp,
        lineInsideBorderRadius = 10.dp,
        lineIndicatorGap = 14.dp,
        lineInsideIndicatorPaddingHorizontal = 14.dp,
        lineOuterTextWidth = 40.dp,
        lineOuterTextPaddingStart = 4.dp,
        lineOuterIconWidth = 30.dp,
        circleSize = 120.dp,
        multipleCircleSize = 200.dp,
        iconSizeCircle = 36.dp,
        iconSizeLine = 18.dp,
        iconColor = palette.info,
        iconColorInfo = palette.info,
        iconColorSuccess = palette.success,
        iconColorWarning = palette.warning,
        iconColorError = palette.error,
        fillColor = palette.info,
        fillColorInfo = palette.info,
        fillColorSuccess = palette.success,
        fillColorWarning = palette.warning,
        fillColorError = palette.error,
        textColorCircle = palette.textMuted,
        textColorLineInner = lineTextInner,
        textColorLineOuter = palette.textMuted,
        lineProcessingFrom = Color.White.copy(alpha = 0.30f),
        lineProcessingTo = Color.White.copy(alpha = 0.50f),
    )
}

private fun alertTone(
    palette: NativePalette,
    accent: Color,
    backgroundAlpha: Float,
    borderAlpha: Float,
): NativeAlertToneTokens {
    val neutralHover = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.09f)
    val neutralPressed = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.13f)
    return NativeAlertToneTokens(
        color = accent.copy(alpha = backgroundAlpha),
        borderColor = accent.copy(alpha = borderAlpha),
        iconColor = accent,
        titleTextColor = palette.text,
        contentTextColor = palette.textMuted,
        closeIconColor = palette.textMuted,
        closeIconColorHover = palette.text,
        closeIconColorPressed = palette.text,
        closeColorHover = neutralHover,
        closeColorPressed = neutralPressed,
    )
}

internal fun buildAlertTokens(palette: NativePalette): NativeAlertTokens {
    val stateBackgroundAlpha = if (palette.isDark) 0.25f else 0.08f
    val stateBorderAlpha = if (palette.isDark) 0.35f else 0.25f
    val defaultTone = NativeAlertToneTokens(
        color = if (palette.isDark) palette.cardPressed else Color(0xFFF3F3F5),
        borderColor = palette.border,
        iconColor = palette.textMuted,
        titleTextColor = palette.text,
        contentTextColor = palette.textMuted,
        closeIconColor = palette.textMuted,
        closeIconColorHover = palette.text,
        closeIconColorPressed = palette.text,
        closeColorHover = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.09f),
        closeColorPressed = if (palette.isDark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.13f),
    )
    return NativeAlertTokens(
        defaultTone = defaultTone,
        infoTone = alertTone(palette, palette.info, stateBackgroundAlpha, stateBorderAlpha),
        successTone = alertTone(palette, palette.success, stateBackgroundAlpha, stateBorderAlpha),
        warningTone = alertTone(palette, palette.warning, stateBackgroundAlpha, if (palette.isDark) 0.35f else 0.33f),
        errorTone = alertTone(palette, palette.error, stateBackgroundAlpha, stateBorderAlpha),
        fontSize = 14.sp,
        lineHeight = 1.6.em,
        titleFontSize = 16.sp,
        titleLineHeight = 19.sp,
        titleFontWeight = 600,
        borderRadius = 3.dp,
        padding = 13.dp,
        titleContentGap = 9.dp,
        iconSize = 24.dp,
        iconMarginStart = 12.dp,
        iconMarginTop = 11.dp,
        iconMarginEnd = 8.dp,
        closeSize = 20.dp,
        closeIconSize = 16.dp,
        closeMarginTop = 13.dp,
        closeMarginEnd = 14.dp,
    )
}

internal fun buildHeatmapTokens(palette: NativePalette): NativeHeatmapTokens {
    return NativeHeatmapTokens(
        textColor = palette.textMuted,
        borderColor = palette.border,
        minimumColor = if (palette.isDark) Color.White.copy(alpha = 0.10f) else Color(0xFFF3F3F5),
        activeColors = if (palette.isDark) {
            listOf(Color(0xFF0D4429), Color(0xFF006D32), Color(0xFF26A641), Color(0xFF39D353))
        } else {
            listOf(Color(0xFF9BE9A8), Color(0xFF40C463), Color(0xFF30A14E), Color(0xFF216E39))
        },
        loadingColorStart = if (palette.isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.06f),
        loadingColorEnd = if (palette.isDark) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.12f),
        fontWeight = 400,
        fontSizeSmall = 12.sp,
        fontSizeMedium = 12.sp,
        fontSizeLarge = 12.sp,
        rectSizeSmall = 10.dp,
        rectSizeMedium = 11.dp,
        rectSizeLarge = 12.dp,
        borderRadiusSmall = 2.dp,
        borderRadiusMedium = 2.dp,
        borderRadiusLarge = 2.dp,
        xGapSmall = 2.dp,
        xGapMedium = 3.dp,
        xGapLarge = 3.dp,
        yGapSmall = 2.dp,
        yGapMedium = 3.dp,
        yGapLarge = 3.dp,
        weekLabelWidth = 27.dp,
        weekLabelPaddingEnd = 4.dp,
        monthLabelHeight = 15.dp,
        monthLabelPaddingBottom = 8.dp,
        footerMarginStart = 17.dp,
        footerMarginTop = 8.dp,
        indicatorGap = 4.dp,
    )
}

internal fun buildSemanticTokens(palette: NativePalette): NativeSemanticTokens {
    return NativeSemanticTokens(
        button = buildButtonTokens(palette),
        input = buildInputTokens(palette),
        select = buildSelectTokens(palette),
        tag = buildTagTokens(palette),
        dropdown = buildDropdownTokens(palette),
        menu = buildMenuTokens(palette),
        switch = buildSwitchTokens(palette),
        slider = buildSliderTokens(palette),
        checkbox = buildCheckboxTokens(palette),
        radio = buildRadioTokens(palette),
        rate = buildRateTokens(palette),
        tabs = buildTabsTokens(palette),
        message = buildMessageTokens(palette),
        notification = buildNotificationTokens(palette),
        dialog = buildDialogTokens(palette),
        modal = buildModalTokens(palette),
        drawer = buildDrawerTokens(palette),
        popover = buildPopoverTokens(palette),
        tooltip = buildTooltipTokens(palette),
        popconfirm = buildPopconfirmTokens(palette),
        split = buildSplitTokens(palette),
        tree = buildTreeTokens(palette),
        transfer = buildTransferTokens(palette),
        upload = buildUploadTokens(palette),
        scrollbar = buildScrollbarTokens(palette),
        card = buildCardTokens(palette),
        skeleton = buildSkeletonTokens(palette),
        carousel = buildCarouselTokens(palette),
        gradientText = buildGradientTextTokens(palette),
        highlight = buildHighlightTokens(palette),
        pageHeader = buildPageHeaderTokens(palette),
        watermark = buildWatermarkTokens(palette),
        backTop = buildBackTopTokens(palette),
        floatButton = buildFloatButtonTokens(palette),
        breadcrumb = buildBreadcrumbTokens(palette),
        anchor = buildAnchorTokens(palette),
        avatar = buildAvatarTokens(palette),
        divider = buildDividerTokens(palette),
        thing = buildThingTokens(palette),
        descriptions = buildDescriptionsTokens(palette),
        statistic = buildStatisticTokens(palette),
        timeline = buildTimelineTokens(palette),
        steps = buildStepsTokens(palette),
        loadingBar = buildLoadingBarTokens(palette),
        code = buildCodeTokens(palette),
        log = buildLogTokens(palette),
        qrCode = buildQRCodeTokens(palette),
        calendar = buildCalendarTokens(palette),
        pagination = buildPaginationTokens(palette),
        table = buildTableTokens(palette),
        dataTable = buildDataTableTokens(palette),
        collapse = buildCollapseTokens(palette),
        list = buildListTokens(palette),
        badge = buildBadgeTokens(palette),
        result = buildResultTokens(palette),
        progress = buildProgressTokens(palette),
        alert = buildAlertTokens(palette),
        typography = buildTypographyTokens(palette),
        heatmap = buildHeatmapTokens(palette),
    )
}
