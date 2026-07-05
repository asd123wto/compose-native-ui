package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeRadioEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private data class NativeRadioSpec(
    val dotSize: Dp,
    val innerDotSize: Dp,
    val textSizeSp: Int,
    val buttonHeight: Dp,
    val buttonHorizontalPadding: Dp,
    val buttonRadius: Dp,
)

private fun nativeRadioSpec(size: NativeSize): NativeRadioSpec {
    return when (size) {
        NativeSize.Tiny -> NativeRadioSpec(
            dotSize = 14.dp,
            innerDotSize = 6.dp,
            textSizeSp = 12,
            buttonHeight = 24.dp,
            buttonHorizontalPadding = 14.dp,
            buttonRadius = 2.dp,
        )

        NativeSize.Small -> NativeRadioSpec(
            dotSize = 14.dp,
            innerDotSize = 6.dp,
            textSizeSp = 14,
            buttonHeight = 28.dp,
            buttonHorizontalPadding = 14.dp,
            buttonRadius = 3.dp,
        )

        NativeSize.Medium -> NativeRadioSpec(
            dotSize = 16.dp,
            innerDotSize = 8.dp,
            textSizeSp = 14,
            buttonHeight = 34.dp,
            buttonHorizontalPadding = 14.dp,
            buttonRadius = 3.dp,
        )

        NativeSize.Large -> NativeRadioSpec(
            dotSize = 18.dp,
            innerDotSize = 10.dp,
            textSizeSp = 15,
            buttonHeight = 40.dp,
            buttonHorizontalPadding = 14.dp,
            buttonRadius = 4.dp,
        )
    }
}

private data class NativeRadioGroupState(
    val value: Any?,
    val disabled: Boolean,
    val size: NativeSize,
    val name: String?,
    val update: (Any) -> Unit,
    val onItemFocusChanged: (Boolean) -> Unit,
)

private class NativeRadioButtonTrackContext {
    private val items = mutableStateListOf<NativeRadioButtonTrackItem>()

    fun register(item: NativeRadioButtonTrackItem) {
        if (items.none { it.key == item.key }) {
            items.add(item)
        }
    }

    fun unregister(key: Any) {
        items.removeAll { it.key == key }
    }

    fun update(item: NativeRadioButtonTrackItem) {
        val index = items.indexOfFirst { it.key == item.key }
        if (index >= 0) {
            items[index] = item
        }
    }

    fun indexOf(key: Any): Int = items.indexOfFirst { it.key == key }
    fun itemAt(index: Int): NativeRadioButtonTrackItem? = items.getOrNull(index)

    val count: Int
        get() = items.size
}

private data class NativeRadioButtonTrackItem(
    val key: Any,
    val checked: Boolean,
    val disabled: Boolean,
)

private val LocalNativeRadioGroup = staticCompositionLocalOf<NativeRadioGroupState?> { null }
private val LocalNativeRadioButtonTrack = staticCompositionLocalOf<NativeRadioButtonTrackContext?> { null }

/**
 * @author ltty
 */
class NativeRadioController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
}

@Composable
fun rememberNativeRadioController(): NativeRadioController = remember { NativeRadioController() }

@Composable
fun NativeRadioGroup(
    value: Any? = null,
    defaultValue: Any? = null,
    name: String? = null,
    size: NativeSize? = null,
    disabled: Boolean? = null,
    modifier: Modifier = Modifier,
    onUpdateValue: ((Any) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var uncontrolledValue by remember(defaultValue) { mutableStateOf(defaultValue) }
    val controlled = value != null || onUpdateValue != null
    val mergedValue = if (controlled) value else uncontrolledValue
    val buttonTrack = remember { NativeRadioButtonTrackContext() }
    val radioDefaults = NativeThemeDefaults.componentDefaults.radio
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = radioDefaults?.size ?: NativeSize.Medium,
    )
    var focusedItemCount by remember { mutableIntStateOf(0) }

    val groupState = remember(mergedValue, controlled, formFieldState, name, onUpdateValue) {
        NativeRadioGroupState(
            value = mergedValue,
            disabled = formFieldState.disabled,
            size = formFieldState.size,
            name = name,
            update = { next ->
                if (mergedValue == next) return@NativeRadioGroupState
                if (!controlled) uncontrolledValue = next
                onUpdateValue?.invoke(next)
                formFieldState.triggerChange()
                formFieldState.triggerInput()
            },
            onItemFocusChanged = { hasFocus ->
                if (hasFocus) {
                    if (focusedItemCount == 0) formFieldState.triggerFocus()
                    focusedItemCount += 1
                } else {
                    focusedItemCount = (focusedItemCount - 1).coerceAtLeast(0)
                    if (focusedItemCount == 0) formFieldState.triggerBlur()
                }
            },
        )
    }

    CompositionLocalProvider(
        LocalNativeRadioGroup provides groupState,
        LocalNativeRadioButtonTrack provides buttonTrack,
    ) {
        Box(
            modifier = modifier
                .selectableGroup(),
        ) {
            content()
        }
    }
}

@Composable
fun NativeRadio(
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    label: String? = null,
    name: String? = null,
    size: NativeSize? = null,
    value: Any = "on",
    focusable: Boolean = true,
    controller: NativeRadioController? = null,
    modifier: Modifier = Modifier,
    onUpdateChecked: ((Boolean) -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.radio
    val group = LocalNativeRadioGroup.current
    val radioDefaults = NativeThemeDefaults.componentDefaults.radio
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = radioDefaults?.size ?: NativeSize.Medium,
    )
    val spec = nativeRadioSpec(size ?: group?.size ?: formFieldState.size)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    var uncontrolledChecked by remember(defaultChecked) { mutableStateOf(defaultChecked) }

    val mergedDisabled = (disabled == true) || (group?.disabled == true) || formFieldState.disabled
    val interactive = !mergedDisabled
    val checkedState = when {
        group != null -> group.value == value
        checked != null -> checked
        else -> uncontrolledChecked
    }

    DisposableEffect(controller, focusable, interactive, focusRequester, focusManager) {
        controller?.focusAction = {
            if (focusable && interactive) focusRequester.requestFocus()
        }
        controller?.blurAction = { focusManager.clearFocus(force = true) }
        onDispose {
            controller?.focusAction = null
            controller?.blurAction = null
        }
    }

    fun select() {
        if (!interactive || checkedState) return
        if (group != null) {
            group.update(value)
        } else if (checked == null) {
            uncontrolledChecked = true
        }
        onUpdateChecked?.invoke(true)
        onCheckedChange?.invoke(true)
        if (group == null) {
            formFieldState.triggerInput()
            formFieldState.triggerChange()
        }
    }

    val dotBackground by animateColorAsState(
        targetValue = when {
            mergedDisabled -> tokens.dotBackgroundDisabled
            checkedState && pressed -> tokens.dotBackgroundChecked.pressed
            checkedState && hovered -> tokens.dotBackgroundChecked.hover
            checkedState -> tokens.dotBackgroundChecked.rest
            pressed -> tokens.dotBackground.pressed
            hovered -> tokens.dotBackground.hover
            else -> tokens.dotBackground.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioDotBackground",
    )
    val dotBorder by animateColorAsState(
        targetValue = when {
            mergedDisabled -> tokens.dotBorderDisabled
            checkedState && pressed -> tokens.dotBorderChecked.pressed
            checkedState && hovered -> tokens.dotBorderChecked.hover
            checkedState -> tokens.dotBorderChecked.rest
            pressed -> tokens.dotBorder.pressed
            focused -> tokens.dotBorderChecked.rest
            hovered -> tokens.dotBorder.hover
            else -> tokens.dotBorder.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioDotBorder",
    )
    val labelColor by animateColorAsState(
        targetValue = if (mergedDisabled) tokens.labelDisabled else tokens.label,
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioLabelColor",
    )
    val focusRingAlpha by animateFloatAsState(
        targetValue = if (focused && interactive && !pressed) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeRadioEasing),
        label = "nativeRadioFocusRingAlpha",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (checkedState) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioDotScale",
    )

    Row(
        modifier = modifier
            .pointerHoverIcon(nativeClickablePointerIcon(interactive))
            .semantics { role = Role.RadioButton }
            .onFocusChanged {
                focused = it.hasFocus
                group?.onItemFocusChanged?.invoke(it.hasFocus)
            }
            .onPreviewKeyEvent { event ->
                if (!interactive || !focusable) return@onPreviewKeyEvent false
                if (
                    event.type == KeyEventType.KeyDown &&
                    (event.key == Key.Spacebar || event.key == Key.Enter)
                ) {
                    select()
                    true
                } else {
                    false
                }
            }
            .focusRequester(focusRequester)
            .focusable(enabled = focusable && interactive, interactionSource = interactionSource)
            .hoverable(interactionSource = interactionSource, enabled = true)
            .clickable(
                enabled = interactive,
                indication = null,
                interactionSource = interactionSource,
                onClick = ::select,
            )
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(spec.dotSize),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(dotBackground, RoundedCornerShape(999.dp))
                    .border(1.dp, dotBorder, RoundedCornerShape(999.dp)),
            )
            if (focusRingAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .size(spec.dotSize + 4.dp)
                        .border(
                            width = 2.dp,
                            color = tokens.focusRing.copy(alpha = tokens.focusRing.alpha * focusRingAlpha),
                            shape = RoundedCornerShape(999.dp),
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .size(spec.innerDotSize)
                    .graphicsLayer(
                        scaleX = 0.8f + dotScale * 0.2f,
                        scaleY = 0.8f + dotScale * 0.2f,
                        alpha = dotScale,
                    )
                    .background(
                        if (mergedDisabled) tokens.dotInnerDisabled else tokens.dotInner,
                        RoundedCornerShape(999.dp),
                    ),
            )
        }

        if (label != null || content != null) {
            Box(
                modifier = Modifier.widthIn(min = 1.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (content != null) {
                    CompositionLocalProvider(LocalContentColor provides labelColor) {
                        ProvideTextStyle(LocalTextStyle.current.copy(color = labelColor)) {
                            content()
                        }
                    }
                } else if (label != null) {
                    Text(
                        text = label,
                        color = labelColor,
                        fontSize = spec.textSizeSp.sp,
                    )
                }
            }
        }
    }
}

@Composable
fun NativeRadioButton(
    checked: Boolean? = null,
    defaultChecked: Boolean = false,
    disabled: Boolean? = null,
    label: String? = null,
    name: String? = null,
    size: NativeSize? = null,
    value: Any = "on",
    focusable: Boolean = true,
    controller: NativeRadioController? = null,
    modifier: Modifier = Modifier,
    onUpdateChecked: ((Boolean) -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.radio
    val group = LocalNativeRadioGroup.current
    val track = LocalNativeRadioButtonTrack.current
    val radioDefaults = NativeThemeDefaults.componentDefaults.radio
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = radioDefaults?.size ?: NativeSize.Medium,
    )
    val spec = nativeRadioSpec(size ?: group?.size ?: formFieldState.size)
    val disabledOpacity = if (NativeThemeDefaults.palette.isDark) 0.38f else 0.5f
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    var uncontrolledChecked by remember(defaultChecked) { mutableStateOf(defaultChecked) }

    val mergedDisabled = (disabled == true) || (group?.disabled == true) || formFieldState.disabled
    val interactive = !mergedDisabled
    val checkedState = when {
        group != null -> group.value == value
        checked != null -> checked
        else -> uncontrolledChecked
    }

    val itemKey = remember { Any() }
    val trackItem = NativeRadioButtonTrackItem(itemKey, checkedState, mergedDisabled)
    DisposableEffect(track, itemKey) {
        track?.register(trackItem)
        onDispose {
            track?.unregister(itemKey)
        }
    }
    DisposableEffect(track, trackItem) {
        track?.update(trackItem)
        onDispose { }
    }
    DisposableEffect(controller, focusable, interactive, focusRequester, focusManager) {
        controller?.focusAction = {
            if (focusable && interactive) focusRequester.requestFocus()
        }
        controller?.blurAction = { focusManager.clearFocus(force = true) }
        onDispose {
            controller?.focusAction = null
            controller?.blurAction = null
        }
    }

    val groupIndex = track?.indexOf(itemKey) ?: -1
    val groupCount = track?.count ?: 0
    val inTrack = track != null && groupCount > 1 && groupIndex >= 0
    val isFirst = inTrack && groupIndex == 0
    val isLast = inTrack && groupIndex == groupCount - 1
    val previousItem = if (inTrack) track?.itemAt(groupIndex - 1) else null
    val separatorColor = previousItem?.let { previous ->
        nativeRadioButtonSeparatorColor(
            previous = previous,
            current = trackItem,
            tokens = tokens,
            disabledOpacity = disabledOpacity,
        )
    }
    val topStartRadius: Dp
    val topEndRadius: Dp
    val bottomEndRadius: Dp
    val bottomStartRadius: Dp
    when {
        !inTrack -> {
            topStartRadius = spec.buttonRadius
            topEndRadius = spec.buttonRadius
            bottomEndRadius = spec.buttonRadius
            bottomStartRadius = spec.buttonRadius
        }

        isFirst -> {
            topStartRadius = spec.buttonRadius
            topEndRadius = 0.dp
            bottomEndRadius = 0.dp
            bottomStartRadius = spec.buttonRadius
        }

        isLast -> {
            topStartRadius = 0.dp
            topEndRadius = spec.buttonRadius
            bottomEndRadius = spec.buttonRadius
            bottomStartRadius = 0.dp
        }

        else -> {
            topStartRadius = 0.dp
            topEndRadius = 0.dp
            bottomEndRadius = 0.dp
            bottomStartRadius = 0.dp
        }
    }
    val shape = RoundedCornerShape(
        topStart = topStartRadius,
        topEnd = topEndRadius,
        bottomEnd = bottomEndRadius,
        bottomStart = bottomStartRadius,
    )
    val zIndex = when {
        focused || pressed -> 4f
        hovered -> 3f
        checkedState -> 2f
        else -> 1f
    }

    fun select() {
        if (!interactive || checkedState) return
        if (group != null) {
            group.update(value)
        } else if (checked == null) {
            uncontrolledChecked = true
        }
        onUpdateChecked?.invoke(true)
        onCheckedChange?.invoke(true)
        if (group == null) {
            formFieldState.triggerInput()
            formFieldState.triggerChange()
        }
    }

    val background by animateColorAsState(
        targetValue = when {
            mergedDisabled && checkedState -> tokens.buttonBackgroundChecked.rest
            mergedDisabled -> tokens.buttonBackground.rest
            checkedState && pressed -> tokens.buttonBackgroundChecked.pressed
            checkedState && hovered -> tokens.buttonBackgroundChecked.hover
            checkedState -> tokens.buttonBackgroundChecked.rest
            pressed -> tokens.buttonBackground.pressed
            hovered -> tokens.buttonBackground.hover
            else -> tokens.buttonBackground.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioButtonBackground",
    )
    val staticBorderColor by animateColorAsState(
        targetValue = when {
            mergedDisabled && checkedState -> tokens.buttonBorderChecked.rest.copy(alpha = disabledOpacity)
            mergedDisabled -> tokens.buttonBorder.rest.copy(alpha = disabledOpacity)
            checkedState -> tokens.buttonBorderChecked.rest
            else -> tokens.buttonBorder.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioButtonStaticBorder",
    )
    val stateBorderColor by animateColorAsState(
        targetValue = when {
            !interactive -> Color.Transparent
            focused -> tokens.buttonBorderChecked.rest
            NativeThemeDefaults.palette.isDark && (hovered || pressed) -> tokens.buttonBorder.hover
            else -> Color.Transparent
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioButtonStateBorder",
    )
    val buttonFocusRingAlpha by animateFloatAsState(
        targetValue = if (focused && interactive && !pressed) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeRadioEasing),
        label = "nativeRadioButtonFocusRing",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            mergedDisabled && checkedState -> tokens.buttonTextChecked.rest.copy(alpha = disabledOpacity)
            mergedDisabled -> tokens.buttonText.rest.copy(alpha = disabledOpacity)
            checkedState && pressed -> tokens.buttonTextChecked.pressed
            checkedState && hovered -> tokens.buttonTextChecked.hover
            checkedState -> tokens.buttonTextChecked.rest
            pressed -> tokens.buttonText.pressed
            hovered -> tokens.buttonText.hover
            else -> tokens.buttonText.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioButtonText",
    )

    Box(
        modifier = modifier
            .zIndex(zIndex)
            .wrapContentWidth(Alignment.Start)
            .pointerHoverIcon(nativeClickablePointerIcon(interactive))
            .semantics { role = Role.RadioButton }
            .onFocusChanged {
                focused = it.hasFocus
                group?.onItemFocusChanged?.invoke(it.hasFocus)
            }
            .onPreviewKeyEvent { event ->
                if (!interactive || !focusable) return@onPreviewKeyEvent false
                if (
                    event.type == KeyEventType.KeyDown &&
                    (event.key == Key.Spacebar || event.key == Key.Enter)
                ) {
                    select()
                    true
                } else {
                    false
                }
            }
            .focusRequester(focusRequester)
            .focusable(enabled = focusable && interactive, interactionSource = interactionSource)
            .hoverable(interactionSource = interactionSource, enabled = true)
            .clickable(
                enabled = interactive,
                indication = null,
                interactionSource = interactionSource,
                onClick = ::select,
            )
            .defaultMinSize(minHeight = spec.buttonHeight)
            .background(background, shape)
            .then(
                nativeRadioButtonBorderModifier(
                    inTrack = inTrack,
                    isFirst = isFirst,
                    isLast = isLast,
                    staticBorderColor = staticBorderColor,
                    stateBorderColor = stateBorderColor,
                    focusRingColor = tokens.focusRing,
                    focusRingAlpha = buttonFocusRingAlpha,
                    separatorColor = separatorColor,
                    topStartRadius = topStartRadius,
                    topEndRadius = topEndRadius,
                    bottomEndRadius = bottomEndRadius,
                    bottomStartRadius = bottomStartRadius,
                ),
            )
            .padding(horizontal = spec.buttonHorizontalPadding, vertical = 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (label != null || content != null) {
            if (content != null) {
                CompositionLocalProvider(LocalContentColor provides textColor) {
                    ProvideTextStyle(LocalTextStyle.current.copy(color = textColor)) {
                        content()
                    }
                }
            } else if (label != null) {
                Text(
                    text = label,
                    color = textColor,
                    fontSize = spec.textSizeSp.sp,
                    fontWeight = FontWeight.Normal,
                )
            }
        }
    }
}

private fun nativeRadioButtonBorderModifier(
    inTrack: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    staticBorderColor: Color,
    stateBorderColor: Color,
    focusRingColor: Color,
    focusRingAlpha: Float,
    separatorColor: Color?,
    topStartRadius: Dp,
    topEndRadius: Dp,
    bottomEndRadius: Dp,
    bottomStartRadius: Dp,
): Modifier {
    return Modifier.drawBehind {
        val stroke = 1.dp.toPx()
        val halfStroke = stroke / 2f
        val minDimension = kotlin.math.min(size.width, size.height)

        fun cornerRadius(radius: Dp, inset: Float, spread: Float): Float {
            return (radius.toPx().coerceAtMost(minDimension / 2f) - inset + spread).coerceAtLeast(0f)
        }

        fun roundRectPath(
            inset: Float,
            horizontalSpread: Float = 0f,
        ): Path {
            return Path().apply {
                addRoundRect(
                    RoundRect(
                        left = inset - horizontalSpread,
                        top = inset,
                        right = size.width - inset + horizontalSpread,
                        bottom = size.height - inset,
                        topLeftCornerRadius = CornerRadius(cornerRadius(topStartRadius, inset, horizontalSpread)),
                        topRightCornerRadius = CornerRadius(cornerRadius(topEndRadius, inset, horizontalSpread)),
                        bottomRightCornerRadius = CornerRadius(cornerRadius(bottomEndRadius, inset, horizontalSpread)),
                        bottomLeftCornerRadius = CornerRadius(cornerRadius(bottomStartRadius, inset, horizontalSpread)),
                    ),
                )
            }
        }

        fun drawFullBorder(
            color: Color,
            width: Float = stroke,
            horizontalSpread: Float = 0f,
        ) {
            if (color.alpha <= 0f) return
            drawPath(
                path = roundRectPath(width / 2f, horizontalSpread),
                color = color,
                style = Stroke(width = width),
            )
        }

        if (!inTrack) {
            drawFullBorder(staticBorderColor)
        } else {
            drawLine(
                color = staticBorderColor,
                start = Offset(0f, halfStroke),
                end = Offset(size.width, halfStroke),
                strokeWidth = stroke,
            )
            drawLine(
                color = staticBorderColor,
                start = Offset(0f, size.height - halfStroke),
                end = Offset(size.width, size.height - halfStroke),
                strokeWidth = stroke,
            )
            if (isFirst) {
                drawLine(
                    color = staticBorderColor,
                    start = Offset(halfStroke, 0f),
                    end = Offset(halfStroke, size.height),
                    strokeWidth = stroke,
                )
            }
            if (isLast) {
                drawLine(
                    color = staticBorderColor,
                    start = Offset(size.width - halfStroke, 0f),
                    end = Offset(size.width - halfStroke, size.height),
                    strokeWidth = stroke,
                )
            }
            if (separatorColor != null) {
                drawLine(
                    color = separatorColor,
                    start = Offset(halfStroke, halfStroke),
                    end = Offset(halfStroke, size.height - halfStroke),
                    strokeWidth = stroke,
                )
            }
        }

        val stateSpread = if (inTrack) stroke else 0f
        if (focusRingAlpha > 0f) {
            clipRect(
                left = -stateSpread,
                top = -3.dp.toPx(),
                right = size.width + stateSpread,
                bottom = size.height + 3.dp.toPx(),
            ) {
                drawFullBorder(
                    color = focusRingColor.copy(alpha = focusRingColor.alpha * focusRingAlpha),
                    width = 3.dp.toPx(),
                    horizontalSpread = stateSpread,
                )
            }
        }
        drawFullBorder(stateBorderColor, horizontalSpread = stateSpread)
    }
}

private fun nativeRadioButtonSeparatorColor(
    previous: NativeRadioButtonTrackItem,
    current: NativeRadioButtonTrackItem,
    tokens: xyz.labmem.compose.nativeui.theme.NativeRadioTokens,
    disabledOpacity: Float,
): Color {
    fun priority(item: NativeRadioButtonTrackItem): Int {
        return (if (item.checked) 2 else 0) + (if (!item.disabled) 1 else 0)
    }
    val source = if (priority(previous) < priority(current)) current else previous
    return if (source.checked) {
        tokens.buttonBorderChecked.rest.copy(alpha = if (source.disabled) disabledOpacity else 1f)
    } else {
        tokens.buttonBorder.rest.copy(alpha = if (source.disabled) disabledOpacity else 1f)
    }
}
