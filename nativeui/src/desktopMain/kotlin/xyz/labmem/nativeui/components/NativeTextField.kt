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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import java.util.regex.Pattern
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlinx.coroutines.launch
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
private val ExtendedGraphemePattern: Pattern = Pattern.compile("\\X")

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

enum class NativePasswordShowOn {
    Click,
    MouseDown,
}

enum class NativePairInputSource {
    Start,
    End,
    Clear,
}

data class NativePairInputMeta(
    val source: NativePairInputSource,
)

fun countNativeGraphemes(value: String): Int {
    val matcher = ExtendedGraphemePattern.matcher(value)
    var count = 0
    while (matcher.find()) count += 1
    return count
}

private fun applyNativeInputLimit(
    value: String,
    maxLength: Int?,
    countGraphemes: ((String) -> Int)?,
): String? {
    if (maxLength == null) return value
    return if (countGraphemes != null) {
        if (countGraphemes(value) <= maxLength) value else null
    } else {
        value.takeCodePoints(maxLength)
    }
}

fun countNativeCodePoints(value: String): Int = value.codePointCount(0, value.length)

private fun String.takeCodePoints(maxCodePoints: Int): String {
    if (maxCodePoints <= 0) return ""
    val safeCount = maxCodePoints.coerceAtMost(codePointCount(0, length))
    if (safeCount == 0) return ""
    val endIndex = offsetByCodePoints(0, safeCount)
    return substring(0, endIndex)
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
    internal var scrollToEndAction: (() -> Unit)? = null
    internal var scrollToTopAction: (() -> Unit)? = null
    internal var scrollToBottomAction: (() -> Unit)? = null

    fun clear() = clearAction?.invoke()
    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
    fun selectAll() = selectAllAction?.invoke()
    fun scrollToEnd() = scrollToEndAction?.invoke()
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
    placeholder: String? = null,
    type: NativeInputType = NativeInputType.Text,
    password: Boolean = false,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    disabled: Boolean? = null,
    readOnly: Boolean = false,
    round: Boolean = false,
    bordered: Boolean? = null,
    clearable: Boolean? = null,
    loading: Boolean = false,
    showCount: Boolean = false,
    maxLength: Int? = null,
    countGraphemes: ((String) -> Int)? = null,
    allowInput: ((String) -> Boolean)? = null,
    countFormatter: ((Int, Int?) -> String)? = null,
    textDecoration: TextDecoration? = null,
    singleLine: Boolean = true,
    rows: Int = 3,
    autosize: Boolean = false,
    resizable: Boolean = true,
    minRows: Int = 3,
    maxRows: Int? = null,
    onEnter: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onChange: ((String) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onKeyDown: ((Key) -> Boolean)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null,
    previewState: NativeInputPreviewState? = null,
    slots: NativeFieldSlots = NativeFieldSlots(),
    showPasswordToggle: Boolean = true,
    showPasswordOn: NativePasswordShowOn = NativePasswordShowOn.Click,
    passwordVisibleIcon: (@Composable () -> Unit)? = null,
    passwordInvisibleIcon: (@Composable () -> Unit)? = null,
    controller: NativeInputController? = null,
    passivelyActivated: Boolean = false,
    onKeyUp: ((Key) -> Boolean)? = null,
    loadingBeforeSuffix: Boolean = true,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val inputTokens = NativeThemeDefaults.semantic.input
    val inputDefaults = NativeThemeDefaults.componentDefaults.input
    val resolvedPlaceholder = placeholder ?: NativeThemeDefaults.locale.inputPlaceholder
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
        defaultSize = inputDefaults?.size ?: NativeSize.Medium,
    )
    val interactionSource = remember { MutableInteractionSource() }
    val wrapperInteractionSource = remember { MutableInteractionSource() }
    val focusedActual by interactionSource.collectIsFocusedAsState()
    var pointerHovered by remember { mutableStateOf(false) }
    val textScrollState = rememberScrollState()
    val focusRequester = remember { FocusRequester() }
    val wrapperFocusRequester = remember { FocusRequester() }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    var wrapperFocused by remember { mutableStateOf(false) }
    var passivelyActivatedState by remember(passivelyActivated) { mutableStateOf(!passivelyActivated) }
    var pendingInnerFocus by remember(passivelyActivated) { mutableStateOf(false) }

    val resolvedType = when {
        password -> NativeInputType.Password
        else -> type
    }
    val resolvedSize = formFieldState.size
    val resolvedDisabled = formFieldState.disabled
    val resolvedStatus = formFieldState.status
    val resolvedBordered = bordered ?: inputDefaults?.bordered ?: true
    val resolvedClearable = clearable ?: inputDefaults?.clearable ?: false
    val multiline = resolvedType == NativeInputType.Textarea || !singleLine

    val inputActivated = !passivelyActivated || passivelyActivatedState
    val focused = !resolvedDisabled && (
        previewState == NativeInputPreviewState.Focused ||
            focusedActual ||
            (passivelyActivated && wrapperFocused)
        )
    val hovered = !resolvedDisabled && when (previewState) {
        NativeInputPreviewState.Hover -> true
        NativeInputPreviewState.Focused -> true
        null -> pointerHovered
    }
    var passwordVisible by remember { mutableStateOf(false) }

    val statusColor = when (resolvedStatus) {
        NativeStatus.Default -> inputTokens.border
        NativeStatus.Success -> palette.success
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
    }
    val activeBorderColor = when (resolvedStatus) {
        NativeStatus.Default -> palette.primary
        else -> statusColor
    }
    val caretColor = when (resolvedStatus) {
        NativeStatus.Default -> palette.primary
        else -> statusColor
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> inputTokens.borderDisabled
            focused -> activeBorderColor
            resolvedStatus != NativeStatus.Default -> statusColor
            hovered -> inputTokens.borderHover
            else -> inputTokens.border
        },
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> inputTokens.backgroundDisabled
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
        targetValue = if (hovered && !focused && resolvedStatus == NativeStatus.Default) 1f else 0f,
        animationSpec = tween(motion.durationMid, easing = NaiveInputEasing),
        label = "nativeInputHoverAlpha",
    )

    val lineHeight = when (resolvedSize) {
        NativeSize.Tiny -> 16.dp
        NativeSize.Small -> 18.dp
        NativeSize.Medium -> 20.dp
        NativeSize.Large -> 22.dp
    }
    val fixedRows = rows.coerceAtLeast(1)
    val minRowsValue = minRows.coerceAtLeast(1)
    val maxRowsValue = maxRows?.coerceAtLeast(minRowsValue)

    val shape = RoundedCornerShape(if (round && !multiline) 999.dp else metrics.radiusSmall)
    val singleMinHeight = when (resolvedSize) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val fixedInputHeight = lineHeight * fixedRows
    val minInputHeight = lineHeight * minRowsValue
    val maxInputHeight = maxRowsValue?.let { lineHeight * it }
    val multiMinHeight = if (autosize) minInputHeight else fixedInputHeight
    val multiMaxHeight = if (autosize) maxInputHeight else fixedInputHeight
    val counterReserve = 0.dp
    val minHeight = if (multiline) multiMinHeight + 20.dp + counterReserve else singleMinHeight
    var resizedHeight by remember(multiline, autosize, rows, resolvedSize, showCount) { mutableStateOf<Dp?>(null) }
    val currentTextareaHeight = if (multiline && !autosize) {
        (resizedHeight ?: minHeight).coerceAtLeast(minHeight)
    } else {
        minHeight
    }
    val latestTextareaHeight by rememberUpdatedState(currentTextareaHeight)

    val horizontalPadding = when (resolvedSize) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 12.dp
        NativeSize.Large -> 14.dp
    }
    val verticalPadding = if (multiline) {
        if (resolvedSize == NativeSize.Tiny) 8.dp else 10.dp
    } else when (resolvedSize) {
        NativeSize.Tiny -> 4.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 7.dp
        NativeSize.Large -> 9.dp
    }
    val textFontSize = when (resolvedSize) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val inputTextStyle = TextStyle(
        color = if (resolvedDisabled) palette.textDisabled else palette.text,
        lineHeight = lineHeight.value.sp,
        fontSize = textFontSize,
        textDecoration = textDecoration,
    )

    val prefixSlot = when {
        slots.prefix != null -> slots.prefix
        resolvedType == NativeInputType.Search -> ({ Text("⌕", color = palette.textMuted, fontWeight = FontWeight.Medium) })
        else -> null
    }

    val countValue: (String) -> Int = countGraphemes ?: ::countNativeCodePoints
    val effectiveMaxLength = maxLength
    val displayValue = applyNativeInputLimit(value, effectiveMaxLength, countGraphemes) ?: value
    var fieldValue by remember { mutableStateOf(TextFieldValue(displayValue)) }
    val multilineState = rememberTextFieldState(initialText = displayValue)
    var syncingMultilineState by remember { mutableStateOf(false) }
    var lastAcceptedMultilineText by remember { mutableStateOf(displayValue) }
    var lastFocusState by remember { mutableStateOf<Boolean?>(null) }
    var lastInputFocusState by remember { mutableStateOf<Boolean?>(null) }
    var focusValueSnapshot by remember { mutableStateOf(displayValue) }
    val currentText = if (multiline) multilineState.text.toString() else fieldValue.text
    val showClear = resolvedClearable && currentText.isNotEmpty() && (focused || hovered) && !resolvedDisabled && !readOnly

    LaunchedEffect(displayValue) {
        if (multiline) {
            lastAcceptedMultilineText = displayValue
            if (multilineState.text.toString() != displayValue) {
                syncingMultilineState = true
                multilineState.edit {
                    replace(0, length, displayValue)
                    selection = TextRange(displayValue.length)
                }
            }
        } else if (fieldValue.text != displayValue) {
            val cursor = fieldValue.selection.end.coerceIn(0, displayValue.length)
            fieldValue = TextFieldValue(
                text = displayValue,
                selection = TextRange(cursor),
            )
        }
    }

    LaunchedEffect(multiline, resolvedType, allowInput, effectiveMaxLength) {
        if (!multiline) return@LaunchedEffect
        snapshotFlow { multilineState.text.toString() }.collect { nextRawValue ->
            if (syncingMultilineState) {
                syncingMultilineState = false
                return@collect
            }

            val transformed = when (resolvedType) {
                NativeInputType.Number -> {
                    if (
                        nextRawValue == "" ||
                        nextRawValue == "-" ||
                        Regex("^-?\\d*(\\.\\d*)?$").matches(nextRawValue)
                    ) {
                        nextRawValue
                    } else {
                        lastAcceptedMultilineText
                    }
                }
                NativeInputType.Trim -> nextRawValue.trim()
                else -> nextRawValue
            }

            val limitedValue = applyNativeInputLimit(transformed, effectiveMaxLength, countGraphemes)
            val allowed = (allowInput?.invoke(transformed) ?: true) && limitedValue != null
            val finalValue = if (allowed) limitedValue!! else lastAcceptedMultilineText

            if (finalValue != nextRawValue) {
                syncingMultilineState = true
                multilineState.edit {
                    replace(0, length, finalValue)
                    selection = TextRange(finalValue.length)
                }
            }

            if (finalValue != lastAcceptedMultilineText) {
                lastAcceptedMultilineText = finalValue
                onValueChange(finalValue)
                formFieldState.triggerInput()
            }
        }
    }

    LaunchedEffect(focused) {
        val previous = lastFocusState
        lastFocusState = focused
        if (previous == null || previous == focused) return@LaunchedEffect
        onFocusChange?.invoke(focused)
        if (focused) {
            onFocus?.invoke()
            formFieldState.triggerFocus()
        } else {
            if (passivelyActivated) {
                passivelyActivatedState = false
            }
            onBlur?.invoke()
            formFieldState.triggerBlur()
        }
    }

    LaunchedEffect(passivelyActivated, inputActivated, pendingInnerFocus, resolvedDisabled) {
        if (passivelyActivated && inputActivated && pendingInnerFocus && !resolvedDisabled) {
            focusRequester.requestFocus()
            pendingInnerFocus = false
        }
    }

    LaunchedEffect(focusedActual) {
        val previous = lastInputFocusState
        lastInputFocusState = focusedActual
        if (previous == null) return@LaunchedEffect
        if (focusedActual) {
            focusValueSnapshot = if (multiline) multilineState.text.toString() else fieldValue.text
        } else {
            val latestText = if (multiline) multilineState.text.toString() else fieldValue.text
            if (previous && focusValueSnapshot != latestText) {
                onChange?.invoke(latestText)
                formFieldState.triggerChange()
            }
        }
    }

    LaunchedEffect(controller, resolvedDisabled, readOnly, multiline) {
        controller?.clearAction = {
            if (!resolvedDisabled && !readOnly) {
                if (multiline) {
                    syncingMultilineState = true
                    multilineState.edit {
                        replace(0, length, "")
                        selection = TextRange.Zero
                    }
                    lastAcceptedMultilineText = ""
                } else {
                    val cleared = TextFieldValue("")
                    fieldValue = cleared
                }
                onClear?.invoke()
                onValueChange("")
                formFieldState.triggerInput()
                formFieldState.triggerChange()
            }
        }
        controller?.focusAction = {
            if (!resolvedDisabled) {
                if (passivelyActivated) {
                    wrapperFocusRequester.requestFocus()
                } else {
                    focusRequester.requestFocus()
                }
            }
        }
        controller?.blurAction = { focusManager.clearFocus(force = true) }
        controller?.selectAllAction = {
            if (!resolvedDisabled) {
                if (multiline) {
                    val text = multilineState.text.toString()
                    multilineState.edit { selection = TextRange(0, text.length) }
                } else {
                    val text = fieldValue.text
                    fieldValue = fieldValue.copy(selection = TextRange(0, text.length))
                }
            }
        }
        controller?.scrollToEndAction = {
            if (!resolvedDisabled) {
                if (multiline) {
                    val end = multilineState.text.length
                    multilineState.edit { selection = TextRange(end) }
                    focusRequester.requestFocus()
                } else {
                    val end = fieldValue.text.length
                    fieldValue = fieldValue.copy(selection = TextRange(end))
                    focusRequester.requestFocus()
                }
            }
        }
        controller?.scrollToTopAction = {
            if (multiline) {
                multilineState.edit { selection = TextRange.Zero }
                focusRequester.requestFocus()
            }
        }
        controller?.scrollToBottomAction = {
            if (multiline) {
                val end = multilineState.text.length
                multilineState.edit { selection = TextRange(end) }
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
            controller?.scrollToEndAction = null
            controller?.scrollToTopAction = null
            controller?.scrollToBottomAction = null
        }
    }

    val textBodyHeight = if (multiline && !autosize) {
        (currentTextareaHeight - verticalPadding * 2 - counterReserve).coerceAtLeast(fixedInputHeight)
    } else {
        fixedInputHeight
    }
    val textBodyModifier = when {
        !multiline -> Modifier.fillMaxWidth()
        autosize && maxInputHeight != null -> Modifier.fillMaxWidth().heightIn(min = minInputHeight, max = maxInputHeight)
        autosize -> Modifier.fillMaxWidth().heightIn(min = minInputHeight)
        else -> Modifier.fillMaxWidth().height(textBodyHeight)
    }
    val textContentScrollable = multiline && (!autosize || maxRowsValue != null)
    val hasTextareaOverflow = textContentScrollable && textScrollState.maxValue > 0
    val showTextareaScrollbar = hasTextareaOverflow && hovered
    val canResizeTextarea = multiline && !autosize && resizable && !resolvedDisabled && !readOnly
    val textViewportHeightPx = with(density) { (textBodyHeight - 2.dp).coerceAtLeast(0.dp).toPx() }
    val countTextStyle = TextStyle(
        color = if (resolvedDisabled) palette.textDisabled else palette.textMuted,
        fontSize = when (resolvedSize) {
            NativeSize.Tiny -> 10.sp
            NativeSize.Small -> 12.sp
            NativeSize.Medium -> 12.sp
            NativeSize.Large -> 13.sp
        },
        lineHeight = 18.sp,
    )
    val singleAutosizeWidth = if (!multiline && autosize) {
        val measuredText = displayValue.ifEmpty { " " }
        val measuredWidth = textMeasurer.measure(
            text = measuredText,
            style = inputTextStyle,
            maxLines = 1,
        ).size.width
        with(density) { measuredWidth.toDp() + horizontalPadding * 2 + 2.dp }
            .coerceAtLeast(singleMinHeight)
    } else {
        null
    }
    val rootWidthModifier = if (singleAutosizeWidth != null) {
        Modifier.width(singleAutosizeWidth)
    } else {
        Modifier.fillMaxWidth()
    }

    Box(
        modifier = modifier
            .then(rootWidthModifier)
            .focusRequester(wrapperFocusRequester)
            .onFocusChanged { wrapperFocused = it.isFocused }
            .then(
                if (passivelyActivated) {
                    Modifier.focusable(enabled = !resolvedDisabled, interactionSource = wrapperInteractionSource)
                } else {
                    Modifier
                }
            )
            .onPreviewKeyEvent { event ->
                if (!passivelyActivated || inputActivated) return@onPreviewKeyEvent false
                when (event.type) {
                    KeyEventType.KeyDown -> {
                        if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                        when (event.key) {
                            Key.Enter -> {
                                pendingInnerFocus = true
                                passivelyActivatedState = true
                                true
                            }
                            Key.Escape -> {
                                pendingInnerFocus = false
                                passivelyActivatedState = false
                                wrapperFocusRequester.requestFocus()
                                true
                            }
                            else -> false
                        }
                    }
                    KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                    else -> false
                }
            }
            .onPointerEvent(PointerEventType.Enter) { pointerHovered = true }
            .onPointerEvent(PointerEventType.Exit) { pointerHovered = false }
            .onPointerEvent(PointerEventType.Press) {
                if (passivelyActivated && !inputActivated && !resolvedDisabled) {
                    wrapperFocusRequester.requestFocus()
                }
            }
            .then(if (resolvedDisabled) Modifier.pointerHoverIcon(NativePointerIcons.Disabled) else Modifier)
            .background(backgroundColor, shape)
                .border(if (resolvedBordered) 1.dp else 0.dp, borderColor, shape)
            .drawWithContent {
                drawContent()
                val baseRadius = if (round && !multiline) this.size.height / 2f else metrics.radiusSmall.toPx()
                val ringStroke = when {
                    focusAlpha > 0f -> 2f
                    hoverAlpha > 0f -> 1f
                    else -> 0f
                }
                if (ringStroke > 0f) {
                    val ringColor = when {
                        focusAlpha > 0f -> when (resolvedStatus) {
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
            .then(
                when {
                    !multiline -> Modifier.height(singleMinHeight)
                    autosize && multiMaxHeight != null -> Modifier
                        .defaultMinSize(minHeight = minHeight)
                        .heightIn(min = minHeight, max = multiMaxHeight + 20.dp + counterReserve)
                    autosize -> Modifier
                        .defaultMinSize(minHeight = minHeight)
                        .heightIn(min = minHeight)
                    else -> Modifier.height(currentTextareaHeight)
                }
            )
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = if (multiline) Alignment.TopStart else Alignment.CenterStart,
    ) {
        val currentCount = countValue(currentText)
        val countText = countFormatter?.invoke(currentCount, effectiveMaxLength)
            ?: if (effectiveMaxLength != null) {
                "$currentCount / $effectiveMaxLength"
            } else {
                currentCount.toString()
            }

        if (multiline) {
            Box(modifier = textBodyModifier) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = if (hasTextareaOverflow) 6.dp else 0.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    prefixSlot?.let {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = 2.dp)) {
                            it()
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clipToBounds(),
                        contentAlignment = Alignment.TopStart,
                    ) {
                        if (currentText.isEmpty() && resolvedPlaceholder.isNotEmpty()) {
                            Text(
                                text = resolvedPlaceholder,
                                color = palette.textDisabled,
                                fontSize = textFontSize,
                                lineHeight = lineHeight.value.sp,
                            )
                        }
                        androidx.compose.foundation.text.BasicTextField(
                            state = multilineState,
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .focusProperties { canFocus = inputActivated }
                                .onPreviewKeyEvent { event ->
                                    when (event.type) {
                                        KeyEventType.KeyDown -> {
                                            if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                                            if (passivelyActivated && event.key == Key.Escape) {
                                                pendingInnerFocus = false
                                                passivelyActivatedState = false
                                                wrapperFocusRequester.requestFocus()
                                                return@onPreviewKeyEvent true
                                            }
                                            if (event.key == Key.Enter) {
                                                onEnter?.invoke()
                                            }
                                            false
                                        }
                                        KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                                        else -> false
                                    }
                                },
                            enabled = !resolvedDisabled,
                            readOnly = readOnly,
                            textStyle = inputTextStyle,
                            lineLimits = if (autosize) {
                                TextFieldLineLimits.MultiLine(minRowsValue, maxRowsValue ?: Int.MAX_VALUE)
                            } else {
                                TextFieldLineLimits.MultiLine(fixedRows, Int.MAX_VALUE)
                            },
                            interactionSource = interactionSource,
                            cursorBrush = SolidColor(caretColor),
                            scrollState = textScrollState,
                        )
                    }

                    if (loading) {
                        NativeInputSpinner(color = palette.primary)
                    }

                    if (resolvedClearable) {
                        ClearButton(
                            tokens = inputTokens,
                            visible = showClear,
                            icon = slots.clearIcon,
                            placeholder = slots.clearIconPlaceholder,
                            ) {
                                syncingMultilineState = true
                                multilineState.edit {
                                    replace(0, length, "")
                                    selection = TextRange.Zero
                                }
                                lastAcceptedMultilineText = ""
                                onClear?.invoke()
                                onValueChange("")
                                formFieldState.triggerInput()
                                formFieldState.triggerChange()
                            }
                    }

                    slots.suffix?.let {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(top = 2.dp)) {
                            it()
                        }
                    }
                }

                if (hasTextareaOverflow) {
                    NativeTextareaScrollbar(
                        scrollState = textScrollState,
                        visible = showTextareaScrollbar,
                        viewportHeightPx = textViewportHeightPx,
                        color = palette.textDisabled,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .width(10.dp)
                            .padding(vertical = 2.dp),
                    )
                }
                if (showCount) {
                    Text(
                        text = countText,
                        style = countTextStyle,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(
                                end = (if (canResizeTextarea) 8.dp else 0.dp) + if (hasTextareaOverflow) 3.dp else 0.dp,
                                bottom = (verticalPadding - 5.dp).coerceAtLeast(0.dp),
                            ),
                    )
                }
            }
        } else {
            BasicTextField(
                value = fieldValue,
                onValueChange = { nextFieldValue ->
                    if (resolvedDisabled || readOnly) return@BasicTextField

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

                    val finalValue = applyNativeInputLimit(transformed, effectiveMaxLength, countGraphemes)
                        ?: return@BasicTextField
                    fieldValue = nextFieldValue.copy(
                        text = finalValue,
                        selection = nextFieldValue.selection.coerceIn(0, finalValue.length),
                    )
                    onValueChange(finalValue)
                    formFieldState.triggerInput()
                },
                enabled = !resolvedDisabled,
                readOnly = readOnly,
                singleLine = true,
                minLines = 1,
                maxLines = 1,
                interactionSource = interactionSource,
                cursorBrush = SolidColor(caretColor),
                textStyle = inputTextStyle,
                visualTransformation = if (resolvedType == NativeInputType.Password && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .focusProperties { canFocus = inputActivated }
                    .onPreviewKeyEvent { event ->
                        when (event.type) {
                            KeyEventType.KeyDown -> {
                                if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                                if (passivelyActivated && event.key == Key.Escape) {
                                    pendingInnerFocus = false
                                    passivelyActivatedState = false
                                    wrapperFocusRequester.requestFocus()
                                    return@onPreviewKeyEvent true
                                }
                                if (event.key == Key.Enter) {
                                    onEnter?.invoke()
                                }
                                false
                            }
                            KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                            else -> false
                        }
                    },
                decorationBox = { inner ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                    ) {
                        Box(
                            modifier = textBodyModifier,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                prefixSlot?.let {
                                    Box(contentAlignment = Alignment.Center) {
                                        it()
                                    }
                                }

                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (fieldValue.text.isEmpty() && resolvedPlaceholder.isNotEmpty()) {
                                        Text(
                                            text = resolvedPlaceholder,
                                            color = palette.textDisabled,
                                            fontSize = textFontSize,
                                            lineHeight = lineHeight.value.sp,
                                        )
                                    }
                                    inner()
                                }

                                if (resolvedClearable) {
                                    ClearButton(
                                        tokens = inputTokens,
                                        visible = showClear,
                                        icon = slots.clearIcon,
                                        placeholder = slots.clearIconPlaceholder,
                                    ) {
                                        fieldValue = TextFieldValue("")
                                        onClear?.invoke()
                                        onValueChange("")
                                        formFieldState.triggerInput()
                                        formFieldState.triggerChange()
                                    }
                                }

                                if (!loadingBeforeSuffix) {
                                    slots.suffix?.let {
                                        Box(contentAlignment = Alignment.Center) {
                                            it()
                                        }
                                    }
                                }

                                if (loading) {
                                    NativeInputSpinner(color = palette.primary)
                                }

                                if (loadingBeforeSuffix) {
                                    slots.suffix?.let {
                                        Box(contentAlignment = Alignment.Center) {
                                            it()
                                        }
                                    }
                                }

                                if (showCount) {
                                    Text(
                                        text = countText,
                                        color = palette.textMuted,
                                        fontSize = 12.sp,
                                    )
                                }

                                if (showPasswordToggle && resolvedType == NativeInputType.Password && !loading) {
                                    PasswordToggleButton(
                                        visible = passwordVisible,
                                        showOn = showPasswordOn,
                                        visibleIcon = passwordVisibleIcon,
                                        invisibleIcon = passwordInvisibleIcon,
                                        onToggle = { passwordVisible = !passwordVisible },
                                        onPressChange = { pressed -> passwordVisible = pressed },
                                    )
                                }

                                if (false) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Unit
                                    }
                                }
                            }
                        }
                    }
                },
            )
        }

        if (canResizeTextarea) {
            TextareaResizeHandle(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = horizontalPadding, y = verticalPadding)
                    .pointerHoverIcon(NativePointerIcons.VerticalResize)
                    .pointerInput(minHeight) {
                        var startHeightPx = 0f
                        var accumulatedDragY = 0f
                        detectDragGestures(
                            onDragStart = {
                                startHeightPx = with(density) { latestTextareaHeight.toPx() }
                                accumulatedDragY = 0f
                            },
                        ) { change, dragAmount ->
                            change.consume()
                            accumulatedDragY += dragAmount.y
                            resizedHeight = with(density) {
                                (startHeightPx + accumulatedDragY).toDp()
                            }.coerceAtLeast(minHeight)
                        }
                    },
                color = palette.textDisabled,
            )
        }
    }
}

@Composable
fun NativeTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    disabled: Boolean? = null,
    readOnly: Boolean = false,
    round: Boolean = false,
    bordered: Boolean? = null,
    clearable: Boolean? = null,
    loading: Boolean = false,
    showCount: Boolean = false,
    maxLength: Int? = null,
    countGraphemes: ((String) -> Int)? = null,
    allowInput: ((String) -> Boolean)? = null,
    countFormatter: ((Int, Int?) -> String)? = null,
    textDecoration: TextDecoration? = null,
    rows: Int = 3,
    autosize: Boolean = false,
    resizable: Boolean = true,
    minRows: Int = 3,
    maxRows: Int? = null,
    onEnter: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onChange: ((String) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onKeyDown: ((Key) -> Boolean)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null,
    previewState: NativeInputPreviewState? = null,
    slots: NativeFieldSlots = NativeFieldSlots(),
    controller: NativeInputController? = null,
    passivelyActivated: Boolean = false,
    onKeyUp: ((Key) -> Boolean)? = null,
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
        countGraphemes = countGraphemes,
        allowInput = allowInput,
        countFormatter = countFormatter,
        textDecoration = textDecoration,
        singleLine = false,
        rows = rows,
        autosize = autosize,
        resizable = resizable,
        minRows = minRows,
        maxRows = maxRows,
        onEnter = onEnter,
        onFocus = onFocus,
        onBlur = onBlur,
        onChange = onChange,
        onClear = onClear,
        onKeyDown = onKeyDown,
        onFocusChange = onFocusChange,
        previewState = previewState,
        slots = slots,
        showPasswordToggle = false,
        controller = controller,
        passivelyActivated = passivelyActivated,
        onKeyUp = onKeyUp,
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
    suffix: (@Composable () -> Unit)? = null,
    onValueChange: ((String, String, NativePairInputMeta) -> Unit)? = null,
    onChange: ((String, String, NativePairInputMeta) -> Unit)? = null,
    onEnter: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onKeyDown: ((Key) -> Boolean)? = null,
    onFocusChange: ((Boolean) -> Unit)? = null,
    passivelyActivated: Boolean = false,
    onKeyUp: ((Key) -> Boolean)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val inputTokens = NativeThemeDefaults.semantic.input

    val startInteraction = remember { MutableInteractionSource() }
    val endInteraction = remember { MutableInteractionSource() }
    val wrapperInteractionSource = remember { MutableInteractionSource() }
    val focusedStart by startInteraction.collectIsFocusedAsState()
    val focusedEnd by endInteraction.collectIsFocusedAsState()
    val startFocusRequester = remember { FocusRequester() }
    val endFocusRequester = remember { FocusRequester() }
    val wrapperFocusRequester = remember { FocusRequester() }
    var pointerHovered by remember { mutableStateOf(false) }
    var wrapperFocused by remember { mutableStateOf(false) }
    var pendingStartFocus by remember(passivelyActivated) { mutableStateOf(false) }
    var lastFocusState by remember { mutableStateOf<Boolean?>(null) }
    var lastStartFocusState by remember { mutableStateOf<Boolean?>(null) }
    var lastEndFocusState by remember { mutableStateOf<Boolean?>(null) }
    var startFocusValue by remember { mutableStateOf(startValue) }
    var endFocusValue by remember { mutableStateOf(endValue) }
    var passivelyActivatedState by remember(passivelyActivated) { mutableStateOf(!passivelyActivated) }

    val inputActivated = !passivelyActivated || passivelyActivatedState
    val focused = !disabled && (focusedStart || focusedEnd || (passivelyActivated && wrapperFocused))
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
        NativeSize.Tiny -> 4.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 7.dp
        NativeSize.Large -> 9.dp
    }
    val textFontSize = when (size) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }

    val shape = RoundedCornerShape(if (round) 999.dp else metrics.radiusSmall)
    val trailingReserve = when {
        clearable && suffix != null -> 44.dp
        clearable || suffix != null -> 22.dp
        else -> 0.dp
    }
    val showClear = clearable && (startValue.isNotEmpty() || endValue.isNotEmpty()) && (focused || hovered) && !disabled && !readOnly

    LaunchedEffect(focused) {
        val previous = lastFocusState
        lastFocusState = focused
        if (previous == null || previous == focused) return@LaunchedEffect

        onFocusChange?.invoke(focused)
        if (focused) {
            onFocus?.invoke()
        } else {
            if (passivelyActivated) {
                passivelyActivatedState = false
            }
            onBlur?.invoke()
        }
    }

    LaunchedEffect(passivelyActivated, inputActivated, pendingStartFocus, disabled) {
        if (passivelyActivated && inputActivated && pendingStartFocus && !disabled) {
            startFocusRequester.requestFocus()
            pendingStartFocus = false
        }
    }

    LaunchedEffect(focusedStart) {
        val previous = lastStartFocusState
        lastStartFocusState = focusedStart
        if (previous == null) return@LaunchedEffect

        if (focusedStart) {
            startFocusValue = startValue
        } else if (previous && startFocusValue != startValue) {
            onChange?.invoke(startValue, endValue, NativePairInputMeta(NativePairInputSource.Start))
        }
    }

    LaunchedEffect(focusedEnd) {
        val previous = lastEndFocusState
        lastEndFocusState = focusedEnd
        if (previous == null) return@LaunchedEffect

        if (focusedEnd) {
            endFocusValue = endValue
        } else if (previous && endFocusValue != endValue) {
            onChange?.invoke(startValue, endValue, NativePairInputMeta(NativePairInputSource.End))
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(wrapperFocusRequester)
            .onFocusChanged { wrapperFocused = it.isFocused }
            .then(
                if (passivelyActivated) {
                    Modifier.focusable(enabled = !disabled, interactionSource = wrapperInteractionSource)
                } else {
                    Modifier
                }
            )
            .onPreviewKeyEvent { event ->
                if (!passivelyActivated || inputActivated) return@onPreviewKeyEvent false
                when (event.type) {
                    KeyEventType.KeyDown -> {
                        if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                        when (event.key) {
                            Key.Enter -> {
                                pendingStartFocus = true
                                passivelyActivatedState = true
                                true
                            }
                            Key.Escape -> {
                                pendingStartFocus = false
                                passivelyActivatedState = false
                                wrapperFocusRequester.requestFocus()
                                true
                            }
                            else -> false
                        }
                    }
                    KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                    else -> false
                }
            }
            .onPointerEvent(PointerEventType.Enter) { pointerHovered = true }
            .onPointerEvent(PointerEventType.Exit) { pointerHovered = false }
            .onPointerEvent(PointerEventType.Press) {
                if (passivelyActivated && !inputActivated && !disabled) {
                    wrapperFocusRequester.requestFocus()
                }
            }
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
            .height(minHeight)
            .padding(horizontal = horizontalPadding, vertical = verticalPadding),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = trailingReserve),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            BasicTextField(
                value = startValue,
                onValueChange = { next ->
                    if (disabled || readOnly) return@BasicTextField
                    if (allowInput != null && !allowInput(next)) return@BasicTextField
                    onStartValueChange(next)
                    onValueChange?.invoke(next, endValue, NativePairInputMeta(NativePairInputSource.Start))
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
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(startFocusRequester)
                    .focusProperties { canFocus = inputActivated }
                    .onPreviewKeyEvent { event ->
                        when (event.type) {
                            KeyEventType.KeyDown -> {
                                if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                                if (passivelyActivated && event.key == Key.Escape) {
                                    pendingStartFocus = false
                                    passivelyActivatedState = false
                                    wrapperFocusRequester.requestFocus()
                                    return@onPreviewKeyEvent true
                                }
                                if (event.key == Key.Enter) {
                                    onEnter?.invoke()
                                }
                                false
                            }
                            KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                            else -> false
                        }
                    },
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.Center) {
                        if (startValue.isEmpty() && placeholderStart.isNotEmpty()) {
                            Text(
                                text = placeholderStart,
                                color = palette.textDisabled,
                                fontSize = textFontSize,
                                lineHeight = lineHeight.value.sp,
                                textAlign = TextAlign.Center,
                            )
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
                    onValueChange?.invoke(startValue, next, NativePairInputMeta(NativePairInputSource.End))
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
                    textAlign = TextAlign.Center,
                ),
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(endFocusRequester)
                    .focusProperties { canFocus = inputActivated }
                    .onPreviewKeyEvent { event ->
                        when (event.type) {
                            KeyEventType.KeyDown -> {
                                if (onKeyDown?.invoke(event.key) == true) return@onPreviewKeyEvent true
                                if (passivelyActivated && event.key == Key.Escape) {
                                    pendingStartFocus = false
                                    passivelyActivatedState = false
                                    wrapperFocusRequester.requestFocus()
                                    return@onPreviewKeyEvent true
                                }
                                if (event.key == Key.Enter) {
                                    onEnter?.invoke()
                                }
                                false
                            }
                            KeyEventType.KeyUp -> onKeyUp?.invoke(event.key) == true
                            else -> false
                        }
                    },
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.Center) {
                        if (endValue.isEmpty() && placeholderEnd.isNotEmpty()) {
                            Text(
                                text = placeholderEnd,
                                color = palette.textDisabled,
                                fontSize = textFontSize,
                                lineHeight = lineHeight.value.sp,
                                textAlign = TextAlign.Center,
                            )
                        }
                        inner()
                    }
                },
            )

        }

        if (clearable || suffix != null) {
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (clearable) {
                    ClearButton(tokens = inputTokens, visible = showClear) {
                        onStartValueChange("")
                        onEndValueChange("")
                        if (focusedStart) startFocusValue = ""
                        if (focusedEnd) endFocusValue = ""
                        val meta = NativePairInputMeta(NativePairInputSource.Clear)
                        onValueChange?.invoke("", "", meta)
                        onChange?.invoke("", "", meta)
                        onClear?.invoke()
                    }
                }
                suffix?.let {
                    Box(modifier = Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                        it()
                    }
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
private fun NativeTextareaScrollbar(
    scrollState: ScrollState,
    visible: Boolean,
    viewportHeightPx: Float,
    color: Color,
    modifier: Modifier = Modifier,
) {
    var trackHeightPx by remember { mutableStateOf(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val motion = NativeThemeDefaults.motion
    val alpha by animateFloatAsState(
        targetValue = if (visible && scrollState.maxValue > 0) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NaiveInputEasing),
        label = "nativeTextareaScrollbarAlpha",
    )
    val minThumbHeightPx = with(LocalDensity.current) { 15.dp.toPx() }
    val thumbWidthPx = with(density) { 4.dp.toPx() }

    fun thumbHeight(): Float {
        if (trackHeightPx <= 0f || scrollState.maxValue <= 0) return trackHeightPx
        val contentHeightPx = viewportHeightPx + scrollState.maxValue.toFloat()
        val ratio = if (contentHeightPx > 0f) viewportHeightPx / contentHeightPx else 1f
        return (trackHeightPx * ratio)
            .coerceIn(minThumbHeightPx.coerceAtMost(trackHeightPx), trackHeightPx)
    }

    val draggableModifier = if (visible && scrollState.maxValue > 0) {
        Modifier
            .pointerHoverIcon(NativePointerIcons.VerticalResize)
            .pointerInput(scrollState.maxValue, trackHeightPx) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val thumbHeightPx = thumbHeight()
                    val scrollRangePx = (trackHeightPx - thumbHeightPx).coerceAtLeast(1f)
                    val scrollDelta = dragAmount.y / scrollRangePx * scrollState.maxValue.toFloat()
                    val target = (scrollState.value + scrollDelta)
                        .roundToInt()
                        .coerceIn(0, scrollState.maxValue)
                    scope.launch {
                        scrollState.scrollTo(target)
                    }
                }
            }
    } else {
        Modifier
    }

    Canvas(
        modifier = modifier
            .then(draggableModifier)
            .onSizeChanged { trackHeightPx = it.height.toFloat() },
    ) {
        if (alpha <= 0.01f || scrollState.maxValue <= 0 || size.height <= 0f) return@Canvas

        val thumbHeightPx = thumbHeight()
        val scrollRangePx = (size.height - thumbHeightPx).coerceAtLeast(0f)
        val thumbTop = if (scrollState.maxValue > 0) {
            scrollRangePx * (scrollState.value / scrollState.maxValue.toFloat())
        } else {
            0f
        }
        val thumbLeft = ((size.width - thumbWidthPx) / 2f).coerceAtLeast(0f)
        drawRoundRect(
            color = color.copy(alpha = 0.82f * alpha),
            topLeft = Offset(thumbLeft, thumbTop),
            size = Size(thumbWidthPx, thumbHeightPx),
            cornerRadius = CornerRadius(thumbWidthPx / 2f, thumbWidthPx / 2f),
        )
    }
}

@Composable
private fun TextareaResizeHandle(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier = modifier.size(14.dp)) {
        val lineColor = color.copy(alpha = 0.72f)
        val stroke = 1.1f
        val right = size.width - 2f
        val bottom = size.height - 2f
        drawLine(
            color = lineColor,
            start = Offset(right - 4f, bottom),
            end = Offset(right, bottom - 4f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = lineColor,
            start = Offset(right - 8f, bottom),
            end = Offset(right, bottom - 8f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun ClearButton(
    tokens: NativeInputTokens,
    visible: Boolean,
    icon: (@Composable () -> Unit)? = null,
    placeholder: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    NativeFieldClearButton(
        tokens = tokens,
        visible = visible,
        icon = icon,
        placeholder = placeholder,
        onClick = onClick,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun PasswordToggleButton(
    visible: Boolean,
    showOn: NativePasswordShowOn,
    visibleIcon: (@Composable () -> Unit)?,
    invisibleIcon: (@Composable () -> Unit)?,
    onToggle: () -> Unit,
    onPressChange: (Boolean) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val iconResource = when {
        visible && hovered -> EyeShowHoverIcon
        visible -> EyeShowIcon
        hovered -> EyeHideHoverIcon
        else -> EyeHideIcon
    }
    val actionModifier = when (showOn) {
        NativePasswordShowOn.Click -> Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onToggle,
        )
        NativePasswordShowOn.MouseDown -> Modifier
            .onPointerEvent(PointerEventType.Press) { onPressChange(true) }
            .onPointerEvent(PointerEventType.Release) { onPressChange(false) }
            .onPointerEvent(PointerEventType.Exit) { onPressChange(false) }
    }

    Box(
        modifier = Modifier
            .size(16.dp)
            .then(actionModifier)
            .pointerHoverIcon(PointerIcon.Hand),
        contentAlignment = Alignment.Center,
    ) {
        val customIcon = if (visible) visibleIcon else invisibleIcon
        if (customIcon != null) {
            customIcon()
        } else {
            Image(
                painter = painterResource(iconResource),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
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
