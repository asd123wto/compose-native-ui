package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeInteractionColors
import xyz.labmem.compose.nativeui.theme.NativeTagTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeTagEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
enum class NativeTagType {
    Default,
    Primary,
    Success,
    Info,
    Warning,
    Error,
}

/**
 * @author ltty
 */
data class NativeTagColor(
    val color: Color? = null,
    val borderColor: Color? = null,
    val textColor: Color? = null,
)

private data class NativeTagSpec(
    val height: Dp,
    val fontSize: TextUnit,
    val closeSize: Dp,
    val closeIconSize: Dp,
)

private data class NativeTagPalette(
    val background: NativeInteractionColors,
    val border: Color,
    val text: NativeInteractionColors,
    val closeIcon: NativeInteractionColors,
    val closeBackground: NativeInteractionColors,
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeTag(
    modifier: Modifier = Modifier,
    type: NativeTagType = NativeTagType.Default,
    size: NativeSize? = null,
    color: NativeTagColor? = null,
    round: Boolean = false,
    bordered: Boolean? = null,
    closable: Boolean = false,
    disabled: Boolean = false,
    strong: Boolean = false,
    checkable: Boolean = false,
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    triggerClickOnClose: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    avatar: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null,
    onUpdateChecked: ((Boolean) -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    style: NativeTagStyle = NativeTagStyle(),
    interactions: NativeTagInteractions = NativeTagInteractions(),
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.tag
    val motion = NativeThemeDefaults.motion
    val tagDefaults = NativeThemeDefaults.componentDefaults.tag
    val resolvedSize = size ?: tagDefaults?.size ?: NativeSize.Medium
    val resolvedBordered = bordered ?: tagDefaults?.bordered ?: true
    val spec = nativeTagSpec(tokens, resolvedSize)
    val contentVerticalOffset = nativeTagContentVerticalOffset(resolvedSize)
    val shape = RoundedCornerShape(if (round) spec.height / 2 else tokens.borderRadius)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    var uncontrolledChecked by remember { mutableStateOf(defaultChecked) }
    val mergedChecked = checked ?: uncontrolledChecked
    val enabled = !disabled
    val clickable = enabled && (checkable || onClick != null)
    val state = when {
        disabled -> NativeTagVisualState.Disabled
        pressed -> NativeTagVisualState.Pressed
        hovered -> NativeTagVisualState.Hover
        else -> NativeTagVisualState.Rest
    }
    val palette = remember(type, color, resolvedBordered, checkable, mergedChecked, tokens) {
        resolveNativeTagPalette(
            tokens = tokens,
            type = type,
            customColor = color,
            bordered = resolvedBordered,
            checkable = checkable,
            checked = mergedChecked,
        )
    }
    val background by animateColorAsState(
        targetValue = palette.background.colorFor(state),
        animationSpec = tween(motion.durationMid, easing = NativeTagEasing),
        label = "nativeTagBackground",
    )
    val textColor by animateColorAsState(
        targetValue = palette.text.colorFor(state),
        animationSpec = tween(motion.durationMid, easing = NativeTagEasing),
        label = "nativeTagText",
    )
    val rootOpacity = if (disabled) tokens.disabledOpacity else 1f
    val renderedBackground = background.multiplyAlpha(rootOpacity)
    val renderedBorder = palette.border.multiplyAlpha(rootOpacity)
    val renderedText = textColor.multiplyAlpha(rootOpacity)
    val rootPadding = nativeTagPadding(
        height = spec.height,
        round = round,
        closable = closable && !checkable,
        hasLeading = icon != null || avatar != null,
    )
    val dispatcher = remember { NativePartInteractionDispatcher(NativeTagPart.Root) }
    val partHovered = remember { mutableStateMapOf<NativeTagPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeTagStyle() || interactions != NativeTagInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization && !disabled
        dispatcher.resolveInteractions = interactions::resolve
        dispatcher.isPartEnabled = { !disabled }
    }

    fun updateChecked() {
        if (!checkable || disabled) return
        val next = !mergedChecked
        if (checked == null) uncontrolledChecked = next
        onUpdateChecked?.invoke(next)
        onCheckedChange?.invoke(next)
    }

    fun handleRootClick() {
        updateChecked()
        onClick?.invoke()
    }

    val rootState = nativeTagPartState(
        part = NativeTagPart.Root,
        type = type,
        disabled = disabled,
        checkable = checkable,
        checked = mergedChecked,
        closable = closable,
        hovered = partHovered[NativeTagPart.Root] == true,
        pressed = dispatcher.pressedPart == NativeTagPart.Root,
    )
    NativeComponentInspection(
        component = "NativeTag",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "type" to nativeInspectionChoice(type),
            "checkable" to nativeInspectionBoolean(checkable),
            "checked" to nativeInspectionBoolean(mergedChecked),
            "closable" to nativeInspectionBoolean(closable),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .background(renderedBackground, shape)
            .then(
                if (clickable) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = {
                            dispatcher.performClick(NativeTagPart.Root, ::handleRootClick)
                        },
                    )
                } else {
                    Modifier
                },
            )
            .then(if (checkable && enabled) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
            .height(spec.height)
            .defaultMinSize(minHeight = spec.height)
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                        .nativeFixedInteractionTarget(
                            part = NativeTagPart.Root,
                            dispatcher = dispatcher,
                            hovered = partHovered[NativeTagPart.Root] == true,
                            onHoverChange = { partHovered[NativeTagPart.Root] = it },
                        )
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            if (!clickable) {
                                dispatcher.performPointerClickUnless(setOf(NativeTagPart.Close))
                            }
                        }
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            modifier = Modifier
                .height(spec.height)
                .padding(rootPadding),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                CompositionLocalProvider(LocalContentColor provides renderedText) {
                    NativeTagLeadingSlot(
                        modifier = nativeTagPartModifier(
                            part = NativeTagPart.Leading,
                            style = style,
                            dispatcher = dispatcher,
                            hovered = partHovered,
                            type = type,
                            disabled = disabled,
                            checkable = checkable,
                            checked = mergedChecked,
                            closable = closable,
                            enabled = hasCustomization,
                        ),
                        size = spec.height - 8.dp,
                        marginStart = if (round) -(spec.height - 8.dp) / 2 else 0.dp,
                        marginEnd = 4.dp,
                        content = icon,
                    )
                }
            } else if (avatar != null) {
                NativeTagLeadingSlot(
                    modifier = nativeTagPartModifier(
                        part = NativeTagPart.Leading,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = partHovered,
                        type = type,
                        disabled = disabled,
                        checkable = checkable,
                        checked = mergedChecked,
                        closable = closable,
                        enabled = hasCustomization,
                    ),
                    size = spec.height - 8.dp,
                    marginStart = if (round) -(spec.height - 8.dp) / 2 else 0.dp,
                    marginEnd = 6.dp,
                    content = {
                        CompositionLocalProvider(LocalNativeAvatarTagRound provides round) {
                            avatar()
                        }
                    },
                )
            }
            Box(
                modifier = nativeTagPartModifier(
                    part = NativeTagPart.Content,
                    style = style,
                    dispatcher = dispatcher,
                    hovered = partHovered,
                    type = type,
                    disabled = disabled,
                    checkable = checkable,
                    checked = mergedChecked,
                    closable = closable,
                    enabled = hasCustomization,
                ).offset(y = contentVerticalOffset),
            ) {
                ProvideNativeTagText(
                    textColor = renderedText,
                    fontSize = spec.fontSize,
                    strong = strong,
                    strongWeight = tokens.fontWeightStrong,
                    content = content,
                )
            }
            if (!checkable && closable) {
                NativeTagClose(
                    modifier = nativeTagPartModifier(
                        part = NativeTagPart.Close,
                        style = style,
                        dispatcher = dispatcher,
                        hovered = partHovered,
                        type = type,
                        disabled = disabled,
                        checkable = checkable,
                        checked = mergedChecked,
                        closable = closable,
                        enabled = hasCustomization,
                    ),
                    buttonSize = spec.closeSize,
                    iconSize = spec.closeIconSize,
                    borderRadius = if (round) spec.closeSize / 2 else tokens.closeBorderRadius,
                    iconColor = palette.closeIcon,
                    background = palette.closeBackground,
                    disabled = disabled,
                    opacity = rootOpacity,
                    onClick = {
                        if (!disabled) {
                            dispatcher.performClick(NativeTagPart.Close) {
                                onClose?.invoke()
                                if (triggerClickOnClose) onClick?.invoke()
                            }
                        }
                    },
                )
            }
        }
        if (!checkable && resolvedBordered) {
            NativeTagBorder(
                color = renderedBorder,
                radius = if (round) spec.height / 2 else tokens.borderRadius,
            )
        }
    }
    }
}

@Composable
private fun BoxScope.NativeTagBorder(
    color: Color,
    radius: Dp,
) {
    Canvas(modifier = Modifier.matchParentSize()) {
        val strokeWidth = 1.dp.toPx()
        val half = strokeWidth / 2f
        val radiusPx = (radius.toPx() - half).coerceAtLeast(0f)
        drawRoundRect(
            color = color,
            topLeft = Offset(half, half),
            size = Size(
                width = (size.width - strokeWidth).coerceAtLeast(0f),
                height = (size.height - strokeWidth).coerceAtLeast(0f),
            ),
            cornerRadius = CornerRadius(radiusPx, radiusPx),
            style = Stroke(width = strokeWidth),
        )
    }
}

@Composable
private fun NativeTagLeadingSlot(
    modifier: Modifier,
    size: Dp,
    marginStart: Dp,
    marginEnd: Dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .size(size)
            .nativeTagHorizontalMargin(marginStart, marginEnd),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

private fun Modifier.nativeTagHorizontalMargin(
    start: Dp,
    end: Dp,
): Modifier {
    return layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)
        val startPx = start.roundToPx()
        val endPx = end.roundToPx()
        val width = (placeable.width + startPx + endPx).coerceAtLeast(0)
        layout(width, placeable.height) {
            placeable.placeRelative(startPx, 0)
        }
    }
}

@Composable
private fun ProvideNativeTagText(
    textColor: Color,
    fontSize: TextUnit,
    strong: Boolean,
    strongWeight: Int,
    content: @Composable () -> Unit,
) {
    val weight = if (strong) FontWeight(strongWeight) else FontWeight.Normal
    CompositionLocalProvider(
        LocalNativeTagTextStyle provides NativeTagTextStyle(
            color = textColor,
            fontSize = fontSize,
            fontWeight = weight,
        ),
    ) {
        content()
    }
}

private data class NativeTagTextStyle(
    val color: Color,
    val fontSize: TextUnit,
    val fontWeight: FontWeight,
)

private val LocalNativeTagTextStyle = staticCompositionLocalOf {
    NativeTagTextStyle(Color.Unspecified, 12.sp, FontWeight.Normal)
}

@Composable
fun NativeTagText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val style = LocalNativeTagTextStyle.current
    Text(
        text = text,
        color = style.color,
        fontSize = style.fontSize,
        lineHeight = style.fontSize,
        fontWeight = style.fontWeight,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeTagClose(
    modifier: Modifier,
    buttonSize: Dp,
    iconSize: Dp,
    borderRadius: Dp,
    iconColor: NativeInteractionColors,
    background: NativeInteractionColors,
    disabled: Boolean,
    opacity: Float,
    onClick: (() -> Unit)?,
) {
    val motion = NativeThemeDefaults.motion
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val state = when {
        disabled -> NativeTagVisualState.Disabled
        pressed -> NativeTagVisualState.Pressed
        hovered -> NativeTagVisualState.Hover
        else -> NativeTagVisualState.Rest
    }
    val bg by animateColorAsState(
        targetValue = background.colorFor(state).multiplyAlpha(opacity),
        animationSpec = tween(motion.durationMid, easing = NativeTagEasing),
        label = "nativeTagCloseBackground",
    )
    val icon by animateColorAsState(
        targetValue = iconColor.colorFor(state).multiplyAlpha(opacity),
        animationSpec = tween(motion.durationMid, easing = NativeTagEasing),
        label = "nativeTagCloseIcon",
    )
    Box(
        modifier = modifier
            .padding(start = 4.dp)
            .size(buttonSize)
            .clip(RoundedCornerShape(borderRadius))
            .background(bg)
            .then(
                if (!disabled && onClick != null) {
                    Modifier
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                        .pointerHoverIcon(PointerIcon.Hand)
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(iconSize)) {
            val inset = size.minDimension * 0.28f
            drawLine(
                color = icon,
                start = Offset(inset, inset),
                end = Offset(size.width - inset, size.height - inset),
                strokeWidth = 1.25.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = icon,
                start = Offset(size.width - inset, inset),
                end = Offset(inset, size.height - inset),
                strokeWidth = 1.25.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun nativeTagPartModifier(
    part: NativeTagPart,
    style: NativeTagStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTagPart>,
    hovered: MutableMap<NativeTagPart, Boolean>,
    type: NativeTagType,
    disabled: Boolean,
    checkable: Boolean,
    checked: Boolean,
    closable: Boolean,
    enabled: Boolean,
): Modifier {
    val state = nativeTagPartState(
        part = part,
        type = type,
        disabled = disabled,
        checkable = checkable,
        checked = checked,
        closable = closable,
        hovered = hovered[part] == true,
        pressed = dispatcher.pressedPart == part,
    )
    return (style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeTag",
        partName = nativeInspectionPartName(part),
        part = part,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hovered[part] == true,
        onHoverChange = { hovered[part] = it },
        enabled = enabled,
    )
}

private enum class NativeTagVisualState {
    Rest,
    Hover,
    Pressed,
    Disabled,
}

private fun NativeInteractionColors.colorFor(state: NativeTagVisualState): Color {
    return when (state) {
        NativeTagVisualState.Rest, NativeTagVisualState.Disabled -> rest
        NativeTagVisualState.Hover -> hover
        NativeTagVisualState.Pressed -> pressed
    }
}

private fun Color.multiplyAlpha(opacity: Float): Color {
    return copy(alpha = alpha * opacity.coerceIn(0f, 1f))
}

private fun nativeTagSpec(tokens: NativeTagTokens, size: NativeSize): NativeTagSpec {
    return when (size) {
        NativeSize.Tiny -> NativeTagSpec(
            height = tokens.heightTiny,
            fontSize = tokens.fontSizeTiny,
            closeSize = tokens.closeSizeTiny,
            closeIconSize = tokens.closeIconSizeTiny,
        )

        NativeSize.Small -> NativeTagSpec(
            height = tokens.heightSmall,
            fontSize = tokens.fontSizeSmall,
            closeSize = tokens.closeSizeSmall,
            closeIconSize = tokens.closeIconSizeSmall,
        )

        NativeSize.Medium -> NativeTagSpec(
            height = tokens.heightMedium,
            fontSize = tokens.fontSizeMedium,
            closeSize = tokens.closeSizeMedium,
            closeIconSize = tokens.closeIconSizeMedium,
        )

        NativeSize.Large -> NativeTagSpec(
            height = tokens.heightLarge,
            fontSize = tokens.fontSizeLarge,
            closeSize = tokens.closeSizeLarge,
            closeIconSize = tokens.closeIconSizeLarge,
        )
    }
}

internal fun nativeTagContentVerticalOffset(size: NativeSize): Dp {
    return when (size) {
        NativeSize.Tiny, NativeSize.Small -> (-1).dp
        NativeSize.Medium, NativeSize.Large -> 0.dp
    }
}

private fun nativeTagPadding(
    height: Dp,
    round: Boolean,
    closable: Boolean,
    hasLeading: Boolean,
): androidx.compose.foundation.layout.PaddingValues {
    return when {
        round && closable -> androidx.compose.foundation.layout.PaddingValues(
            start = height / 3,
            end = height / 4,
        )

        round && hasLeading -> androidx.compose.foundation.layout.PaddingValues(
            start = height / 2,
            end = height / 3,
        )

        round -> androidx.compose.foundation.layout.PaddingValues(horizontal = height / 3)
        else -> androidx.compose.foundation.layout.PaddingValues(horizontal = 7.dp)
    }
}

private fun resolveNativeTagPalette(
    tokens: NativeTagTokens,
    type: NativeTagType,
    customColor: NativeTagColor?,
    bordered: Boolean,
    checkable: Boolean,
    checked: Boolean,
): NativeTagPalette {
    if (checkable) {
        return NativeTagPalette(
            background = if (checked) tokens.checkedBackground else tokens.checkableBackground,
            border = Color.Transparent,
            text = if (checked) {
                NativeInteractionColors(tokens.checkedText, tokens.checkedText, tokens.checkedText)
            } else {
                tokens.checkableText
            },
            closeIcon = NativeInteractionColors(Color.Transparent, Color.Transparent, Color.Transparent),
            closeBackground = NativeInteractionColors(Color.Transparent, Color.Transparent, Color.Transparent),
        )
    }

    val tone = when (type) {
        NativeTagType.Default -> tokens.default
        NativeTagType.Primary -> tokens.primary
        NativeTagType.Success -> tokens.success
        NativeTagType.Info -> tokens.info
        NativeTagType.Warning -> tokens.warning
        NativeTagType.Error -> tokens.error
    }
    val background = customColor?.color ?: if (bordered) tone.colorBordered else tone.color
    val border = customColor?.borderColor ?: tone.border
    val text = customColor?.textColor ?: tone.text
    return NativeTagPalette(
        background = NativeInteractionColors(background, background, background),
        border = border,
        text = NativeInteractionColors(text, text, text),
        closeIcon = NativeInteractionColors(
            rest = customColor?.textColor ?: tone.closeIcon,
            hover = customColor?.textColor ?: tone.closeIconHover,
            pressed = customColor?.textColor ?: tone.closeIconPressed,
        ),
        closeBackground = NativeInteractionColors(
            rest = Color.Transparent,
            hover = tone.closeColorHover,
            pressed = tone.closeColorPressed,
        ),
    )
}
