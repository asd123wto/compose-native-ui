package xyz.labmem.nativeui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

data class NativeDynamicTagsOption(
    val label: String,
    val value: String,
)

data class NativeDynamicTagsInputScope(
    val submit: (String) -> Unit,
    val deactivate: () -> Unit,
)

data class NativeDynamicTagsTriggerScope(
    val activate: () -> Unit,
    val disabled: Boolean,
)

@Stable
class NativeDynamicTagsController {
    internal var activateAction: (() -> Unit)? = null
    internal var deactivateAction: (() -> Unit)? = null

    fun activate() = activateAction?.invoke()
    fun deactivate() = deactivateAction?.invoke()
}

@Composable
fun rememberNativeDynamicTagsController(): NativeDynamicTagsController = remember { NativeDynamicTagsController() }

private fun dynamicTagsInputSize(size: NativeSize): NativeSize {
    return when (size) {
        NativeSize.Tiny -> NativeSize.Tiny
        NativeSize.Small -> NativeSize.Tiny
        NativeSize.Medium -> NativeSize.Small
        NativeSize.Large -> NativeSize.Medium
    }
}

private fun dynamicTagLabel(value: Any): String {
    return when (value) {
        is String -> value
        is NativeDynamicTagsOption -> value.label
        else -> value.toString()
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalComposeUiApi::class)
@Composable
fun NativeDynamicTags(
    value: List<Any>? = null,
    defaultValue: List<Any> = emptyList(),
    modifier: Modifier = Modifier,
    type: NativeTagType = NativeTagType.Default,
    size: NativeSize? = null,
    color: NativeTagColor? = null,
    round: Boolean = false,
    closable: Boolean = true,
    disabled: Boolean? = null,
    max: Int? = null,
    inputModifier: Modifier = Modifier,
    tagModifier: Modifier = Modifier,
    onCreate: (String) -> Any = { it },
    onUpdateValue: ((List<Any>) -> Unit)? = null,
    onChange: ((List<Any>) -> Unit)? = null,
    renderTag: (@Composable (Any, Int) -> Unit)? = null,
    input: (@Composable (NativeDynamicTagsInputScope) -> Unit)? = null,
    trigger: (@Composable (NativeDynamicTagsTriggerScope) -> Unit)? = null,
    controller: NativeDynamicTagsController? = null,
) {
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    val mergedValue = value ?: uncontrolledValue
    var showInput by remember { mutableStateOf(false) }
    var inputValue by remember { mutableStateOf("") }
    val inputController = rememberNativeInputController()
    val focusManager = LocalFocusManager.current
    val dynamicTagsDefaults = NativeThemeDefaults.componentDefaults.dynamicTags
    val formFieldState = rememberNativeFormFieldState(
        size = null,
        disabled = disabled,
        status = null,
    )
    val resolvedSize = size ?: dynamicTagsDefaults?.size ?: NativeSize.Medium
    val resolvedDisabled = formFieldState.disabled
    val triggerDisabled = resolvedDisabled || (max != null && mergedValue.size >= max)
    val triggerSize = dynamicTagsInputSize(resolvedSize)
    val tagHeight = when (resolvedSize) {
        NativeSize.Tiny -> 20.dp
        NativeSize.Small -> NativeThemeDefaults.metrics.heightTiny
        NativeSize.Medium -> NativeThemeDefaults.metrics.heightSmall
        NativeSize.Large -> NativeThemeDefaults.metrics.heightMedium
    }

    fun doChange(nextValue: List<Any>) {
        if (value == null) uncontrolledValue = nextValue
        onUpdateValue?.invoke(nextValue)
        onChange?.invoke(nextValue)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun handleInputConfirm(externalValue: String? = null) {
        val nextValue = externalValue ?: inputValue
        if (nextValue.isNotEmpty()) {
            val nextTags = mergedValue.toMutableList()
            nextTags += onCreate(nextValue)
            doChange(nextTags)
        }
        inputValue = ""
        showInput = false
    }

    fun handleDeactivate() {
        handleInputConfirm()
    }

    fun handleActivate() {
        if (!triggerDisabled) {
            showInput = true
        }
    }

    controller?.activateAction = ::handleActivate
    controller?.deactivateAction = ::handleDeactivate

    LaunchedEffect(showInput, input) {
        if (showInput && input == null) {
            withFrameNanos { }
            inputController.focus()
        }
    }

    Box(
        modifier = modifier.onPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) { event ->
            if (showInput && event.changes.none { it.isConsumed }) {
                focusManager.clearFocus(force = true)
            }
        },
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            mergedValue.forEachIndexed { index, tag ->
                if (renderTag != null) {
                    renderTag(tag, index)
                } else {
                    NativeTag(
                        modifier = tagModifier,
                        type = type,
                        size = resolvedSize,
                        color = color,
                        round = round,
                        closable = closable,
                        disabled = resolvedDisabled,
                        onClose = {
                            if (!resolvedDisabled) {
                                val nextTags = mergedValue.toMutableList()
                                nextTags.removeAt(index)
                                doChange(nextTags)
                            }
                        },
                    ) {
                        NativeTagText(dynamicTagLabel(tag))
                    }
                }
            }

            if (showInput) {
                if (input != null) {
                    Box(
                        modifier = Modifier.heightIn(min = tagHeight),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        NativeFormIsolatedContent {
                            input(
                                NativeDynamicTagsInputScope(
                                    submit = ::handleInputConfirm,
                                    deactivate = ::handleDeactivate,
                                ),
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.height(tagHeight),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        NativeFormIsolatedContent {
                            NativeTextField(
                                value = inputValue,
                                onValueChange = { inputValue = it },
                                modifier = inputModifier.width(64.dp),
                                placeholder = "",
                                size = triggerSize,
                                controller = inputController,
                                onEnter = { handleInputConfirm() },
                                onBlur = { handleDeactivate() },
                            )
                        }
                    }
                }
            } else {
                if (trigger != null) {
                    Box(
                        modifier = Modifier.heightIn(min = tagHeight),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        trigger(
                            NativeDynamicTagsTriggerScope(
                                activate = ::handleActivate,
                                disabled = triggerDisabled,
                            ),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.height(tagHeight),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        DefaultDynamicTagsTrigger(
                            height = tagHeight,
                            round = round,
                            disabled = triggerDisabled,
                            onClick = ::handleActivate,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun DefaultDynamicTagsTrigger(
    height: Dp,
    round: Boolean,
    disabled: Boolean,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val shape = RoundedCornerShape(if (round) 999.dp else metrics.radiusSmall)
    val borderColor = when {
        disabled -> palette.border.copy(alpha = if (palette.isDark) 0.28f else 0.42f)
        hovered -> palette.primary.copy(alpha = if (palette.isDark) 0.72f else 0.82f)
        else -> palette.border
    }
    val backgroundColor = when {
        disabled -> Color.Transparent
        hovered -> palette.cardPressed
        else -> Color.Transparent
    }
    val iconColor = if (disabled) palette.textDisabled else palette.textMuted

    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = height, minHeight = height)
            .height(height)
            .clip(shape)
            .background(backgroundColor, shape)
            .border(width = 1.dp, color = Color.Transparent, shape = shape)
            .drawWithContent {
                drawContent()
                drawRoundRect(
                    color = borderColor,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(
                        x = if (round) size.height / 2f else metrics.radiusSmall.toPx(),
                        y = if (round) size.height / 2f else metrics.radiusSmall.toPx(),
                    ),
                    style = Stroke(
                        width = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                    ),
                )
            }
            .then(
                if (disabled) {
                    Modifier
                } else {
                    Modifier
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                        .pointerHoverIcon(PointerIcon.Hand)
                }
            ),
        contentAlignment = Alignment.Center,
    ) {
        DynamicTagsPlusGlyph(color = iconColor)
    }
}

@Composable
private fun DynamicTagsPlusGlyph(color: Color = NativeThemeDefaults.palette.textMuted) {
    Canvas(modifier = Modifier.size(16.dp)) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val arm = size.minDimension * 0.28f
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(centerX - arm, centerY),
            end = androidx.compose.ui.geometry.Offset(centerX + arm, centerY),
            strokeWidth = 1.8.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(centerX, centerY - arm),
            end = androidx.compose.ui.geometry.Offset(centerX, centerY + arm),
            strokeWidth = 1.8.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
    }
}
