package xyz.labmme.nativeui.theme

import androidx.compose.ui.graphics.Color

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
        ripple = onSolid,
        shadow = accent.copy(alpha = if (palette.isDark) 0.36f else 0.24f),
    )
}

internal fun buildButtonTokens(palette: NativePalette): NativeButtonTokens {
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

internal fun buildInputTokens(palette: NativePalette): NativeInputTokens {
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

internal fun buildSelectTokens(palette: NativePalette): NativeSelectTokens {
    return NativeSelectTokens(
        menuBackground = palette.card,
        menuBorder = palette.border,
        optionHover = if (palette.isDark) {
            palette.primary.copy(alpha = 0.16f)
        } else {
            palette.cardPressed
        },
        optionSelectedBackground = if (palette.isDark) {
            palette.primary.copy(alpha = 0.24f)
        } else {
            palette.primary.copy(alpha = 0.14f)
        },
        optionSelectedText = if (palette.isDark) palette.text else palette.primaryPressed,
        optionDisabledText = palette.textDisabled,
        tagBackground = if (palette.isDark) palette.cardAlt else palette.card,
        tagBorder = palette.border,
        tagText = palette.text,
        groupText = palette.textMuted,
        emptyText = palette.textMuted,
    )
}

internal fun buildTabsTokens(palette: NativePalette): NativeTabsTokens {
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

internal fun buildMessageTypeTokens(palette: NativePalette, accent: Color): NativeMessageTypeTokens {
    return NativeMessageTypeTokens(
        border = accent.copy(alpha = if (palette.isDark) 0.82f else 0.56f),
        background = if (palette.isDark) Color(0xFF48484E) else Color(0xFFFFFFFF),
        iconBackground = accent.copy(alpha = if (palette.isDark) 0.42f else 0.26f),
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

internal fun buildSemanticTokens(palette: NativePalette): NativeSemanticTokens {
    return NativeSemanticTokens(
        button = buildButtonTokens(palette),
        input = buildInputTokens(palette),
        select = buildSelectTokens(palette),
        tabs = buildTabsTokens(palette),
        message = buildMessageTokens(palette),
        notification = buildNotificationTokens(palette),
        dialog = buildDialogTokens(palette),
    )
}
