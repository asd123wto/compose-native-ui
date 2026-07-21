package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativeui.theme.nativeThemeColorAnimationSpec

private val NaiveEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NaiveEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)

val LocalNativeButtonContentColor = staticCompositionLocalOf { Color.Unspecified }

internal data class NativeButtonDisabledContentOverride(
    val color: Color,
    val opacity: Float,
)

internal val LocalNativeButtonDisabledContentOverride =
    staticCompositionLocalOf<NativeButtonDisabledContentOverride?> { null }

private fun naiveCompositeColor(base: Color, overlay: Color, overlayAlpha: Float): Color {
    val baseAlpha = base.alpha
    val outAlpha = overlayAlpha + baseAlpha * (1f - overlayAlpha)
    if (outAlpha <= 0f) return Color.Transparent
    return Color(
        red = (overlay.red * overlayAlpha + base.red * baseAlpha * (1f - overlayAlpha)) / outAlpha,
        green = (overlay.green * overlayAlpha + base.green * baseAlpha * (1f - overlayAlpha)) / outAlpha,
        blue = (overlay.blue * overlayAlpha + base.blue * baseAlpha * (1f - overlayAlpha)) / outAlpha,
        alpha = outAlpha,
    )
}

private fun createNaiveHoverColor(color: Color): Color = naiveCompositeColor(color, Color.White, 0.16f)

private fun createNaivePressedColor(color: Color): Color = naiveCompositeColor(color, Color.Black, 0.12f)

/**
 * @author ltty
 */
enum class NativeButtonTone {
    Default, Primary, Info, Success, Warning, Error
}

/**
 * @author ltty
 */
enum class NativeButtonType {
    Default, Tertiary, Primary, Info, Success, Warning, Error
}

/**
 * @author ltty
 */
enum class NativeButtonLevel {
    Solid, Secondary, Tertiary, Quaternary, Ghost, Text
}

/**
 * @author ltty
 */
enum class NativeButtonIconPlacement {
    Left, Right
}

/**
 * @author ltty
 */
enum class NativeButtonAttrType {
    Button, Submit, Reset
}

/**
 * @author ltty
 */
enum class NativeButtonPreviewState {
    Hover, Pressed
}

/**
 * @author ltty
 */
data class NativeButtonSpinProps(
    val strokeWidth: Float = 2f,
    val scale: Float = 1f,
)

/**
 * @author ltty
 */
data class NativeButtonPressRepeat(
    val thresholdMillis: Long = 800L,
    val intervalMillis: Long = 100L,
    val onRepeat: () -> Unit,
)

/** Per-instance visual overrides for the Button's stable public parts. */
@Immutable
data class NativeButtonStyle(
    val root: NativePartStyle? = null,
    val label: NativePartStyle? = null,
    val icon: NativePartStyle? = null,
)

/**
 * Semantic handlers for the public button parts. Only [root] owns focus;
 * label and icon handlers observe pointer interactions without becoming focus targets.
 */
@Immutable
data class NativeButtonInteractions(
    val root: NativeInteractions? = null,
    val label: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
)

private enum class NativeButtonPartTarget {
    Root,
    Label,
    LeadingIcon,
    TrailingIcon,
    CircleIcon,
}

private val LocalNativeButtonGroupSize = staticCompositionLocalOf<NativeSize?> { null }
private val LocalNativeButtonGroupWaveOverflowPadding = staticCompositionLocalOf<Dp?> { null }

private enum class NativeButtonGroupCollapseType {
    Default, Primary, Info, Success, Warning, Error
}

private data class NativeButtonGroupItem(
    val key: Any,
    val type: NativeButtonGroupCollapseType = NativeButtonGroupCollapseType.Default,
    val ghost: Boolean = false,
)

private class NativeButtonGroupContext(val vertical: Boolean) {
    private val items = mutableStateListOf<NativeButtonGroupItem>()

    fun register(key: Any) {
        if (items.none { it.key === key }) items.add(NativeButtonGroupItem(key = key))
    }

    fun unregister(key: Any) {
        items.removeAll { it.key === key }
    }

    fun update(key: Any, type: NativeButtonGroupCollapseType, ghost: Boolean) {
        val index = items.indexOfFirst { it.key === key }
        if (index >= 0) {
            val item = items[index]
            if (item.type != type || item.ghost != ghost) {
                items[index] = item.copy(type = type, ghost = ghost)
            }
        }
    }

    fun indexOf(key: Any): Int = items.indexOfFirst { it.key === key }

    fun previousOf(key: Any): NativeButtonGroupItem? {
        val index = indexOf(key)
        return if (index > 0) items[index - 1] else null
    }

    val count: Int
        get() = items.size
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
                verticalArrangement = Arrangement.spacedBy(0.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                content()
            }
        } else {
            Row(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                content()
            }
        }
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
    pressRepeat: NativeButtonPressRepeat? = null,
    waveOverflowPadding: Dp = 6.dp,
    tag: String? = null,
    tagOnHover: Boolean = false,
    previewState: NativeButtonPreviewState? = null,
    style: NativeButtonStyle = NativeButtonStyle(),
    interactions: NativeButtonInteractions = NativeButtonInteractions(),
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: (@Composable RowScope.() -> Unit)? = null,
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
    val disabledContentOverride = LocalNativeButtonDisabledContentOverride.current
    val inButtonGroup = groupContext != null
    val inputGroupContext = LocalNativeInputGroupContext.current
    val inInputGroup = inputGroupContext != null
    val effectiveCircle = circle
    val effectiveRound = round
    val groupItemKey = remember { Any() }
    val inputGroupItemKey = remember { Any() }
    DisposableEffect(groupContext, groupItemKey) {
        groupContext?.register(groupItemKey)
        onDispose {
            groupContext?.unregister(groupItemKey)
        }
    }
    DisposableEffect(inputGroupContext, inputGroupItemKey) {
        inputGroupContext?.register(inputGroupItemKey)
        onDispose {
            inputGroupContext?.unregister(inputGroupItemKey)
        }
    }
    val groupIndex = groupContext?.indexOf(groupItemKey) ?: -1
    val groupCount = groupContext?.count ?: 0
    val isGroupFirst = inButtonGroup && groupIndex == 0
    val isGroupLast = inButtonGroup && groupIndex == groupCount - 1 && groupIndex >= 0
    val inputGroupIndex = inputGroupContext?.indexOf(inputGroupItemKey) ?: -1
    val inputGroupCount = inputGroupContext?.count ?: 0
    val formFieldState = rememberNativeFormFieldState(
        size = size ?: groupedSize,
        disabled = null,
        status = null,
        defaultSize = buttonDefaults?.size ?: NativeSize.Medium,
    )
    val resolvedSize = formFieldState.size
    val resolvedDisabled = disabled || formFieldState.disabled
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
    val groupCollapseType = when (resolvedTone) {
        NativeButtonTone.Default -> NativeButtonGroupCollapseType.Default
        NativeButtonTone.Primary -> NativeButtonGroupCollapseType.Primary
        NativeButtonTone.Info -> NativeButtonGroupCollapseType.Info
        NativeButtonTone.Success -> NativeButtonGroupCollapseType.Success
        NativeButtonTone.Warning -> NativeButtonGroupCollapseType.Warning
        NativeButtonTone.Error -> NativeButtonGroupCollapseType.Error
    }
    val groupCollapseGhost = resolvedLevel == NativeButtonLevel.Ghost
    SideEffect {
        groupContext?.update(groupItemKey, groupCollapseType, groupCollapseGhost)
    }
    val previousGroupItem = groupContext?.previousOf(groupItemKey)
    val collapseLeadingGroupBorder = inButtonGroup &&
        groupIndex > 0 &&
        previousGroupItem != null &&
        (
            (groupCollapseType == NativeButtonGroupCollapseType.Default &&
                previousGroupItem.type == NativeButtonGroupCollapseType.Default) ||
                (previousGroupItem.ghost && previousGroupItem.type == groupCollapseType)
            )
    val enabledNow = enabled && !resolvedDisabled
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
    var focused by remember { mutableStateOf(false) }
    var labelHovered by remember { mutableStateOf(false) }
    var iconHovered by remember { mutableStateOf(false) }
    val interactionTracker = remember { NativePartInteractionTracker(NativeButtonPartTarget.Root) }
    var longPressJob by remember { mutableStateOf<Job?>(null) }
    var longPressFired by remember { mutableStateOf(false) }
    var pendingPressPosition by remember { mutableStateOf<Offset?>(null) }
    var primaryPointerPending by remember { mutableStateOf(false) }
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeButtonStyle() || interactions != NativeButtonInteractions()

    fun partInteractions(part: NativeButtonPartTarget): NativeInteractions? {
        return when (part) {
            NativeButtonPartTarget.Root -> interactions.root
            NativeButtonPartTarget.Label -> interactions.label
            NativeButtonPartTarget.LeadingIcon,
            NativeButtonPartTarget.TrailingIcon,
            NativeButtonPartTarget.CircleIcon -> interactions.icon
        }
    }

    fun dispatchPartInteraction(
        snapshot: NativePartPointerSnapshot<NativeButtonPartTarget>,
        kind: NativeInteractionKind,
    ): NativePointerEvent {
        val event = snapshot.toEvent()
        dispatchNativeInteraction(
            part = partInteractions(snapshot.part),
            root = interactions.root,
            partIsRoot = snapshot.part == NativeButtonPartTarget.Root,
            kind = kind,
            event = event,
        )
        return event
    }

    fun cancelPendingGesture(resetLongPress: Boolean) {
        longPressJob?.cancel()
        longPressJob = null
        interactionTracker.cancelPending()
        pendingPressPosition = null
        primaryPointerPending = false
        if (resetLongPress) longPressFired = false
    }

    DisposableEffect(Unit) {
        onDispose { cancelPendingGesture(resetLongPress = true) }
    }
    LaunchedEffect(enabledNow, loading, interactions, hasCustomization) {
        keyPressed = false
        cancelPendingGesture(resetLongPress = true)
        if (!enabledNow) {
            if (labelHovered) interactions.label?.onHoverChange?.invoke(false)
            if (iconHovered) interactions.icon?.onHoverChange?.invoke(false)
            labelHovered = false
            iconHovered = false
        }
    }

    val toneTokens = color?.let { custom ->
        val onSolidColor = if (palette.isDark) Color.Black else Color.White
        semanticTokens.primaryTone.copy(
            accent = custom,
            accentHover = createNaiveHoverColor(custom),
            accentPressed = createNaivePressedColor(custom),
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
            resolvedTone == NativeButtonTone.Default -> Color.Transparent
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
            resolvedTone == NativeButtonTone.Default -> Color.Transparent
            else -> toneTokens.accentHover
        }
        NativeButtonLevel.Secondary -> if (resolvedTone == NativeButtonTone.Default) {
            semanticTokens.defaultSolidBackground.hover
        } else {
            toneTokens.accent.copy(alpha = 0.22f)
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
            resolvedTone == NativeButtonTone.Default -> Color.Transparent
            else -> toneTokens.accentPressed
        }
        NativeButtonLevel.Secondary -> if (resolvedTone == NativeButtonTone.Default) {
            semanticTokens.defaultSolidBackground.pressed
        } else {
            toneTokens.accent.copy(alpha = 0.28f)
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
    val propTextInteractionColor = when {
        isTextButton || isGhostLikeButton -> textColor ?: color
        else -> null
    }
    val disabledBackground = when {
        isTextButton || isGhostLikeButton -> Color.Transparent
        isSecondaryButton -> if (resolvedTone == NativeButtonTone.Default && !isCustomColor) {
            semanticTokens.defaultSolidBackground.rest
        } else {
            toneTokens.accent.copy(alpha = 0.16f)
        }
        isTertiaryButton -> semanticTokens.defaultSolidBackground.rest
        isQuaternaryButton -> Color.Transparent
        isPlainSolid && (resolvedTone != NativeButtonTone.Default || isCustomColor) -> toneTokens.accent
        else -> Color.Transparent
    }
    val disabledForeground = when {
        disabledContentOverride != null -> disabledContentOverride.color
        textColor != null -> textColor
        isTextButton -> if (isCustomColor) toneTokens.accent else palette.text
        isGhostLikeButton -> when {
            isCustomColor -> toneTokens.accent
            resolvedTone == NativeButtonTone.Default -> palette.text
            else -> toneTokens.accent
        }
        isSecondaryButton || isTertiaryButton || isQuaternaryButton -> defaultText
        isPlainSolid && (resolvedTone != NativeButtonTone.Default || isCustomColor) -> toneTokens.onSolid
        else -> if (typeIsTertiary && !resolvedStrong) palette.textMuted else palette.text
    }
    val disabledBorder = when {
        !resolvedBordered -> Color.Transparent
        isTextButton || isSecondaryButton || isTertiaryButton || isQuaternaryButton -> Color.Transparent
        isGhostLikeButton && resolvedTone == NativeButtonTone.Default && !isCustomColor -> semanticTokens.defaultSolidBorder.rest
        isGhostLikeButton && (resolvedTone != NativeButtonTone.Default || isCustomColor) -> toneTokens.accent
        isPlainSolid && resolvedTone == NativeButtonTone.Default && !isCustomColor -> semanticTokens.defaultSolidBorder.rest
        isPlainSolid && (resolvedTone != NativeButtonTone.Default || isCustomColor) -> toneTokens.accent
        else -> Color.Transparent
    }
    val background by animateColorAsState(
        targetValue = when {
            !enabledNow -> disabledBackground
            pressed -> pressedBackground
            hovered -> hoverBackground
            else -> baseBackground
        },
        animationSpec = nativeThemeColorAnimationSpec(motion.durationMid, NaiveEasing),
        label = "nativeButtonBackground",
    )
    val foreground by animateColorAsState(
        targetValue = when {
            !enabledNow -> disabledForeground
            propTextInteractionColor != null && pressed -> createNaivePressedColor(propTextInteractionColor)
            propTextInteractionColor != null && hovered -> createNaiveHoverColor(propTextInteractionColor)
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
        animationSpec = nativeThemeColorAnimationSpec(motion.durationMid, NaiveEasing),
        label = "nativeButtonForeground",
    )
    val staticBorderColor by animateColorAsState(
        targetValue = when {
            !enabledNow -> disabledBorder
            baseBorder.alpha <= 0f -> Color.Transparent
            else -> baseBorder
        },
        animationSpec = nativeThemeColorAnimationSpec(motion.durationMid, NaiveEasing),
        label = "nativeButtonStaticBorder",
    )
    val stateBorderColor by animateColorAsState(
        targetValue = when {
            !enabledNow -> Color.Transparent
            baseBorder.alpha <= 0f -> Color.Transparent
            pressed && resolvedTone == NativeButtonTone.Default && !isCustomColor -> semanticTokens.defaultSolidBorder.pressed
            hovered && resolvedTone == NativeButtonTone.Default && !isCustomColor -> semanticTokens.defaultSolidBorder.hover
            pressed && resolvedTone == NativeButtonTone.Default && isCustomColor -> toneTokens.accentPressed
            hovered && resolvedTone == NativeButtonTone.Default && isCustomColor -> toneTokens.accentHover
            pressed && resolvedTone != NativeButtonTone.Default -> toneTokens.accentPressed
            hovered && resolvedTone != NativeButtonTone.Default -> toneTokens.accentHover
            else -> Color.Transparent
        },
        animationSpec = nativeThemeColorAnimationSpec(motion.durationMid, NaiveEasing),
        label = "nativeButtonStateBorder",
    )
    val dashedStrokeColor by animateColorAsState(
        targetValue = when {
            !enabledNow -> disabledBorder
            resolvedTone == NativeButtonTone.Default && pressed -> palette.primaryPressed
            resolvedTone == NativeButtonTone.Default && hovered -> palette.primaryHover
            resolvedTone == NativeButtonTone.Default -> semanticTokens.defaultSolidBorder.rest
            pressed -> toneTokens.accentPressed.copy(alpha = if (palette.isDark) 0.98f else 0.9f)
            hovered -> toneTokens.accentHover.copy(alpha = if (palette.isDark) 0.94f else 0.86f)
            else -> toneTokens.accent.copy(alpha = if (palette.isDark) 0.9f else 0.8f)
        },
        animationSpec = nativeThemeColorAnimationSpec(motion.durationMid, NaiveEasing),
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
    val iconSize = when (resolvedSize) {
        NativeSize.Tiny -> 14.dp
        NativeSize.Small -> 18.dp
        NativeSize.Medium -> 18.dp
        NativeSize.Large -> 20.dp
    }
    val labelFontSize = when (resolvedSize) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val labelFontWeight = if (resolvedStrong) FontWeight.SemiBold else FontWeight.Medium
    val baseCorner = if (effectiveCircle || effectiveRound) 999.dp else metrics.radiusSmall
    val (cornerTopStart, cornerTopEnd, cornerBottomEnd, cornerBottomStart) = when {
        inInputGroup && inputGroupCount > 1 && inputGroupIndex == 0 -> {
            listOf(baseCorner, 0.dp, 0.dp, baseCorner)
        }
        inInputGroup && inputGroupCount > 1 && inputGroupIndex == inputGroupCount - 1 && inputGroupIndex >= 0 -> {
            listOf(0.dp, baseCorner, baseCorner, 0.dp)
        }
        inInputGroup && inputGroupCount > 1 -> {
            listOf(0.dp, 0.dp, 0.dp, 0.dp)
        }
        inButtonGroup && groupCount > 1 && groupContext.vertical && isGroupFirst -> {
            listOf(baseCorner, baseCorner, 0.dp, 0.dp)
        }
        inButtonGroup && groupCount > 1 && groupContext.vertical && isGroupLast -> {
            listOf(0.dp, 0.dp, baseCorner, baseCorner)
        }
        inButtonGroup && groupCount > 1 && groupContext.vertical -> {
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
        resolvedLevel != NativeButtonLevel.Quaternary &&
        resolvedLevel != NativeButtonLevel.Text &&
        staticBorderColor.alpha > 0f
    val supportsWave = resolvedLevel != NativeButtonLevel.Text &&
        !isSecondaryButton &&
        !isTertiaryButton &&
        !isQuaternaryButton
    val waveProgress = remember { Animatable(0f) }
    val waveAlpha = remember { Animatable(0f) }
    val waveColor = toneTokens.ripple
    val waveStartAlpha = if (palette.isDark) 0.8f else 0.6f
    val waveDuration = 600
    val disabledOpacity = disabledContentOverride?.opacity ?: if (palette.isDark) 0.38f else 0.5f
    val resolvedWaveOverflowPadding = groupWaveOverflowPadding ?: waveOverflowPadding
    val subtleShadowEnabled = !inButtonGroup && !inInputGroup && (isSecondaryButton || isTertiaryButton)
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
    val inputGroupZIndex = when {
        !inInputGroup -> 0f
        inputGroupIndex < 0 || inputGroupCount <= 1 -> 1f
        hovered || pressed || keyPressed -> (inputGroupCount + 2).toFloat()
        else -> (inputGroupCount - inputGroupIndex).toFloat()
    }
    val resolvedZIndex = if (inInputGroup) inputGroupZIndex else groupZIndex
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
            launch {
                waveProgress.animateTo(1f, tween(waveDuration, easing = NaiveEaseOut))
            }
            launch {
                waveAlpha.animateTo(0f, tween(waveDuration, easing = NaiveEaseOut))
            }
        }
    }

    fun performPrimaryClick() {
        val pointerActivation = primaryPointerPending
        primaryPointerPending = false
        if (longPressFired) {
            longPressFired = false
            interactionTracker.takePrimary()
            return
        }
        onClick()
        playReleaseWave()
        val snapshot = (
            if (pointerActivation) {
                interactionTracker.takePrimary()
            } else {
                interactionTracker.takePrimaryOrKeyboard()
            }
        ) ?: return
        dispatchPartInteraction(snapshot, NativeInteractionKind.Click)
        if (interactionTracker.isDoubleClick(snapshot)) {
            dispatchPartInteraction(snapshot, NativeInteractionKind.DoubleClick)
        }
    }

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
    val loadingOnLeft = loading && iconPlacement == NativeButtonIconPlacement.Left
    val loadingOnRight = loading && iconPlacement == NativeButtonIconPlacement.Right
    val clickTriggerActivation = LocalNativeClickTriggerActivation.current
    val showLeftSlot = leftSlot != null || loadingOnLeft
    val showRightSlot = rightSlot != null || loadingOnRight
    val hasMainContent = content != null || text.isNotEmpty() || showInlineTag
    val iconOnlyTextButton = isTextButton && !effectiveCircle && !hasMainContent && (showLeftSlot || showRightSlot || loading)
    val contentMinHeight = if (iconOnlyTextButton) 0.dp else minHeight
    val contentHorizontalPadding = if (effectiveCircle || iconOnlyTextButton) 0.dp else horizontalPadding
    val contentVerticalPadding = if (effectiveCircle || iconOnlyTextButton) 0.dp else verticalPadding
    val rootPartState = NativePartState(
        enabled = enabledNow,
        disabled = !enabledNow,
        loading = loading,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
    )
    val labelPartState = rootPartState.copy(hovered = labelHovered)
    val iconPartState = rootPartState.copy(hovered = iconHovered)
    val inspectionEnabled = nativeInspectionEnabled()
    val rootStyleModifier = style.root?.resolve(rootPartState) ?: Modifier
    val labelStyleModifier = style.label?.resolve(labelPartState) ?: Modifier
    val iconStyleModifier = style.icon?.resolve(iconPartState) ?: Modifier
    val hasLabelCustomization = style.label != null || interactions.label != null
    val hasIconCustomization = style.icon != null || interactions.icon != null
    val circlePartTarget = when {
        !effectiveCircle -> null
        loading -> NativeButtonPartTarget.CircleIcon
        content != null -> NativeButtonPartTarget.Label
        icon != null || leading != null -> NativeButtonPartTarget.CircleIcon
        text.isNotEmpty() -> NativeButtonPartTarget.Label
        trailing != null -> NativeButtonPartTarget.CircleIcon
        else -> null
    }
    val activePartTargets = buildSet {
        if (hasLabelCustomization) {
            if (effectiveCircle) {
                if (circlePartTarget == NativeButtonPartTarget.Label) add(NativeButtonPartTarget.Label)
            } else if (content != null || text.isNotEmpty()) {
                add(NativeButtonPartTarget.Label)
            }
        }
        if (hasIconCustomization) {
            if (effectiveCircle) {
                if (circlePartTarget == NativeButtonPartTarget.CircleIcon) add(NativeButtonPartTarget.CircleIcon)
            } else {
                if (showLeftSlot) add(NativeButtonPartTarget.LeadingIcon)
                if (showRightSlot) add(NativeButtonPartTarget.TrailingIcon)
            }
        }
    }
    SideEffect {
        interactionTracker.retainParts(activePartTargets)
    }

    @Composable
    fun Modifier.buttonPartTarget(
        part: NativeButtonPartTarget,
        onHoverChange: (Boolean) -> Unit,
    ): Modifier {
        val inspected = nativePartInspection(
            component = "NativeButton",
            part = when (part) {
                NativeButtonPartTarget.Root -> "root"
                NativeButtonPartTarget.Label -> "label"
                NativeButtonPartTarget.LeadingIcon,
                NativeButtonPartTarget.TrailingIcon,
                NativeButtonPartTarget.CircleIcon -> "icon"
            },
            stableKey = when (part) {
                NativeButtonPartTarget.LeadingIcon -> "leading"
                NativeButtonPartTarget.TrailingIcon -> "trailing"
                NativeButtonPartTarget.CircleIcon -> "circle"
                else -> null
            },
            state = when (part) {
                NativeButtonPartTarget.Root -> rootPartState
                NativeButtonPartTarget.Label -> labelPartState
                NativeButtonPartTarget.LeadingIcon,
                NativeButtonPartTarget.TrailingIcon,
                NativeButtonPartTarget.CircleIcon -> iconPartState
            },
        )
        val enabled = when (part) {
            NativeButtonPartTarget.Root -> style.root != null || interactions.root != null
            NativeButtonPartTarget.Label -> style.label != null || interactions.label != null
            NativeButtonPartTarget.LeadingIcon,
            NativeButtonPartTarget.TrailingIcon,
            NativeButtonPartTarget.CircleIcon -> style.icon != null || interactions.icon != null
        }
        val partHovered = when (part) {
            NativeButtonPartTarget.Root -> hovered
            NativeButtonPartTarget.Label -> labelHovered
            NativeButtonPartTarget.LeadingIcon,
            NativeButtonPartTarget.TrailingIcon,
            NativeButtonPartTarget.CircleIcon -> iconHovered
        }
        return nativeTrackedInteractionTarget(
            modifier = inspected,
            tracker = interactionTracker,
            part = part,
            enabled = enabled && enabledNow,
            hovered = partHovered,
            onHoverChange = onHoverChange,
            resolveInteractions = ::partInteractions,
            onRemovePart = {
                interactionTracker.removePart(it)
                cancelPendingGesture(resetLongPress = true)
            },
        )
    }

    var rootHoverInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(hovered) {
        if (rootHoverInitialized) {
            interactions.root?.onHoverChange?.invoke(hovered)
        } else {
            rootHoverInitialized = true
        }
    }
    val rootCustomizationModifier = if (hasCustomization) {
        Modifier
            .onGloballyPositioned(interactionTracker::updateRootCoordinates)
            .nativeOnPointerEvent(PointerEventType.Press) { pointerEvent ->
                if (!enabledNow || loading) return@nativeOnPointerEvent
                val change = pointerEvent.changes.firstOrNull() ?: return@nativeOnPointerEvent
                if (
                    shouldCancelNativePointerGesture(
                        pressPosition = change.position,
                        currentPosition = change.position,
                        consumed = change.isConsumed,
                        touchSlop = touchSlop,
                    )
                ) return@nativeOnPointerEvent
                val snapshot = interactionTracker.snapshot(pointerEvent)
                when (snapshot.button) {
                    NativePointerButton.Secondary -> {
                        interactionTracker.rememberContext(snapshot)
                        pendingPressPosition = snapshot.position
                    }
                    NativePointerButton.Primary,
                    NativePointerButton.Touch -> {
                        interactionTracker.rememberPrimary(snapshot)
                        pendingPressPosition = snapshot.position
                        primaryPointerPending = true
                        longPressFired = false
                        longPressJob?.cancel()
                        val partLongPress = partInteractions(snapshot.part)?.onLongPress
                        val rootLongPress = interactions.root?.onLongPress
                        if (partLongPress != null || rootLongPress != null) {
                            longPressJob = scope.launch {
                                delay(500L)
                                if (interactionTracker.isPartTracked(snapshot.part)) {
                                    longPressFired = true
                                    dispatchPartInteraction(snapshot, NativeInteractionKind.LongPress)
                                }
                            }
                        }
                    }
                    else -> Unit
                }
            }
            .nativeOnPointerEvent(PointerEventType.Move, pass = PointerEventPass.Final) { pointerEvent ->
                val origin = pendingPressPosition ?: return@nativeOnPointerEvent
                val change = pointerEvent.changes.firstOrNull()
                if (
                    shouldCancelNativePointerGesture(
                        pressPosition = origin,
                        currentPosition = change?.position,
                        consumed = change?.isConsumed ?: true,
                        touchSlop = touchSlop,
                    )
                ) {
                    cancelPendingGesture(resetLongPress = false)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Release) { pointerEvent ->
                longPressJob?.cancel()
                longPressJob = null
                pendingPressPosition = null
                val releaseConsumed = pointerEvent.changes.any { it.isConsumed }
                if (releaseConsumed) {
                    interactionTracker.cancelPrimary()
                    primaryPointerPending = false
                    longPressFired = false
                }
                val snapshot = interactionTracker.takeContext()
                if (snapshot != null && !releaseConsumed && enabledNow && !loading) {
                    primaryPointerPending = false
                    val event = dispatchPartInteraction(snapshot, NativeInteractionKind.ContextClick)
                    val suppressDefault = event.isConsumed ||
                        partInteractions(snapshot.part).suppressesDefaultContextMenu() ||
                        interactions.root.suppressesDefaultContextMenu()
                    if (suppressDefault) pointerEvent.changes.forEach { it.consume() }
                }
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                cancelPendingGesture(resetLongPress = true)
            }
    } else {
        Modifier
    }
    NativeComponentInspection(
        component = "NativeButton",
        modifier = modifier,
        state = rootPartState,
        properties = nativeInspectionProperties(
            "type" to nativeInspectionChoice(type ?: NativeButtonType.Default),
            "tone" to nativeInspectionChoice(resolvedTone),
            "level" to nativeInspectionChoice(resolvedLevel),
            "size" to nativeInspectionChoice(resolvedSize),
            "loading" to nativeInspectionBoolean(loading),
            "circle" to nativeInspectionBoolean(effectiveCircle),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .zIndex(resolvedZIndex)
            .then(if (block && !effectiveCircle) Modifier.fillMaxWidth() else Modifier)
            .then(if (effectiveCircle) Modifier.size(minHeight) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        NativeTooltip(
            disabled = tag.isNullOrBlank() || !tagOnHover,
            show = showHoverTagPopover,
            placement = NativeTooltipPlacement.Top,
            arrow = true,
            tooltip = {
                Text(
                    text = tag.orEmpty(),
                    color = Color.White,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Medium,
                )
            },
        ) {
            Box(
                modifier = Modifier
                    .alpha(if (enabledNow) 1f else disabledOpacity)
                    .shadow(
                        elevation = subtleShadowElevation.dp,
                        shape = shape,
                        ambientColor = subtleShadowColor,
                        spotColor = subtleShadowColor,
                    )
                    .background(background, shape)
                    .onFocusChanged { state ->
                        if (focused != state.isFocused) {
                            focused = state.isFocused
                            interactions.root?.onFocusChange?.invoke(state.isFocused)
                        }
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
                                    performPrimaryClick()
                                    clickTriggerActivation?.invoke()
                                }
                                true
                            }
                            else -> false
                        }
                    }
                    .focusable(enabled = focusable && enabledNow)
                    .hoverable(
                        interactionSource = interactionSource,
                        enabled = true,
                    )
                    .then(
                        if (pressRepeat == null) {
                            Modifier.clickable(
                                enabled = enabledNow && !loading,
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = ::performPrimaryClick,
                            )
                        } else {
                            Modifier.pointerInput(enabledNow, loading, pressRepeat) {
                                detectTapGestures(
                                    onPress = { offset ->
                                        if (!enabledNow || loading) return@detectTapGestures
                                        val press = PressInteraction.Press(offset)
                                        interactionSource.emit(press)
                                        coroutineScope {
                                            var repeated = false
                                            val repeatJob = launch {
                                                delay(pressRepeat.thresholdMillis)
                                                while (true) {
                                                    delay(pressRepeat.intervalMillis)
                                                    repeated = true
                                                    pressRepeat.onRepeat()
                                                }
                                            }
                                            val released = tryAwaitRelease()
                                            repeatJob.cancel()
                                            if (released) {
                                                interactionSource.emit(PressInteraction.Release(press))
                                                if (!repeated) {
                                                    performPrimaryClick()
                                                }
                                            } else {
                                                interactionSource.emit(PressInteraction.Cancel(press))
                                            }
                                        }
                                    },
                                )
                            }
                        },
                    )
                    .pointerHoverIcon(nativeClickablePointerIcon(enabledNow && !loading))
                    .then(rootCustomizationModifier)
                    .then(rootStyleModifier)
                    .then(if (contentMinHeight > 0.dp) Modifier.defaultMinSize(minHeight = contentMinHeight) else Modifier)
                    .drawWithContent {
                    drawContent()
                    val minDim = kotlin.math.min(this.size.width, this.size.height)
                    fun radiusPx(corner: Dp): Float = corner.toPx().coerceAtMost(minDim / 2f)
                    fun roundRectPath(
                        spread: Float,
                        leadingExtension: Float = 0f,
                    ): Path {
                        val ts = (radiusPx(cornerTopStart) + spread).coerceAtLeast(0f)
                        val te = (radiusPx(cornerTopEnd) + spread).coerceAtLeast(0f)
                        val be = (radiusPx(cornerBottomEnd) + spread).coerceAtLeast(0f)
                        val bs = (radiusPx(cornerBottomStart) + spread).coerceAtLeast(0f)
                        val extendLeft = if (groupContext?.vertical == true) 0f else leadingExtension
                        val extendTop = if (groupContext?.vertical == true) leadingExtension else 0f
                        return Path().apply {
                            addRoundRect(
                                RoundRect(
                                    left = -spread - extendLeft,
                                    top = -spread - extendTop,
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
                    fun drawButtonBorder(
                        color: Color,
                        style: Stroke,
                        collapseLeadingSide: Boolean,
                        extendLeadingSide: Boolean,
                    ) {
                        val leadingExtension = if (extendLeadingSide) 1.dp.toPx() else 0f
                        val path = roundRectPath(0f, leadingExtension = leadingExtension)
                        when {
                            collapseLeadingSide && groupContext?.vertical == true -> {
                                clipRect(top = 1.dp.toPx()) {
                                    drawPath(path = path, color = color, style = style)
                                }
                            }
                            collapseLeadingSide -> {
                                clipRect(left = 1.dp.toPx()) {
                                    drawPath(path = path, color = color, style = style)
                                }
                            }
                            else -> drawPath(path = path, color = color, style = style)
                        }
                    }
                    if (shouldDashedBorder) {
                        drawButtonBorder(
                            color = dashedStrokeColor,
                            style = Stroke(
                                width = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(
                                    floatArrayOf(4.dp.toPx(), 3.dp.toPx()),
                                ),
                            ),
                            collapseLeadingSide = collapseLeadingGroupBorder,
                            extendLeadingSide = false,
                        )
                    }
                    if (!shouldDashedBorder && staticBorderColor.alpha > 0f) {
                        drawButtonBorder(
                            color = staticBorderColor,
                            style = Stroke(width = 1.dp.toPx()),
                            collapseLeadingSide = collapseLeadingGroupBorder,
                            extendLeadingSide = false,
                        )
                    }
                    if (!shouldDashedBorder && stateBorderColor.alpha > 0f) {
                        drawButtonBorder(
                            color = stateBorderColor,
                            style = Stroke(width = 1.dp.toPx()),
                            collapseLeadingSide = false,
                            extendLeadingSide = collapseLeadingGroupBorder,
                        )
                    }
                    if (supportsWave && waveAlpha.value > 0.001f) {
                        val spread = (4.5.dp.toPx() * waveProgress.value)
                            .coerceAtMost(resolvedWaveOverflowPadding.toPx())
                        val ringStrokeWidth = (spread + 0.5.dp.toPx()).coerceAtLeast(0.5.dp.toPx())
                        drawPath(
                            path = roundRectPath(spread / 2f),
                            color = waveColor.copy(alpha = waveAlpha.value),
                            style = Stroke(width = ringStrokeWidth),
                        )
                    }
                    }
                    .padding(
                        horizontal = contentHorizontalPadding,
                        vertical = contentVerticalPadding,
                    )
                    .then(if (contentMinHeight > 0.dp) Modifier.defaultMinSize(minHeight = contentMinHeight) else Modifier),
                contentAlignment = Alignment.Center,
            ) {
            if (effectiveCircle) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CompositionLocalProvider(
                        LocalNativeButtonContentColor provides foreground,
                        LocalContentColor provides foreground,
                    ) {
                        when {
                            loading -> if (hasIconCustomization || inspectionEnabled) {
                                Box(
                                    modifier = iconStyleModifier.buttonPartTarget(NativeButtonPartTarget.CircleIcon) {
                                        iconHovered = it
                                    },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    NativeButtonSpinner(size = iconSize, color = foreground, spinProps = spinProps)
                                }
                            } else {
                                NativeButtonSpinner(size = iconSize, color = foreground, spinProps = spinProps)
                            }
                            content != null -> Row(
                                modifier = labelStyleModifier.buttonPartTarget(NativeButtonPartTarget.Label) {
                                    labelHovered = it
                                },
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                content = content,
                            )
                            icon != null -> if (hasIconCustomization || inspectionEnabled) {
                                Box(
                                    modifier = iconStyleModifier.buttonPartTarget(NativeButtonPartTarget.CircleIcon) {
                                        iconHovered = it
                                    },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    icon()
                                }
                            } else {
                                icon()
                            }
                            leading != null -> if (hasIconCustomization || inspectionEnabled) {
                                Box(
                                    modifier = iconStyleModifier.buttonPartTarget(NativeButtonPartTarget.CircleIcon) {
                                        iconHovered = it
                                    },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    leading()
                                }
                            } else {
                                leading()
                            }
                            text.isNotEmpty() -> Text(
                                modifier = labelStyleModifier.buttonPartTarget(NativeButtonPartTarget.Label) {
                                    labelHovered = it
                                },
                                text = text,
                                color = foreground,
                                fontWeight = labelFontWeight,
                                fontSize = labelFontSize,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            trailing != null -> if (hasIconCustomization || inspectionEnabled) {
                                Box(
                                    modifier = iconStyleModifier.buttonPartTarget(NativeButtonPartTarget.CircleIcon) {
                                        iconHovered = it
                                    },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    trailing()
                                }
                            } else {
                                trailing()
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .then(if (block) Modifier.fillMaxWidth() else Modifier)
                        .then(if (contentMinHeight > 0.dp) Modifier.defaultMinSize(minHeight = contentMinHeight) else Modifier),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(contentGap, Alignment.CenterHorizontally),
                ) {
                    NativeButtonVisualSlot(
                        modifier = if (showLeftSlot) {
                            iconStyleModifier.buttonPartTarget(NativeButtonPartTarget.LeadingIcon) {
                                iconHovered = it
                            }
                        } else {
                            Modifier
                        },
                        visible = showLeftSlot,
                        loading = loadingOnLeft,
                        iconSize = iconSize,
                        foreground = foreground,
                        spinProps = spinProps,
                        durationMillis = motion.durationMid,
                        content = leftSlot,
                    )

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
                        NativeTag(
                            size = NativeSize.Tiny,
                            round = true,
                            color = NativeTagColor(
                                color = inlineBg,
                                borderColor = inlineBorder,
                                textColor = inlineText,
                            ),
                        ) {
                            NativeTagText(tag.orEmpty())
                        }
                    }

                    if (content != null) {
                        CompositionLocalProvider(
                            LocalNativeButtonContentColor provides foreground,
                            LocalContentColor provides foreground,
                        ) {
                            if (style.label != null || interactions.label != null) {
                                Row(
                                    modifier = labelStyleModifier.buttonPartTarget(NativeButtonPartTarget.Label) {
                                        labelHovered = it
                                    },
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(
                                        contentGap,
                                        Alignment.CenterHorizontally,
                                    ),
                                    content = content,
                                )
                            } else {
                                content()
                            }
                        }
                    } else if (text.isNotEmpty()) {
                        Text(
                            modifier = labelStyleModifier.buttonPartTarget(NativeButtonPartTarget.Label) {
                                labelHovered = it
                            },
                            text = text,
                            color = foreground,
                            fontWeight = labelFontWeight,
                            fontSize = labelFontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    NativeButtonVisualSlot(
                        modifier = if (showRightSlot) {
                            iconStyleModifier.buttonPartTarget(NativeButtonPartTarget.TrailingIcon) {
                                iconHovered = it
                            }
                        } else {
                            Modifier
                        },
                        visible = showRightSlot,
                        loading = loadingOnRight,
                        iconSize = iconSize,
                        foreground = foreground,
                        spinProps = spinProps,
                        durationMillis = motion.durationMid,
                        content = rightSlot,
                    )
                }
            }
            }
        }
    }
    }
}

@Composable
private fun NativeButtonSpinner(
    size: Dp,
    color: Color,
    spinProps: NativeButtonSpinProps,
) {
    NativeLoadingSpinner(
        size = size,
        color = color,
        strokeWidth = spinProps.strokeWidth,
        scale = spinProps.scale,
    )
}

@Composable
private fun NativeButtonVisualSlot(
    modifier: Modifier = Modifier,
    visible: Boolean,
    loading: Boolean,
    iconSize: Dp,
    foreground: Color,
    spinProps: NativeButtonSpinProps,
    durationMillis: Int,
    content: (@Composable () -> Unit)?,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(durationMillis, easing = NaiveEaseOut)) +
            expandHorizontally(animationSpec = tween(durationMillis, easing = NaiveEaseOut), expandFrom = Alignment.Start),
        exit = fadeOut(tween(durationMillis, easing = NaiveEasing)) +
            shrinkHorizontally(animationSpec = tween(durationMillis, easing = NaiveEasing), shrinkTowards = Alignment.Start),
    ) {
        NativeIconSwitchTransition(
            targetState = loading,
            durationMillis = durationMillis,
            initialScale = 0.75f,
            targetScale = 0.75f,
            label = "nativeButtonIconSwitch",
        ) { isLoading ->
            Box(
                modifier = Modifier.size(iconSize).then(modifier),
                contentAlignment = Alignment.Center,
            ) {
                if (isLoading) {
                    NativeButtonSpinner(size = iconSize, color = foreground, spinProps = spinProps)
                } else {
                    CompositionLocalProvider(
                        LocalNativeButtonContentColor provides foreground,
                        LocalContentColor provides foreground,
                    ) {
                        content?.invoke()
                    }
                }
            }
        }
    }
}
