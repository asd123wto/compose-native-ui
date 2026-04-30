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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeCheckboxEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private data class NativeCheckboxSpec(
    val boxSize: Dp,
    val iconStroke: Float,
    val labelSizeSp: Int,
)

private fun nativeCheckboxSpec(size: NativeSize): NativeCheckboxSpec {
    return when (size) {
        NativeSize.Tiny -> NativeCheckboxSpec(
            boxSize = 14.dp,
            iconStroke = 1.65f,
            labelSizeSp = 12,
        )

        NativeSize.Small -> NativeCheckboxSpec(
            boxSize = 14.dp,
            iconStroke = 1.65f,
            labelSizeSp = 14,
        )

        NativeSize.Medium -> NativeCheckboxSpec(
            boxSize = 16.dp,
            iconStroke = 1.9f,
            labelSizeSp = 14,
        )

        NativeSize.Large -> NativeCheckboxSpec(
            boxSize = 18.dp,
            iconStroke = 2.05f,
            labelSizeSp = 15,
        )
    }
}

enum class NativeCheckboxGroupActionType {
    Check,
    Uncheck,
}

data class NativeCheckboxGroupMeta(
    val actionType: NativeCheckboxGroupActionType,
    val value: Any,
)

@Stable
class NativeCheckboxController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
}

@Composable
fun rememberNativeCheckboxController(): NativeCheckboxController = remember { NativeCheckboxController() }

private data class NativeCheckboxGroupState(
    val values: List<Any>,
    val disabled: Boolean,
    val size: NativeSize,
    val min: Int?,
    val max: Int?,
    val update: (List<Any>, NativeCheckboxGroupMeta) -> Unit,
) {
    fun contains(value: Any): Boolean = values.any { it == value }

    fun canToggle(checked: Boolean): Boolean {
        val minOk = !checked || min == null || values.size > min
        val maxOk = checked || max == null || values.size < max
        return minOk && maxOk
    }

    fun toggle(value: Any, checked: Boolean) {
        if (!canToggle(checked)) return
        val next = if (checked) {
            values.filterNot { it == value }
        } else {
            values + value
        }
        update(
            next,
            NativeCheckboxGroupMeta(
                actionType = if (checked) NativeCheckboxGroupActionType.Uncheck else NativeCheckboxGroupActionType.Check,
                value = value,
            ),
        )
    }
}

private val LocalNativeCheckboxGroup = staticCompositionLocalOf<NativeCheckboxGroupState?> { null }

@Composable
fun NativeCheckboxGroup(
    value: List<Any>? = null,
    defaultValue: List<Any> = emptyList(),
    disabled: Boolean? = null,
    min: Int? = null,
    max: Int? = null,
    size: NativeSize? = null,
    modifier: Modifier = Modifier,
    onUpdateValue: ((List<Any>, NativeCheckboxGroupMeta) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    var uncontrolledValues by remember(defaultValue) { mutableStateOf(defaultValue) }
    val mergedValues = value ?: uncontrolledValues
    val safeMin = min?.coerceAtLeast(0)
    val safeMax = max?.coerceAtLeast(0)
    val checkboxDefaults = NativeThemeDefaults.componentDefaults.checkbox
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = checkboxDefaults?.size ?: NativeSize.Medium,
    )

    val groupState = remember(mergedValues, formFieldState, safeMin, safeMax, value, onUpdateValue) {
        NativeCheckboxGroupState(
            values = mergedValues,
            disabled = formFieldState.disabled,
            size = formFieldState.size,
            min = safeMin,
            max = safeMax,
            update = { next, meta ->
                if (value == null) uncontrolledValues = next
                onUpdateValue?.invoke(next, meta)
                formFieldState.triggerInput()
                formFieldState.triggerChange()
            },
        )
    }

    Box(modifier = modifier) {
        CompositionLocalProvider(LocalNativeCheckboxGroup provides groupState) {
            content()
        }
    }
}

@Composable
fun NativeCheckbox(
    checked: Any? = null,
    defaultChecked: Any = false,
    checkedValue: Any = true,
    uncheckedValue: Any = false,
    value: Any? = null,
    modifier: Modifier = Modifier,
    disabled: Boolean? = null,
    focusable: Boolean = true,
    indeterminate: Boolean = false,
    label: String? = null,
    size: NativeSize? = null,
    onUpdateChecked: ((Any) -> Unit)? = null,
    onCheckedChange: ((Boolean) -> Unit)? = null,
    controller: NativeCheckboxController? = null,
    content: (@Composable () -> Unit)? = null,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.checkbox
    val checkboxDefaults = NativeThemeDefaults.componentDefaults.checkbox
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = checkboxDefaults?.size ?: NativeSize.Medium,
    )
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    var focused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    val groupState = LocalNativeCheckboxGroup.current
    val resolvedSize = groupState?.size ?: formFieldState.size
    val spec = nativeCheckboxSpec(resolvedSize)
    val inGroup = groupState != null && value != null
    val checkedByGroup = if (inGroup) groupState!!.contains(value!!) else false
    var uncontrolledChecked by remember(defaultChecked) { mutableStateOf(defaultChecked) }

    val mergedCheckedValue = if (inGroup) {
        if (checkedByGroup) checkedValue else uncheckedValue
    } else {
        checked ?: uncontrolledChecked
    }
    val checkedState = mergedCheckedValue == checkedValue
    val activeMark = checkedState || indeterminate

    val limitedByGroup = inGroup && !groupState!!.canToggle(checkedState)
    val effectiveDisabled = (disabled ?: groupState?.disabled ?: formFieldState.disabled) || limitedByGroup
    val interactive = !effectiveDisabled

    DisposableEffect(controller, focusable, effectiveDisabled, focusRequester, focusManager) {
        controller?.focusAction = {
            if (focusable && !effectiveDisabled) {
                focusRequester.requestFocus()
            }
        }
        controller?.blurAction = { focusManager.clearFocus(force = true) }
        onDispose {
            controller?.focusAction = null
            controller?.blurAction = null
        }
    }

    fun toggle() {
        if (!interactive) return
        if (inGroup) {
            groupState!!.toggle(value!!, checkedState)
            onCheckedChange?.invoke(!checkedState)
            onUpdateChecked?.invoke(if (checkedState) uncheckedValue else checkedValue)
            return
        }
        val next = if (checkedState) uncheckedValue else checkedValue
        if (checked == null) uncontrolledChecked = next
        onUpdateChecked?.invoke(next)
        onCheckedChange?.invoke(next == checkedValue)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    val boxBackground by animateColorAsState(
        targetValue = when {
            effectiveDisabled -> tokens.boxDisabled
            activeMark -> when {
                pressed -> tokens.boxChecked.pressed
                hovered -> tokens.boxChecked.hover
                else -> tokens.boxChecked.rest
            }
            else -> when {
                pressed -> tokens.box.pressed
                hovered -> tokens.box.hover
                else -> tokens.box.rest
            }
        },
        animationSpec = tween(motion.durationMid, easing = NativeCheckboxEasing),
        label = "nativeCheckboxBoxBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            effectiveDisabled -> tokens.borderDisabled
            activeMark -> when {
                pressed -> tokens.borderChecked.pressed
                hovered -> tokens.borderChecked.hover
                else -> tokens.borderChecked.rest
            }
            else -> when {
                pressed -> tokens.border.pressed
                focused -> tokens.borderChecked.rest
                hovered -> tokens.border.hover
                else -> tokens.border.rest
            }
        },
        animationSpec = tween(motion.durationMid, easing = NativeCheckboxEasing),
        label = "nativeCheckboxBorder",
    )
    val markColor by animateColorAsState(
        targetValue = if (effectiveDisabled) tokens.markDisabled else tokens.mark,
        animationSpec = tween(motion.durationMid, easing = NativeCheckboxEasing),
        label = "nativeCheckboxMark",
    )
    val labelColor by animateColorAsState(
        targetValue = if (effectiveDisabled) tokens.labelDisabled else tokens.label,
        animationSpec = tween(motion.durationMid, easing = NativeCheckboxEasing),
        label = "nativeCheckboxLabel",
    )
    val focusRingAlpha by animateFloatAsState(
        targetValue = if (focused && interactive && !pressed) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeCheckboxEasing),
        label = "nativeCheckboxFocusRingAlpha",
    )
    val markProgress by animateFloatAsState(
        targetValue = if (activeMark) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NativeCheckboxEasing),
        label = "nativeCheckboxMarkProgress",
    )

    Row(
        modifier = modifier
            .pointerHoverIcon(nativeClickablePointerIcon(interactive))
            .semantics { role = Role.Checkbox }
            .onFocusChanged {
                focused = it.hasFocus
            }
            .onPreviewKeyEvent { event ->
                if (!interactive || !focusable) return@onPreviewKeyEvent false
                when {
                    event.type == KeyEventType.KeyDown && event.key == Key.Spacebar -> true
                    event.type == KeyEventType.KeyUp && (event.key == Key.Spacebar || event.key == Key.Enter) -> {
                        toggle()
                        true
                    }
                    else -> false
                }
            }
            .focusRequester(focusRequester)
            .focusable(enabled = focusable && interactive, interactionSource = interactionSource)
            .clickable(
                enabled = interactive,
                indication = null,
                interactionSource = interactionSource,
                onClick = ::toggle,
            )
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(spec.boxSize),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(spec.boxSize)
                    .background(boxBackground, RoundedCornerShape(3.dp))
                    .border(1.dp, borderColor, RoundedCornerShape(3.dp)),
            )
            if (focusRingAlpha > 0f) {
                Box(
                    modifier = Modifier
                        .size(spec.boxSize + 5.dp)
                        .border(
                            width = 2.dp,
                            color = tokens.focusRing.copy(alpha = tokens.focusRing.alpha * focusRingAlpha),
                            shape = RoundedCornerShape(4.dp),
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .size(spec.boxSize - 3.dp)
                    .drawWithCache {
                        val cacheSize = this.size
                        val checkPath = Path().apply {
                            moveTo(cacheSize.width * 0.2f, cacheSize.height * 0.54f)
                            lineTo(cacheSize.width * 0.44f, cacheSize.height * 0.74f)
                            lineTo(cacheSize.width * 0.8f, cacheSize.height * 0.3f)
                        }
                        val checkSegment = Path()
                        val checkMeasure = PathMeasure().apply {
                            setPath(checkPath, false)
                        }
                        val lineStart = Offset(cacheSize.width * 0.24f, cacheSize.height / 2f)
                        val lineEnd = Offset(cacheSize.width * 0.76f, cacheSize.height / 2f)
                        val markStroke = Stroke(
                            width = spec.iconStroke,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round,
                        )

                        onDrawBehind {
                            if (markProgress <= 0f) return@onDrawBehind
                            if (indeterminate) {
                                drawLine(
                                    color = markColor,
                                    start = lineStart,
                                    end = lineEnd,
                                    strokeWidth = spec.iconStroke,
                                    cap = StrokeCap.Round,
                                    alpha = markProgress,
                                )
                                return@onDrawBehind
                            }

                            checkSegment.reset()
                            checkMeasure.getSegment(
                                startDistance = 0f,
                                stopDistance = checkMeasure.length * markProgress.coerceIn(0f, 1f),
                                destination = checkSegment,
                                startWithMoveTo = true,
                            )
                            drawPath(
                                path = checkSegment,
                                color = markColor,
                                style = markStroke,
                                alpha = markProgress,
                            )
                        }
                    },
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
                        fontSize = spec.labelSizeSp.sp,
                        fontWeight = FontWeight.Normal,
                    )
                }
            }
        }
    }
}
