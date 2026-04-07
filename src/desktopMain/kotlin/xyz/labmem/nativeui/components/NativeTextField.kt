package xyz.labmem.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.input_eye_hide
import try_compose_desktop.generated.resources.input_eye_hide_d
import try_compose_desktop.generated.resources.input_eye_show
import try_compose_desktop.generated.resources.input_eye_show_d
import xyz.labmem.nativeui.core.NativeFieldSlots
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeInputTokens
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NaiveInputEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

private val EyeShowIcon: DrawableResource = Res.drawable.input_eye_show
private val EyeShowHoverIcon: DrawableResource = Res.drawable.input_eye_show_d
private val EyeHideIcon: DrawableResource = Res.drawable.input_eye_hide
private val EyeHideHoverIcon: DrawableResource = Res.drawable.input_eye_hide_d

enum class NativeInputPreviewState {
    Hover, Focused
}

enum class NativeInputType {
    Text,
    Password,
    Search,
    Number,
    Trim,
    Textarea,
}

private fun TextRange.coerceIn(minimumValue: Int, maximumValue: Int): TextRange {
    return TextRange(
        start = start.coerceIn(minimumValue, maximumValue),
        end = end.coerceIn(minimumValue, maximumValue),
    )
}

@Stable
class NativeInputController {
    internal var clearAction: (() -> Unit)? = null
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null
    internal var selectAllAction: (() -> Unit)? = null
    internal var scrollToTopAction: (() -> Unit)? = null
    internal var scrollToBottomAction: (() -> Unit)? = null

    fun clear() = clearAction?.invoke()
    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
    fun selectAll() = selectAllAction?.invoke()
    fun scrollToTop() = scrollToTopAction?.invoke()
    fun scrollToBottom() = scrollToBottomAction?.invoke()
}

@Composable
fun rememberNativeInputController(): NativeInputController = remember { NativeInputController() }

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    type: NativeInputType = NativeInputType.Text,
    password: Boolean = false,
    size: NativeSize = NativeSize.Medium,
    status: NativeStatus = NativeStatus.Default,
    disabled: Boolean = false,
    readOnly: Boolean = false,
    round: Boolean = false,
    bordered: Boolean = true,
    clearable: Boolean = false,
    loading: Boolean = false,
    showCount: Boolean = false,
    maxLength: Int? = null,
    allowInput: ((String) -> Boolean)? = null,
    countFormatter: ((Int, Int?) -> String)? = null,
    textDecoration: TextDecoration? = null,
    singleLine: Boolean = true,
    rows: Int = 3,
    autosize: Boolean = false,
    minRows: Int = 3,
    maxRows: Int = 6,
    onEnter: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onKeyDown: ((Key) -> Boolean)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null,
    previewState: NativeInputPreviewState? = null,
    slots: NativeFieldSlots = NativeFieldSlots(),
    showPasswordToggle: Boolean = true,
    controller: NativeInputController? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val inputTokens = NativeThemeDefaults.semantic.input
    val interactionSource = remember { MutableInteractionSource() }
    val focusedActual by interactionSource.collectIsFocusedAsState()
    var pointerHovered by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current

    val resolvedType = when {
        password -> NativeInputType.Password
        else -> type
    }
    val multiline = resolvedType == NativeInputType.Textarea || !singleLine

    val focused = !disabled && (previewState == NativeInputPreviewState.Focused || focusedActual)
    val hovered = !disabled && when (previewState) {
        NativeInputPreviewState.Hover -> true
        NativeInputPreviewState.Focused -> true
        null -> pointerHovered
    }
    var passwordVisible by remember { mutableStateOf(false) }

    val statusColor = when (status) {
        NativeStatus.Default -> inputTokens.border
        NativeStatus.Success -> palette.success
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
    }
    val activeBorderColor = when (status) {
        NativeStatus.Default -> palette.primary
        else -> statusColor
    }
    val caretColor = when (status) {
        NativeStatus.Default -> palette.primary
        else -> statusColor
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            disabled -> inputTokens.borderDisabled
            focused -> activeBorderColor
            status != NativeStatus.Default -> statusColor
            hovered -> inputTokens.borderHover
            else -> inputTokens.border
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = when {
            disabled -> inputTokens.backgroundDisabled
            hovered && !focused -> inputTokens.backgroundHover
            else -> inputTokens.background
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputBackground",
    )
    val focusAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputFocusAlpha",
    )
    val hoverAlpha by animateFloatAsState(
        targetValue = if (hovered && !focused && status == NativeStatus.Default) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputHoverAlpha",
    )

    val lineHeight = when (size) {
        NativeSize.Tiny -> 16.dp
        NativeSize.Small -> 18.dp
        NativeSize.Medium -> 20.dp
        NativeSize.Large -> 22.dp
    }
    val fixedRows = rows.coerceAtLeast(2)
    val minRowsValue = minRows.coerceAtLeast(2)
    val maxRowsValue = maxRows.coerceAtLeast(minRowsValue)

    val shape = RoundedCornerShape(if (round) 999.dp else metrics.radiusSmall)
    val singleMinHeight = when (size) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val fixedInputHeight = lineHeight * fixedRows
    val minInputHeight = lineHeight * minRowsValue
    val maxInputHeight = lineHeight * maxRowsValue
    val multiMinHeight = if (autosize) minInputHeight else fixedInputHeight
    val multiMaxHeight = if (autosize) maxInputHeight else fixedInputHeight
    val counterReserve = if (multiline && showCount) 28.dp else 0.dp
    val minHeight = if (multiline) multiMinHeight + 20.dp + counterReserve else singleMinHeight

    val horizontalPadding = when (size) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 12.dp
        NativeSize.Large -> 14.dp
    }
    val verticalPadding = if (multiline) {
        if (size == NativeSize.Tiny) 8.dp else 10.dp
    } else when (size) {
        NativeSize.Tiny -> 3.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 9.dp
        NativeSize.Large -> 11.dp
    }
    val textFontSize = when (size) {
        NativeSize.Tiny -> 13.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 14.sp
    }

    val prefixSlot = when {
        slots.prefix != null -> slots.prefix
        resolvedType == NativeInputType.Search -> ({ Text("⌕", color = palette.textMuted, fontWeight = FontWeight.Medium) })
        else -> null
    }

    val autoMaxLength = when {
        !multiline -> null
        autosize -> maxRowsValue * 80
        else -> fixedRows * 80
    }
    val effectiveMaxLength = maxLength ?: autoMaxLength
    val displayValue = if (effectiveMaxLength != null) value.take(effectiveMaxLength) else value
    var fieldValue by remember { mutableStateOf(TextFieldValue(displayValue)) }
    var lastFocusState by remember { mutableStateOf<Boolean?>(null) }
    val showClear = clearable && fieldValue.text.isNotEmpty() && (focused || hovered) && !disabled && !readOnly

    LaunchedEffect(displayValue) {
        if (fieldValue.text != displayValue) {
            val cursor = fieldValue.selection.end.coerceIn(0, displayValue.length)
            fieldValue = TextFieldValue(
                text = displayValue,
                selection = TextRange(cursor),
            )
        }
    }

    LaunchedEffect(focusedActual) {
        val previous = lastFocusState
        lastFocusState = focusedActual
        if (previous == null || previous == focusedActual) return@LaunchedEffect
        onFocusChange?.invoke(focusedActual)
        if (focusedActual) onFocus?.invoke() else onBlur?.invoke()
    }

    LaunchedEffect(controller, disabled, readOnly, multiline) {
        controller?.clearAction = {
            if (!disabled && !readOnly) {
                val cleared = TextFieldValue("")
                fieldValue = cleared
                onClear?.invoke()
                onValueChange("")
            }
        }
        controller?.focusAction = {
            if (!disabled) {
                focusRequester.requestFocus()
            }
        }
        controller?.blurAction = { focusManager.clearFocus(force = true) }
        controller?.selectAllAction = {
            if (!disabled) {
                val text = fieldValue.text
                fieldValue = fieldValue.copy(selection = TextRange(0, text.length))
            }
        }
        controller?.scrollToTopAction = {
            if (multiline) {
                fieldValue = fieldValue.copy(selection = TextRange(0))
                focusRequester.requestFocus()
            }
        }
        controller?.scrollToBottomAction = {
            if (multiline) {
                val end = fieldValue.text.length
                fieldValue = fieldValue.copy(selection = TextRange(end))
                focusRequester.requestFocus()
            }
        }
    }
    DisposableEffect(controller) {
        onDispose {
            controller?.clearAction = null
            controller?.focusAction = null
            controller?.blurAction = null
            controller?.selectAllAction = null
            controller?.scrollToTopAction = null
            controller?.scrollToBottomAction = null
        }
    }

    val textBodyModifier = when {
        !multiline -> Modifier.fillMaxWidth()
        autosize -> Modifier.fillMaxWidth().heightIn(min = minInputHeight, max = maxInputHeight)
        else -> Modifier.fillMaxWidth().height(fixedInputHeight)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onPointerEvent(PointerEventType.Enter) { pointerHovered = true }
            .onPointerEvent(PointerEventType.Exit) { pointerHovered = false }
            .then(if (disabled) Modifier.pointerHoverIcon(NativePointerIcons.Disabled) else Modifier)
            .background(backgroundColor, shape)
            .border(if (bordered) 1.dp else 0.dp, borderColor, shape)
            .drawWithContent {
                drawContent()
                val baseRadius = if (round) this.size.height / 2f else metrics.radiusSmall.toPx()
                val ringStroke = when {
                    focusAlpha > 0f -> 2f
                    hoverAlpha > 0f -> 1f
                    else -> 0f
                }
                if (ringStroke > 0f) {
                    val ringColor = when {
                        focusAlpha > 0f -> when (status) {
                            NativeStatus.Default -> inputTokens.focusRing.copy(alpha = focusAlpha)
                            else -> activeBorderColor.copy(alpha = 0.24f * focusAlpha)
                        }
                        else -> inputTokens.hoverOutline.copy(alpha = hoverAlpha)
                    }
                    val inset = ringStroke / 2f
                    drawRoundRect(
                        color = ringColor,
                        topLeft = Offset(inset, inset),
                        size = Size(this.size.width - ringStroke, this.size.height - ringStroke),
                        cornerRadius = CornerRadius(
                            x = (baseRadius - inset).coerceAtLeast(0f),
                            y = (baseRadius - inset).coerceAtLeast(0f),
                        ),
                        style = Stroke(width = ringStroke),
                    )
                }
            }
            .defaultMinSize(minHeight = minHeight)
            .then(
                if (multiline && autosize) {
                    Modifier.heightIn(min = minHeight, max = multiMaxHeight + 20.dp + counterReserve)
                } else if (multiline) {
                    Modifier.heightIn(min = minHeight, max = minHeight)
                } else {
                    Modifier
                }
            )
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart,
    ) {
        BasicTextField(
            value = fieldValue,
            onValueChange = { nextFieldValue ->
                if (disabled || readOnly) return@BasicTextField

                val nextRawValue = nextFieldValue.text
                val transformed = when (resolvedType) {
                    NativeInputType.Number -> {
                        if (nextRawValue == "" || nextRawValue == "-" || Regex("^-?\\d*(\\.\\d*)?$").matches(nextRawValue)) {
                            nextRawValue
                        } else {
                            return@BasicTextField
                        }
                    }
                    NativeInputType.Trim -> nextRawValue.trim()
                    else -> nextRawValue
                }
                if (allowInput != null && !allowInput(transformed)) return@BasicTextField

                val finalValue = if (effectiveMaxLength != null) transformed.take(effectiveMaxLength) else transformed
                fieldValue = nextFieldValue.copy(
                    text = finalValue,
                    selection = nextFieldValue.selection.coerceIn(0, finalValue.length),
                )
                onValueChange(finalValue)
            },
            enabled = !disabled,
            readOnly = readOnly,
            singleLine = !multiline,
            minLines = when {
                !multiline -> 1
                autosize -> minRowsValue
                else -> fixedRows
            },
            maxLines = when {
                !multiline -> 1
                autosize -> maxRowsValue
                else -> fixedRows
            },
            interactionSource = interactionSource,
            cursorBrush = SolidColor(caretColor),
            textStyle = TextStyle(
                color = if (disabled) palette.textDisabled else palette.text,
                lineHeight = lineHeight.value.sp,
                fontSize = textFontSize,
                textDecoration = textDecoration,
            ),
            visualTransformation = if (resolvedType == NativeInputType.Password && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onPreviewKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) {
                        if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                        if (event.key == Key.Enter) {
                            onEnter?.invoke()
                        }
                    }
                    false
                },
            decorationBox = { inner ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(if (multiline && showCount) 6.dp else 0.dp),
                ) {
                    val countText = countFormatter?.invoke(fieldValue.text.length, effectiveMaxLength)
                        ?: if (effectiveMaxLength != null) {
                            "${fieldValue.text.length} / $effectiveMaxLength"
                        } else {
                            fieldValue.text.length.toString()
                        }

                    Box(modifier = textBodyModifier) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = if (multiline) Alignment.Top else Alignment.CenterVertically,
                        ) {
                            prefixSlot?.let {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = if (multiline) 2.dp else 0.dp)) {
                                    it()
                                }
                            }

                            Box(modifier = Modifier.weight(1f), contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart) {
                                if (fieldValue.text.isEmpty() && placeholder.isNotEmpty()) {
                                    Text(text = placeholder, color = palette.textDisabled)
                                }
                                inner()
                            }

                            if (loading) {
                                NativeInputSpinner(color = palette.primary)
                            }

                            if (clearable) {
                                ClearButton(tokens = inputTokens, visible = showClear) {
                                    fieldValue = TextFieldValue("")
                                    onClear?.invoke()
                                    onValueChange("")
                                }
                            }

                            if (showCount && !multiline) {
                                Text(
                                    text = countText,
                                    color = palette.textMuted,
                                    fontSize = 12.sp,
                                )
                            }

                            if (showPasswordToggle && resolvedType == NativeInputType.Password && !loading) {
                                PasswordToggleButton(
                                    visible = passwordVisible,
                                    onClick = { passwordVisible = !passwordVisible }
                                )
                            }

                            slots.suffix?.let {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = if (multiline) 2.dp else 0.dp)) {
                                    it()
                                }
                            }
                        }
                    }

                    if (showCount && multiline) {
                        Text(
                            text = countText,
                            color = palette.textMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.End),
                        )
                    }
                }
            },
        )
    }
}

@Composable
fun NativeTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    size: NativeSize = NativeSize.Medium,
    status: NativeStatus = NativeStatus.Default,
    disabled: Boolean = false,
    readOnly: Boolean = false,
    round: Boolean = false,
    bordered: Boolean = true,
    clearable: Boolean = false,
    loading: Boolean = false,
    showCount: Boolean = false,
    maxLength: Int? = null,
    allowInput: ((String) -> Boolean)? = null,
    countFormatter: ((Int, Int?) -> String)? = null,
    textDecoration: TextDecoration? = null,
    rows: Int = 3,
    autosize: Boolean = false,
    minRows: Int = 3,
    maxRows: Int = 6,
    onEnter: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onKeyDown: ((Key) -> Boolean)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null,
    previewState: NativeInputPreviewState? = null,
    slots: NativeFieldSlots = NativeFieldSlots(),
    controller: NativeInputController? = null,
) {
    NativeTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        placeholder = placeholder,
        type = NativeInputType.Textarea,
        size = size,
        status = status,
        disabled = disabled,
        readOnly = readOnly,
        round = round,
        bordered = bordered,
        clearable = clearable,
        loading = loading,
        showCount = showCount,
        maxLength = maxLength,
        allowInput = allowInput,
        countFormatter = countFormatter,
        textDecoration = textDecoration,
        singleLine = false,
        rows = rows,
        autosize = autosize,
        minRows = minRows,
        maxRows = maxRows,
        onEnter = onEnter,
        onFocus = onFocus,
        onBlur = onBlur,
        onClear = onClear,
        onKeyDown = onKeyDown,
        onFocusChange = onFocusChange,
        previewState = previewState,
        slots = slots,
        showPasswordToggle = false,
        controller = controller,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativePairInput(
    startValue: String,
    endValue: String,
    onStartValueChange: (String) -> Unit,
    onEndValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    separator: String = "to",
    placeholderStart: String = "",
    placeholderEnd: String = "",
    size: NativeSize = NativeSize.Medium,
    status: NativeStatus = NativeStatus.Default,
    disabled: Boolean = false,
    readOnly: Boolean = false,
    round: Boolean = false,
    clearable: Boolean = false,
    allowInput: ((String) -> Boolean)? = null,
    onEnter: (() -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val inputTokens = NativeThemeDefaults.semantic.input

    val startInteraction = remember { MutableInteractionSource() }
    val endInteraction = remember { MutableInteractionSource() }
    val focusedStart by startInteraction.collectIsFocusedAsState()
    val focusedEnd by endInteraction.collectIsFocusedAsState()
    var pointerHovered by remember { mutableStateOf(false) }

    val focused = !disabled && (focusedStart || focusedEnd)
    val hovered = !disabled && pointerHovered

    val statusColor = when (status) {
        NativeStatus.Default -> inputTokens.border
        NativeStatus.Success -> palette.success
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
    }
    val activeBorderColor = when (status) {
        NativeStatus.Default -> palette.primary
        else -> statusColor
    }
    val caretColor = when (status) {
        NativeStatus.Default -> palette.primary
        else -> statusColor
    }
    val borderColor by animateColorAsState(
        targetValue = when {
            disabled -> inputTokens.borderDisabled
            focused -> activeBorderColor
            status != NativeStatus.Default -> statusColor
            hovered -> inputTokens.borderHover
            else -> inputTokens.border
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativePairInputBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = when {
            disabled -> inputTokens.backgroundDisabled
            hovered && !focused -> inputTokens.backgroundHover
            else -> inputTokens.background
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativePairInputBackground",
    )
    val focusAlpha by animateFloatAsState(
        targetValue = if (focused) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativePairInputFocusAlpha",
    )
    val hoverAlpha by animateFloatAsState(
        targetValue = if (hovered && !focused && status == NativeStatus.Default) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativePairInputHoverAlpha",
    )

    val lineHeight = when (size) {
        NativeSize.Tiny -> 16.dp
        NativeSize.Small -> 18.dp
        NativeSize.Medium -> 20.dp
        NativeSize.Large -> 22.dp
    }
    val minHeight = when (size) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val horizontalPadding = when (size) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 12.dp
        NativeSize.Large -> 14.dp
    }
    val verticalPadding = when (size) {
        NativeSize.Tiny -> 3.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 9.dp
        NativeSize.Large -> 11.dp
    }
    val textFontSize = when (size) {
        NativeSize.Tiny -> 13.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 14.sp
    }

    val shape = RoundedCornerShape(if (round) 999.dp else metrics.radiusSmall)
    val reserveTrailingSpace = clearable
    val showClear = clearable && (startValue.isNotEmpty() || endValue.isNotEmpty()) && (focused || hovered) && !disabled && !readOnly

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onPointerEvent(PointerEventType.Enter) { pointerHovered = true }
            .onPointerEvent(PointerEventType.Exit) { pointerHovered = false }
            .background(backgroundColor, shape)
            .border(1.dp, borderColor, shape)
            .drawWithContent {
                drawContent()
                val baseRadius = if (round) this.size.height / 2f else metrics.radiusSmall.toPx()
                val ringStroke = when {
                    focusAlpha > 0f -> 2f
                    hoverAlpha > 0f -> 1f
                    else -> 0f
                }
                if (ringStroke > 0f) {
                    val ringColor = if (focusAlpha > 0f) {
                        when (status) {
                            NativeStatus.Default -> inputTokens.focusRing.copy(alpha = focusAlpha)
                            else -> activeBorderColor.copy(alpha = 0.24f * focusAlpha)
                        }
                    } else {
                        inputTokens.hoverOutline.copy(alpha = hoverAlpha)
                    }
                    val inset = ringStroke / 2f
                    drawRoundRect(
                        color = ringColor,
                        topLeft = Offset(inset, inset),
                        size = Size(this.size.width - ringStroke, this.size.height - ringStroke),
                        cornerRadius = CornerRadius(
                            x = (baseRadius - inset).coerceAtLeast(0f),
                            y = (baseRadius - inset).coerceAtLeast(0f),
                        ),
                        style = Stroke(width = ringStroke),
                    )
                }
            }
            .defaultMinSize(minHeight = minHeight)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = if (reserveTrailingSpace) 22.dp else 0.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicTextField(
                value = startValue,
                onValueChange = { next ->
                    if (disabled || readOnly) return@BasicTextField
                    if (allowInput != null && !allowInput(next)) return@BasicTextField
                    onStartValueChange(next)
                },
                enabled = !disabled,
                readOnly = readOnly,
                singleLine = true,
                interactionSource = startInteraction,
                cursorBrush = SolidColor(caretColor),
                textStyle = TextStyle(
                    color = if (disabled) palette.textDisabled else palette.text,
                    lineHeight = lineHeight.value.sp,
                    fontSize = textFontSize,
                ),
                modifier = Modifier
                    .weight(1f)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                            onEnter?.invoke()
                        }
                        false
                    },
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (startValue.isEmpty() && placeholderStart.isNotEmpty()) {
                            Text(text = placeholderStart, color = palette.textDisabled)
                        }
                        inner()
                    }
                },
            )

            NativePairSeparator(separator = separator, color = palette.textMuted)

            BasicTextField(
                value = endValue,
                onValueChange = { next ->
                    if (disabled || readOnly) return@BasicTextField
                    if (allowInput != null && !allowInput(next)) return@BasicTextField
                    onEndValueChange(next)
                },
                enabled = !disabled,
                readOnly = readOnly,
                singleLine = true,
                interactionSource = endInteraction,
                cursorBrush = SolidColor(caretColor),
                textStyle = TextStyle(
                    color = if (disabled) palette.textDisabled else palette.text,
                    lineHeight = lineHeight.value.sp,
                    fontSize = textFontSize,
                ),
                modifier = Modifier
                    .weight(1f)
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                            onEnter?.invoke()
                        }
                        false
                    },
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (endValue.isEmpty() && placeholderEnd.isNotEmpty()) {
                            Text(text = placeholderEnd, color = palette.textDisabled)
                        }
                        inner()
                    }
                },
            )

        }

        if (clearable) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                ClearButton(tokens = inputTokens, visible = showClear) {
                    onStartValueChange("")
                    onEndValueChange("")
                }
            }
        }
    }
}

@Composable
private fun NativePairSeparator(separator: String, color: Color) {
    val text = separator.trim()
    when (text) {
        "-" -> {
            Canvas(modifier = Modifier.width(24.dp).height(12.dp)) {
                val cy = size.height / 2f
                val half = 5f
                val cx = size.width / 2f
                drawLine(
                    color = color,
                    start = Offset(cx - half, cy),
                    end = Offset(cx + half, cy),
                    strokeWidth = 1.7f,
                    cap = StrokeCap.Round,
                )
            }
        }
        ":" -> {
            Canvas(modifier = Modifier.width(24.dp).height(12.dp)) {
                val cx = size.width / 2f
                val top = size.height / 2f - 2.5f
                val bottom = size.height / 2f + 2.5f
                drawCircle(color = color, radius = 1.3f, center = Offset(cx, top))
                drawCircle(color = color, radius = 1.3f, center = Offset(cx, bottom))
            }
        }
        else -> {
            Text(
                text = text,
                color = color,
                fontSize = 12.sp,
                modifier = Modifier.width(24.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun ClearButton(tokens: NativeInputTokens, visible: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsPressedAsState()

    val background by animateColorAsState(
        targetValue = when {
            pressed -> tokens.clearBackground.pressed
            hovered -> tokens.clearBackground.hover
            else -> tokens.clearBackground.rest
        },
        animationSpec = tween(180, easing = NaiveInputEasing),
        label = "clearButtonBackground",
    )

    val iconColor by animateColorAsState(
        targetValue = when {
            pressed -> tokens.clearIcon.pressed
            hovered -> tokens.clearIcon.hover
            else -> tokens.clearIcon.rest
        },
        animationSpec = tween(180, easing = NaiveInputEasing),
        label = "clearButtonIcon",
    )

    Box(
        modifier = Modifier
            .size(16.dp)
            .then(
                if (visible) {
                    Modifier
                        .background(background, RoundedCornerShape(999.dp))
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
        if (visible) {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawLine(
                    color = iconColor,
                    start = Offset(2f, 2f),
                    end = Offset(size.width - 2f, size.height - 2f),
                    strokeWidth = 1.7f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = iconColor,
                    start = Offset(size.width - 2f, 2f),
                    end = Offset(2f, size.height - 2f),
                    strokeWidth = 1.7f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

@Composable
private fun PasswordToggleButton(visible: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val iconResource = when {
        visible && hovered -> EyeShowHoverIcon
        visible -> EyeShowIcon
        hovered -> EyeHideHoverIcon
        else -> EyeHideIcon
    }

    Box(
        modifier = Modifier
            .size(16.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .pointerHoverIcon(PointerIcon.Hand),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(iconResource),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun NativeInputSpinner(color: Color) {
    NativeLoadingSpinner(
        size = 14.dp,
        color = color,
        strokeWidth = 2f,
    )
}
