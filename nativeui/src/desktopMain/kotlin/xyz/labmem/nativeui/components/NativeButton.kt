package xyz.labmem.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NaiveEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NaiveEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)

enum class NativeButtonTone {
    Default, Primary, Info, Success, Warning, Error
}

enum class NativeButtonType {
    Default, Tertiary, Primary, Info, Success, Warning, Error
}

enum class NativeButtonLevel {
    Solid, Secondary, Tertiary, Quaternary, Ghost, Text
}

enum class NativeButtonIconPlacement {
    Left, Right
}

enum class NativeButtonAttrType {
    Button, Submit, Reset
}

enum class NativeButtonPreviewState {
    Hover, Pressed
}

data class NativeButtonSpinProps(
    val strokeWidth: Float = 2f,
    val scale: Float = 1f,
)

private val LocalNativeButtonGroupSize = staticCompositionLocalOf<NativeSize?> { null }
private val LocalNativeButtonGroupWaveOverflowPadding = staticCompositionLocalOf<Dp?> { null }
private class NativeButtonGroupContext(val vertical: Boolean) {
    private val itemKeys = mutableStateListOf<Any>()

    fun register(key: Any) {
        if (!itemKeys.contains(key)) itemKeys.add(key)
    }

    fun unregister(key: Any) {
        itemKeys.remove(key)
    }

    fun indexOf(key: Any): Int = itemKeys.indexOf(key)

    val count: Int
        get() = itemKeys.size
}
private val LocalNativeButtonGroupContext = staticCompositionLocalOf<NativeButtonGroupContext?> { null }

@Composable
fun NativeButtonGroup(
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    size: NativeSize? = null,
    waveOverflowPadding: Dp = 6.dp,
    content: @Composable () -> Unit,
) {
    val groupContext = remember(vertical) { NativeButtonGroupContext(vertical = vertical) }
    CompositionLocalProvider(
        LocalNativeButtonGroupSize provides size,
        LocalNativeButtonGroupWaveOverflowPadding provides waveOverflowPadding,
        LocalNativeButtonGroupContext provides groupContext,
    ) {
        if (vertical) {
            Column(
                modifier = modifier,
                verticalArrangement = Arrangement.spacedBy((-1).dp),
                horizontalAlignment = Alignment.Start,
            ) {
                content()
            }
        } else {
            Row(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy((-1).dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                content()
            }
        }
    }
}

private data class NativeButtonPopoverPositionProvider(
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val centeredX = anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
        val safeX = centeredX.coerceIn(
            marginPx,
            (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx),
        )
        val preferredTopY = anchorBounds.top - popupContentSize.height - gapPx
        val y = if (preferredTopY >= marginPx) {
            preferredTopY
        } else {
            (anchorBounds.bottom + gapPx).coerceAtMost(
                (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx),
            )
        }
        return IntOffset(safeX, y)
    }
}

@Composable
fun NativeButton(
    text: String,
    modifier: Modifier = Modifier,
    type: NativeButtonType? = null,
    tone: NativeButtonTone = NativeButtonTone.Default,
    level: NativeButtonLevel = NativeButtonLevel.Solid,
    secondary: Boolean = false, // compatibility shortcut; prefer level = Secondary
    tertiary: Boolean = false, // compatibility shortcut; prefer level = Tertiary
    quaternary: Boolean = false, // compatibility shortcut; prefer level = Quaternary
    ghost: Boolean = false, // compatibility shortcut; prefer level = Ghost
    textMode: Boolean = false, // compatibility shortcut; prefer level = Text
    color: Color? = null,
    textColor: Color? = null,
    size: NativeSize? = null,
    bordered: Boolean? = null,
    strong: Boolean? = null,
    dashed: Boolean = false,
    block: Boolean = false,
    round: Boolean = false,
    circle: Boolean = false,
    disabled: Boolean = false,
    enabled: Boolean = true,
    focusable: Boolean = true,
    keyboard: Boolean = true,
    loading: Boolean = false,
    attrType: NativeButtonAttrType = NativeButtonAttrType.Button, // no effect on Compose Desktop
    tagName: String = "button", // no effect on Compose Desktop
    iconPlacement: NativeButtonIconPlacement = NativeButtonIconPlacement.Left,
    icon: (@Composable () -> Unit)? = null,
    spinProps: NativeButtonSpinProps = NativeButtonSpinProps(),
    waveOverflowPadding: Dp = 6.dp,
    tag: String? = null,
    tagOnHover: Boolean = false,
    previewState: NativeButtonPreviewState? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val semanticTokens = NativeThemeDefaults.semantic.button
    val semantic = NativeThemeDefaults.semantic
    val buttonDefaults = NativeThemeDefaults.componentDefaults.button
    val scope = rememberCoroutineScope()
    val groupedSize = LocalNativeButtonGroupSize.current
    val groupWaveOverflowPadding = LocalNativeButtonGroupWaveOverflowPadding.current
    val groupContext = LocalNativeButtonGroupContext.current
    val inButtonGroup = groupContext != null
    val effectiveCircle = circle
    val effectiveRound = round
    val groupItemKey = remember { Any() }
    DisposableEffect(groupContext, groupItemKey) {
        groupContext?.register(groupItemKey)
        onDispose {
            groupContext?.unregister(groupItemKey)
        }
    }
    val groupIndex = groupContext?.indexOf(groupItemKey) ?: -1
    val groupCount = groupContext?.count ?: 0
    val isGroupFirst = inButtonGroup && groupIndex == 0
    val isGroupLast = inButtonGroup && groupIndex == groupCount - 1 && groupIndex >= 0
    val resolvedSize = groupedSize ?: size ?: buttonDefaults?.size ?: NativeSize.Medium
    val resolvedBordered = bordered ?: buttonDefaults?.bordered ?: true
    val resolvedStrong = strong ?: buttonDefaults?.strong ?: false
    val resolvedTone = when (type) {
        NativeButtonType.Default, null -> tone
        NativeButtonType.Primary -> NativeButtonTone.Primary
        NativeButtonType.Info -> NativeButtonTone.Info
        NativeButtonType.Success -> NativeButtonTone.Success
        NativeButtonType.Warning -> NativeButtonTone.Warning
        NativeButtonType.Error -> NativeButtonTone.Error
        NativeButtonType.Tertiary -> NativeButtonTone.Default
    }
    val resolvedLevel = when {
        textMode -> NativeButtonLevel.Text
        ghost -> NativeButtonLevel.Ghost
        quaternary -> NativeButtonLevel.Quaternary
        tertiary -> NativeButtonLevel.Tertiary
        secondary -> NativeButtonLevel.Secondary
        else -> level
    }
    val enabledNow = enabled && !disabled
    var keyPressed by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val hoveredActual by interactionSource.collectIsHoveredAsState()
    val pressedActual by interactionSource.collectIsPressedAsState()

    val hovered = enabledNow && when (previewState) {
        NativeButtonPreviewState.Hover, NativeButtonPreviewState.Pressed -> true
        null -> hoveredActual
    }
    val pressed = enabledNow && when (previewState) {
        NativeButtonPreviewState.Pressed -> true
        null -> pressedActual || keyPressed
        else -> false
    }

    val toneTokens = color?.let { custom ->
        val onSolidColor = if (custom.luminance() >= 0.58f) Color.Black else Color.White
        semanticTokens.primaryTone.copy(
            accent = custom,
            accentHover = custom.copy(alpha = 0.92f),
            accentPressed = custom.copy(alpha = 0.84f),
            onSolid = onSolidColor,
            ripple = custom,
            shadow = custom.copy(alpha = if (palette.isDark) 0.38f else 0.24f),
        )
    } ?: when (resolvedTone) {
        NativeButtonTone.Default -> semanticTokens.defaultTone
        NativeButtonTone.Primary -> semanticTokens.primaryTone
        NativeButtonTone.Info -> semanticTokens.infoTone
        NativeButtonTone.Success -> semanticTokens.successTone
        NativeButtonTone.Warning -> semanticTokens.warningTone
        NativeButtonTone.Error -> semanticTokens.errorTone
    }
    val typeIsTertiary = type == NativeButtonType.Tertiary
    val isTextButton = resolvedLevel == NativeButtonLevel.Text
    val isSecondaryButton = resolvedLevel == NativeButtonLevel.Secondary
    val isTertiaryButton = resolvedLevel == NativeButtonLevel.Tertiary
    val isQuaternaryButton = resolvedLevel == NativeButtonLevel.Quaternary
    val isGhostLikeButton = resolvedLevel == NativeButtonLevel.Ghost || dashed
    val isCustomColor = color != null
    val isPlainSolid = !isTextButton && !isSecondaryButton && !isTertiaryButton && !isQuaternaryButton && !isGhostLikeButton

    val baseBackground = when (resolvedLevel) {
        NativeButtonLevel.Solid -> when {
            isGhostLikeButton -> Color.Transparent
            isPlainSolid && (resolvedTone != NativeButtonTone.Default || isCustomColor) -> toneTokens.accent
            resolvedTone == NativeButtonTone.Default -> palette.card
            else -> toneTokens.accent
        }
        NativeButtonLevel.Secondary -> if (resolvedTone == NativeButtonTone.Default) {
            semanticTokens.defaultSolidBackground.rest
        } else {
            toneTokens.accent.copy(alpha = 0.16f)
        }
        NativeButtonLevel.Tertiary -> semanticTokens.defaultSolidBackground.rest
        NativeButtonLevel.Quaternary -> Color.Transparent
        NativeButtonLevel.Ghost -> Color.Transparent
        NativeButtonLevel.Text -> Color.Transparent
    }
    val hoverBackground = when (resolvedLevel) {
        NativeButtonLevel.Solid -> when {
            isGhostLikeButton -> Color.Transparent
            isPlainSolid && (resolvedTone != NativeButtonTone.Default || isCustomColor) -> toneTokens.accentHover
            resolvedTone == NativeButtonTone.Default -> palette.card
            else -> toneTokens.accentHover
        }
        NativeButtonLevel.Secondary -> if (resolvedTone == NativeButtonTone.Default) {
            semanticTokens.defaultSolidBackground.hover
        } else {
            toneTokens.accent.copy(alpha = if (palette.isDark) 0.20f else 0.22f)
        }
        NativeButtonLevel.Tertiary -> semanticTokens.defaultSolidBackground.hover
        NativeButtonLevel.Quaternary -> semanticTokens.defaultSolidBackground.hover
        NativeButtonLevel.Ghost -> Color.Transparent
        NativeButtonLevel.Text -> Color.Transparent
    }
    val pressedBackground = when (resolvedLevel) {
        NativeButtonLevel.Solid -> when {
            isGhostLikeButton -> Color.Transparent
            isPlainSolid && (resolvedTone != NativeButtonTone.Default || isCustomColor) -> toneTokens.accentPressed
            resolvedTone == NativeButtonTone.Default -> palette.card
            else -> toneTokens.accentPressed
        }
        NativeButtonLevel.Secondary -> if (resolvedTone == NativeButtonTone.Default) {
            semanticTokens.defaultSolidBackground.pressed
        } else {
            toneTokens.accent.copy(alpha = if (palette.isDark) 0.12f else 0.28f)
        }
        NativeButtonLevel.Tertiary -> semanticTokens.defaultSolidBackground.pressed
        NativeButtonLevel.Quaternary -> semanticTokens.defaultSolidBackground.pressed
        NativeButtonLevel.Ghost -> Color.Transparent
        NativeButtonLevel.Text -> Color.Transparent
    }
    val baseBorder = if (!resolvedBordered) {
        Color.Transparent
    } else when {
        isSecondaryButton || isTertiaryButton || isQuaternaryButton || isTextButton -> Color.Transparent
        isGhostLikeButton && resolvedTone == NativeButtonTone.Default -> semanticTokens.defaultSolidBorder.rest
        isGhostLikeButton && (resolvedTone != NativeButtonTone.Default || isCustomColor) -> toneTokens.accent
        isPlainSolid && resolvedTone == NativeButtonTone.Default -> semanticTokens.defaultSolidBorder.rest
        isPlainSolid && (resolvedTone != NativeButtonTone.Default || isCustomColor) -> toneTokens.accent
        else -> Color.Transparent
    }
    val defaultText = when {
        textColor != null -> textColor
        isSecondaryButton && resolvedTone == NativeButtonTone.Default -> {
            if (typeIsTertiary && !resolvedStrong) palette.textMuted else palette.text
        }
        isTertiaryButton && resolvedTone == NativeButtonTone.Default -> if (resolvedStrong) palette.text else palette.textMuted
        isQuaternaryButton && resolvedTone == NativeButtonTone.Default -> palette.text
        (isSecondaryButton || isTertiaryButton || isQuaternaryButton) -> toneTokens.accent
        isPlainSolid && (resolvedTone != NativeButtonTone.Default || isCustomColor) -> toneTokens.onSolid
        isPlainSolid && resolvedTone == NativeButtonTone.Default -> if (typeIsTertiary && !resolvedStrong) palette.textMuted else palette.text
        resolvedTone == NativeButtonTone.Default -> palette.text
        else -> toneTokens.accent
    }
    val background by animateColorAsState(
        targetValue = when {
            !enabledNow -> if (resolvedLevel == NativeButtonLevel.Solid) semanticTokens.disabledSolidBackground else semanticTokens.disabledSubtleBackground
            pressed -> pressedBackground
            hovered -> hoverBackground
            else -> baseBackground
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonBackground",
    )
    val foreground by animateColorAsState(
        targetValue = when {
            !enabledNow -> semanticTokens.disabledText
            textColor != null -> textColor
            (isSecondaryButton || isTertiaryButton || isQuaternaryButton) -> defaultText
            pressed && resolvedTone == NativeButtonTone.Default && !isCustomColor -> palette.primaryPressed
            hovered && resolvedTone == NativeButtonTone.Default && !isCustomColor -> palette.primaryHover
            pressed && resolvedTone == NativeButtonTone.Default && isCustomColor && (isGhostLikeButton || isTextButton) -> toneTokens.accentPressed
            hovered && resolvedTone == NativeButtonTone.Default && isCustomColor && (isGhostLikeButton || isTextButton) -> toneTokens.accentHover
            pressed && resolvedTone != NativeButtonTone.Default && (isGhostLikeButton || isTextButton) -> toneTokens.accentPressed
            hovered && resolvedTone != NativeButtonTone.Default && (isGhostLikeButton || isTextButton) -> toneTokens.accentHover
            else -> defaultText
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonForeground",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            !enabledNow -> semanticTokens.defaultSolidBorder.rest
            baseBorder.alpha <= 0f -> Color.Transparent
            pressed && resolvedTone == NativeButtonTone.Default && !isCustomColor -> semanticTokens.defaultSolidBorder.pressed
            hovered && resolvedTone == NativeButtonTone.Default && !isCustomColor -> semanticTokens.defaultSolidBorder.hover
            pressed && resolvedTone == NativeButtonTone.Default && isCustomColor -> toneTokens.accentPressed
            hovered && resolvedTone == NativeButtonTone.Default && isCustomColor -> toneTokens.accentHover
            pressed && resolvedTone != NativeButtonTone.Default -> toneTokens.accentPressed
            hovered && resolvedTone != NativeButtonTone.Default -> toneTokens.accentHover
            else -> baseBorder
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonBorder",
    )
    val dashedStrokeColor by animateColorAsState(
        targetValue = when {
            !enabledNow -> semanticTokens.disabledText.copy(alpha = 0.45f)
            resolvedTone == NativeButtonTone.Default && pressed -> palette.primaryPressed
            resolvedTone == NativeButtonTone.Default && hovered -> palette.primaryHover
            resolvedTone == NativeButtonTone.Default -> semanticTokens.defaultSolidBorder.rest
            pressed -> toneTokens.accentPressed.copy(alpha = if (palette.isDark) 0.98f else 0.9f)
            hovered -> toneTokens.accentHover.copy(alpha = if (palette.isDark) 0.94f else 0.86f)
            else -> toneTokens.accent.copy(alpha = if (palette.isDark) 0.9f else 0.8f)
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonDashedBorder",
    )
    val minHeight = when (resolvedSize) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val horizontalPadding = when (resolvedSize) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 14.dp
        NativeSize.Large -> 18.dp
    }
    val verticalPadding = when (resolvedSize) {
        NativeSize.Tiny -> 0.dp
        NativeSize.Small -> 0.dp
        NativeSize.Medium -> 0.dp
        NativeSize.Large -> 0.dp
    }
    val contentGap = when (resolvedSize) {
        NativeSize.Tiny -> 6.dp
        NativeSize.Small -> 6.dp
        NativeSize.Medium -> 6.dp
        NativeSize.Large -> 6.dp
    }
    val labelFontSize = when (resolvedSize) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val baseCorner = if (effectiveCircle || effectiveRound) 999.dp else metrics.radiusSmall
    val (cornerTopStart, cornerTopEnd, cornerBottomEnd, cornerBottomStart) = when {
        inButtonGroup && groupCount > 1 && groupContext?.vertical == true && isGroupFirst -> {
            listOf(baseCorner, baseCorner, 0.dp, 0.dp)
        }
        inButtonGroup && groupCount > 1 && groupContext?.vertical == true && isGroupLast -> {
            listOf(0.dp, 0.dp, baseCorner, baseCorner)
        }
        inButtonGroup && groupCount > 1 && groupContext?.vertical == true -> {
            listOf(0.dp, 0.dp, 0.dp, 0.dp)
        }
        inButtonGroup && groupCount > 1 && isGroupFirst -> {
            listOf(baseCorner, 0.dp, 0.dp, baseCorner)
        }
        inButtonGroup && groupCount > 1 && isGroupLast -> {
            listOf(0.dp, baseCorner, baseCorner, 0.dp)
        }
        inButtonGroup && groupCount > 1 -> {
            listOf(0.dp, 0.dp, 0.dp, 0.dp)
        }
        else -> {
            listOf(baseCorner, baseCorner, baseCorner, baseCorner)
        }
    }
    val shape = RoundedCornerShape(
        topStart = cornerTopStart,
        topEnd = cornerTopEnd,
        bottomEnd = cornerBottomEnd,
        bottomStart = cornerBottomStart,
    )
    val showHoverTagPopover = !tag.isNullOrBlank() && tagOnHover && (hoveredActual || pressedActual)
    val showInlineTag = !tag.isNullOrBlank() && !tagOnHover && !effectiveCircle
    val shouldDashedBorder = dashed &&
        resolvedLevel != NativeButtonLevel.Ghost &&
        resolvedLevel != NativeButtonLevel.Quaternary &&
        resolvedLevel != NativeButtonLevel.Text &&
        borderColor.alpha > 0f
    val supportsWave = resolvedLevel != NativeButtonLevel.Text &&
        !isSecondaryButton &&
        !isTertiaryButton &&
        !isQuaternaryButton
    val waveProgress = remember { Animatable(0f) }
    val waveAlpha = remember { Animatable(0f) }
    val waveStroke = remember { Animatable(1f) }
    val waveColor = toneTokens.ripple
    val waveStartAlpha = if (palette.isDark) 0.86f else 0.72f
    val waveDuration = 600
    val resolvedWaveOverflowPadding = groupWaveOverflowPadding ?: waveOverflowPadding
    val wavePaddingStart = when {
        resolvedLevel == NativeButtonLevel.Text -> 0.dp
        !inButtonGroup -> resolvedWaveOverflowPadding
        groupContext?.vertical == true -> resolvedWaveOverflowPadding
        isGroupFirst -> resolvedWaveOverflowPadding
        else -> 0.dp
    }
    val wavePaddingEnd = when {
        resolvedLevel == NativeButtonLevel.Text -> 0.dp
        !inButtonGroup -> resolvedWaveOverflowPadding
        groupContext?.vertical == true -> resolvedWaveOverflowPadding
        isGroupLast -> resolvedWaveOverflowPadding
        else -> 0.dp
    }
    val wavePaddingTop = when {
        resolvedLevel == NativeButtonLevel.Text -> 0.dp
        !inButtonGroup -> resolvedWaveOverflowPadding
        groupContext?.vertical == true -> if (isGroupFirst) resolvedWaveOverflowPadding else 0.dp
        else -> resolvedWaveOverflowPadding
    }
    val wavePaddingBottom = when {
        resolvedLevel == NativeButtonLevel.Text -> 0.dp
        !inButtonGroup -> resolvedWaveOverflowPadding
        groupContext?.vertical == true -> if (isGroupLast) resolvedWaveOverflowPadding else 0.dp
        else -> resolvedWaveOverflowPadding
    }
    val subtleShadowEnabled = !inButtonGroup && (isSecondaryButton || isTertiaryButton)
    val groupBaseZIndex = when {
        !inButtonGroup -> 0f
        groupIndex < 0 || groupCount <= 1 -> 1f
        else -> (groupCount - groupIndex).toFloat()
    }
    val groupInteractionBoost = if (inButtonGroup && (hovered || pressed || keyPressed)) {
        (groupCount + 2).toFloat()
    } else {
        0f
    }
    val groupZIndex = groupBaseZIndex + groupInteractionBoost
    val subtleShadowElevation by animateFloatAsState(
        targetValue = when {
            !subtleShadowEnabled || !enabledNow -> 0f
            pressed -> 0.7f
            hovered -> 1.3f
            else -> 0f
        },
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonSubtleShadow",
    )
    val subtleShadowColor = if (palette.isDark) {
        Color.Black.copy(alpha = 0.18f)
    } else {
        Color.Black.copy(alpha = 0.11f)
    }

    fun playReleaseWave() {
        if (!enabledNow || loading || !supportsWave || previewState != null) return
        scope.launch {
            waveProgress.snapTo(0f)
            waveAlpha.snapTo(waveStartAlpha)
            waveStroke.snapTo(if (resolvedTone == NativeButtonTone.Default) 2.2f else 2f)
            launch {
                waveProgress.animateTo(1f, tween(waveDuration, easing = NaiveEaseOut))
            }
            launch {
                waveAlpha.animateTo(0f, tween(waveDuration, easing = NaiveEaseOut))
            }
            launch {
                waveStroke.animateTo(0.8f, tween(waveDuration, easing = NaiveEaseOut))
            }
        }
    }

    val popoverAlpha by animateFloatAsState(
        targetValue = if (showHoverTagPopover) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonPopoverAlpha",
    )
    val popoverScale by animateFloatAsState(
        targetValue = if (showHoverTagPopover) 1f else 0.94f,
        animationSpec = tween(motion.durationMid, easing = NaiveEasing),
        label = "nativeButtonPopoverScale",
    )
    val leftSlot = if (icon == null) {
        leading
    } else if (iconPlacement == NativeButtonIconPlacement.Left) {
        icon
    } else {
        leading
    }
    val rightSlot = if (icon == null) {
        trailing
    } else if (iconPlacement == NativeButtonIconPlacement.Right) {
        icon
    } else {
        trailing
    }
    Box(
        modifier = modifier
            .zIndex(groupZIndex)
            .then(if (block && !effectiveCircle) Modifier.fillMaxWidth() else Modifier)
            .then(if (effectiveCircle) Modifier.size(minHeight) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .padding(
                    start = wavePaddingStart,
                    top = wavePaddingTop,
                    end = wavePaddingEnd,
                    bottom = wavePaddingBottom,
                )
                .shadow(
                    elevation = subtleShadowElevation.dp,
                    shape = shape,
                    ambientColor = subtleShadowColor,
                    spotColor = subtleShadowColor,
                )
                .background(background, shape)
                .focusable(enabled = focusable && enabledNow)
                .onFocusChanged { state ->
                    if (!state.isFocused) keyPressed = false
                }
                .onPreviewKeyEvent { event ->
                    if (!keyboard || !focusable || !enabledNow || loading) return@onPreviewKeyEvent false
                    val isTrigger = event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar
                    if (!isTrigger) return@onPreviewKeyEvent false
                    when (event.type) {
                        KeyEventType.KeyDown -> {
                            keyPressed = true
                            true
                        }
                        KeyEventType.KeyUp -> {
                            val shouldClick = keyPressed
                            keyPressed = false
                            if (shouldClick) {
                                onClick()
                                playReleaseWave()
                            }
                            true
                        }
                        else -> false
                    }
                }
                .hoverable(
                    interactionSource = interactionSource,
                    enabled = true,
                )
                .clickable(
                    enabled = enabledNow && !loading,
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = {
                        onClick()
                        playReleaseWave()
                    },
                )
                .pointerHoverIcon(nativeClickablePointerIcon(enabledNow && !loading))
                .defaultMinSize(minHeight = minHeight)
                .drawWithContent {
                    drawContent()
                    val minDim = kotlin.math.min(this.size.width, this.size.height)
                    fun radiusPx(corner: Dp): Float = corner.toPx().coerceAtMost(minDim / 2f)
                    fun roundRectPath(spread: Float): Path {
                        val ts = (radiusPx(cornerTopStart) + spread).coerceAtLeast(0f)
                        val te = (radiusPx(cornerTopEnd) + spread).coerceAtLeast(0f)
                        val be = (radiusPx(cornerBottomEnd) + spread).coerceAtLeast(0f)
                        val bs = (radiusPx(cornerBottomStart) + spread).coerceAtLeast(0f)
                        return Path().apply {
                            addRoundRect(
                                RoundRect(
                                    left = -spread,
                                    top = -spread,
                                    right = this@drawWithContent.size.width + spread,
                                    bottom = this@drawWithContent.size.height + spread,
                                    topLeftCornerRadius = CornerRadius(ts, ts),
                                    topRightCornerRadius = CornerRadius(te, te),
                                    bottomRightCornerRadius = CornerRadius(be, be),
                                    bottomLeftCornerRadius = CornerRadius(bs, bs),
                                ),
                            )
                        }
                    }
                    if (shouldDashedBorder) {
                        val strokeWidth = when {
                            pressed -> 1.6.dp.toPx()
                            hovered -> 1.45.dp.toPx()
                            else -> 1.35.dp.toPx()
                        }
                        drawPath(
                            path = roundRectPath(0f),
                            color = dashedStrokeColor,
                            style = Stroke(
                                width = strokeWidth,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f)),
                            ),
                        )
                    }
                    if (!shouldDashedBorder && borderColor.alpha > 0f) {
                        val borderStroke = when {
                            pressed -> 1.55.dp.toPx()
                            hovered -> 1.1.dp.toPx()
                            else -> 1.dp.toPx()
                        }
                        drawPath(
                            path = roundRectPath(0f),
                            color = borderColor,
                            style = Stroke(width = borderStroke),
                        )
                    }
                    if (supportsWave && waveAlpha.value > 0.001f) {
                        val spread = 4.5.dp.toPx() * waveProgress.value
                        val waveStrokeWidth = waveStroke.value.dp.toPx()
                        drawPath(
                            path = roundRectPath(spread),
                            color = waveColor.copy(alpha = waveAlpha.value),
                            style = Stroke(width = waveStrokeWidth),
                        )
                    }
                }
                .padding(
                    horizontal = if (effectiveCircle) 0.dp else horizontalPadding,
                    vertical = if (effectiveCircle) 0.dp else verticalPadding,
                )
                .defaultMinSize(minHeight = minHeight),
            contentAlignment = Alignment.Center,
        ) {
            if (effectiveCircle) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    when {
                        loading -> NativeButtonSpinner(color = foreground, spinProps = spinProps)
                        icon != null -> icon()
                        leading != null -> leading()
                        text.isNotEmpty() -> Text(
                        text = text,
                        color = foreground,
                        fontWeight = FontWeight.Medium,
                        fontSize = labelFontSize,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                        trailing != null -> trailing()
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .then(if (block) Modifier.fillMaxWidth() else Modifier)
                        .defaultMinSize(minHeight = minHeight),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(contentGap, Alignment.CenterHorizontally),
                ) {
                    if (loading) {
                        NativeButtonSpinner(color = foreground, spinProps = spinProps)
                    } else {
                        leftSlot?.invoke()
                    }

                    if (showInlineTag) {
                        val isSolidAccent = resolvedLevel == NativeButtonLevel.Solid && resolvedTone != NativeButtonTone.Default
                        val preferGreenTag = resolvedTone == NativeButtonTone.Default || (isSolidAccent && toneTokens.accent.luminance() > 0.78f)
                        val inlineBg = if (preferGreenTag) {
                            palette.primary.copy(alpha = if (palette.isDark) 0.26f else 0.14f)
                        } else if (isSolidAccent) {
                            Color.White.copy(alpha = if (palette.isDark) 0.26f else 0.22f)
                        } else if (resolvedTone == NativeButtonTone.Default) {
                            palette.cardAlt
                        } else {
                            toneTokens.accent.copy(alpha = if (palette.isDark) 0.26f else 0.14f)
                        }
                        val inlineText = if (preferGreenTag) {
                            if (palette.isDark) palette.primarySuppl else palette.primaryPressed
                        } else if (isSolidAccent) {
                            Color.White
                        } else if (resolvedTone == NativeButtonTone.Default) {
                            palette.textMuted
                        } else {
                            toneTokens.accent
                        }
                        val inlineBorder = if (preferGreenTag) {
                            palette.primary.copy(alpha = if (palette.isDark) 0.54f else 0.32f)
                        } else if (isSolidAccent) {
                            Color.White.copy(alpha = 0.46f)
                        } else {
                            inlineText.copy(alpha = 0.24f)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(inlineBg, RoundedCornerShape(999.dp))
                                .border(1.dp, inlineBorder, RoundedCornerShape(999.dp))
                                .padding(horizontal = 6.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = tag!!,
                                color = inlineText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }

                    if (text.isNotEmpty()) {
                        Text(
                            text = text,
                            color = foreground,
                            fontWeight = FontWeight.Medium,
                            fontSize = labelFontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (!loading) {
                        rightSlot?.invoke()
                    }
                }
            }
        }

        if (!tag.isNullOrBlank() && tagOnHover && popoverAlpha > 0.01f) {
            val popoverPositionProvider = remember {
                NativeButtonPopoverPositionProvider(
                    gapPx = 4,
                    marginPx = 8,
                )
            }
            Popup(
                popupPositionProvider = popoverPositionProvider,
                properties = PopupProperties(focusable = false, dismissOnBackPress = false, dismissOnClickOutside = false),
            ) {
                val hoverTagBackground = if (palette.isDark) Color(0xFF4A4A51) else Color(0xFF1F1F23)
                val hoverTagBorder = if (palette.isDark) Color(0xFF62626A) else Color(0xFF2A2A30)
                val hoverTagText = Color.White
                val hoverTagShape = RoundedCornerShape(metrics.radiusLarge)
                Column(
                    modifier = Modifier.scale(popoverScale),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .clip(hoverTagShape)
                            .background(hoverTagBackground.copy(alpha = popoverAlpha), hoverTagShape)
                            .border(1.dp, hoverTagBorder.copy(alpha = popoverAlpha), hoverTagShape)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = tag!!,
                            color = hoverTagText.copy(alpha = popoverAlpha),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    Canvas(
                        modifier = Modifier
                            .offset(y = (-1).dp)
                            .size(14.dp, 8.dp),
                    ) {
                        val canvasWidth = this.size.width
                        val canvasHeight = this.size.height
                        val path = Path().apply {
                            moveTo(canvasWidth / 2f, canvasHeight)
                            lineTo(0f, 0f)
                            lineTo(canvasWidth, 0f)
                            close()
                        }
                        drawPath(
                            path = path,
                            color = hoverTagBackground.copy(alpha = popoverAlpha),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeButtonSpinner(
    color: Color,
    spinProps: NativeButtonSpinProps,
) {
    NativeLoadingSpinner(
        size = 14.dp,
        color = color,
        strokeWidth = spinProps.strokeWidth,
        scale = spinProps.scale,
    )
}

