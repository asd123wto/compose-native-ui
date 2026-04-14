package xyz.labmem.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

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
            buttonHorizontalPadding = 9.dp,
            buttonRadius = 2.dp,
        )

        NativeSize.Small -> NativeRadioSpec(
            dotSize = 16.dp,
            innerDotSize = 7.dp,
            textSizeSp = 13,
            buttonHeight = 28.dp,
            buttonHorizontalPadding = 12.dp,
            buttonRadius = 3.dp,
        )

        NativeSize.Medium -> NativeRadioSpec(
            dotSize = 18.dp,
            innerDotSize = 8.dp,
            textSizeSp = 14,
            buttonHeight = 34.dp,
            buttonHorizontalPadding = 14.dp,
            buttonRadius = 3.dp,
        )

        NativeSize.Large -> NativeRadioSpec(
            dotSize = 20.dp,
            innerDotSize = 9.dp,
            textSizeSp = 15,
            buttonHeight = 40.dp,
            buttonHorizontalPadding = 16.dp,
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
)

private class NativeRadioButtonTrackContext {
    private val keys = mutableStateListOf<Any>()

    fun register(key: Any) {
        if (!keys.contains(key)) keys.add(key)
    }

    fun unregister(key: Any) {
        keys.remove(key)
    }

    fun indexOf(key: Any): Int = keys.indexOf(key)
    val count: Int
        get() = keys.size
}

private val LocalNativeRadioGroup = staticCompositionLocalOf<NativeRadioGroupState?> { null }
private val LocalNativeRadioButtonTrack = staticCompositionLocalOf<NativeRadioButtonTrackContext?> { null }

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
    size: NativeSize = NativeSize.Medium,
    disabled: Boolean = false,
    modifier: Modifier = Modifier,
    onUpdateValue: ((Any) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var uncontrolledValue by remember(defaultValue) { mutableStateOf(defaultValue) }
    val mergedValue = value ?: uncontrolledValue
    val buttonTrack = remember { NativeRadioButtonTrackContext() }

    val groupState = remember(mergedValue, disabled, size, name, value, onUpdateValue) {
        NativeRadioGroupState(
            value = mergedValue,
            disabled = disabled,
            size = size,
            name = name,
            update = { next ->
                if (mergedValue == next) return@NativeRadioGroupState
                if (value == null) uncontrolledValue = next
                onUpdateValue?.invoke(next)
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
    disabled: Boolean = false,
    label: String? = null,
    name: String? = null,
    size: NativeSize = NativeSize.Medium,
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
    val spec = nativeRadioSpec(group?.size ?: size)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    var uncontrolledChecked by remember(defaultChecked) { mutableStateOf(defaultChecked) }

    val mergedDisabled = disabled || (group?.disabled == true)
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
        targetValue = if (focused && interactive) 1f else 0f,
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
            .onFocusChanged { focused = it.hasFocus }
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
                        .size(spec.dotSize + 5.dp)
                        .border(
                            width = 2.dp,
                            color = tokens.focusRing.copy(alpha = focusRingAlpha),
                            shape = RoundedCornerShape(999.dp),
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .size(spec.innerDotSize)
                    .graphicsLayer(
                        scaleX = dotScale,
                        scaleY = dotScale,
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
                    content()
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
    disabled: Boolean = false,
    label: String? = null,
    name: String? = null,
    size: NativeSize = NativeSize.Medium,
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
    val spec = nativeRadioSpec(group?.size ?: size)
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    var uncontrolledChecked by remember(defaultChecked) { mutableStateOf(defaultChecked) }

    val mergedDisabled = disabled || (group?.disabled == true)
    val interactive = !mergedDisabled
    val checkedState = when {
        group != null -> group.value == value
        checked != null -> checked
        else -> uncontrolledChecked
    }

    val itemKey = remember { Any() }
    DisposableEffect(track, itemKey) {
        track?.register(itemKey)
        onDispose {
            track?.unregister(itemKey)
        }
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
    val shape = when {
        !inTrack -> RoundedCornerShape(spec.buttonRadius)
        isFirst -> RoundedCornerShape(
            topStart = spec.buttonRadius,
            bottomStart = spec.buttonRadius,
            topEnd = 0.dp,
            bottomEnd = 0.dp,
        )

        isLast -> RoundedCornerShape(
            topStart = 0.dp,
            bottomStart = 0.dp,
            topEnd = spec.buttonRadius,
            bottomEnd = spec.buttonRadius,
        )

        else -> RoundedCornerShape(0.dp)
    }
    val zIndex = when {
        focused || pressed -> 2f
        hovered -> 1.5f
        checkedState -> 1f
        else -> 0f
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
    }

    val background by animateColorAsState(
        targetValue = when {
            mergedDisabled -> tokens.buttonBackgroundDisabled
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
    val borderColor by animateColorAsState(
        targetValue = when {
            focused && interactive -> tokens.focusRing
            mergedDisabled -> tokens.buttonBorderDisabled
            checkedState && pressed -> tokens.buttonBorderChecked.pressed
            checkedState && hovered -> tokens.buttonBorderChecked.hover
            checkedState -> tokens.buttonBorderChecked.rest
            pressed -> tokens.buttonBorder.pressed
            hovered -> tokens.buttonBorder.hover
            else -> tokens.buttonBorder.rest
        },
        animationSpec = tween(motion.durationMid, easing = NativeRadioEasing),
        label = "nativeRadioButtonBorder",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            mergedDisabled -> tokens.buttonTextDisabled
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
            .offset(x = if (inTrack && !isFirst) (-1).dp else 0.dp)
            .zIndex(zIndex)
            .wrapContentWidth(Alignment.Start)
            .pointerHoverIcon(nativeClickablePointerIcon(interactive))
            .semantics { role = Role.RadioButton }
            .onFocusChanged { focused = it.hasFocus }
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
            .clickable(
                enabled = interactive,
                indication = null,
                interactionSource = interactionSource,
                onClick = ::select,
            )
            .defaultMinSize(minHeight = spec.buttonHeight)
            .clip(shape)
            .background(background, shape)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = spec.buttonHorizontalPadding, vertical = 0.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (label != null || content != null) {
            if (content != null) {
                content()
            } else if (label != null) {
                Text(
                    text = label,
                    color = textColor,
                    fontSize = spec.textSizeSp.sp,
                    fontWeight = if (checkedState) FontWeight.Medium else FontWeight.Normal,
                )
            }
        }
    }
}
