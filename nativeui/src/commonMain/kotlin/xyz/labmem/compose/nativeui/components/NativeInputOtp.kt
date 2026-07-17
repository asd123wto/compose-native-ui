package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeInputOtpEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * Input OTP 值变化来源。
 * @author ltty
 */
enum class NativeInputOtpUpdateSource {
    Input,
    Delete,
    Paste,
}

/**
 * Input OTP 值变化的附加信息。
 *
 * `diff` 为本次变更写入的内容；删除时为空字符串，粘贴时为最终写入的连续字符。
 * `index` 对齐 Naive UI 语义：输入/删除时为触发格索引，粘贴时为粘贴结束后的下一个索引。
 * @author ltty
 */
data class NativeInputOtpUpdateMeta(
    val diff: String,
    val index: Int,
    val source: NativeInputOtpUpdateSource,
)

/**
 * Input OTP 控制器。
 * @author ltty
 */
class NativeInputOtpController {
    internal var focusOnCharAction: ((Int) -> Unit)? = null

    /**
     * 聚焦并选中指定索引的输入格；越界时不执行任何操作。
     */
    fun focusOnChar(charIndex: Int) {
        focusOnCharAction?.invoke(charIndex)
    }
}

@Composable
fun rememberNativeInputOtpController(): NativeInputOtpController = remember { NativeInputOtpController() }

/**
 * Input OTP 默认 slot 参数。
 *
 * Compose 侧使用 typed scope 代替 Vue 中传入 `NInput` props 的方式；调用 [Input] 渲染当前格的默认输入框。
 * @author ltty
 */
class NativeInputOtpDefaultSlotScope internal constructor(
    val index: Int,
    val value: String,
    val masked: Boolean,
    val size: NativeSize,
    val placeholder: String,
    val disabled: Boolean,
    val readOnly: Boolean,
    val status: NativeStatus,
    private val defaultInput: @Composable (Modifier) -> Unit,
) {
    @Composable
    fun Input(modifier: Modifier = Modifier) {
        defaultInput(modifier)
    }
}

/**
 * Input OTP 验证码输入组件。
 *
 * 按 Naive UI 语义，value 由每个字符组成；输入、删除、粘贴会自动移动焦点并通过 meta 标记来源。
 */
@Composable
fun NativeInputOtp(
    value: List<String>? = null,
    defaultValue: List<String> = emptyList(),
    onUpdateValue: ((List<String>, NativeInputOtpUpdateMeta) -> Unit)? = null,
    modifier: Modifier = Modifier,
    length: Int = 6,
    block: Boolean = false,
    size: NativeSize? = null,
    disabled: Boolean? = null,
    mask: Boolean = false,
    readOnly: Boolean = false,
    status: NativeStatus? = null,
    gap: Dp? = null,
    placeholder: String = "",
    allowInput: ((char: String, index: Int, currentValue: List<String>) -> Boolean)? = null,
    onFocus: ((index: Int) -> Unit)? = null,
    onBlur: ((index: Int) -> Unit)? = null,
    onFinish: ((List<String>) -> Unit)? = null,
    controller: NativeInputOtpController? = null,
    content: (@Composable RowScope.(NativeInputOtpDefaultSlotScope) -> Unit)? = null,
    style: NativeInputOtpStyle = NativeInputOtpStyle(),
    interactions: NativeInputOtpInteractions = NativeInputOtpInteractions(),
) {
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val safeLength = length.coerceAtLeast(0)
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    val mergedValue = value ?: uncontrolledValue
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
        defaultSize = NativeThemeDefaults.componentDefaults.inputOtp?.size
            ?: NativeThemeDefaults.componentDefaults.input?.size
            ?: NativeSize.Medium,
    )
    val resolvedSize = formFieldState.size
    val resolvedDisabled = formFieldState.disabled
    val resolvedStatus = formFieldState.status
    val resolvedGap = gap ?: nativeInputOtpGap(resolvedSize)
    val perItemValue = justifyNativeInputOtpValue(mergedValue, safeLength)
    var latestValue by remember { mutableStateOf(perItemValue) }
    val focusRequesters = remember { mutableStateListOf<FocusRequester>() }
    val selectAllSignals = remember { mutableStateListOf(0) }
    var pendingFocusIndex by remember { mutableStateOf<Int?>(null) }
    var focusedIndices by remember { mutableStateOf(emptySet<Int>()) }
    var componentFocused by remember { mutableStateOf(false) }
    var latestFocusedIndices by remember { mutableStateOf(focusedIndices) }
    val scope = rememberCoroutineScope()
    val rootPart = remember { NativeInputOtpPartScope(NativeInputOtpPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootPart) }
    val hasCustomization = style != NativeInputOtpStyle() || interactions != NativeInputOtpInteractions()
    val hoveredParts = remember { mutableStateMapOf<NativeInputOtpPartScope, Boolean>() }
    var rootHovered by remember { mutableStateOf(false) }
    dispatcher.enabled = hasCustomization && !resolvedDisabled
    dispatcher.resolveInteractions = interactions::resolve

    @Composable
    fun cellModifier(index: Int): Modifier {
        val cellPart = NativeInputOtpPartScope(NativeInputOtpPart.Cell, index)
        val hovered = hoveredParts[cellPart] == true
        val state = nativeInputOtpPartState(
            scope = cellPart,
            disabled = resolvedDisabled,
            readonly = readOnly,
            hovered = hovered,
            pressed = dispatcher.pressedPart == cellPart,
            focused = index in focusedIndices,
            filled = perItemValue[index].isNotEmpty(),
            masked = mask,
            status = resolvedStatus,
        )
        return nativeTrackedPartModifier(
            modifier = (style.cell?.resolve(state) ?: Modifier).nativePartInspection(
                component = "NativeInputOtp",
                part = "cell",
                stableKey = index,
                state = state.state,
                properties = nativeInspectionProperties(
                    "index" to nativeInspectionNumber(index),
                    "filled" to nativeInspectionBoolean(state.filled),
                    "masked" to nativeInspectionBoolean(mask),
                    "status" to nativeInspectionChoice(resolvedStatus),
                ),
            ),
            dispatcher = dispatcher,
            part = cellPart,
            enabled = hasCustomization,
            hovered = hovered,
            onHoverChange = { hoveredParts[cellPart] = it },
        )
    }

    while (focusRequesters.size < safeLength) {
        focusRequesters.add(FocusRequester())
    }
    while (focusRequesters.size > safeLength) {
        focusRequesters.removeAt(focusRequesters.lastIndex)
    }
    while (selectAllSignals.size < safeLength) {
        selectAllSignals.add(0)
    }
    while (selectAllSignals.size > safeLength) {
        selectAllSignals.removeAt(selectAllSignals.lastIndex)
    }

    SideEffect {
        latestValue = perItemValue
        latestFocusedIndices = focusedIndices
    }

    fun focusOnChar(index: Int) {
        if (index !in 0 until safeLength) return
        pendingFocusIndex = index
    }

    DisposableEffect(controller, safeLength) {
        controller?.focusOnCharAction = ::focusOnChar
        onDispose {
            controller?.focusOnCharAction = null
        }
    }

    LaunchedEffect(pendingFocusIndex) {
        val index = pendingFocusIndex ?: return@LaunchedEffect
        delay(0)
        focusRequesters.getOrNull(index)?.requestFocus()
        delay(0)
        if (index in selectAllSignals.indices) {
            selectAllSignals[index] = selectAllSignals[index] + 1
        }
        pendingFocusIndex = null
    }

    fun updateValue(next: List<String>, meta: NativeInputOtpUpdateMeta): Boolean {
        val justifiedNext = justifyNativeInputOtpValue(next, safeLength)
        if (justifiedNext == perItemValue) {
            latestValue = justifiedNext
            formFieldState.triggerInput()
            return true
        }
        latestValue = justifiedNext
        uncontrolledValue = justifiedNext
        onUpdateValue?.invoke(justifiedNext, meta)
        if (justifiedNext.count { it.isNotEmpty() } == safeLength) {
            onFinish?.invoke(justifiedNext)
        }
        formFieldState.triggerInput()
        formFieldState.triggerChange()
        return true
    }

    fun applyPaste(raw: String, index: Int): Boolean {
        if (readOnly || resolvedDisabled || raw.isEmpty()) return false
        val currentValue = latestValue.toMutableList()
        var cursor = index
        var appended = ""
        for (char in raw.toList()) {
            if (cursor >= currentValue.size) break
            val text = char.toString()
            if (allowInput?.invoke(text, cursor, currentValue) == false) continue
            currentValue[cursor] = text
            appended += text
            cursor += 1
        }
        if (appended.isNotEmpty()) {
            focusOnChar(cursor)
            return updateValue(
                currentValue,
                NativeInputOtpUpdateMeta(
                    diff = appended,
                    index = cursor,
                    source = NativeInputOtpUpdateSource.Paste,
                ),
            )
        }
        return false
    }

    fun handleInput(raw: String, index: Int): Boolean {
        val baseValue = latestValue
        if (readOnly || resolvedDisabled || index !in baseValue.indices) return false
        if (raw == baseValue[index]) return true
        if (raw.length > 1) {
            val currentValueAtIndex = baseValue[index]
            val pasteText = if (currentValueAtIndex.isNotEmpty()) {
                raw.replaceFirst(currentValueAtIndex, "").ifEmpty { raw }
            } else {
                raw
            }
            return applyPaste(pasteText, index)
        }
        val currentValue = baseValue.toMutableList()
        val currentValueAtIndex = currentValue[index]
        val diff = raw.replaceFirst(currentValueAtIndex, "")
        val char = diff.lastOrNull()?.toString() ?: raw.lastOrNull()?.toString() ?: ""
        if (allowInput?.invoke(char, index, currentValue) == false) return false
        currentValue[index] = char
        val accepted = updateValue(
            currentValue,
            NativeInputOtpUpdateMeta(
                diff = char,
                index = index,
                source = NativeInputOtpUpdateSource.Input,
            ),
        )
        focusOnChar(index + 1)
        return accepted
    }

    fun handleKeyDown(key: Key, index: Int): Boolean {
        if (resolvedDisabled) return false
        return when (key) {
            Key.Backspace -> {
                if (!readOnly && index in latestValue.indices) {
                    val currentValue = latestValue.toMutableList()
                    currentValue[index] = ""
                    updateValue(
                        currentValue,
                        NativeInputOtpUpdateMeta(
                            diff = "",
                            index = index,
                            source = NativeInputOtpUpdateSource.Delete,
                        ),
                    )
                    focusOnChar(index - 1)
                }
                true
            }
            Key.DirectionLeft -> {
                focusOnChar(index - 1)
                true
            }
            Key.DirectionRight -> {
                focusOnChar(index + 1)
                true
            }
            else -> false
        }
    }

    fun handleFocusChange(index: Int, focused: Boolean) {
        if (hasCustomization) {
            interactions.resolve(NativeInputOtpPartScope(NativeInputOtpPart.Cell, index))
                ?.onFocusChange
                ?.invoke(focused)
        }
        if (focused) {
            val wasOutside = !componentFocused
            componentFocused = true
            focusedIndices = focusedIndices + index
            if (wasOutside) {
                if (hasCustomization) interactions.root?.onFocusChange?.invoke(true)
                onFocus?.invoke(index)
                formFieldState.triggerFocus()
            }
        } else {
            focusedIndices = focusedIndices - index
            scope.launch {
                delay(24)
                if (componentFocused && latestFocusedIndices.isEmpty()) {
                    componentFocused = false
                    if (hasCustomization) interactions.root?.onFocusChange?.invoke(false)
                    onBlur?.invoke(index)
                    formFieldState.triggerBlur()
                }
            }
        }
    }

    val rootState = nativeInputOtpPartState(
        scope = rootPart,
        disabled = resolvedDisabled,
        readonly = readOnly,
        hovered = rootHovered,
        pressed = dispatcher.pressedPart == rootPart,
        focused = componentFocused,
        filled = perItemValue.any { it.isNotEmpty() },
        masked = mask,
        status = resolvedStatus,
    )
    NativeComponentInspection(
        component = "NativeInputOtp",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "length" to nativeInspectionNumber(safeLength),
            "size" to nativeInspectionChoice(resolvedSize),
            "status" to nativeInspectionChoice(resolvedStatus),
            "masked" to nativeInspectionBoolean(mask),
            "readonly" to nativeInspectionBoolean(readOnly),
        ),
    ) { inspectedModifier ->
    Row(
        modifier = inspectedModifier
            .then(if (block) Modifier.fillMaxWidth() else Modifier)
            .nativeOnPointerEvent(PointerEventType.Enter) {
                rootHovered = true
                if (hasCustomization) interactions.root?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                rootHovered = false
                if (hasCustomization) interactions.root?.onHoverChange?.invoke(false)
            }
            .then(
                if (hasCustomization) {
                    Modifier
                        .onGloballyPositioned(dispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) {
                            dispatcher.performPointerClick(rootPart) {}
                        }
                } else Modifier,
            ),
        horizontalArrangement = Arrangement.spacedBy(resolvedGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(safeLength) { index ->
            key(index) {
                val inputModifier = if (block) {
                    Modifier.weight(1f)
                } else {
                    Modifier.width(nativeInputOtpWidth(resolvedSize))
                }
                val renderInput: @Composable (Modifier) -> Unit = { slotModifier ->
                    NativeInputOtpField(
                        value = perItemValue[index],
                        onValueChange = { handleInput(it, index) },
                        modifier = slotModifier.then(cellModifier(index)).then(inputModifier),
                        placeholder = placeholder,
                        mask = mask,
                        size = resolvedSize,
                        status = resolvedStatus,
                        disabled = resolvedDisabled,
                        readOnly = readOnly,
                        focusRequester = focusRequesters[index],
                        selectAllSignal = selectAllSignals[index],
                        onKeyDown = { handleKeyDown(it, index) },
                        onFocusChange = { handleFocusChange(index, it) },
                    )
                }
                if (content == null) {
                    renderInput(Modifier)
                } else {
                    content(
                        NativeInputOtpDefaultSlotScope(
                            index = index,
                            value = perItemValue[index],
                            masked = mask,
                            size = resolvedSize,
                            placeholder = placeholder,
                            disabled = resolvedDisabled,
                            readOnly = readOnly,
                            status = resolvedStatus,
                            defaultInput = renderInput,
                        ),
                    )
                }
            }
        }
    }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeInputOtpField(
    value: String,
    onValueChange: (String) -> Boolean,
    modifier: Modifier,
    placeholder: String,
    mask: Boolean,
    size: NativeSize,
    status: NativeStatus,
    disabled: Boolean,
    readOnly: Boolean,
    focusRequester: FocusRequester,
    selectAllSignal: Int,
    onKeyDown: (Key) -> Boolean,
    onFocusChange: (Boolean) -> Unit,
) {
    NativeFormIsolatedContent {
        val palette = NativeThemeDefaults.palette
        val metrics = NativeThemeDefaults.metrics
        val motion = NativeThemeDefaults.motion
        val inputTokens = NativeThemeDefaults.semantic.input
        var hovered by remember { mutableStateOf(false) }
        var focused by remember { mutableStateOf(false) }
        var fieldValue by remember { mutableStateOf(TextFieldValue(value)) }

        val activeBorderColor = when (status) {
            NativeStatus.Warning -> palette.warning
            NativeStatus.Error -> palette.error
            else -> palette.primaryHover
        }
        val statusColor = when (status) {
            NativeStatus.Warning -> palette.warning
            NativeStatus.Error -> palette.error
            else -> inputTokens.border
        }
        val caretColor = when (status) {
            NativeStatus.Warning -> palette.warning
            NativeStatus.Error -> palette.error
            else -> palette.primary
        }
        val borderColor by animateColorAsState(
            targetValue = when {
                disabled -> inputTokens.borderDisabled
                focused -> activeBorderColor
                status == NativeStatus.Warning || status == NativeStatus.Error -> statusColor
                hovered -> inputTokens.borderHover
                else -> inputTokens.border
            },
            animationSpec = tween(motion.durationMid, easing = NativeInputOtpEasing),
            label = "nativeInputOtpBorder",
        )
        val backgroundColor by animateColorAsState(
            targetValue = when {
                disabled -> inputTokens.backgroundDisabled
                hovered && !focused -> inputTokens.backgroundHover
                else -> inputTokens.background
            },
            animationSpec = tween(motion.durationMid, easing = NativeInputOtpEasing),
            label = "nativeInputOtpBackground",
        )
        val focusAlpha by animateFloatAsState(
            targetValue = if (focused) 1f else 0f,
            animationSpec = tween(motion.durationMid, easing = NativeInputOtpEasing),
            label = "nativeInputOtpFocus",
        )
        val fieldHeight = when (size) {
            NativeSize.Tiny -> metrics.heightTiny
            NativeSize.Small -> metrics.heightSmall
            NativeSize.Medium -> metrics.heightMedium
            NativeSize.Large -> metrics.heightLarge
        }
        val lineHeight = when (size) {
            NativeSize.Tiny -> 16.dp
            NativeSize.Small -> 18.dp
            NativeSize.Medium -> 20.dp
            NativeSize.Large -> 22.dp
        }
        val fontSize = when (size) {
            NativeSize.Tiny -> 12.sp
            NativeSize.Small -> 14.sp
            NativeSize.Medium -> 14.sp
            NativeSize.Large -> 15.sp
        }
        val textStyle = TextStyle(
            color = if (disabled) palette.textDisabled else palette.text,
            fontSize = fontSize,
            lineHeight = lineHeight.value.sp,
            textAlign = TextAlign.Center,
        )
        val shape = RoundedCornerShape(metrics.radiusSmall)

        LaunchedEffect(value) {
            if (fieldValue.text != value) {
                fieldValue = nativeTextFieldValueWithPreservedSelection(fieldValue, value)
            }
        }
        LaunchedEffect(selectAllSignal) {
            if (selectAllSignal > 0) {
                fieldValue = fieldValue.copy(selection = TextRange(0, fieldValue.text.length))
            }
        }

        BasicTextField(
            value = fieldValue,
            onValueChange = { nextFieldValue ->
                if (disabled) return@BasicTextField
                val normalizedNext = nextFieldValue.copy(
                    selection = nextFieldValue.selection.coerceIn(0, nextFieldValue.text.length),
                )
                // BasicTextField 在点击、选中、移动光标时也会回调 onValueChange；只有文本变化才按 OTP 输入处理。
                if (normalizedNext.text == fieldValue.text) {
                    fieldValue = normalizedNext
                    return@BasicTextField
                }
                if (readOnly) return@BasicTextField
                val accepted = onValueChange(nextFieldValue.text)
                if (accepted && nextFieldValue.text.length <= 1) {
                    fieldValue = normalizedNext
                }
            },
            enabled = !disabled,
            readOnly = readOnly,
            singleLine = true,
            minLines = 1,
            maxLines = 1,
            cursorBrush = SolidColor(caretColor),
            textStyle = textStyle,
            visualTransformation = if (mask) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = modifier
                .height(fieldHeight)
                .focusRequester(focusRequester)
                .onFocusChanged {
                    if (focused != it.isFocused) {
                        focused = it.isFocused
                        onFocusChange(it.isFocused)
                    }
                }
                .onPreviewKeyEvent { event ->
                    event.type == KeyEventType.KeyDown && onKeyDown(event.key)
                }
                .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
                .then(if (disabled) Modifier.pointerHoverIcon(NativePointerIcons.Disabled) else Modifier)
                .background(backgroundColor, shape)
                .border(1.dp, borderColor, shape)
                .drawWithContent {
                    drawContent()
                    if (focusAlpha > 0f) {
                        val ringStroke = 2.dp.toPx()
                        val inset = -ringStroke / 2f
                        drawRoundRect(
                            color = activeBorderColor.copy(alpha = 0.2f * focusAlpha),
                            topLeft = Offset(inset, inset),
                            size = Size(this.size.width + ringStroke, this.size.height + ringStroke),
                            cornerRadius = CornerRadius(
                                x = (metrics.radiusSmall.toPx() - inset).coerceAtLeast(0f),
                                y = (metrics.radiusSmall.toPx() - inset).coerceAtLeast(0f),
                            ),
                            style = Stroke(width = ringStroke),
                        )
                    }
            },
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(fieldHeight),
                    contentAlignment = Alignment.Center,
                ) {
                    if (fieldValue.text.isEmpty() && placeholder.isNotEmpty()) {
                        Text(
                            text = placeholder,
                            color = palette.textDisabled,
                            fontSize = fontSize,
                            lineHeight = lineHeight.value.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    inner()
                }
            },
        )
    }
}

private fun justifyNativeInputOtpValue(value: List<String>?, length: Int): List<String> {
    if (length <= 0) return emptyList()
    val next = value?.toMutableList() ?: mutableListOf()
    while (next.size > length) next.removeAt(next.lastIndex)
    while (next.size < length) next.add("")
    return next
}

private fun nativeInputOtpWidth(size: NativeSize): Dp {
    return when (size) {
        NativeSize.Tiny -> 24.dp
        NativeSize.Small -> 24.dp
        NativeSize.Medium -> 30.dp
        NativeSize.Large -> 36.dp
    }
}

private fun nativeInputOtpGap(size: NativeSize): Dp {
    return when (size) {
        NativeSize.Tiny,
        NativeSize.Small,
        NativeSize.Medium,
        NativeSize.Large,
        -> 8.dp
    }
}
