package xyz.labmem.nativeui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import java.awt.AWTEvent
import java.awt.Toolkit
import java.awt.event.AWTEventListener
import java.awt.event.MouseEvent
import javax.swing.SwingUtilities

data class NativeDynamicTagsOption(
    val label: String,
    val value: String,
)

data class NativeDynamicTagsInputScope(
    val submit: (String) -> Unit,
    val deactivate: () -> Unit,
    val size: NativeSize,
    val height: Dp,
)

data class NativeDynamicTagsTriggerScope(
    val activate: () -> Unit,
    val disabled: Boolean,
    val size: NativeSize,
    val height: Dp,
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

private val NativeDynamicTagsInputWidth = 64.dp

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
    var rootBounds by remember { mutableStateOf<Rect?>(null) }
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
    val inputWidth = NativeDynamicTagsInputWidth
    val tagHeight = dynamicTagsTagHeight(resolvedSize)

    fun doChange(nextValue: List<Any>) {
        if (value == null) uncontrolledValue = nextValue
        onUpdateValue?.invoke(nextValue)
        onChange?.invoke(nextValue)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun handleInputConfirm(externalValue: String? = null) {
        val nextValue = externalValue ?: inputValue
        if (nextValue.isNotEmpty() && !triggerDisabled) {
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

    DisposableEffect(showInput, input, rootBounds) {
        if (!showInput || input != null) {
            onDispose {}
        } else {
            val listener = AWTEventListener { awtEvent ->
                val event = awtEvent as? MouseEvent ?: return@AWTEventListener
                if (event.id != MouseEvent.MOUSE_PRESSED) return@AWTEventListener
                val bounds = rootBounds ?: return@AWTEventListener
                val window = SwingUtilities.getWindowAncestor(event.component) ?: return@AWTEventListener
                val windowLocation = window.locationOnScreen
                val x = (event.xOnScreen - windowLocation.x).toFloat()
                val y = (event.yOnScreen - windowLocation.y).toFloat()
                if (!bounds.contains(androidx.compose.ui.geometry.Offset(x, y))) {
                    handleDeactivate()
                }
            }
            Toolkit.getDefaultToolkit().addAWTEventListener(listener, AWTEvent.MOUSE_EVENT_MASK)
            onDispose {
                Toolkit.getDefaultToolkit().removeAWTEventListener(listener)
            }
        }
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { rootBounds = it.boundsInWindow() }
            .onPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) { event ->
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
                        modifier = Modifier
                            .height(tagHeight)
                            .clipToBounds(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        NativeFormIsolatedContent {
                            input(
                                NativeDynamicTagsInputScope(
                                    submit = ::handleInputConfirm,
                                    deactivate = ::handleDeactivate,
                                    size = triggerSize,
                                    height = tagHeight,
                                ),
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .height(tagHeight)
                            .clipToBounds(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        NativeFormIsolatedContent {
                            NativeTextField(
                                value = inputValue,
                                onValueChange = { inputValue = it },
                                modifier = inputModifier.widthIn(min = inputWidth),
                                placeholder = "",
                                size = triggerSize,
                                autosize = true,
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
                        modifier = Modifier.height(tagHeight),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        trigger(
                            NativeDynamicTagsTriggerScope(
                                activate = ::handleActivate,
                                disabled = triggerDisabled,
                                size = triggerSize,
                                height = tagHeight,
                            ),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier.height(tagHeight),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        NativeButton(
                            text = "",
                            modifier = Modifier
                                .height(tagHeight)
                                .widthIn(min = tagHeight + 8.dp),
                            size = triggerSize,
                            dashed = true,
                            disabled = triggerDisabled,
                            waveOverflowPadding = 0.dp,
                            icon = { DynamicTagsPlusGlyph() },
                            onClick = ::handleActivate,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun dynamicTagsTagHeight(size: NativeSize) = when (size) {
    NativeSize.Tiny -> NativeThemeDefaults.semantic.tag.heightTiny
    NativeSize.Small -> NativeThemeDefaults.semantic.tag.heightSmall
    NativeSize.Medium -> NativeThemeDefaults.semantic.tag.heightMedium
    NativeSize.Large -> NativeThemeDefaults.semantic.tag.heightLarge
}

@Composable
private fun DynamicTagsPlusGlyph(color: Color = Color.Unspecified) {
    val buttonContentColor = LocalNativeButtonContentColor.current
    val resolvedColor = when {
        color != Color.Unspecified -> color
        buttonContentColor != Color.Unspecified -> buttonContentColor
        else -> LocalContentColor.current
    }
    Canvas(modifier = Modifier.size(16.dp)) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val arm = size.minDimension * 0.28f
        drawLine(
            color = resolvedColor,
            start = androidx.compose.ui.geometry.Offset(centerX - arm, centerY),
            end = androidx.compose.ui.geometry.Offset(centerX + arm, centerY),
            strokeWidth = 1.8.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        drawLine(
            color = resolvedColor,
            start = androidx.compose.ui.geometry.Offset(centerX, centerY - arm),
            end = androidx.compose.ui.geometry.Offset(centerX, centerY + arm),
            strokeWidth = 1.8.dp.toPx(),
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
    }
}
